package io.github.pietvdberg.runningcoach

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LocalWorkflowTest {
    @Test fun goalSurvivesClosingAndReopeningAndroidStorage() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "workflow-test.db"
        context.deleteDatabase(name)
        try {
            SQLiteStateStore(context, name).use { store ->
                TrainingCoach(store).saveGoal(Goal(GoalDistance.HALF_MARATHON, 7200))
            }
            SQLiteStateStore(context, name).use { store ->
                val goal = TrainingCoach(store).snapshot().goal!!
                assertEquals(21_097_500L, goal.distance.millimetres)
                assertEquals(7200, goal.targetSeconds)
            }
        } finally {
            context.deleteDatabase(name)
        }
    }
}
