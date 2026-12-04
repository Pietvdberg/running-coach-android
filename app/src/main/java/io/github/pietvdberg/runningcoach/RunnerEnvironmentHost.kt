package io.github.pietvdberg.runningcoach

import androidx.activity.compose.BackHandler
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
fun RunnerEnvironmentHost(realCoach: TrainingCoach, test: TestEnvironment, refreshVersion: Int = 0,
    requestedWorkoutId: String? = null, requestVersion: Int = 0, onRequestConsumed: () -> Unit = {}) {
    var testing by rememberSaveable { mutableStateOf(false) }
    var tools by rememberSaveable { mutableStateOf(false) }
    var dataGeneration by rememberSaveable { mutableIntStateOf(0) }
    val date by test.date.collectAsState()
    LaunchedEffect(requestedWorkoutId, requestVersion) {
        if (requestedWorkoutId != null) { testing = false; tools = false }
    }
    val activeState by (if (testing) test.coach else realCoach).states.collectAsState()
    CoachTheme(activeState.preferences.theme) {
        Column(Modifier.fillMaxSize()) {
            if (testing) Surface(color = MaterialTheme.colorScheme.tertiaryContainer) {
                Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
                        Text("TEST / ADMIN", style = MaterialTheme.typography.labelLarge)
                        Text("$date · separate data · no reminders", style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton(onClick = { tools = !tools }) { Text(if (tools) "Test runner" else "Test tools") }
                    TextButton(onClick = { testing = false; tools = false }) { Text("Exit test") }
                }
            }
            Box(Modifier.weight(1f)) {
                if (testing && tools) TestTools(test, onChanged = { dataGeneration++; tools = false })
                else key(testing, dataGeneration) {
                    CoachScreen(if (testing) test.coach else realCoach,
                        refreshVersion = refreshVersion + if (testing) date.toEpochDay().toInt() else 0,
                        requestedWorkoutId = if (testing) null else requestedWorkoutId, requestVersion = requestVersion,
                        testEnvironment = testing, onOpenTest = if (testing) null else ({ testing = true; tools = true }),
                        onRequestConsumed = onRequestConsumed)
                }
            }
        }
    }
}

@Composable
private fun TestTools(test: TestEnvironment, onChanged: () -> Unit) {
    val date by test.date.collectAsState()
    var draftDate by rememberSaveable(date.toString()) { mutableStateOf(date.toString()) }
    var error by remember { mutableStateOf<String?>(null) }
    var confirmation by remember { mutableStateOf<String?>(null) }
    BackHandler(onBack = onChanged)
    fun perform(action: () -> Unit) { error = runCatching { action() }.exceptionOrNull()?.message }
    Column(Modifier.fillMaxSize().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Test environment", style = MaterialTheme.typography.headlineMedium)
        Text("Try the real app workflows with a separate test runner. Your real goals, preferences and logs stay untouched. Android notifications are never sent from here.")
        Button(onClick = onChanged) { Text("Open test runner") }
        OutlinedTextField(draftDate, { draftDate = it }, label = { Text("Simulated date (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedButton(onClick = { perform { test.setDate(LocalDate.parse(draftDate)) } }) { Text("Set test date") }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { perform { test.advanceDays(1) } }) { Text("Next day") }
            OutlinedButton(onClick = { perform { test.advanceDays(7) } }) { Text("Next week") }
        }
        Text("Date changes run the normal reviews. They do not change your phone's clock. Reports use noon on the selected test date as the default current time.")
        OutlinedButton(onClick = { confirmation = "demo" }) { Text("Load demo runner") }
        Text("Demo: 10 km in 45 minutes, current 5 km in 25 minutes, 15 km/week and three available training days. Loading it replaces only test data.")
        TextButton(onClick = { confirmation = "clear" }) { Text("Clear test data") }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
    confirmation?.let { action ->
        AlertDialog(onDismissRequest = { confirmation = null }, title = { Text(if (action == "demo") "Replace test data with demo?" else "Clear only test data?") },
            text = { Text("Existing test goals, plans and reports will be removed. Real runner data is unaffected. The simulated date is kept.") },
            confirmButton = { TextButton(onClick = { confirmation = null; perform { if (action == "demo") test.loadDemo() else test.clear(); onChanged() } }) { Text("Confirm test reset") } },
            dismissButton = { TextButton(onClick = { confirmation = null }) { Text("Cancel") } })
    }
}
