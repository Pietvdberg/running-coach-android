package io.github.pietvdberg.runningcoach

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.time.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WeekAndDiscomfortExperienceTest {
    @get:Rule val compose = createComposeRule()

    private fun seed(store: StateStore, start: String): TrainingCoach = TrainingCoach(store,
        Clock.fixed(Instant.parse("${start}T08:00:00Z"), ZoneOffset.UTC)).also {
        it.saveGoal(Goal(GoalDistance.TEN_K, 2700))
        it.saveProfile(RunnerProfile(mapOf(2 to 45, 4 to 45, 7 to 90), 7, 20.0, listOf(Performance(5000, 1500))))
        it.generatePlan()
    }

    @Test fun weekShowsNextSevenDaysAcrossYearBoundary() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "rolling-week-ui-test.db"; context.deleteDatabase(name)
        try {
            SQLiteStateStore(context, name).use { store ->
                seed(store, "2026-12-21")
                val coach = TrainingCoach(store, Clock.fixed(Instant.parse("2026-12-27T08:00:00Z"), ZoneOffset.UTC))
                compose.setContent { CoachScreen(coach) }
                compose.trainingDetail("Next 7 days")
                val list = compose.onNode(hasScrollToIndexAction())
                list.performScrollToNode(hasText("Tue 29 Dec 2026", substring = false))
                compose.onNodeWithText("Tue 29 Dec 2026").assertIsDisplayed()
                list.performScrollToNode(hasText("Thu 31 Dec 2026", substring = false))
                compose.onNodeWithText("Thu 31 Dec 2026").assertIsDisplayed()
                list.performScrollToNode(hasText("Sun 3 Jan 2027 · Training day", substring = false))
                compose.onNodeWithText("Sun 3 Jan 2027 · Training day").assertIsDisplayed()
                list.performScrollToNode(hasText("Next 7 days", substring = true))
                compose.onNodeWithText("Next 7 days", substring = true).assertIsDisplayed()
                assertEquals(PlanDetail.WEEK, TrainingCoach(store).snapshot().preferences.detail)
            }
        } finally { context.deleteDatabase(name) }
    }

    @Test fun painAlertHasConfirmedResolutionPreservesReportAndRemovesSuspension() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "pain-resolution-ui-test.db"; context.deleteDatabase(name)
        try {
            SQLiteStateStore(context, name).use { store ->
                seed(store, "2026-12-07")
                val coach = TrainingCoach(store, Clock.fixed(Instant.parse("2026-12-09T08:00:00Z"), ZoneOffset.UTC))
                coach.saveReport(ReportInput("pain-report", occurredAt = "2026-12-08T09:00:00Z", distanceKm = 5.0,
                    elapsedSeconds = 1800, rpe = 4, discomfort = listOf(Discomfort("left knee", DiscomfortCourse.NEW, sharp = true))))
                val before = coach.snapshot()
                assertTrue(before.workouts.any { it.suspended })
                compose.setContent { CoachScreen(coach) }
                val list = compose.onNode(hasScrollToIndexAction())
                list.performScrollToNode(hasText("Review / Resolve"))
                compose.onNodeWithText("Review / Resolve").performClick()
                compose.onNodeWithText("Resolve left knee").performClick()
                compose.onNodeWithText("Cancel").performClick()
                assertEquals(before, coach.snapshot())
                compose.onNodeWithText("Resolve left knee").performClick()
                compose.onNodeWithText("Confirm resolved").performClick()
                compose.onNodeWithText("Done").performClick()
                compose.onAllNodesWithText("Discomfort follow-up", substring = true).assertCountEquals(0)
                compose.onAllNodesWithText("Resolve left knee").assertCountEquals(0)
                assertTrue(coach.snapshot().reports.single().discomfort.single().resolved)
                assertEquals(5.0, coach.snapshot().reports.single().distanceKm!!, 0.0)
                assertEquals(1, coach.snapshot().reportHistory.size)
                assertFalse(coach.snapshot().workouts.any { it.suspended })
                assertTrue(TrainingCoach(store).snapshot().reports.single().discomfort.single().resolved)
            }
        } finally { context.deleteDatabase(name) }
    }
}
