package io.github.pietvdberg.runningcoach

import androidx.compose.runtime.mutableIntStateOf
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
class AdaptiveExperienceTest {
    @get:Rule val compose = createComposeRule()

    @Test fun revisedWorkoutInstructionsAndReportCorrectionRenderOnAndroid() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "adaptive-experience-test.db"
        context.deleteDatabase(name)
        try {
            SQLiteStateStore(context, name).use { store ->
                val monday = Clock.fixed(Instant.parse("2026-12-07T08:00:00Z"), ZoneOffset.UTC)
                val initial = TrainingCoach(store, monday)
                initial.saveGoal(Goal(GoalDistance.TEN_K, 2700))
                initial.saveProfile(RunnerProfile(mapOf(2 to 45, 4 to 45, 7 to 90), 7, 20.0, listOf(Performance(5000, 1500))))
                initial.generatePlan()
                val prescribed = initial.snapshot().workouts[1]
                val coach = TrainingCoach(store, Clock.offset(monday, Duration.ofDays(2)))
                val report = ReportInput("synthetic-hard-run", initial.snapshot().workouts.first().id, "2026-12-08T09:00:00Z", 5.0, 2100, 9, context = EffortContext.EFFORT)
                coach.saveReport(report)
                val refresh = mutableIntStateOf(0)
                compose.setContent { CoachScreen(coach, refresh.intValue) }
                compose.onNodeWithText("Week").performClick()
                compose.onNodeWithText("Easy replacement").performScrollTo().assertIsDisplayed()
                compose.onAllNodesWithText(prescribed.title).assertCountEquals(0)
                assertEquals(prescribed.durationSeconds * 80 / 100, coach.snapshot().workouts.first { it.id == prescribed.id }.durationSeconds)
                compose.runOnIdle { coach.saveReport(report.copy(rpe = 4)); refresh.intValue++ }
                compose.onNodeWithText(prescribed.title).performScrollTo().assertIsDisplayed()
                compose.onAllNodesWithText("Easy replacement").assertCountEquals(0)
                assertEquals(prescribed.segments, coach.snapshot().workouts.first { it.id == prescribed.id }.segments)
            }
        } finally { context.deleteDatabase(name) }
    }
}
