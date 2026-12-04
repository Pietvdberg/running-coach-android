package io.github.pietvdberg.runningcoach

import android.app.Application
import java.time.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

open class CoachApplication : Application() {
    protected open val databaseName: String = "coach.db"
    protected open val reminderNamespace: String = "running-coach"
    protected open fun createClock(): Clock = DeviceClock()
    private val clockEvents = MutableStateFlow(0)
    val calendarEvents = clockEvents.asStateFlow()
    fun handlePlatformEvent() { coach.reviewDue(); coach.reconcileReminders(); clockEvents.value++ }
    val testEnvironment: TestEnvironment by lazy { TestEnvironment(this, databaseName.removeSuffix(".db")) }
    val clock: Clock by lazy { createClock() }
    val scheduler: WorkoutReminderScheduler by lazy { WorkoutReminderScheduler(this, clock, reminderNamespace) }
    val stateStore: StateStore by lazy { SQLiteStateStore(this, databaseName) }
    open val coach: TrainingCoach by lazy { TrainingCoach(stateStore, clock, scheduler) }
}

private class DeviceClock : Clock() {
    override fun getZone(): ZoneId = ZoneId.systemDefault()
    override fun withZone(zone: ZoneId): Clock = Clock.system(zone)
    override fun instant(): Instant = Instant.now()
}
