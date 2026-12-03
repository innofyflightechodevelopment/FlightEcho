package com.innofy.flightecho.flight.core

import kotlin.time.Duration

class SimTimer(val interval: Duration) {
    private var lastRunTime: Duration = Duration.ZERO

    fun shouldRun(currentSimTime: Duration): Boolean {
        if (currentSimTime - lastRunTime >= interval) {
            lastRunTime = currentSimTime
            return true
        }

        return false
    }

    fun reset() {
        lastRunTime = Duration.ZERO
    }
}