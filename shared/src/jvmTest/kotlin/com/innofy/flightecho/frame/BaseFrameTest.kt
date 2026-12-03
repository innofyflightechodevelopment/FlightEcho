package com.innofy.flightecho.frame

import com.innofy.flightecho.flight.core.ObjectInfo
import com.innofy.flightecho.flight.frame.FrameRuntime
import com.innofy.flightecho.flight.frame.FrameStore
import com.innofy.flightecho.persistence.LogbookDatabase
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.BeforeTest

abstract class BaseFrameTest(protected val database: LogbookDatabase) {
    companion object {
        val OBJECTS = listOf("TUR123" to "TK123", "TUR456" to "TK456", "TUR789" to "TK789")
    }

    protected lateinit var frameStore: FrameStore

    @BeforeTest
    fun setup() {
        startKoin {
            modules(module {
                single { database }
            })
        }

        frameStore = FrameStore()
    }

    @AfterTest
    fun tearDown() {
        stopKoin()
        database.close()
    }

    protected fun createDumpFrame(
        trackingId: Int = 0,
        timestamp: Double = 0.0,
        profileId: String = "Test_1.0"
    ): FrameRuntime {
        return FrameRuntime(
            trackingId = trackingId,
            profileId = profileId,
            objectInfo = createDumpObject(
                atcId = OBJECTS[trackingId].first,
                flightNumber = OBJECTS[trackingId].second
            ),
            timestamp = timestamp,
            bytes = ByteArray(80)
        )
    }

    protected fun createDumpObject(
        isUser: Boolean = true,
        category: String? = "Airplane",
        title: String? = "A320",
        atcId: String? = "TUR123",
        flightNumber: String? = "TK123"
    ): ObjectInfo {
        return ObjectInfo(
            isUser = isUser,
            category = category,
            title = title,
            atcId = atcId,
            flightNumber = flightNumber
        )
    }
}