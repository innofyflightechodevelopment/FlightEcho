package com.innofy.flightecho.persistence.dto

import androidx.room3.Embedded
import com.innofy.flightecho.persistence.entities.FrameEntity

data class FrameWithTracking(
    val trackingId: Int,
    @Embedded
    val frame: FrameEntity
)