package com.innofy.flightecho.persistence

import androidx.room3.ColumnTypeConverters
import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import com.innofy.flightecho.persistence.converters.DurationTypeConverter
import com.innofy.flightecho.persistence.dao.FlightDao
import com.innofy.flightecho.persistence.dao.FrameDao
import com.innofy.flightecho.persistence.dao.ObjectDao
import com.innofy.flightecho.persistence.entities.FlightEntity
import com.innofy.flightecho.persistence.entities.FrameEntity
import com.innofy.flightecho.persistence.entities.ObjectEntity

@Database(
    entities = [
        FlightEntity::class,
        ObjectEntity::class,
        FrameEntity::class
    ],
    version = 1,
    exportSchema = true
)
@ConstructedBy(LogbookDatabaseConstructor::class)
@ColumnTypeConverters(DurationTypeConverter::class)
abstract class LogbookDatabase : RoomDatabase() {
    abstract fun flightDao(): FlightDao
    abstract fun objectDao(): ObjectDao
    abstract fun frameDao(): FrameDao
}

expect object LogbookDatabaseConstructor : RoomDatabaseConstructor<LogbookDatabase> {
    override fun initialize(): LogbookDatabase
}