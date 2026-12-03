package com.innofy.flightecho.flight.frame

import com.innofy.flightecho.flight.behaviors.TrackerStore
import com.innofy.flightecho.flight.core.BinaryWriter
import com.innofy.flightecho.flight.core.readDouble
import com.innofy.flightecho.flight.core.toInterpolation
import com.innofy.flightecho.flight.profile.Profile
import com.innofy.flightecho.flight.profile.VariableConfig
import com.innofy.flightecho.flight.session.SessionState
import kotlin.time.Duration

object FrameInterpolator {
    private data class Node(
        val config: VariableConfig,
        val parent: VariableConfig.VariableList?
    )

    fun interpolate(
        session: SessionState,
        profile: Profile,
        trackingId: Int,
        time: Duration,
        frames: List<FrameRuntime>
    ): ByteArray {
        val position = FramePosition.find(time, frames)
        val position0 = (position - 1).coerceAtLeast(0)
        val position1 = position
        val position2 = (position + 1).coerceAtMost(frames.size - 1)
        val position3 = (position + 2).coerceAtMost(frames.size - 1)

        val t1 = frames[position1].timestamp
        val t2 = frames[position2].timestamp

        val alpha = if (t2 != t1) {
            Math.clamp((time - t1) / (t2 - t1), 0.0, 1.0)
        } else {
            0.0
        }

        val frame0 = frames[position0]
        val frame1 = frames[position1]
        val frame2 = frames[position2]
        val frame3 = frames[position3]

        val writer = BinaryWriter(profile.writeDataSize)
        val queue = ArrayDeque<Node>()
        queue.add(Node(profile.variables, null))

        var index = 0

        while (queue.isNotEmpty()) {
            val node = queue.removeFirst()

            when (val config = node.config) {
                is VariableConfig.Variable -> {
                    val offset = index * 8

                    index++

                    val value0 = frame0.payload.readDouble(offset)
                    val value1 = frame1.payload.readDouble(offset)
                    val value2 = frame2.payload.readDouble(offset)
                    val value3 = frame3.payload.readDouble(offset)

                    val interpolation = config.interpolation ?: node.parent?.interpolation

                    val interpolatedValue = interpolation?.toInterpolation()
                        ?.apply(value0, value1, value2, value3, alpha)
                        ?: value1

                    if (config.tracker) {
                        session.registry.get<TrackerStore>()
                            ?.update(trackingId, config.name, interpolatedValue)

                        continue
                    }

                    if (config.isReadOnly)
                        continue

                    writer.writeDouble(interpolatedValue)
                }

                is VariableConfig.VariableList -> {
                    config.variables.forEach {
                        queue.add(Node(it, config))
                    }
                }
            }
        }

        return writer.bytes
    }
}