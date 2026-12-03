package com.innofy.flightecho.flight.frame

import com.innofy.flightecho.flight.core.ObjectInfo
import com.innofy.flightecho.persistence.dto.FrameWithObject

class ObjectSource(
    val trackingId: Int,
    val profileId: String,
    val objectInfo: ObjectInfo,
    var startTime: Double
) {
    private val windows = mutableMapOf<Int, MutableList<FrameWithObject>>()
    private val frameIds = mutableSetOf<Long>()

    val windowSize get() = windows.size
    val frameSize get() = windows.values.sumOf { it.size }

    fun addFrame(window: Int, newFrame: FrameWithObject) {
        if (!frameIds.add(newFrame.frame.id)) return

        val frames = windows.getOrPut(window) {
            mutableListOf()
        }

        frames.add(newFrame)
    }

    fun trimBefore(window: Int) {
        windows.keys.removeAll { it < window }
    }

    fun clear() {
        windows.clear()
        frameIds.clear()
    }
}