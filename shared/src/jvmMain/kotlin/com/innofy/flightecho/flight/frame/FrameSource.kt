package com.innofy.flightecho.flight.frame

import com.innofy.flightecho.flight.core.ObjectInfo
import com.innofy.flightecho.flight.core.PositionInfo
import kotlin.concurrent.Volatile
import kotlin.time.Duration

class FrameSource {
    @Volatile
    private var snapshot = FrameSnapshot.EMPTY

    val groupSize get() = snapshot.groups.size
    val totalFrames get() = snapshot.groups.sumOf { it.frames.size }

    fun publish(buffer: FrameBuffer) {
        snapshot = buffer.toSnapshot()
    }

    fun clear() {
        snapshot = FrameSnapshot.EMPTY
    }

    fun processFrame(time: Duration, callback: (FrameGroupSnapshot) -> Unit) {
        snapshot.groups.forEach { group ->
            if (time < group.frames.first().timestamp || time > group.frames.last().timestamp)
                return@forEach

            callback(group)
        }
    }
}

internal data class FrameSnapshot(
    val groups: List<FrameGroupSnapshot>,
) {
    companion object {
        val EMPTY = FrameSnapshot(emptyList())
    }
}

data class FrameGroupSnapshot(
    val trackingId: Int,
    val profileId: String,
    val objectInfo: ObjectInfo,
    val positionInfo: PositionInfo,
    val startTime: Duration,
    val frames: List<FrameRuntime>
)