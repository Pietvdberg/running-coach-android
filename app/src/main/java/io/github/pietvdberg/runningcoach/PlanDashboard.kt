package io.github.pietvdberg.runningcoach

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun PlanDashboard(
    state: CoachState, today: LocalDate, policy: PolicySettings, onDetail: (PlanDetail) -> Unit,
    onEditGoal: () -> Unit, onEditProfile: () -> Unit,
    onHistory: () -> Unit, onReport: (String) -> Unit, onDiscomfortAnswer: (String, Boolean) -> Unit, onResolveDiscomfort: (String, String) -> Unit, onContinue: (String) -> Unit, error: String?, onMove: (String) -> Unit, onSettings: () -> Unit, notice: String?
) {
    val detail = state.preferences.detail
    val listState = rememberLazyListState()
    LaunchedEffect(detail) { listState.scrollToItem(0) }
    val weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val detailedEnd = when (detail) {
        PlanDetail.DAY -> today
        PlanDetail.WEEK -> today.plusDays(6)
        PlanDetail.ALL -> LocalDate.MAX
    }
    val visible = state.workouts.filter {
        val date = LocalDate.parse(it.date)
        when (detail) {
            PlanDetail.DAY -> date == today
            PlanDetail.WEEK -> date >= today && date <= detailedEnd
            PlanDetail.ALL -> true
        }
    }
    val markers = state.workouts.map { LocalDate.parse(it.date) }.distinct().filter {
        it > detailedEnd && it < weekStart.plusWeeks(3)
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 640.dp).fillMaxSize().safeDrawingPadding().padding(horizontal = 24.dp).testTag("plan-content")) {
            Spacer(Modifier.height(16.dp))
            Text("RUNNING COACH", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
            Text("Your next step.", style = MaterialTheme.typography.headlineLarge)
            Text("${state.goal!!.distance.label} in ${formatRunTime(state.goal!!.targetSeconds)}")
            state.goal!!.deadline?.let { Text("Goal date: $it", style = MaterialTheme.typography.bodySmall) }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TextButton(onClick = onEditGoal) { Text("Edit goal") }
                TextButton(onClick = onEditProfile) { Text("Training preferences") }
            }
            Row {
                TextButton(onClick = onHistory) { Text("History / log run") }
                TextButton(onClick = onSettings) { Text("Settings and data") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PlanDetail.entries.forEach { mode ->
                    FilterChip(selected = detail == mode, onClick = { onDetail(mode) }, label = {
                        Text(when (mode) { PlanDetail.DAY -> "Day"; PlanDetail.WEEK -> "Week"; PlanDetail.ALL -> "All" })
                    })
                }
            }
            LazyColumn(Modifier.weight(1f), state = listState, verticalArrangement = Arrangement.spacedBy(16.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                if (notice != null) item { Text(notice, color = MaterialTheme.colorScheme.primary) }
                item {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("YOUR TRAINING BLOCK", style = MaterialTheme.typography.labelLarge)
                            Text("${state.block!!.startDate} — ${state.block!!.endDate}", style = MaterialTheme.typography.titleMedium)
                            Text(state.block!!.description, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                item {
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    ReviewCards(state, policy, today, onDiscomfortAnswer, onResolveDiscomfort, onContinue)
                }
                item { Text(when (detail) { PlanDetail.DAY -> "Today · ${formatRunDate(today)}"; PlanDetail.WEEK -> "Next 7 days · ${formatRunDate(today)} — ${formatRunDate(detailedEnd)}"; PlanDetail.ALL -> "All known training" }, style = MaterialTheme.typography.titleLarge) }
                if (visible.isEmpty()) item {
                    Text(if (detail == PlanDetail.DAY) "Rest day. Your next training day is shown below." else "No training scheduled in this view.")
                }
                items(visible, key = { it.id }) { workout ->
                    WorkoutCard(workout, today)
                    if (workout.blockId == state.block?.id && state.reports.none { it.workoutId == workout.id }) TextButton(onClick = { onMove(workout.id) }, modifier = Modifier.testTag("move-${workout.id}")) { Text("Move workout") }
                    if (LocalDate.parse(workout.date) <= today) TextButton(onClick = { onReport(workout.id) }) {
                        Text(if (state.reports.any { it.workoutId == workout.id }) "Edit run report" else "Report this run")
                    }
                }
                if (markers.isNotEmpty()) {
                    item { Text("Upcoming training days", style = MaterialTheme.typography.titleLarge) }
                    items(markers) { date ->
                        OutlinedCard(Modifier.fillMaxWidth()) {
                            Text("${formatRunDate(date)} · Training day", Modifier.padding(16.dp))
                        }
                    }
                }
                item {
                    Text("Zoned (https://zoned.run) · CC BY 4.0\nTraining rules and effort ranges are provisional prototype settings. Your data stays on this phone.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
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
