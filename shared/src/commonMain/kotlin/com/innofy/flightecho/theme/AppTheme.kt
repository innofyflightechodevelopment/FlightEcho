package com.innofy.flightecho.theme

import androidx.compose.runtime.Composable
import com.tarifchakder.materializekmp.DynamicTheme

@Composable
fun AppTheme(
    themeMode: ThemeMode,
    content: @Composable () -> Unit
) {
    val color = ThemeColors.fromTheme(themeMode)

    DynamicTheme(
        seedColor = color.seedColor,
        isDarkTheme = color.isDarkTheme,
        isDynamicColor = false,
        isAmoled = false,
        isInvertColors = false
    ) {
        content()
    }
}