package io.github.pietvdberg.runningcoach

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlanningExperienceTest {
    @get:Rule val compose = createComposeRule()

    @Test fun bundledPlanningAndVisibilityModesWorkOnAndroid() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "planning-experience-test.db"
        context.deleteDatabase(name)
        try {
            SQLiteStateStore(context, name).use { store ->
                val clock = Clock.fixed(Instant.parse("2026-12-07T08:00:00Z"), ZoneOffset.UTC)
                val coach = TrainingCoach(store, clock)
                coach.saveGoal(Goal(GoalDistance.TEN_K, 2700))
                coach.saveProfile(RunnerProfile(mapOf(2 to 30, 4 to 45, 7 to 60), 7))
                coach.generatePlan()
                compose.setContent { CoachScreen(coach) }
                compose.onAllNodesWithText("Jog easily", substring = true).assertCountEquals(0)
                compose.onNodeWithText("All").performClick()
                compose.onAllNodesWithText("Jog easily", substring = true).onFirst().performScrollTo().assertIsDisplayed()
                compose.waitForIdle()
                val file = java.io.File(context.getExternalFilesDir(null), "planning-prototype.png")
                file.outputStream().use { output ->
                    compose.onNodeWithTag("plan-content").captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, output)
                }
                compose.onNodeWithText("Day").performClick()
                compose.onAllNodesWithText("Jog easily", substring = true).assertCountEquals(0)
                assertEquals(PlanDetail.DAY, coach.snapshot().preferences.detail)
            }
        } finally {
            context.deleteDatabase(name)
        }
    }
}
