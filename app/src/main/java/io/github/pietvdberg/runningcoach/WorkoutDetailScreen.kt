package io.github.pietvdberg.runningcoach

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.LocalDate

@Composable
fun WorkoutDetailScreen(state: CoachState, id: String, today: LocalDate, onClose: () -> Unit,
    onReport: (String) -> Unit, onMove: (String) -> Unit) {
    BackHandler(onBack = onClose)
    val workout = state.workouts.find { it.id == id }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 640.dp).fillMaxWidth().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TextButton(onClick = onClose) { Text("Back to plan") }
            Text("Your workout", style = MaterialTheme.typography.headlineMedium)
            if (workout == null) Text("This workout is no longer available. Open the plan for current training.")
            else {
                WorkoutCard(workout, today)
                if (LocalDate.parse(workout.date) <= today) Button(onClick = { onReport(id) }) { Text("Report / edit this run") }
                if (workout.blockId == state.block?.id && state.reports.none { it.workoutId == id }) OutlinedButton(onClick = { onMove(id) }) { Text("Move workout") }
            }
        }
    }
}
