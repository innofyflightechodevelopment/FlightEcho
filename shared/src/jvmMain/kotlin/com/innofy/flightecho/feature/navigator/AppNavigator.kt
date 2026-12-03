package com.innofy.flightecho.feature.navigator

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.innofy.flightecho.feature.MainScreen
import com.innofy.flightecho.feature.settings.SettingsCategory
import com.innofy.flightecho.feature.settings.SettingsScreen

sealed class AppDestination(val content: @Composable () -> Unit) {
    data object Main : AppDestination({ MainScreen() })
    data class Settings(val initialCategory: SettingsCategory = SettingsCategory.GENERAL) :
        AppDestination({ SettingsScreen(initialCategory = initialCategory) })
}

object AppNavigator {
    var backStack by mutableStateOf<List<AppDestination>>(
        listOf(AppDestination.Main)
    )
        private set

    val currentDestination: AppDestination
        get() = backStack.lastOrNull() ?: AppDestination.Main

    val canNavigateBack: Boolean
        get() = backStack.size > 1

    var isNavigatingBack by mutableStateOf(false)
        private set

    fun navigate(destination: AppDestination) {
        if (currentDestination != destination) {
            isNavigatingBack = false
            backStack = backStack + destination
        }
    }

    fun navigateBack(): Boolean {
        if (canNavigateBack) {
            isNavigatingBack = true
            backStack = backStack.dropLast(1)
            return true
        }

        return false
    }
}
