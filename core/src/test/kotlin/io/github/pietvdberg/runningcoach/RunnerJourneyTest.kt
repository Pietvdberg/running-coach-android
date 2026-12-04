package io.github.pietvdberg.runningcoach

import java.nio.file.Files
import java.time.*
import org.junit.Assert.*
import org.junit.Test

class RunnerJourneyTest {
    @Test fun `offline runner journey retains actual history through adaptation moves achievement goal edits and backup`() {
        val file = Files.createTempDirectory("runner-journey").resolve("state.json")
        fun at(day: String) = TrainingCoach(FileStateStore(file), Clock.fixed(Instant.parse("${day}T20:00:00Z"), ZoneOffset.UTC))
        var coach = at("2026-12-07")
        coach.saveGoal(Goal(GoalDistance.TEN_K, 2700))
        coach.saveProfile(RunnerProfile(mapOf(2 to 45, 4 to 45, 5 to 45, 7 to 90), 7, 20.0, listOf(Performance(5000, 1500))))
        coach.generatePlan()
        coach.setReminder(true, "09:15")
        assertTrue(coach.snapshot().block!!.description.contains("not a prediction"))
        val week0 = coach.snapshot().workouts.take(3)
        val week1 = coach.snapshot().workouts.drop(3).take(3)
        val baseline = week0.sumOf { it.durationSeconds }
        coach = at("2026-12-13")
        week0.forEach { workout ->
            val rpe = when (workout.kind) { WorkoutKind.QUALITY -> 8; WorkoutKind.LONG_RUN -> 5; else -> 4 }
            coach.saveReport(ReportInput("week0-${workout.id}", workout.id, "${workout.date}T09:00:00Z", 5.0, workout.durationSeconds, rpe))
        }
        coach = at("2026-12-14")
        coach.reviewDue()
        val increased = coach.snapshot().workouts.filter { it.id in week1.map { w -> w.id } }
        assertTrue(increased.sumOf { it.durationSeconds } <= baseline * 105 / 100)
        assertTrue(increased.sumOf { it.durationSeconds } > baseline)
        assertEquals(week1.map { it.pace }, increased.map { it.pace })
        val quality = increased.first { it.kind == WorkoutKind.QUALITY }
        assertTrue(coach.requestMove(quality.id, "2026-12-18").accepted)
        coach = at("2026-12-15")
        val easy = coach.snapshot().workouts.first { it.date == "2026-12-15" }
        coach.saveReport(ReportInput("hard-easy", easy.id, "2026-12-15T09:00:00Z", 5.0, 2100, 9, context = EffortContext.EFFORT))
        val replacement = coach.snapshot().workouts.first { it.id == quality.id }
        assertEquals(WorkoutKind.EASY, replacement.kind)
        assertEquals(quality.durationSeconds * 80 / 100, replacement.durationSeconds)
        coach = at("2026-12-20")
        coach.saveReport(ReportInput("replacement", quality.id, "2026-12-18T09:00:00Z", 4.0, replacement.durationSeconds, 4,
            discomfort = listOf(Discomfort("left knee", DiscomfortCourse.NEW))))
        val longer = coach.snapshot().workouts.first { it.date == "2026-12-20" }
        coach.saveReport(ReportInput("longer", longer.id, "2026-12-20T09:00:00Z", 7.0, longer.durationSeconds, 3))
        val measured = ReportInput("actual-goal", occurredAt = "2026-12-20T18:00:00Z", distanceKm = 10.0, elapsedSeconds = 2690, rpe = 8)
        coach.saveReport(measured)
        assertTrue(coach.canConfirmAchievement(measured.id))
        coach.confirmAchievement(measured.id)
        val performed = coach.snapshot().workouts.filter { it.status == CompletionState.COMPLETED }
        coach.saveGoal(Goal(GoalDistance.HALF_MARATHON, 7200))
        assertEquals(performed, coach.snapshot().workouts.filter { it.status == CompletionState.COMPLETED })
        assertFalse(coach.canConfirmAchievement(measured.id))
        coach = at("2026-12-21")
        coach.reviewDue()
        coach.saveReport(measured.copy(distanceKm = 9.9))
        assertNotNull(coach.snapshot().achievements.single().revokedAt)
        val future = coach.snapshot().workouts.first { LocalDate.parse(it.date) > coach.today() }
        val count = coach.snapshot().workouts.size
        coach.markSkipped(future.id)
        assertEquals(count, coach.snapshot().workouts.size)
        val reminders = coach.desiredReminders()
        assertEquals(reminders.size, reminders.map { it.workoutId }.distinct().size)
        assertTrue(reminders.none { it.workoutId == future.id })
        val expected = coach.snapshot()
        val backup = coach.exportBackup()
        val fingerprint = coach.inspectBackup(backup).fingerprint
        coach.deleteAllData(true)
        coach.importBackup(backup, fingerprint)
        val restored = expected.copy(checkIns = expected.checkIns.map { it.copy(autoPrompt = false) })
        assertEquals(restored, coach.snapshot())
        assertNull(coach.pendingCheckIn())
        assertEquals(21_097_500L, coach.snapshot().goal!!.distance.millimetres)
        assertFalse(coach.snapshot().reports.first { it.id == "replacement" }.discomfort.single().resolved)
        assertEquals(restored, at("2026-12-21").snapshot())
    }
}
