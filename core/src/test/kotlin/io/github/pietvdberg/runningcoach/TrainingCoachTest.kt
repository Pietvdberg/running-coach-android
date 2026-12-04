package io.github.pietvdberg.runningcoach

import java.nio.file.Files
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import org.junit.Assert.*
import org.junit.Test
import kotlinx.serialization.json.*

class TrainingCoachTest {
    private val clock = Clock.fixed(Instant.parse("2026-12-07T08:00:00Z"), ZoneOffset.UTC)

    @Test fun `runner goal survives restarting the application workflow`() {
        val file = Files.createTempDirectory("coach-test").resolve("state.json")
        val coach = TrainingCoach(FileStateStore(file), clock)
        coach.saveGoal(Goal(GoalDistance.HALF_MARATHON, 7200))

        val restarted = TrainingCoach(FileStateStore(file), clock)
        assertEquals(21_097_500L, restarted.snapshot().goal!!.distance.millimetres)
        assertEquals(7200, restarted.snapshot().goal!!.targetSeconds)
    }

    @Test fun `rejects invalid goal without changing saved state`() {
        val file = Files.createTempDirectory("coach-test").resolve("state.json")
        val coach = TrainingCoach(FileStateStore(file), clock)
        assertThrows(IllegalArgumentException::class.java) {
            coach.saveGoal(Goal(GoalDistance.TEN_K, 0))
        }
        assertNull(coach.snapshot().goal)
    }

    @Test fun `availability and unknown performance survive restarting the workflow`() {
        val file = Files.createTempDirectory("coach-test").resolve("state.json")
        val coach = TrainingCoach(FileStateStore(file), clock)
        coach.saveProfile(RunnerProfile(availableMinutes = mapOf(2 to 30, 4 to 45, 7 to 60), longRunDay = 7))

        val profile = TrainingCoach(FileStateStore(file), clock).snapshot().profile!!
        assertNull(profile.weeklyKm)
        assertTrue(profile.performances.isEmpty())
        assertEquals(45, profile.availableMinutes[4])
        assertEquals(7, profile.longRunDay)
    }

    @Test fun `current fitness paces conform to the pinned Zoned reference`() {
        val coach = TrainingCoach(FileStateStore(Files.createTempDirectory("coach-test").resolve("state.json")), clock)
        coach.saveProfile(RunnerProfile(
            availableMinutes = mapOf(2 to 45, 4 to 45, 7 to 60), longRunDay = 7,
            weeklyKm = 20.0, performances = listOf(Performance(5000, 1500))
        ))
        coach.saveGoal(Goal(GoalDistance.TEN_K, 2700))
        val reference = Json.parseToJsonElement(javaClass.getResource("/zoned/pace-fixture.json")!!.readText()).jsonObject
        val paces = coach.trainingPaces()!!
        assertEquals(reference.getValue("vma").jsonPrimitive.double, paces.estimatedVma, 0.000001)
        mapOf("E" to paces.easy, "M" to paces.marathon, "T" to paces.threshold,
            "I" to paces.interval, "R" to paces.repetition).forEach { (intensity, actual) ->
            val expected = reference.getValue("paces").jsonObject.getValue(intensity).jsonObject
            assertEquals(expected.getValue("min").jsonPrimitive.double, actual.fasterMinutesPerKm, 0.000001)
            assertEquals(expected.getValue("max").jsonPrimitive.double, actual.slowerMinutesPerKm, 0.000001)
        }
    }

    @Test fun `unknown performance produces a walk run block without a race date`() {
        val coach = TrainingCoach(FileStateStore(Files.createTempDirectory("coach-test").resolve("state.json")), clock)
        coach.saveGoal(Goal(GoalDistance.TEN_K, 2700))
        coach.saveProfile(RunnerProfile(mapOf(2 to 30, 4 to 45, 7 to 60), 7))
        coach.generatePlan()

        val state = coach.snapshot()
        assertNull(coach.trainingPaces())
        assertNull(state.goal!!.deadline)
        assertEquals("2026-12-07", state.block!!.startDate)
        assertTrue(state.workouts.isNotEmpty())
        assertEquals("REC-002", state.workouts.first().sourceId)
        assertTrue(state.workouts.first().segments.any { it.instruction.contains("walk", ignoreCase = true) })
        assertTrue(state.workouts.all { workout ->
            workout.durationSeconds <= state.profile!!.availableMinutes.getValue(java.time.LocalDate.parse(workout.date).dayOfWeek.value) * 60
        })
    }

    @Test fun `known fitness creates complete source workouts paced from actual performance`() {
        val coach = TrainingCoach(FileStateStore(Files.createTempDirectory("coach-test").resolve("state.json")), clock)
        coach.saveGoal(Goal(GoalDistance.TEN_K, 2700))
        coach.saveProfile(RunnerProfile(mapOf(2 to 45, 4 to 45, 7 to 90), 7, 20.0, listOf(Performance(5000, 1500))))
        coach.generatePlan()
        val state = coach.snapshot()
        val first = state.workouts.first()
        assertEquals("END-013", first.sourceId)
        assertEquals(2100, first.durationSeconds)
        assertEquals(6.03, first.pace!!.fasterMinutesPerKm, 0.000001)
        assertTrue(first.segments.any { it.phase == SegmentPhase.WARM_UP })
        assertTrue(first.segments.any { it.phase == SegmentPhase.COOL_DOWN })
        assertEquals("2027-02-28", state.block!!.endDate)
    }

    @Test fun `changing goal rebuilds future training while preserving past prescriptions and prior goals`() {
        val file = Files.createTempDirectory("coach-test").resolve("state.json")
        val coach = TrainingCoach(FileStateStore(file), clock)
        coach.saveGoal(Goal(GoalDistance.TEN_K, 2700))
        coach.saveProfile(RunnerProfile(mapOf(2 to 45, 4 to 45, 7 to 90), 7, 20.0, listOf(Performance(5000, 1500))))
        coach.generatePlan()
        val previousBlock = coach.snapshot().block!!
        val firstId = coach.snapshot().workouts.first().id
        coach.saveReport(ReportInput("preserved-report", firstId, "2026-12-08T09:00:00Z", 5.0, 2100, 4))
        val pastWorkout = coach.snapshot().workouts.first()
        val pastReport = coach.snapshot().reports.single()

        val later = TrainingCoach(FileStateStore(file), Clock.offset(clock, java.time.Duration.ofDays(10)))
        val newGoal = Goal(GoalDistance.HALF_MARATHON, 7200)
        later.saveGoal(newGoal)
        val revised = later.snapshot()
        assertEquals(pastWorkout, revised.workouts.first { it.id == pastWorkout.id })
        assertEquals(pastReport, revised.reports.single())
        assertTrue(revised.goalHistory.any { it.goal.distance == GoalDistance.TEN_K })
        assertNotEquals(previousBlock.id, revised.block!!.id)
        assertEquals(newGoal, revised.block!!.goal)
        val ids = revised.workouts.map { it.id }
        later.saveGoal(newGoal)
        assertEquals(ids, later.snapshot().workouts.map { it.id })
    }

    @Test fun `conflicting preference changes offer alternatives without replacing the valid plan`() {
        val coach = TrainingCoach(FileStateStore(Files.createTempDirectory("coach-test").resolve("state.json")), clock)
        coach.saveGoal(Goal(GoalDistance.TEN_K, 2700))
        coach.saveProfile(RunnerProfile(mapOf(2 to 30, 4 to 45, 7 to 60), 7))
        coach.generatePlan()
        val before = coach.snapshot()
        val failure = assertThrows(IllegalStateException::class.java) {
            coach.saveProfile(RunnerProfile(mapOf(2 to 10, 4 to 10, 7 to 10), 7))
        }
        assertTrue(failure.message!!.contains("25 minutes"))
        assertEquals(before, coach.snapshot())
    }

    @Test fun `plan detail defaults to day and switching persists without changing workouts`() {
        val file = Files.createTempDirectory("coach-test").resolve("state.json")
        val coach = TrainingCoach(FileStateStore(file), clock)
        coach.saveGoal(Goal(GoalDistance.TEN_K, 2700))
        coach.saveProfile(RunnerProfile(mapOf(2 to 30, 4 to 45, 7 to 60), 7))
        coach.generatePlan()
        val before = coach.snapshot().workouts
        assertEquals(PlanDetail.DAY, coach.snapshot().preferences.detail)
        coach.savePlanDetail(PlanDetail.WEEK)
        val restarted = TrainingCoach(FileStateStore(file), clock)
        assertEquals(PlanDetail.WEEK, restarted.snapshot().preferences.detail)
        assertEquals(before, restarted.snapshot().workouts)
    }

    @Test fun `large goal gap offers alternatives while training starts from measured current fitness`() {
        val coach = TrainingCoach(FileStateStore(Files.createTempDirectory("coach-test").resolve("state.json")), clock)
        coach.saveGoal(Goal(GoalDistance.TEN_K, 1200))
        coach.saveProfile(RunnerProfile(mapOf(2 to 45, 4 to 45, 7 to 90), 7, 20.0, listOf(Performance(5000, 1500))))
        coach.generatePlan()
        assertTrue(coach.snapshot().block!!.description.contains("slower target"))
        assertEquals(6.03, coach.snapshot().workouts.first().pace!!.fasterMinutesPerKm, 0.000001)
    }
    @Test fun `completion only report preserves unknowns and report edits retain originals`() {
        val file = Files.createTempDirectory("coach-test").resolve("state.json")
        val coach = TrainingCoach(FileStateStore(file), clock)
        coach.saveGoal(Goal(GoalDistance.TEN_K, 2700))
        coach.saveProfile(RunnerProfile(mapOf(2 to 30, 4 to 45, 7 to 60), 7))
        coach.generatePlan()
        val workout = coach.snapshot().workouts.first()
        val input = ReportInput(id = "stable-submit", workoutId = workout.id, occurredAt = "2026-12-08T09:00:00Z")
        coach.saveReport(input)
        coach.saveReport(input)
        assertEquals(1, coach.snapshot().reports.size)
        val report = coach.snapshot().reports.single()
        assertNull(report.distanceKm)
        assertNull(report.elapsedSeconds)
        assertNull(report.rpe)
        assertEquals(CompletionState.COMPLETED, coach.snapshot().workouts.first().status)
        assertEquals(CompletionState.UNKNOWN, coach.snapshot().workouts[1].status)
        val later = TrainingCoach(FileStateStore(file), Clock.offset(clock, java.time.Duration.ofDays(3)))
        later.saveReport(input.copy(distanceKm = 3.2, elapsedSeconds = 1800, rpe = 4))
        val edited = later.snapshot().reports.single()
        assertEquals(report.enteredAt, edited.enteredAt)
        assertEquals(input.occurredAt, edited.occurredAt)
        assertNotNull(edited.editedAt)
        assertEquals(report, later.snapshot().reportHistory.single().previous)
        assertEquals(3.2, edited.distanceKm!!, 0.000001)
    }

    @Test fun `manual actual achievement needs confirmation and corrections revoke the evidence`() {
        val file = Files.createTempDirectory("coach-test").resolve("state.json")
        val coach = TrainingCoach(FileStateStore(file), clock)
        coach.saveGoal(Goal(GoalDistance.HALF_MARATHON, 7200))
        val input = ReportInput("manual", occurredAt = "2026-12-06T09:00:00Z", distanceKm = 21.0975)
        coach.saveReport(input)
        assertFalse(coach.canConfirmAchievement("manual"))
        assertThrows(IllegalArgumentException::class.java) { coach.confirmAchievement("manual") }
        coach.saveReport(input.copy(elapsedSeconds = 7100))
        assertTrue(coach.canConfirmAchievement("manual"))
        assertTrue(coach.snapshot().achievements.isEmpty())
        coach.confirmAchievement("manual")
        coach.confirmAchievement("manual")
        assertEquals(1, coach.snapshot().achievements.size)
        coach.saveReport(input.copy(distanceKm = 21.0, elapsedSeconds = 7100))
        assertNotNull(coach.snapshot().achievements.single().revokedAt)
        assertFalse(coach.canConfirmAchievement("manual"))
        val before = coach.snapshot()
        for (invalid in listOf(input.copy(distanceKm = Double.NaN), input.copy(elapsedSeconds = 0), input.copy(rpe = 11))) {
            assertThrows(IllegalArgumentException::class.java) { coach.saveReport(invalid) }
            assertEquals(before, coach.snapshot())
        }
    }

    @Test fun `context and separate discomfort areas persist without inventing comparison evidence`() {
        val file = Files.createTempDirectory("coach-test").resolve("state.json")
        val coach = TrainingCoach(FileStateStore(file), clock)
        coach.saveGoal(Goal(GoalDistance.TEN_K, 2700))
        coach.saveProfile(RunnerProfile(mapOf(2 to 30, 4 to 45, 7 to 60), 7))
        coach.generatePlan()
        val workout = coach.snapshot().workouts.first()
        val input = ReportInput("flagged", workout.id, "2026-12-06T09:00:00Z", 3.0, 1800, 8,
            deviation = "Changed to hill repeats", unfinished = true, context = EffortContext.CHANGED_WORKOUT,
            discomfort = listOf(Discomfort("left knee", DiscomfortCourse.NEW), Discomfort("right shoulder", DiscomfortCourse.RECURRING)))
        val report = coach.saveReport(input)
        assertFalse(report.comparable)
        coach.saveReport(ReportInput("manual-no-range", occurredAt = "2026-12-05T09:00:00Z", rpe = 4))
        val restarted = TrainingCoach(FileStateStore(file), clock).snapshot()
        assertEquals(2, restarted.reports.first { it.id == "flagged" }.discomfort.size)
        assertFalse(restarted.reports.first { it.id == "manual-no-range" }.comparable)
        assertEquals("left knee", restarted.reports.first().discomfort.first().area)
        val before = coach.snapshot()
        assertThrows(IllegalArgumentException::class.java) { coach.markSkipped(workout.id) }
        assertEquals(before, coach.snapshot())
        val nextId = coach.snapshot().workouts[1].id
        coach.markSkipped(nextId)
        assertEquals(CompletionState.SKIPPED, coach.snapshot().workouts[1].status)
        assertEquals(before.workouts.map { it.id }, coach.snapshot().workouts.map { it.id })
        assertEquals(report, coach.snapshot().reports.first { it.id == "flagged" })

    }

    @Test fun `changing todays limit explains a conflict instead of retaining an overlong run`() {
        val file = Files.createTempDirectory("coach-test").resolve("state.json")
        val coach = TrainingCoach(FileStateStore(file), clock)
        coach.saveGoal(Goal(GoalDistance.TEN_K, 2700))
        coach.saveProfile(RunnerProfile(mapOf(2 to 30, 4 to 45, 7 to 60), 7))
        coach.generatePlan()
        val tuesday = TrainingCoach(FileStateStore(file), Clock.offset(clock, java.time.Duration.ofDays(1)))
        val before = tuesday.snapshot()
        val failure = assertThrows(IllegalArgumentException::class.java) {
            tuesday.saveProfile(before.profile!!.copy(availableMinutes = mapOf(2 to 25, 4 to 45, 7 to 60)))
        }
        assertTrue(failure.message!!.contains("Today's"))
        assertEquals(before, tuesday.snapshot())
    }

    @Test fun `preference changes cannot schedule a new run adjacent to todays retained session`() {
        val file = Files.createTempDirectory("coach-test").resolve("state.json")
        val coach = TrainingCoach(FileStateStore(file), clock)
        coach.saveGoal(Goal(GoalDistance.TEN_K, 2700))
        coach.saveProfile(RunnerProfile(mapOf(1 to 45, 3 to 45, 5 to 60), 5))
        coach.generatePlan()
        val before = coach.snapshot()
        val conflict = assertThrows(IllegalArgumentException::class.java) {
            coach.saveProfile(RunnerProfile(mapOf(1 to 45, 2 to 45, 4 to 45, 7 to 90), 7))
        }
        assertTrue(conflict.message!!.contains("rest day"))
        assertEquals(before, coach.snapshot())
    }

}
