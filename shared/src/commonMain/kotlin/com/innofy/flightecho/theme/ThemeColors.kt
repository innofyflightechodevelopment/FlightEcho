package com.innofy.flightecho.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

sealed class ThemeColors(val seedColor: Color, val isDarkTheme: Boolean) {
    object LIGHT : ThemeColors(Color(0xFF0284C7), false)
    object DARK : ThemeColors(Color(0xFFF97316), true)

    companion object {
        @Composable
        fun fromTheme(mode: ThemeMode): ThemeColors {
            val isSystemDark = isSystemInDarkTheme()

            val isDark = when (mode) {
                ThemeMode.SYSTEM -> isSystemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            return if (isDark) DARK else LIGHT
        }
    }
}