package com.godlights.baseballui.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// 야간 경기 톤: 짙은 그라운드 그린 + 클레이 포인트. 항상 다크.
object BB {
    val Bg = Color(0xFF0B1410)
    val Surface = Color(0xFF14211B)
    val SurfaceHi = Color(0xFF1C2D25)
    val Clay = Color(0xFFE2713B)
    val Chalk = Color(0xFFEFF3EE)
    val Dim = Color(0xFF8FA399)
    val Live = Color(0xFFFF4D4D)
}

@Composable
fun BaseballTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            background = BB.Bg, surface = BB.Surface, onSurface = BB.Chalk,
            onBackground = BB.Chalk, primary = BB.Clay, surfaceVariant = BB.SurfaceHi,
        ),
        content = content,
    )
}
