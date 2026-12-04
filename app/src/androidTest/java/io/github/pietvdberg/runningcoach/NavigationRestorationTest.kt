package io.github.pietvdberg.runningcoach

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import io.github.pietvdberg.runningcoach.fakes.FakeStateStore
import java.time.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class NavigationRestorationTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    @Test fun drawerBackDestinationAndRawLogRestoreWithoutFalseCompletion() {
        val coach = TrainingCoach(FakeStateStore(), Clock.fixed(Instant.parse("2026-12-07T08:00:00Z"), ZoneOffset.UTC))
        coach.saveGoal(Goal(GoalDistance.TEN_K, 2700))
        coach.saveProfile(RunnerProfile(mapOf(2 to 45, 4 to 45, 7 to 90), 7))
        coach.generatePlan()
        coach.saveReport(ReportInput("old", occurredAt = "2026-12-06T09:00:00Z", distanceKm = 5.0, elapsedSeconds = 1800, declaredType = RunType.LONG))
        val restoration = StateRestorationTester(compose)
        restoration.setContent { CoachScreen(coach) }
        compose.destination("Dashboard")
        compose.onNodeWithText("30 days").performScrollTo().performClick()
        compose.onNodeWithText("All run types").performScrollTo().performClick()
        compose.onNodeWithText("Long").performClick()
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("Long").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("30 days").performScrollTo().assertIsSelected()
        compose.onNodeWithContentDescription("Open menu").performClick()
        compose.runOnIdle { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.onNodeWithText("RUNNING COACH").assertIsNotDisplayed()
        compose.onNodeWithText("Your recorded performance").performScrollTo().assertIsDisplayed()
        compose.destination("Training")
        compose.onNodeWithText("Log an unscheduled run").performClick()
        compose.onNodeWithText("Actual whole-session distance (km)").performTextInput("4")
        compose.onNodeWithText("Total elapsed time (minutes or mm:ss)").performTextInput("12:")
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("Back").performScrollTo().performClick()
        assertEquals(1, coach.snapshot().reports.size)
        assertEquals("12:", coach.snapshot().runDrafts.single().elapsed)
        compose.onNodeWithText("Log an unscheduled run").performClick()
        compose.onNodeWithText("Total elapsed time (minutes or mm:ss)").performTextReplacement("24")
        compose.onNodeWithText("Save completed run").performClick()
        assertEquals(2, coach.snapshot().reports.size)
        assertEquals(1440, coach.snapshot().reports.last().elapsedSeconds)
        assertTrue(coach.snapshot().runDrafts.isEmpty())
    }
}
