package com.innofy.flightecho.flight.frame

import kotlin.time.Duration

class FrameBuffer {
    private val frames = sortedMapOf<Int, MutableList<FrameRuntime>>()
    private val frameIds = mutableSetOf<Long>()

    val windowSize get() = frames.size
    val totalFrames get() = frames.values.sumOf { it.size }

    fun containsWindow(window: Int): Boolean {
        return frames.containsKey(window)
    }

    fun addFrames(window: Int, frames: List<FrameRuntime>) {
        frames.forEach { addFrame(window, it) }
    }

    fun addFrame(window: Int, frame: FrameRuntime) {
        if (!frameIds.add(frame.id)) return

        val frames = frames.getOrPut(window) {
            mutableListOf()
        }

        frames.add(frame)
    }

    fun trimBefore(minWindow: Int, maxWindow: Int) {
        val keysToRemove = frames.keys.filter { it !in minWindow..maxWindow }

        for (key in keysToRemove) {
            frames.remove(key)?.forEach { frame ->
                frameIds.remove(frame.id)
            }
        }
    }

    fun clear() {
        frames.clear()
        frameIds.clear()
    }

    internal fun toSnapshot(): FrameSnapshot {
        return FrameSnapshot(frames.values.flatten().groupBy {
            FrameGroupKey(
                trackingId = it.trackingId,
                profileId = it.profileId,
                startTime = it.startTime
            )
        }.map { (key, frames) ->
            val first = frames.first()

            FrameGroupSnapshot(
                trackingId = key.trackingId,
                profileId = key.profileId,
                objectInfo = first.objectInfo,
                positionInfo = first.positionInfo,
                startTime = key.startTime,
                frames = frames.map { it.copy(timestamp = it.frameInfo.simTime - key.startTime) }
            )
        })
    }

    private data class FrameGroupKey(
        val trackingId: Int,
        val profileId: String,
        val startTime: Duration
    )
}
