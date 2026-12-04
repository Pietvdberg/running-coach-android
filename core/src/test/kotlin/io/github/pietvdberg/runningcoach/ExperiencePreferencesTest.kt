package io.github.pietvdberg.runningcoach

import java.nio.file.Files
import java.time.*
import org.junit.Assert.*
import org.junit.Test

class ExperiencePreferencesTest {
    @Test fun `appearance display and dashboard choices persist without changing prescriptions and preview is noncommitting`() {
        val file = FileStateStore(Files.createTempDirectory("ux-preferences").resolve("state.json"))
        val clock = Clock.fixed(Instant.parse("2026-12-07T12:00:00Z"), ZoneOffset.UTC)
        val coach = TrainingCoach(file, clock)
        coach.saveGoal(Goal(GoalDistance.TEN_K, 2700))
        coach.saveProfile(RunnerProfile(mapOf(2 to 45, 4 to 45, 7 to 90), 7))
        val configured = coach.snapshot()
        assertEquals(24, coach.previewPlan().workouts.size)
        assertEquals(configured, coach.snapshot())
        coach.generatePlan()
        val workouts = coach.snapshot().workouts
        coach.setAppearance(ThemeMode.DARK); coach.setDashboardPeriod(30); coach.savePlanDetail(PlanDetail.WEEK)
        val restored = TrainingCoach(file, clock)
        assertEquals(ThemeMode.DARK, restored.snapshot().preferences.theme)
        assertEquals(30, restored.snapshot().preferences.dashboardDays)
        assertEquals(PlanDetail.WEEK, restored.snapshot().preferences.detail)
        assertEquals(workouts, restored.snapshot().workouts)
        assertThrows(IllegalArgumentException::class.java) { coach.setDashboardPeriod(0) }
    }
}
