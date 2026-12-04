package io.github.pietvdberg.runningcoach

import java.nio.file.Files
import java.time.*
import org.junit.Assert.*
import org.junit.Test

class SchedulingWorkflowTest {
    private val clock = Clock.fixed(Instant.parse("2026-12-07T08:00:00Z"), ZoneOffset.UTC)

    @Test fun `conflicting move offers a fitting alternative and accepted moves preserve identity without backlog`() {
        val store = FileStateStore(Files.createTempDirectory("scheduling-test").resolve("state.json"))
        val reminders = mutableListOf<CoachState>()
        val coach = TrainingCoach(store, clock, ReminderSink { reminders += it })
        coach.saveGoal(Goal(GoalDistance.TEN_K, 2700))
        coach.saveProfile(RunnerProfile(mapOf(2 to 45, 4 to 45, 5 to 45, 7 to 90), 7, 20.0, listOf(Performance(5000, 1500))))
        coach.generatePlan()
        val workout = coach.snapshot().workouts[1]
        val before = coach.snapshot()
        val count = reminders.size
        val rejected = coach.requestMove(workout.id, "2026-12-09")
        assertFalse(rejected.accepted)
        assertTrue(rejected.alternatives.contains("2026-12-11"))
        assertEquals(before, coach.snapshot())
        assertEquals(count, reminders.size)
        assertTrue(coach.requestMove(workout.id, "2026-12-11").accepted)
        val moved = coach.snapshot().workouts.first { it.id == workout.id }
        assertEquals("2026-12-11", moved.date)
        assertEquals(workout.segments, moved.segments)
        assertEquals(before.workouts.size, coach.snapshot().workouts.size)
        val after = coach.snapshot()
        assertTrue(coach.requestMove(workout.id, "2026-12-11").accepted)
        assertEquals(after, coach.snapshot())
        assertEquals(count + 1, reminders.size)
        coach.markSkipped(workout.id)
        assertEquals(before.workouts.size, coach.snapshot().workouts.size)
        assertEquals(CompletionState.SKIPPED, TrainingCoach(store, clock).snapshot().workouts.first { it.id == workout.id }.status)
    }
    @Test fun `moving a first session before the block preserves the remaining calendar level at review`() {
        val store = FileStateStore(Files.createTempDirectory("calendar-test").resolve("state.json"))
        val friday = Clock.fixed(Instant.parse("2026-12-04T08:00:00Z"), ZoneOffset.UTC)
        val coach = TrainingCoach(store, friday)
        coach.saveGoal(Goal(GoalDistance.TEN_K, 2700))
        coach.saveProfile(RunnerProfile(mapOf(2 to 45, 4 to 45, 5 to 45, 7 to 90), 7, 20.0, listOf(Performance(5000, 1500))))
        coach.generatePlan()
        assertTrue(coach.requestMove(coach.snapshot().workouts.first().id, "2026-12-04").accepted)
        assertEquals("2026-12-04", coach.snapshot().block!!.startDate)
        assertEquals(1, coach.snapshot().blockRevisions.size)
        val expected = coach.snapshot().workouts.filter { LocalDate.parse(it.date).weekStart() == LocalDate.parse("2026-12-07") }.sumOf { it.durationSeconds }
        val futureWeek = LocalDate.parse("2026-12-14")
        val untouched = coach.snapshot().workouts.filter { LocalDate.parse(it.date).weekStart() == futureWeek }.map { it.segments }
        val monday = TrainingCoach(store, clock)
        monday.reviewDue()
        assertTrue(monday.snapshot().planningWarnings.isEmpty())
        assertEquals(expected, monday.snapshot().weeklyReviews.single().targetSeconds)
        assertEquals(expected, monday.snapshot().workouts.filter { LocalDate.parse(it.date).weekStart() == LocalDate.parse("2026-12-07") }.sumOf { it.durationSeconds })
        assertEquals(untouched, monday.snapshot().workouts.filter { LocalDate.parse(it.date).weekStart() == futureWeek }.map { it.segments })
        val after = monday.snapshot()
        monday.reviewDue()
        assertEquals(after, monday.snapshot())
    }

    @Test fun `moves respect session limits rest spacing and the chosen deadline without changing state`() {
        val store = FileStateStore(Files.createTempDirectory("move-constraints-test").resolve("state.json"))
        val coach = TrainingCoach(store, clock)
        coach.saveGoal(Goal(GoalDistance.TEN_K, 2700, "2027-03-01"))
        coach.saveProfile(RunnerProfile(mapOf(2 to 45, 4 to 45, 5 to 30, 7 to 90), 7, 20.0, listOf(Performance(5000, 1500))))
        coach.generatePlan()
        val id = coach.snapshot().workouts[1].id
        val before = coach.snapshot()
        assertTrue(coach.requestMove(id, "2026-12-11").explanation!!.contains("time limit"))
        assertTrue(coach.requestMove(id, "2026-12-08").explanation!!.contains("rest day"))
        assertTrue(coach.requestMove(id, "2027-03-04").explanation!!.contains("goal date"))
        assertEquals(before, coach.snapshot())
    }

    @Test fun `local reminder preferences persist and intentions follow moves timezone and completion without replay`() {
        val store = FileStateStore(Files.createTempDirectory("reminder-plan-test").resolve("state.json"))
        val coach = TrainingCoach(store, clock)
        coach.saveGoal(Goal(GoalDistance.TEN_K, 2700))
        coach.saveProfile(RunnerProfile(mapOf(2 to 45, 4 to 45, 5 to 45, 7 to 90), 7))
        coach.generatePlan()
        assertTrue(coach.desiredReminders().isEmpty())
        coach.setReminder(true, "09:15")
        val before = coach.snapshot()
        coach.setReminder(true, "09:15")
        assertEquals(before, coach.snapshot())
        val intents = coach.desiredReminders()
        assertEquals(intents.size, intents.map { it.workoutId }.distinct().size)
        assertEquals("2026-12-08T09:15:00Z", intents.first().scheduledAt)
        val thursday = coach.snapshot().workouts[1]
        assertTrue(coach.requestMove(thursday.id, "2026-12-11").accepted)
        assertEquals("2026-12-11T09:15:00Z", coach.desiredReminders().first { it.workoutId == thursday.id }.scheduledAt)
        val newYork = TrainingCoach(store, Clock.fixed(clock.instant(), ZoneId.of("America/New_York")))
        assertEquals("2026-12-08T14:15:00Z", newYork.desiredReminders().first().scheduledAt)
        val tuesday = TrainingCoach(store, Clock.fixed(Instant.parse("2026-12-08T08:30:00Z"), ZoneOffset.UTC))
        val firstId = tuesday.snapshot().workouts.first().id
        tuesday.saveReport(ReportInput("early-completion", firstId, "2026-12-08T08:00:00Z"))
        assertFalse(tuesday.desiredReminders().any { it.workoutId == firstId })
        val late = TrainingCoach(store, Clock.fixed(Instant.parse("2027-04-01T08:00:00Z"), ZoneOffset.UTC))
        assertTrue(late.desiredReminders().isEmpty())
    }

}
