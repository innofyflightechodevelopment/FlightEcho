package com.innofy.flightecho.utils

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

suspend fun <T> retryWithBackoff(
    maxRetries: Int = 5,
    initialDelay: Duration = 1.seconds,
    maxDelay: Duration = 30.seconds,
    block: suspend () -> T
): T {
    require(maxRetries > 0) { "maxRetries must be greater than 0" }
    require(initialDelay > Duration.ZERO) { "initialDelay must be positive" }
    require(maxDelay >= initialDelay) { "maxDelay must be >= initialDelay" }

    var currentDelay = initialDelay

    repeat(maxRetries) { attempt ->
        try {
            return block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (attempt == maxRetries - 1) {
                throw e
            }

            delay(currentDelay)
            currentDelay = (currentDelay * 2).coerceAtMost(maxDelay)
        }
    }

    error("Unreachable")
}

suspend fun <T> retryForeverWithBackoff(
    initialDelay: Duration = 1.seconds,
    maxDelay: Duration = 30.seconds,
    block: suspend () -> T
): T {
    require(initialDelay > Duration.ZERO) { "initialDelay must be positive" }
    require(maxDelay >= initialDelay) { "maxDelay must be >= initialDelay" }

    var currentDelay = initialDelay

    while (true) {
        try {
            return block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            delay(currentDelay)
            currentDelay = (currentDelay * 2).coerceAtMost(maxDelay)
        }
    }
}