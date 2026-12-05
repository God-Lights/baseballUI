package com.godlights.baseballui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.godlights.baseballui.ui.home.HomeScreen
import com.godlights.baseballui.ui.theme.BaseballTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { BaseballTheme { HomeScreen() } }
    }
}
