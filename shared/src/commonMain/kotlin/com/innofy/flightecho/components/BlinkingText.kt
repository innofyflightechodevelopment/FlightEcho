package com.innofy.flightecho.feature.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color

@Composable
fun BlinkingText(
    text: String,
    enabled: Boolean,
    color: Color = Color.Unspecified
) {
    val infiniteTransition = rememberInfiniteTransition()

    val animatedAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 300,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Reverse
        )
    )

    Text(
        text = text,
        color = color.copy(
            alpha = if (enabled) animatedAlpha else 1f
        )
    )
}