package com.innofy.flightecho.flight.frame

import com.innofy.flightecho.flight.core.FlightInfo
import com.innofy.flightecho.flight.core.ObjectInfo
import com.innofy.flightecho.flight.core.PositionInfo
import kotlin.time.Duration

data class FrameRuntime(
    val id: Long,
    val trackingId: Int,
    val profileId: String,
    val frameInfo: FrameInfo,
    val objectInfo: ObjectInfo,
    val positionInfo: PositionInfo,
    val flightInfo: FlightInfo,
    val payload: ByteArray,
    val startTime: Duration = Duration.ZERO,
    val timestamp: Duration = Duration.ZERO
) {
    constructor(
        trackingId: Int,
        profileId: String,
        frameInfo: FrameInfo,
        objectInfo: ObjectInfo,
        positionInfo: PositionInfo,
        flightInfo: FlightInfo,
        payload: ByteArray,
        startTime: Duration = Duration.ZERO,
        timestamp: Duration = Duration.ZERO
    ) : this(
        0,
        trackingId,
        profileId,
        frameInfo,
        objectInfo,
        positionInfo,
        flightInfo,
        payload,
        startTime,
        timestamp
    )
}