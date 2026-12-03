package com.innofy.flightecho.persistence.entities

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import kotlin.time.Duration

@Entity(
    tableName = "objects",
    foreignKeys = [
        ForeignKey(
            entity = FlightEntity::class,
            parentColumns = ["id"],
            childColumns = ["flightId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(
            value = ["flightId", "trackingId"],
            unique = true
        )
    ]
)
data class ObjectEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val flightId: Long,
    val trackingId: Int,
    val startTime: Duration,
    val isUser: Boolean,
    val profileId: String,
    val category: String? = null,
    val modelName: String? = null,
    val tailNumber: String? = null,
    val flightNumber: String? = null,
)