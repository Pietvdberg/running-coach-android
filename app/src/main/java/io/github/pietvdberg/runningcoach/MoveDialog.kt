package io.github.pietvdberg.runningcoach

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.LocalDate

@Composable
fun MoveDialog(coach: TrainingCoach, workoutId: String, onClose: () -> Unit, onChanged: () -> Unit) {
    val workout = coach.snapshot().workouts.find { it.id == workoutId }
    var date by rememberSaveable(workoutId) { mutableStateOf(workout?.date?.let { maxOf(LocalDate.parse(it), coach.today()).toString() } ?: coach.today().toString()) }
    var result by remember { mutableStateOf<MoveResult?>(null) }
    fun move(target: String) {
        result = coach.requestMove(workoutId, target)
        if (result!!.accepted) { onChanged(); onClose() }
    }
    AlertDialog(onDismissRequest = onClose, title = { Text("Move workout") }, text = {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(workout?.let { "${it.date} · ${it.title}" } ?: "Workout unavailable")
            Text("The full session must fit availability and leave a rest day between sessions. A skipped run does not become a backlog.")
            OutlinedTextField(date, { date = it }, label = { Text("Requested date (YYYY-MM-DD)") }, singleLine = true)
            result?.explanation?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            result?.alternatives?.forEach { alternative ->
                TextButton(onClick = { move(alternative) }) { Text("Use $alternative") }
            }
        }
    }, confirmButton = { TextButton(onClick = { move(date) }) { Text("Check and move") } },
        dismissButton = { TextButton(onClick = onClose) { Text("Keep current plan") } })
}
