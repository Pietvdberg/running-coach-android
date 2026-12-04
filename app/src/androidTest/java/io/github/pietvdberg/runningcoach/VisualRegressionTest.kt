package io.github.pietvdberg.runningcoach

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.dropbox.dropshots.Dropshots
import io.github.pietvdberg.runningcoach.fakes.FakeStateStore
import java.io.File
import java.time.*
import org.junit.Rule
import org.junit.Test

/** Golden comparisons only. Behavior and lifecycle assertions live in the experience tests. */
@OptIn(ExperimentalTestApi::class)
class VisualRegressionTest {
    @get:Rule(order = 0) val compose = createComposeRule()
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    @get:Rule(order = 1) val dropshots = Dropshots(
        recordScreenshots = InstrumentationRegistry.getArguments().getString("recordScreenshots") == "true",
        rootScreenshotDirectory = File(context.getExternalFilesDir(null), "dropshots")
    )
    private enum class Scene {
        TRAINING, REST, SUSPENDED, DASHBOARD, EMPTY_DASHBOARD, HISTORY, PREFERENCES, GOAL, PROFILE,
        SETTINGS, LOG, WORKOUT, SETUP, LEVEL, DAYS, PREVIEW, EFFORT_COMPONENT, WORKOUT_COMPONENT
    }
    private data class Frame(val scene: Scene, val width: Int, val height: Int, val theme: ThemeMode = ThemeMode.LIGHT, val font: Float = 1f)
    private var frame by mutableStateOf<Frame?>(null)
    private var coach by mutableStateOf<TrainingCoach?>(null)

    @Test fun screensMatchSizeThemeAndFontReferences() {
        require(!(dropshots.recordScreenshots && InstrumentationRegistry.getArguments().getString("visualNegativeControl") == "true")) { "Negative control must never record references." }
        compose.setContent {
            val current = frame
            val runner = coach
            if (current != null && runner != null) key(current) {
                DeviceConfigurationOverride(
                    DeviceConfigurationOverride.ForcedSize(DpSize(current.width.dp, current.height.dp)) then
                        DeviceConfigurationOverride.FontScale(current.font) then
                        DeviceConfigurationOverride.DarkMode(current.theme == ThemeMode.DARK)
                ) {
                    Box(Modifier.size(current.width.dp, current.height.dp).testTag("golden")) {
                        CoachTheme(current.theme) {
                            when (current.scene) {
                                Scene.EFFORT_COMPONENT -> Surface(Modifier.fillMaxSize()) {
                                    FlowRow(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        for (rpe in 1..10) RpeLabel(rpe)
                                        RpeLabel(null)
                                    }
                                }
                                Scene.WORKOUT_COMPONENT -> Surface(Modifier.fillMaxSize()) {
                                    Column(Modifier.padding(16.dp)) { WorkoutCard(runner.snapshot().workouts.first(), runner.today()) }
                                }
                                else -> CoachScreen(runner, requestedWorkoutId = if (current.scene == Scene.WORKOUT) runner.snapshot().workouts.first().id else null)
                            }
                        }
                    }
                }
            }
        }
        val scenes = Scene.entries.filterNot { it in listOf(Scene.EFFORT_COMPONENT, Scene.WORKOUT_COMPONENT) }
        for (scene in scenes) {
            for (width in listOf(400, 610, 900)) for (height in listOf(400, 500, 1000)) capture(Frame(scene, width, height))
            capture(Frame(scene, 400, 500, ThemeMode.DARK))
            capture(Frame(scene, 400, 500, ThemeMode.LIGHT, 1.5f))
            capture(Frame(scene, 400, 500, ThemeMode.DARK, 1.5f))
        }
        for (scene in listOf(Scene.EFFORT_COMPONENT, Scene.WORKOUT_COMPONENT)) {
            for (theme in listOf(ThemeMode.LIGHT, ThemeMode.DARK)) for (font in listOf(1f, 1.5f)) capture(Frame(scene, 400, 500, theme, font))
        }
    }

    private fun capture(next: Frame) {
        val runner = fixture(next)
        compose.runOnIdle { coach = runner; frame = next }
        compose.waitForIdle()
        when (next.scene) {
            Scene.DASHBOARD, Scene.EMPTY_DASHBOARD -> navigate("Dashboard")
            Scene.HISTORY -> navigate("Run history")
            Scene.PREFERENCES -> navigate("Goal & training")
            Scene.GOAL -> { navigate("Goal & training"); click("Edit goal") }
            Scene.PROFILE -> { navigate("Goal & training"); click("Training preferences") }
            Scene.SETTINGS -> navigate("Settings")
            Scene.LOG -> click("Log an unscheduled run")
            Scene.DAYS -> compose.onNodeWithText("Back").performScrollTo().performSemanticsAction(SemanticsActions.OnClick) { it() }
            else -> Unit
        }
        compose.waitForIdle()
        val name = "${next.scene.name.lowercase()}_${next.width}x${next.height}_${next.theme.name.lowercase()}_f${(next.font * 100).toInt()}"
        // Opt-in negative-control proves comparisons reject a real UI change without editing a baseline.
        if (InstrumentationRegistry.getArguments().getString("visualNegativeControl") == "true") {
            compose.runOnIdle { runner.saveGoal(Goal(GoalDistance.FIVE_K, 1500)) }
        }
        dropshots.assertSnapshot(compose.onNodeWithTag("golden").captureToImage().asAndroidBitmap(), name, "screens")
        println("Visual reference: $name")
    }

    // Visuals capture idle state; touch/ripple interaction is exercised by behavior tests.
    private fun click(label: String) = compose.onNodeWithText(label).performSemanticsAction(SemanticsActions.OnClick) { it() }
    private fun navigate(label: String) {
        compose.onNodeWithContentDescription("Open menu").performSemanticsAction(SemanticsActions.OnClick) { it() }
        click(label)
        compose.waitForIdle()
    }

    private fun fixture(frame: Frame): TrainingCoach {
        val monday = Instant.parse("2026-12-07T08:00:00Z")
        val rest = frame.scene in listOf(Scene.REST, Scene.LOG, Scene.SETUP, Scene.LEVEL, Scene.DAYS, Scene.PREVIEW)
        val displayed = if (frame.scene == Scene.SUSPENDED) monday.plus(Duration.ofDays(3)) else if (rest) monday else monday.plus(Duration.ofDays(1))
        val store = FakeStateStore()
        val setup = TrainingCoach(store, Clock.fixed(monday, ZoneOffset.UTC))
        setup.setAppearance(frame.theme)
        if (frame.scene != Scene.SETUP) {
            setup.saveGoal(Goal(GoalDistance.TEN_K, 2700))
            if (frame.scene != Scene.LEVEL) {
                setup.saveProfile(RunnerProfile(mapOf(2 to 45, 4 to 45, 7 to 90), 7, 20.0, listOf(Performance(5000, 1500))))
                if (frame.scene !in listOf(Scene.DAYS, Scene.PREVIEW)) setup.generatePlan()
            }
        }
        val runner = TrainingCoach(store, Clock.fixed(displayed, ZoneOffset.UTC))
        if (frame.scene in listOf(Scene.DASHBOARD, Scene.HISTORY)) {
            runner.saveReport(ReportInput("measured", occurredAt = "2026-12-07T09:00:00Z", distanceKm = 5.0, elapsedSeconds = 1500, rpe = 4, declaredType = RunType.FARTLEK))
            runner.saveReport(ReportInput("unrated", occurredAt = "2026-12-06T09:00:00Z", distanceKm = 10.0, elapsedSeconds = 3600, declaredType = RunType.LONG))
        }
        if (frame.scene == Scene.SUSPENDED) {
            runner.saveReport(ReportInput("pain", occurredAt = "2026-12-09T09:00:00Z", discomfort = listOf(Discomfort("left knee", DiscomfortCourse.NEW, sharp = true))))
            require(runner.snapshot().workouts.any { it.date == runner.today().toString() && it.suspended }) { "Suspended fixture must show today's suspended prescription." }
        }
        if (frame.scene == Scene.TRAINING) require(runner.snapshot().workouts.any { it.date == runner.today().toString() }) { "Training fixture needs today's workout." }
        return runner
    }
}
