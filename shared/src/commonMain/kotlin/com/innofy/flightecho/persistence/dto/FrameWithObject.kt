package com.innofy.flightecho.persistence.dto

import androidx.room3.Embedded
import com.innofy.flightecho.persistence.entities.FrameEntity
import com.innofy.flightecho.persistence.entities.ObjectEntity

data class FrameWithObject(
    @Embedded
    val frame: FrameEntity,

    @Embedded(prefix = "object_")
    val obj: ObjectEntity,

    val duration: Double
)