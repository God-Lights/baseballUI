package com.godlights.baseballui.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.jsoup.Connection
import org.jsoup.Jsoup

data class PlayerBrief(
    val id: Int, val name: String, val backNo: String, val position: String,
    val teamName: String, val type: String, val link: String,
)

data class PlayerDetail(
    val name: String, val team: String, val photoUrl: String?,
    val info: List<Pair<String, String>>,       // 생년월일/포지션/신장체중/경력/…
    val statTitle: String, val stats: List<Pair<String, String>>,   // 올 시즌 기본기록
)

object PlayerParser {
    fun parseSearch(json: String): List<PlayerBrief> {
        val arr = JSONObject(json.removePrefix("﻿")).optJSONArray("now") ?: return emptyList()
        fun JSONObject.s(k: String) = if (isNull(k)) "" else optString(k).trim()
        return (0 until arr.length()).map { arr.getJSONObject(it) }.map {
            PlayerBrief(it.optInt("P_ID"), it.s("P_NM"), it.s("BACK_NO"), it.s("POS_NO"),
                it.s("T_NM"), it.s("P_TYPE"), it.s("P_LINK"))
        }
    }

    fun parseDetail(html: String): PlayerDetail {
        val doc = Jsoup.parse(html)
        val info = doc.select(".player_basic ul li").mapNotNull { li ->
            val k = li.selectFirst("strong")?.text()?.trim()?.removeSuffix(":")?.trim()
            val v = li.selectFirst("span")?.text()?.trim()
            if (k.isNullOrEmpty() || v.isNullOrEmpty()) null else k to v
        }
        val table = doc.selectFirst(".player_records table.tbl")
        val heads = table?.select("thead th")?.map { it.text().trim() }.orEmpty()
        val vals = table?.select("tbody tr")?.firstOrNull()?.select("td")?.map { it.text().trim() }.orEmpty()
        return PlayerDetail(
            name = info.firstOrNull { it.first == "선수명" }?.second.orEmpty(),
            team = doc.selectFirst("#h4Team")?.text()?.trim().orEmpty(),
            photoUrl = doc.selectFirst(".player_basic .photo img")?.attr("src")
                ?.let { if (it.startsWith("//")) "https:$it" else it },
            info = info.filter { it.first != "선수명" },
            statTitle = doc.selectFirst(".player_records h6")?.text()?.trim().orEmpty(),
            stats = heads.zip(vals),
        )
    }
}

class PlayerRepository {
    private val base = "https://www.koreabaseball.com"

    suspend fun search(name: String): Result<List<PlayerBrief>> = withContext(Dispatchers.IO) {
        runCatching {
            PlayerParser.parseSearch(
                Jsoup.connect("$base/ws/Controls.asmx/GetSearchPlayer").userAgent("Mozilla/5.0 (Linux; Android 14)")
                    .referrer("$base/Record/Player/HitterBasic/Basic1.aspx").method(Connection.Method.POST)
                    .ignoreContentType(true).timeout(8000).data("name", name).execute().body(),
            )
        }
    }

    suspend fun detail(link: String): Result<PlayerDetail> = withContext(Dispatchers.IO) {
        runCatching {
            PlayerParser.parseDetail(
                Jsoup.connect(base + link).userAgent("Mozilla/5.0 (Linux; Android 14)").timeout(8000).get().html(),
            )
        }
    }
}
