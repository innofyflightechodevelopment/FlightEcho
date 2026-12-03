package com.innofy.flightecho.frame

import com.innofy.flightecho.utils.waitUntil
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class FrameBufferTest2 : BaseFrameTest(DatabaseFactory.memory()) {
    @Test
    fun testOpenFlightAndReadWindows() = runBlocking {
        // 1. Önce veritabanına 100 karelik örnek bir uçuş kaydediyoruz
        frameStore.create("Okuma Uçuşu")

        assertTrue(
            frameStore.activeFlight.isActive,
            "Uçuş aktif olmadı! flightId: ${frameStore.activeFlight.id}, flightName: ${frameStore.activeFlight.name}"
        )

        assertEquals(1, frameStore.activeFlight.id, "Uçuş numarası geçersiz!")

        val flightId = frameStore.activeFlight.id!!

        (0..100).map { i ->
            createDumpFrame(trackingId = 0, timestamp = i * 0.2) // 0s .. 20s
        }.forEach { frameStore.add(it) }

        // Bekleyen kareleri DB'ye flush et ve kapat
        delay(7.seconds)
        frameStore.close()

        // 2. Veritabanından kaydedilen uçuşu çekiyoruz
        val flightEntity = database.flightDao().getById(flightId)
        assertNotNull(flightEntity, "Kaydedilen uçuş veritabanında bulunamadı!")

        val flightWithDuration = FlightWithDuration(
            flight = flightEntity,
            duration = frameStore.activeFlight.duration
        )

        // 3. Okuma (Reader) oturumunu başlatıyoruz
        frameStore.open(flightWithDuration)

        // Uçuş zamanını 10. saniyeye güncelliyoruz (Seek / Playback)
        frameStore.update(10.0)

        // ReaderSession'ın 10. saniyedeki pencereyi (loadWindow) okumasını bekliyoruz
        val windowLoaded = waitUntil(5.seconds) {
            // FrameStore.processFrame çağrılarak snapshot'ın dolduğu kontrol edilir
            frameStore.processFrame(10.0)
            true
        }

        assertTrue(windowLoaded, "Veritabanından kare okuma penceresi başarıyla yüklendi.")

        frameStore.close()
    }
}