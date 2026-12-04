package io.github.pietvdberg.runningcoach

import java.nio.file.Files
import java.time.*
import org.junit.Assert.*
import org.junit.Test

class DiscomfortResolutionTest {
    private fun fixture(): Pair<TrainingCoach, StateStore> {
        val store = FileStateStore(Files.createTempDirectory("resolution-test").resolve("state.json"))
        val monday = Clock.fixed(Instant.parse("2026-12-07T08:00:00Z"), ZoneOffset.UTC)
        TrainingCoach(store, monday).also {
            it.saveGoal(Goal(GoalDistance.TEN_K, 2700))
            it.saveProfile(RunnerProfile(mapOf(2 to 45, 4 to 45, 7 to 90), 7, 20.0, listOf(Performance(5000, 1500))))
            it.generatePlan()
        }
        return TrainingCoach(store, Clock.offset(monday, Duration.ofDays(2))) to store
    }

    @Test fun `resolving one area preserves original data other flags history and idempotency`() {
        val (coach, store) = fixture()
        val report = coach.saveReport(ReportInput("areas", occurredAt = "2026-12-08T09:00:00Z", distanceKm = 5.0,
            elapsedSeconds = 1800, rpe = 4, discomfort = listOf(Discomfort("left knee", DiscomfortCourse.NEW, sharp = true), Discomfort("right calf", DiscomfortCourse.NEW))))
        assertTrue(coach.snapshot().workouts.any { it.suspended })
        val before = coach.snapshot()
        assertThrows(IllegalArgumentException::class.java) { coach.resolveDiscomfort("missing", "left knee") }
        assertThrows(IllegalArgumentException::class.java) { coach.resolveDiscomfort("areas", "missing area") }
        assertEquals(before, coach.snapshot())
        coach.resolveDiscomfort("areas", " LEFT KNEE ")
        val after = coach.snapshot()
        assertEquals(report.copy(editedAt = coach.now().toString(), discomfort = listOf(report.discomfort[0].copy(resolved = true), report.discomfort[1])), after.reports.single())
        assertEquals(report, after.reportHistory.single().previous)
        assertFalse(after.reports.single().discomfort[1].resolved)
        assertFalse(after.workouts.any { it.suspended })
        assertEquals(after, TrainingCoach(store).snapshot())
        coach.resolveDiscomfort("areas", "left knee")
        assertEquals(after, coach.snapshot())
        // Reopening through the existing report editor reinstates the flag and restriction.
        coach.saveReport(ReportInput(report.id, report.workoutId, report.occurredAt, report.distanceKm, report.elapsedSeconds,
            report.rpe, report.deviation, report.unfinished, report.context, report.discomfort))
        assertTrue(coach.snapshot().workouts.any { it.suspended })
    }

    @Test fun `resolving a report never bulk clears recurrence or unrelated acute reports`() {
        val (coach, _) = fixture()
        listOf("first" to "2026-12-08", "second" to "2026-12-09").forEach { (id, day) ->
            coach.saveReport(ReportInput(id, occurredAt = "${day}T08:00:00Z", discomfort = listOf(Discomfort("left knee", DiscomfortCourse.RECURRING, sharp = true))))
        }
        assertTrue(coach.snapshot().discomfortProposals.any { !it.resolved })
        coach.resolveDiscomfort("first", "left knee")
        assertFalse(coach.snapshot().reports.first { it.id == "second" }.discomfort.single().resolved)
        assertTrue(coach.snapshot().workouts.any { it.suspended })
        assertTrue(coach.snapshot().discomfortProposals.any { !it.resolved })
        coach.resolveDiscomfort("second", "left knee")
        assertFalse(coach.snapshot().workouts.any { it.suspended })
        assertTrue(coach.snapshot().discomfortProposals.all { it.resolved })
        assertEquals(2, coach.snapshot().reportHistory.size)
    }
}
