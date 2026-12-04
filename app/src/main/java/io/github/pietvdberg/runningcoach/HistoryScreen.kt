package io.github.pietvdberg.runningcoach

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.LocalDate

@Composable
fun HistoryScreen(coach: TrainingCoach, state: CoachState, onClose: () -> Unit,
    onReport: (String?, String?) -> Unit, onChange: () -> Unit, onMove: (String) -> Unit) {
    BackHandler(onBack = onClose)
    var error by remember { mutableStateOf<String?>(null) }
    var confirm by remember { mutableStateOf<String?>(null) }
    if (confirm != null) AlertDialog(onDismissRequest = { confirm = null }, title = { Text("Confirm this performance meets your goal?") },
        text = { Text("Check that your recorded actual distance and total elapsed time cover the goal. The app has not inferred splits or excluded warm-up/recovery time.") },
        confirmButton = { TextButton(onClick = {
            error = runCatching { coach.confirmAchievement(confirm!!); onChange() }.exceptionOrNull()?.message
            confirm = null
        }) { Text("I confirm") } }, dismissButton = { TextButton(onClick = { confirm = null }) { Text("Cancel") } })
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(Modifier.widthIn(max = 640.dp).fillMaxWidth().safeDrawingPadding().padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(vertical = 24.dp)) {
            item {
                TextButton(onClick = onClose) { Text("Back to plan") }
                Text("Your running history", style = MaterialTheme.typography.headlineMedium)
                Button(onClick = { onReport(null, null) }) { Text("Log an unscheduled run") }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Text("Unreported sessions stay unknown. Skipped runs do not become a make-up backlog.")
            }
            items(state.reports.sortedByDescending { it.occurredAt }, key = { "report-${it.id}" }) { report ->
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(report.occurredAt, style = MaterialTheme.typography.labelLarge)
                        Text(report.prescribedWorkout?.title ?: "Unscheduled run", style = MaterialTheme.typography.titleMedium)
                        Text("${report.distanceKm?.let { "$it km" } ?: "Distance unknown"} · ${report.elapsedSeconds?.let(::formatRunTime) ?: "Time unknown"} · RPE ${report.rpe ?: "unknown"}")
                        Text("Entered ${report.enteredAt}${report.editedAt?.let { " · Edited $it" }.orEmpty()}", style = MaterialTheme.typography.bodySmall)
                        report.deviation?.let { Text("Changed session: $it") }
                        if (report.unfinished) Text("Could not finish · ${report.context.name.lowercase().replace('_', ' ')}")
                        report.discomfort.forEach { Text("${it.area} · ${it.course.name.lowercase()} · ${if (it.resolved) "resolved" else "follow-up unresolved"}${if (it.acute) " · acute flag" else ""}") }
                        TextButton(onClick = { onReport(report.workoutId, report.id) }) { Text("Edit report / follow-up") }
                        val confirmed = state.achievements.any { it.reportId == report.id && it.goal == state.goal && it.revokedAt == null }
                        if (confirmed) Text("Goal achievement confirmed by you.")
                        else if (coach.canConfirmAchievement(report.id)) OutlinedButton(onClick = { confirm = report.id }) { Text("Confirm goal achievement") }
                        if (state.achievements.any { it.reportId == report.id && it.revokedAt != null }) Text("An earlier achievement confirmation lost its supporting evidence after an edit. Correct the measurements before confirming again.", color = MaterialTheme.colorScheme.error)
                        val revisions = state.reportHistory.filter { it.previous.id == report.id }
                        if (revisions.isNotEmpty()) {
                            var expanded by remember { mutableStateOf(false) }
                            TextButton(onClick = { expanded = !expanded }) { Text("${if (expanded) "Hide" else "Show"} ${revisions.size} prior report revisions") }
                            if (expanded) revisions.forEach { revision ->
                                Text("Occurred ${revision.previous.occurredAt} · replaced ${revision.changedAt}: ${revision.previous.distanceKm ?: "unknown"} km, ${revision.previous.elapsedSeconds?.let(::formatRunTime) ?: "unknown time"}, RPE ${revision.previous.rpe ?: "unknown"}", style = MaterialTheme.typography.bodySmall)
                                revision.previous.deviation?.let { Text("Previous deviation: $it", style = MaterialTheme.typography.bodySmall) }
                                revision.previous.discomfort.forEach { flag -> Text("${flag.area}: ${flag.course.name.lowercase()}, ${if (flag.resolved) "resolved" else "unresolved"}", style = MaterialTheme.typography.bodySmall) }
                            }
                        }
                    }
                }
            }
            item { Text("Scheduled session history", style = MaterialTheme.typography.titleLarge) }
            items(state.workouts.filter { LocalDate.parse(it.date) <= coach.today() || it.status != CompletionState.UNKNOWN }.sortedByDescending { it.date }, key = { "workout-${it.id}" }) { workout ->
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("${workout.date} · ${workout.title}")
                        Text("${workout.status.name.lowercase()} · prescribed ${formatRunTime(workout.durationSeconds)}")
                        var showPrescription by remember { mutableStateOf(false) }
                        TextButton(onClick = { showPrescription = !showPrescription }) { Text(if (showPrescription) "Hide prescribed session" else "Show prescribed session") }
                        if (showPrescription && workout.suspended) Text("This prescription was suspended; no demanding workout instructions are active.")
                        if (showPrescription && !workout.suspended) {
                            Text("Expected overall RPE ${workout.expectedRpeMin ?: "unknown"}–${workout.expectedRpeMax ?: "unknown"}")
                            workout.segments.forEach { Text("${it.instruction} · ${formatRunTime(it.durationSeconds)}") }
                        }
                        if (state.reports.none { it.workoutId == workout.id }) {
                            TextButton(onClick = { onReport(workout.id, null) }) { Text("Record completed run") }
                            if (workout.blockId == state.block?.id) TextButton(onClick = { onMove(workout.id) }) { Text("Move workout") }
                        }
                        if (workout.status != CompletionState.SKIPPED && state.reports.none { it.workoutId == workout.id }) TextButton(onClick = {
                            error = runCatching { coach.markSkipped(workout.id); onChange() }.exceptionOrNull()?.message
                        }) { Text("Mark skipped") }
                    }
                }
            }
            if (state.prescriptionHistory.isNotEmpty()) item { Text("Prescription changes", style = MaterialTheme.typography.titleLarge) }
            items(state.prescriptionHistory.asReversed()) { revision ->
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("${revision.previous.date} · ${revision.previous.title}")
                        Text(revision.reason)
                        Text("Replaced ${revision.changedAt}", style = MaterialTheme.typography.bodySmall)
                        var expanded by remember { mutableStateOf(false) }
                        TextButton(onClick = { expanded = !expanded }) { Text(if (expanded) "Hide prior instructions" else "Show prior instructions") }
                        if (expanded) revision.previous.segments.forEach { Text("${it.instruction} · ${formatRunTime(it.durationSeconds)}") }
                    }
                }
            }
            if (state.weeklyReviews.isNotEmpty()) item {
                Text("Weekly reviews", style = MaterialTheme.typography.titleLarge)
                state.weeklyReviews.asReversed().forEach { Text("${it.weekStart} review decision: ${it.explanation}") }
            }
            if (state.goalHistory.isNotEmpty()) item {
                Text("Previous goals", style = MaterialTheme.typography.titleLarge)
                state.goalHistory.forEach { Text("${it.goal.distance.label} in ${formatRunTime(it.goal.targetSeconds)} · replaced ${it.replacedAt}") }
            }
        }
    }
}
