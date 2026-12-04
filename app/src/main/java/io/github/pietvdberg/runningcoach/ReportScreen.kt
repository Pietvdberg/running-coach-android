package io.github.pietvdberg.runningcoach

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.UUID

@Composable
fun ReportScreen(coach: TrainingCoach, workoutId: String?, reportId: String?, onClose: () -> Unit, onSaved: () -> Unit) {
    val state = coach.snapshot()
    val existing = state.reports.find { it.id == reportId }
    val workout = state.workouts.find { it.id == workoutId }
    val initialTime = existing?.let { Instant.parse(it.occurredAt).atZone(coach.zone()) } ?: coach.now().atZone(coach.zone())
    val id = rememberSaveable { existing?.id ?: UUID.randomUUID().toString() }
    var date by rememberSaveable { mutableStateOf(existing?.let { initialTime.toLocalDate().toString() } ?: workout?.date ?: coach.today().toString()) }
    var time by rememberSaveable { mutableStateOf(initialTime.format(DateTimeFormatter.ofPattern("HH:mm"))) }
    var distance by rememberSaveable { mutableStateOf(existing?.distanceKm?.toString().orEmpty()) }
    var elapsed by rememberSaveable { mutableStateOf(existing?.elapsedSeconds?.let(::formatRunTime).orEmpty()) }
    var rpe by rememberSaveable { mutableStateOf(existing?.rpe?.toString().orEmpty()) }
    var deviation by rememberSaveable { mutableStateOf(existing?.deviation.orEmpty()) }
    var unfinished by rememberSaveable { mutableStateOf(existing?.unfinished ?: false) }
    var context by rememberSaveable { mutableStateOf(existing?.context ?: EffortContext.UNANSWERED) }
    var areas by rememberSaveable { mutableStateOf(existing?.discomfort?.map { it.area } ?: emptyList<String>()) }
    var courses by rememberSaveable { mutableStateOf(existing?.discomfort?.map { it.course } ?: emptyList<DiscomfortCourse>()) }
    var sharp by rememberSaveable { mutableStateOf(existing?.discomfort?.map { it.sharp } ?: emptyList<Boolean>()) }
    var limiting by rememberSaveable { mutableStateOf(existing?.discomfort?.map { it.activityLimiting } ?: emptyList<Boolean>()) }
    var resolved by rememberSaveable { mutableStateOf(existing?.discomfort?.map { it.resolved } ?: emptyList<Boolean>()) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    BackHandler(onBack = onClose)
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 640.dp).fillMaxWidth().safeDrawingPadding().imePadding()
            .verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TextButton(onClick = onClose) { Text("Back to plan") }
            Text(if (existing == null) "Record your run" else "Edit run report", style = MaterialTheme.typography.headlineMedium)
            workout?.let { Text("${it.date} · ${it.title}") } ?: Text("Unscheduled run · no prescribed effort assumed")
            Text("Whole-session totals include warm-up, recovery intervals and cooldown. Use total elapsed time, not moving time or just fast repetitions. Every measurement is optional.")
            OutlinedTextField(date, { date = it }, label = { Text("Run date (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(time, { time = it }, label = { Text("Run time (HH:mm, local)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(distance, { distance = it }, label = { Text("Actual whole-session distance (km)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(elapsed, { elapsed = it }, label = { Text("Total elapsed time (minutes or mm:ss)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Text("Overall session effort · 1–10", style = MaterialTheme.typography.titleMedium)
            Text("1–2 very easy · 3–4 easy · 5–6 moderate/hard · 7–8 very hard · 9–10 near-maximal/maximal. Rate the entire session shortly afterward; you can edit later.")
            OutlinedTextField(rpe, { rpe = it }, label = { Text("Overall RPE (optional)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
            Text("Prescribed interval structure is assumed followed unless you describe a change. This does not imply any measured splits.", style = MaterialTheme.typography.bodySmall)
            OutlinedTextField(deviation, { deviation = it }, label = { Text("What changed from the plan? (optional)") }, modifier = Modifier.fillMaxWidth())
            CheckRow("Could not finish the intended session", unfinished) { unfinished = it }
            val upper = existing?.prescribedWorkout?.expectedRpeMax ?: workout?.expectedRpeMax
            if (unfinished || context != EffortContext.UNANSWERED || ((rpe.toIntOrNull() ?: 0) >= (upper ?: 10) + 2)) {
                Text("What best explains the unexpected effort or unfinished session?", style = MaterialTheme.typography.titleMedium)
                EffortContext.entries.forEach { option ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(context == option, onClick = { context = option })
                        Text(when (option) {
                            EffortContext.UNANSWERED -> "Answer later (no effort-based increase)"
                            EffortContext.EFFORT -> "Effort itself; followed the planned session"
                            EffortContext.CONDITIONS -> "Conditions, such as heat or terrain"
                            EffortContext.ILLNESS -> "Illness"
                            EffortContext.TIME -> "Ran out of time"
                            EffortContext.CHANGED_WORKOUT -> "Changed the workout"
                        })
                    }
                }
            }
            Text("Discomfort follow-up", style = MaterialTheme.typography.titleMedium)
            Text("Record the affected area (including left/right) and whether this is new, recurring or worsening. An unresolved flag blocks automatic increases.")
            areas.indices.forEach { index ->
                OutlinedTextField(areas[index], { value -> areas = areas.toMutableList().also { it[index] = value } }, label = { Text("Affected area ${index + 1}") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DiscomfortCourse.entries.forEach { course ->
                        FilterChip(courses[index] == course, onClick = { courses = courses.toMutableList().also { it[index] = course } }, label = { Text(course.name.lowercase().replaceFirstChar { it.uppercase() }) })
                    }
                }
                CheckRow("Sharp pain", sharp[index]) { value -> sharp = sharp.toMutableList().also { it[index] = value } }
                CheckRow("Limits normal activity", limiting[index]) { value -> limiting = limiting.toMutableList().also { it[index] = value } }
                CheckRow("Follow-up resolved for this area", resolved[index]) { value -> resolved = resolved.toMutableList().also { it[index] = value } }
                TextButton(onClick = {
                    areas = areas.filterIndexed { i, _ -> i != index }; courses = courses.filterIndexed { i, _ -> i != index }
                    sharp = sharp.filterIndexed { i, _ -> i != index }; limiting = limiting.filterIndexed { i, _ -> i != index }
                    resolved = resolved.filterIndexed { i, _ -> i != index }
                }) { Text("Remove this area from this report") }
            }
            OutlinedButton(onClick = {
                areas = areas + ""; courses = courses + DiscomfortCourse.NEW
                sharp = sharp + false; limiting = limiting + false; resolved = resolved + false
            }) { Text("Add affected area") }
            existing?.let {
                Text("First entered: ${it.enteredAt}\nLast edited: ${it.editedAt ?: "never"}", style = MaterialTheme.typography.bodySmall)
            }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(onClick = {
                error = runCatching {
                    val km = distance.trim().takeIf { it.isNotEmpty() }?.let { it.toDoubleOrNull() ?: error("Enter a valid distance or leave it blank.") }
                    val seconds = elapsed.trim().takeIf { it.isNotEmpty() }?.let(::parsePerformance)
                    val effort = rpe.trim().takeIf { it.isNotEmpty() }?.let { it.toIntOrNull() ?: error("Use a whole number from 1 to 10.") }
                    val occurred = LocalDateTime.of(LocalDate.parse(date), LocalTime.parse(time)).atZone(coach.zone()).toInstant().toString()
                    coach.saveReport(ReportInput(id, workoutId, occurred, km, seconds, effort, deviation, unfinished, context,
                        areas.indices.map { Discomfort(areas[it], courses[it], sharp[it], limiting[it], resolved[it]) }))
                    onSaved()
                }.exceptionOrNull()?.message
            }, modifier = Modifier.fillMaxWidth()) { Text(if (existing == null) "Save completed run" else "Save report changes") }
        }
    }
}

@Composable
private fun CheckRow(label: String, checked: Boolean, change: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(checked, onCheckedChange = change); Text(label) }
}
