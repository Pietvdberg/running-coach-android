package io.github.pietvdberg.runningcoach

import java.nio.file.Files
import java.time.*
import org.junit.Assert.*
import org.junit.Test

class DashboardWorkflowTest {
    @Test fun `dashboard uses actual local occurrence dates measured pace unknown effort and declared intent`() {
        val file = FileStateStore(Files.createTempDirectory("dashboard-ux").resolve("state.json"))
        val clock = Clock.fixed(Instant.parse("2026-12-07T12:00:00Z"), ZoneOffset.UTC)
        val coach = TrainingCoach(file, clock)
        coach.saveGoal(Goal(GoalDistance.FIVE_K, 1500))
        coach.saveReport(ReportInput("fartlek", occurredAt = "2026-12-07T09:00:00Z", distanceKm = 5.0, elapsedSeconds = 1500, rpe = 4, declaredType = RunType.FARTLEK))
        coach.saveReport(ReportInput("long", occurredAt = "2026-12-06T09:00:00Z", distanceKm = 10.0, elapsedSeconds = 3000, declaredType = RunType.LONG))
        coach.saveReport(ReportInput("distance-only", occurredAt = "2026-12-05T09:00:00Z", distanceKm = 5.0))
        coach.saveReport(ReportInput("unmeasured", occurredAt = "2026-12-04T09:00:00Z"))
        coach.saveReport(ReportInput("older", occurredAt = "2026-11-30T09:00:00Z", distanceKm = 8.0, elapsedSeconds = 3000))
        val data = coach.dashboard(7)
        assertEquals(300.0, data.targetSecondsPerKm!!, 0.0001)
        assertEquals(20.0, data.recordedKm, 0.0001)
        assertEquals(4, data.completedRuns)
        assertEquals(1, data.missingDistance)
        assertEquals(2, data.omittedPace)
        assertEquals(2, data.points.size)
        assertEquals(300.0, data.points.first { it.reportId == "fartlek" }.paceSecondsPerKm, 0.0001)
        assertNull(data.points.first { it.reportId == "long" }.rpe)
        assertEquals(1, coach.dashboard(7, RunType.FARTLEK).points.size)
        assertFalse(coach.snapshot().reports.first { it.id == "fartlek" }.comparable)
        assertEquals(28.0, coach.dashboard(30).recordedKm, 0.0001)
        val corrected = coach.openRunDraft(reportId = "long").copy(distance = "9")
        coach.finishRunDraft(corrected, automatic = false)
        assertEquals(19.0, coach.dashboard(7).recordedKm, 0.0001)
        assertEquals(RunType.LONG, coach.snapshot().reports.first { it.id == "long" }.runType)
    }
    @Test fun `half marathon target and local year boundary periods use exact actual facts`() {
        val zone = ZoneId.of("Asia/Tokyo")
        val clock = Clock.fixed(Instant.parse("2026-12-31T16:00:00Z"), zone) // Jan 1 locally.
        val coach = TrainingCoach(FileStateStore(Files.createTempDirectory("dashboard-boundary").resolve("state.json")), clock)
        coach.saveGoal(Goal(GoalDistance.HALF_MARATHON, 7200))
        val today = coach.today()
        for (age in listOf(0L, 6L, 7L, 29L, 30L, 89L, 90L, -1L)) {
            coach.saveReport(ReportInput("age-$age", occurredAt = today.minusDays(age).atStartOfDay(zone).plusSeconds(1).toInstant().toString(), distanceKm = 1.0, elapsedSeconds = 600))
        }
        assertEquals(7200 / 21.0975, coach.dashboard().targetSecondsPerKm!!, .000001)
        assertEquals(2.0, coach.dashboard(7).recordedKm, .0)
        assertEquals(4.0, coach.dashboard(30).recordedKm, .0)
        assertEquals(6.0, coach.dashboard(90).recordedKm, .0)
        assertEquals("2027-01-01", coach.dashboard().endDate)
    }

    @Test fun `preserved prescriptions and declared intent classify runs independently of their actual speed`() {
        val file = FileStateStore(Files.createTempDirectory("dashboard-intent").resolve("state.json"))
        val start = Clock.fixed(Instant.parse("2026-12-07T12:00:00Z"), ZoneOffset.UTC)
        val planner = TrainingCoach(file, start)
        planner.saveGoal(Goal(GoalDistance.TEN_K, 2700))
        planner.saveProfile(RunnerProfile(mapOf(2 to 45, 4 to 45, 7 to 90), 7, 20.0, listOf(Performance(5000, 1500))))
        planner.generatePlan()
        val coach = TrainingCoach(file, Clock.offset(start, Duration.ofDays(7)))
        for (workout in coach.snapshot().workouts.take(3)) {
            coach.saveReport(ReportInput(workout.id, workout.id, "${workout.date}T10:00:00Z", 5.0, 1800, 4, declaredType = RunType.FAST))
        }
        assertEquals(setOf(RunType.EASY, RunType.FARTLEK, RunType.LONG), coach.dashboard().points.map { it.type }.toSet())
        assertTrue(coach.snapshot().reports.all { it.declaredType == null })
        val easy = coach.snapshot().reports.first { it.runType == RunType.EASY }
        coach.finishRunDraft(coach.openRunDraft(reportId = easy.id).copy(distance = "1", elapsed = "20"), false)
        assertEquals(RunType.EASY, coach.dashboard().points.first { it.reportId == easy.id }.type)
        coach.saveReport(ReportInput("slow-tempo", occurredAt = "2026-12-14T10:00:00Z", distanceKm = 5.0, elapsedSeconds = 3600, declaredType = RunType.FAST))
        assertEquals(RunType.FAST, coach.dashboard().points.first { it.reportId == "slow-tempo" }.type)
        assertFalse(coach.snapshot().reports.first { it.id == "slow-tempo" }.comparable)
        val beginner = TrainingCoach(FileStateStore(Files.createTempDirectory("dashboard-walk").resolve("state.json")), start)
        beginner.saveGoal(Goal(GoalDistance.FIVE_K, 1800))
        beginner.saveProfile(RunnerProfile(mapOf(2 to 45, 4 to 45, 7 to 60), 7))
        beginner.generatePlan()
        val walk = beginner.snapshot().workouts.first()
        beginner.saveReport(ReportInput("walk", walk.id, "2026-12-07T10:00:00Z", 2.0, 1200))
        assertEquals(RunType.WALK_RUN, beginner.dashboard().points.single().type)
    }

}
