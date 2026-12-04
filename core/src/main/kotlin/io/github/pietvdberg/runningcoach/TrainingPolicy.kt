package io.github.pietvdberg.runningcoach

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.serialization.Serializable

@Serializable
data class EffortResponse(val reportId: String, val baseline: Workout, val createdAt: String, val policyVersion: String = "prototype-1")

@Serializable data class PatternResponse(val evidenceIds: List<String>, val weekStart: String, val baselineSeconds: Int, val createdAt: String, val policyVersion: String = "prototype-1")

internal fun effortPattern(reports: List<RunReport>): List<RunReport> {
    val settings = PolicySettings.current
    val last = reports.filter { it.comparable }.sortedBy { it.occurredAt }.takeLast(settings.patternWindow)
    return last.takeIf { it.size == settings.patternWindow && it.count { report ->
        report.rpe!! >= report.prescribedWorkout!!.expectedRpeMax!! + settings.unexpectedEffortExcess
    } >= settings.patternCount } ?: emptyList()
}

internal object TrainingPolicy {
    const val VERSION = "prototype-1"
    private data class Adjustment(val targetSeconds: Int, val explanation: String, val evidenceIds: List<String>)

    fun review(input: CoachState, today: LocalDate, now: String, zone: ZoneId): CoachState {
        val state = assessBlock(WeeklyReviews.evaluate(input, today, now, zone), today, now, zone)
        val settings = PolicySettings.current
        if (state.workouts.isEmpty()) return state
        val baselines = state.adaptationBaselines.ifEmpty { state.workouts }
        val proposals = DiscomfortReviews.evaluate(state, baselines, today, now, zone)
        val acute = state.reports.flatMap { it.discomfort }.any { it.acute && !it.resolved }
        val responses = state.effortResponses.toMutableList()
        val responseHistory = state.effortResponseHistory.toMutableList()
        val qualifying = state.reports.filter { report ->
            report.comparable && report.rpe!! >= settings.exceptionalMinimumRpe && report.rpe >= report.prescribedWorkout!!.expectedRpeMax!! + settings.unexpectedEffortExcess
        }
        qualifying.forEach { report ->
            val previousResponse = responses.find { it.reportId == report.id }
            if (previousResponse == null || state.workouts.none { it.id == previousResponse.baseline.id }) {
                if (previousResponse != null) { responses.remove(previousResponse); responseHistory += previousResponse }
                val occurred = Instant.parse(report.occurredAt).atZone(zone).toLocalDate()
                state.workouts.firstOrNull { workout ->
                    workout.demanding && workout.status == CompletionState.UNKNOWN &&
                        LocalDate.parse(workout.date) >= today && LocalDate.parse(workout.date) >= occurred
                }?.let { responses += EffortResponse(report.id, beforePendingReductions(state, it, today), now) }
            }
        }
        val validIds = qualifying.map { it.id }.toSet()
        val active = responses.filter { it.reportId in validIds }
        val effective = baselines.toMutableList()
        val evidenceForWorkout = mutableMapOf<String, List<String>>()
        val warnings = mutableListOf<String>()
        val constrained = mutableSetOf<String>()
        val weekly = state.weeklyReviews.lastOrNull { LocalDate.parse(it.weekStart) <= today.weekStart() }
        val patterns = state.patternResponses.toMutableList()
        val patternIds = effortPattern(state.reports).map { it.id }
        var pattern = patterns.find { it.evidenceIds == patternIds }
        if (patternIds.isNotEmpty() && pattern == null) {
            val coveredByWeekly = weekly?.takeIf { it.action == WeeklyAction.REDUCE && it.evidenceIds.containsAll(patternIds) }
            val start = coveredByWeekly?.weekStart?.let(LocalDate::parse) ?: today.weekStart().plusWeeks(1)
            val upcoming = baselines.filter { LocalDate.parse(it.date).weekStart() == start }
            val seconds = weekly?.let { if (coveredByWeekly != null) it.baselineSeconds else it.targetSeconds }
                ?: upcoming.sumOf { it.durationSeconds }
            if (seconds > 0) {
                pattern = PatternResponse(patternIds, start.toString(), seconds, now)
                patterns += pattern
            }
        }
        val acceptedProposal = proposals.filter { it.accepted == true && it.evidenceValid &&
            (weekly == null || LocalDate.parse(weekly.weekStart) <= LocalDate.parse(it.weekStart)) }.minByOrNull { it.baselineSeconds }
        if ((weekly != null || pattern != null || acceptedProposal != null) && state.profile != null) {
            val earliest = listOfNotNull(weekly?.weekStart, pattern?.weekStart, acceptedProposal?.weekStart).minOrNull()!!
            state.workouts.groupBy { LocalDate.parse(it.date).weekStart() }.filterKeys { it >= LocalDate.parse(earliest) }.forEach { (weekStart, week) ->
                val pending = week.filter { LocalDate.parse(it.date) >= today && it.status == CompletionState.UNKNOWN }
                val frozenSeconds = week.filterNot { it in pending }.sumOf { it.durationSeconds }
                val original = pending.map { current -> baselines.find { it.id == current.id } ?: current }
                val weeklyTarget = weekly?.takeIf { weekStart >= LocalDate.parse(it.weekStart) &&
                    (it.calendarBaselineSeconds == null || weekStart == LocalDate.parse(it.weekStart)) }?.targetSeconds
                val patternTarget = pattern?.takeIf { weekStart >= LocalDate.parse(it.weekStart) }?.let {
                    it.baselineSeconds * (100 - settings.weeklyReductionPercent) / 100
                }
                val discomfortTarget = acceptedProposal?.takeIf { weekStart >= LocalDate.parse(it.weekStart) }?.let {
                    it.baselineSeconds * (100 - settings.weeklyReductionPercent) / 100
                }
                val adjustment = listOfNotNull(
                    discomfortTarget?.let { Adjustment(it, "You accepted an easier week after recurring ${acceptedProposal!!.area} discomfort. Duration is 10% lower, without stacked reductions. Policy $VERSION.", acceptedProposal.evidenceIds) },
                    patternTarget?.let { Adjustment(it, "Two of the last three comparable sessions felt harder than intended. Coming-week duration is 10% lower, without stacked reductions. Policy $VERSION.", pattern!!.evidenceIds) },
                    weeklyTarget?.let { Adjustment(it, weekly!!.explanation, weekly.evidenceIds) }
                ).minByOrNull { it.targetSeconds }
                if (adjustment == null) {
                    pending.forEach { current ->
                        val index = effective.indexOfFirst { it.id == current.id }
                        if (index >= 0) effective[index] = beforePendingReductions(state, current, today)
                    }
                    return@forEach
                }
                val target = adjustment.targetSeconds
                val reason = adjustment.explanation
                val resized = ZonedPlanner.resizeWeek(original, maxOf(0, target - frozenSeconds), state.profile)
                val fitted = if (resized != null) resized else {
                    if (pending.isEmpty()) return@forEach
                    val warning = "Week of $weekStart: the requested adjustment cannot fit valid workout structure within the current limits. Existing sessions are maintained. Revise availability or the goal. Policy $VERSION."
                    warnings += warning
                    pending.map { current -> constrained += current.id; current.copy(explanation = warning) }
                }
                fitted.forEach { workout ->
                    val index = effective.indexOfFirst { it.id == workout.id }
                    if (index >= 0) {
                        effective[index] = workout.copy(explanation = if (workout.id in constrained) workout.explanation else reason)
                        evidenceForWorkout[workout.id] = adjustment.evidenceIds
                    }
                }
            }
        }
        val revisions = mutableListOf<PrescriptionRevision>()
        val workouts = state.workouts.map { current ->
            if (LocalDate.parse(current.date) < today || current.status != CompletionState.UNKNOWN) current else {
                val baseline = effective.find { it.id == current.id } ?: current
                val response = active.firstOrNull { it.baseline.id == current.id }
                val desired = if (acute) {
                    if (current.demanding) current.copy(suspended = true,
                        explanation = "Demanding training is suspended pending follow-up for an unresolved sharp, worsening or activity-limiting flag. Policy $VERSION.") else current
                } else if (response != null) easyReplacement(response.baseline, response.baseline.durationSeconds * (100 - settings.exceptionalReductionPercent) / 100,
                    "The reported session was much harder than intended after your follow-up. This demanding session is replaced by easy running, 20% shorter. Policy $VERSION; report ${response.reportId}.")
                    else baseline
                if (samePrescription(current, desired) && (current.id !in constrained || current.explanation == desired.explanation)) current else {
                    val priorPolicyRevision = state.prescriptionHistory.lastOrNull { it.previous.id == current.id && it.policyVersion == VERSION }
                    val restoring = !acute && response == null && pattern == null && acceptedProposal == null &&
                        weekly?.action != WeeklyAction.INCREASE && priorPolicyRevision != null &&
                        (current.kind != desired.kind || current.durationSeconds < desired.durationSeconds)
                    val explanation = if (restoring) "Feedback changed; the earlier reduction is no longer supported. This future session returns to its prior planned level. Policy $VERSION."
                        else desired.explanation ?: "Feedback changed; this future session returns to its prior prescription. Policy $VERSION."
                    val evidence = when {
                        acute -> state.reports.filter { it.discomfort.any { flag -> flag.acute && !flag.resolved } }.map { it.id }
                        response != null -> listOf(response.reportId)
                        else -> evidenceForWorkout[current.id].orEmpty().ifEmpty { priorPolicyRevision?.evidenceIds.orEmpty() }
                    }
                    revisions += PrescriptionRevision(current, now, explanation, evidence, VERSION)
                    desired.copy(status = current.status, revision = current.revision + 1, explanation = explanation)
                }
            }
        }
        return state.copy(planningWarnings = warnings.distinct(), adaptationBaselines = baselines, effortResponses = responses,
            discomfortProposals = proposals, patternResponses = patterns, effortResponseHistory = responseHistory, workouts = workouts, prescriptionHistory = state.prescriptionHistory + revisions)
    }

    internal fun beforePendingReductions(state: CoachState, current: Workout, today: LocalDate): Workout {
        val lastReview = state.weeklyReviews.lastOrNull { LocalDate.parse(it.weekStart) <= today.weekStart() }?.weekStart?.let(LocalDate::parse) ?: LocalDate.MIN
        val date = LocalDate.parse(current.date)
        val pendingEvidence = state.patternResponses.filter { LocalDate.parse(it.weekStart) >= lastReview && date >= LocalDate.parse(it.weekStart) }.map { it.evidenceIds.toSet() } +
            state.discomfortProposals.filter { it.answers.any { answer -> answer.accepted } && LocalDate.parse(it.weekStart) >= lastReview && date >= LocalDate.parse(it.weekStart) }.map { it.evidenceIds.toSet() }
        val beforeWeeklyReduction = state.prescriptionHistory.lastOrNull {
            it.previous.id == current.id && it.policyVersion == VERSION && it.evidenceIds.toSet() in pendingEvidence && it.previous.durationSeconds > current.durationSeconds
        }?.previous ?: current
        val beforeExceptional = state.effortResponses.find { it.baseline.id == current.id }?.baseline
        val baseline = listOfNotNull(beforeWeeklyReduction, beforeExceptional).maxBy { it.durationSeconds }
        return baseline.copy(date = current.date, status = current.status, suspended = current.suspended)
    }

    private fun samePrescription(a: Workout, b: Workout) =
        a.sourceId == b.sourceId && a.policyVersion == b.policyVersion && a.segments == b.segments && a.kind == b.kind && a.pace == b.pace && a.title == b.title &&
            a.expectedRpeMin == b.expectedRpeMin && a.expectedRpeMax == b.expectedRpeMax && a.suspended == b.suspended

    private fun easyReplacement(workout: Workout, seconds: Int, reason: String): Workout {
        val warm = minOf(300, seconds / 4)
        val cool = minOf(300, seconds / 4)
        return workout.copy(sourceId = "REC-001", title = "Easy replacement",
            kind = WorkoutKind.EASY, expectedRpeMin = PolicySettings.current.expectedRpe["REC-001"]?.first(),
            expectedRpeMax = PolicySettings.current.expectedRpe["REC-001"]?.last(), pace = null, suspended = false,
            segments = listOf(WorkoutSegment("Easy warm-up", warm, SegmentPhase.WARM_UP),
                WorkoutSegment("Easy running or walking at comfortable effort", seconds - warm - cool, SegmentPhase.MAIN),
                WorkoutSegment("Easy cooldown", cool, SegmentPhase.COOL_DOWN)), explanation = reason)
    }
}

internal val Workout.demanding: Boolean get() = kind == WorkoutKind.QUALITY || kind == WorkoutKind.LONG_RUN
