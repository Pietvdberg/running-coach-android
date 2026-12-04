package io.github.pietvdberg.runningcoach

import dagger.hilt.android.testing.*
import io.github.pietvdberg.runningcoach.fakes.*
import java.time.*
import javax.inject.Inject
import javax.inject.Provider
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

@HiltAndroidTest
@UninstallModules(PlatformBindings::class)
class InjectedWorkflowTest {
    @get:Rule val hilt = HiltAndroidRule(this)
    private val fakeStore = FakeStateStore()
    private val captured = CapturingReminders()
    @BindValue @JvmField val store: StateStore = fakeStore
    @BindValue @JvmField val clock: Clock = Clock.fixed(Instant.parse("2026-12-07T12:00:00Z"), ZoneOffset.UTC)
    @BindValue @JvmField val reminders: ReminderSink = captured
    @Inject lateinit var coach: TrainingCoach
    @Inject lateinit var provider: Provider<TrainingCoach>

    @Test fun failedStorageRetainsFactsAndRecoveredRetryRecordsOnlyOneRun() {
        hilt.inject()
        assertSame(coach, provider.get())
        val draft = coach.openRunDraft().copy(distance = "5", elapsed = "30", rpe = 4)
        fakeStore.rejectWrites = true
        assertThrows(IllegalStateException::class.java) { coach.finishRunDraft(draft, false) }
        assertTrue(coach.snapshot().reports.isEmpty())
        assertTrue(captured.states.isEmpty())
        fakeStore.rejectWrites = false
        coach.finishRunDraft(draft, false)
        coach.finishRunDraft(draft, false)
        assertEquals(1, fakeStore.writes)
        assertEquals(1, captured.states.size)
        assertEquals(5.0, coach.snapshot().reports.single().distanceKm!!, 0.0)
        assertEquals(1800, coach.snapshot().reports.single().elapsedSeconds)
        assertEquals("2026-12-07T12:00:00Z", coach.snapshot().reports.single().enteredAt)
    }
}
