package io.github.pietvdberg.runningcoach

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.launch

private enum class Destination(val title: String, val menuLabel: String? = null) {
    TRAINING("Training", "Training"), SETUP("Set up your plan"), DASHBOARD("Dashboard", "Dashboard"),
    HISTORY("Run history", "Run history"), PREFERENCES("Goal & training", "Goal & training"),
    GOAL("Goal & training"), PROFILE("Goal & training"), SETTINGS("Settings", "Settings"), LOG("Log run"), WORKOUT("Your workout")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoachScreen(coach: TrainingCoach, refreshVersion: Int = 0, requestedWorkoutId: String? = null,
    requestVersion: Int = 0, testEnvironment: Boolean = false, onOpenTest: (() -> Unit)? = null, onRequestConsumed: () -> Unit = {}) {
    val state by coach.states.collectAsState()
    var route by rememberSaveable { mutableStateOf(if (state.block == null) Destination.SETUP else Destination.TRAINING) }
    var dataGeneration by rememberSaveable { mutableIntStateOf(0) }
    var notice by rememberSaveable { mutableStateOf<String?>(null) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var workoutId by rememberSaveable { mutableStateOf<String?>(null) }
    var reportId by rememberSaveable { mutableStateOf<String?>(null) }
    var focusReportId by rememberSaveable { mutableStateOf<String?>(null) }
    var moving by rememberSaveable { mutableStateOf<String?>(null) }
    var reviewOpen by rememberSaveable { mutableStateOf(false) }
    var latestDraft by remember { mutableStateOf<RunDraft?>(null) }
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    fun trainingRoute() = if (coach.snapshot().block == null) Destination.SETUP else Destination.TRAINING
    fun openLog(link: String?, existing: String? = null) {
        workoutId = link; reportId = existing
        latestDraft = coach.openRunDraft(link, existing); route = Destination.LOG; error = null
    }
    fun leaveLog(result: LogSaveResult) {
        notice = result.message; focusReportId = result.reportId
        latestDraft = null; route = trainingRoute(); error = null
    }
    fun navigate(destination: Destination) {
        error = runCatching {
            if (route == Destination.LOG) latestDraft?.let { draft ->
                val result = coach.finishRunDraft(draft, automatic = true)
                notice = result.message; focusReportId = result.reportId; latestDraft = null
            }
            route = if (destination == Destination.TRAINING) trainingRoute() else destination
        }.exceptionOrNull()?.message
        scope.launch { drawer.close() }
    }
    LaunchedEffect(coach, refreshVersion) { coach.reviewDue(); coach.reconcileReminders() }
    LaunchedEffect(requestedWorkoutId, requestVersion) {
        if (requestedWorkoutId != null) {
            val checkpoint = runCatching { latestDraft?.let { coach.saveRunDraft(it) } }
            if (checkpoint.isFailure) { error = checkpoint.exceptionOrNull()?.message; onRequestConsumed(); return@LaunchedEffect }
            latestDraft = null; workoutId = requestedWorkoutId; route = Destination.WORKOUT
            onRequestConsumed()
        }
    }
    BackHandler(enabled = route !in listOf(Destination.TRAINING, Destination.SETUP, Destination.LOG) && !drawer.isOpen) { route = trainingRoute() }
    CoachTheme(state.preferences.theme) {
        ModalNavigationDrawer(drawerState = drawer, drawerContent = {
            ModalDrawerSheet {
                Text("RUNNING COACH", Modifier.padding(24.dp), style = MaterialTheme.typography.titleLarge)
                Destination.entries.filter { it.menuLabel != null }.forEach { destination ->
                    val selected = route == destination || destination == Destination.TRAINING && route == Destination.SETUP ||
                        destination == Destination.PREFERENCES && route in listOf(Destination.GOAL, Destination.PROFILE)
                    NavigationDrawerItem(label = { Text(destination.menuLabel!!) }, selected = selected,
                        onClick = { navigate(destination) }, modifier = Modifier.padding(horizontal = 12.dp))
                }
                Spacer(Modifier.weight(1f))
                Text(if (testEnvironment) "TEST runner · separate data" else "Offline · data stays on this phone", Modifier.padding(24.dp), style = MaterialTheme.typography.bodySmall)
            }
        }) {
            Scaffold(topBar = { TopAppBar(title = { Text(route.title) }, navigationIcon = {
                IconButton(onClick = { scope.launch { drawer.open() } }, modifier = Modifier.semantics { contentDescription = "Open menu" }) { Text("☰", style = MaterialTheme.typography.headlineSmall) }
            }) }) { padding ->
                Surface(Modifier.fillMaxSize().padding(padding)) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    Column(Modifier.widthIn(max = 680.dp).fillMaxSize()) {
                        error?.let { Text(it, Modifier.padding(16.dp), color = MaterialTheme.colorScheme.error) }
                        Box(Modifier.weight(1f)) {
                            key(dataGeneration) {
                                when (route) {
                                    Destination.SETTINGS -> SettingsScreen(coach, state, refreshVersion, testEnvironment, onOpenTest,
                                        onClose = { route = trainingRoute() }, onDataReplaced = {
                                            dataGeneration++; notice = it; latestDraft = null; workoutId = null; reportId = null; focusReportId = null
                                            route = trainingRoute(); reviewOpen = false
                                        })
                                    Destination.DASHBOARD -> DashboardScreen(coach, state, onReport = { id ->
                                        val r = coach.snapshot().reports.firstOrNull { it.id == id }
                                        if (r != null) openLog(r.workoutId, r.id)
                                    }, onLog = { openLog(null) }, onHistory = { route = Destination.HISTORY })
                                    Destination.HISTORY -> HistoryScreen(coach, state, onClose = { route = trainingRoute() },
                                        onReport = { link, id -> openLog(link, id) }, onMove = { moving = it })
                                    Destination.LOG -> ReportScreen(coach, workoutId, reportId,
                                        onClose = { route = trainingRoute(); latestDraft = null }, onSaved = { route = trainingRoute() },
                                        onDraftChange = { latestDraft = it }, onExited = ::leaveLog)
                                    Destination.WORKOUT -> WorkoutDetailScreen(state, workoutId.orEmpty(), coach.today(), onClose = { route = trainingRoute() },
                                        onReport = { id -> openLog(id, id?.let { link -> state.reports.find { it.workoutId == link }?.id }) }, onMove = { moving = it })
                                    Destination.PREFERENCES -> PreferencesOverview(state, onGoal = { route = Destination.GOAL }, onProfile = { route = Destination.PROFILE })
                                    Destination.GOAL -> EditorFrame("Your goal", onBack = { route = Destination.PREFERENCES }) {
                                        key(state.goal) { GoalForm(state.goal) { coach.saveGoal(it); route = Destination.PREFERENCES } }
                                    }
                                    Destination.PROFILE -> EditorFrame("Training preferences", onBack = { route = Destination.PREFERENCES }) {
                                        key(state.profile) { ProfileForm(state.profile) { coach.saveProfile(it); route = Destination.PREFERENCES } }
                                    }
                                    Destination.SETUP -> SetupFlow(coach, state, notice, onCreated = { route = Destination.TRAINING })
                                    Destination.TRAINING -> if (state.block == null) SetupFlow(coach, state, notice, onCreated = { route = Destination.TRAINING }) else
                                        PlanDashboard(state, coach.today(), notice, focusReportId,
                                            onLog = { id -> openLog(id, id?.let { link -> state.reports.find { it.workoutId == link }?.id }) },
                                            onEditReport = { r -> openLog(r.workoutId, r.id) }, onMove = { moving = it },
                                            onReview = { reviewOpen = true }, onContinue = { id ->
                                                error = runCatching { coach.continueBlock(id) }.exceptionOrNull()?.message
                                            })
                                }
                            }
                        }
                    }
                    }
                }
            }
        }
        BackHandler(enabled = drawer.isOpen) { scope.launch { drawer.close() } }
        moving?.let { id -> MoveDialog(coach, id, onClose = { moving = null }) }
        if (route != Destination.LOG) DiscomfortDialogs(coach, state, reviewOpen, onClose = { reviewOpen = false })
    }
}

@Composable
private fun PreferencesOverview(state: CoachState, onGoal: () -> Unit, onProfile: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Your goal", style = MaterialTheme.typography.titleLarge)
        Text(state.goal?.let { "${it.distance.label} in ${formatRunTime(it.targetSeconds)}" } ?: "No goal selected")
        OutlinedButton(onClick = onGoal) { Text("Edit goal") }
        HorizontalDivider()
        Text("Starting level and availability", style = MaterialTheme.typography.titleLarge)
        Text("Current performance, weekly volume, available days and full-session limits.")
        OutlinedButton(onClick = onProfile) { Text("Training preferences") }
    }
}

@Composable
internal fun EditorFrame(title: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    BackHandler(onBack = onBack)
    Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = onBack) { Text("Back") }
        Text(title, style = MaterialTheme.typography.headlineMedium)
        content()
    }
}

@Composable
private fun SetupFlow(coach: TrainingCoach, state: CoachState, notice: String?, onCreated: () -> Unit) {
    var step by rememberSaveable { mutableIntStateOf(if (state.goal == null) 0 else if (state.profile == null) 1 else 3) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    BackHandler(enabled = step > 0) { step--; error = null }
    val labels = listOf("Goal", "Starting level", "Days and limits", "Plan preview")
    Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (step > 0) TextButton(onClick = { step--; error = null }) { Text("Back") }
        Text("${step + 1} of 4 · ${labels[step]}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        notice?.let { Text(it) }
        when (step) {
            0 -> key(state.goal) { GoalForm(state.goal, saveLabel = "Next: starting level") { coach.saveGoal(it); step = 1 } }
            1 -> key(state.profile) { ProfileForm(state.profile, section = "level", saveLabel = "Next: days and limits") { coach.saveProfile(it); step = 2 } }
            2 -> key(state.profile) { ProfileForm(state.profile, section = "days", saveLabel = "Preview training block") { coach.saveProfile(it); step = 3 } }
            3 -> {
                val preview = remember(state.goal, state.profile, coach.today()) { runCatching { coach.previewPlan() } }
                Text("Your provisional plan", style = MaterialTheme.typography.headlineMedium)
                preview.getOrNull()?.let { plan ->
                    Text("${plan.block.startDate} — ${plan.block.endDate}")
                    Text(plan.block.description)
                    Text("${plan.workouts.size} sessions · your first week", style = MaterialTheme.typography.titleMedium)
                    plan.workouts.take(3).forEach { WorkoutCard(it, coach.today()) }
                    Button(onClick = { error = runCatching { coach.generatePlan(); onCreated() }.exceptionOrNull()?.message }, modifier = Modifier.fillMaxWidth()) { Text("Create my training block") }
                }
                preview.exceptionOrNull()?.message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                TextButton(onClick = { step = 2 }) { Text("Edit days and limits") }
            }
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Text("Your data stays on this phone. No account needed.", style = MaterialTheme.typography.bodySmall)
    }
}

private fun dayName(day: Int): String = DayOfWeek.of(day).getDisplayName(TextStyle.SHORT, Locale.ENGLISH)

@Composable
private fun ProfileForm(profile: RunnerProfile?, section: String = "all", saveLabel: String = "Save training preferences", save: (RunnerProfile) -> Unit) {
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
    if (section != "days") {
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

    }
    if (section != "level") {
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
    }, modifier = Modifier.fillMaxWidth()) { Text(saveLabel) }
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
private fun GoalForm(goal: Goal?, saveLabel: String = "Save running goal", save: (Goal) -> Unit) {
    var distance by rememberSaveable { mutableStateOf(goal?.distance ?: GoalDistance.TEN_K) }
    var minutes by rememberSaveable { mutableStateOf(((goal?.targetSeconds ?: 2700) / 60).toString()) }
    var seconds by rememberSaveable { mutableStateOf(((goal?.targetSeconds ?: 2700) % 60).toString()) }
    var deadline by rememberSaveable { mutableStateOf(goal?.deadline.orEmpty()) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    Text("Choose your distance", style = MaterialTheme.typography.titleMedium)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
    }, modifier = Modifier.fillMaxWidth()) { Text(saveLabel) }
}
