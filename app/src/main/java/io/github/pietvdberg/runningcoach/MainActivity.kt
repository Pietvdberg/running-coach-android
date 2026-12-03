package io.github.pietvdberg.runningcoach

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

class MainActivity : ComponentActivity() {
    private lateinit var store: SQLiteStateStore
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = SQLiteStateStore(this)
        val coach = TrainingCoach(store)
        setContent {
            CoachScreen(coach)
        }
    }

    override fun onDestroy() {
        store.close()
        super.onDestroy()
    }
}
