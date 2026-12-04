package io.github.pietvdberg.runningcoach

import android.content.*

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as CoachApplication
        app.handlePlatformEvent()
        if (intent.action == WorkoutReminderScheduler.ACTION_WORKOUT) {
            val id = intent.getStringExtra(WorkoutReminderScheduler.EXTRA_WORKOUT) ?: return
            val date = intent.getStringExtra(WorkoutReminderScheduler.EXTRA_DATE) ?: return
            val time = intent.getStringExtra(WorkoutReminderScheduler.EXTRA_TIME) ?: return
            app.scheduler.deliver(app.coach.snapshot(), id, date, time)
        }
    }
}
