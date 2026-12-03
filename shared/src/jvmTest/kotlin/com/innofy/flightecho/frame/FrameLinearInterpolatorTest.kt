package com.innofy.flightecho.frame

import com.innofy.flightecho.flight.core.BinaryWriter
import com.innofy.flightecho.flight.core.ObjectInfo
import com.innofy.flightecho.flight.core.readDouble
import com.innofy.flightecho.flight.frame.FrameInterpolator
import com.innofy.flightecho.flight.frame.FrameRuntime
import com.innofy.flightecho.flight.profile.InterpolationConfig
import com.innofy.flightecho.flight.profile.InterpolationMethod
import com.innofy.flightecho.flight.profile.Profile
import com.innofy.flightecho.flight.profile.VariableConfig
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FrameLinearInterpolatorTest : BaseFrameTest(DatabaseFactory.memory()) {
    /**
     * TEST: İki kare arasındaki lineer interpolasyon doğruluğu.
     * 0. saniyede Değer = 10.0
     * 10. saniyede Değer = 20.0
     * 5. saniyede (%50 zaman noktasında) Beklenen Değer = 15.0 olmalıdır.
     */
    @Test
    fun testLinearInterpolationMidPoint() {
        val profile = createTestProfile()

        val frame1 = createFrameWithDoubleValue(timestamp = 0.0, value = 10.0)
        val frame2 = createFrameWithDoubleValue(timestamp = 10.0, value = 20.0)

        val frames = listOf(frame1, frame2)

        // 5. saniyede interpole et (%50 alpha)
        val resultBytes = FrameInterpolator.interpolate(profile, time = 5.0, frames = frames)

        assertTrue(resultBytes.isNotEmpty(), "İnterpolasyon bayt dizisi boş dönmemeli!")

        // Read-only time atlandığı için ilk değişken offset 0'da yer alır
        val interpolatedValue = resultBytes.readDouble(0)

        assertEquals(
            15.0,
            interpolatedValue,
            0.001,
            "5. saniyedeki interpole edilen değer 15.0 olmalıdır!"
        )
    }

    /**
     * TEST: Zaman kare aralığının dışında olduğunda sınır değerini kullanmalı (Clamp).
     */
    @Test
    fun testInterpolationClamping() {
        val profile = createTestProfile()

        val frame1 = createFrameWithDoubleValue(timestamp = 0.0, value = 10.0)
        val frame2 = createFrameWithDoubleValue(timestamp = 10.0, value = 20.0)

        val frames = listOf(frame1, frame2)

        // 0. saniyeden önceki bir zaman istendiğinde ilk kareden değer almalı (10.0)
        val bytesBefore = FrameInterpolator.interpolate(profile, time = -5.0, frames = frames)
        assertEquals(10.0, bytesBefore.readDouble(0), 0.001)

        // 10. saniyeden sonraki bir zaman istendiğinde son kareden değer almalı (20.0)
        val bytesAfter = FrameInterpolator.interpolate(profile, time = 15.0, frames = frames)
        assertEquals(20.0, bytesAfter.readDouble(0), 0.001)
    }

    private fun createTestProfile(): Profile {
        val variables = VariableConfig.VariableList(
            name = "Root",
            variables = listOf(
                VariableConfig.Variable(
                    name = "Altitude",
                    interpolation = InterpolationConfig(method = InterpolationMethod.LINEAR)
                )
            )
        )

        return Profile(
            name = "test_profile",
            version = "1.0",
            titles = listOf("Test Aircraft"),
            variables = variables,
            behaviors = emptyList()
        )
    }

    private fun createFrameWithDoubleValue(timestamp: Double, value: Double): FrameRuntime {
        // Offset 0: Timestamp (8 bytes)
        // Offset 8: Değişken Değeri (Altitude = value)
        val writer = BinaryWriter(16)
        writer.writeDouble(timestamp)
        writer.writeDouble(value)

        return FrameRuntime(
            trackingId = 1,
            profileId = "test_profile_1.0",
            objectInfo = ObjectInfo(isUser = true),
            timestamp = timestamp,
            bytes = writer.bytes
        )
    }
}