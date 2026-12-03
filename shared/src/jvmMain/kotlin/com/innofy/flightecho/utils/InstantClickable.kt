package com.innofy.flightecho.utils

import androidx.compose.foundation.Indication
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput

/**
 * A click modifier that provides instant single click execution (without 300ms double-click delay),
 * supports double-click detection, Material ripple indication, and mouse hover (roll-over/out) effects.
 */
fun Modifier.instantCombinedClickable(
    interactionSource: MutableInteractionSource,
    indication: Indication?,
    onClick: () -> Unit,
    onDoubleClick: () -> Unit
): Modifier = this
    .hoverable(interactionSource)
    .indication(interactionSource, indication)
    .pointerInput(interactionSource, onClick, onDoubleClick) {
        var lastClickTime = 0L
        val doubleClickTimeout = 300L // ms

        awaitEachGesture {
            val down = awaitFirstDown()
            val press = PressInteraction.Press(down.position)
            interactionSource.tryEmit(press)

            val up = waitForUpOrCancellation()
            if (up != null) {
                interactionSource.tryEmit(PressInteraction.Release(press))
                val currentTime = up.uptimeMillis
                if (currentTime - lastClickTime < doubleClickTimeout) {
                    onDoubleClick()
                    lastClickTime = 0L
                } else {
                    onClick()
                    lastClickTime = currentTime
                }
            } else {
                interactionSource.tryEmit(PressInteraction.Cancel(press))
            }
        }
    }