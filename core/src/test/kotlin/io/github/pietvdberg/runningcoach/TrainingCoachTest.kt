package io.github.pietvdberg.runningcoach

import java.nio.file.Files
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import org.junit.Assert.*
import org.junit.Test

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
}
