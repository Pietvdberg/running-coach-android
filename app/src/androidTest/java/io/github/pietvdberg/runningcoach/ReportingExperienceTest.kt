package io.github.pietvdberg.runningcoach

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReportingExperienceTest {
    @get:Rule val compose = createComposeRule()

    @Test fun manualReportValidationConfirmationAndCorrectionWorkOnAndroid() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "reporting-experience-test.db"
        context.deleteDatabase(name)
        try {
            SQLiteStateStore(context, name).use { store ->
                val coach = TrainingCoach(store, Clock.fixed(Instant.parse("2026-12-07T08:00:00Z"), ZoneOffset.UTC))
                coach.saveGoal(Goal(GoalDistance.TEN_K, 2700))
                coach.saveProfile(RunnerProfile(mapOf(2 to 30, 4 to 45, 7 to 60), 7))
                coach.generatePlan()
                compose.setContent { CoachScreen(coach) }
                compose.destination("Run history")
                compose.onNodeWithText("Log an unscheduled run").performClick()
                compose.onNodeWithText("Actual whole-session distance (km)").performScrollTo().performTextInput("0")
                compose.onNodeWithText("Save completed run").performClick()
                compose.onNodeWithText("Distance must be positive or unknown.").performScrollTo().assertIsDisplayed()
                assertTrue(coach.snapshot().reports.isEmpty())
                compose.onNodeWithText("Actual whole-session distance (km)").performScrollTo().performTextReplacement("10")
                compose.onNodeWithText("Total elapsed time (minutes or mm:ss)").performScrollTo().performTextInput("44:50")
                compose.onNodeWithText("Save completed run").performClick()
                compose.destination("Run history")
                compose.onNodeWithText("Confirm goal achievement").performScrollTo().performClick()
                compose.onNodeWithText("I confirm").performClick()
                compose.onNodeWithText("Goal achievement confirmed by you.").performScrollTo().assertIsDisplayed()
                compose.onNodeWithText("Edit report / follow-up").performScrollTo().performClick()
                compose.onNodeWithText("Actual whole-session distance (km)").performScrollTo().performTextReplacement("9")
                compose.onNodeWithText("Save report changes").performClick()
                compose.destination("Run history")
                compose.onNodeWithText("An earlier achievement confirmation lost", substring = true).performScrollTo().assertIsDisplayed()
                assertNotNull(coach.snapshot().achievements.single().revokedAt)
                assertEquals(1, coach.snapshot().reportHistory.size)
            }
        } finally { context.deleteDatabase(name) }
    }
    @Test fun affectedAreasRemainTogetherAfterDraftRestoration() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "reporting-draft-test.db"
        context.deleteDatabase(name)
        try {
            SQLiteStateStore(context, name).use { store ->
                val coach = TrainingCoach(store, Clock.fixed(Instant.parse("2026-12-07T08:00:00Z"), ZoneOffset.UTC))
                val restoration = StateRestorationTester(compose)
                restoration.setContent { ReportScreen(coach, null, null, {}, {}) }
                compose.onNodeWithText("Add pain / discomfort").performScrollTo().performClick()
                compose.onNodeWithText("Affected area 1").performScrollTo().performTextInput("left knee")
                compose.onNodeWithText("Sharp pain").performScrollTo().performClick()
                compose.onNodeWithText("Add pain / discomfort").performScrollTo().performClick()
                compose.onNodeWithText("Affected area 2").performScrollTo().performTextInput("right shoulder")
                restoration.emulateSavedInstanceStateRestore()
                compose.onNodeWithText("Save completed run").performClick()
                compose.runOnIdle {
                    val flags = coach.snapshot().reports.single().discomfort
                    assertEquals(listOf("left knee", "right shoulder"), flags.map { it.area })
                    assertTrue(flags[0].sharp)
                    assertFalse(flags[1].sharp)
                }
            }
        } finally { context.deleteDatabase(name) }
    }

}
