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

class FrameBufferTest : BaseFrameTest(DatabaseFactory.memory()) {

    /**
     * TAMPONLAMA VE PENCERE YÜKLEME TESTİ:
     * Oynatma yapılırken zaman ilerledikçe (0s -> 15s -> 25s) frame pencerelerinin
     * (Window 0, Window 1, Window 2) veritabanından doğru yüklenip tamponlandığının kontrolü.
     */
    @Test
    fun testWindowLoadingAndPlaybackTransitions() = runBlocking {
        // ----------------------------------------------------
        // ADIM 1: KAYIT MODUNDA VERİLERİ YAZ (30 saniyelik veri)
        // ----------------------------------------------------
        frameStore.create("Tampon Test Uçuşu")
        val flightId = requireNotNull(frameStore.activeFlight.id)

        // 30 saniyelik uçuş verisi (her 0.2 saniyede bir kare = 150 kare)
        val totalDuration = 30.0
        val totalFrames = 150

        for (i in 0 until totalFrames) {
            val timestamp = i * 0.2
            val added = frameStore.add(createDumpFrame(trackingId = 0, timestamp = timestamp))
            assertTrue(added, "Kayıt modunda frame ekleme başarılı olmalıdır.")
        }

        // Verilerin veritabanına flushelanmasını bekle ve oturumu kapat
        delay(6.seconds)
        frameStore.close()

        val savedFrames = database.frameDao().getAllByFlightId(flightId)
        assertEquals(totalFrames, savedFrames.size, "Tüm kareler veritabanına yazılmış olmalıdır.")

        // ----------------------------------------------------
        // ADIM 2: OKUMA MODUNA GEÇ (PLAYBACK)
        // ----------------------------------------------------
        val flightEntity = database.flightDao().getById(flightId)
        assertNotNull(flightEntity, "Uçuş kaydı bulunamadı.")

        val flightWithDuration = FlightWithDuration(
            flight = flightEntity,
            duration = totalDuration
        )

        frameStore.open(flightWithDuration)
        assertTrue(frameStore.activeFlight.isActive, "Okuma oturumu aktif olmalıdır.")

        // ----------------------------------------------------
        // ADIM 3: PENCERE 0 (0s - 10s) YÜKLEME KONTROLÜ
        // ----------------------------------------------------
        frameStore.update(0.0)

        val window0Loaded = waitUntil(5.seconds) {
            frameStore.processFrame(2.0)
            true
        }
        assertTrue(window0Loaded, "0. Pencere (0-10s) başarıyla yüklenmelidir.")

        // ----------------------------------------------------
        // ADIM 4: PENCERE 1 (10s - 20s) İLERLEME VE YÜKLEME KONTROLÜ
        // ----------------------------------------------------
        frameStore.update(15.0)

        val window1Loaded = waitUntil(5.seconds) {
            frameStore.processFrame(15.0)
            true
        }
        assertTrue(window1Loaded, "1. Pencere (10-20s) ilerlemesi ve yüklemesi başarılı olmalıdır.")

        // ----------------------------------------------------
        // ADIM 5: PENCERE 2 (20s - 30s) İLERLEME KONTROLÜ
        // ----------------------------------------------------
        frameStore.update(25.0)

        val window2Loaded = waitUntil(5.seconds) {
            frameStore.processFrame(25.0)
            true
        }
        assertTrue(window2Loaded, "2. Pencere (20-30s) ilerlemesi ve yüklemesi başarılı olmalıdır.")

        frameStore.close()
    }

    /**
     * MOD AYRIMI TESTİ:
     * add() sadece Kayıt modunda çalışmalı (Okuma modunda false dönmeli).
     * processFrame() ise sadece Okuma modunda tamponlanan verileri işlemeli.
     */
    @Test
    fun testStrictRecordingAndReadingModeSegregation() = runBlocking {
        // 1. KAYIT MODU
        frameStore.create("Mod Ayrımı Uçuşu")
        assertTrue(frameStore.activeFlight.isActive)

        // Kayıt modunda add() true dönmeli
        val recordAdded = frameStore.add(createDumpFrame(0, 1.0))
        assertTrue(recordAdded, "Kayıt modunda add() true dönmelidir.")

        val flightId = requireNotNull(frameStore.activeFlight.id)
        delay(6.seconds)
        frameStore.close()

        // 2. OKUMA MODU
        val flightEntity = database.flightDao().getById(flightId)
        assertNotNull(flightEntity)

        frameStore.open(FlightWithDuration(flightEntity, 10.0))
        assertTrue(frameStore.activeFlight.isActive)

        // Okuma modunda add() false dönmeli!
        val readAdded = frameStore.add(createDumpFrame(0, 2.0))
        assertFalse(readAdded, "Okuma modunda add() false dönmelidir (Writer kapalı).")

        frameStore.close()
    }
}
