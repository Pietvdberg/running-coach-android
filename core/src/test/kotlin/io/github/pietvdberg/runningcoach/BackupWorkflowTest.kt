package io.github.pietvdberg.runningcoach

import java.nio.file.Files
import java.time.*
import org.junit.Assert.*
import org.junit.Test
import kotlinx.serialization.json.*

class BackupWorkflowTest {
    private val clock = Clock.fixed(Instant.parse("2026-12-07T08:00:00Z"), ZoneOffset.UTC)
    private fun store() = FileStateStore(Files.createTempDirectory("backup-test").resolve("state.json"))

    @Test fun `manual backup roundtrip preserves precise goal history flags unknowns preferences and provenance`() {
        val original = TrainingCoach(store(), clock)
        original.saveGoal(Goal(GoalDistance.TEN_K, 2700))
        original.saveGoal(Goal(GoalDistance.HALF_MARATHON, 7200))
        original.saveProfile(RunnerProfile(mapOf(2 to 45, 4 to 45, 7 to 90), 7))
        original.generatePlan()
        original.savePlanDetail(PlanDetail.WEEK)
        original.setReminder(true, "09:15")
        val input = ReportInput("backup-report", original.snapshot().workouts.first().id, "2026-12-06T09:00:00Z",
            discomfort = listOf(Discomfort("left knee", DiscomfortCourse.NEW)))
        original.saveReport(input)
        original.saveReport(input.copy(rpe = 4))
        val backup = original.exportBackup()
        val restoredStore = store()
        val reconciled = mutableListOf<CoachState>()
        val restored = TrainingCoach(restoredStore, clock, ReminderSink { reconciled += it })
        restored.saveGoal(Goal(GoalDistance.FIVE_K, 1500))
        val preview = restored.inspectBackup(backup)
        assertEquals(21_097_500L, preview.goalDistanceMillimetres)
        assertEquals(1, preview.reportCount)
        assertEquals(1, preview.reportRevisionCount)
        assertEquals(GoalDistance.FIVE_K, restored.snapshot().goal!!.distance)
        val before = restored.snapshot()
        assertThrows(IllegalArgumentException::class.java) { restored.importBackup(backup, "not-the-approved-file") }
        assertEquals(before, restored.snapshot())
        restored.importBackup(backup, preview.fingerprint)
        assertEquals(original.snapshot(), restored.snapshot())
        assertEquals(original.snapshot(), TrainingCoach(restoredStore, clock).snapshot())
        assertEquals(original.snapshot(), reconciled.last())
        assertNull(restored.snapshot().reports.single().distanceKm)
        assertFalse(restored.snapshot().reports.single().discomfort.single().resolved)
        assertTrue(restored.snapshot().workouts.all { it.policyVersion == "prototype-1" })
    }
    @Test fun `invalid nested backup data leaves current state and reminders unchanged`() {
        val reconciled = mutableListOf<CoachState>()
        val coach = TrainingCoach(store(), clock, ReminderSink { reconciled += it })
        coach.saveGoal(Goal(GoalDistance.TEN_K, 2700))
        coach.saveProfile(RunnerProfile(mapOf(2 to 45, 4 to 45, 7 to 90), 7))
        coach.generatePlan()
        val root = Json.parseToJsonElement(coach.exportBackup()).jsonObject
        val state = root.getValue("state").jsonObject
        val workouts = state.getValue("workouts").jsonArray
        fun changedState(changed: JsonObject): String = JsonObject(root + ("state" to changed)).toString()
        val invalid = listOf(
            "not json",
            JsonObject(root + ("formatVersion" to JsonPrimitive(999))).toString(),
            changedState(JsonObject(state + ("goal" to JsonObject(state.getValue("goal").jsonObject + ("targetSeconds" to JsonPrimitive(0)))))),
            changedState(JsonObject(state + ("workouts" to JsonArray(workouts + workouts.first())))),
            changedState(JsonObject(state + ("workouts" to JsonArray(listOf(JsonObject(workouts.first().jsonObject + ("blockId" to JsonPrimitive("missing-block")))) + workouts.drop(1))))),
            changedState(JsonObject(state + ("preferences" to buildJsonObject { put("reminderTime", "25:00") })))
        )
        val before = coach.snapshot()
        val calls = reconciled.size
        invalid.forEach { raw ->
            assertThrows(IllegalArgumentException::class.java) { coach.inspectBackup(raw) }
            val hash = java.security.MessageDigest.getInstance("SHA-256").digest(raw.toByteArray()).joinToString("") { "%02x".format(it) }
            assertThrows(IllegalArgumentException::class.java) { coach.importBackup(raw, hash) }
            assertEquals(before, coach.snapshot())
            assertEquals(calls, reconciled.size)
        }
    }

    @Test fun `confirmed deletion clears local data while backup replacement survives reminder failure and retries`() {
        val file = store()
        var fail = false
        val reconciled = mutableListOf<CoachState>()
        val coach = TrainingCoach(file, clock, ReminderSink { reconciled += it; if (fail) error("Synthetic alarm failure") })
        coach.saveGoal(Goal(GoalDistance.HALF_MARATHON, 7200))
        coach.saveProfile(RunnerProfile(mapOf(2 to 45, 4 to 45, 7 to 90), 7))
        coach.generatePlan()
        coach.setReminder(true, "09:15")
        val before = coach.snapshot()
        val backup = coach.exportBackup()
        val preview = coach.inspectBackup(backup)
        assertThrows(IllegalArgumentException::class.java) { coach.deleteAllData(false) }
        assertEquals(before, coach.snapshot())
        coach.deleteAllData(true)
        assertEquals(CoachState(), coach.snapshot())
        assertEquals(CoachState(), TrainingCoach(file, clock).snapshot())
        assertEquals(CoachState(), reconciled.last())
        assertEquals(21_097_500L, coach.inspectBackup(backup).goalDistanceMillimetres)
        fail = true
        coach.importBackup(backup, preview.fingerprint)
        assertEquals(before, coach.snapshot())
        assertNotNull(coach.reminderProblem())
        fail = false
        coach.importBackup(backup, preview.fingerprint)
        assertEquals(before, coach.snapshot())
        assertNull(coach.reminderProblem())
    }

    @Test fun `backup preserves affected area labels accepted by reporting without stricter reinterpretation`() {
        val original = TrainingCoach(store(), clock)
        original.saveReport(ReportInput("space-labels", null, "2026-12-06T09:00:00Z", discomfort = listOf(
            Discomfort("left knee", DiscomfortCourse.NEW), Discomfort("left  knee", DiscomfortCourse.NEW))))
        val raw = original.exportBackup()
        val restored = TrainingCoach(store(), clock)
        restored.importBackup(raw, restored.inspectBackup(raw).fingerprint)
        assertEquals(original.snapshot(), restored.snapshot())
    }

}
