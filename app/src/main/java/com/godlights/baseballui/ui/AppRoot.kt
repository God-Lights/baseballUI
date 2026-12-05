package com.godlights.baseballui.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.godlights.baseballui.ui.features.GlossaryScreen
import com.godlights.baseballui.ui.features.NumberBaseballScreen
import com.godlights.baseballui.ui.features.PlayerDexScreen
import com.godlights.baseballui.ui.features.SpeedGunScreen
import com.godlights.baseballui.ui.home.HomeScreen
import com.godlights.baseballui.ui.theme.BB

/** 부가기능. 새 기능은 여기에 항목 + AppRoot의 when 분기만 추가하면 된다. */
enum class Feature(val emoji: String, val title: String) {
    DEX("📖", "선수 도감"),
    SPEED("⚡", "구속 판독기"),
    NUMBER("🔢", "숫자야구"),
    GLOSSARY("📚", "야구 용어"),
}

@Composable
fun AppRoot() {
    var current by rememberSaveable { mutableStateOf<Feature?>(null) }
    // 홈 앱: 홈 화면에서는 뒤로가기로 빠져나가지 않고, 부가기능 화면에서는 홈으로 돌아온다
    BackHandler { current = null }
    val back = { current = null }
    when (current) {
        null -> HomeScreen(onOpen = { current = it })
        Feature.DEX -> PlayerDexScreen(back)
        Feature.SPEED -> SpeedGunScreen(back)
        Feature.NUMBER -> NumberBaseballScreen(back)
        Feature.GLOSSARY -> GlossaryScreen(back)
    }
}

@Composable
fun FeatureRow(onOpen: (Feature) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Feature.entries.forEach { f ->
            Column(
                Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).background(BB.Surface)
                    .clickable { onOpen(f) }.padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(f.emoji, fontSize = 24.sp)
                Spacer(Modifier.height(4.dp))
                Text(f.title, color = BB.Chalk, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1)
            }
        }
    }
}

/** 부가기능 공통 틀: 네이비 상단바 + 뒤로. */
@Composable
fun SubScreen(title: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().background(BB.Bg).safeDrawingPadding()) {
        Row(
            Modifier.fillMaxWidth().background(BB.Navy).padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "‹", color = Color.White, fontSize = 28.sp,
                modifier = Modifier.clip(CircleShape).clickable(onClick = onBack).padding(horizontal = 14.dp),
            )
            Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Column(
            Modifier.widthIn(max = 720.dp).fillMaxSize().padding(16.dp).align(Alignment.CenterHorizontally),
            content = content,
        )
    }
}
