package com.innofy.flightecho.utils

import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

suspend fun waitUntil(
    timeout: Duration,
    pollInterval: Duration = 20.milliseconds,
    condition: () -> Boolean
): Boolean {
    return withTimeoutOrNull(timeout) {
        while (!condition()) {
            delay(pollInterval)
        }
        true
    } ?: false
}