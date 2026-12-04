package io.github.pietvdberg.runningcoach

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.Instant
import java.time.ZoneId

@Composable
fun ReviewCards(state: CoachState, policy: PolicySettings, today: LocalDate, onDiscomfortAnswer: (String, Boolean) -> Unit, onResolveDiscomfort: (String, String) -> Unit, onContinue: (String) -> Unit) {
    var selectedReport by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedArea by rememberSaveable { mutableStateOf<String?>(null) }
    val selected = state.reports.find { it.id == selectedReport }
    val selectedFlag = selected?.discomfort?.find { it.area == selectedArea && !it.resolved }
    if (selected != null && selectedFlag != null) AlertDialog(onDismissRequest = { selectedReport = null; selectedArea = null },
        title = { Text("Resolve ${selectedFlag.area} follow-up?") },
        text = { Text("Run on ${formatRunDate(Instant.parse(selected.occurredAt).atZone(ZoneId.systemDefault()).toLocalDate())}. Confirm that you consider this follow-up resolved. Only this report's affected area will be marked resolved; other flags stay unchanged. The original report remains in history and training restrictions will be reviewed.") },
        confirmButton = { TextButton(onClick = {
            onResolveDiscomfort(selected.id, selectedFlag.area); selectedReport = null; selectedArea = null
        }) { Text("Confirm resolved") } },
        dismissButton = { TextButton(onClick = { selectedReport = null; selectedArea = null }) { Text("Cancel") } })
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        state.weeklyReviews.lastOrNull()?.let { review ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Weekly review · ${review.weekStart}", style = MaterialTheme.typography.titleMedium)
                    Text(if (state.planningWarnings.isEmpty()) review.explanation else "Proposed review decision: ${review.explanation}")
                }
            }
        }
        state.planningWarnings.forEach { Text(it, color = MaterialTheme.colorScheme.error) }
        state.blockAssessments.lastOrNull { it.blockId == state.block?.id && today > LocalDate.parse(state.block!!.endDate) }?.let { assessment ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Block reassessment", style = MaterialTheme.typography.titleMedium)
                    Text(assessment.summary)
                    Button(onClick = { onContinue(assessment.blockId) }) { Text("Start next block") }
                }
            }
        }
        val unresolved = state.reports.filter { report -> report.discomfort.any { !it.resolved } }
        if (unresolved.isNotEmpty()) {
            Text("Unresolved discomfort", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
            Text("Unresolved flags block automatic increases. Update each affected report when its follow-up is resolved.")
            unresolved.sortedByDescending { it.occurredAt }.forEach { report ->
                report.discomfort.filterNot { it.resolved }.forEach { flag ->
                    OutlinedCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(flag.area, style = MaterialTheme.typography.titleMedium)
                            Text("Run on ${formatRunDate(Instant.parse(report.occurredAt).atZone(ZoneId.systemDefault()).toLocalDate())} · ${flag.course.name.lowercase()}")
                            TextButton(onClick = { selectedReport = report.id; selectedArea = flag.area }) { Text("Resolve follow-up") }
                        }
                    }
                }
            }
        }
        state.discomfortProposals.filter { it.evidenceValid && !it.resolved && it.accepted == null }.forEach { proposal ->
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Recurring ${proposal.area} discomfort", style = MaterialTheme.typography.titleMedium)
                    Text("${policy.recurrenceCount} distinct reports for this area within ${policy.recurrenceDays} days meet the provisional recurrence rule. Review the affected area and course in your reports. Would you like an easier week from ${proposal.weekStart}?")
                    Button(onClick = { onDiscomfortAnswer(proposal.id, true) }) { Text("Accept ${policy.weeklyReductionPercent}% less duration") }
                    TextButton(onClick = { onDiscomfortAnswer(proposal.id, false) }) { Text("Keep load; continue follow-up") }
                    Text("Unresolved flags still prevent automatic increases. These are prototype rules.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
