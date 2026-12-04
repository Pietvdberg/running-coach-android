package io.github.pietvdberg.runningcoach

import java.time.*
import java.time.temporal.ChronoUnit
import kotlin.math.abs

internal object BackupValidation {
    fun validate(state: CoachState, today: LocalDate) {
        fun timestamp(value: String) = require(runCatching { Instant.parse(value) }.isSuccess) { "Invalid timestamp in backup." }
        fun date(value: String): LocalDate = runCatching { LocalDate.parse(value) }.getOrElse { throw IllegalArgumentException("Invalid date in backup.") }
        fun identity(value: String) = require(value.isNotBlank() && value.length <= 200) { "Invalid record identity in backup." }
        fun goal(value: Goal) {
            require(value.targetSeconds > 0) { "Invalid goal finishing time in backup." }
            value.deadline?.let { date(it) }
        }
        fun policy(value: String) = require(value == TrainingPolicy.VERSION) { "Unsupported policy in backup history." }
        fun workout(value: Workout) {
            identity(value.id); identity(value.blockId); date(value.date); policy(value.policyVersion)
            require(value.sourceId in ZonedCatalogue.ids && value.title.isNotBlank() && value.revision > 0) { "Invalid workout provenance in backup." }
            require(value.segments.isNotEmpty() && value.segments.all { it.durationSeconds > 0 && it.instruction.isNotBlank() } &&
                value.segments.sumOf { it.durationSeconds.toLong() } <= Int.MAX_VALUE) { "Invalid workout components in backup." }
            require((value.expectedRpeMin == null && value.expectedRpeMax == null) ||
                (value.expectedRpeMin != null && value.expectedRpeMax != null && value.expectedRpeMin in 1..10 && value.expectedRpeMax in value.expectedRpeMin..10)) { "Invalid expected effort in backup." }
            value.pace?.let { require(it.fasterMinutesPerKm.isFinite() && it.slowerMinutesPerKm.isFinite() && it.fasterMinutesPerKm > 0 && it.slowerMinutesPerKm >= it.fasterMinutesPerKm) { "Invalid pace range in backup." } }
        }
        fun report(value: RunReport) {
            identity(value.id); timestamp(value.occurredAt); timestamp(value.enteredAt); value.editedAt?.let { timestamp(it) }
            require(value.distanceKm == null || (value.distanceKm.isFinite() && value.distanceKm > 0)) { "Invalid actual distance in backup." }
            require(value.elapsedSeconds == null || value.elapsedSeconds > 0) { "Invalid actual elapsed time in backup." }
            require(value.rpe == null || value.rpe in 1..10) { "Invalid reported effort in backup." }
            require(value.discomfort.all { it.area.isNotBlank() } && value.discomfort.map { it.area.areaRecordKey() }.distinct().size == value.discomfort.size) { "Invalid affected areas in backup." }
            value.prescribedWorkout?.let { workout(it); require(value.workoutId == it.id) { "Report prescription identity does not match." } }
            require(value.workoutId == null || value.declaredType == null) { "Linked reports derive type from their prescription." }
            require(value.workoutId != null || value.prescribedWorkout == null) { "A manual report cannot invent a prescription." }
        }
        fun block(value: TrainingBlock) {
            identity(value.id)
            require(date(value.startDate) <= date(value.endDate) && value.sourceCommit == ZonedCatalogue.revision) { "Invalid block window or source in backup." }
            value.goal?.let { goal(it) }
        }
        fun monday(value: String) = require(date(value).dayOfWeek == DayOfWeek.MONDAY) { "Invalid weekly boundary in backup." }
        fun fingerprint(value: String) = require(value.matches(Regex("[0-9a-f]{64}"))) { "Invalid review fingerprint in backup." }
        state.updatedAt?.let { timestamp(it) }; state.goal?.let { goal(it) }
        state.profile?.let { profile ->
            require(profile.availableMinutes.isNotEmpty() && profile.availableMinutes.all { it.key in 1..7 && it.value > 0 } && profile.longRunDay in profile.availableMinutes) { "Invalid availability in backup." }
            require(profile.weeklyKm == null || (profile.weeklyKm.isFinite() && profile.weeklyKm >= 0)) { "Invalid weekly volume in backup." }
            require(profile.performances.all { it.distanceMetres in SUPPORTED_PERFORMANCE_METRES && it.elapsedSeconds > 0 } &&
                profile.performances.map { it.distanceMetres }.distinct().size == profile.performances.size) { "Invalid baseline performances in backup." }
        }
        val time = runCatching { LocalTime.parse(state.preferences.reminderTime) }.getOrNull()
        require(time != null && time.second == 0 && time.nano == 0) { "Invalid reminder time in backup." }
        require(state.preferences.dashboardDays in listOf(7, 30, 90)) { "Invalid dashboard period in backup." }
        val blocks = listOfNotNull(state.block) + state.blockHistory
        blocks.forEach { block(it) }
        require(blocks.map { it.id }.distinct().size == blocks.size) { "Duplicate block identities in backup." }
        val blockIds = blocks.map { it.id }.toSet()
        if (state.block != null) require(state.goal != null && state.profile != null) { "A plan needs a goal and availability." }
        require(state.workouts.isEmpty() || state.block != null) { "Workout history has no active block context." }
        state.workouts.forEach { workout(it); require(it.blockId in blockIds) { "Workout refers to a missing block." } }
        require(state.workouts.map { it.id }.distinct().size == state.workouts.size) { "Duplicate workout identities in backup." }
        val workoutsById = state.workouts.associateBy { it.id }
        state.reports.forEach { value ->
            report(value)
            value.workoutId?.let { require(workoutsById[it]?.status == CompletionState.COMPLETED) { "A linked report needs its completed workout." } }
        }
        val reportIds = state.reports.map { it.id }.toSet()
        require(reportIds.size == state.reports.size && state.reports.mapNotNull { it.workoutId }.distinct().size == state.reports.count { it.workoutId != null }) { "Duplicate report identities or links in backup." }
        fun evidence(ids: List<String>) = require(ids.distinct().size == ids.size && ids.all { it in reportIds }) { "Missing or duplicate review evidence in backup." }
        state.reportHistory.forEach { report(it.previous); timestamp(it.changedAt); require(it.previous.id in reportIds) { "Report revision has no current record." } }
        require(state.runDrafts.map { it.id }.distinct().size == state.runDrafts.size && state.runDrafts.map { it.sessionId }.distinct().size == state.runDrafts.size) { "Duplicate drafts in backup." }
        state.runDrafts.forEach { draft ->
            identity(draft.id); identity(draft.sessionId)
            require(draft.workoutId == null || draft.workoutId in workoutsById) { "Draft refers to a missing workout." }
            require(draft.rpe == null || draft.rpe in 1..10) { "Invalid draft effort in backup." }
            draft.originalReport?.let { original ->
                report(original)
                require(original.id == draft.id && original.workoutId == draft.workoutId && original.id in reportIds) { "Draft refers to a missing or mismatched report." }
            }
            require(draft.originalReport != null || draft.id !in reportIds) { "A new draft duplicates a completed run." }
            // Raw partial date/time/measurement/area input is intentionally allowed in drafts.
        }
        require(state.checkIns.map { it.reportId }.distinct().size == state.checkIns.size) { "Duplicate check-ins in backup." }
        state.checkIns.forEach { episode ->
            require(episode.reportId in reportIds && episode.targets.isNotEmpty()) { "Invalid check-in report or targets." }
            timestamp(episode.createdAt); episode.laterAt?.let { timestamp(it) }
            require(episode.targets.distinct().size == episode.targets.size) { "Duplicate check-in targets." }
            episode.targets.forEach { ref ->
                require(ref.reportId in reportIds && ref.reportId != episode.reportId && ref.area.isNotBlank()) { "Invalid check-in target." }
                val versions = state.reports.filter { it.id == ref.reportId } + state.reportHistory.map { it.previous }.filter { it.id == ref.reportId }
                require(versions.any { r -> r.discomfort.any { it.area.areaRecordKey() == ref.area.areaRecordKey() } }) { "Check-in target has no recorded flag." }
            }
            episode.answers.forEach { answer ->
                timestamp(answer.enteredAt)
                require(episode.targets.any { it.area.areaKey() == answer.area.areaKey() }) { "Check-in answer has no target." }
            }
        }
        state.prescriptionHistory.forEach { workout(it.previous); timestamp(it.changedAt); evidence(it.evidenceIds); it.policyVersion?.let { value -> policy(value) }; require(it.previous.blockId in blockIds) { "Prescription history refers to a missing block." } }
        state.blockRevisions.forEach { block(it.previous); timestamp(it.changedAt); require(it.previous.id in blockIds) { "Block revision refers to missing history." } }
        state.goalHistory.forEach { goal(it.goal); timestamp(it.replacedAt) }
        state.adaptationBaselines.forEach { workout(it); require(it.id in workoutsById && it.blockId in blockIds) { "Adaptation baseline has no workout." } }
        require(state.adaptationBaselines.map { it.id }.distinct().size == state.adaptationBaselines.size) { "Duplicate adaptation baselines in backup." }
        (state.effortResponses + state.effortResponseHistory).forEach { workout(it.baseline); evidence(listOf(it.reportId)); timestamp(it.createdAt); policy(it.policyVersion) }
        state.patternResponses.forEach { evidence(it.evidenceIds); require(it.evidenceIds.size == PolicySettings.current.patternWindow && it.baselineSeconds > 0) { "Invalid effort-pattern baseline." }; monday(it.weekStart); timestamp(it.createdAt); policy(it.policyVersion) }
        require(state.discomfortProposals.map { it.id }.distinct().size == state.discomfortProposals.size) { "Duplicate follow-up identities." }
        state.discomfortProposals.forEach { identity(it.id); evidence(it.evidenceIds); require(it.area.isNotBlank() && it.evidenceIds.size >= PolicySettings.current.recurrenceCount && it.baselineSeconds > 0) { "Invalid discomfort follow-up." }; monday(it.weekStart); timestamp(it.createdAt); it.answers.forEach { answer -> timestamp(answer.enteredAt) }; policy(it.policyVersion) }
        (state.weeklyReviews + state.weeklyReviewHistory).forEach { monday(it.weekStart); timestamp(it.reviewedAt); policy(it.policyVersion); fingerprint(it.fingerprint); evidence(it.evidenceIds); require(it.baselineSeconds > 0 && it.targetSeconds > 0 && (it.calendarBaselineSeconds == null || it.calendarBaselineSeconds > 0)) { "Invalid weekly duration baseline." } }
        (state.weeklyReviews + state.weeklyReviewHistory).forEach { review ->
            require(review.reviewedSchedule.map { it.id }.distinct().size == review.reviewedSchedule.size) { "Duplicate historical schedule assignments in backup." }
            review.reviewedSchedule.forEach {
                workout(it)
                require(it.blockId in blockIds && date(it.date).weekStart().plusWeeks(1).toString() == review.weekStart) { "Invalid historical review schedule in backup." }
            }
        }
        require(state.weeklyReviews.map { it.weekStart }.distinct().size == state.weeklyReviews.size) { "Duplicate active weekly reviews." }
        state.blockAssessments.forEach { require(it.blockId in blockIds) { "Assessment refers to missing block." }; evidence(it.evidenceIds); timestamp(it.assessedAt); policy(it.policyVersion); fingerprint(it.fingerprint) }
        state.achievements.forEach { achievement ->
            evidence(listOf(achievement.reportId)); goal(achievement.goal); timestamp(achievement.confirmedAt); achievement.revokedAt?.let { timestamp(it) }
            require(achievement.revokedAt != null || state.reports.first { it.id == achievement.reportId }.meets(achievement.goal)) { "Achievement evidence does not meet its recorded goal." }
        }
        val pending = state.workouts.filter { it.blockId == state.block?.id && it.status == CompletionState.UNKNOWN && date(it.date) >= today }
        pending.forEach { candidate ->
            val minutes = state.profile!!.availableMinutes[date(candidate.date).dayOfWeek.value]
            require(minutes != null && candidate.durationSeconds.toLong() <= minutes.toLong() * 60) { "Pending training exceeds availability in backup." }
            require(state.workouts.none { other -> other.id != candidate.id && other.status != CompletionState.SKIPPED && abs(ChronoUnit.DAYS.between(date(candidate.date), date(other.date))) < 2 }) { "Pending training violates rest-day spacing in backup." }
        }
    }
}
