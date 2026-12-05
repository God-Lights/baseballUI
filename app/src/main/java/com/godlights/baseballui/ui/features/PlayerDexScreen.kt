package com.godlights.baseballui.ui.features

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.BackHandler
import coil.compose.AsyncImage
import com.godlights.baseballui.data.PlayerBrief
import com.godlights.baseballui.data.PlayerDetail
import com.godlights.baseballui.data.PlayerRepository
import com.godlights.baseballui.ui.SubScreen
import com.godlights.baseballui.ui.theme.BB
import kotlinx.coroutines.launch

private val statNames = mapOf(
    "AVG" to "타율", "G" to "경기", "PA" to "타석", "AB" to "타수", "R" to "득점", "H" to "안타",
    "2B" to "2루타", "3B" to "3루타", "HR" to "홈런", "TB" to "루타", "RBI" to "타점", "SB" to "도루",
    "CS" to "도루실패", "SAC" to "희생번트", "SF" to "희생플라이", "BB" to "볼넷", "IBB" to "고의4구",
    "HBP" to "사구", "SO" to "삼진", "GDP" to "병살", "SLG" to "장타율", "OBP" to "출루율", "OPS" to "OPS",
    "ERA" to "평균자책", "W" to "승", "L" to "패", "SV" to "세이브", "HLD" to "홀드", "WPCT" to "승률",
    "IP" to "이닝", "TBF" to "상대타자", "NP" to "투구수", "AVG." to "피안타율", "WHIP" to "WHIP",
    "ER" to "자책", "QS" to "QS", "CG" to "완투", "SHO" to "완봉", "HR " to "피홈런", "팀명" to "팀",
)

/** 선수 도감: 이름 검색 → KBO 선수 상세(프로필 + 올 시즌 기록). */
@Composable
fun PlayerDexScreen(onBack: () -> Unit) {
    val repo = remember { PlayerRepository() }
    val scope = rememberCoroutineScope()
    var q by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<PlayerBrief>?>(null) }
    var detail by remember { mutableStateOf<PlayerDetail?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = detail != null) { detail = null }   // 상세 → 목록

    fun search() {
        if (q.isBlank()) return
        scope.launch {
            loading = true; error = null
            repo.search(q.trim()).onSuccess { results = it }.onFailure { error = "검색에 실패했어요" }
            loading = false
        }
    }

    val d = detail
    SubScreen("선수 도감", if (d != null) ({ detail = null }) else onBack) {
        if (d != null) { DetailView(d); return@SubScreen }
        OutlinedTextField(
            q, { q = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("선수 이름") },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { search() }),
        )
        Spacer(Modifier.height(8.dp))
        when {
            loading -> Text("불러오는 중…", color = BB.Dim)
            error != null -> Text(error!!, color = BB.Live)
            results?.isEmpty() == true -> Text("검색 결과가 없어요 (현역 선수만 검색돼요)", color = BB.Dim)
            else -> LazyColumn {
                items(results.orEmpty()) { p ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(14.dp))
                            .background(BB.Surface).clickable {
                                scope.launch {
                                    loading = true; error = null
                                    repo.detail(p.link).onSuccess { detail = it }.onFailure { error = "정보를 불러오지 못했어요" }
                                    loading = false
                                }
                            }.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("No.${p.backNo}", color = BB.Clay, fontWeight = FontWeight.Bold, modifier = Modifier.width(56.dp))
                        Column(Modifier.weight(1f)) {
                            Text(p.name, color = BB.Chalk, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            Text("${p.teamName} · ${p.position} · ${p.type}", color = BB.Dim, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailView(d: PlayerDetail) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = d.photoUrl, contentDescription = d.name, contentScale = ContentScale.Crop,
                modifier = Modifier.size(96.dp).clip(RoundedCornerShape(20.dp)).background(BB.SurfaceHi),
            )
            Spacer(Modifier.width(16.dp))
            Column {
                Text(d.name, color = BB.Chalk, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(d.team, color = BB.Dim, fontSize = 14.sp)
            }
        }
        Spacer(Modifier.height(16.dp))
        d.info.forEach { (k, v) ->
            Row(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                Text(k, color = BB.Dim, fontSize = 14.sp, modifier = Modifier.width(96.dp))
                Text(v, color = BB.Chalk, fontSize = 14.sp, modifier = Modifier.weight(1f))
            }
        }
        if (d.stats.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            Text(d.statTitle.ifEmpty { "시즌 기록" }, color = BB.Navy, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            d.stats.chunked(4).forEach { row ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { (k, v) ->
                        Column(
                            Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(BB.Surface).padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(v, color = BB.Navy, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Text(statNames[k] ?: k, color = BB.Dim, fontSize = 11.sp)
                        }
                    }
                    repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}
