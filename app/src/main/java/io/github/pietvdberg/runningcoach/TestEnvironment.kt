package io.github.pietvdberg.runningcoach

import android.content.Context
import android.content.SharedPreferences
import java.time.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Own storage and clock, deliberately without a platform reminder adapter. */
class TestEnvironment(context: Context, namespace: String) {
    private val preferences = context.getSharedPreferences("$namespace-test-clock", Context.MODE_PRIVATE)
    private val clock = TestDateClock(preferences)
    private val currentDate = MutableStateFlow(LocalDate.now(clock))
    val date = currentDate.asStateFlow()
    init {
        if (!preferences.contains("date")) check(preferences.edit().putString("date", currentDate.value.toString()).commit()) { "Could not initialize the test date." }
    }
    val coach = TrainingCoach(SQLiteStateStore(context, "$namespace-test.db"), clock)

    fun setDate(value: LocalDate) {
        require(value.year in 2000..2100) { "Choose a test date between 2000 and 2100." }
        check(preferences.edit().putString("date", value.toString()).commit()) { "Could not save the test date." }
        coach.reviewDue()
        currentDate.value = value
    }
    fun advanceDays(days: Long) = setDate(date.value.plusDays(days))
    fun loadDemo() {
        coach.deleteAllData(true)
        coach.saveGoal(Goal(GoalDistance.TEN_K, 2700))
        coach.saveProfile(RunnerProfile(mapOf(2 to 45, 4 to 45, 7 to 90), 7, 15.0, listOf(Performance(5000, 1500))))
        coach.generatePlan()
    }
    fun clear() = coach.deleteAllData(true)
}

private class TestDateClock(private val preferences: SharedPreferences) : Clock() {
    override fun getZone(): ZoneId = ZoneId.systemDefault()
    override fun instant(): Instant {
        val date = preferences.getString("date", null)?.let(LocalDate::parse) ?: LocalDate.now(Clock.systemDefaultZone())
        return date.atTime(12, 0).atZone(zone).toInstant()
    }
    override fun withZone(zone: ZoneId): Clock = Clock.fixed(instant(), zone)
}
