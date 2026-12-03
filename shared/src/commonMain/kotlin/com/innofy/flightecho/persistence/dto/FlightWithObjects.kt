package com.innofy.flightecho.persistence.dto

import androidx.room3.Embedded
import androidx.room3.Relation
import com.innofy.flightecho.persistence.entities.FlightEntity
import com.innofy.flightecho.persistence.entities.ObjectEntity
import kotlin.time.Duration

data class FlightWithObjects(
    @Embedded
    val flight: FlightEntity,

    @Relation(
        parentColumns = ["id"],
        entityColumns = ["flightId"]
    )
    val objects: List<ObjectEntity>,

    val duration: Duration = Duration.ZERO,
    val departureAirport: String? = null,
    val arrivalAirport: String? = null
)