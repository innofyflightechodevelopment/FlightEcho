package com.innofy.flightecho.utils

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogState
import androidx.compose.ui.window.FrameWindowScope
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.rememberDialogState

@Composable
fun getCenteredDialogState(width: Dp, height: Dp): DialogState =
    with(LocalFrameWindowScope.current!!) {
        val locationOnScreen = window.locationOnScreen

        with(LocalDensity.current) {
            window.size.let { ownerSize ->
                val [ownerWidth, ownerHeight] = Pair(
                    ownerSize.width.toDp(),
                    ownerSize.height.toDp()
                )
                val [offsetX, offsetY] = Pair(
                    (ownerWidth - width) / 2, (ownerHeight - height) / 2
                )
                rememberDialogState(
                    position = WindowPosition.Absolute(
                        x = (locationOnScreen.x.toDp() + offsetX),
                        y = (locationOnScreen.y.toDp() + offsetY)
                    ),
                    size = DpSize(width, height)
                )
            }
        }
    }

@Composable
fun FrameWindowScope.getCenteredPosition(): WindowPosition =
    window.locationOnScreen.let { locationOnScreen ->
        with(LocalDensity.current) {
            window.size.let { size ->
                val (width, height) = Pair(size.width.toDp(), size.height.toDp())
                val (offsetX, offsetY) = Pair(
                    (width - 400.dp) / 2, (height - 300.dp) / 2
                )
                WindowPosition.Absolute(
                    x = (locationOnScreen.x.toDp() + offsetX),
                    y = (locationOnScreen.y.toDp() + offsetY)
                )
            }
        }
    }