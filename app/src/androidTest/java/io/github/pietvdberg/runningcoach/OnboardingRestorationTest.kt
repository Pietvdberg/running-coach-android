package io.github.pietvdberg.runningcoach

import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OnboardingRestorationTest {
    @get:Rule val compose = createComposeRule()

    @Test fun preferenceDraftSurvivesSavedStateRecreationBeforeSaving() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "draft-restoration-test.db"
        context.deleteDatabase(name)
        try {
            SQLiteStateStore(context, name).use { store ->
                val coach = TrainingCoach(store)
                coach.saveGoal(Goal(GoalDistance.TEN_K, 2700))
                val restoration = StateRestorationTester(compose)
                restoration.setContent { CoachScreen(coach) }
                compose.onNodeWithText("5 km finishing time").performScrollTo().performTextReplacement("25:00")

                restoration.emulateSavedInstanceStateRestore()

                compose.onNodeWithText("Next: days and limits").performScrollTo().performClick()
                compose.onNodeWithText("Thu max minutes").performScrollTo().performTextReplacement("37")
                restoration.emulateSavedInstanceStateRestore()
                compose.onNodeWithText("Preview training block").performScrollTo().performClick()
                compose.waitForIdle()
                val profile = coach.snapshot().profile!!
                assertEquals(37, profile.availableMinutes[4])
                assertEquals(1500, profile.performances.single().elapsedSeconds)
            }
        } finally {
            context.deleteDatabase(name)
        }
    }
}
