package io.github.pietvdberg.runningcoach

import androidx.compose.runtime.mutableStateOf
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
class TestEnvironmentExperienceTest {
    @get:Rule val compose = createComposeRule()

    @Test fun demoRunLoggingDateChangesAndResetStayIsolatedFromRealRunner() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val namespace = "sandbox-ui-fixture"
        val realName = "$namespace-real.db"
        context.deleteDatabase(realName); context.deleteDatabase("$namespace-test.db")
        context.getSharedPreferences("$namespace-test-clock", 0).edit().clear().commit()
        try {
            SQLiteStateStore(context, realName).use { store ->
                val real = TrainingCoach(store, Clock.fixed(Instant.parse("2026-12-07T08:00:00Z"), ZoneOffset.UTC))
                real.saveGoal(Goal(GoalDistance.HALF_MARATHON, 7200))
                val before = real.snapshot()
                val test = TestEnvironment(context, namespace)
                compose.setContent { RunnerEnvironmentHost(real, test) }
                compose.onNodeWithText("Settings and data").performScrollTo().performClick()
                compose.onNodeWithText("Open Test / Admin environment").performScrollTo().performClick()
                compose.onNodeWithText("TEST / ADMIN").assertIsDisplayed()
                compose.onNodeWithText("Simulated date (YYYY-MM-DD)").performTextReplacement("2026-12-07")
                compose.onNodeWithText("Set test date").performScrollTo().performClick()
                compose.onNodeWithText("Load demo runner").performScrollTo().performClick()
                compose.onNodeWithText("Confirm test reset").performClick()
                assertEquals(GoalDistance.TEN_K, test.coach.snapshot().goal!!.distance)
                compose.onNodeWithText("History / log run").performClick()
                compose.onNodeWithText("Log an unscheduled run").performClick()
                compose.onNodeWithText("Actual whole-session distance (km)").performScrollTo().performTextReplacement("5")
                compose.onNodeWithText("Total elapsed time (minutes or mm:ss)").performScrollTo().performTextReplacement("27:30")
                compose.onNodeWithText("Overall RPE (optional)").performScrollTo().performTextReplacement("4")
                compose.onNodeWithText("Save completed run").performScrollTo().performClick()
                assertEquals(5.0, test.coach.snapshot().reports.single().distanceKm!!, 0.0)
                assertEquals(1650, test.coach.snapshot().reports.single().elapsedSeconds)
                compose.onNodeWithText("Test tools").performClick()
                compose.onNodeWithText("Next week").performScrollTo().performClick()
                assertEquals(LocalDate.parse("2026-12-14"), test.date.value)
                compose.onNodeWithText("Exit test").performClick()
                assertEquals(before, real.snapshot())
                compose.onNodeWithText("Settings and data").performScrollTo().performClick()
                compose.onNodeWithText("Open Test / Admin environment").performScrollTo().performClick()
                assertEquals(LocalDate.parse("2026-12-14"), TestEnvironment(context, namespace).date.value)
                assertEquals(test.coach.snapshot(), TestEnvironment(context, namespace).coach.snapshot())
                compose.onNodeWithText("Open test runner").performScrollTo().performClick()
                compose.onNodeWithText("Settings and data").performClick()
                compose.onNodeWithText("TEST environment: real reminders", substring = true).assertIsDisplayed()
                compose.onAllNodesWithText("Enable run reminders").assertCountEquals(0)
                compose.onNodeWithText("Test tools").performClick()
                compose.onNodeWithText("Clear test data").performScrollTo().performClick()
                compose.onNodeWithText("Confirm test reset").performClick()
                assertNull(test.coach.snapshot().goal)
                assertEquals(before, real.snapshot())
                compose.onNodeWithText("Choose your distance").performScrollTo().assertIsDisplayed()
            }
        } finally {
            context.deleteDatabase(realName); context.deleteDatabase("$namespace-test.db")
            context.getSharedPreferences("$namespace-test-clock", 0).edit().clear().commit()
        }
    }
    @Test fun realReminderRequestLeavesTestModeAndOpensRealWorkout() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val namespace = "sandbox-routing-fixture"
        val realName = "$namespace-real.db"
        context.deleteDatabase(realName); context.deleteDatabase("$namespace-test.db")
        context.getSharedPreferences("$namespace-test-clock", 0).edit().clear().commit()
        try {
            SQLiteStateStore(context, realName).use { store ->
                val real = TrainingCoach(store, Clock.fixed(Instant.parse("2026-12-07T08:00:00Z"), ZoneOffset.UTC))
                real.saveGoal(Goal(GoalDistance.HALF_MARATHON, 7200))
                real.saveProfile(RunnerProfile(mapOf(2 to 45, 4 to 45, 7 to 90), 7))
                real.generatePlan()
                val before = real.snapshot()
                val test = TestEnvironment(context, namespace)
                val requested = mutableStateOf<String?>(null)
                compose.setContent { RunnerEnvironmentHost(real, test, requestedWorkoutId = requested.value, onRequestConsumed = { requested.value = null }) }
                compose.onNodeWithText("Settings and data").performClick()
                compose.onNodeWithText("Open Test / Admin environment").performScrollTo().performClick()
                compose.onNodeWithText("TEST / ADMIN").assertIsDisplayed()
                compose.runOnIdle { requested.value = before.workouts.first().id }
                compose.onAllNodesWithText("TEST / ADMIN").assertCountEquals(0)
                compose.onNodeWithText("Back to plan").assertIsDisplayed()
                assertEquals(before, real.snapshot())
                assertNull(test.coach.snapshot().goal)
            }
        } finally {
            context.deleteDatabase(realName); context.deleteDatabase("$namespace-test.db")
            context.getSharedPreferences("$namespace-test-clock", 0).edit().clear().commit()
        }
    }

}
