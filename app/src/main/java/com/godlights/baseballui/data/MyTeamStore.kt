package com.godlights.baseballui.data

import android.content.Context

class MyTeamStore(ctx: Context) {
    private val sp = ctx.getSharedPreferences("prefs", Context.MODE_PRIVATE)
    fun get(): Team = runCatching { Team.valueOf(sp.getString("my_team", null)!!) }.getOrDefault(Team.LG)
    fun set(t: Team) = sp.edit().putString("my_team", t.name).apply()
}
