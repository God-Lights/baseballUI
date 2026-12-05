package com.godlights.baseballui.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup

/** KBO 공식 일자별 팀순위 페이지 크롤링. */
class StandingsRepository {
    private val url = "https://www.koreabaseball.com/Record/TeamRank/TeamRankDaily.aspx"

    suspend fun fetch(): Result<List<StandingRow>> = withContext(Dispatchers.IO) {
        runCatching {
            val doc = Jsoup.connect(url).userAgent("Mozilla/5.0 (Linux; Android 14)").timeout(8000).get()
            // 열: 순위 팀명 경기 승 패 무 승률 게임차 최근10경기 연속 …
            doc.select("table.tData tbody tr").mapNotNull { tr ->
                val td = tr.select("td").map { it.text().trim() }
                if (td.size < 10) return@mapNotNull null
                StandingRow(
                    rank = td[0].toIntOrNull() ?: return@mapNotNull null,
                    team = Team.fromName(td[1]), teamName = td[1],
                    games = td[2].toIntOrNull() ?: 0, win = td[3].toIntOrNull() ?: 0,
                    lose = td[4].toIntOrNull() ?: 0, draw = td[5].toIntOrNull() ?: 0,
                    pct = td[6], gb = td[7], last10 = td[8], streak = td[9],
                )
            }.also { require(it.isNotEmpty()) { "순위 파싱 실패" } }
        }
    }
}
