package com.godlights.baseballui.data

import org.json.JSONObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** KBO 게임센터가 쓰는 Main.asmx/GetKboGameList 한 경기. 진행 중이면 이닝/BSO/주자/타자/투수가 채워진다. */
data class LiveGame(
    val gameId: String, val srId: Int, val date: LocalDate, val time: String, val stadium: String,
    val awayName: String, val homeName: String, val awayScore: Int, val homeScore: Int,
    val state: String, val cancelId: String, val cancelName: String,
    val inning: Int, val top: Boolean, val balls: Int, val strikes: Int, val outs: Int,
    val b1: Boolean, val b2: Boolean, val b3: Boolean,
    val awayPlayer: String, val homePlayer: String,   // 초: 원정=타자/홈=투수, 말: 반대
    val seriesGame: Int, val tv: String,
) {
    val away get() = Team.fromName(awayName)
    val home get() = Team.fromName(homeName)
    fun involves(t: Team) = away == t || home == t
    val isAllStar get() = srId == 8
    val isPost get() = srId in setOf(3, 4, 5, 7)

    val status: GameStatus get() = when {
        cancelId != "0" && cancelId.isNotEmpty() -> GameStatus.CANCELED
        state == "4" -> GameStatus.CANCELED
        state == "3" -> GameStatus.FINAL
        state == "2" -> GameStatus.LIVE
        else -> GameStatus.SCHEDULED
    }

    val label: String get() = when (srId) {
        1 -> "시범경기"; 3 -> "와일드카드 결정전"; 4 -> "준플레이오프"; 5 -> "플레이오프"; 7 -> "한국시리즈"; 8 -> "올스타전"
        else -> "정규시즌"
    }.let { if (isPost && seriesGame > 0) "$it ${seriesGame}차전" else it }

    fun toGame(): Game {
        val live = status == GameStatus.LIVE
        return Game(
            label = label, away = away, home = home,
            awayName = awayName.takeIf { away == null }, homeName = homeName.takeIf { home == null },
            awayScore = awayScore, homeScore = homeScore, status = status,
            inning = if (live && inning > 0) "${inning}회${if (top) "초" else "말"}" else "",
            startTime = time, stadium = stadium,
            bases = Triple(b1, b2, b3), balls = balls, strikes = strikes, outs = outs,
            relayUrl = "https://www.koreabaseball.com/Schedule/GameCenter/Main.aspx" +
                "?gameDate=${date.format(DateTimeFormatter.BASIC_ISO_DATE)}&gameId=$gameId&section=RELAY",
            batter = if (live) (if (top) awayPlayer else homePlayer) else "",
            pitcher = if (live) (if (top) homePlayer else awayPlayer) else "",
            tv = tv,
        )
    }
}

object GameListParser {
    private fun JSONObject.str(k: String) = if (isNull(k)) "" else optString(k).trim()
    private fun JSONObject.int(k: String) = str(k).toIntOrNull() ?: 0

    fun parse(json: String): List<LiveGame> {
        val arr = JSONObject(json.removePrefix("﻿")).optJSONArray("game") ?: return emptyList()
        return (0 until arr.length()).map { arr.getJSONObject(it) }.map { g ->
            LiveGame(
                gameId = g.str("G_ID"), srId = g.int("SR_ID"),
                date = LocalDate.parse(g.str("G_DT"), DateTimeFormatter.BASIC_ISO_DATE),
                time = g.str("G_TM"), stadium = g.str("S_NM"),
                awayName = g.str("AWAY_NM"), homeName = g.str("HOME_NM"),
                awayScore = g.int("T_SCORE_CN"), homeScore = g.int("B_SCORE_CN"),
                state = g.str("GAME_STATE_SC"), cancelId = g.str("CANCEL_SC_ID"), cancelName = g.str("CANCEL_SC_NM"),
                inning = g.int("GAME_INN_NO"), top = g.str("GAME_TB_SC") != "B",
                balls = g.int("BALL_CN"), strikes = g.int("STRIKE_CN"), outs = g.int("OUT_CN"),
                b1 = g.int("B1_BAT_ORDER_NO") > 0, b2 = g.int("B2_BAT_ORDER_NO") > 0, b3 = g.int("B3_BAT_ORDER_NO") > 0,
                awayPlayer = g.str("T_P_NM"), homePlayer = g.str("B_P_NM"),
                seriesGame = g.int("VS_GAME_CN"), tv = g.str("TV_IF"),
            )
        }
    }
}
