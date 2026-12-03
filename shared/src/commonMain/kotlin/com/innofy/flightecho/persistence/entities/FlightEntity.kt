package com.innofy.flightecho.persistence.entities

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "flights")
data class FlightEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String? = null,
    val profileId: String? = null
)