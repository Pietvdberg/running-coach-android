package io.github.pietvdberg.runningcoach

import dagger.hilt.android.testing.CustomTestApplication
import android.app.Application
import android.content.Context
import androidx.test.runner.AndroidJUnitRunner
import java.time.*

class CoachTestRunner : AndroidJUnitRunner() {
    override fun newApplication(cl: ClassLoader, className: String, context: Context): Application =
        super.newApplication(cl, "${CoachHiltTest::class.java.name}_Application", context)
}

open class NotificationTestApplication : CoachApplication() {
    override val databaseName = "platform-integration-test.db"
    override val reminderNamespace = "test-running-coach"
    val testClock = PlatformTestClock()
    override fun createClock(): Clock = testClock
    override fun onCreate() {
        super.onCreate()
        java.io.File(getExternalFilesDir(null), "dropshots").deleteRecursively()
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

@CustomTestApplication(NotificationTestApplication::class)
interface CoachHiltTest
