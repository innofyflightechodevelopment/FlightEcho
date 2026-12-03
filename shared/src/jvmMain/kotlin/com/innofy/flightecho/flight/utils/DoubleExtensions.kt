package com.innofy.flightecho.flight.utils

import java.util.Locale

fun Double.toFixed(decimals: Int = 2): String =
    "%.${decimals}f".format(Locale.US, this)

fun Float.toFixed(decimals: Int = 2): String =
    "%.${decimals}f".format(Locale.US, this)