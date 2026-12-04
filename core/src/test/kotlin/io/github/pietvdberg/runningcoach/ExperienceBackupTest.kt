package io.github.pietvdberg.runningcoach

import java.nio.file.Files
import java.time.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class ExperienceBackupTest {
    private val clock = Clock.fixed(Instant.parse("2026-12-07T12:00:00Z"), ZoneOffset.UTC)
    private fun coach() = TrainingCoach(FileStateStore(Files.createTempDirectory("ux-backup").resolve("state.json")), clock)
    @Test fun `backup preserves partial drafts preferences intent and checkin history without replaying prompts`() {
        val source = coach()
        source.setAppearance(ThemeMode.DARK); source.setDashboardPeriod(90); source.savePlanDetail(PlanDetail.WEEK)
        source.saveReport(ReportInput("old", occurredAt = "2026-12-06T12:00:00Z", discomfort = listOf(Discomfort("left knee", DiscomfortCourse.NEW))))
        val run = source.openRunDraft().copy(distance = "5", elapsed = "30", declaredType = RunType.LONG)
        source.finishRunDraft(run, false)
        assertNotNull(source.pendingCheckIn())
        val draft = source.openRunDraft().copy(distance = "2.", elapsed = "12:")
        source.saveRunDraft(draft)
        val raw = source.exportBackup(); val target = coach()
        target.importBackup(raw, target.inspectBackup(raw).fingerprint)
        assertEquals(source.snapshot().copy(checkIns = source.snapshot().checkIns.map { it.copy(autoPrompt = false) }), target.snapshot())
        assertNull(target.pendingCheckIn())
        assertEquals(draft, target.openRunDraft())
        val before = target.snapshot()
        val envelope = Json.decodeFromString<BackupEnvelope>(raw)
        val bad = Json.encodeToString(envelope.copy(state = envelope.state.copy(preferences = envelope.state.preferences.copy(dashboardDays = 1))))
        assertThrows(IllegalArgumentException::class.java) { target.inspectBackup(bad) }
        val duplicate = Json.encodeToString(envelope.copy(state = envelope.state.copy(runDrafts = listOf(draft, draft))))
        assertThrows(IllegalArgumentException::class.java) { target.inspectBackup(duplicate) }
        assertEquals(before, target.snapshot())
        target.deleteAllData(true)
        assertEquals(CoachState(), target.snapshot())
    }
}
