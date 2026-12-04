package io.github.pietvdberg.runningcoach

internal object ReportChanges {
    fun apply(state: CoachState, input: ReportInput, now: String): Pair<CoachState, RunReport> {
        require(input.id.isNotBlank()) { "A report needs a stable identifier." }
        require(runCatching { java.time.Instant.parse(input.occurredAt) }.isSuccess) { "Enter a valid session date and time." }
        require(input.distanceKm == null || (input.distanceKm.isFinite() && input.distanceKm > 0)) { "Distance must be positive or unknown." }
        require(input.elapsedSeconds == null || input.elapsedSeconds > 0) { "Elapsed time must be positive or unknown." }
        require(input.rpe == null || input.rpe in 1..10) { "Overall RPE must be 1–10 or unknown." }
        require(input.discomfort.all { it.area.isNotBlank() }) { "Enter the affected area for each discomfort flag." }
        require(input.discomfort.map { it.area.areaRecordKey() }.distinct().size == input.discomfort.size) { "Use one discomfort flag per affected area." }
        val previous = state.reports.find { it.id == input.id }
        require(previous == null || previous.workoutId == input.workoutId) { "An edit cannot change the linked workout." }
        val workout = input.workoutId?.let { id -> requireNotNull(state.workouts.find { it.id == id }) { "Workout not found." } }
        require(workout == null || state.reports.none { it.workoutId == workout.id && it.id != input.id }) { "Edit the existing report for this workout." }

        val report = RunReport(input.id, input.workoutId, input.occurredAt, input.distanceKm, input.elapsedSeconds, input.rpe,
            previous?.enteredAt ?: now, previous?.editedAt, previous?.prescribedWorkout ?: workout,
            input.deviation?.trim()?.takeIf { it.isNotEmpty() }, input.unfinished, input.context,
            input.discomfort.map { it.copy(area = it.area.trim()) }, if (input.workoutId == null) input.declaredType else null)
        if (previous == report) {
            val next = if (workout != null && workout.status != CompletionState.COMPLETED) state.copy(
                workouts = state.workouts.map { if (it.id == workout.id) it.copy(status = CompletionState.COMPLETED) else it }, updatedAt = now) else state
            return next to previous
        }
        val changed = if (previous == null) report else report.copy(editedAt = now)
        val reported = state.copy(reports = state.reports.filterNot { it.id == input.id } + changed,
            achievements = state.achievements.map {
                if (it.reportId == changed.id && it.revokedAt == null && !changed.meets(it.goal)) it.copy(revokedAt = now) else it
            },
            reportHistory = state.reportHistory + listOfNotNull(previous?.let { ReportRevision(it, now) }),
            workouts = state.workouts.map { if (it.id == input.workoutId) it.copy(status = CompletionState.COMPLETED) else it }, updatedAt = now)
        return reported to changed
    }
}
