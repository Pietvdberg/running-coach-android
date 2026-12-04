package io.github.pietvdberg.runningcoach

import java.nio.file.Files
import java.time.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class AdaptationWorkflowTest {
    private fun fixture(date: String = "2026-12-09"): Pair<TrainingCoach, StateStore> {
        val store = FileStateStore(Files.createTempDirectory("adaptation-test").resolve("state.json"))
        val goal = Goal(GoalDistance.TEN_K, 2700)
        val workouts = (0..3).flatMap { week -> listOf(2, 4, 7).map { day ->
            val quality = day == 4
            Workout(id = "$week-$day", blockId = "fixture", date = LocalDate.parse("2026-12-07").plusWeeks(week.toLong()).plusDays(day - 1L).toString(),
                sourceId = if (quality) "FAR-010" else "END-013", title = if (quality) "Demanding session" else "Easy session",
                segments = listOf(WorkoutSegment("Warm up", 300, SegmentPhase.WARM_UP), WorkoutSegment("Run", 1800, SegmentPhase.MAIN), WorkoutSegment("Cool down", 300, SegmentPhase.COOL_DOWN)),
                kind = if (quality) WorkoutKind.QUALITY else WorkoutKind.EASY,
                expectedRpeMin = if (quality) 6 else 3, expectedRpeMax = if (quality) 8 else 4)
        } }
        store.write(Json.encodeToString(CoachState(goal = goal, profile = RunnerProfile(mapOf(2 to 90, 4 to 90, 7 to 90), 7),
            block = TrainingBlock("fixture", "2026-12-07", "2027-01-03", "Synthetic block", ZonedCatalogue.revision, goal), workouts = workouts)))
        return TrainingCoach(store, Clock.fixed(Instant.parse("${date}T21:00:00Z"), ZoneOffset.UTC)) to store
    }

    @Test fun `exceptional effort needs followup changes actual future instructions and edits undo unsupported action`() {
        for (unfinished in listOf(false, true)) {
        val (coach, _) = fixture()
        val input = ReportInput("hard-run", "0-2", "2026-12-08T09:00:00Z", 5.0, 2400, 9, unfinished = unfinished)
        coach.saveReport(input)
        assertEquals(2400, coach.snapshot().workouts.first { it.id == "0-4" }.durationSeconds)
        coach.saveReport(input.copy(context = EffortContext.EFFORT))
        val easier = coach.snapshot().workouts.first { it.id == "0-4" }
        assertEquals(1920, easier.durationSeconds)
        assertEquals(WorkoutKind.EASY, easier.kind)
        assertEquals(listOf("hard-run"), coach.snapshot().prescriptionHistory.last().evidenceIds)
        assertEquals("prototype-1", coach.snapshot().prescriptionHistory.last().policyVersion)
        assertTrue(easier.explanation!!.contains("20%"))
        assertEquals("2026-12-10", easier.date)
        val before = coach.snapshot()
        coach.saveReport(input.copy(context = EffortContext.EFFORT))
        assertEquals(before, coach.snapshot())
        coach.saveReport(input.copy(rpe = 4, context = EffortContext.EFFORT))
        val restored = coach.snapshot().workouts.first { it.id == "0-4" }
        assertEquals(2400, restored.durationSeconds)
        assertEquals(WorkoutKind.QUALITY, restored.kind)
        assertEquals(listOf("hard-run"), coach.snapshot().prescriptionHistory.last().evidenceIds)
        assertTrue(restored.explanation!!.contains("Feedback changed"))
        assertTrue(coach.snapshot().prescriptionHistory.any { it.previous.id == easier.id })
        }
    }
    @Test fun `Monday requires detailed feedback and eighty percent completion and caps growth without duplicate reviews`() {
        for ((fullReports, completions, expected) in listOf(Triple(1, 3, 7200), Triple(2, 2, 7200), Triple(2, 3, 7560))) {
            val (sunday, store) = fixture("2026-12-13")
            listOf(2, 4, 7).take(completions).forEachIndexed { index, day ->
                sunday.saveReport(ReportInput("report-$day", "0-$day", "2026-12-${if (day == 2) "08" else if (day == 4) "10" else "13"}T09:00:00Z",
                    distanceKm = if (index < fullReports) 5.0 else null,
                    elapsedSeconds = if (index < fullReports) 2400 else null,
                    rpe = if (index < fullReports) { if (day == 4) 8 else 4 } else null))
            }
            assertEquals(7200, sunday.snapshot().workouts.filter { it.id.startsWith("1-") }.sumOf { it.durationSeconds })
            val monday = TrainingCoach(store, Clock.fixed(Instant.parse("2026-12-14T08:00:00Z"), ZoneOffset.UTC))
            monday.reviewDue()
            val after = monday.snapshot()
            assertEquals(expected, after.workouts.filter { it.id.startsWith("1-") }.sumOf { it.durationSeconds })
            assertTrue(after.workouts.filter { it.id.startsWith("1-") }.all { it.pace == null })
            monday.reviewDue()
            assertEquals(after, monday.snapshot())
            assertEquals(3, after.workouts.count { it.id.startsWith("1-") })
            if (completions == 2) assertEquals(CompletionState.UNKNOWN, after.workouts.first { it.id == "0-7" }.status)
        }
    }

    @Test fun `two of last three unexpected reports reduce the coming week once and corrected evidence restores it`() {
        val (coach, store) = fixture("2026-12-13")
        val reports = listOf(
            ReportInput("pattern-a", "0-2", "2026-12-08T09:00:00Z", 5.0, 2400, 6, context = EffortContext.EFFORT),
            ReportInput("pattern-b", "0-4", "2026-12-10T09:00:00Z", 5.0, 2400, 4),
            ReportInput("pattern-c", "0-7", "2026-12-13T09:00:00Z", 5.0, 2400, 7, context = EffortContext.EFFORT))
        reports.take(2).forEach { coach.saveReport(it) }
        assertEquals(7200, coach.snapshot().workouts.filter { it.id.startsWith("1-") }.sumOf { it.durationSeconds })
        coach.saveReport(reports.last())
        assertEquals(6480, coach.snapshot().workouts.filter { it.id.startsWith("1-") }.sumOf { it.durationSeconds })
        val monday = TrainingCoach(store, Clock.fixed(Instant.parse("2026-12-14T08:00:00Z"), ZoneOffset.UTC))
        monday.reviewDue()
        assertEquals(6480, monday.snapshot().workouts.filter { it.id.startsWith("1-") }.sumOf { it.durationSeconds })
        monday.reviewDue()
        assertEquals(6480, monday.snapshot().workouts.filter { it.id.startsWith("1-") }.sumOf { it.durationSeconds })
        val copied = FileStateStore(Files.createTempDirectory("catchup-test").resolve("state.json"))
        copied.write(store.read()!!)
        val followingMonday = TrainingCoach(copied, Clock.fixed(Instant.parse("2026-12-21T08:00:00Z"), ZoneOffset.UTC))
        followingMonday.reviewDue()
        assertEquals(6480, followingMonday.snapshot().workouts.filter { it.id.startsWith("2-") }.sumOf { it.durationSeconds })
        monday.saveReport(reports.first().copy(rpe = 4))
        assertEquals(7200, monday.snapshot().workouts.filter { it.id.startsWith("1-") }.sumOf { it.durationSeconds })
    }

    @Test fun `mild area recurrence asks before reduction while acute flags suspend until explicitly resolved`() {
        val (coach, store) = fixture("2026-12-13")
        val knee = ReportInput("knee-first", "0-2", "2026-12-08T09:00:00Z", 5.0, 2400, 4,
            discomfort = listOf(Discomfort("left knee", DiscomfortCourse.NEW)))
        val shoulder = ReportInput("shoulder", "0-4", "2026-12-10T09:00:00Z", 5.0, 2400, 6,
            discomfort = listOf(Discomfort("right shoulder", DiscomfortCourse.NEW)))
        coach.saveReport(knee)
        coach.saveReport(shoulder)
        assertTrue(coach.snapshot().discomfortProposals.isEmpty())
        assertEquals(7200, coach.snapshot().workouts.filter { it.id.startsWith("1-") }.sumOf { it.durationSeconds })
        coach.saveReport(knee.copy(id = "knee-second", workoutId = "0-7", occurredAt = "2026-12-13T09:00:00Z",
            discomfort = listOf(Discomfort(" Left Knee ", DiscomfortCourse.RECURRING))))
        val proposal = coach.snapshot().discomfortProposals.single()
        assertNull(proposal.accepted)
        assertEquals(7200, coach.snapshot().workouts.filter { it.id.startsWith("1-") }.sumOf { it.durationSeconds })
        coach.respondToDiscomfort(proposal.id, true)
        assertEquals(6480, coach.snapshot().workouts.filter { it.id.startsWith("1-") }.sumOf { it.durationSeconds })
        coach.saveReport(shoulder.copy(discomfort = listOf(Discomfort("right shoulder", DiscomfortCourse.WORSENING))))
        assertTrue(coach.snapshot().workouts.first { it.id == "1-4" }.suspended)
        val monday = TrainingCoach(store, Clock.fixed(Instant.parse("2026-12-14T08:00:00Z"), ZoneOffset.UTC))
        monday.reviewDue()
        assertTrue(monday.snapshot().workouts.first { it.id == "1-4" }.suspended)
        monday.saveReport(shoulder.copy(discomfort = listOf(Discomfort("right shoulder", DiscomfortCourse.WORSENING, resolved = true))))
        assertFalse(monday.snapshot().workouts.first { it.id == "1-4" }.suspended)
        assertEquals(6480, monday.snapshot().workouts.filter { it.id.startsWith("1-") }.sumOf { it.durationSeconds })
        assertEquals(true, monday.snapshot().discomfortProposals.single().accepted)
    }

    @Test fun `unmapped expected effort cannot justify progression`() {
        for (suspended in listOf(false, true)) {
        val (coach, store) = fixture("2026-12-13")
        val initial = coach.snapshot()
        store.write(Json.encodeToString(initial.copy(workouts = initial.workouts.map {
            if (it.id.startsWith("0-")) if (suspended) it.copy(suspended = true) else it.copy(sourceId = "TMP-002") else it
        })))
        val unknownMapping = TrainingCoach(store, Clock.fixed(Instant.parse("2026-12-13T21:00:00Z"), ZoneOffset.UTC))
        listOf(2, 4, 7).forEach { day ->
            unknownMapping.saveReport(ReportInput("unmapped-$day", "0-$day", "2026-12-${if (day == 2) "08" else if (day == 4) "10" else "13"}T09:00:00Z", 5.0, 2400, 4))
        }
        assertTrue(unknownMapping.snapshot().reports.none { it.comparable })
        val monday = TrainingCoach(store, Clock.fixed(Instant.parse("2026-12-14T08:00:00Z"), ZoneOffset.UTC))
        monday.reviewDue()
        assertEquals(7200, monday.snapshot().workouts.filter { it.id.startsWith("1-") }.sumOf { it.durationSeconds })
        }
    }

    @Test fun `block end reassesses measured evidence and explicit continuation keeps level without forecasting achievement`() {
        val (_, store) = fixture()
        val coach = TrainingCoach(store, Clock.fixed(Instant.parse("2027-01-04T08:00:00Z"), ZoneOffset.UTC))
        coach.reviewDue()
        assertTrue(coach.snapshot().blockAssessments.last().summary.contains("insufficient", ignoreCase = true))
        assertTrue(coach.snapshot().achievements.isEmpty())
        coach.saveReport(ReportInput("measured", occurredAt = "2027-01-02T09:00:00Z", distanceKm = 10.0, elapsedSeconds = 2640, rpe = 8))
        assertTrue(coach.snapshot().blockAssessments.last().summary.contains("confirmation"))
        assertTrue(coach.snapshot().achievements.isEmpty())
        val previousIds = coach.snapshot().workouts.map { it.id }
        val next = coach.continueBlock("fixture")
        assertEquals("2027-01-04", next.startDate)
        assertTrue(next.description.contains("not a prediction"))
        assertTrue(coach.snapshot().workouts.map { it.id }.containsAll(previousIds))
        val firstWeek = coach.snapshot().workouts.filter { it.blockId == next.id }.take(3)
        assertTrue(firstWeek.sumOf { it.durationSeconds } <= 7200)
        val after = coach.snapshot()
        assertEquals(next, coach.continueBlock("fixture"))
        assertEquals(after, coach.snapshot())
    }

    @Test fun `preference regeneration preserves acute restrictions and completed prescriptions`() {
        val (coach, _) = fixture("2026-12-13")
        coach.saveReport(ReportInput("acute", "0-4", "2026-12-10T09:00:00Z", 5.0, 2400, 6,
            discomfort = listOf(Discomfort("left knee", DiscomfortCourse.WORSENING))))
        val performed = coach.snapshot().workouts.first { it.id == "0-4" }
        coach.saveProfile(coach.snapshot().profile!!.copy(weeklyKm = 20.0, performances = listOf(Performance(5000, 1500))))
        val next = coach.snapshot()
        assertEquals(performed, next.workouts.first { it.id == performed.id })
        val futureDemanding = next.workouts.filter { LocalDate.parse(it.date) > coach.today() && it.demanding }
        assertTrue(futureDemanding.isNotEmpty())
        assertTrue(futureDemanding.all { it.suspended })
    }

    @Test fun `late catchup respects current unresolved flags and clearing a flag does not increase midweek`() {
        val (sunday, store) = fixture("2026-12-13")
        listOf(2, 4, 7).forEach { day -> sunday.saveReport(ReportInput("full-$day", "0-$day", "2026-12-${if (day == 2) "08" else if (day == 4) "10" else "13"}T09:00:00Z", 5.0, 2400, 4)) }
        val wednesday = TrainingCoach(store, Clock.fixed(Instant.parse("2026-12-16T08:00:00Z"), ZoneOffset.UTC))
        val flagged = ReportInput("new-mild", occurredAt = "2026-12-15T09:00:00Z", discomfort = listOf(Discomfort("left knee", DiscomfortCourse.NEW)))
        wednesday.saveReport(flagged)
        assertEquals(7200, wednesday.snapshot().workouts.filter { it.id.startsWith("1-") }.sumOf { it.durationSeconds })
        val beforeRepeat = wednesday.snapshot()
        wednesday.reviewDue()
        assertEquals(beforeRepeat, wednesday.snapshot())
        wednesday.saveReport(flagged.copy(discomfort = listOf(Discomfort("left knee", DiscomfortCourse.NEW, resolved = true))))
        assertEquals(7200, wednesday.snapshot().workouts.filter { it.id.startsWith("1-") }.sumOf { it.durationSeconds })
    }

    @Test fun `regenerating a plan does not compound an existing exceptional effort reduction`() {
        val (coach, _) = fixture()
        coach.saveReport(ReportInput("exceptional", "0-2", "2026-12-08T09:00:00Z", 5.0, 2400, 9, context = EffortContext.EFFORT))
        coach.saveProfile(coach.snapshot().profile!!.copy(weeklyKm = 20.0, performances = listOf(Performance(5000, 1500))))
        val response = coach.snapshot().effortResponses.single()
        assertEquals(2370, response.baseline.durationSeconds)
        assertEquals(1896, coach.snapshot().workouts.first { it.id == response.baseline.id }.durationSeconds)
        assertEquals(1, coach.snapshot().effortResponseHistory.size)
        val before = coach.snapshot()
        coach.saveProfile(before.profile!!)
        assertEquals(before, coach.snapshot())
    }

    @Test fun `recurrence uses fourteen days including the boundary`() {
        for (gap in listOf(14L, 15L)) {
            val (coach, _) = fixture("2026-12-23")
            coach.saveReport(ReportInput("old", "0-2", "2026-12-08T09:00:00Z", discomfort = listOf(Discomfort("left knee", DiscomfortCourse.NEW))))
            val date = LocalDate.parse("2026-12-08").plusDays(gap)
            coach.saveReport(ReportInput("recent", "2-2", "${date}T09:00:00Z", discomfort = listOf(Discomfort("left knee", DiscomfortCourse.RECURRING))))
            assertEquals(if (gap == 14L) 1 else 0, coach.snapshot().discomfortProposals.size)
        }
    }

    @Test fun `missed review weeks without feedback do not accumulate progression`() {
        val (sunday, store) = fixture("2026-12-13")
        listOf(2, 4, 7).forEach { day -> sunday.saveReport(ReportInput("complete-$day", "0-$day", "2026-12-${if (day == 2) "08" else if (day == 4) "10" else "13"}T09:00:00Z", 5.0, 2400, 4)) }
        val delayed = TrainingCoach(store, Clock.fixed(Instant.parse("2026-12-28T08:00:00Z"), ZoneOffset.UTC))
        delayed.reviewDue()
        assertEquals(7200, delayed.snapshot().workouts.filter { it.id.startsWith("3-") }.sumOf { it.durationSeconds })
        assertEquals(3, delayed.snapshot().weeklyReviews.size)
        assertEquals(CompletionState.UNKNOWN, delayed.snapshot().workouts.first { it.id == "1-2" }.status)
        val before = delayed.snapshot()
        delayed.reviewDue()
        assertEquals(before, delayed.snapshot())
    }

    @Test fun `an isolated mild flag holds an already earned level instead of reducing it`() {
        val (sunday, store) = fixture("2026-12-13")
        listOf(2, 4, 7).forEach { day -> sunday.saveReport(ReportInput("complete-$day", "0-$day", "2026-12-${if (day == 2) "08" else if (day == 4) "10" else "13"}T09:00:00Z", 5.0, 2400, 4)) }
        val monday = TrainingCoach(store, Clock.fixed(Instant.parse("2026-12-14T08:00:00Z"), ZoneOffset.UTC))
        monday.reviewDue()
        val tuesday = TrainingCoach(store, Clock.fixed(Instant.parse("2026-12-15T21:00:00Z"), ZoneOffset.UTC))
        tuesday.saveReport(ReportInput("mild-current", "1-2", "2026-12-15T09:00:00Z", 5.0, 2520, 4,
            discomfort = listOf(Discomfort("left knee", DiscomfortCourse.NEW))))
        assertEquals(7560, tuesday.snapshot().workouts.filter { it.id.startsWith("1-") }.sumOf { it.durationSeconds })
        val before = tuesday.snapshot()
        tuesday.reviewDue()
        assertEquals(before, tuesday.snapshot())
    }

    @Test fun `a reduction that cannot fit valid structure maintains the existing prescription with an explanation`() {
        val store = FileStateStore(Files.createTempDirectory("minimum-structure-test").resolve("state.json"))
        val start = LocalDate.parse("2026-12-07")
        var coach = TrainingCoach(store, Clock.fixed(Instant.parse("2026-12-07T08:00:00Z"), ZoneOffset.UTC))
        coach.saveGoal(Goal(GoalDistance.TEN_K, 2700))
        coach.saveProfile(RunnerProfile(mapOf(2 to 45, 4 to 45, 7 to 90), 7, 20.0, listOf(Performance(5000, 1500))))
        coach.generatePlan()
        for (week in 0..3) {
            val sunday = start.plusWeeks(week.toLong()).plusDays(6)
            coach = TrainingCoach(store, Clock.fixed(sunday.atTime(21, 0).toInstant(ZoneOffset.UTC), ZoneOffset.UTC))
            val nextStart = start.plusWeeks(week + 1L)
            val before = coach.snapshot().workouts.filter { LocalDate.parse(it.date).weekStart() == nextStart }.sumOf { it.durationSeconds }
            val sessions = coach.snapshot().workouts.filter { LocalDate.parse(it.date).weekStart() == start.plusWeeks(week.toLong()) }
            sessions.forEach { workout ->
                val rpe = when (workout.kind) { WorkoutKind.QUALITY -> 4; WorkoutKind.LONG_RUN -> 7; else -> 6 }
                coach.saveReport(ReportInput("week-$week-${workout.id}", workout.id, "${workout.date}T09:00:00Z", 5.0, workout.durationSeconds, rpe, context = EffortContext.EFFORT))
            }
            val after = coach.snapshot().workouts.filter { LocalDate.parse(it.date).weekStart() == nextStart }.sumOf { it.durationSeconds }
            assertTrue("A failed reduction must not increase the existing future load", after <= before)
        }
        assertTrue(coach.snapshot().prescriptionHistory.any { it.reason.contains("cannot fit") })
        assertTrue(coach.snapshot().planningWarnings.isNotEmpty())
        val beforeRepeat = coach.snapshot()
        coach.reviewDue()
        assertEquals(beforeRepeat, coach.snapshot())
    }

    @Test fun `exceptional effort wins for its session when the report also completes a hard effort pattern`() {
        for (initialRpe in listOf(9, 7)) {
        val (coach, _) = fixture("2026-12-13")
        coach.saveReport(ReportInput("overlap-a", "0-2", "2026-12-08T09:00:00Z", 5.0, 2400, 6, context = EffortContext.EFFORT))
        coach.saveReport(ReportInput("overlap-b", "0-4", "2026-12-10T09:00:00Z", 5.0, 2400, 4))
        val input = ReportInput("overlap-c", "0-7", "2026-12-13T09:00:00Z", 5.0, 2400, initialRpe, context = EffortContext.EFFORT)
        coach.saveReport(input)
        if (initialRpe != 9) coach.saveReport(input.copy(rpe = 9))
        val replacement = coach.snapshot().workouts.first { it.id == "1-4" }
        assertEquals(WorkoutKind.EASY, replacement.kind)
        assertEquals(1920, replacement.durationSeconds)
        assertEquals(2160, coach.snapshot().workouts.first { it.id == "1-2" }.durationSeconds)
        val before = coach.snapshot()
        coach.reviewDue()
        assertEquals(before, coach.snapshot())
        }
    }

    @Test fun `resolving acute followup reveals the exceptional easy replacement`() {
        val (coach, _) = fixture()
        val input = ReportInput("acute-exceptional", "0-2", "2026-12-08T09:00:00Z", 5.0, 2400, 9,
            discomfort = listOf(Discomfort("left knee", DiscomfortCourse.NEW, sharp = true)))
        coach.saveReport(input)
        coach.saveReport(input.copy(context = EffortContext.EFFORT))
        assertTrue(coach.snapshot().workouts.first { it.id == "0-4" }.suspended)
        coach.saveReport(input.copy(context = EffortContext.EFFORT,
            discomfort = listOf(Discomfort("left knee", DiscomfortCourse.NEW, sharp = true, resolved = true))))
        val replacement = coach.snapshot().workouts.first { it.id == "0-4" }
        assertEquals(WorkoutKind.EASY, replacement.kind)
        assertEquals(1920, replacement.durationSeconds)
        assertFalse(replacement.suspended)
    }

}
