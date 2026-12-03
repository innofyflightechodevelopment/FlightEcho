package com.innofy.flightecho.persistence.converters

import androidx.room3.ColumnTypeConverter
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.DurationUnit

class DurationTypeConverter {
    @ColumnTypeConverter
    fun fromDuration(duration: Duration?): Double? {
        return duration?.toDouble(DurationUnit.SECONDS)
    }

    @ColumnTypeConverter
    fun toDuration(seconds: Double?): Duration? {
        return seconds?.seconds
    }
}