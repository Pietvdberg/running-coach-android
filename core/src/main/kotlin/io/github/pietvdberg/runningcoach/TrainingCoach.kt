package io.github.pietvdberg.runningcoach

import java.time.Clock
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

val SUPPORTED_PERFORMANCE_METRES = listOf(1000, 5000, 10000)

@Serializable
enum class GoalDistance(val millimetres: Long, val label: String) {
    FIVE_K(5_000_000, "5 km"),
    TEN_K(10_000_000, "10 km"),
    HALF_MARATHON(21_097_500, "Half marathon")
}

@Serializable
data class Goal(val distance: GoalDistance, val targetSeconds: Int, val deadline: String? = null)

@Serializable
data class Performance(val distanceMetres: Int, val elapsedSeconds: Int)

@Serializable
data class RunnerProfile(
    val availableMinutes: Map<Int, Int>,
    val longRunDay: Int,
    val weeklyKm: Double? = null,
    val performances: List<Performance> = emptyList()
)

@Serializable
data class CoachState(
    val schemaVersion: Int = 1,
    val goal: Goal? = null,
    val updatedAt: String? = null,
    val profile: RunnerProfile? = null,
    val block: TrainingBlock? = null,
    val workouts: List<Workout> = emptyList(),
    val goalHistory: List<GoalRevision> = emptyList(),
    val blockHistory: List<TrainingBlock> = emptyList(),
    val blockRevisions: List<BlockRevision> = emptyList(),
    val prescriptionHistory: List<PrescriptionRevision> = emptyList(),
    val reports: List<RunReport> = emptyList(),
    val reportHistory: List<ReportRevision> = emptyList(),
    val achievements: List<Achievement> = emptyList(),
    val adaptationBaselines: List<Workout> = emptyList(),
    val effortResponses: List<EffortResponse> = emptyList(),
    val effortResponseHistory: List<EffortResponse> = emptyList(),
    val planningWarnings: List<String> = emptyList(),
    val blockAssessments: List<BlockAssessment> = emptyList(),
    val discomfortProposals: List<DiscomfortProposal> = emptyList(),
    val patternResponses: List<PatternResponse> = emptyList(),
    val weeklyReviews: List<WeeklyReview> = emptyList(),
    val weeklyReviewHistory: List<WeeklyReview> = emptyList(),
    val runDrafts: List<RunDraft> = emptyList(),
    val checkIns: List<DiscomfortCheckIn> = emptyList(),
    val preferences: AppPreferences = AppPreferences()
)

fun interface ReminderSink {
    fun reconcile(state: CoachState)
}

class TrainingCoach(
    private val store: StateStore,
    private val clock: Clock = Clock.systemDefaultZone(),
    private val reminders: ReminderSink = ReminderSink { }
) {
    private var state = store.read()?.let { Json.decodeFromString<CoachState>(it) } ?: CoachState()

    private val closedDraftSessions = mutableSetOf<String>()
    private val openedDraftSessions = mutableMapOf<String, MutableSet<String>>()
    private val published = MutableStateFlow(state)
    val states = published.asStateFlow()
    private var reminderFailure: String? = null

    @Synchronized fun snapshot(): CoachState = state
    @Synchronized fun reminderProblem(): String? = reminderFailure
    @Synchronized fun reconcileReminders(): Boolean = try {
        reminders.reconcile(state)
        reminderFailure = null
        true
    } catch (failure: Exception) {
        reminderFailure = failure.message ?: "Reminder reconciliation needs retry."
        false
    }
    fun today(): LocalDate = LocalDate.now(clock)
    fun now(): java.time.Instant = clock.instant()
    fun zone(): java.time.ZoneId = clock.zone
    fun policySettings(): PolicySettings = PolicySettings.current

    @Synchronized fun requestMove(workoutId: String, targetDate: String): MoveResult {
        val workout = state.workouts.find { it.id == workoutId } ?: return MoveResult(false, "Workout not found.")
        if (workout.blockId != state.block?.id || state.reports.any { it.workoutId == workoutId } || workout.status == CompletionState.COMPLETED)
            return MoveResult(false, "Reported or historical prescriptions stay in history. Edit the report's actual occurrence instead.")
        val date = runCatching { LocalDate.parse(targetDate) }.getOrNull()
            ?: return MoveResult(false, "Use YYYY-MM-DD for the requested date.")
        val conflict = Rescheduling.conflict(workout, date, state, today())
        if (conflict != null) return MoveResult(false, conflict, Rescheduling.alternatives(workout, date, state, today()))
        if (targetDate == workout.date && workout.status == CompletionState.UNKNOWN) return MoveResult(true)
        val now = clock.instant().toString()
        val moved = workout.copy(date = date.toString(), status = CompletionState.UNKNOWN, revision = workout.revision + 1,
            explanation = "Moved at your request after checking availability, full-session time and rest days.")
        val block = state.block!!
        val extended = block.copy(startDate = minOf(LocalDate.parse(block.startDate), date).toString(), endDate = maxOf(LocalDate.parse(block.endDate), date).toString())
        val next = state.copy(workouts = state.workouts.map { if (it.id == workoutId) moved else it }.sortedBy { it.date },
            adaptationBaselines = state.adaptationBaselines.map { if (it.id == workoutId) it.copy(date = date.toString(), status = CompletionState.UNKNOWN) else it },
            effortResponses = state.effortResponses.map { if (it.baseline.id == workoutId) it.copy(baseline = it.baseline.copy(date = date.toString())) else it },
            prescriptionHistory = state.prescriptionHistory + PrescriptionRevision(workout, now, moved.explanation!!),
            block = extended, blockRevisions = state.blockRevisions + if (extended != block) listOf(BlockRevision(block, now, "Training window extended for a requested move.")) else emptyList(), updatedAt = now)
        commitReviewed(next)
        return MoveResult(true)
    }

    @Synchronized fun markSkipped(workoutId: String) {
        require(state.workouts.any { it.id == workoutId }) { "Workout not found." }
        require(state.reports.none { it.workoutId == workoutId }) { "This session has a completed-run report. Edit that report instead of marking the run skipped." }
        val changed = state.workouts.map { if (it.id == workoutId) it.copy(status = CompletionState.SKIPPED) else it }
        if (changed == state.workouts) return
        commitReviewed(state.copy(workouts = changed, updatedAt = clock.instant().toString()))
    }

    @Synchronized fun respondToDiscomfort(proposalId: String, acceptEasierWeek: Boolean) {
        val proposal = requireNotNull(state.discomfortProposals.find { it.id == proposalId }) { "Follow-up not found." }
        require(proposal.evidenceValid) { "This follow-up's evidence has changed. Review the current reports." }
        if (proposal.accepted == acceptEasierWeek) return
        val now = clock.instant().toString()
        val answered = state.copy(discomfortProposals = state.discomfortProposals.map {
            if (it.id == proposalId) it.copy(answers = it.answers + DiscomfortAnswer(acceptEasierWeek, now)) else it
        }, updatedAt = now)
        commitReviewed(answered)
    }

    @Synchronized fun resolveDiscomfort(reportId: String, area: String) {
        val report = requireNotNull(state.reports.find { it.id == reportId }) { "Run report not found." }
        val key = area.areaRecordKey()
        val flag = requireNotNull(report.discomfort.find { it.area.areaRecordKey() == key }) { "Affected area not found in this report." }
        if (flag.resolved) return
        saveReport(ReportInput(report.id, report.workoutId, report.occurredAt, report.distanceKm, report.elapsedSeconds,
            report.rpe, report.deviation, report.unfinished, report.context,
            report.discomfort.map { if (it.area.areaRecordKey() == key) it.copy(resolved = true) else it }, report.declaredType))
    }

    @Synchronized fun reviewDue() {
        val reviewed = TrainingPolicy.review(state, today(), clock.instant().toString(), clock.zone)
        if (reviewed != state) commit(reviewed.copy(updatedAt = clock.instant().toString()))
    }

    @Synchronized fun canConfirmAchievement(reportId: String): Boolean = state.goal?.let { goal ->
        state.reports.find { it.id == reportId }?.meets(goal)
    } == true

    @Synchronized fun confirmAchievement(reportId: String) {
        require(canConfirmAchievement(reportId)) { "Actual distance and whole-session elapsed time must meet your goal before you can confirm it." }
        val goal = state.goal!!
        if (state.achievements.any { it.reportId == reportId && it.goal == goal && it.revokedAt == null }) return
        val now = clock.instant().toString()
        commit(state.copy(achievements = state.achievements + Achievement(reportId, goal, now), updatedAt = now))
    }

    @Synchronized fun saveReport(input: ReportInput): RunReport {
        val now = clock.instant().toString()
        val (changed, report) = ReportChanges.apply(state, input, now)
        val next = FollowUps.afterReport(state, changed, report, now)
        if (next != state) commitReviewed(next)
        return report
    }

    @Synchronized fun openRunDraft(workoutId: String? = null, reportId: String? = null): RunDraft =
        RunLogging.open(state, clock, workoutId, reportId).let { if (it.sessionId in closedDraftSessions) it.copy(sessionId = java.util.UUID.randomUUID().toString()) else it }.also { openedDraftSessions.getOrPut(it.id) { mutableSetOf() }.add(it.sessionId) }

    @Synchronized fun saveRunDraft(draft: RunDraft) {
        if (draft.sessionId in closedDraftSessions) return
        val next = RunLogging.checkpoint(state, draft)
        if (next != state) commit(next)
    }

    @Synchronized fun discardRunDraft(draft: RunDraft) {
        val sessions = openedDraftSessions[draft.id].orEmpty() + state.runDrafts.filter { it.id == draft.id }.map { it.sessionId } + draft.sessionId
        val next = state.copy(runDrafts = state.runDrafts.filterNot { it.id == draft.id })
        if (next != state) commit(next)
        closedDraftSessions.addAll(sessions)
    }

    @Synchronized fun finishRunDraft(draft: RunDraft, automatic: Boolean): LogSaveResult {
        val recorded = state.reports.find { it.id == draft.id }
        if (recorded != null && (draft.originalReport == null || draft.sessionId in closedDraftSessions))
            return LogSaveResult(true, recorded.id, "Run saved.")
        if (draft.sessionId in closedDraftSessions) return LogSaveResult(false, message = "Draft discarded.")
        if (automatic && RunLogging.isUntouched(draft)) {
            discardRunDraft(draft)
            return LogSaveResult(false, message = "No changes.")
        }
        val result = runCatching {
            val existing = state.reports.find { it.id == draft.id }
            require(draft.originalReport == null || existing == draft.originalReport) { "This report changed after the draft was opened. Discard the draft and reopen the current report." }
            val input = RunLogging.input(draft, clock.zone)
            val (next, report) = ReportChanges.apply(state, input, clock.instant().toString())
            if (automatic && next != state) require(input.distanceKm != null) { "Add actual distance to record this run automatically." }
            require(draft.originalReport != null || existing == null || next == state) { "This run was already recorded. Open its current report to edit it." }
            FollowUps.afterReport(state, next, report, clock.instant().toString()).copy(runDrafts = next.runDrafts.filterNot { it.id == draft.id }) to report
        }
        if (result.isFailure) {
            val failure = result.exceptionOrNull()!!
            if (!automatic) throw failure
            saveRunDraft(draft)
            return LogSaveResult(false, message = "Draft saved. ${failure.message.orEmpty()}")
        }
        val (next, report) = result.getOrThrow()
        if (next != state) commitReviewed(next)
        closedDraftSessions.add(draft.sessionId)
        return LogSaveResult(true, report.id, "Run saved.")
    }

    @Synchronized fun unresolvedDiscomfort(): List<DiscomfortReference> = FollowUps.unresolved(state)
    @Synchronized fun checkInAreas(reportId: String): List<String> = state.checkIns.find { it.reportId == reportId }?.let { FollowUps.areas(state, it) }.orEmpty()
    @Synchronized fun discomfortGroups(): List<DiscomfortGroup> = FollowUps.groups(state, FollowUps.unresolved(state))
    @Synchronized fun checkInGroups(reportId: String): List<DiscomfortGroup> {
        val episode = state.checkIns.find { it.reportId == reportId } ?: return emptyList()
        val areas = FollowUps.areas(state, episode).map { it.areaKey() }.toSet()
        return FollowUps.groups(state, episode.targets.filter { it.area.areaKey() in areas })
    }
    @Synchronized fun pendingCheckIn(): DiscomfortCheckIn? = state.checkIns.lastOrNull {
        it.autoPrompt && it.laterAt == null && FollowUps.areas(state, it).isNotEmpty()
    }
    @Synchronized fun answerCheckIn(reportId: String, area: String, action: CheckInAction) {
        require(action == CheckInAction.STILL_PRESENT) { "Use explicit run evidence or confirmed resolution for this answer." }
        val next = FollowUps.answer(state, reportId, area, action, clock.instant().toString())
        if (next != state) commit(next)
    }
    @Synchronized fun postponeCheckIn(reportId: String) {
        require(state.checkIns.any { it.reportId == reportId }) { "Check-in not found." }
        val next = state.copy(checkIns = state.checkIns.map {
            if (it.reportId == reportId && it.laterAt == null) it.copy(laterAt = clock.instant().toString(), autoPrompt = false) else it
        })
        if (next != state) commit(next)
    }
    @Synchronized fun resolveDiscomfortGroup(targets: List<DiscomfortReference>) {
        val next = FollowUps.resolve(state, targets, clock.instant().toString())
        if (next != state) commitReviewed(next)
    }
    @Synchronized fun reportCheckInDuringRun(reportId: String, flag: Discomfort) {
        val episode = requireNotNull(state.checkIns.find { it.reportId == reportId }) { "Check-in not found." }
        require(episode.targets.any { it.area.areaKey() == flag.area.areaKey() }) { "Area is not part of this check-in." }
        val report = requireNotNull(state.reports.find { it.id == reportId })
        val flags = report.discomfort.filterNot { it.area.areaKey() == flag.area.areaKey() } + flag.copy(resolved = false)
        val input = ReportInput(report.id, report.workoutId, report.occurredAt, report.distanceKm, report.elapsedSeconds,
            report.rpe, report.deviation, report.unfinished, report.context, flags, report.declaredType)
        val now = clock.instant().toString()
        val (changed, _) = ReportChanges.apply(state, input, now)
        val next = FollowUps.answer(changed, reportId, flag.area, CheckInAction.FELT_DURING_RUN, now)
        if (next != state) commitReviewed(next)
    }

    fun maxBackupBytes(): Int = ManualBackups.MAX_BYTES
    @Synchronized fun deleteAllData(confirmed: Boolean) {
        require(confirmed) { "Confirm deletion of all local app data first. Exported files remain outside this app." }
        val empty = CoachState()
        val sessions = draftEditorSessions()
        if (state == empty) reconcileReminders() else commit(empty)
        closedDraftSessions.addAll(sessions)
    }

    private fun draftEditorSessions() = openedDraftSessions.values.flatten() + state.runDrafts.map { it.sessionId }

    @Synchronized fun exportBackup(): String = ManualBackups.export(state, clock.instant().toString())
    @Synchronized fun inspectBackup(raw: String): BackupPreview = ManualBackups.preview(raw, today())
    @Synchronized fun importBackup(raw: String, approvedFingerprint: String) {
        val imported = ManualBackups.decode(raw, today()).state
        require(ManualBackups.fingerprint(raw) == approvedFingerprint) { "Confirm replacement using the inspected backup file." }
        val sessions = draftEditorSessions()
        val restored = imported.copy(checkIns = imported.checkIns.map { it.copy(autoPrompt = false) })
        val reviewed = TrainingPolicy.review(restored, today(), clock.instant().toString(), clock.zone)
        if (reviewed == state) reconcileReminders() else commit(reviewed)
        closedDraftSessions.addAll(sessions)
    }

    @Synchronized fun setReminder(enabled: Boolean, localTime: String) {
        val time = runCatching { java.time.LocalTime.parse(localTime.trim()) }.getOrNull()
        require(time != null && time.second == 0 && time.nano == 0) { "Use a local reminder time in HH:mm (00:00–23:59)." }
        val canonical = time.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm", java.util.Locale.ROOT))
        val next = state.preferences.copy(remindersEnabled = enabled, reminderTime = canonical)
        if (next == state.preferences) return
        commit(state.copy(preferences = next, updatedAt = clock.instant().toString()))
    }

    @Synchronized fun desiredReminders(): List<ReminderIntent> = ReminderPlanning.from(state, clock)

    @Synchronized fun savePlanDetail(detail: PlanDetail) {
        if (state.preferences.detail == detail) return
        commit(state.copy(preferences = state.preferences.copy(detail = detail), updatedAt = clock.instant().toString()))
    }

    @Synchronized fun dashboard(days: Int = state.preferences.dashboardDays, type: RunType? = null): DashboardData =
        Dashboard.from(state, clock, days, type)

    @Synchronized fun setAppearance(mode: ThemeMode) {
        if (state.preferences.theme != mode) commit(state.copy(preferences = state.preferences.copy(theme = mode), updatedAt = clock.instant().toString()))
    }
    @Synchronized fun setDashboardPeriod(days: Int) {
        require(days in listOf(7, 30, 90)) { "Choose 7, 30 or 90 days." }
        if (state.preferences.dashboardDays != days) commit(state.copy(preferences = state.preferences.copy(dashboardDays = days), updatedAt = clock.instant().toString()))
    }
    @Synchronized fun previewPlan(): PlanPreview {
        val (block, workouts) = ZonedPlanner.generate(requireNotNull(state.goal) { "Save your goal first." },
            requireNotNull(state.profile) { "Save training preferences first." }, today())
        return PlanPreview(block, workouts)
    }

    @Synchronized fun trainingPaces(): TrainingPaces? =
        state.profile?.performances?.maxByOrNull { it.distanceMetres }?.let(ZonedPaces::fromPerformance)

    @Synchronized fun continueBlock(previousBlockId: String): TrainingBlock {
        val previous = requireNotNull(state.block) { "Create a first training block before continuing." }
        if (previous.id != previousBlockId) {
            require(state.blockHistory.any { it.id == previousBlockId }) { "Training block not found." }
            return previous
        }
        require(today() > LocalDate.parse(previous.endDate)) { "The current block is still active." }
        val profile = requireNotNull(state.profile)
        val (block, generated) = ZonedPlanner.generate(requireNotNull(state.goal), profile, today())
        val lastWeek = state.workouts.filter { it.blockId == previous.id }.groupBy { LocalDate.parse(it.date).weekStart() }.maxByOrNull { it.key }?.value.orEmpty()
        val target = lastWeek.sumOf { it.durationSeconds }
        val nextWorkouts = generated.groupBy { LocalDate.parse(it.date).weekStart() }.values.flatMap { week ->
            val resized = ZonedPlanner.resizeWeek(week, target, profile)
                ?: error("A complete continuation does not fit the current level. Revise availability or the goal; the current history is preserved.")
            resized.map { it.copy(explanation = "Explicit continuation at the current duration level after block reassessment. ${it.explanation.orEmpty()}") }
        }
        val now = clock.instant().toString()
        val assessed = assessBlock(state, today(), now, clock.zone)
        val next = assessed.copy(block = block, blockHistory = state.blockHistory + previous,
            workouts = state.workouts + nextWorkouts, adaptationBaselines = state.adaptationBaselines + nextWorkouts, updatedAt = now)
        commitReviewed(next)
        return block
    }

    @Synchronized fun generatePlan(): TrainingBlock {
        state.block?.let { return it }
        val goal = requireNotNull(state.goal) { "Save your goal first." }
        val profile = requireNotNull(state.profile) { "Save your training preferences first." }
        val (block, workouts) = ZonedPlanner.generate(goal, profile, LocalDate.now(clock))
        commitReviewed(state.copy(block = block, workouts = workouts, updatedAt = clock.instant().toString()))
        return block
    }

    @Synchronized fun saveGoal(goal: Goal) {
        require(goal.targetSeconds > 0) { "Target finishing time must be greater than zero." }
        require(goal.deadline == null || runCatching { LocalDate.parse(goal.deadline) }.isSuccess) {
            "Use YYYY-MM-DD for the target date."
        }
        if (state.goal == goal) return
        val now = clock.instant().toString()
        val next = if (state.block != null) rebuildFuture(goal, state.profile!!, "Goal changed; future training updated.")
            else state.copy(goal = goal)
        commitReviewed(next.copy(goalHistory = state.goalHistory + listOfNotNull(state.goal?.let { GoalRevision(it, now) }), updatedAt = now))
    }

    @Synchronized fun saveProfile(profile: RunnerProfile) {
        require(profile.availableMinutes.isNotEmpty()) { "Choose at least one available day." }
        require(profile.availableMinutes.all { (day, minutes) -> day in 1..7 && minutes > 0 }) {
            "Each selected day needs a positive session time limit."
        }
        require(profile.longRunDay in profile.availableMinutes) { "Choose an available day for longer runs." }
        require(profile.weeklyKm == null || (profile.weeklyKm.isFinite() && profile.weeklyKm >= 0)) {
            "Weekly volume must be a nonnegative distance, or left blank."
        }
        require(profile.performances.all { it.distanceMetres in SUPPORTED_PERFORMANCE_METRES && it.elapsedSeconds > 0 }) {
            "Known performance times must be positive times at 1 km, 5 km or 10 km."
        }
        require(profile.performances.map { it.distanceMetres }.distinct().size == profile.performances.size) {
            "Enter only one performance for each distance."
        }
        if (state.profile == profile) return
        val today = today().toString()
        val todayUnperformed = state.workouts.filter { it.date == today && it.status == CompletionState.UNKNOWN }
        require(todayUnperformed.all { workout ->
            workout.durationSeconds.toLong() <= (profile.availableMinutes[today().dayOfWeek.value]?.toLong() ?: 0) * 60
        }) { "Today's existing planned session does not fit the new availability. Keep today's time limit or update preferences after this session; the current plan has been kept." }
        val next = if (state.block != null) rebuildFuture(state.goal!!, profile, "Training preferences changed; future training updated.")
            else state.copy(profile = profile)
        commitReviewed(next.copy(updatedAt = clock.instant().toString()))
    }

    private fun rebuildFuture(goal: Goal, profile: RunnerProfile, reason: String): CoachState {
        val today = LocalDate.now(clock)
        val now = clock.instant().toString()
        val retained = state.workouts.filter { LocalDate.parse(it.date) <= today || it.status != CompletionState.UNKNOWN }
        val replaced = state.workouts.filterNot { it in retained }
        val (block, generated) = ZonedPlanner.generate(goal, profile, today)
        val previousWeeks = state.workouts.filter { it.blockId == state.block?.id }
            .groupBy { LocalDate.parse(it.date).with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY)) }
        val currentWeek = today.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
        val nearest = previousWeeks.entries.minByOrNull {
            kotlin.math.abs(java.time.temporal.ChronoUnit.DAYS.between(currentWeek, it.key))
        }?.value
        val baselineById = state.adaptationBaselines.associateBy { it.id }
        val approvedLevel = state.weeklyReviews.lastOrNull { LocalDate.parse(it.weekStart) <= currentWeek }?.targetSeconds
            ?: nearest?.sumOf { workout -> (baselineById[workout.id] ?: workout).durationSeconds }
        val capped = approvedLevel?.let { ZonedPlanner.limitWeeklyDuration(generated, it) } ?: generated
        val future = capped.filterNot { workout ->
            LocalDate.parse(workout.date) == today && retained.any { it.date == workout.date }
        }.map { it.copy(explanation = "$reason ${it.explanation.orEmpty()}") }
        val combined = retained + future
        require(future.all { candidate -> combined.none { other ->
            other.id != candidate.id && other.status != CompletionState.SKIPPED &&
                kotlin.math.abs(java.time.temporal.ChronoUnit.DAYS.between(LocalDate.parse(candidate.date), LocalDate.parse(other.date))) < 2
        } }) { "The revised schedule needs a rest day between sessions, including retained sessions around today. Choose different available days or a later block start; the current plan has been kept." }
        return state.copy(goal = goal, profile = profile, block = block,
            workouts = (retained + future).sortedBy { it.date },
            adaptationBaselines = (retained + future).sortedBy { it.date },
            blockHistory = state.blockHistory + listOfNotNull(state.block),
            prescriptionHistory = state.prescriptionHistory + replaced.map { PrescriptionRevision(it, now, reason) })
    }

    private fun commitReviewed(next: CoachState) = commit(TrainingPolicy.review(next, today(), clock.instant().toString(), clock.zone))

    private fun commit(next: CoachState) {
        store.write(Json.encodeToString(next))
        state = next
        published.value = next
        reconcileReminders()
    }
}
