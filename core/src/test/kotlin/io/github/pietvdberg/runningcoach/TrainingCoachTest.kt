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
}
