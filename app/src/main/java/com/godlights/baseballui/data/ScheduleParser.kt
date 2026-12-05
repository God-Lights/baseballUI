package com.godlights.baseballui.data

import org.json.JSONObject
import org.jsoup.Jsoup
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

enum class Series { REGULAR, POST }

/** 일정표 한 줄. 스코어는 경기 전에는 null. */
data class ScheduleGame(
    val date: LocalDate, val time: LocalTime?, val series: Series,
    val awayName: String, val homeName: String,
    val awayScore: Int?, val homeScore: Int?,
    val stadium: String, val note: String,
    val gameId: String?, val hasReview: Boolean,
) {
    val away get() = Team.fromName(awayName)
    val home get() = Team.fromName(homeName)
    fun involves(t: Team) = away == t || home == t
    val canceled get() = note.contains("취소")
    val allStar get() = note.contains("올스타")

    fun status(now: LocalDateTime): GameStatus = when {
        canceled -> GameStatus.CANCELED
        hasReview -> GameStatus.FINAL
        time == null || now.isBefore(date.atTime(time)) -> GameStatus.SCHEDULED
        now.isAfter(date.atTime(time).plusHours(5)) -> GameStatus.FINAL   // 리뷰 링크 늦게 뜨는 경우 대비
        else -> GameStatus.LIVE
    }
}

/** GetScheduleList JSON 응답 → 경기 목록. 날짜 셀은 그날 첫 줄에만 있어 이어받는다. */
object ScheduleParser {
    private val dayRe = Regex("""(\d{1,2})\.(\d{1,2})""")
    private val gameIdRe = Regex("""gameId=([A-Za-z0-9]+)""")

    fun parse(json: String, year: Int, series: Series): List<ScheduleGame> {
        val rows = JSONObject(json.removePrefix("﻿")).optJSONArray("rows") ?: return emptyList()
        var date: LocalDate? = null
        val out = mutableListOf<ScheduleGame>()
        for (i in 0 until rows.length()) {
            val cells = rows.getJSONObject(i).getJSONArray("row")
            fun cell(cls: String): String? = (0 until cells.length()).map { cells.getJSONObject(it) }
                .firstOrNull { it.optString("Class") == cls }?.optString("Text")
            cell("day")?.let { d ->
                dayRe.find(d)?.let { date = LocalDate.of(year, it.groupValues[1].toInt(), it.groupValues[2].toInt()) }
            }
            val play = cell("play") ?: continue            // 이동일 등은 경기 셀이 없음
            val day = date ?: continue
            val html = Jsoup.parse(play)
            val names = html.select("> body > span, body > span").map { it.text().trim() }
            if (names.size < 2) continue
            val scores = html.select("em span").filter { it.className() in setOf("win", "lose", "same") }
                .mapNotNull { it.text().toIntOrNull() }
            val texts = (0 until cells.length()).map { cells.getJSONObject(it).optString("Text") }
            val links = texts.joinToString(" ")
            out += ScheduleGame(
                date = day,
                time = cell("time")?.let { Jsoup.parse(it).text().trim() }
                    ?.let { runCatching { LocalTime.parse(it) }.getOrNull() },
                series = series,
                awayName = names.first(), homeName = names.last(),
                awayScore = scores.getOrNull(0), homeScore = scores.getOrNull(1),
                stadium = Jsoup.parse(texts[texts.size - 2]).text().trim(),
                note = Jsoup.parse(texts.last()).text().trim().let { if (it == "-") "" else it },
                gameId = gameIdRe.find(links)?.groupValues?.get(1),
                hasReview = links.contains("section=REVIEW"),
            )
        }
        return out
    }
}
