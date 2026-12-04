package io.github.pietvdberg.runningcoach

import android.Manifest
import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import java.time.*
import java.time.temporal.TemporalAdjusters

class WorkoutReminderScheduler(private val context: Context, private val clock: Clock,
    private val namespace: String = "running-coach") : ReminderSink {
    private val alarms = context.getSystemService(AlarmManager::class.java)
    private val notifications = context.getSystemService(NotificationManager::class.java)
    private val ledger = context.getSharedPreferences("$namespace-alarm-ledger", Context.MODE_PRIVATE)
    private val channelId = "$namespace-run-of-day"
    private val tagPrefix = "$namespace:"

    companion object {
        const val ACTION_WORKOUT = "io.github.pietvdberg.runningcoach.WORKOUT_REMINDER"
        const val ACTION_REVIEW = "io.github.pietvdberg.runningcoach.WEEKLY_REVIEW"
        const val EXTRA_WORKOUT = "workoutId"
        const val EXTRA_DATE = "scheduledDate"
        const val EXTRA_TIME = "localTime"
    }

    fun available(): Boolean {
        if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return false
        return notifications.areNotificationsEnabled() && notifications.getNotificationChannel(channelId)?.importance != NotificationManager.IMPORTANCE_NONE
    }

    fun status(state: CoachState): String = when {
        !state.preferences.remindersEnabled -> "Run reminders are off."
        !available() -> "Notifications are unavailable. Allow notifications in Android settings."
        else -> "Run reminders are enabled at ${state.preferences.reminderTime} local time. Delivery is approximate and can be delayed by Android."
    }

    @android.annotation.SuppressLint("MissingPermission") // available() checks runtime permission and channel settings.
    override fun reconcile(state: CoachState) {
        notifications.createNotificationChannel(NotificationChannel(channelId, "Run of the day", NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = "The current workout at your chosen local time. Timing is approximate."
        })
        val desired = if (available()) ReminderPlanning.from(state, clock).filterNot { delivered(it.workoutId, state.workouts.first { w -> w.id == it.workoutId }.date) } else emptyList()
        val old = ledger.getStringSet("alarmIds", emptySet())!!.toSet()
        val ids = desired.map { it.workoutId }.toSet()
        check(ledger.edit().putStringSet("alarmIds", old + ids).commit()) { "Could not retain reminder reconciliation state." }
        (old - ids).forEach(::cancelWorkoutAlarm)
        desired.forEach { reminder ->
            val workout = state.workouts.first { it.id == reminder.workoutId }
            alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, Instant.parse(reminder.scheduledAt).toEpochMilli(), workoutIntent(workout.id, workout.date, state.preferences.reminderTime))
        }
        ledger.edit().putStringSet("alarmIds", ids).apply()
        if (state.block == null) cancelReviewAlarm() else scheduleWeeklyReview()
        notifications.activeNotifications.filter { it.tag?.startsWith(tagPrefix) == true }.forEach { active ->
            val id = requireNotNull(active.tag).removePrefix(tagPrefix)
            val workout = state.workouts.find { it.id == id }
            if (!state.preferences.remindersEnabled || !available() || workout == null || workout.status != CompletionState.UNKNOWN || workout.date != LocalDate.now(clock).toString()) notifications.cancel(active.tag, 0)
            else if (active.notification.extras.getString(Notification.EXTRA_TEXT) != ReminderPlanning.summary(workout))
                notifications.notify(active.tag, 0, notification(workout))
        }
        if (state.goal == null && state.workouts.isEmpty()) ledger.edit().remove("delivered").apply()
    }

    @android.annotation.SuppressLint("MissingPermission") // Delivery is gated by available().
    fun deliver(state: CoachState, id: String, expectedDate: String, expectedTime: String) {
        val workout = state.workouts.find { it.id == id } ?: return
        if (!state.preferences.remindersEnabled || !available() || workout.status != CompletionState.UNKNOWN ||
            workout.date != LocalDate.now(clock).toString() || workout.date != expectedDate || state.preferences.reminderTime != expectedTime ||
            LocalTime.now(clock) < LocalTime.parse(expectedTime) || delivered(id, workout.date)) return
        try { notifications.notify("$tagPrefix$id", 0, notification(workout)) } catch (_: SecurityException) { return }
        val delivered = ledger.getStringSet("delivered", emptySet())!!.toSet() + "$id|${workout.date}"
        check(ledger.edit().putStringSet("delivered", delivered).commit()) { "Could not retain reminder delivery state." }
    }

    fun cancelAll() {
        ledger.getStringSet("alarmIds", emptySet())!!.toSet().forEach(::cancelWorkoutAlarm)
        cancelReviewAlarm()
        notifications.activeNotifications.filter { it.tag?.startsWith(tagPrefix) == true }.forEach { notifications.cancel(it.tag, 0) }
        ledger.edit().clear().commit()
    }

    private fun delivered(id: String, date: String): Boolean = "$id|$date" in ledger.getStringSet("delivered", emptySet())!!
    private fun workoutIntent(id: String, date: String, time: String): PendingIntent = PendingIntent.getBroadcast(context, 0,
        Intent(context, ReminderReceiver::class.java).setAction(ACTION_WORKOUT).setData(uri("workout", id))
            .putExtra(EXTRA_WORKOUT, id).putExtra(EXTRA_DATE, date).putExtra(EXTRA_TIME, time), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    private fun cancelWorkoutAlarm(id: String) {
        val existing = PendingIntent.getBroadcast(context, 0, Intent(context, ReminderReceiver::class.java).setAction(ACTION_WORKOUT).setData(uri("workout", id)),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE) ?: return
        alarms.cancel(existing); existing.cancel()
    }
    private fun uri(kind: String, id: String? = null): Uri = Uri.Builder().scheme("runningcoach").authority(namespace).appendPath(kind).apply { if (id != null) appendPath(id) }.build()
    private fun reviewIntent(flags: Int): PendingIntent? = PendingIntent.getBroadcast(context, 0,
        Intent(context, ReminderReceiver::class.java).setAction(ACTION_REVIEW).setData(uri("review")), flags or PendingIntent.FLAG_IMMUTABLE)
    private fun cancelReviewAlarm() { reviewIntent(PendingIntent.FLAG_NO_CREATE)?.let { alarms.cancel(it); it.cancel() } }
    private fun scheduleWeeklyReview() {
        val today = LocalDate.now(clock)
        var monday = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY))
        var instant = monday.atTime(0, 15).atZone(clock.zone).toInstant()
        if (instant <= clock.instant()) { monday = monday.plusWeeks(1); instant = monday.atTime(0, 15).atZone(clock.zone).toInstant() }
        alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, instant.toEpochMilli(), reviewIntent(PendingIntent.FLAG_UPDATE_CURRENT)!!)
    }
    private fun notification(workout: Workout): Notification {
        val intent = Intent(context, MainActivity::class.java).setAction(Intent.ACTION_VIEW).setData(uri("open", workout.id))
            .putExtra(EXTRA_WORKOUT, workout.id).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        val open = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val text = ReminderPlanning.summary(workout)
        val details = if (workout.suspended) workout.explanation.orEmpty() else workout.segments.joinToString("\n") { "${it.instruction} · ${ReminderPlanning.duration(it.durationSeconds)}" }
        return Notification.Builder(context, channelId).setSmallIcon(R.drawable.ic_runner).setContentTitle("Run of the day")
            .setContentText(text).setStyle(Notification.BigTextStyle().bigText("$text\n$details"))
            .setVisibility(Notification.VISIBILITY_PRIVATE).setOnlyAlertOnce(true).setAutoCancel(true).setContentIntent(open).build()
    }
}
