package io.github.pietvdberg.runningcoach

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.Lifecycle
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.time.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class UxExperienceTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val clock = Clock.fixed(Instant.parse("2026-12-07T12:00:00Z"), ZoneOffset.UTC)
    private fun seed(coach: TrainingCoach) {
        coach.saveGoal(Goal(GoalDistance.TEN_K, 2700))
        coach.saveProfile(RunnerProfile(mapOf(2 to 45, 4 to 45, 7 to 90), 7, 20.0, listOf(Performance(5000, 1500))))
        coach.generatePlan()
    }
    private fun fixture(name: String, run: (TrainingCoach) -> Unit) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        context.deleteDatabase(name)
        try { SQLiteStateStore(context, name).use { run(TrainingCoach(it, clock)) } }
        finally { context.deleteDatabase(name) }
    }
    @Test fun backgroundKeepsDraftAndIntentionalBackRecordsOnceWithUnknownEffort() = fixture("ux-exit-test.db") { coach ->
        seed(coach)
        compose.setContent { CoachScreen(coach) }
        compose.onNodeWithText("Log an unscheduled run").performClick()
        compose.onNodeWithText("Back").performScrollTo().performClick()
        assertTrue(coach.snapshot().reports.isEmpty())
        assertTrue(coach.snapshot().runDrafts.isEmpty())
        compose.onNodeWithText("Log an unscheduled run").performClick()
        compose.onNodeWithText("Not rated").assertExists()
        compose.onNodeWithText("Actual whole-session distance (km)").performTextInput("5")
        compose.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
        assertTrue(coach.snapshot().reports.isEmpty())
        assertEquals("5", coach.snapshot().runDrafts.single().distance)
        compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        compose.onNodeWithText("Back").performScrollTo().performClick()
        assertEquals(1, coach.snapshot().reports.size)
        assertNull(coach.snapshot().reports.single().rpe)
        assertNull(coach.snapshot().reports.single().elapsedSeconds)
        compose.onNodeWithText("Run saved.").assertIsDisplayed()
        compose.onAllNodesWithText("Edit log").onFirst().performClick()
        compose.onNode(SemanticsMatcher.keyIsDefined(androidx.compose.ui.semantics.SemanticsProperties.ProgressBarRangeInfo)).performScrollTo().performSemanticsAction(SemanticsActions.SetProgress) { it(4f) }
        compose.onNodeWithText("Clear effort rating").performScrollTo().performClick()
        compose.onNodeWithText("Save report changes").performClick()
        assertEquals(1, coach.snapshot().reports.size)
        assertTrue(coach.snapshot().runDrafts.isEmpty())
        compose.onNodeWithText("Log an unscheduled run").performClick()
        compose.onNodeWithText("Actual whole-session distance (km)").performTextInput("3")
        compose.onNodeWithText("Discard").performClick()
        compose.onNodeWithText("Keep editing").performClick()
        compose.onNodeWithText("Discard").performClick()
        compose.onNodeWithText("Discard draft").performClick()
        compose.waitForIdle()
        assertEquals(1, coach.snapshot().reports.size)
        assertTrue(coach.snapshot().runDrafts.isEmpty())
    }
    @Test fun dashboardUsesActualsAndExposesUnratedPointDetailsAndThemesAtLargeText() = fixture("ux-dashboard-test.db") { coach ->
        seed(coach)
        coach.saveReport(ReportInput("long", occurredAt = "2026-12-06T10:00:00Z", distanceKm = 10.0, elapsedSeconds = 3600, declaredType = RunType.LONG))
        coach.saveReport(ReportInput("fartlek", occurredAt = "2026-12-07T10:00:00Z", distanceKm = 5.0, elapsedSeconds = 1500, rpe = 4, declaredType = RunType.FARTLEK))
        compose.setContent {
            val density = LocalDensity.current
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                Box(Modifier.width(360.dp).fillMaxHeight().testTag("phone-preview")) {
                    CompositionLocalProvider(LocalDensity provides Density(density.density, 1.6f)) { CoachScreen(coach) }
                }
            }
        }
        compose.destination("Settings")
        compose.onNodeWithText("Dark").performScrollTo().performClick()
        assertEquals(ThemeMode.DARK, coach.snapshot().preferences.theme)
        compose.destination("Dashboard")
        compose.onNodeWithText("4:30 / km").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("15.0 km").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("View plotted runs (2)").performScrollTo().performClick()
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("2026-12-06 · Long"))
        compose.onNodeWithText("2026-12-06 · Long").assertIsDisplayed().performClick()
        compose.onNodeWithText("Whole-session average pace: 6:00 / km").assertIsDisplayed()
        compose.onNodeWithText("Close").performClick()
        compose.onNodeWithText("All run types").performScrollTo().performClick()
        compose.onNodeWithText("Fartlek").performClick()
        compose.onNodeWithText("5.0 km").performScrollTo().assertIsDisplayed()
        screenshot("ux-dashboard-dark-large.png")
        compose.destination("Settings")
        compose.onNodeWithText("Light").performScrollTo().performClick()
        compose.destination("Training")
        compose.onNodeWithText("Log an unscheduled run").assertIsDisplayed()
        screenshot("ux-training-light-large.png")
    }
    @Test fun newRunPopupCanBeDeferredAndGroupedResolutionPreservesOtherArea() = fixture("ux-checkin-test.db") { coach ->
        seed(coach)
        coach.saveReport(ReportInput("old", occurredAt = "2026-12-06T10:00:00Z", discomfort = listOf(Discomfort("left knee", DiscomfortCourse.NEW), Discomfort("right calf", DiscomfortCourse.NEW))))
        compose.setContent { CoachScreen(coach) }
        compose.onNodeWithText("Log an unscheduled run").performClick()
        compose.onNodeWithText("Actual whole-session distance (km)").performTextInput("5")
        screenshot("ux-checkin-log-before-save.png")
        compose.onNodeWithText("Record your run").assertExists()
        compose.onNodeWithText("Save completed run").performClick()
        compose.onNodeWithText("Is left knee still present?").assertIsDisplayed()
        compose.onNodeWithText("Still present").performClick()
        assertEquals(2, coach.snapshot().reports.size)
        assertEquals(2, coach.snapshot().reports.first().discomfort.size)
        assertTrue(coach.snapshot().reports.last().discomfort.isEmpty())
        compose.onNodeWithText("Is right calf still present?").assertIsDisplayed()
        compose.onNodeWithText("Later").performClick()
        compose.onNodeWithText("Review / Resolve").performScrollTo().performClick()
        compose.onNodeWithText("Resolve left knee").performClick()
        compose.onNodeWithText("Confirm resolved").performClick()
        assertTrue(coach.snapshot().reports.first().discomfort.first().resolved)
        assertFalse(coach.snapshot().reports.first().discomfort.last().resolved)
        compose.onNodeWithText("Done").performClick()
        assertNull(coach.pendingCheckIn())
    }
    private fun screenshot(name: String) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        java.io.File(context.getExternalFilesDir(null), name).outputStream().use {
            val phone = compose.onAllNodesWithTag("phone-preview").fetchSemanticsNodes().isNotEmpty()
            (if (phone) compose.onNodeWithTag("phone-preview") else compose.onRoot()).captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }
}
