package io.github.pietvdberg.runningcoach

import android.os.Bundle
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.collectAsState

class MainActivity : ComponentActivity() {
    private var resumeGeneration by mutableIntStateOf(0)
    private var requestedWorkout by mutableStateOf<String?>(null)
    private var requestGeneration by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        consumeWorkoutIntent(intent)
        val app = application as CoachApplication
        setContent {
            val calendarEvent by app.calendarEvents.collectAsState()
            RunnerEnvironmentHost(app.coach, app.testEnvironment, resumeGeneration + calendarEvent, requestedWorkout, requestGeneration) { requestedWorkout = null }
        }
    }
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        consumeWorkoutIntent(intent)
    }
    private fun consumeWorkoutIntent(intent: Intent?) {
        intent?.getStringExtra(WorkoutReminderScheduler.EXTRA_WORKOUT)?.let {
            requestedWorkout = it
            requestGeneration++
            intent.removeExtra(WorkoutReminderScheduler.EXTRA_WORKOUT)
        }
    }
    override fun onResume() { super.onResume(); resumeGeneration++ }
}
