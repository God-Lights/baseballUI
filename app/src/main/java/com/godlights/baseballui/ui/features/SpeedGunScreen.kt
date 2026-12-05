package com.godlights.baseballui.ui.features

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.godlights.baseballui.ui.SubScreen
import com.godlights.baseballui.ui.theme.BB
import java.util.Locale

// 마운드 투구판~홈플레이트 18.44m, 릴리스 지점이 투구판보다 약 1.7m 앞이라 실제 비행거리는 약 16.7m
private const val FLIGHT_M = 16.7

private fun kmh(seconds: Double) = FLIGHT_M / seconds * 3.6

private fun pitchGuess(v: Double) = when {
    v >= 150 -> "강속구 포심"
    v >= 140 -> "포심 / 투심"
    v >= 130 -> "컷패스트볼 · 슬라이더 · 빠른 포크"
    v >= 115 -> "체인지업 · 슬라이더"
    else -> "커브 · 슬로 커브"
}

/**
 * 구속 판독기(눈대중 스톱워치): 릴리스 순간에 한 번, 공이 포수 글러브에 들어갈 때 한 번 탭하면
 * 비행시간으로 구속을 추정한다. 반응 속도 오차가 커서(±0.05초 ≈ ±15km/h) 재미용 추정치다.
 */
@Composable
fun SpeedGunScreen(onBack: () -> Unit) {
    var startNs by remember { mutableStateOf<Long?>(null) }
    var results by remember { mutableStateOf(listOf<Double>()) }
    var kmhText by remember { mutableStateOf("") }

    SubScreen("구속 판독기", onBack) {
        Text(
            if (startNs == null) "투수가 공을 놓는 순간 탭!" else "포수 미트에 들어가는 순간 탭!",
            color = BB.Chalk, fontSize = 18.sp, fontWeight = FontWeight.SemiBold,
        )
        Text("눈대중 추정치예요. 반응 속도에 따라 오차가 큽니다.", color = BB.Dim, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        Box(
            Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(24.dp))
                .background(if (startNs == null) BB.Navy else BB.Live)
                .clickable {
                    val now = System.nanoTime()
                    val s = startNs
                    if (s == null) startNs = now else {
                        val sec = (now - s) / 1e9
                        startNs = null
                        if (sec in 0.25..0.9) results = (listOf(kmh(sec)) + results).take(5)
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            val last = results.firstOrNull()
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (startNs != null) Text("측정 중…", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                else if (last != null) {
                    Text(String.format(Locale.US, "%.0f km/h", last), color = Color.White, fontSize = 44.sp, fontWeight = FontWeight.Bold)
                    Text(pitchGuess(last), color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
                } else Text("TAP", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(12.dp))
        if (results.isNotEmpty()) {
            Text("최근 기록", color = BB.Dim, fontSize = 13.sp)
            results.forEach { Text(String.format(Locale.US, "%.0f km/h  (%.0f mph)", it, it / 1.609), color = BB.Chalk, fontSize = 15.sp) }
            Spacer(Modifier.height(12.dp))
        }
        Text("km/h → mph 변환", color = BB.Dim, fontSize = 13.sp)
        OutlinedTextField(
            kmhText, { kmhText = it.filter { c -> c.isDigit() || c == '.' }.take(6) },
            modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("km/h") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        )
        kmhText.toDoubleOrNull()?.let {
            Text(String.format(Locale.US, "%.1f mph", it / 1.609344), color = BB.Navy, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
    }
}
