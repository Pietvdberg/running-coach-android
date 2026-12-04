package io.github.pietvdberg.runningcoach

import java.time.*
import java.util.Locale

data class ReminderIntent(val workoutId: String, val scheduledAt: String, val summary: String)

object ReminderPlanning {
    fun from(state: CoachState, clock: Clock): List<ReminderIntent> {
        if (!state.preferences.remindersEnabled) return emptyList()
        val time = LocalTime.parse(state.preferences.reminderTime)
        return state.workouts.filter { it.status == CompletionState.UNKNOWN }.mapNotNull { workout ->
            val scheduled = LocalDate.parse(workout.date).atTime(time).atZone(clock.zone).toInstant()
            if (scheduled <= clock.instant()) null else ReminderIntent(workout.id, scheduled.toString(), summary(workout))
        }.sortedBy { it.scheduledAt }
    }

    fun summary(workout: Workout): String = if (workout.suspended)
        "Demanding workout suspended. Open for follow-up."
    else "${workout.title} · ${duration(workout.durationSeconds)}" +
        if (workout.expectedRpeMin != null && workout.expectedRpeMax != null) " · overall RPE ${workout.expectedRpeMin}–${workout.expectedRpeMax}/10" else ""

    fun duration(seconds: Int): String = "%d:%02d".format(Locale.ENGLISH, seconds / 60, seconds % 60)
}
