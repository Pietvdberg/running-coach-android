package io.github.pietvdberg.runningcoach

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.math.roundToInt

private class DraftCheckpoint(var value: RunDraft, var dirty: Boolean)

@Composable
fun ReportScreen(coach: TrainingCoach, workoutId: String?, reportId: String?, onClose: () -> Unit, onSaved: () -> Unit,
    onDraftChange: (RunDraft) -> Unit = {}, onExited: ((LogSaveResult) -> Unit)? = null) {
    val saver = remember { Saver<RunDraft, String>(save = { Json.encodeToString(it) }, restore = { Json.decodeFromString<RunDraft>(it) }) }
    var draft by rememberSaveable(workoutId, reportId, stateSaver = saver) { mutableStateOf(coach.openRunDraft(workoutId, reportId)) }
    var dirty by rememberSaveable { mutableStateOf(false) }
    var details by rememberSaveable { mutableStateOf(false) }
    var discard by remember { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val checkpoint = remember { DraftCheckpoint(draft, dirty) }
    val owner = LocalLifecycleOwner.current
    fun change(next: RunDraft) {
        draft = next; dirty = true; checkpoint.value = next; checkpoint.dirty = true
        error = null; onDraftChange(next)
    }
    fun finish(automatic: Boolean) {
        error = runCatching {
            val result = coach.finishRunDraft(draft, automatic)
            if (onExited != null) onExited(result) else if (result.completed) onSaved() else onClose()
        }.exceptionOrNull()?.message
    }
    SideEffect { checkpoint.value = draft; checkpoint.dirty = dirty; onDraftChange(draft) }
    LaunchedEffect(draft, dirty) {
        if (dirty) {
            delay(250)
            try { withContext(Dispatchers.IO) { coach.saveRunDraft(draft) } }
            catch (failure: Exception) { if (failure is kotlinx.coroutines.CancellationException) throw failure; error = "Draft could not be saved. ${failure.message.orEmpty()}" }
        }
    }
    DisposableEffect(owner, draft.id) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE && checkpoint.dirty) {
                error = runCatching { coach.saveRunDraft(checkpoint.value) }.exceptionOrNull()?.let { "Draft could not be saved. ${it.message.orEmpty()}" }
            }
        }
        owner.lifecycle.addObserver(observer)
        onDispose {
            owner.lifecycle.removeObserver(observer)
            if (checkpoint.dirty) runCatching { coach.saveRunDraft(checkpoint.value) }
        }
    }
    BackHandler { finish(true) }
    val state by coach.states.collectAsState()
    val prescribed = draft.originalReport?.prescribedWorkout ?: state.workouts.find { it.id == draft.workoutId }
    val upper = prescribed?.expectedRpeMax
    Column(Modifier.fillMaxSize().imePadding().padding(horizontal = 20.dp)) {
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TextButton(onClick = { finish(true) }) { Text("Back") }
            Text(if (draft.originalReport == null) "Record your run" else "Edit run report", style = MaterialTheme.typography.headlineMedium)
            Text(prescribed?.title ?: "Unscheduled run", style = MaterialTheme.typography.titleMedium)
            Text("Whole-session totals include warm-up, recovery intervals and cooldown. Use total elapsed time.", style = MaterialTheme.typography.bodyMedium)
            OutlinedTextField(draft.distance, { change(draft.copy(distance = it)) }, label = { Text("Actual whole-session distance (km)") },
                supportingText = { Text("Needed for automatic save on exit.") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(draft.elapsed, { change(draft.copy(elapsed = it)) }, label = { Text("Total elapsed time (minutes or mm:ss)") },
                supportingText = { Text("Optional · elapsed time, not moving time") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Overall effort (RPE)", style = MaterialTheme.typography.titleMedium)
                        Text(draft.rpe?.let { "$it / 10" } ?: "Not rated", color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(value = draft.rpe?.toFloat() ?: 5f, onValueChange = { change(draft.copy(rpe = it.roundToInt())) },
                        valueRange = 1f..10f, steps = 8, modifier = Modifier.fillMaxWidth().semantics { stateDescription = draft.rpe?.let { "$it out of 10" } ?: "Not rated; adjust to select effort" })
                    Text("1–2 very easy · 3–4 easy · 5–6 moderate/hard · 7–8 very hard · 9–10 near-maximal/maximal.", style = MaterialTheme.typography.bodySmall)
                    if (draft.rpe != null) TextButton(onClick = { change(draft.copy(rpe = null)) }) { Text("Clear effort rating") }
                }
            }
            CheckRow("Could not finish the intended session", draft.unfinished) { change(draft.copy(unfinished = it)) }
            OutlinedButton(onClick = { change(draft.copy(discomfort = draft.discomfort + Discomfort("", DiscomfortCourse.NEW))) }, modifier = Modifier.fillMaxWidth()) { Text("Add pain / discomfort") }
            draft.discomfort.forEachIndexed { index, flag ->
                fun update(next: Discomfort) = change(draft.copy(discomfort = draft.discomfort.toMutableList().also { it[index] = next }))
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(flag.area, { update(flag.copy(area = it)) }, label = { Text("Affected area ${index + 1}") }, modifier = Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            DiscomfortCourse.entries.forEach { course -> FilterChip(flag.course == course,
                                onClick = { update(flag.copy(course = course)) }, label = { Text(course.name.lowercase().replaceFirstChar { it.uppercase() }) }) }
                        }
                        CheckRow("Sharp pain", flag.sharp) { update(flag.copy(sharp = it)) }
                        CheckRow("Limits normal activity", flag.activityLimiting) { update(flag.copy(activityLimiting = it)) }
                        if (draft.originalReport != null) CheckRow("Follow-up resolved for this area", flag.resolved) { update(flag.copy(resolved = it)) }
                        TextButton(onClick = { change(draft.copy(discomfort = draft.discomfort.filterIndexed { i, _ -> i != index })) }) { Text("Remove this area from this report") }
                    }
                }
            }
            if (draft.unfinished || draft.context != EffortContext.UNANSWERED || (draft.rpe ?: 0) >= (upper ?: 10) + coach.policySettings().unexpectedEffortExcess) {
                Text("What best explains the unexpected effort or unfinished session?", style = MaterialTheme.typography.titleMedium)
                EffortContext.entries.forEach { option ->
                    Row(Modifier.fillMaxWidth().toggleable(draft.context == option, role = Role.RadioButton, onValueChange = { change(draft.copy(context = option)) }), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(draft.context == option, onClick = null)
                        Text(when (option) {
                            EffortContext.UNANSWERED -> "Answer later (no effort-based increase)"; EffortContext.EFFORT -> "Effort itself; followed the planned session"
                            EffortContext.CONDITIONS -> "Conditions, such as heat or terrain"; EffortContext.ILLNESS -> "Illness"
                            EffortContext.TIME -> "Ran out of time"; EffortContext.CHANGED_WORKOUT -> "Changed the workout"
                        })
                    }
                }
            }
            TextButton(onClick = { details = !details }) { Text(if (details) "Hide additional details" else "Date, type & session details") }
            if (details) {
                OutlinedTextField(draft.date, { change(draft.copy(date = it)) }, label = { Text("Run date (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(draft.time, { change(draft.copy(time = it)) }, label = { Text("Run time (HH:mm, local)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (draft.workoutId == null) RunTypePicker(draft.declaredType, onChange = { change(draft.copy(declaredType = it)) })
                OutlinedTextField(draft.deviation, { change(draft.copy(deviation = it)) }, label = { Text("What changed from the plan? (optional)") }, modifier = Modifier.fillMaxWidth())
                Text(if (prescribed?.suspended == true) "This prescription was suspended; no planned interval structure is assumed."
                    else "Prescribed interval structure is assumed followed unless you describe a change. No measured splits are inferred.", style = MaterialTheme.typography.bodySmall)
                draft.originalReport?.let { Text("First entered: ${it.enteredAt}\nLast edited: ${it.editedAt ?: "never"}", style = MaterialTheme.typography.bodySmall) }
            }
            Text("Leaving with valid distance records the run. Without it, or with invalid input, a draft is kept. Save explicitly to record missing measurements.", style = MaterialTheme.typography.bodySmall)
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
        HorizontalDivider()
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { error = null; discard = true }) { Text("Discard") }
            Button(onClick = { finish(false) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                Text(if (draft.originalReport == null) "Save completed run" else "Save report changes")
            }
        }
    }
    if (discard) AlertDialog(onDismissRequest = { discard = false }, title = { Text("Discard this draft?") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("This leaves without automatic completion. An existing saved report remains unchanged.")
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        } },
        confirmButton = { TextButton(onClick = {
            error = runCatching {
                coach.discardRunDraft(draft); discard = false
                val result = LogSaveResult(false, message = "Draft discarded.")
                if (onExited != null) onExited(result) else onClose()
            }.exceptionOrNull()?.let { "Draft could not be discarded. ${it.message.orEmpty()} Try again or keep editing." }
        }) { Text("Discard draft") } }, dismissButton = { TextButton(onClick = { discard = false }) { Text("Keep editing") } })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RunTypePicker(selected: RunType?, onChange: (RunType?) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(selected?.label ?: "Unclassified", {}, readOnly = true, label = { Text("Run type (optional)") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) }, modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth())
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            RunType.entries.forEach { type -> DropdownMenuItem(text = { Text(type.label) }, onClick = { onChange(type); expanded = false }) }
        }
    }
}

@Composable
internal fun CheckRow(label: String, checked: Boolean, change: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(checked, role = Role.Checkbox, onValueChange = change), verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked, onCheckedChange = null); Text(label)
    }
}
