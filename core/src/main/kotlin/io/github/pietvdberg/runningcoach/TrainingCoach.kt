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
    val profile: RunnerProfile? = null,
    val block: TrainingBlock? = null,
    val workouts: List<Workout> = emptyList(),
    val goalHistory: List<GoalRevision> = emptyList(),
    val blockHistory: List<TrainingBlock> = emptyList(),
    val prescriptionHistory: List<PrescriptionRevision> = emptyList(),
    val reports: List<RunReport> = emptyList(),
    val reportHistory: List<ReportRevision> = emptyList(),
    val achievements: List<Achievement> = emptyList(),
    val preferences: AppPreferences = AppPreferences()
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
    fun today(): LocalDate = LocalDate.now(clock)
    fun now(): java.time.Instant = clock.instant()
    fun zone(): java.time.ZoneId = clock.zone

    @Synchronized fun markSkipped(workoutId: String) {
        require(state.workouts.any { it.id == workoutId }) { "Workout not found." }
        require(state.reports.none { it.workoutId == workoutId }) { "This session has a completed-run report. Edit that report instead of marking the run skipped." }
        val changed = state.workouts.map { if (it.id == workoutId) it.copy(status = CompletionState.SKIPPED) else it }
        if (changed == state.workouts) return
        commit(state.copy(workouts = changed, updatedAt = clock.instant().toString()))
    }

    @Synchronized fun canConfirmAchievement(reportId: String): Boolean = state.goal?.let { goal ->
        state.reports.find { it.id == reportId }?.meets(goal)
    } == true

    @Synchronized fun confirmAchievement(reportId: String) {
        require(canConfirmAchievement(reportId)) { "Actual distance and whole-session elapsed time must meet your goal before you can confirm it." }
        val goal = state.goal!!
        if (state.achievements.any { it.reportId == reportId && it.goal == goal && it.revokedAt == null }) return
        val now = clock.instant().toString()
        commit(state.copy(achievements = state.achievements + Achievement(reportId, goal, now), updatedAt = now))
    }

    @Synchronized fun saveReport(input: ReportInput): RunReport {
        require(input.id.isNotBlank()) { "A report needs a stable identifier." }
        require(runCatching { java.time.Instant.parse(input.occurredAt) }.isSuccess) { "Enter a valid session date and time." }
        require(input.distanceKm == null || (input.distanceKm.isFinite() && input.distanceKm > 0)) { "Distance must be positive or unknown." }
        require(input.elapsedSeconds == null || input.elapsedSeconds > 0) { "Elapsed time must be positive or unknown." }
        require(input.rpe == null || input.rpe in 1..10) { "Overall RPE must be 1–10 or unknown." }
        require(input.discomfort.all { it.area.isNotBlank() }) { "Enter the affected area for each discomfort flag." }
        require(input.discomfort.map { it.area.trim().lowercase(java.util.Locale.ROOT) }.distinct().size == input.discomfort.size) { "Use one discomfort flag per affected area." }
        val previous = state.reports.find { it.id == input.id }
        require(previous == null || previous.workoutId == input.workoutId) { "An edit cannot change the linked workout." }
        val workout = input.workoutId?.let { id -> requireNotNull(state.workouts.find { it.id == id }) { "Workout not found." } }
        require(workout == null || state.reports.none { it.workoutId == workout.id && it.id != input.id }) { "Edit the existing report for this workout." }
        val now = clock.instant().toString()
        val report = RunReport(input.id, input.workoutId, input.occurredAt, input.distanceKm, input.elapsedSeconds, input.rpe,
            previous?.enteredAt ?: now, previous?.editedAt, previous?.prescribedWorkout ?: workout,
            input.deviation?.trim()?.takeIf { it.isNotEmpty() }, input.unfinished, input.context,
            input.discomfort.map { it.copy(area = it.area.trim()) })
        if (previous == report) {
            if (workout != null && workout.status != CompletionState.COMPLETED) commit(state.copy(
                workouts = state.workouts.map { if (it.id == workout.id) it.copy(status = CompletionState.COMPLETED) else it }, updatedAt = now))
            return previous
        }
        val changed = if (previous == null) report else report.copy(editedAt = now)
        commit(state.copy(reports = state.reports.filterNot { it.id == input.id } + changed,
            achievements = state.achievements.map {
                if (it.reportId == changed.id && it.revokedAt == null && !changed.meets(it.goal)) it.copy(revokedAt = now) else it
            },
            reportHistory = state.reportHistory + listOfNotNull(previous?.let { ReportRevision(it, now) }),
            workouts = state.workouts.map { if (it.id == input.workoutId) it.copy(status = CompletionState.COMPLETED) else it }, updatedAt = now))
        return changed
    }

    @Synchronized fun savePlanDetail(detail: PlanDetail) {
        if (state.preferences.detail == detail) return
        commit(state.copy(preferences = state.preferences.copy(detail = detail), updatedAt = clock.instant().toString()))
    }

    @Synchronized fun trainingPaces(): TrainingPaces? =
        state.profile?.performances?.maxByOrNull { it.distanceMetres }?.let(ZonedPaces::fromPerformance)

    @Synchronized fun generatePlan(): TrainingBlock {
        state.block?.let { return it }
        val goal = requireNotNull(state.goal) { "Save your goal first." }
        val profile = requireNotNull(state.profile) { "Save your training preferences first." }
        val (block, workouts) = ZonedPlanner.generate(goal, profile, LocalDate.now(clock))
        commit(state.copy(block = block, workouts = workouts, updatedAt = clock.instant().toString()))
        return block
    }

    @Synchronized fun saveGoal(goal: Goal) {
        require(goal.targetSeconds > 0) { "Target finishing time must be greater than zero." }
        require(goal.deadline == null || runCatching { LocalDate.parse(goal.deadline) }.isSuccess) {
            "Use YYYY-MM-DD for the target date."
        }
        if (state.goal == goal) return
        val now = clock.instant().toString()
        val next = if (state.block != null) rebuildFuture(goal, state.profile!!, "Goal changed; future training updated.")
            else state.copy(goal = goal)
        commit(next.copy(goalHistory = state.goalHistory + listOfNotNull(state.goal?.let { GoalRevision(it, now) }), updatedAt = now))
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
        if (state.profile == profile) return
        val today = today().toString()
        val todayUnperformed = state.workouts.filter { it.date == today && it.status == CompletionState.UNKNOWN }
        require(todayUnperformed.all { workout ->
            workout.durationSeconds.toLong() <= (profile.availableMinutes[today().dayOfWeek.value]?.toLong() ?: 0) * 60
        }) { "Today's existing planned session does not fit the new availability. Keep today's time limit or update preferences after this session; the current plan has been kept." }
        val next = if (state.block != null) rebuildFuture(state.goal!!, profile, "Training preferences changed; future training updated.")
            else state.copy(profile = profile)
        commit(next.copy(updatedAt = clock.instant().toString()))
    }

    private fun rebuildFuture(goal: Goal, profile: RunnerProfile, reason: String): CoachState {
        val today = LocalDate.now(clock)
        val now = clock.instant().toString()
        val retained = state.workouts.filter { LocalDate.parse(it.date) <= today || it.status != CompletionState.UNKNOWN }
        val replaced = state.workouts.filterNot { it in retained }
        val (block, generated) = ZonedPlanner.generate(goal, profile, today)
        val previousWeeks = state.workouts.filter { it.blockId == state.block?.id }
            .groupBy { LocalDate.parse(it.date).with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY)) }
        val currentWeek = today.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
        val nearest = previousWeeks.entries.minByOrNull {
            kotlin.math.abs(java.time.temporal.ChronoUnit.DAYS.between(currentWeek, it.key))
        }?.value
        val capped = nearest?.let { ZonedPlanner.limitWeeklyDuration(generated, it.sumOf { workout -> workout.durationSeconds }) } ?: generated
        val future = capped.filterNot { workout ->
            LocalDate.parse(workout.date) == today && retained.any { it.date == workout.date }
        }.map { it.copy(explanation = "$reason ${it.explanation.orEmpty()}") }
        return state.copy(goal = goal, profile = profile, block = block,
            workouts = (retained + future).sortedBy { it.date },
            blockHistory = state.blockHistory + listOfNotNull(state.block),
            prescriptionHistory = state.prescriptionHistory + replaced.map { PrescriptionRevision(it, now, reason) })
    }

    private fun commit(next: CoachState) {
        store.write(Json.encodeToString(next))
        state = next
        reminders.reconcile(next)
    }
}
