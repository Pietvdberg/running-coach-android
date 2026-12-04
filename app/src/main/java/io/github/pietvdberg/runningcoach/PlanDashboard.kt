package io.github.pietvdberg.runningcoach

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import java.time.*
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun PlanDashboard(state: CoachState, today: LocalDate, notice: String?, focusReportId: String?,
    onLog: (String?) -> Unit, onEditReport: (RunReport) -> Unit, onMove: (String) -> Unit,
    onReview: () -> Unit, onContinue: (String) -> Unit) {
    val detail = state.preferences.detail
    val list = rememberLazyListState()
    LaunchedEffect(detail, focusReportId) { list.scrollToItem(0) }
    val todayWorkouts = state.workouts.filter { it.date == today.toString() }
    val todaysReport = todayWorkouts.firstNotNullOfOrNull { w -> state.reports.find { it.workoutId == w.id } }
    val focused = state.reports.find { it.id == focusReportId }
    val end = when (detail) { PlanDetail.DAY -> today; PlanDetail.WEEK -> today.plusDays(6); PlanDetail.ALL -> LocalDate.MAX }
    val visible = state.workouts.filter {
        val date = LocalDate.parse(it.date)
        when (detail) { PlanDetail.DAY -> date == today; PlanDetail.WEEK -> date in today..end; PlanDetail.ALL -> true }
    }.sortedWith(compareBy<Workout> { if (it.date == today.toString()) 0 else if (LocalDate.parse(it.date) > today) 1 else 2 }.thenBy { it.date })
    val markerEnd = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).plusWeeks(3)
    val markers = state.workouts.map { LocalDate.parse(it.date) }.distinct().filter { it > end && it < markerEnd }.sorted()
    val unresolved = state.reports.flatMap { it.discomfort }.count { !it.resolved }
    val pendingProposal = state.discomfortProposals.any { it.evidenceValid && !it.resolved && it.accepted == null }
    var showWhy by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp).testTag("plan-content")) {
        LazyColumn(Modifier.weight(1f), state = list, verticalArrangement = Arrangement.spacedBy(14.dp), contentPadding = PaddingValues(vertical = 16.dp)) {
            item {
                Text(formatRunDate(today), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Text(when (detail) { PlanDetail.DAY -> "Today's training"; PlanDetail.WEEK -> "Next 7 days"; PlanDetail.ALL -> "All known training" }, style = MaterialTheme.typography.headlineMedium)
                Text("${state.goal!!.distance.label} in ${formatRunTime(state.goal!!.targetSeconds)}", style = MaterialTheme.typography.bodyMedium)
                if (detail == PlanDetail.WEEK) Text("${formatRunDate(today)} — ${formatRunDate(end)}", style = MaterialTheme.typography.bodySmall)
            }
            if (notice != null) item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Column(Modifier.padding(12.dp)) {
                        Text(notice)
                        focused?.let { report ->
                            Text("Run on ${formatRunDate(Instant.parse(report.occurredAt).atZone(ZoneId.systemDefault()).toLocalDate())}", style = MaterialTheme.typography.bodySmall)
                            TextButton(onClick = { onEditReport(report) }) { Text("Edit log") }
                        }
                    }
                }
            }
            if (unresolved > 0 || pendingProposal) item {
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Discomfort follow-up · $unresolved unresolved", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
                        Text("Review current symptoms and any training restrictions.", style = MaterialTheme.typography.bodySmall)
                        TextButton(onClick = onReview) { Text("Review / Resolve") }
                    }
                }
            }
            if (todayWorkouts.isEmpty()) item {
                Text("Rest day", style = MaterialTheme.typography.titleLarge)
                val next = state.workouts.filter { it.status == CompletionState.UNKNOWN && LocalDate.parse(it.date) > today }.minByOrNull { it.date }
                Text(next?.let { "Next training day: ${formatRunDate(LocalDate.parse(it.date))}" } ?: "No upcoming session in this block.")
            }
            if (visible.isEmpty() && detail != PlanDetail.DAY) item { Text("No training scheduled in this view.") }
            items(visible, key = { it.id }) { workout ->
                WorkoutCard(workout, today)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val report = state.reports.find { it.workoutId == workout.id }
                    if (LocalDate.parse(workout.date) <= today && workout.date != today.toString()) {
                        TextButton(onClick = { if (report != null) onEditReport(report) else onLog(workout.id) }) { Text(if (report == null) "Report this run" else "Edit run report") }
                    }
                    if (report == null && workout.blockId == state.block?.id) TextButton(onClick = { onMove(workout.id) }, modifier = Modifier.testTag("move-${workout.id}")) { Text("Move workout") }
                }
            }
            if (markers.isNotEmpty()) {
                item { Text("Upcoming training days", style = MaterialTheme.typography.titleMedium) }
                items(markers) { date -> OutlinedCard(Modifier.fillMaxWidth()) { Text("${formatRunDate(date)} · Training day", Modifier.padding(16.dp)) } }
            }
            state.blockAssessments.lastOrNull { it.blockId == state.block?.id && today > LocalDate.parse(state.block!!.endDate) }?.let { assessment -> item {
                Card { Column(Modifier.padding(16.dp)) {
                    Text("Block reassessment", style = MaterialTheme.typography.titleLarge); Text(assessment.summary)
                    Button(onClick = { onContinue(assessment.blockId) }) { Text("Start next block") }
                } }
            } }
            item {
                TextButton(onClick = { showWhy = !showWhy }) { Text(if (showWhy) "Hide plan explanation" else "Why this plan?") }
                if (showWhy) {
                    Text(state.block!!.description)
                    Text("Provisional block: ${state.block!!.startDate} — ${state.block!!.endDate}")
                    state.weeklyReviews.lastOrNull()?.let { Text(it.explanation) }
                }
                state.planningWarnings.forEach { Text(it, color = MaterialTheme.colorScheme.error) }
            }
            item { Text("Zoned · CC BY 4.0 · Provisional training rules", style = MaterialTheme.typography.bodySmall) }
        }
        HorizontalDivider()
        Button(onClick = { if (todaysReport != null) onEditReport(todaysReport) else onLog(todayWorkouts.firstOrNull()?.id) },
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).heightIn(min = 52.dp)) {
            Text(if (todaysReport != null) "Edit log" else if (todayWorkouts.isEmpty()) "Log an unscheduled run" else "Log run")
        }
        if (todaysReport != null) TextButton(onClick = { onLog(null) }, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Log another run") }
    }
}

@Composable
internal fun WorkoutCard(workout: Workout, today: LocalDate) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(formatRunDate(LocalDate.parse(workout.date)), style = MaterialTheme.typography.labelLarge)
            Text(if (workout.suspended) "Demanding session suspended" else workout.title, style = MaterialTheme.typography.titleLarge)
            Text("${formatRunTime(workout.durationSeconds)} · ${if (workout.suspended) "Suspended" else when (workout.status) {
                CompletionState.COMPLETED -> "Completed"
                CompletionState.SKIPPED -> "Skipped"
                CompletionState.UNKNOWN -> if (LocalDate.parse(workout.date) < today) "Unreported" else "Planned"
            }}")
            if (!workout.suspended) {
            if (workout.expectedRpeMin != null && workout.expectedRpeMax != null) {
                Text("Expected overall RPE: ${workout.expectedRpeMin}–${workout.expectedRpeMax} / 10")
            }
            workout.pace?.let {
                Text("Main-set running pace: ${formatRunTime((it.fasterMinutesPerKm * 60).roundToInt())}–${formatRunTime((it.slowerMinutesPerKm * 60).roundToInt())} / km")
            }
            workout.segments.forEachIndexed { index, segment ->
                Text("${index + 1}. ${segment.instruction} · ${formatRunTime(segment.durationSeconds)}")
            }
            }
            workout.explanation?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
            Text("Training material: Zoned", style = MaterialTheme.typography.labelSmall)
        }
    }
}

fun formatRunTime(seconds: Int): String = ReminderPlanning.duration(seconds)
fun formatRunDate(date: LocalDate): String = date.format(DateTimeFormatter.ofPattern("EEE d MMM yyyy", Locale.ENGLISH))
