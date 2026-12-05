package com.godlights.baseballui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import android.graphics.Color
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import com.godlights.baseballui.ui.home.HomeScreen
import com.godlights.baseballui.ui.theme.BaseballTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val light = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = light, navigationBarStyle = light)
        setContent {
            BaseballTheme {
                BackHandler {}   // 홈 앱이라 뒤로가기로 빠져나가지 않음
                HomeScreen()
            }
        }
    }
}
