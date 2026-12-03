package com.innofy.flightecho.utils

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.isSpecified

fun Dp.coerceInRange(min: Dp, max: Dp): Dp {
    var result = this

    if (min.isSpecified && min.value.isFinite() && result < min) {
        result = min
    }
    if (max.isSpecified && max.value.isFinite() && result > max) {
        result = max
    }
    
    return result
}