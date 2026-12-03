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

class FrameHermiteInterpolatorTest : BaseFrameTest(DatabaseFactory.memory()) {
    /**
     * TEST: 4 kontrollü kare (Catmull-Rom / Hermite Spline) interpolasyon doğruluğu.
     * Frame 0 (t=0s): 0.0
     * Frame 1 (t=10s): 10.0 (Başlangıç p1)
     * Frame 2 (t=20s): 30.0 (Bitiş p2)
     * Frame 3 (t=30s): 40.0
     *
     * 15. saniyede (%50 alpha) Hermite spline sonucu 20.0 olmalıdır.
     */
    @Test
    fun testHermiteInterpolationMidPoint() {
        val profile = createTestProfile()

        val frame0 = createFrameWithDoubleValue(timestamp = 0.0, value = 0.0)
        val frame1 = createFrameWithDoubleValue(timestamp = 10.0, value = 10.0)
        val frame2 = createFrameWithDoubleValue(timestamp = 20.0, value = 30.0)
        val frame3 = createFrameWithDoubleValue(timestamp = 30.0, value = 40.0)

        val frames = listOf(frame0, frame1, frame2, frame3)

        // 15. saniyede (%50 alpha, frame1 ve frame2 arasında)
        val resultBytes = FrameInterpolator.interpolate(profile, time = 15.0, frames = frames)

        assertTrue(resultBytes.isNotEmpty(), "İnterpolasyon bayt dizisi boş dönmemeli!")

        val interpolatedValue = resultBytes.readDouble(0)

        assertEquals(
            20.0,
            interpolatedValue,
            0.001,
            "15. saniyedeki Hermite interpole edilen değer 20.0 olmalıdır!"
        )
    }

    /**
     * TEST: Hermite interpolasyonun tam düğüm noktalarında (t1 ve t2) tam başlangıç ve bitiş değerlerini vermesi.
     */
    @Test
    fun testHermiteInterpolationAtExactControlPoints() {
        val profile = createTestProfile()

        val frame0 = createFrameWithDoubleValue(timestamp = 0.0, value = 0.0)
        val frame1 = createFrameWithDoubleValue(timestamp = 10.0, value = 10.0)
        val frame2 = createFrameWithDoubleValue(timestamp = 20.0, value = 30.0)
        val frame3 = createFrameWithDoubleValue(timestamp = 30.0, value = 40.0)

        val frames = listOf(frame0, frame1, frame2, frame3)

        // 10.0 saniyede (frame1 noktası) -> 10.0
        val bytesAtP1 = FrameInterpolator.interpolate(profile, time = 10.0, frames = frames)
        assertEquals(10.0, bytesAtP1.readDouble(0), 0.001)

        // 20.0 saniyede (frame2 noktası) -> 30.0
        val bytesAtP2 = FrameInterpolator.interpolate(profile, time = 20.0, frames = frames)
        assertEquals(30.0, bytesAtP2.readDouble(0), 0.001)
    }

    private fun createFrameWithDoubleValue(timestamp: Double, value: Double): FrameRuntime {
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

    private fun createTestProfile(): Profile {
        val variables = VariableConfig.VariableList(
            name = "Root",
            variables = listOf(
                VariableConfig.Variable(
                    name = "Altitude",
                    interpolation = InterpolationConfig(
                        method = InterpolationMethod.HERMITE,
                        tension = 0.0,
                        continuity = 0.0,
                        bias = 0.0
                    )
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
}
