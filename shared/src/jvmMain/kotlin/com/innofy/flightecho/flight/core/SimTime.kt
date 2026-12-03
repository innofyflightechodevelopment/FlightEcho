package com.innofy.flightecho.flight.core

import kotlin.time.Duration

fun Duration.formatSimTime(): String {
    return toComponents { hours, minutes, seconds, _ ->
        val h = hours.coerceAtLeast(0L).toString().padStart(2, '0')
        val m = minutes.toString().padStart(2, '0')
        val s = seconds.toString().padStart(2, '0')
        "$h:$m:$s"
    }
}