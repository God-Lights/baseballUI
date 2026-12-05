package com.godlights.baseballui.data

enum class Team(val short: String, val full: String, val color: Long) {
    LG("LG", "LG 트윈스", 0xFFC30452),
    DOOSAN("두산", "두산 베어스", 0xFF3A4A9F),
    KIA("KIA", "KIA 타이거즈", 0xFFEA0029),
    SAMSUNG("삼성", "삼성 라이온즈", 0xFF1D6FC4),
    LOTTE("롯데", "롯데 자이언츠", 0xFFD00F31),
    SSG("SSG", "SSG 랜더스", 0xFFCE0E2D),
    NC("NC", "NC 다이노스", 0xFF3B7DBE),
    HANWHA("한화", "한화 이글스", 0xFFFF6600),
    KT("KT", "KT 위즈", 0xFF1A1A1A),
    KIWOOM("키움", "키움 히어로즈", 0xFF8A1538);

    companion object {
        fun fromName(s: String) = entries.firstOrNull { s.contains(it.short, true) }
    }
}

/** 홈 상단 카드가 무엇을 보여줄지 결정하는 시즌 국면. */
enum class SeasonPhase(val label: String) {
    REGULAR("정규시즌"), ALLSTAR("올스타전"), POSTSEASON("포스트시즌"), OFFSEASON("오프시즌")
}

enum class GameStatus { SCHEDULED, LIVE, FINAL, CANCELED }

data class Game(
    val label: String,            // "정규시즌" / "와일드카드 1차전" / "올스타전"
    val away: Team?, val home: Team?,
    val awayName: String? = null, val homeName: String? = null, // 올스타 팀명(드림/나눔)
    val awayScore: Int = 0, val homeScore: Int = 0,
    val status: GameStatus,
    val inning: String = "",      // "7회말"
    val startTime: String = "",   // "18:30"
    val stadium: String = "",
    val bases: Triple<Boolean, Boolean, Boolean> = Triple(false, false, false),
    val balls: Int = 0, val strikes: Int = 0, val outs: Int = 0,
    val relayUrl: String? = null,
    val batter: String = "", val pitcher: String = "",   // 진행 중일 때 현재 타자/투수
    val tv: String = "",                                  // 중계 채널
)

data class StandingRow(
    val rank: Int, val team: Team?, val teamName: String,
    val games: Int, val win: Int, val lose: Int, val draw: Int,
    val pct: String, val gb: String, val streak: String, val last10: String,
)
