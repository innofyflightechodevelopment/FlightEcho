package com.innofy.flightecho.persistence

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import java.io.File

object DatabaseFactory {
    fun createLogbookDatabase(): LogbookDatabase {
        val documentsDirectory = File(
            System.getProperty("user.home"),
            "Documents"
        )

        val appDirectory = File(
            documentsDirectory,
            "FlightEcho Logbook V5"
        )

        if (!appDirectory.exists())
            appDirectory.mkdirs()

        val databaseFile = File(appDirectory, "logbook.db")

        return Room.databaseBuilder<LogbookDatabase>(databaseFile.absolutePath)
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
    }
}