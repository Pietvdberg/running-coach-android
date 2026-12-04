package io.github.pietvdberg.runningcoach

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(coach: TrainingCoach, state: CoachState, refreshVersion: Int, testEnvironment: Boolean = false, onOpenTest: (() -> Unit)? = null, onClose: () -> Unit, onDataReplaced: (String) -> Unit) {
    BackHandler(onBack = onClose)
    val context = LocalContext.current
    val scheduler = (context.applicationContext as CoachApplication).scheduler
    var time by rememberSaveable { mutableStateOf(state.preferences.reminderTime) }
    var statusRevision by remember { mutableIntStateOf(0) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        coach.reconcileReminders(); statusRevision++
    }
    LaunchedEffect(refreshVersion) { coach.reconcileReminders(); statusRevision++ }
    val status = remember(state.preferences, refreshVersion, statusRevision) { scheduler.status(state) }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 640.dp).fillMaxWidth().safeDrawingPadding().imePadding().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TextButton(onClick = onClose) { Text("Back") }
            Text("Settings and data", style = MaterialTheme.typography.headlineMedium)
            Text("Appearance", style = MaterialTheme.typography.titleLarge)
            ThemeMode.entries.forEach { mode ->
                Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(state.preferences.theme == mode, role = Role.RadioButton,
                    onValueChange = { coach.setAppearance(mode) }), verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(state.preferences.theme == mode, onClick = null)
                    Text(when (mode) { ThemeMode.SYSTEM -> "Follow system"; ThemeMode.LIGHT -> "Light"; ThemeMode.DARK -> "Dark" })
                }
            }
            HorizontalDivider()
            Text("Training detail", style = MaterialTheme.typography.titleLarge)
            Text("Choose how much of your plan is shown on Training. Day and week views also show upcoming training days without details.")
            listOf(PlanDetail.DAY to "Today", PlanDetail.WEEK to "Next 7 days", PlanDetail.ALL to "All known trainings").forEach { (detail, label) ->
                Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(state.preferences.detail == detail, role = Role.RadioButton,
                    onValueChange = { coach.savePlanDetail(detail) }), verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(state.preferences.detail == detail, onClick = null); Text(label)
                }
            }
            HorizontalDivider()
            if (testEnvironment) {
                Text("TEST environment: real reminders and Android permission changes are disabled. All data controls below apply only to the test runner.")
            } else {
            onOpenTest?.let { open -> OutlinedButton(onClick = open, modifier = Modifier.fillMaxWidth()) { Text("Open Test / Admin environment") } }
            Text("Run-of-the-day reminders", style = MaterialTheme.typography.titleLarge)
            Text("One local app notification on each training day. It opens the current workout. Choose a 24-hour local time; Android may delay delivery.")
            Row(Modifier.fillMaxWidth().toggleable(state.preferences.remindersEnabled, role = Role.Switch, onValueChange = { enabled ->
                    coach.setReminder(enabled, state.preferences.reminderTime)
                    statusRevision++
                    if (enabled && Build.VERSION.SDK_INT >= 33 && !scheduler.available()) permission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }), verticalAlignment = Alignment.CenterVertically) {
                Switch(state.preferences.remindersEnabled, onCheckedChange = null)
                Text("Enable run reminders", Modifier.padding(start = 12.dp))
            }
            OutlinedTextField(time, { time = it }, label = { Text("Reminder time (HH:mm)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Button(onClick = { error = runCatching { coach.setReminder(state.preferences.remindersEnabled, time); statusRevision++ }.exceptionOrNull()?.message }) { Text("Save reminder time") }
            Text(status)
            coach.reminderProblem()?.let { Text("Reminders need reconciliation: $it", color = MaterialTheme.colorScheme.error) }
            if (state.preferences.remindersEnabled && !scheduler.available()) {
                if (Build.VERSION.SDK_INT >= 33) OutlinedButton(onClick = { permission.launch(Manifest.permission.POST_NOTIFICATIONS) }) { Text("Allow notifications") }
                TextButton(onClick = { context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)) }) { Text("Open Android notification settings") }
            }
            TextButton(onClick = { coach.reviewDue(); coach.reconcileReminders(); statusRevision++ }) { Text("Refresh reminder status") }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
            DataControls(coach, onDataReplaced)
            if (!testEnvironment) {
            Text("Timing and device behaviour", style = MaterialTheme.typography.titleMedium)
            Text("Reminders use inexact Android alarms. Battery restrictions, a powered-off device or force-stop can delay or prevent delivery. Reopening the app reconciles upcoming training; missed days are not replayed. Device-local time follows timezone changes.")
            }
            Text("Provisional training rules · ${coach.policySettings().version}", style = MaterialTheme.typography.titleMedium)
            Text("Weekly increases need two detailed reports, at least 80% completion, effort within expectations and resolved flags. Increases are capped at 5% duration with no simultaneous pace/frequency increase. Exceptional confirmed effort selects a 20% shorter easy replacement; a two-of-three effort pattern selects 10% less duration. Same-area recurrence uses a 14-day window and asks before an easier week.")
            Text("Your profile and training data stay on this phone. Automatic cloud/device backup is disabled.", style = MaterialTheme.typography.bodySmall)
        }
    }
}
