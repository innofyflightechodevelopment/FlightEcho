package com.innofy.flightecho.frame

import com.innofy.flightecho.utils.waitUntil
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlin.system.measureNanoTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class FramePerformanceTest : BaseFrameTest(DatabaseFactory.file()) {

    /**
     * GERÇEK ZAMANLI 60 Hz PERFORMANS VE CANLI SÜREÇ TAKİP TESTİ:
     * 1. KAYIT MODU: 60 Hz hızında 60 saniyelik (3,600 kare) uçuş kaydedilir ve DB'ye flush edilir.
     * 2. OKUMA MODU: Kaydedilen uçuş open() ile açılır.
     * 3. GERÇEK ZAMANLI OYNATMA: Saniyede 60 Hz (her 16ms'de bir kare) gerçek zamanlı hızda
     *    update(time) ve processFrame(time) çağrılarak 1 dakikalık oynatma süreci canlı takip edilir.
     */
    @Test
    fun test60HzRealtimePlaybackAndStress() = runBlocking {
        val totalSeconds = 60
        val fps = 60
        val totalFrames = totalSeconds * fps // 3,600 kare
        val dt = 1.0 / fps // ~0.0166 saniye

        // ----------------------------------------------------
        // ADIM 1: KAYIT MODU (RECORDING)
        // ----------------------------------------------------
        println("=== 1. KAYIT MODU BAŞLATILIYOR (3,600 Kare) ===")

        var flight = database.flightDao().getByName("60Hz Stres Uçuşu")

        if (flight == null) {
            flight = frameStore.create("60Hz Stres Uçuşu")

            assertTrue(frameStore.activeFlight.isActive, "Kayıt uçuşu aktif olmalı.")

            for (i in 0 until totalFrames) {
                val timestamp = i * dt
                val frame = createDumpFrame(trackingId = 0, timestamp = timestamp)
                val added = frameStore.add(frame)
                assertTrue(added, "Frame kanala eklenemedi: index $i")
            }

            println("Kareler kanala eklendi. Veritabanına flush edilmesi bekleniyor...")
            delay(6.seconds)
            frameStore.close()
        }

        val flightId = requireNotNull(flight!!.id)

        val dbFrames = database.frameDao().getAllByFlightId(flightId)
        assertEquals(
            totalFrames,
            dbFrames.size,
            "3,600 kare veritabanına eksiksiz yazılmış olmalıdır."
        )
        println("Kayıt başarıyla tamamlandı. Veritabanındaki kare sayısı: ${dbFrames.size}")

        // ----------------------------------------------------
        // ADIM 2: OKUMA MODU (PLAYBACK / READING)
        // ----------------------------------------------------
        println("\n=== 2. OKUMA MODU BAŞLATILIYOR (Playback Open) ===")
        val flightEntity = database.flightDao().getByIdWithObjects(flightId)
        assertNotNull(flightEntity, "Kayıtlı uçuş veritabanında bulunamadı.")

        frameStore.open(flightEntity)
        assertTrue(frameStore.activeFlight.isActive, "Okuma oturumu aktif olmalı.")

        // Arka plan readerLoop'un 0. pencereyi (loadWindow) DB'den yükleyip snapshot yayınlamasını bekle
        println("Tampon (Buffer) ilk pencereleri yüklüyor...")
        waitUntil(5.seconds) {
            frameStore.update(0.0)
            frameStore.processFrame(0.0)
            true
        }

        // ----------------------------------------------------
        // ADIM 3: GERÇEK ZAMANLI 60 Hz OYNATMA VE CANLI TAKİP
        // ----------------------------------------------------
        println("\n=== 3. GERÇEK ZAMANLI 60 Hz OYNATMA BAŞLADI (60 Saniye Sürecek) ===")
        var totalNanoTime = 0L
        var maxNanoTime = 0L

        for (i in 0 until totalFrames) {
            val time = i * dt
            frameStore.update(time)

            val elapsed = measureNanoTime {
                frameStore.processFrame(time, true)
            }

            totalNanoTime += elapsed
            if (elapsed > maxNanoTime) {
                maxNanoTime = elapsed
            }

            // Her 1 saniyede (60 karede bir) canlı durum günlüğü bas
            if (i % fps == 0) {
                val currentSec = i / fps
                val lastNanoMicro = elapsed / 1000.0
                println("Oynatma Süresi: ${currentSec}s / ${totalSeconds}s | processFrame: ${lastNanoMicro} µs")
            }

            // Gerçek zamanlı 60 Hz oynatma simülasyonu (her kare 16ms bekletilir)
            delay(16.milliseconds)
        }

        val avgMicroseconds = (totalNanoTime / totalFrames.toDouble()) / 1000.0
        val maxMicroseconds = maxNanoTime / 1000.0

        println("\n=== 60Hz Gerçek Zamanlı Oynatma Test Sonuçları ===")
        println("Toplam İşlenen Kare Sayısı: $totalFrames")
        println("Ortalama processFrame Süresi: $avgMicroseconds µs (mikrosaniye)")
        println("Maksimum processFrame Süresi: $maxMicroseconds µs (mikrosaniye)")

        assertTrue(
            avgMicroseconds < 1000.0,
            "processFrame ortalama çalışma süresi 1 milisaniyenin altında olmalıdır! Ölçülen: $avgMicroseconds µs"
        )

        frameStore.close()
    }
}
