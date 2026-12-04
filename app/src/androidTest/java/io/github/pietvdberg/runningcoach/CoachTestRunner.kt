package io.github.pietvdberg.runningcoach

import android.app.Application
import android.content.Context
import androidx.test.runner.AndroidJUnitRunner
import java.time.*

class CoachTestRunner : AndroidJUnitRunner() {
    override fun newApplication(cl: ClassLoader, className: String, context: Context): Application =
        super.newApplication(cl, NotificationTestApplication::class.java.name, context)
}

class NotificationTestApplication : CoachApplication() {
    override val databaseName = "platform-integration-test.db"
    override val reminderNamespace = "test-running-coach"
    val testClock = PlatformTestClock()
    override fun createClock(): Clock = testClock
    override fun onCreate() {
        super.onCreate()
        scheduler.cancelAll()
        deleteDatabase(databaseName)
    }
}

class PlatformTestClock : Clock() {
    var currentInstant: Instant = Instant.parse("2026-12-07T08:00:00Z")
    var currentZone: ZoneId = ZoneOffset.UTC
    override fun instant(): Instant = currentInstant
    override fun getZone(): ZoneId = currentZone
    override fun withZone(zone: ZoneId): Clock = Clock.fixed(currentInstant, zone)
}
