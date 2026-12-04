package io.github.pietvdberg.runningcoach

import java.time.*
import java.security.MessageDigest
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable data class BlockAssessment(
    val blockId: String, val assessedAt: String, val evidenceIds: List<String>,
    val summary: String, val fingerprint: String, val policyVersion: String = "prototype-1"
)

internal fun assessBlock(state: CoachState, today: LocalDate, now: String, zone: ZoneId): CoachState {
    val block = state.block ?: return state
    if (today <= LocalDate.parse(block.endDate)) return state
    val reports = state.reports.filter {
        val date = Instant.parse(it.occurredAt).atZone(zone).toLocalDate()
        date >= LocalDate.parse(block.startDate) && date <= LocalDate.parse(block.endDate)
    }
    val fingerprint = MessageDigest.getInstance("SHA-256").digest((Json.encodeToString(reports) + Json.encodeToString(state.goal)).toByteArray()).joinToString("") { "%02x".format(it) }
    if (state.blockAssessments.lastOrNull { it.blockId == block.id }?.fingerprint == fingerprint) return state
    val measured = reports.filter { it.distanceKm != null && it.elapsedSeconds != null && it.rpe != null }
    val qualifying = state.goal?.let { goal -> reports.filter { it.meets(goal) } }.orEmpty()
    val summary = when {
        qualifying.isNotEmpty() -> "Actual recorded performance meets the goal's distance/time conditions. Runner confirmation is required before achievement is recorded."
        measured.size < PolicySettings.current.minimumDetailedReports -> "There is insufficient measured feedback to reassess the goal confidently. Continue at the current level and add actual distance, elapsed time and effort reports."
        else -> "${measured.size} measured reports are available for goal reassessment; none records the full goal distance within its target total elapsed time. Continue at the current level or edit your goal/current performance."
    } + " Block completion is not goal achievement, and no achievement date is predicted. Policy ${TrainingPolicy.VERSION}."
    return state.copy(blockAssessments = state.blockAssessments + BlockAssessment(block.id, now, reports.map { it.id }, summary, fingerprint))
}
