package io.github.pietvdberg.runningcoach

import java.util.UUID
import kotlinx.serialization.Serializable

@Serializable enum class CompletionState { UNKNOWN, COMPLETED, SKIPPED }
@Serializable enum class WorkoutKind { WALK_RUN, EASY, LONG_RUN, QUALITY }
@Serializable enum class SegmentPhase { WARM_UP, MAIN, RECOVERY, COOL_DOWN }
@Serializable enum class PlanDetail { DAY, WEEK, ALL }
@Serializable enum class ThemeMode { SYSTEM, LIGHT, DARK }
data class PlanPreview(val block: TrainingBlock, val workouts: List<Workout>)

@Serializable data class AppPreferences(val detail: PlanDetail = PlanDetail.DAY,
    val remindersEnabled: Boolean = false, val reminderTime: String = "08:00",
    val theme: ThemeMode = ThemeMode.SYSTEM, val dashboardDays: Int = 7)

@Serializable
data class WorkoutSegment(val instruction: String, val durationSeconds: Int, val phase: SegmentPhase)

@Serializable
data class TrainingBlock(
    val id: String = UUID.randomUUID().toString(),
    val startDate: String,
    val endDate: String,
    val description: String,
    val sourceCommit: String,
    val goal: Goal? = null
)

@Serializable data class GoalRevision(val goal: Goal, val replacedAt: String)
@Serializable data class PrescriptionRevision(val previous: Workout, val changedAt: String, val reason: String,
    val evidenceIds: List<String> = emptyList(), val policyVersion: String? = null)

@Serializable
data class Workout(
    val id: String = UUID.randomUUID().toString(),
    val blockId: String,
    val date: String,
    val sourceId: String,
    val title: String,
    val segments: List<WorkoutSegment>,
    val kind: WorkoutKind,
    val expectedRpeMin: Int?,
    val expectedRpeMax: Int?,
    val status: CompletionState = CompletionState.UNKNOWN,
    val pace: PaceRange? = null,
    val revision: Int = 1,
    val explanation: String? = null,
    val suspended: Boolean = false,
    val policyVersion: String = "prototype-1"
) {
    val durationSeconds: Int get() = segments.sumOf { it.durationSeconds }
}
