package io.github.pietvdberg.runningcoach

import java.nio.file.Files
import java.time.*
import org.junit.Assert.*
import org.junit.Test

class PlatformBoundaryWorkflowTest {
    private val clock = Clock.fixed(Instant.parse("2026-12-07T08:00:00Z"), ZoneOffset.UTC)
    @Test fun `committed data and observable state survive reminder failure and reconciliation can retry`() {
        val store = FileStateStore(Files.createTempDirectory("reminder-failure-test").resolve("state.json"))
        var fail = true
        var calls = 0
        val coach = TrainingCoach(store, clock, ReminderSink { calls++; if (fail) error("Synthetic scheduler failure") })
        val goal = Goal(GoalDistance.TEN_K, 2700)
        coach.saveGoal(goal)
        assertEquals(goal, coach.snapshot().goal)
        assertEquals(coach.snapshot(), coach.states.value)
        assertEquals(goal, TrainingCoach(store, clock).snapshot().goal)
        assertNotNull(coach.reminderProblem())
        val before = coach.snapshot()
        fail = false
        assertTrue(coach.reconcileReminders())
        assertNull(coach.reminderProblem())
        assertEquals(before, coach.snapshot())
        assertEquals(2, calls)
    }
}
