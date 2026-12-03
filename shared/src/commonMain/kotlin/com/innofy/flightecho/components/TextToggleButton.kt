package com.innofy.flightecho.feature.components

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

enum class TextToggleState {
    Start,
    Pause,
    Resume
}

@Composable
fun TextToggleButton(
    state: TextToggleState,
    startText: String,
    pauseText: String = "Pause",
    resumeText: String = "Resume",
    enabled: Boolean = true,
    onStateChange: (TextToggleState) -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = {
            val nextState = when (state) {
                TextToggleState.Start -> TextToggleState.Pause
                TextToggleState.Pause -> TextToggleState.Resume
                TextToggleState.Resume -> TextToggleState.Pause
            }

            onStateChange(nextState)
        },
        modifier = modifier,
        enabled = enabled
    ) {
        Text(
            text = when (state) {
                TextToggleState.Start -> startText
                TextToggleState.Pause -> pauseText
                TextToggleState.Resume -> resumeText
            }
        )
    }
}