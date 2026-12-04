package io.github.pietvdberg.runningcoach

import java.time.*
import kotlinx.serialization.Serializable

@Serializable enum class RunType(val label: String) {
    WALK_RUN("Walk/run"), EASY("Easy"), FARTLEK("Fartlek"), FAST("Fast"), LONG("Long"), UNCLASSIFIED("Unclassified")
}
val RunReport.runType: RunType get() = prescribedWorkout?.let { workout ->
    when {
        workout.sourceId.startsWith("FAR-") -> RunType.FARTLEK
        workout.kind == WorkoutKind.WALK_RUN -> RunType.WALK_RUN
        workout.kind == WorkoutKind.LONG_RUN -> RunType.LONG
        workout.kind == WorkoutKind.QUALITY -> RunType.FAST
        else -> RunType.EASY
    }
} ?: declaredType ?: RunType.UNCLASSIFIED

data class DashboardPoint(val reportId: String, val date: String, val distanceKm: Double, val elapsedSeconds: Int,
    val paceSecondsPerKm: Double, val rpe: Int?, val type: RunType)
data class DashboardData(val startDate: String, val endDate: String, val targetSecondsPerKm: Double?,
    val recordedKm: Double, val completedRuns: Int, val missingDistance: Int, val omittedPace: Int, val points: List<DashboardPoint>)

internal object Dashboard {
    fun from(state: CoachState, clock: Clock, days: Int, type: RunType?): DashboardData {
        require(days in listOf(7, 30, 90)) { "Choose 7, 30 or 90 days." }
        val end = LocalDate.now(clock); val start = end.minusDays(days - 1L)
        val reports = state.reports.filter { report ->
            val date = Instant.parse(report.occurredAt).atZone(clock.zone).toLocalDate()
            date in start..end && (type == null || report.runType == type)
        }
        val points = reports.mapNotNull { report ->
            val km = report.distanceKm ?: return@mapNotNull null
            val seconds = report.elapsedSeconds ?: return@mapNotNull null
            DashboardPoint(report.id, Instant.parse(report.occurredAt).atZone(clock.zone).toLocalDate().toString(), km, seconds,
                seconds / km, report.rpe, report.runType)
        }.sortedBy { it.date }
        return DashboardData(start.toString(), end.toString(), state.goal?.let { it.targetSeconds / (it.distance.millimetres / 1_000_000.0) },
            reports.mapNotNull { it.distanceKm }.sum(), reports.size, reports.count { it.distanceKm == null }, reports.size - points.size, points)
    }
}
