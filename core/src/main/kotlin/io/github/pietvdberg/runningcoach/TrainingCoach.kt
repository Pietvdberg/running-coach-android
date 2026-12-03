package io.github.pietvdberg.runningcoach

import java.time.Clock
import java.time.LocalDate
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

val SUPPORTED_PERFORMANCE_METRES = listOf(1000, 5000, 10000)

@Serializable
enum class GoalDistance(val millimetres: Long, val label: String) {
    FIVE_K(5_000_000, "5 km"),
    TEN_K(10_000_000, "10 km"),
    HALF_MARATHON(21_097_500, "Half marathon")
}

@Serializable
data class Goal(val distance: GoalDistance, val targetSeconds: Int, val deadline: String? = null)

@Serializable
data class Performance(val distanceMetres: Int, val elapsedSeconds: Int)

@Serializable
data class RunnerProfile(
    val availableMinutes: Map<Int, Int>,
    val longRunDay: Int,
    val weeklyKm: Double? = null,
    val performances: List<Performance> = emptyList()
)

@Serializable
data class CoachState(
    val schemaVersion: Int = 1,
    val goal: Goal? = null,
    val updatedAt: String? = null,
    val profile: RunnerProfile? = null
)

fun interface ReminderSink {
    fun reconcile(state: CoachState)
}

class TrainingCoach(
    private val store: StateStore,
    private val clock: Clock = Clock.systemDefaultZone(),
    private val reminders: ReminderSink = ReminderSink { }
) {
    private var state = store.read()?.let { Json.decodeFromString<CoachState>(it) } ?: CoachState()

    @Synchronized fun snapshot(): CoachState = state

    @Synchronized fun trainingPaces(): TrainingPaces? =
        state.profile?.performances?.maxByOrNull { it.distanceMetres }?.let(ZonedPaces::fromPerformance)

    @Synchronized fun saveGoal(goal: Goal) {
        require(goal.targetSeconds > 0) { "Target finishing time must be greater than zero." }
        require(goal.deadline == null || runCatching { LocalDate.parse(goal.deadline) }.isSuccess) {
            "Use YYYY-MM-DD for the target date."
        }
        commit(state.copy(goal = goal, updatedAt = clock.instant().toString()))
    }

    @Synchronized fun saveProfile(profile: RunnerProfile) {
        require(profile.availableMinutes.isNotEmpty()) { "Choose at least one available day." }
        require(profile.availableMinutes.all { (day, minutes) -> day in 1..7 && minutes > 0 }) {
            "Each selected day needs a positive session time limit."
        }
        require(profile.longRunDay in profile.availableMinutes) { "Choose an available day for longer runs." }
        require(profile.weeklyKm == null || (profile.weeklyKm.isFinite() && profile.weeklyKm >= 0)) {
            "Weekly volume must be a nonnegative distance, or left blank."
        }
        require(profile.performances.all { it.distanceMetres in SUPPORTED_PERFORMANCE_METRES && it.elapsedSeconds > 0 }) {
            "Known performance times must be positive times at 1 km, 5 km or 10 km."
        }
        require(profile.performances.map { it.distanceMetres }.distinct().size == profile.performances.size) {
            "Enter only one performance for each distance."
        }
        commit(state.copy(profile = profile, updatedAt = clock.instant().toString()))
    }

    private fun commit(next: CoachState) {
        store.write(Json.encodeToString(next))
        state = next
        reminders.reconcile(next)
    }
}
