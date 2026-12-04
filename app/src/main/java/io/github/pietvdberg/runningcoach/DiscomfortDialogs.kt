package io.github.pietvdberg.runningcoach

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.*

@Composable
fun DiscomfortDialogs(coach: TrainingCoach, state: CoachState, reviewOpen: Boolean, onClose: () -> Unit) {
    val episode = coach.pendingCheckIn()
    var selected by remember { mutableStateOf<List<DiscomfortReference>?>(null) }
    var recording by remember { mutableStateOf<String?>(null) }
    var course by remember { mutableStateOf(DiscomfortCourse.RECURRING) }
    var sharp by remember { mutableStateOf(false) }
    var limiting by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    fun perform(action: () -> Unit) { error = runCatching { action() }.exceptionOrNull()?.message }
    fun reportDate(id: String): String = state.reports.find { it.id == id }?.let {
        formatRunDate(Instant.parse(it.occurredAt).atZone(coach.zone()).toLocalDate())
    } ?: "Report unavailable"
    if (selected == null && recording == null && (reviewOpen || episode != null)) {
        val group = if (reviewOpen) null else episode?.let { coach.checkInGroups(it.reportId).firstOrNull() }
        AlertDialog(onDismissRequest = {
            if (reviewOpen) onClose() else episode?.let { perform { coach.postponeCheckIn(it.reportId) } }
        }, title = { Text(if (reviewOpen) "Discomfort follow-up" else "Is ${group?.area.orEmpty()} still present?") },
            text = {
                Column(Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (reviewOpen) {
                        val groups = coach.discomfortGroups()
                        if (groups.isEmpty()) Text("No unresolved discomfort flags.")
                        groups.forEach { item ->
                            Text(item.area, style = MaterialTheme.typography.titleMedium)
                            Text("${item.targets.size} flags in ${item.targets.map { it.reportId }.distinct().size} reports")
                            item.targets.forEach { Text(reportDate(it.reportId), style = MaterialTheme.typography.bodySmall) }
                            OutlinedButton(onClick = { selected = item.targets; error = null }) { Text("Resolve ${item.area}") }
                            HorizontalDivider()
                        }
                    } else if (group != null) {
                        Text("Your run on ${reportDate(episode!!.reportId)} is saved. Check the earlier ${group.area} follow-up.")
                        Text("Still present keeps previous flags open. It does not record pain during the new run.")
                        OutlinedButton(onClick = { perform { coach.answerCheckIn(episode.reportId, group.area, CheckInAction.STILL_PRESENT) } }, modifier = Modifier.fillMaxWidth()) { Text("Still present") }
                        OutlinedButton(onClick = {
                            recording = group.area; course = DiscomfortCourse.RECURRING; sharp = false; limiting = false; error = null
                        }, modifier = Modifier.fillMaxWidth()) { Text("I felt it during this run") }
                        TextButton(onClick = { selected = group.targets; error = null }) { Text("Resolved — review linked reports") }
                    }
                    state.discomfortProposals.filter { it.evidenceValid && !it.resolved && it.accepted == null }.forEach { proposal ->
                        Text("Recurring ${proposal.area}", style = MaterialTheme.typography.titleMedium)
                        Text("The provisional recurrence rule offers an easier week from ${proposal.weekStart}.")
                        Button(onClick = { perform { coach.respondToDiscomfort(proposal.id, true) } }) { Text("Accept ${coach.policySettings().weeklyReductionPercent}% less duration") }
                        TextButton(onClick = { perform { coach.respondToDiscomfort(proposal.id, false) } }) { Text("Keep load; continue follow-up") }
                    }
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            }, confirmButton = {
                TextButton(onClick = {
                    if (reviewOpen) onClose() else episode?.let { perform { coach.postponeCheckIn(it.reportId) } }
                }) { Text(if (reviewOpen) "Done" else "Later") }
            })
    }
    selected?.let { targets ->
        AlertDialog(onDismissRequest = { selected = null; error = null }, title = { Text("Resolve ${targets.firstOrNull()?.area.orEmpty()} follow-up?") },
            text = { Column(Modifier.heightIn(max = 400.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Resolve only these ${targets.size} flags in ${targets.map { it.reportId }.distinct().size} reports:")
                targets.forEach { Text("${it.area} · ${reportDate(it.reportId)}") }
                Text("Other areas and later flags stay unchanged. Original reports remain in history and training restrictions will be reviewed.")
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            } },
            confirmButton = { TextButton(onClick = { perform { coach.resolveDiscomfortGroup(targets); selected = null } }) { Text("Confirm resolved") } },
            dismissButton = { TextButton(onClick = { selected = null; error = null }) { Text("Cancel") } })
    }
    recording?.let { area ->
        AlertDialog(onDismissRequest = { recording = null }, title = { Text("Record $area on this run") },
            text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("This adds new discomfort evidence to the run on ${episode?.let { reportDate(it.reportId) }.orEmpty()}.")
                DiscomfortCourse.entries.forEach { option -> CheckRow(option.name.lowercase().replaceFirstChar { it.uppercase() }, course == option) { course = option } }
                CheckRow("Sharp pain", sharp) { sharp = it }
                CheckRow("Limits normal activity", limiting) { limiting = it }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            } }, confirmButton = { TextButton(onClick = { episode?.let { active -> perform {
                coach.reportCheckInDuringRun(active.reportId, Discomfort(area, course, sharp, limiting)); recording = null
            } } }) { Text("Record discomfort") } }, dismissButton = { TextButton(onClick = { recording = null }) { Text("Cancel") } })
    }
}
