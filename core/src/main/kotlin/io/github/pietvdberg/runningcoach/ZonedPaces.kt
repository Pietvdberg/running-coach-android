/*
 * Adapted from Zoned, copyright (c) 2026 alarboulletmarin, MIT.
 * Source revision and full notices: bundled zoned/NOTICE.txt and LICENSE-MIT.txt.
 */
package io.github.pietvdberg.runningcoach

import kotlinx.serialization.Serializable
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.ln

@Serializable
data class PaceRange(val fasterMinutesPerKm: Double, val slowerMinutesPerKm: Double)

data class TrainingPaces(
    val estimatedVma: Double,
    val easy: PaceRange,
    val marathon: PaceRange,
    val threshold: PaceRange,
    val interval: PaceRange,
    val repetition: PaceRange
)

internal object ZonedPaces {
    // Zoned's default when a separate runner difficulty is not supplied.
    private const val ENDURANCE_INDEX = 6.5

    fun goalDemand(goal: Goal, current: TrainingPaces): Double {
        val minutes = goal.targetSeconds / 60.0
        val km = goal.distance.millimetres / 1_000_000.0
        return (km / (minutes / 60) / sustainableFraction(minutes)) / current.estimatedVma
    }

    fun fromPerformance(performance: Performance): TrainingPaces {
        val minutes = performance.elapsedSeconds / 60.0
        val km = performance.distanceMetres / 1000.0
        val vma = (km / (minutes / 60)) / sustainableFraction(minutes)
        val marathonMinutes = predictedMinutes(vma, 42.195)
        val marathonPercent = (sustainableFraction(marathonMinutes) * 100).coerceIn(77.0, 85.0)
        return TrainingPaces(
            vma,
            band(vma, 65.0, 76.0),
            band(vma, marathonPercent - 1.5, marathonPercent + 1.5),
            band(vma, 86.0, 90.0),
            band(vma, 95.0, 100.0),
            band(vma, 104.0, 108.0)
        )
    }

    private fun sustainableFraction(minutes: Double): Double =
        if (minutes <= 7) 1.0 else ((100 - ENDURANCE_INDEX * ln(minutes / 7)) / 100).coerceIn(0.4, 1.0)

    private fun predictedMinutes(vma: Double, km: Double): Double {
        var minutes = km / (vma * 0.9) * 60
        repeat(12) {
            val next = km / (vma * sustainableFraction(minutes)) * 60
            if (abs(next - minutes) < 0.01) return next
            minutes = next
        }
        return minutes
    }

    private fun band(vma: Double, low: Double, high: Double) = PaceRange(pace(vma, high), pace(vma, low))

    private fun pace(vma: Double, percent: Double): Double =
        floor((60 / (vma * percent / 100)) * 100 + 0.5) / 100
}
