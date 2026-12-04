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
class ReschedulingExperienceTest {
    @get:Rule val compose = createComposeRule()
    @Test fun conflictingMoveOffersAndAcceptsAnAvailableAlternative() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "rescheduling-experience-test.db"
        context.deleteDatabase(name)
        try {
            SQLiteStateStore(context, name).use { store ->
                val coach = TrainingCoach(store, Clock.fixed(Instant.parse("2026-12-07T08:00:00Z"), ZoneOffset.UTC))
                coach.saveGoal(Goal(GoalDistance.TEN_K, 2700))
                coach.saveProfile(RunnerProfile(mapOf(2 to 45, 4 to 45, 5 to 45, 7 to 90), 7, 20.0, listOf(Performance(5000, 1500))))
                coach.generatePlan()
                val workout = coach.snapshot().workouts[1]
                compose.setContent { CoachScreen(coach) }
                compose.onNodeWithText("Week").performClick()
                compose.onNodeWithTag("move-${workout.id}").performScrollTo().performClick()
                compose.onNodeWithText("Requested date (YYYY-MM-DD)").performTextReplacement("2026-12-09")
                compose.onNodeWithText("Check and move").performClick()
                compose.onNodeWithText("That weekday is unavailable", substring = true).assertIsDisplayed()
                compose.onNodeWithText("Use 2026-12-11").performClick()
                compose.onNodeWithText("Fri 11 Dec 2026").performScrollTo().assertIsDisplayed()
                assertEquals("2026-12-11", coach.snapshot().workouts.first { it.id == workout.id }.date)
                assertEquals(workout.segments, coach.snapshot().workouts.first { it.id == workout.id }.segments)
            }
        } finally { context.deleteDatabase(name) }
    }
}
