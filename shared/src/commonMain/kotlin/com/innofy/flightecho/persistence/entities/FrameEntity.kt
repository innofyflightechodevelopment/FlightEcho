package com.innofy.flightecho.persistence.entities

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import kotlin.time.Duration

@Entity(
    tableName = "frames",
    foreignKeys = [
        ForeignKey(
            entity = ObjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["objectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["flightId", "simTime", "id"]),
        Index(value = ["objectId", "simTime"])
    ]
)
data class FrameEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val flightId: Long,
    val objectId: Long,
    val simTime: Duration = Duration.ZERO,
    val simRate: Double = 0.0,
    val zuluTime: Duration = Duration.ZERO,
    val zuluDayOfYear: Double = 0.0,
    val zuluYear: Double = 0.0,
    val latitude: Double,
    val longitude: Double,
    val altitude: Double,
    val pitch: Double,
    val bank: Double,
    val heading: Double,
    val onGround: Boolean,
    val airspeed: Int,
    val closestAirport: String? = null,
    val payload: ByteArray
)