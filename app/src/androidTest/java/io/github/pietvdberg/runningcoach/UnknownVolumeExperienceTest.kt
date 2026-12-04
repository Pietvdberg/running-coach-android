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
class UnknownVolumeExperienceTest {
    @get:Rule val compose = createComposeRule()
    @Test fun knownPerformanceWithBlankWeeklyVolumeCreatesWalkRunThroughOnboarding() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "unknown-volume-ui-test.db"; context.deleteDatabase(name)
        try {
            SQLiteStateStore(context, name).use { store ->
                val coach = TrainingCoach(store, Clock.fixed(Instant.parse("2026-12-07T08:00:00Z"), ZoneOffset.UTC))
                coach.saveGoal(Goal(GoalDistance.TEN_K, 2700))
                compose.setContent { CoachScreen(coach) }
                compose.onNodeWithText("5 km finishing time").performScrollTo().performTextReplacement("25:00")
                compose.onNodeWithText("Next: days and limits").performScrollTo().performClick()
                compose.onNodeWithText("Preview training block").performScrollTo().performClick()
                assertNull(coach.snapshot().block)
                compose.onNodeWithText("Create my training block").performScrollTo().performClick()
                compose.trainingDetail("All known trainings")
                compose.onAllNodesWithText("Walk / run introduction").onFirst().performScrollTo().assertIsDisplayed()
                assertNull(coach.snapshot().profile!!.weeklyKm)
                assertEquals(1500, coach.snapshot().profile!!.performances.single().elapsedSeconds)
                assertTrue(coach.snapshot().workouts.all { it.kind == WorkoutKind.WALK_RUN })
            }
        } finally { context.deleteDatabase(name) }
    }
}
