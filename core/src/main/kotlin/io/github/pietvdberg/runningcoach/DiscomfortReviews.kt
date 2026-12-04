package io.github.pietvdberg.runningcoach

import java.time.*
import java.time.temporal.ChronoUnit
import java.util.Locale
import java.util.UUID
import kotlinx.serialization.Serializable

@Serializable data class DiscomfortAnswer(val accepted: Boolean, val enteredAt: String)
@Serializable data class DiscomfortProposal(
    val id: String = UUID.randomUUID().toString(), val area: String, val evidenceIds: List<String>,
    val weekStart: String, val baselineSeconds: Int, val createdAt: String,
    val answers: List<DiscomfortAnswer> = emptyList(), val resolved: Boolean = false,
    val evidenceValid: Boolean = true, val policyVersion: String = "prototype-1"
) {
    val accepted: Boolean? get() = answers.lastOrNull()?.accepted
}

internal object DiscomfortReviews {
    private data class Entry(val reportId: String, val flag: Discomfort, val date: LocalDate)

    fun evaluate(state: CoachState, baselines: List<Workout>, today: LocalDate, now: String, zone: ZoneId): List<DiscomfortProposal> {
        val settings = PolicySettings.current
        val entries = state.reports.flatMap { report -> report.discomfort.map {
            Entry(report.id, it, Instant.parse(report.occurredAt).atZone(zone).toLocalDate())
        } }
        val proposals = state.discomfortProposals.map { proposal ->
            val evidence = entries.filter { it.reportId in proposal.evidenceIds && it.flag.area.areaKey() == proposal.area.areaKey() }
            proposal.copy(evidenceValid = evidence.map { it.reportId }.distinct().size >= settings.recurrenceCount &&
                evidence.maxOfOrNull { it.date }?.let { last -> evidence.minOf { it.date }.let { ChronoUnit.DAYS.between(it, last) <= settings.recurrenceDays } } == true,
                resolved = evidence.isNotEmpty() && evidence.all { it.flag.resolved })
        }.toMutableList()
        entries.groupBy { it.flag.area.areaKey() }.forEach { (area, flags) ->
            if (proposals.any { it.area.areaKey() == area && it.evidenceValid && !it.resolved }) return@forEach
            val sorted = flags.sortedBy { it.date }
            val pair = sorted.asReversed().firstNotNullOfOrNull { latest ->
                val earlier = sorted.lastOrNull { it.reportId != latest.reportId && it.date <= latest.date &&
                    ChronoUnit.DAYS.between(it.date, latest.date) <= settings.recurrenceDays && (!it.flag.resolved || !latest.flag.resolved) }
                earlier?.let { listOf(it, latest) }
            } ?: return@forEach
            val evidenceIds = pair.map { it.reportId }
            if (proposals.any { it.area.areaKey() == area && it.evidenceIds.toSet() == evidenceIds.toSet() }) return@forEach
            val start = today.weekStart().plusWeeks(1)
            val weekly = state.weeklyReviews.lastOrNull { LocalDate.parse(it.weekStart) <= today.weekStart() }
            val baseline = weekly?.targetSeconds ?: baselines.filter { LocalDate.parse(it.date).weekStart() == start }.sumOf { it.durationSeconds }
            if (baseline > 0) proposals += DiscomfortProposal(area = pair.last().flag.area.trim(), evidenceIds = evidenceIds,
                weekStart = start.toString(), baselineSeconds = baseline, createdAt = now)
        }
        return proposals
    }
}

internal fun String.areaKey(): String = trim().lowercase(Locale.ROOT).replace(Regex("\\s+"), " ")
