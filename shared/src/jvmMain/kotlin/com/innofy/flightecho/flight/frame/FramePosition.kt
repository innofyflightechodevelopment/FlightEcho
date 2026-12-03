package com.innofy.flightecho.flight.frame

import kotlin.time.Duration

object FramePosition {
    fun find(time: Duration, frames: List<FrameRuntime>): Int {
        if (frames.size <= 1) return 0

        var low = 0
        var high = frames.size - 1

        while (low <= high) {
            val mid = low + ((high - low) shr 1)
            val midTime = frames[mid].timestamp

            if (midTime < time)
                low = mid + 1
            else
                high = mid - 1
        }

        val maxIndex = (frames.size - 2).coerceAtLeast(0)

        return Math.clamp(high.toLong(), 0, maxIndex.toLong()).toInt()
    }
}