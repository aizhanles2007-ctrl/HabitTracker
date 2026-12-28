package com.example.habittracker.ui.components

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.habittracker.ui.theme.LocalDarkTheme

/** Экранның үсті қою түсті болса, сағат пен батарея белгілері ақ болуы керек. */
@Composable
fun LightStatusBarIcons() {
    val window = LocalActivity.current?.window ?: return
    val view = LocalView.current
    val isDark = LocalDarkTheme.current
    DisposableEffect(window, isDark) {
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = false
        onDispose { controller.isAppearanceLightStatusBars = !isDark }
    }
}
