package com.innofy.flightecho.flight.logbook

import com.innofy.flightecho.flight.frame.FrameRuntime
import com.innofy.flightecho.persistence.dto.FlightWithObjects
import com.innofy.flightecho.persistence.entities.FlightEntity
import kotlin.time.Duration

sealed interface ActiveFlight {
    data object Empty : ActiveFlight {
        override val isActive = false
        override val name = "Empty"
        override val duration = Duration.ZERO
    }

    data class Active(
        val id: Long,
        override val name: String? = null,
        val profileId: String? = null,
        val startTime: Duration = Duration.ZERO,
        override val duration: Duration = Duration.ZERO,
        val frameCount: Long = 0,
        val departureAirport: String? = null,
        val arrivalAirport: String? = null
    ) : ActiveFlight {
        override val isActive = true

        fun inform(frame: FrameRuntime): Active {
            if (!frame.objectInfo.isUser) return this

            val newStartTime = if (frameCount == 0L) {
                frame.frameInfo.simTime
            } else {
                startTime
            }

            val airport = frame.flightInfo.closestAirport.takeIf { !it.isNullOrBlank() }
            val newDepartureAirport = departureAirport ?: airport
            val newArrivalAirport = airport ?: arrivalAirport

            return copy(
                startTime = newStartTime,
                duration = frame.frameInfo.simTime - newStartTime,
                frameCount = frameCount + 1,
                departureAirport = newDepartureAirport,
                arrivalAirport = newArrivalAirport
            )
        }
    }

    val isActive: Boolean
    val name: String?
    val duration: Duration

    companion object {
        fun create(flight: FlightEntity): Active {
            return Active(
                id = flight.id,
                name = flight.name,
                profileId = flight.profileId
            )
        }

        fun create(flight: FlightWithObjects): Active {
            return Active(
                id = flight.flight.id,
                name = flight.flight.name,
                profileId = flight.flight.profileId,
                duration = flight.duration,
                departureAirport = flight.departureAirport,
                arrivalAirport = flight.arrivalAirport
            )
        }
    }
}

/*data class ActiveFlight(
    val id: Long = -1,
    val name: String? = null,
    val startTime: Double = 0.0,
    val duration: Double = 0.0,
    val frameCount: Long = 0,
    val isActive: Boolean = false
) {
    fun inform(frame: FrameRuntime): ActiveFlight {
        if (!frame.objectInfo.isUser) return this

        val newStartTime = if (frameCount == 0L) {
            frame.timestamp
        } else {
            startTime
        }

        return copy(
            startTime = newStartTime,
            duration = frame.timestamp - newStartTime,
            frameCount = frameCount + 1
        )
    }

    fun create(flight: FlightEntity): ActiveFlight {
        return copy(
            id = flight.id,
            name = flight.name,
            isActive = true
        )
    }

    fun create(flight: FlightWithObjects): ActiveFlight {
        return copy(
            id = flight.flight.id,
            name = flight.flight.name,
            duration = flight.duration,
            isActive = true
        )
    }

    fun clear() = ActiveFlight()
}*/

/*data class ActiveFlight(
    val sources: HashMap<Int, FrameSource> = hashMapOf()
) {
    val duration: Double
        get() {
            if (sources.isEmpty())
                return 0.0

            if (getUserFrames() == null)
                return 0.0

            return getUserFrames()!!.duration
        }

    fun addFrame(frame: FlightFrame) {
        sources.getOrPut(frame.id) {
            FrameSource(frame.id, frame.profileInfo, frame.objectInfo)
        }.addFrame(frame)
    }

    fun getUserFrames(): FrameSource? {
        return sources.values.firstOrNull { it.objectInfo.isUser }
    }
}

data class FrameSource(
    val id: Int,
    val profileInfo: ProfileInfo,
    val objectInfo: ObjectInfo,
    var startTime: Double = 0.0,
    val frames: ArrayList<FrameRuntime> = arrayListOf()
) {
    val duration: Double
        get() {
            if (frames.isEmpty())
                return 0.0

            return frames.last().timestamp - frames.first().timestamp
        }

    fun addFrame(frame: FlightFrame) {
        val timestamp = frame.bytes.readDouble(0)

        if (frames.isEmpty())
            startTime = timestamp

        frames.add(FrameRuntime(timestamp - startTime, frame.bytes))
    }
}*/