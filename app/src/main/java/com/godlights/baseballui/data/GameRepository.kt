package com.godlights.baseballui.data

/**
 * 홈 상단에 띄울 경기 소스. 실제 구현(KBO 일정/스코어 크롤링 또는 API)으로 교체할 자리.
 * 규칙: 올스타 기간 → 올스타전, 포스트시즌 → 내 팀 경기(없으면 주요 경기), 그 외 → 내 팀 경기.
 */
interface GameRepository {
    suspend fun phase(): SeasonPhase
    suspend fun featuredGame(myTeam: Team, phase: SeasonPhase): Game?
}

/** UI 확인용 데모 데이터. */
class DemoGameRepository : GameRepository {
    override suspend fun phase() = SeasonPhase.REGULAR

    override suspend fun featuredGame(myTeam: Team, phase: SeasonPhase) = when (phase) {
        SeasonPhase.ALLSTAR -> Game(
            "올스타전", null, null, "나눔", "드림", 3, 5, GameStatus.LIVE,
            inning = "5회초", stadium = "잠실",
            bases = Triple(true, false, true), balls = 2, strikes = 1, outs = 1,
        )
        SeasonPhase.OFFSEASON -> null
        else -> Game(
            if (phase == SeasonPhase.POSTSEASON) "한국시리즈 3차전" else "정규시즌",
            Team.KIA, myTeam.takeIf { it != Team.KIA } ?: Team.LG, null, null, 4, 2, GameStatus.LIVE,
            inning = "7회말", stadium = "잠실",
            bases = Triple(true, true, false), balls = 3, strikes = 2, outs = 1,
        )
    }
}
