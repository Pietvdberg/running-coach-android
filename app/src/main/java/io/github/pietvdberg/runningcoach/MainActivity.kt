package io.github.pietvdberg.runningcoach

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableIntStateOf

class MainActivity : ComponentActivity() {
    private lateinit var store: SQLiteStateStore
    private var resumeGeneration by mutableIntStateOf(0)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = SQLiteStateStore(this)
        val coach = TrainingCoach(store)
        setContent {
            CoachScreen(coach, resumeGeneration)
        }
    }

    override fun onResume() {
        super.onResume()
        resumeGeneration++
    }

    override fun onDestroy() {
        store.close()
        super.onDestroy()
    }
}
