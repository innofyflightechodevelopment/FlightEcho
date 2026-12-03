package com.innofy.flightecho.flight.core

import com.innofy.flightecho.flight.profile.InterpolationConfig
import com.innofy.flightecho.flight.profile.InterpolationMethod
import kotlin.math.PI
import kotlin.math.cos

fun InterpolationConfig.toInterpolation(): Interpolation {
    return when (method) {
        InterpolationMethod.NONE -> Interpolation.None
        InterpolationMethod.LINEAR -> Interpolation.Linear
        InterpolationMethod.COSINE -> Interpolation.Cosine
        InterpolationMethod.SMOOTH_STEP -> Interpolation.SmoothStep
        InterpolationMethod.SMOOTHER_STEP -> Interpolation.SmootherStep
        InterpolationMethod.HERMITE -> Interpolation.Hermite
        InterpolationMethod.STEP -> Interpolation.Step
        InterpolationMethod.ROUND -> Interpolation.Round
    }
}

data class InterpolationPoints(
    val previous: Double,
    val start: Double,
    val end: Double,
    val next: Double
)

sealed interface InterpolationModifier {
    data class Min(val min: Double) : InterpolationModifier {
        override fun apply(points: InterpolationPoints) = points

        override fun apply(value: Double): Double {
            return maxOf(value, min)
        }
    }

    data class Max(val max: Double) : InterpolationModifier {
        override fun apply(points: InterpolationPoints) = points

        override fun apply(value: Double): Double {
            return minOf(value, max)
        }
    }

    data class Angle(val range: Double) : InterpolationModifier {
        override fun apply(points: InterpolationPoints): InterpolationPoints {
            val p0 = points.previous
            val p1 = p0 + delta(p0, points.start)
            val p2 = p1 + delta(points.start, points.end)
            val p3 = p2 + delta(points.end, points.next)

            return InterpolationPoints(p0, p1, p2, p3)
        }

        override fun apply(value: Double): Double {
            return ((value % range) + range) % range
        }

        private fun delta(a: Double, b: Double): Double {
            val half = range / 2.0
            return ((b - a + half) % range + range) % range - half
        }
    }

    fun apply(points: InterpolationPoints): InterpolationPoints
    fun apply(value: Double): Double
}

sealed interface Interpolation {
    data object None : Interpolation {
        override fun apply(
            previous: Double,
            start: Double,
            end: Double,
            next: Double,
            t: Double,
            tension: Double,
            continuity: Double,
            bias: Double,
            modifiers: List<InterpolationModifier>
        ): Double {
            return start
        }
    }

    data object Linear : Interpolation {
        override fun apply(
            previous: Double,
            start: Double,
            end: Double,
            next: Double,
            t: Double,
            tension: Double,
            continuity: Double,
            bias: Double,
            modifiers: List<InterpolationModifier>
        ): Double {
            val points = prepare(
                InterpolationPoints(start, start, end, end),
                modifiers
            )

            val result = points.start + (points.end - points.start) * t

            return finish(result, modifiers)
        }
    }

    data object Cosine : Interpolation {
        override fun apply(
            previous: Double,
            start: Double,
            end: Double,
            next: Double,
            t: Double,
            tension: Double,
            continuity: Double,
            bias: Double,
            modifiers: List<InterpolationModifier>
        ): Double {
            val points = prepare(
                InterpolationPoints(start, start, end, end),
                modifiers
            )

            val smoothT = (1.0 - cos(PI * t)) / 2.0
            val result = points.start + (points.end - points.start) * smoothT

            return finish(result, modifiers)
        }
    }

    data object SmoothStep : Interpolation {
        override fun apply(
            previous: Double,
            start: Double,
            end: Double,
            next: Double,
            t: Double,
            tension: Double,
            continuity: Double,
            bias: Double,
            modifiers: List<InterpolationModifier>
        ): Double {
            val points = prepare(
                InterpolationPoints(start, start, end, end),
                modifiers
            )

            val smoothT = t * t * (3.0 - 2.0 * t)
            val result = points.start + (points.end - points.start) * smoothT

            return finish(result, modifiers)
        }
    }

    data object SmootherStep : Interpolation {
        override fun apply(
            previous: Double,
            start: Double,
            end: Double,
            next: Double,
            t: Double,
            tension: Double,
            continuity: Double,
            bias: Double,
            modifiers: List<InterpolationModifier>
        ): Double {
            val points = prepare(
                InterpolationPoints(start, start, end, end),
                modifiers
            )

            val t2 = t * t
            val t3 = t2 * t
            val smoothT = 6.0 * t3 * t2 - 15.0 * t2 * t2 + 10.0 * t3

            val result = points.start + (points.end - points.start) * smoothT

            return finish(result, modifiers)
        }
    }

    data object Hermite : Interpolation {
        override fun apply(
            previous: Double,
            start: Double,
            end: Double,
            next: Double,
            t: Double,
            tension: Double,
            continuity: Double,
            bias: Double,
            modifiers: List<InterpolationModifier>
        ): Double {
            require(tension in -1.0..1.0)
            require(continuity in -1.0..1.0)
            require(bias in -1.0..1.0)

            val points = prepare(
                InterpolationPoints(previous, start, end, next),
                modifiers
            )

            val p0 = points.previous
            val p1 = points.start
            val p2 = points.end
            val p3 = points.next

            val t1 = (1.0 - tension) / 2.0 * (
                    (1.0 + continuity) * (1.0 + bias) * (p1 - p0) +
                            (1.0 - continuity) * (1.0 - bias) * (p2 - p1)
                    )

            val t2 = (1.0 - tension) / 2.0 * (
                    (1.0 - continuity) * (1.0 + bias) * (p2 - p1) +
                            (1.0 + continuity) * (1.0 - bias) * (p3 - p2)
                    )

            val tSq = t * t
            val tCube = tSq * t

            val h00 = 2.0 * tCube - 3.0 * tSq + 1.0
            val h10 = tCube - 2.0 * tSq + t
            val h01 = -2.0 * tCube + 3.0 * tSq
            val h11 = tCube - tSq

            val result =
                h00 * p1 +
                        h10 * t1 +
                        h01 * p2 +
                        h11 * t2

            return finish(result, modifiers)
        }
    }

    data object Step : Interpolation {
        override fun apply(
            previous: Double,
            start: Double,
            end: Double,
            next: Double,
            t: Double,
            tension: Double,
            continuity: Double,
            bias: Double,
            modifiers: List<InterpolationModifier>
        ): Double {
            val points = prepare(InterpolationPoints(start, start, end, end), modifiers)
            // t < 0.5 iken start, t >= 0.5 iken end (veya nearest neighbor)
            val result = if (t < 0.5) points.start else points.end
            return finish(result, modifiers)
        }
    }

    data object Round : Interpolation {
        override fun apply(
            previous: Double,
            start: Double,
            end: Double,
            next: Double,
            t: Double,
            tension: Double,
            continuity: Double,
            bias: Double,
            modifiers: List<InterpolationModifier>
        ): Double {
            val points = prepare(InterpolationPoints(start, start, end, end), modifiers)
            val linear = points.start + (points.end - points.start) * t
            val result = kotlin.math.round(linear)
            return finish(result, modifiers)
        }
    }

    fun apply(
        previous: Double,
        start: Double,
        end: Double,
        next: Double,
        t: Double,
        tension: Double = 0.0,
        continuity: Double = 0.0,
        bias: Double = 0.0,
        modifiers: List<InterpolationModifier> = emptyList()
    ): Double

    fun prepare(
        points: InterpolationPoints,
        modifiers: List<InterpolationModifier>
    ): InterpolationPoints {
        return modifiers.fold(points) { result, modifier ->
            modifier.apply(result)
        }
    }

    fun finish(
        value: Double,
        modifiers: List<InterpolationModifier>
    ): Double {
        return modifiers.fold(value) { result, modifier ->
            modifier.apply(result)
        }
    }
}