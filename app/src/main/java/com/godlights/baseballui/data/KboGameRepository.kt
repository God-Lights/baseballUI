package com.godlights.baseballui.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.jsoup.Connection
import org.jsoup.Jsoup
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * KBO 공식 API 기반.
 *  - 오늘 경기/실시간: ws/Main.asmx/GetKboGameList (게임센터가 쓰는 것. 이닝·BSO·주자·타자·투수 포함)
 *  - 오늘 내 경기가 없을 때 다음 경기/오프시즌 판별: ws/Schedule.asmx/GetScheduleList
 */
class KboGameRepository : GameRepository {
    private val kst = ZoneId.of("Asia/Seoul")
    private val base = "https://www.koreabaseball.com"
    private val regular = setOf(0, 1, 6, 9)

    override suspend fun featured(myTeam: Team): Result<Featured> = runCatching {
        val now = LocalDateTime.now(kst)
        val today = now.toLocalDate()
        val day = fetchDay(today)

        // 올스타전 → 포스트시즌 → 정규시즌(내 팀) 순
        day.firstOrNull { it.isAllStar }?.let { return@runCatching Featured(SeasonPhase.ALLSTAR, it.toGame()) }
        val post = day.filter { it.isPost }
        if (post.isNotEmpty()) {
            val pick = post.firstOrNull { it.involves(myTeam) }
                ?: post.firstOrNull { it.status == GameStatus.LIVE } ?: post.first()
            return@runCatching Featured(SeasonPhase.POSTSEASON, pick.toGame())
        }
        day.filter { it.srId in regular }.firstOrNull { it.involves(myTeam) }
            ?.let { return@runCatching Featured(SeasonPhase.REGULAR, it.toGame()) }

        nextGameFromSchedule(myTeam, today, now)
    }

    /** 오늘 내 경기가 없을 때: 다음 내 경기. 일정이 아예 없으면 오프시즌. */
    private suspend fun nextGameFromSchedule(myTeam: Team, today: LocalDate, now: LocalDateTime): Featured {
        var games = loadMonth(today)
        if (games.none { it.date >= today && it.involves(myTeam) }) games = games + loadMonth(today.plusMonths(1))
        if (games.isEmpty()) return Featured(SeasonPhase.OFFSEASON, null)
        val next = games.filter { it.date > today && it.involves(myTeam) && !it.canceled }
            .minWithOrNull(compareBy({ it.date }, { it.time }))
        val phase = if (next?.series == Series.POST) SeasonPhase.POSTSEASON else SeasonPhase.REGULAR
        return Featured(phase, next?.let { n ->
            Game(
                label = n.note.ifEmpty { if (n.series == Series.POST) "포스트시즌" else "정규시즌" },
                away = n.away, home = n.home,
                awayName = n.awayName.takeIf { n.away == null }, homeName = n.homeName.takeIf { n.home == null },
                status = n.status(now), stadium = n.stadium,
                startTime = "${n.date.monthValue}/${n.date.dayOfMonth} ${n.time ?: ""}".trim(),
            )
        })
    }

    private suspend fun fetchDay(day: LocalDate): List<LiveGame> = withContext(Dispatchers.IO) {
        GameListParser.parse(post("/ws/Main.asmx/GetKboGameList", "/Schedule/GameCenter/Main.aspx",
            "leId" to "1", "srId" to "0,1,3,4,5,7,8,9", "date" to day.format(DateTimeFormatter.BASIC_ISO_DATE)))
    }

    private suspend fun loadMonth(day: LocalDate): List<ScheduleGame> = coroutineScope {
        val reg = async { fetchSchedule(day, "0,9,6", Series.REGULAR) }
        val po = async { fetchSchedule(day, "3,4,5,7", Series.POST) }
        reg.await() + po.await()
    }

    private suspend fun fetchSchedule(day: LocalDate, series: String, kind: Series): List<ScheduleGame> =
        withContext(Dispatchers.IO) {
            ScheduleParser.parse(
                post("/ws/Schedule.asmx/GetScheduleList", "/Schedule/Schedule.aspx",
                    "leId" to "1", "srIdList" to series, "seasonId" to day.year.toString(),
                    "gameMonth" to "%02d".format(day.monthValue), "teamId" to ""),
                day.year, kind,
            )
        }

    private fun post(path: String, referer: String, vararg data: Pair<String, String>): String =
        Jsoup.connect(base + path).userAgent("Mozilla/5.0 (Linux; Android 14)")
            .referrer(base + referer).method(Connection.Method.POST)
            .ignoreContentType(true).timeout(8000)
            .apply { data.forEach { (k, v) -> data(k, v) } }
            .execute().body()
}
