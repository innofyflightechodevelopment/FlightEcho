package com.innofy.flightecho.utils

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.window.WindowState
import kotlin.math.abs

@Composable
fun GrowDownwardContainer(
    windowState: WindowState,
    fixedWidth: Dp,
    minHeight: Dp = 140.dp,
    extraHeight: Dp = 48.dp,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    var targetHeight by remember { mutableStateOf<Dp?>(null) }

    LaunchedEffect(targetHeight) {
        val nextHeight = (targetHeight ?: return@LaunchedEffect).coerceAtLeast(minHeight)
        val widthDiff = abs(windowState.size.width.value - fixedWidth.value)
        val heightDiff = abs(windowState.size.height.value - nextHeight.value)

        if (widthDiff > 0.1f || heightDiff > 0.1f)
            windowState.size = DpSize(width = fixedWidth, height = nextHeight)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight(unbounded = true)
            .onSizeChanged { size ->
                targetHeight = with(density) { size.height.toDp() + extraHeight }
            }
    ) {
        content()
    }
}