package com.innofy.flightecho.frame

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.innofy.flightecho.persistence.LogbookDatabase
import kotlinx.coroutines.Dispatchers
import java.io.File

object DatabaseFactory {
    fun memory(): LogbookDatabase {
        return Room.inMemoryDatabaseBuilder<LogbookDatabase>()
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
    }

    fun file(): LogbookDatabase {
        val databaseFile = File("test", "logbook.db")

        return Room.databaseBuilder<LogbookDatabase>(databaseFile.absolutePath)
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
    }
}