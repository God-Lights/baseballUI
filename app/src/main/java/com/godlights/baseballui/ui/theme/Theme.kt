package com.godlights.baseballui.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// KBO 공식 사이트 톤: 흰 배경 + 네이비 헤더 + KBO 블루 포인트.
// (#058fd3 파랑 / #f94646 빨강 / #333·#666 글자 / #e3e3e3 라인은 KBO 사이트 자체 페이지에서 가져온 값)
object BB {
    val Bg = Color(0xFFF2F4F7)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceHi = Color(0xFFEEF2F7)
    val Navy = Color(0xFF0B2A5B)
    val Clay = Color(0xFF058FD3)      // 포인트(KBO 블루). 이름은 기존 코드 호환용
    val Chalk = Color(0xFF333333)     // 기본 글자
    val Dim = Color(0xFF666666)
    val Border = Color(0xFFE3E3E3)
    val Live = Color(0xFFF94646)
}

@Composable
fun BaseballTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            background = BB.Bg, surface = BB.Surface, onSurface = BB.Chalk,
            onBackground = BB.Chalk, primary = BB.Clay, surfaceVariant = BB.SurfaceHi,
        ),
        content = content,
    )
}
