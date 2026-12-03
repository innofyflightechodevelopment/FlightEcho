package com.innofy.flightecho.utils

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.rememberWindowState
import kotlin.math.abs

/*@Immutable
sealed interface WindowSizeMode {
    fun toDpSize(): DpSize

    @Immutable
    data class PreferredHeight(
        val width: Dp,
        val minHeight: Dp = 0.dp,
        val maxHeight: Dp = Dp.Infinity
    ) : WindowSizeMode {
        override fun toDpSize() = DpSize(width, Dp.Unspecified)
    }

    @Immutable
    data class PreferredWidth(
        val height: Dp,
        val minWidth: Dp = 0.dp,
        val maxWidth: Dp = Dp.Infinity
    ) : WindowSizeMode {
        override fun toDpSize() = DpSize(Dp.Unspecified, height)
    }

    /*@Immutable
    data class Unconstrained(
        val minWidth: Dp = 0.dp,
        val maxWidth: Dp = Dp.Infinity,
        val minHeight: Dp = 0.dp,
        val maxHeight: Dp = Dp.Infinity
    ) : WindowSizeMode {
        override fun toDpSize(): WindowSizeProvider =
            WindowSizeProvider.Unconstrained
    }*/

    @Immutable
    data class Fixed(
        val width: Dp,
        val height: Dp
    ) : WindowSizeMode {
        override fun toDpSize() = DpSize(width, height)
    }
}

@Stable
class AutoSizeWindowState(
    val windowState: WindowState,
    val mode: WindowSizeMode,
    val extraWidth: Dp = 0.dp,
    val extraHeight: Dp = 0.dp
) {
    @Composable
    fun Container(
        modifier: Modifier = Modifier,
        content: @Composable () -> Unit
    ) {
        val density = LocalDensity.current
        var measuredContentSize by remember { mutableStateOf<DpSize?>(null) }
        var lastRequestedSize by remember { mutableStateOf<DpSize?>(null) }

        LaunchedEffect(
            measuredContentSize,
            mode,
            extraWidth,
            extraHeight
        ) {
            if (mode is WindowSizeMode.Fixed) return@LaunchedEffect
            val contentSize = measuredContentSize ?: return@LaunchedEffect

            val targetSize = when (mode) {
                is WindowSizeMode.PreferredHeight -> DpSize(
                    width = mode.width,
                    height = (contentSize.height + extraHeight).coerceInRange(
                        mode.minHeight,
                        mode.maxHeight
                    )
                )

                is WindowSizeMode.PreferredWidth -> DpSize(
                    width = (contentSize.width + extraWidth).coerceInRange(
                        mode.minWidth,
                        mode.maxWidth
                    ),
                    height = mode.height
                )

                /*is WindowSizeMode.Unconstrained -> DpSize(
                    width = (contentSize.width + extraWidth).coerceInRange(mode.minWidth, mode.maxWidth),
                    height = (contentSize.height + extraHeight).coerceInRange(mode.minHeight, mode.maxHeight)
                )*/

                is WindowSizeMode.Fixed -> return@LaunchedEffect
            }

            val currentSize = windowState.size
            val widthDiff = abs(currentSize.width.value - targetSize.width.value)
            val heightDiff = abs(currentSize.height.value - targetSize.height.value)

            if (lastRequestedSize != targetSize && (widthDiff > 0.5f || heightDiff > 0.5f)) {
                lastRequestedSize = targetSize
                windowState.size = targetSize
                /*windowState.requestSize {
                    contentToWindowSize(targetSize)
                }*/
            }
        }

        val sizeModifier = when (mode) {
            is WindowSizeMode.PreferredHeight -> Modifier
                .fillMaxWidth()
                .wrapContentHeight(unbounded = true)

            is WindowSizeMode.PreferredWidth -> Modifier
                .wrapContentWidth(unbounded = true)
                .fillMaxHeight()

            /*is WindowSizeMode.Unconstrained -> Modifier
                .wrapContentSize(unbounded = true)*/

            is WindowSizeMode.Fixed -> Modifier.fillMaxSize()
        }

        Box(
            modifier = modifier
                .then(sizeModifier)
                .then(
                    if (mode is WindowSizeMode.Fixed) {
                        Modifier
                    } else {
                        Modifier.onSizeChanged { size ->
                            val dpSize = with(density) {
                                DpSize(size.width.toDp(), size.height.toDp())
                            }
                            if (measuredContentSize != dpSize) {
                                measuredContentSize = dpSize
                            }
                        }
                    }
                )
        ) {
            content()
        }
    }
}

@Composable
fun rememberAutoSizeWindowState(
    mode: WindowSizeMode,
    initialPlacement: WindowPlacement = WindowPlacement.Floating,
    initiallyMinimized: Boolean = false,
    extraWidth: Dp = 0.dp,
    extraHeight: Dp = 0.dp
): AutoSizeWindowState {
    val windowState = rememberWindowState(
        placement = initialPlacement,
    )

    return remember(windowState, mode, extraWidth, extraHeight) {
        AutoSizeWindowState(
            windowState = windowState,
            mode = mode,
            extraWidth = extraWidth,
            extraHeight = extraHeight
        )
    }
}

private fun Dp.coerceInRange(min: Dp, max: Dp): Dp {
    var result = this
    if (min.isSpecified && min.value.isFinite() && result < min) {
        result = min
    }
    if (max.isSpecified && max.value.isFinite() && result > max) {
        result = max
    }
    return result
}
*/