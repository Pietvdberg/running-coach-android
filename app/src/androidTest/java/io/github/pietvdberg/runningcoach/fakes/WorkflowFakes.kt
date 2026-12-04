package io.github.pietvdberg.runningcoach.fakes

import io.github.pietvdberg.runningcoach.*

class FakeStateStore : StateStore {
    private var value: String? = null
    var rejectWrites = false
    var writes = 0
        private set
    override fun read(): String? = value
    override fun write(value: String) {
        check(!rejectWrites) { "Simulated full disk" }
        this.value = value
        writes++
    }
}

class CapturingReminders : ReminderSink {
    val states = mutableListOf<CoachState>()
    override fun reconcile(state: CoachState) { states += state }
}
