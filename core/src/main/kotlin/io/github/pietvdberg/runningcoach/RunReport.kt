package io.github.pietvdberg.runningcoach

import kotlinx.serialization.Serializable

@Serializable enum class EffortContext { UNANSWERED, EFFORT, CONDITIONS, ILLNESS, TIME, CHANGED_WORKOUT }
@Serializable enum class DiscomfortCourse { NEW, RECURRING, WORSENING }
@Serializable data class Discomfort(
    val area: String, val course: DiscomfortCourse,
    val sharp: Boolean = false, val activityLimiting: Boolean = false, val resolved: Boolean = false
) {
    val acute: Boolean get() = sharp || activityLimiting || course == DiscomfortCourse.WORSENING
}

data class ReportInput(
    val id: String,
    val workoutId: String? = null,
    val occurredAt: String,
    val distanceKm: Double? = null,
    val elapsedSeconds: Int? = null,
    val rpe: Int? = null,
    val deviation: String? = null,
    val unfinished: Boolean = false,
    val context: EffortContext = EffortContext.UNANSWERED,
    val discomfort: List<Discomfort> = emptyList(),
    val declaredType: RunType? = null
)

@Serializable
data class RunReport(
    val id: String,
    val workoutId: String?,
    val occurredAt: String,
    val distanceKm: Double?,
    val elapsedSeconds: Int?,
    val rpe: Int?,
    val enteredAt: String,
    val editedAt: String? = null,
    val prescribedWorkout: Workout? = null,
    val deviation: String? = null,
    val unfinished: Boolean = false,
    val context: EffortContext = EffortContext.UNANSWERED,
    val discomfort: List<Discomfort> = emptyList(),
    val declaredType: RunType? = null
) {
    val comparable: Boolean get() {
        val upper = prescribedWorkout?.expectedRpeMax ?: return false
        if (prescribedWorkout.suspended) return false
        if (prescribedWorkout.policyVersion != TrainingPolicy.VERSION) return false
        val mapping = PolicySettings.current.expectedRpe[prescribedWorkout.sourceId] ?: return false
        if (mapping.first() != prescribedWorkout.expectedRpeMin || mapping.last() != upper) return false
        if (deviation != null || (unfinished && context != EffortContext.EFFORT) || rpe == null) return false
        if (context !in listOf(EffortContext.UNANSWERED, EffortContext.EFFORT)) return false
        return rpe < upper + PolicySettings.current.unexpectedEffortExcess || context == EffortContext.EFFORT
    }
}

@Serializable data class ReportRevision(val previous: RunReport, val changedAt: String)

@Serializable data class Achievement(val reportId: String, val goal: Goal, val confirmedAt: String, val revokedAt: String? = null)

internal fun RunReport.meets(goal: Goal): Boolean = distanceKm != null && elapsedSeconds != null &&
    distanceKm >= goal.distance.millimetres / 1_000_000.0 && elapsedSeconds <= goal.targetSeconds

// Record identity preserves accepted labels; recurrence matching uses the broader areaKey().
internal fun String.areaRecordKey(): String = trim().lowercase(java.util.Locale.ROOT)
