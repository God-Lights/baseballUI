package com.godlights.baseballui.ui.home

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.godlights.baseballui.data.*
import com.godlights.baseballui.ui.Feature
import com.godlights.baseballui.ui.FeatureRow
import com.godlights.baseballui.ui.theme.BB

@Composable
fun HomeScreen(onOpen: (Feature) -> Unit, vm: HomeViewModel = viewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()
    BoxWithConstraints(
        Modifier.fillMaxSize().background(BB.Bg).safeDrawingPadding()
    ) {
        val wide = maxWidth >= 600.dp   // 태블릿/폴드/가로: 2단
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
            if (wide) {
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    GameCard(s, vm::setMyTeam, Modifier.weight(1f).fillMaxHeight(), fill = true)
                    Standings(s, Modifier.weight(1f).fillMaxHeight())
                }
            } else {
                GameCard(s, vm::setMyTeam, Modifier.fillMaxWidth(), fill = false)
                Spacer(Modifier.height(12.dp))
                Standings(s, Modifier.weight(1f).fillMaxWidth())
            }
            Spacer(Modifier.height(12.dp))
            FeatureRow(onOpen)
            Spacer(Modifier.height(12.dp))
            WatchBar()
        }
    }
}

// ───────────── 경기 카드 ─────────────

@Composable
private fun GameCard(s: HomeState, onTeam: (Team) -> Unit, modifier: Modifier, fill: Boolean) {
    val ctx = LocalContext.current
    val relay = s.game?.relayUrl
    Card(
        modifier.clip(RoundedCornerShape(24.dp)).then(
            if (relay != null) Modifier.clickable {
                ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(relay)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } else Modifier,
        ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = BB.Surface),
        border = BorderStroke(1.dp, BB.Border),
    ) {
        // 태블릿(fill)은 카드 높이를 채우고, 폰은 내용만큼만 차지해 순위/런처가 보이게 한다.
        Column(
            Modifier.padding(20.dp).then(if (fill) Modifier.fillMaxSize() else Modifier.fillMaxWidth()),
            verticalArrangement = if (fill) Arrangement.SpaceBetween else Arrangement.spacedBy(20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PhaseChip(s.phase, s.game?.label)
                Spacer(Modifier.weight(1f))
                MyTeamPicker(s.myTeam, onTeam)
            }
            val g = s.game
            if (g == null) EmptyGame(s.phase) else {
                Scoreboard(g)
                if (g.status == GameStatus.LIVE && g.inning.isNotEmpty()) LiveDetail(g)
                else Text(
                    when (g.status) {
                        GameStatus.LIVE -> "경기 진행 중 · ${g.stadium}"
                        GameStatus.SCHEDULED -> "${g.startTime} 시작 · ${g.stadium}"
                        GameStatus.FINAL -> "경기 종료"
                        else -> "경기 취소"
                    },
                    color = BB.Dim, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
                )
                if (g.tv.isNotEmpty()) Text(
                    "TV  ${g.tv}", color = BB.Dim, fontSize = 12.sp, maxLines = 1,
                    modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun PhaseChip(phase: SeasonPhase, label: String?) {
    val live = phase != SeasonPhase.OFFSEASON
    Row(
        Modifier.clip(CircleShape).background(BB.SurfaceHi).padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (live) Box(Modifier.size(8.dp).clip(CircleShape).background(BB.Live))
        if (live) Spacer(Modifier.width(8.dp))
        Text(label ?: phase.label, color = BB.Chalk, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun MyTeamPicker(team: Team, onPick: (Team) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        Row(
            Modifier.clip(CircleShape).clickable { open = true }.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(10.dp).clip(CircleShape).background(Color(team.color)))
            Spacer(Modifier.width(6.dp))
            Text("MY ${team.short}", color = BB.Dim, fontSize = 13.sp)
        }
        DropdownMenu(open, { open = false }) {
            Team.entries.forEach { t ->
                DropdownMenuItem(text = { Text(t.full) }, onClick = { onPick(t); open = false })
            }
        }
    }
}

@Composable
private fun Scoreboard(g: Game) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        TeamScore(g.away?.short ?: g.awayName.orEmpty(), g.away?.color, g.awayScore, Modifier.weight(1f))
        Text(
            if (g.status == GameStatus.SCHEDULED) "VS" else ":",
            color = BB.Dim, fontSize = 28.sp, modifier = Modifier.padding(horizontal = 8.dp),
        )
        TeamScore(g.home?.short ?: g.homeName.orEmpty(), g.home?.color, g.homeScore, Modifier.weight(1f))
    }
}

@Composable
private fun TeamScore(name: String, color: Long?, score: Int, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.height(4.dp).width(36.dp).clip(CircleShape).background(color?.let { Color(it) } ?: BB.Clay))
        Spacer(Modifier.height(8.dp))
        Text(name, color = BB.Chalk, fontSize = 18.sp, fontWeight = FontWeight.Medium)
        Text(score.toString(), color = BB.Chalk, fontSize = 64.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun LiveDetail(g: Game) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(
        Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        Text(g.inning, color = BB.Clay, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Diamond(g.bases, Modifier.size(72.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Bso("B", g.balls, 3, Color(0xFF58C27D))
            Bso("S", g.strikes, 2, Color(0xFFE0A800))
            Bso("O", g.outs, 2, BB.Live)
        }
    }
    if (g.pitcher.isNotEmpty() || g.batter.isNotEmpty()) Text(
        "투수 ${g.pitcher}  ·  타자 ${g.batter}", color = BB.Dim, fontSize = 14.sp,
        modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
    )
    }
}

@Composable
private fun Diamond(b: Triple<Boolean, Boolean, Boolean>, modifier: Modifier) {
    Canvas(modifier) {
        val base = size.minDimension * 0.26f
        fun draw(c: Offset, on: Boolean) {
            val tl = Offset(c.x - base / 2, c.y - base / 2)
            rotateAround(c) {
                drawRect(if (on) BB.Clay else BB.SurfaceHi, tl, Size(base, base))
                drawRect(BB.Dim, tl, Size(base, base), style = Stroke(2f))
            }
        }
        val w = size.width; val h = size.height
        draw(Offset(w / 2, h * 0.14f), b.second)     // 2루
        draw(Offset(w * 0.86f, h / 2), b.first)       // 1루
        draw(Offset(w * 0.14f, h / 2), b.third)       // 3루
    }
}

private inline fun androidx.compose.ui.graphics.drawscope.DrawScope.rotateAround(
    c: Offset, block: androidx.compose.ui.graphics.drawscope.DrawScope.() -> Unit,
) = rotate(45f, c, block)

@Composable
private fun Bso(label: String, n: Int, max: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = BB.Dim, fontSize = 13.sp, modifier = Modifier.width(16.dp))
        repeat(max) { i ->
            Box(Modifier.padding(end = 4.dp).size(12.dp).clip(CircleShape)
                .background(if (i < n) color else BB.SurfaceHi))
        }
    }
}

@Composable
private fun EmptyGame(phase: SeasonPhase) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("⚾", fontSize = 48.sp)
        Text(
            if (phase == SeasonPhase.OFFSEASON) "시즌이 끝났어요" else "오늘은 경기가 없어요",
            color = BB.Chalk, fontSize = 20.sp, fontWeight = FontWeight.SemiBold,
        )
        Text("다음 경기가 잡히면 여기에 뜹니다", color = BB.Dim, fontSize = 14.sp)
    }
}

// ───────────── 순위 ─────────────

@Composable
private fun Standings(s: HomeState, modifier: Modifier) {
    Card(
        modifier, shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = BB.Surface),
        border = BorderStroke(1.dp, BB.Border),
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text("${java.time.Year.now()} 팀 순위", color = BB.Chalk, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            StandingsRow(
                listOf("#", "팀", "경기", "승", "패", "무", "승률", "차"), header = true, mine = false, color = null,
            )
            when {
                s.standings.isEmpty() && s.standingsError ->
                    Text("순위를 불러오지 못했어요", color = BB.Dim, modifier = Modifier.padding(16.dp))
                s.standings.isEmpty() -> LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 16.dp), color = BB.Clay)
                else -> LazyColumn {
                    items(s.standings, key = { it.rank }) { r ->
                        StandingsRow(
                            listOf(r.rank.toString(), r.teamName, r.games.toString(), r.win.toString(),
                                r.lose.toString(), r.draw.toString(), r.pct, r.gb),
                            header = false, mine = r.team == s.myTeam, color = r.team?.color,
                        )
                    }
                }
            }
        }
    }
}

private val weights = listOf(0.5f, 1.6f, 0.9f, 0.7f, 0.7f, 0.7f, 1.1f, 0.8f)

@Composable
private fun StandingsRow(cells: List<String>, header: Boolean, mine: Boolean, color: Long?) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 2.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                when {
                    header -> BB.Navy
                    mine -> color?.let { Color(it).copy(alpha = 0.16f) } ?: BB.SurfaceHi
                    else -> Color.Transparent
                },
            )
            .padding(horizontal = 6.dp, vertical = if (header) 4.dp else 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        cells.forEachIndexed { i, t ->
            Text(
                t, Modifier.weight(weights[i]),
                color = if (header) Color.White else BB.Chalk,
                fontSize = if (header) 12.sp else 14.sp,
                fontWeight = if (mine || i == 1) FontWeight.SemiBold else FontWeight.Normal,
                textAlign = if (i == 1) TextAlign.Start else TextAlign.Center, maxLines = 1,
            )
        }
    }
}

// ───────────── 시청 런처 ─────────────

@Composable
private fun WatchBar() {
    val ctx = LocalContext.current
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        LaunchButton("TVING", Color(0xFFFF153C), Modifier.weight(1f)) {
            ctx.launchApp("net.cj.cjhv.gs.tving", "https://www.tving.com")
        }
        LaunchButton("Google", Color(0xFF4285F4), Modifier.weight(1f)) {
            ctx.launchApp("com.google.android.googlequicksearchbox", "https://www.google.com")
        }
    }
}

@Composable
private fun LaunchButton(label: String, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier.height(64.dp).clip(RoundedCornerShape(20.dp)).background(color).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Text(label, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold) }
}

/** 앱 실행 → 없으면 Play 스토어 → 없으면 웹. */
private fun Context.launchApp(pkg: String, web: String) {
    val i = packageManager.getLaunchIntentForPackage(pkg)
        ?: Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg"))
    runCatching { startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }.onFailure {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(web)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
