package com.godlights.baseballui.ui.features

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.godlights.baseballui.ui.SubScreen
import com.godlights.baseballui.ui.theme.BB

private const val MAX_TRIES = 10

private fun newAnswer() = ('0'..'9').shuffled().take(3).joinToString("")

private data class Guess(val num: String, val strike: Int, val ball: Int)

private fun judge(answer: String, g: String): Guess {
    val s = g.indices.count { g[it] == answer[it] }
    val b = g.count { it in answer } - s
    return Guess(g, s, b)
}

/** 숫자야구: 중복 없는 3자리 숫자를 10번 안에 맞히기. 자리·숫자 일치=스트라이크, 숫자만 일치=볼. */
@Composable
fun NumberBaseballScreen(onBack: () -> Unit) {
    var answer by rememberSaveable { mutableStateOf(newAnswer()) }
    var input by rememberSaveable { mutableStateOf("") }
    var history by remember { mutableStateOf(listOf<Guess>()) }
    var msg by remember { mutableStateOf("서로 다른 숫자 3개를 맞혀보세요") }
    val won = history.lastOrNull()?.strike == 3
    val over = won || history.size >= MAX_TRIES

    fun submit() {
        when {
            input.length != 3 -> msg = "3자리를 입력하세요"
            input.toSet().size != 3 -> msg = "서로 다른 숫자만 쓸 수 있어요"
            else -> {
                val g = judge(answer, input)
                history = history + g
                input = ""
                msg = when {
                    g.strike == 3 -> "🎉 홈런! ${history.size}번 만에 정답"
                    history.size >= MAX_TRIES -> "게임 종료 · 정답은 $answer"
                    g.strike == 0 && g.ball == 0 -> "아웃!"
                    else -> "${g.strike}S ${g.ball}B"
                }
            }
        }
    }

    SubScreen("숫자야구", onBack) {
        Text(msg, color = BB.Chalk, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Text("남은 기회 ${MAX_TRIES - history.size}", color = BB.Dim, fontSize = 13.sp)
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            repeat(3) { i ->
                Box(
                    Modifier.padding(4.dp).size(64.dp).clip(RoundedCornerShape(14.dp)).background(BB.Surface),
                    contentAlignment = Alignment.Center,
                ) { Text(input.getOrNull(i)?.toString() ?: "", fontSize = 32.sp, color = BB.Navy, fontWeight = FontWeight.Bold) }
            }
        }
        Spacer(Modifier.height(10.dp))
        LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
            itemsIndexed(history.reversed()) { i, g ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Text("${history.size - i}", color = BB.Dim, modifier = Modifier.width(32.dp))
                    Text(g.num, color = BB.Chalk, fontWeight = FontWeight.Bold, modifier = Modifier.width(64.dp))
                    Text(
                        if (g.strike == 0 && g.ball == 0) "OUT" else "${g.strike}S ${g.ball}B",
                        color = if (g.strike == 0 && g.ball == 0) BB.Live else BB.Clay, fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
        if (over) {
            Pad("새 게임", BB.Navy, Modifier.fillMaxWidth().height(52.dp)) {
                answer = newAnswer(); history = emptyList(); input = ""; msg = "서로 다른 숫자 3개를 맞혀보세요"
            }
        } else {
            listOf("123", "456", "789").forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { d -> Pad(d.toString(), BB.Surface, Modifier.weight(1f).height(52.dp), BB.Chalk) { if (input.length < 3) input += d } }
                }
                Spacer(Modifier.height(8.dp))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Pad("⌫", BB.Surface, Modifier.weight(1f).height(52.dp), BB.Chalk) { input = input.dropLast(1) }
                Pad("0", BB.Surface, Modifier.weight(1f).height(52.dp), BB.Chalk) { if (input.length < 3) input += "0" }
                Pad("확인", BB.Clay, Modifier.weight(1f).height(52.dp)) { submit() }
            }
        }
    }
}

@Composable
private fun Pad(label: String, bg: Color, modifier: Modifier, fg: Color = Color.White, onClick: () -> Unit) {
    Box(
        modifier.clip(RoundedCornerShape(14.dp)).background(bg).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Text(label, color = fg, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center) }
}
