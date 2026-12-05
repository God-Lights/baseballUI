package com.godlights.baseballui.data

/** 홈 상단에 띄울 결과: 시즌 국면 + 보여줄 경기(없을 수 있음). */
data class Featured(val phase: SeasonPhase, val game: Game?)

/**
 * 규칙: 올스타전 당일 → 올스타전, 포스트시즌 당일 → 내 팀 경기(없으면 주요 경기),
 * 그 외 → 내 팀 오늘 경기(없으면 다음 경기). 경기 일정이 아예 없으면 오프시즌.
 */
interface GameRepository {
    suspend fun featured(myTeam: Team): Result<Featured>
}

/** UI 확인용 데모 데이터 (오프시즌에 레이아웃 볼 때 VM에서 교체해서 사용). */
class DemoGameRepository(private val phase: SeasonPhase = SeasonPhase.REGULAR) : GameRepository {
    override suspend fun featured(myTeam: Team) = Result.success(
        Featured(
            phase,
            when (phase) {
                SeasonPhase.ALLSTAR -> Game(
                    "올스타전", null, null, "나눔", "드림", 3, 5, GameStatus.LIVE,
                    inning = "5회초", stadium = "잠실",
                    bases = Triple(true, false, true), balls = 2, strikes = 1, outs = 1,
                )
                SeasonPhase.OFFSEASON -> null
                else -> Game(
                    if (phase == SeasonPhase.POSTSEASON) "한국시리즈 3차전" else "정규시즌",
                    Team.KIA, myTeam.takeIf { it != Team.KIA } ?: Team.LG, null, null, 4, 2,
                    GameStatus.LIVE, inning = "7회말", stadium = "잠실",
                    bases = Triple(true, true, false), balls = 3, strikes = 2, outs = 1,
                )
            },
        ),
    )
}
