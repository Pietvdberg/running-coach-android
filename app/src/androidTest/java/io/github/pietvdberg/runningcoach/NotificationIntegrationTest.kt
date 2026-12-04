package io.github.pietvdberg.runningcoach

import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.time.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NotificationIntegrationTest {
    @get:Rule val compose = createEmptyComposeRule()
    @Test fun permissionDeliveryNavigationAndPlatformEventsUseCurrentWorkouts() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val app = context.applicationContext as NotificationTestApplication
        val coach = app.coach
        coach.deleteAllData(true)
        val manager = context.getSystemService(NotificationManager::class.java)
        coach.saveGoal(Goal(GoalDistance.TEN_K, 2700))
        coach.saveProfile(RunnerProfile(mapOf(1 to 45, 2 to 45, 4 to 45, 5 to 45, 7 to 90), 7, 20.0, listOf(Performance(5000, 1500))))
        coach.generatePlan()
        val id = coach.snapshot().workouts.first().id
        assertTrue(coach.requestMove(id, "2026-12-07").accepted)
        coach.setReminder(true, "07:30")
        val ledger = context.getSharedPreferences("test-running-coach-alarm-ledger", Context.MODE_PRIVATE)
        val allowed = app.scheduler.available()
        when (InstrumentationRegistry.getArguments().getString("expectNotifications")) {
            "granted" -> assertTrue("Granted delivery branch required", allowed)
            "denied" -> assertFalse("Denied permission branch required", allowed)
        }
        try {
            ActivityScenario.launch(MainActivity::class.java).use {
                compose.onNodeWithText("Settings and data").performClick()
                if (!allowed) {
                    compose.onNodeWithText("Notifications are unavailable", substring = true).performScrollTo().assertIsDisplayed()
                    assertTrue(ledger.getStringSet("alarmIds", emptySet())!!.isEmpty())
                } else {
                    compose.onNodeWithText("Delivery is approximate", substring = true).performScrollTo().assertIsDisplayed()
                    assertTrue(ledger.getStringSet("alarmIds", emptySet())!!.isNotEmpty())
                }
                compose.onNodeWithText("Back").performScrollTo().performClick()
                compose.onNodeWithText("Your next step.").assertIsDisplayed()
                val pendingDump = instrumentation.uiAutomation.executeShellCommand("dumpsys alarm").use { descriptor ->
                    android.os.ParcelFileDescriptor.AutoCloseInputStream(descriptor).bufferedReader().readText()
                }
                assertNull(coach.reminderProblem())
                assertTrue("AlarmManager should list the app's registered alarms", pendingDump.contains(context.packageName))
                val weekly = android.app.PendingIntent.getBroadcast(context, 0,
                    Intent(context, ReminderReceiver::class.java).setAction(WorkoutReminderScheduler.ACTION_REVIEW)
                        .setData(android.net.Uri.parse("runningcoach://test-running-coach/review")),
                    android.app.PendingIntent.FLAG_NO_CREATE or android.app.PendingIntent.FLAG_IMMUTABLE)
                assertNotNull(weekly)
                val intent = Intent(context, ReminderReceiver::class.java).setAction(WorkoutReminderScheduler.ACTION_WORKOUT)
                    .putExtra(WorkoutReminderScheduler.EXTRA_WORKOUT, id).putExtra(WorkoutReminderScheduler.EXTRA_DATE, "2026-12-07")
                    .putExtra(WorkoutReminderScheduler.EXTRA_TIME, "07:30")
                compose.runOnIdle { ReminderReceiver().onReceive(context, intent) }
                val posted = manager.activeNotifications.filter { it.tag == "test-running-coach:$id" }
                if (!allowed) {
                    assertTrue(posted.isEmpty())
                    compose.onNodeWithText("Report this run").performScrollTo().performClick()
                    compose.onNodeWithText("Save completed run").performScrollTo().performClick()
                    assertEquals(1, coach.snapshot().reports.size)
                } else {
                    assertEquals(1, posted.size)
                    assertEquals("Run of the day", posted.single().notification.extras.getString(Notification.EXTRA_TITLE))
                    assertTrue(posted.single().notification.extras.getString(Notification.EXTRA_TEXT)!!.contains(coach.snapshot().workouts.first { w -> w.id == id }.title))
                    compose.runOnIdle { ReminderReceiver().onReceive(context, intent) }
                    assertEquals(posted.single().postTime, manager.activeNotifications.single { n -> n.tag == "test-running-coach:$id" }.postTime)
                    posted.single().notification.contentIntent.send()
                    compose.onNodeWithText("Your workout").assertIsDisplayed()
                    compose.onNodeWithText("Back to plan").performClick()
                    compose.runOnIdle { coach.saveReport(ReportInput("platform-hard-run", id, "2026-12-07T07:00:00Z", 5.0, 2100, 9, context = EffortContext.EFFORT)) }
                    compose.onNodeWithText("Week").performClick()
                    compose.onNodeWithText("Easy replacement").performScrollTo().assertIsDisplayed()
                    assertTrue(manager.activeNotifications.none { n -> n.tag == "test-running-coach:$id" })
                    val scheduled = ledger.getStringSet("alarmIds", emptySet())!!.toSet()
                    compose.runOnIdle {
                        app.testClock.currentZone = ZoneId.of("Europe/Amsterdam")
                        ReminderReceiver().onReceive(context, Intent(Intent.ACTION_TIMEZONE_CHANGED))
                        ReminderReceiver().onReceive(context, Intent(Intent.ACTION_BOOT_COMPLETED))
                    }
                    assertEquals(scheduled, ledger.getStringSet("alarmIds", emptySet())!!.toSet())
                }
            }
        } finally {
            app.scheduler.cancelAll()
            manager.deleteNotificationChannel("test-running-coach-run-of-day")
        }
    }
}
