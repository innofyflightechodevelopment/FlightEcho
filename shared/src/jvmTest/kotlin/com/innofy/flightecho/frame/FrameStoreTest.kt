package com.innofy.flightecho.frame

import com.innofy.flightecho.utils.waitUntil
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class FrameStoreTest : BaseFrameTest(DatabaseFactory.memory()) {
    @Test
    fun testExclusiveModeSwitch() = runBlocking {
        // 1. Kayıt Modunu Başlat (Create)
        frameStore.create("Kayıt Oturumu")

        assertTrue(
            frameStore.activeFlight.isActive,
            "Uçuş aktif olmadı! flightId: ${frameStore.activeFlight.id}, flightName: ${frameStore.activeFlight.name}"
        )

        // Kayıt modundayken add() başarılı olmalı
        val addedInRecordMode = frameStore.add(createDumpFrame(0, 1.0))
        assertTrue(addedInRecordMode, "Kayıt modunda add() başarılı olmalıdır.")

        val currentFlight = database.flightDao().getById(frameStore.activeFlight.id!!)
        assertNotNull(currentFlight, "Aktif uçuş veritabanında mevcut olmalı.")

        // 2. Okuma Moduna Geç (Open) -> Kayıt oturumu durdurulmalı!
        val flightWithDuration = FlightWithDuration(flight = currentFlight, duration = 10.0)
        frameStore.open(flightWithDuration)
        waitUntil(5.seconds) { frameStore.activeFlight.isActive }

        // Okuma modundayken add() çağrısı başarısız olmalı (Writer kapalı)
        val addedInReadMode = frameStore.add(createDumpFrame(0, 2.0))
        assertFalse(
            addedInReadMode,
            "Okuma modundayken add() çağrısı başarısız olmalıdır (Writer kapalı)."
        )

        // 3. Tekrar Kayıt Moduna Geç (Create) -> Okuma oturumu durdurulmalı!
        frameStore.create("Yeni Kayıt Oturumu")
        waitUntil(5.seconds) { frameStore.activeFlight.isActive }

        val addedInNewRecordMode = frameStore.add(createDumpFrame(0, 3.0))
        assertTrue(
            addedInNewRecordMode,
            "Tekrar kayıt moduna geçildiğinde add() başarılı olmalıdır."
        )

        frameStore.close()
    }

    @Test
    fun testFramesFlushedToDatabase() = runBlocking {
        frameStore.create("Uçuş 1")

        assertTrue(
            frameStore.activeFlight.isActive,
            "Uçuş aktif olmadı! flightId: ${frameStore.activeFlight.id}, flightName: ${frameStore.activeFlight.name}"
        )

        assertEquals(1, frameStore.activeFlight.id, "Uçuş numarası geçersiz!")

        (0 until 50).map { index ->
            createDumpFrame(0, index * 1.0)
        }.forEach { frame ->
            val added = frameStore.add(frame)

            assertTrue(added, "Frame kanala başarıyla eklenemedi!")
        }

        delay(7.seconds)

        val flights = database.flightDao().getAll()

        assertEquals(1, flights.size, "Uçuş sayısı geçersiz!")

        val frames = database.frameDao().getAllByFlightId(1)

        assertEquals(50, frames.size, "Tüm frameler veritabanına yazılamadı!")

        frameStore.close()
    }

    @Test
    fun testFramesFlushedToDatabase2() = runBlocking {
        frameStore.create("Uçuş 2")

        assertTrue(
            frameStore.activeFlight.isActive,
            "Uçuş aktif olmadı! flightId: ${frameStore.activeFlight.id}, flightName: ${frameStore.activeFlight.name}"
        )

        assertEquals(1, frameStore.activeFlight.id, "Uçuş numarası geçersiz!")

        (0 until 3).forEach { trackingId ->
            (0 until 50).map { index ->
                createDumpFrame(trackingId, index * 1.0)
            }.forEach { frame ->
                val added = frameStore.add(frame)

                assertTrue(added, "Frame kanala başarıyla eklenemedi!")
            }
        }

        delay(7.seconds)

        val flights = database.flightDao().getAll()

        assertEquals(1, flights.size, "Uçuş sayısı geçersiz!")

        val objects = database.objectDao().getAll()

        assertEquals(3, objects.size, "Tüm objeler veritabanına yazılamadı")

        (1 until 4).forEach { trackingId ->
            val frames = database.frameDao().getAllByObjectId(trackingId.toLong())

            assertEquals(
                50,
                frames.size,
                "$trackingId numaralı objenin tüm frameleri veritabanına yazılamadı!"
            )
        }

        frameStore.close()
    }
}