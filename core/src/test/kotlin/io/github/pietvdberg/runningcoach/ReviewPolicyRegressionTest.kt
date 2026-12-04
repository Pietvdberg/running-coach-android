package io.github.pietvdberg.runningcoach

import java.nio.file.Files
import java.time.*
import kotlinx.serialization.json.*
import org.junit.Assert.*
import org.junit.Test

class ReviewPolicyRegressionTest {
    private class TestClock : Clock() {
        var date = LocalDate.parse("2026-12-07")
        override fun instant(): Instant = date.atTime(12, 0).toInstant(ZoneOffset.UTC)
        override fun getZone(): ZoneId = ZoneOffset.UTC
        override fun withZone(zone: ZoneId): Clock = Clock.fixed(instant(), zone)
    }
    private fun seed(clock: TestClock, volume: Double? = 20.0): TrainingCoach {
        val store = FileStateStore(Files.createTempDirectory("policy-review-test").resolve("state.json"))
        return TrainingCoach(store, clock).also {
            it.saveGoal(Goal(GoalDistance.TEN_K, 2700))
            it.saveProfile(RunnerProfile(mapOf(2 to 45, 4 to 45, 7 to 90), 7, volume, listOf(Performance(5000, 1500))))
            it.generatePlan()
        }
    }
    private fun workout(coach: TrainingCoach, date: String) = coach.snapshot().workouts.first { it.date == date }
    private fun report(coach: TrainingCoach, clock: TestClock, date: String) {
        clock.date = LocalDate.parse(date)
        val w = workout(coach, date)
        coach.saveReport(ReportInput("run-$date", w.id, "${date}T09:00:00Z", 5.0, w.durationSeconds, w.expectedRpeMax))
    }
    private fun currentReview(coach: TrainingCoach) = coach.snapshot().weeklyReviews.single { it.weekStart == "2026-12-14" }
    private fun move(coach: TrainingCoach, from: String, to: String) = assertTrue(coach.requestMove(workout(coach, from).id, to).accepted)

    @Test fun `unknown weekly volume retains measured performance but generates a beginner block`() {
        val coach = seed(TestClock(), null)
        assertEquals(Performance(5000, 1500), coach.snapshot().profile!!.performances.single())
        assertNull(coach.snapshot().profile!!.weeklyKm)
        assertNotNull(coach.trainingPaces())
        assertTrue(coach.snapshot().workouts.all { it.kind == WorkoutKind.WALK_RUN && it.pace == null })
        assertTrue(coach.snapshot().block!!.description.contains("walk/run"))
    }

    @Test fun `moving missed sessions cannot rewrite completion eligibility with or without prior review`() {
        listOf(false, true).forEach { reviewFirst ->
            val clock = TestClock(); val coach = seed(clock)
            report(coach, clock, "2026-12-08"); report(coach, clock, "2026-12-10")
            clock.date = LocalDate.parse("2026-12-14")
            if (reviewFirst) { coach.reviewDue(); assertEquals(WeeklyAction.MAINTAIN, currentReview(coach).action) }
            move(coach, "2026-12-13", "2027-03-07")
            move(coach, "2026-12-20", "2027-03-14")
            assertEquals("Moving sessions must not turn two of three into full participation", WeeklyAction.MAINTAIN, currentReview(coach).action)
            assertEquals(listOf("2026-12-08", "2026-12-10", "2026-12-13"), currentReview(coach).reviewedSchedule.map { it.date })
            val after = coach.snapshot()
            coach.reviewDue(); assertEquals(after, coach.snapshot())
            val raw = coach.exportBackup()
            val restored = seed(clock)
            restored.importBackup(raw, restored.inspectBackup(raw).fingerprint)
            assertEquals(after, restored.snapshot())
        }
    }

    @Test fun `moving a future session before it occurs permits the revised completion schedule`() {
        val clock = TestClock(); val coach = seed(clock)
        clock.date = LocalDate.parse("2026-12-08")
        move(coach, "2026-12-13", "2027-03-07")
        move(coach, "2026-12-20", "2027-03-14")
        report(coach, clock, "2026-12-08"); report(coach, clock, "2026-12-10")
        clock.date = LocalDate.parse("2026-12-14"); coach.reviewDue()
        assertEquals(WeeklyAction.INCREASE, currentReview(coach).action)
    }

    @Test fun `legacy reviews without schedule snapshots recover missed assignments from revision history`() {
        val clock = TestClock(); val coach = seed(clock)
        report(coach, clock, "2026-12-08"); report(coach, clock, "2026-12-10")
        clock.date = LocalDate.parse("2026-12-14"); coach.reviewDue()
        move(coach, "2026-12-13", "2027-03-07")
        val root = Json.parseToJsonElement(coach.exportBackup()).jsonObject
        val state = root.getValue("state").jsonObject
        val reviews = state.getValue("weeklyReviews").jsonArray.map { JsonObject(it.jsonObject - "reviewedSchedule") }
        val raw = JsonObject(root + ("state" to JsonObject(state + ("weeklyReviews" to JsonArray(reviews))))).toString()
        val restored = seed(clock)
        restored.importBackup(raw, restored.inspectBackup(raw).fingerprint)
        move(restored, "2026-12-20", "2027-03-14")
        assertEquals(WeeklyAction.MAINTAIN, currentReview(restored).action)
    }
    @Test fun `a reviewed week survives moving every missed assignment out of the live calendar`() {
        val clock = TestClock(); val coach = seed(clock)
        clock.date = LocalDate.parse("2026-12-14")
        move(coach, "2026-12-08", "2027-03-07")
        move(coach, "2026-12-10", "2027-03-14")
        move(coach, "2026-12-13", "2027-03-21")
        assertFalse(coach.snapshot().workouts.any { it.date in "2026-12-07".."2026-12-13" })
        assertEquals(3, currentReview(coach).reviewedSchedule.size)
        assertEquals(WeeklyAction.MAINTAIN, currentReview(coach).action)
        val root = Json.parseToJsonElement(coach.exportBackup()).jsonObject
        val state = root.getValue("state").jsonObject
        val reviews = state.getValue("weeklyReviews").jsonArray
        val review = reviews.first().jsonObject
        val schedule = review.getValue("reviewedSchedule").jsonArray
        val badEntry = JsonObject(schedule.first().jsonObject + ("date" to JsonPrimitive("2026-12-15")))
        val badReview = JsonObject(review + ("reviewedSchedule" to JsonArray(listOf(badEntry) + schedule.drop(1))))
        val raw = JsonObject(root + ("state" to JsonObject(state + ("weeklyReviews" to JsonArray(listOf(badReview) + reviews.drop(1)))))).toString()
        val before = coach.snapshot()
        assertThrows(IllegalArgumentException::class.java) { coach.inspectBackup(raw) }
        assertEquals(before, coach.snapshot())
    }

}
