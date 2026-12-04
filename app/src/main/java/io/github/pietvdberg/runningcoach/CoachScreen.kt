package io.github.pietvdberg.runningcoach

import androidx.compose.foundation.layout.*
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun CoachScreen(coach: TrainingCoach, refreshVersion: Int = 0, requestedWorkoutId: String? = null,
    requestVersion: Int = 0, testEnvironment: Boolean = false, onOpenTest: (() -> Unit)? = null, onRequestConsumed: () -> Unit = {}) {
    val state by coach.states.collectAsState()
    var dataGeneration by rememberSaveable { mutableIntStateOf(0) }
    var dataNotice by rememberSaveable { mutableStateOf<String?>(null) }
    var settings by rememberSaveable { mutableStateOf(false) }
    var selectedWorkoutId by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(coach, refreshVersion) {
        coach.reviewDue()
        coach.reconcileReminders()
    }
    var editing by rememberSaveable { mutableStateOf(state.goal == null) }
    var editingProfile by rememberSaveable { mutableStateOf(state.profile == null) }
    var planningError by rememberSaveable { mutableStateOf<String?>(null) }
    var movingWorkoutId by rememberSaveable { mutableStateOf<String?>(null) }
    var history by rememberSaveable { mutableStateOf(false) }
    var reporting by rememberSaveable { mutableStateOf(false) }
    var reportWorkoutId by rememberSaveable { mutableStateOf<String?>(null) }
    var reportId by rememberSaveable { mutableStateOf<String?>(null) }
    BackHandler(enabled = (editingProfile && !editing && state.goal != null) || (state.block != null && editing)) {
        editing = false
        editingProfile = false
    }
    LaunchedEffect(requestedWorkoutId, requestVersion) {
        if (requestedWorkoutId != null) {
            selectedWorkoutId = requestedWorkoutId; settings = false; history = false; reporting = false
            editing = false; editingProfile = false; movingWorkoutId = null
            onRequestConsumed()
        }
    }
    val palette = lightColorScheme(
        primary = Color(0xFF176B4B), onPrimary = Color.White,
        background = Color(0xFFF6F7F1), surface = Color(0xFFF6F7F1),
        secondaryContainer = Color(0xFFDCEBDD)
    )
    MaterialTheme(colorScheme = palette) {
        movingWorkoutId?.let { id -> MoveDialog(coach, id, onClose = { movingWorkoutId = null }) }
        Surface(Modifier.fillMaxSize()) {
            if (settings) {
                SettingsScreen(coach, state, refreshVersion, testEnvironment, onOpenTest, onClose = { settings = false }, onDataReplaced = { notice ->
                    dataGeneration++; dataNotice = notice; settings = false; history = false; reporting = false
                    selectedWorkoutId = null; movingWorkoutId = null; reportId = null; reportWorkoutId = null; planningError = null
                    editing = coach.snapshot().goal == null; editingProfile = coach.snapshot().profile == null
                })
            } else if (reporting) {
                ReportScreen(coach, reportWorkoutId, reportId, onClose = { reporting = false }, onSaved = {
                    reporting = false; history = true
                })
            } else if (history) {
                HistoryScreen(coach, state, onClose = { history = false }, onReport = { workoutId, existingId ->
                    reportWorkoutId = workoutId; reportId = existingId; reporting = true
                }, onMove = { movingWorkoutId = it })
            } else if (selectedWorkoutId != null) {
                WorkoutDetailScreen(state, selectedWorkoutId!!, coach.today(), onClose = { selectedWorkoutId = null }, onReport = { id ->
                    reportWorkoutId = id; reportId = state.reports.find { it.workoutId == id }?.id; reporting = true
                }, onMove = { movingWorkoutId = it })
            } else if (state.block != null && !editing && !editingProfile) {
                PlanDashboard(state, coach.today(), coach.policySettings(), onDetail = {
                    coach.savePlanDetail(it)

                }, onEditGoal = { editing = true }, onEditProfile = { editingProfile = true },
                    onHistory = { history = true }, onReport = { workoutId ->
                        reportWorkoutId = workoutId; reportId = state.reports.find { it.workoutId == workoutId }?.id; reporting = true
                    }, onDiscomfortAnswer = { id, accept ->
                        coach.respondToDiscomfort(id, accept)
                    }, onResolveDiscomfort = { id, area ->
                        planningError = runCatching { coach.resolveDiscomfort(id, area) }.exceptionOrNull()?.message
                        if (planningError == null) dataNotice = "$area follow-up marked resolved. Your original report stays in History."
                    }, onContinue = { id ->
                        planningError = runCatching { coach.continueBlock(id) }.exceptionOrNull()?.message
                    }, error = planningError, onMove = { movingWorkoutId = it }, onSettings = { settings = true }, notice = dataNotice)
            } else {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier.widthIn(max = 640.dp).fillMaxWidth().safeDrawingPadding()
                    .imePadding().verticalScroll(rememberScrollState()).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("RUNNING COACH", style = MaterialTheme.typography.labelLarge, color = palette.primary)
                if (editingProfile && !editing) {
                    TextButton(onClick = { editingProfile = false }) { Text("Back") }
                    Text("Training preferences", style = MaterialTheme.typography.headlineMedium)
                } else {
                    Text("A goal worth\nrunning toward.", style = MaterialTheme.typography.headlineLarge)
                    Text("A plan that fits your days. Feedback that shapes your next run.")
                }
                dataNotice?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
                TextButton(onClick = { settings = true }) { Text("Settings and data") }
                if (!editingProfile || editing) {
                if (editing || state.goal == null) {
                    key(dataGeneration, state.goal?.toString()) {
                    GoalForm(state.goal) { goal ->
                        coach.saveGoal(goal)

                        editing = false
                    }
                    }
                } else {
                    val goal = state.goal!!
                    Card {
                        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("YOUR GOAL", style = MaterialTheme.typography.labelLarge)
                            Text(goal.distance.label, style = MaterialTheme.typography.headlineMedium)
                            Text("in ${goal.targetSeconds / 60} min ${goal.targetSeconds % 60} sec")
                            Text(goal.deadline?.let { "Target date: $it" } ?: "Flexible timeline")
                            Text("Goal saved on this phone.")
                            OutlinedButton(onClick = { editing = true }) { Text("Edit goal") }
                        }
                    }
                }
                }
                if (!editing && state.goal != null) {
                    if (editingProfile) {
                        key(dataGeneration, state.profile?.toString()) {
                        ProfileForm(state.profile) { profile ->
                            coach.saveProfile(profile)

                            editingProfile = false
                        }
                        }
                    } else if (state.profile == null) {
                        OutlinedButton(onClick = { editingProfile = true }) { Text("Set training preferences") }
                    } else {
                        Card {
                            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("YOUR TRAINING DAYS", style = MaterialTheme.typography.labelLarge)
                                Text(state.profile!!.availableMinutes.keys.sorted().joinToString(" · ") { dayName(it) })
                                Text("Longer run: ${dayName(state.profile!!.longRunDay)}")
                                Text("Preferences saved. You can update them anytime.")
                                OutlinedButton(onClick = { editingProfile = true }) { Text("Edit training preferences") }
                            }
                        }
                        planningError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        Button(onClick = {
                            planningError = runCatching {
                                coach.generatePlan()

                            }.exceptionOrNull()?.message
                        }, modifier = Modifier.fillMaxWidth()) { Text("Create my training block") }
                    }
                }
                Text("Your data stays on this phone.", style = MaterialTheme.typography.bodySmall)
            }
            }
            }
        }
    }
}

private fun dayName(day: Int): String = DayOfWeek.of(day).getDisplayName(TextStyle.SHORT, Locale.ENGLISH)

@Composable
private fun ProfileForm(profile: RunnerProfile?, save: (RunnerProfile) -> Unit) {
    var selected by rememberSaveable { mutableStateOf(profile?.availableMinutes?.keys?.toList() ?: listOf(2, 4, 7)) }
    var limits by rememberSaveable { mutableStateOf((1..7).associateWith { (profile?.availableMinutes?.get(it) ?: if (it == 7) 60 else 45).toString() }) }
    var longRun by rememberSaveable { mutableIntStateOf(profile?.longRunDay ?: 7) }
    var weekly by rememberSaveable { mutableStateOf(profile?.weeklyKm?.toString().orEmpty()) }
    var performances by rememberSaveable {
        mutableStateOf(SUPPORTED_PERFORMANCE_METRES.associateWith { metres ->
            profile?.performances?.find { it.distanceMetres == metres }?.let {
                "%d:%02d".format(it.elapsedSeconds / 60, it.elapsedSeconds % 60)
            }.orEmpty()
        })
    }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    Text("Starting level", style = MaterialTheme.typography.titleLarge)
    Text("Your current level sets the starting workload. Add a recent finishing time and current weekly distance. If either is unknown, the plan starts with walk/run training. These are current performances, not your goal times.")
    OutlinedTextField(
        weekly, { weekly = it }, label = { Text("Current weekly distance in km (optional)") },
        supportingText = { Text("Leave blank if unknown. Enter 0 if you currently don't run.") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
    Text("Enter a finishing time in minutes or mm:ss. Leave all blank to start with a beginner pathway.")
    SUPPORTED_PERFORMANCE_METRES.forEach { metres ->
        OutlinedTextField(
            performances.getValue(metres), { performances = performances + (metres to it) },
            label = { Text("${metres / 1000} km finishing time") }, singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }

    Text("Make room for running", style = MaterialTheme.typography.titleLarge)
    Text("Choose available days and your full-session time limits. Mark your preferred longer-run day.")
    (1..7).forEach { day ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Checkbox(checked = day in selected, onCheckedChange = { enabled ->
                selected = if (enabled) (selected + day).distinct() else selected - day
            })
            Text(dayName(day), modifier = Modifier.width(36.dp).padding(top = 16.dp))
            OutlinedTextField(
                limits.getValue(day), { limits = limits + (day to it) },
                label = { Text("${dayName(day)} max minutes") }, singleLine = true, enabled = day in selected,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f)
            )
            Column {
                Text("Long", style = MaterialTheme.typography.labelSmall)
                RadioButton(selected = longRun == day, onClick = { longRun = day }, enabled = day in selected)
            }
        }
    }
    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    Button(onClick = {
        error = runCatching {
            val days = selected.associateWith { day ->
                limits.getValue(day).toIntOrNull() ?: error("Enter a whole-minute limit for ${dayName(day)}.")
            }
            val km = weekly.trim().takeIf { it.isNotEmpty() }?.let {
                it.toDoubleOrNull() ?: error("Enter a valid weekly distance or leave it blank.")
            }
            val known = performances.mapNotNull { (metres, value) ->
                value.trim().takeIf { it.isNotEmpty() }?.let { Performance(metres, parsePerformance(it)) }
            }
            save(RunnerProfile(days, longRun, km, known))
        }.exceptionOrNull()?.message
    }, modifier = Modifier.fillMaxWidth()) { Text("Save training preferences") }
}

fun parsePerformance(value: String): Int {
    val parts = value.split(':')
    val seconds = if (parts.size == 2) {
        val mins = parts[0].toLongOrNull() ?: error("Use minutes or mm:ss for a finishing time.")
        val secs = parts[1].toIntOrNull() ?: error("Use minutes or mm:ss for a finishing time.")
        require(mins >= 0 && mins <= Int.MAX_VALUE / 60 && secs in 0..59) { "Use valid minutes and seconds." }
        mins * 60.0 + secs
    } else {
        require(parts.size == 1) { "Use minutes or mm:ss for a finishing time." }
        (value.toDoubleOrNull() ?: error("Use minutes or mm:ss for a finishing time.")) * 60
    }
    require(seconds.isFinite() && seconds >= 1 && seconds <= Int.MAX_VALUE) { "Performance time must be positive." }
    return kotlin.math.round(seconds).toInt()
}

@Composable
private fun GoalForm(goal: Goal?, save: (Goal) -> Unit) {
    var distance by rememberSaveable { mutableStateOf(goal?.distance ?: GoalDistance.TEN_K) }
    var minutes by rememberSaveable { mutableStateOf(((goal?.targetSeconds ?: 2700) / 60).toString()) }
    var seconds by rememberSaveable { mutableStateOf(((goal?.targetSeconds ?: 2700) % 60).toString()) }
    var deadline by rememberSaveable { mutableStateOf(goal?.deadline.orEmpty()) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    Text("Choose your distance", style = MaterialTheme.typography.titleMedium)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        GoalDistance.entries.forEach { option ->
            FilterChip(selected = distance == option, onClick = { distance = option }, label = { Text(option.label) })
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            minutes, { minutes = it }, label = { Text("Minutes") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f)
        )
        OutlinedTextField(
            seconds, { seconds = it }, label = { Text("Seconds") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f)
        )
    }
    OutlinedTextField(
        deadline, { deadline = it }, label = { Text("Target date (optional)") },
        placeholder = { Text("YYYY-MM-DD") }, supportingText = { Text("Leave blank for a flexible timeline.") },
        singleLine = true, modifier = Modifier.fillMaxWidth()
    )
    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    Button(onClick = {
        error = runCatching {
            val mins = minutes.toLongOrNull() ?: error("Enter a whole number of minutes.")
            val secs = seconds.toLongOrNull() ?: error("Enter seconds from 0 to 59.")
            require(mins >= 0 && secs in 0..59) { "Use nonnegative minutes and seconds from 0 to 59." }
            require(mins <= Int.MAX_VALUE / 60L) { "Finishing time is too large." }
            val total = mins * 60 + secs
            require(total in 1..Int.MAX_VALUE.toLong()) { "Finishing time must be greater than zero." }
            val date = deadline.trim().takeIf { it.isNotEmpty() }
            require(date == null || runCatching { LocalDate.parse(date) }.isSuccess) { "Use YYYY-MM-DD for the target date." }
            save(Goal(distance, total.toInt(), date))
        }.exceptionOrNull()?.message
    }, modifier = Modifier.fillMaxWidth()) { Text("Save running goal") }
}
