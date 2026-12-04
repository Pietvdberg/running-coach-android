package io.github.pietvdberg.runningcoach

import java.security.MessageDigest
import java.time.*
import java.time.temporal.TemporalAdjusters
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable enum class WeeklyAction { INCREASE, MAINTAIN, REDUCE }
@Serializable data class WeeklyReview(
    val weekStart: String, val baselineSeconds: Int, val targetSeconds: Int,
    val action: WeeklyAction, val explanation: String, val evidenceIds: List<String>,
    val fingerprint: String, val reviewedAt: String, val policyVersion: String = "prototype-1",
    val calendarIds: List<String> = emptyList(), val calendarBaselineSeconds: Int? = null,
    val reviewedSchedule: List<Workout> = emptyList()
)

internal object WeeklyReviews {
    fun evaluate(state: CoachState, today: LocalDate, now: String, zone: ZoneId): CoachState {
        val settings = PolicySettings.current
        val currentWeek = today.weekStart()
        val weeks = state.workouts.groupBy { LocalDate.parse(it.date).weekStart() }.toSortedMap()
        val reviews = state.weeklyReviews.toMutableList()
        val history = state.weeklyReviewHistory.toMutableList()
        // Past moves/withdrawals cannot erase a missed assignment, including in older data
        // that predates persisted review schedules. Changes before the scheduled day are
        // deliberate changes to the still-upcoming schedule, so are not restored here.
        val historicalAssignments = state.prescriptionHistory.sortedBy { Instant.parse(it.changedAt) }.filter {
            LocalDate.parse(it.previous.date) < Instant.parse(it.changedAt).atZone(zone).toLocalDate()
        }.map { it.previous }
        val reviewWeeks = (weeks.keys + historicalAssignments.map { LocalDate.parse(it.date).weekStart() } +
            reviews.map { LocalDate.parse(it.weekStart).minusWeeks(1) }).filter { it < currentWeek }.distinct().sorted()
        val currentById = state.workouts.associateBy { it.id }
        reviewWeeks.forEach { previousWeek ->
            val nextWeek = previousWeek.plusWeeks(1).toString()
            val previous = reviews.find { it.weekStart == nextWeek }
            val planned = previous?.reviewedSchedule?.takeIf { it.isNotEmpty() } ?: run {
                val assignments = weeks[previousWeek].orEmpty().associateBy { it.id }.toMutableMap()
                historicalAssignments.filter { LocalDate.parse(it.date).weekStart() == previousWeek }.forEach {
                    assignments.putIfAbsent(it.id, it)
                }
                assignments.values.sortedBy { it.date }
            }
            if (planned.isEmpty()) return@forEach
            val nextPlanned = weeks[LocalDate.parse(nextWeek)].orEmpty()
            val nextIds = nextPlanned.map { it.id }.sorted()
            val calendarChanged = nextPlanned.size != planned.size
            val calendarBaseline = if (calendarChanged) {
                previous?.takeIf { it.calendarIds == nextIds }?.calendarBaselineSeconds
                    ?: nextPlanned.takeIf { it.isNotEmpty() }?.sumOf { TrainingPolicy.beforePendingReductions(state, it, today).durationSeconds }
                    ?: planned.sumOf { it.durationSeconds }
            } else null
            val ids = planned.map { it.id }.toSet()
            val feedback = state.reports.filter {
                it.workoutId in ids && Instant.parse(it.occurredAt).atZone(zone).toLocalDate().weekStart() == previousWeek
            }
            val detailed = feedback.filter { it.distanceKm != null && it.elapsedSeconds != null && it.rpe != null && it.comparable }
            val completed = planned.count { currentById[it.id]?.status == CompletionState.COMPLETED && feedback.any { r -> r.workoutId == it.id } }
            val unresolved = state.reports.filter {
                it.discomfort.any { flag -> !flag.resolved }
            }
            val pattern = effortPattern(state.reports.filter {
                Instant.parse(it.occurredAt).atZone(zone).toLocalDate() < LocalDate.parse(nextWeek)
            }).takeIf { it.isNotEmpty() && Instant.parse(it.last().occurredAt).atZone(zone).toLocalDate().weekStart() == previousWeek } ?: emptyList()
            val withinEffort = feedback.filter { it.rpe != null }.all { it.comparable && !it.unfinished && it.rpe!! <= it.prescribedWorkout!!.expectedRpeMax!! }
            val fingerprint = fingerprint(Json.encodeToString(feedback) + planned.joinToString { "${it.id}:${currentById[it.id]?.status ?: CompletionState.UNKNOWN}" } + Json.encodeToString(unresolved) + Json.encodeToString(pattern) + nextPlanned.joinToString { "${it.id}:${it.date}" })
            if (previous?.fingerprint == fingerprint && previous.reviewedSchedule.isNotEmpty()) return@forEach
            val baseline = calendarBaseline ?: previous?.takeIf { it.calendarBaselineSeconds == null }?.baselineSeconds ?: planned.sumOf { it.durationSeconds }
            val evidenceSupportsIncrease = detailed.size >= settings.minimumDetailedReports &&
                completed * 100 >= planned.size * settings.minimumCompletionPercent && withinEffort
            val eligible = evidenceSupportsIncrease && unresolved.isEmpty()
            val repeatedHardEffort = pattern.isNotEmpty()
            val canIncreaseNow = previous == null || previous.action == WeeklyAction.INCREASE || today.toString() == nextWeek
            val increase = eligible && canIncreaseNow && !calendarChanged
            val action = if (repeatedHardEffort) WeeklyAction.REDUCE else if (increase) WeeklyAction.INCREASE else WeeklyAction.MAINTAIN
            val target = if (repeatedHardEffort) baseline * (100 - settings.weeklyReductionPercent) / 100 else if (increase) (baseline.toLong() * (100 + settings.maximumIncreasePercent) / 100).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
                else if (evidenceSupportsIncrease && previous != null) maxOf(baseline, previous.targetSeconds) else baseline
            val explanation = when {
                repeatedHardEffort -> "Two of the last three comparable sessions felt harder than intended. This week's duration is 10% lower instead of progressing."
                calendarChanged -> "The calendar changed. Existing future session duration is maintained; a changed session count is not used to justify an increase."
                unresolved.isNotEmpty() -> "This week repeats because discomfort follow-up is unresolved."
                detailed.size < settings.minimumDetailedReports -> "This week repeats because at least two complete distance, elapsed-time and effort reports are needed. Please add feedback."
                completed * 100 < planned.size * settings.minimumCompletionPercent -> "This week repeats because fewer than 80% of scheduled sessions were completed. Skipped sessions do not become a backlog."
                !withinEffort -> "This week repeats because effort was above expectations or needs contextual follow-up."
                eligible && !canIncreaseNow -> "New feedback is saved. Increases wait for the next Monday review."
                else -> "The completed week and detailed feedback support at most 5% more duration, with the same pace and training frequency."
            }
            val next = WeeklyReview(nextWeek, baseline, target, action, "$explanation Policy ${settings.version}.", (feedback + pattern).map { it.id }.distinct(), fingerprint, now,
                calendarIds = nextIds, calendarBaselineSeconds = calendarBaseline, reviewedSchedule = planned)
            if (previous != null) { reviews.remove(previous); history += previous }
            reviews += next
        }
        return state.copy(weeklyReviews = reviews.sortedBy { it.weekStart }, weeklyReviewHistory = history)
    }

    private fun fingerprint(value: String) = MessageDigest.getInstance("SHA-256").digest(value.toByteArray()).joinToString("") { "%02x".format(it) }
}

internal fun LocalDate.weekStart(): LocalDate = with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
