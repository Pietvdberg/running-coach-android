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
class PreferencesNavigationTest {
    @get:Rule val compose = createComposeRule()

    @Test fun preferencesHaveVisibleBackAndStartingLevelAndCancelPreservesSavedState() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "preferences-navigation-test.db"
        context.deleteDatabase(name)
        try {
            SQLiteStateStore(context, name).use { store ->
                val coach = TrainingCoach(store, Clock.fixed(Instant.parse("2026-12-07T08:00:00Z"), ZoneOffset.UTC))
                coach.saveGoal(Goal(GoalDistance.TEN_K, 2700))
                coach.saveProfile(RunnerProfile(mapOf(2 to 45, 4 to 45, 7 to 90), 7))
                coach.generatePlan()
                val before = coach.snapshot()
                compose.setContent { CoachScreen(coach) }
                compose.destination("Goal & training")
                compose.onNodeWithText("Training preferences").performClick()
                compose.onNodeWithText("Back").assertIsDisplayed()
                compose.onNodeWithText("Starting level").assertIsDisplayed()
                compose.onNodeWithText("5 km finishing time").performScrollTo().performTextReplacement("25:00")
                compose.onNodeWithText("Back").performScrollTo().performClick()
                assertEquals(before, coach.snapshot())
                compose.onNodeWithText("Training preferences").performClick()
                compose.onNodeWithText("5 km finishing time").performScrollTo().performTextReplacement("25:00")
                compose.onNodeWithText("Save training preferences").performScrollTo().performClick()
                assertEquals(1500, coach.snapshot().profile!!.performances.single().elapsedSeconds)
                compose.onNodeWithText("Training preferences").assertIsDisplayed()
            }
        } finally { context.deleteDatabase(name) }
    }
    @Test fun firstSetupCanReturnToGoalAndReopenPreferences() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "first-preferences-navigation-test.db"
        context.deleteDatabase(name)
        try {
            SQLiteStateStore(context, name).use { store ->
                val coach = TrainingCoach(store)
                coach.saveGoal(Goal(GoalDistance.TEN_K, 2700))
                compose.setContent { CoachScreen(coach) }
                compose.onNodeWithText("Back").assertIsDisplayed().performClick()
                compose.onNodeWithText("Choose your distance").assertIsDisplayed()
                compose.onNodeWithText("Next: starting level").performScrollTo().performClick()
                compose.onNodeWithText("Starting level").assertIsDisplayed()
                assertNull(coach.snapshot().profile)
            }
        } finally { context.deleteDatabase(name) }
    }

}
