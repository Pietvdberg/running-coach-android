package io.github.pietvdberg.runningcoach

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.LocalDate

@Composable
fun ReviewCards(state: CoachState, policy: PolicySettings, today: LocalDate, onDiscomfortAnswer: (String, Boolean) -> Unit, onContinue: (String) -> Unit) {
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
        val unresolved = state.reports.flatMap { it.discomfort }.filterNot { it.resolved }.map { it.area }.distinct()
        if (unresolved.isNotEmpty()) Text("Unresolved discomfort: ${unresolved.joinToString()}. Edit the affected run reports in History to update follow-up. Automatic increases are blocked.", color = MaterialTheme.colorScheme.error)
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
