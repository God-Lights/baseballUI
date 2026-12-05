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

/** KBO 공식 일정 API(ws/Schedule.asmx/GetScheduleList) 기반. */
class KboGameRepository : GameRepository {
    private val kst = ZoneId.of("Asia/Seoul")
    private val base = "https://www.koreabaseball.com"

    override suspend fun featured(myTeam: Team): Result<Featured> = runCatching {
        val now = LocalDateTime.now(kst)
        val today = now.toLocalDate()

        var games = loadMonth(today)
        if (games.none { it.date >= today && it.involves(myTeam) }) {
            games = games + loadMonth(today.plusMonths(1))      // 다음 경기 탐색
        }
        if (games.isEmpty()) return@runCatching Featured(SeasonPhase.OFFSEASON, null)

        val todays = games.filter { it.date == today }
        val pick: ScheduleGame? = todays.firstOrNull { it.allStar }
        val post = todays.filter { it.series == Series.POST }
        val phase = when {
            pick != null -> SeasonPhase.ALLSTAR
            post.isNotEmpty() -> SeasonPhase.POSTSEASON
            else -> SeasonPhase.REGULAR
        }
        val chosen = pick
            ?: (if (post.isNotEmpty()) post else todays).let { list ->
                list.firstOrNull { it.involves(myTeam) }
                    ?: if (post.isNotEmpty()) list.firstOrNull { it.status(now) == GameStatus.LIVE } ?: list.first() else null
            }
            ?: games.filter { it.date > today && it.involves(myTeam) && !it.canceled }
                .minWithOrNull(compareBy({ it.date }, { it.time }))   // 오늘 내 경기 없음 → 다음 경기

        Featured(phase, chosen?.toGame(now))
    }

    private suspend fun loadMonth(day: LocalDate): List<ScheduleGame> = coroutineScope {
        val reg = async { fetch(day, "0,9,6", Series.REGULAR) }
        val post = async { fetch(day, "3,4,5,7", Series.POST) }
        reg.await() + post.await()
    }

    private suspend fun fetch(day: LocalDate, series: String, kind: Series): List<ScheduleGame> =
        withContext(Dispatchers.IO) {
            val body = Jsoup.connect("$base/ws/Schedule.asmx/GetScheduleList")
                .userAgent("Mozilla/5.0 (Linux; Android 14)")
                .referrer("$base/Schedule/Schedule.aspx")
                .method(Connection.Method.POST).ignoreContentType(true).timeout(8000)
                .data("leId", "1").data("srIdList", series).data("seasonId", day.year.toString())
                .data("gameMonth", "%02d".format(day.monthValue)).data("teamId", "")
                .execute().body()
            ScheduleParser.parse(body, day.year, kind)
        }

    private fun ScheduleGame.toGame(now: LocalDateTime) = Game(
        label = note.ifEmpty { if (series == Series.POST) "포스트시즌" else "정규시즌" },
        away = away, home = home,
        awayName = awayName.takeIf { away == null }, homeName = homeName.takeIf { home == null },
        awayScore = awayScore ?: 0, homeScore = homeScore ?: 0,
        status = status(now),
        startTime = (if (date == now.toLocalDate()) "" else "${date.monthValue}/${date.dayOfMonth} ") +
            (time?.toString() ?: ""),
        stadium = stadium,
        relayUrl = gameId?.let {
            "$base/Schedule/GameCenter/Main.aspx?gameDate=${date.toString().replace("-", "")}&gameId=$it&section=RELAY"
        },
    )
}
