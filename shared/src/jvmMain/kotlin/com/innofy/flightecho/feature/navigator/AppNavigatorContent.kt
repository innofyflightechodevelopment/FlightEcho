package com.innofy.flightecho.feature.navigator

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable

@Composable
fun AppNavigatorContent() {
    AnimatedContent(
        targetState = AppNavigator.currentDestination,
        transitionSpec = {
            if (!AppNavigator.isNavigatingBack) {
                slideInHorizontally(
                    initialOffsetX = { it }
                ) togetherWith slideOutHorizontally(
                    targetOffsetX = { -it }
                )
            } else {
                slideInHorizontally(
                    initialOffsetX = { -it }
                ) togetherWith slideOutHorizontally(
                    targetOffsetX = { it }
                )
            }
        },
        label = "AppNavigation"
    ) { destination ->
        destination.content()
    }
}