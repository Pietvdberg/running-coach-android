package io.github.pietvdberg.runningcoach

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlinx.serialization.Serializable
import kotlin.math.abs

@Serializable data class BlockRevision(val previous: TrainingBlock, val changedAt: String, val reason: String)
data class MoveResult(val accepted: Boolean, val explanation: String? = null, val alternatives: List<String> = emptyList())

internal object Rescheduling {
    fun conflict(workout: Workout, date: LocalDate, state: CoachState, today: LocalDate): String? {
        if (date < today) return "Choose today or a future date. You can mark an unperformed session skipped instead."
        val limit = state.profile?.availableMinutes?.get(date.dayOfWeek.value)
            ?: return "That weekday is unavailable. Choose an available day or update training preferences."
        if (workout.durationSeconds.toLong() > limit.toLong() * 60) return "The complete session exceeds that day's time limit. Choose more time or another day."
        if (state.goal?.deadline?.let { date > LocalDate.parse(it) } == true) return "That date is after your goal date. Choose an earlier day or edit the timeline."
        if (state.workouts.any { it.id != workout.id && it.status != CompletionState.SKIPPED && abs(ChronoUnit.DAYS.between(LocalDate.parse(it.date), date)) < 2 })
            return "Keep at least one rest day between sessions. Choose another day or skip the missed session instead of making a backlog."
        return null
    }

    fun alternatives(workout: Workout, requested: LocalDate, state: CoachState, today: LocalDate): List<String> {
        val dates = (-7L..28L).mapNotNull { offset -> runCatching { requested.plusDays(offset) }.getOrNull() }
            .filter { it.toString() != workout.date && conflict(workout, it, state, today) == null }
            .sortedBy { abs(ChronoUnit.DAYS.between(requested, it)) }.take(3)
        val original = LocalDate.parse(workout.date).takeIf { conflict(workout, it, state, today) == null }
        return (dates + listOfNotNull(original)).distinct().take(3).map { it.toString() }
    }
}
