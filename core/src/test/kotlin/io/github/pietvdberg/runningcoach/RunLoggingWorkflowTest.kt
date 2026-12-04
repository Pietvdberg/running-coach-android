package io.github.pietvdberg.runningcoach

import java.nio.file.Files
import java.time.*
import org.junit.Assert.*
import org.junit.Test

class RunLoggingWorkflowTest {
    private val clock = Clock.fixed(Instant.parse("2026-12-07T12:00:00Z"), ZoneOffset.UTC)
    private fun store() = FileStateStore(Files.createTempDirectory("run-log-ux").resolve("state.json"))
    @Test fun `draft interruption explicit completion and distance-only automatic exit preserve real facts`() {
        val file = store(); val coach = TrainingCoach(file, clock)
        val untouched = coach.openRunDraft()
        assertFalse(coach.finishRunDraft(untouched, automatic = true).completed)
        assertTrue(coach.snapshot().reports.isEmpty())
        assertTrue(coach.snapshot().runDrafts.isEmpty())
        val draft = coach.openRunDraft().copy(distance = "5", elapsed = "12:")
        coach.saveRunDraft(draft)
        assertEquals(draft, TrainingCoach(file, clock).openRunDraft())
        assertFalse(coach.finishRunDraft(draft, automatic = true).completed)
        assertTrue(coach.snapshot().reports.isEmpty())
        val valid = draft.copy(elapsed = "", rpe = null)
        coach.saveRunDraft(valid) // Backgrounding only checkpoints; it does not finish.
        assertTrue(coach.snapshot().reports.isEmpty())
        assertTrue(coach.finishRunDraft(valid, automatic = true).completed)
        assertEquals(5.0, coach.snapshot().reports.single().distanceKm!!, 0.0)
        assertNull(coach.snapshot().reports.single().elapsedSeconds)
        assertNull(coach.snapshot().reports.single().rpe)
        assertTrue(coach.snapshot().runDrafts.isEmpty())
        val saved = coach.snapshot()
        assertTrue(coach.finishRunDraft(valid, automatic = true).completed)
        assertEquals(saved, coach.snapshot())
        val blank = coach.openRunDraft()
        assertTrue(coach.finishRunDraft(blank, automatic = false).completed)
        assertEquals(2, coach.snapshot().reports.size)
        assertNull(coach.snapshot().reports.last().distanceKm)
        coach.finishRunDraft(coach.openRunDraft(reportId = blank.id), automatic = true)
        assertTrue(coach.snapshot().runDrafts.isEmpty())
        assertTrue(coach.snapshot().reportHistory.isEmpty())
    }
    @Test fun `post-run checkins preserve evidence and grouped confirmation resolves only its displayed targets`() {
        val file = store(); val coach = TrainingCoach(file, clock)
        coach.saveReport(ReportInput("old-left", occurredAt = "2026-12-05T10:00:00Z", discomfort = listOf(Discomfort("left knee", DiscomfortCourse.NEW, sharp = true))))
        coach.saveReport(ReportInput("old-both", occurredAt = "2026-12-06T10:00:00Z", discomfort = listOf(Discomfort("left knee", DiscomfortCourse.RECURRING), Discomfort("right calf", DiscomfortCourse.NEW))))
        val fresh = coach.openRunDraft().copy(distance = "5")
        coach.finishRunDraft(fresh, automatic = true)
        val episode = coach.snapshot().checkIns.single()
        assertEquals(fresh.id, episode.reportId)
        coach.answerCheckIn(episode.reportId, "left knee", CheckInAction.STILL_PRESENT)
        assertTrue(coach.snapshot().reports.first { it.id == fresh.id }.discomfort.isEmpty())
        assertEquals(2, coach.snapshot().reports.count { it.discomfort.any { flag -> flag.area == "left knee" } })
        val targets = coach.unresolvedDiscomfort().filter { it.area == "left knee" }
        // A flag recorded after the target list was shown must not be silently resolved.
        coach.saveReport(ReportInput("later-left", occurredAt = "2026-12-07T10:00:00Z", discomfort = listOf(Discomfort("left knee", DiscomfortCourse.RECURRING))))
        coach.resolveDiscomfortGroup(targets)
        assertTrue(coach.snapshot().reports.first { it.id == "old-left" }.discomfort.single().resolved)
        assertFalse(coach.snapshot().reports.first { it.id == "later-left" }.discomfort.single().resolved)
        assertFalse(coach.snapshot().reports.first { it.id == "old-both" }.discomfort.first { it.area == "right calf" }.resolved)
        val after = coach.snapshot(); coach.resolveDiscomfortGroup(targets); assertEquals(after, coach.snapshot())
        coach.postponeCheckIn(episode.reportId)
        assertFalse(coach.pendingCheckIn()?.reportId == episode.reportId)
        assertEquals(coach.snapshot(), TrainingCoach(file, clock).snapshot())
        coach.finishRunDraft(fresh, automatic = true)
        assertEquals(1, coach.snapshot().checkIns.count { it.reportId == fresh.id })
        val explicit = coach.openRunDraft().copy(distance = "4")
        coach.finishRunDraft(explicit, automatic = true)
        coach.reportCheckInDuringRun(explicit.id, Discomfort("right calf", DiscomfortCourse.RECURRING))
        assertTrue(coach.snapshot().reports.first { it.id == explicit.id }.discomfort.any { it.area == "right calf" })
    }

    @Test fun `closed editor sessions cannot resurrect discarded or saved drafts`() {
        val coach = TrainingCoach(store(), clock)
        val discarded = coach.openRunDraft().copy(distance = "5")
        coach.discardRunDraft(discarded)
        coach.saveRunDraft(discarded)
        assertTrue(coach.snapshot().runDrafts.isEmpty())
        assertFalse(coach.finishRunDraft(discarded, automatic = true).completed)
        assertTrue(coach.snapshot().reports.isEmpty())
        val fresh = coach.openRunDraft().copy(distance = "4")
        coach.finishRunDraft(fresh, automatic = false)
        val editing = coach.openRunDraft(reportId = fresh.id).copy(distance = "6")
        coach.finishRunDraft(editing, automatic = false)
        coach.saveRunDraft(editing)
        assertTrue(coach.snapshot().runDrafts.isEmpty())
        assertTrue(coach.finishRunDraft(fresh, automatic = true).completed)
        assertEquals(6.0, coach.snapshot().reports.single().distanceKm!!, 0.0)
        val reopened = coach.openRunDraft(reportId = fresh.id).copy(distance = "7")
        coach.saveRunDraft(reopened)
        assertEquals(reopened, coach.snapshot().runDrafts.single())
        coach.deleteAllData(true)
        coach.saveRunDraft(reopened)
        assertTrue(coach.snapshot().runDrafts.isEmpty())
    }

    @Test fun `failed save retains editable draft and retry commits one report`() {
        val file = store()
        var fail = false
        val guarded = object : StateStore {
            override fun read() = file.read()
            override fun write(value: String) { if (fail) throw IllegalStateException("Storage unavailable"); file.write(value) }
        }
        val coach = TrainingCoach(guarded, clock)
        val draft = coach.openRunDraft().copy(distance = "5")
        coach.saveRunDraft(draft)
        val before = coach.snapshot()
        fail = true
        assertThrows(IllegalStateException::class.java) { coach.discardRunDraft(draft) }
        assertThrows(IllegalStateException::class.java) { coach.finishRunDraft(draft, false) }
        assertEquals(before, coach.snapshot())
        assertEquals(draft, coach.openRunDraft())
        fail = false
        assertTrue(coach.finishRunDraft(draft, false).completed)
        coach.finishRunDraft(draft, true)
        assertEquals(1, coach.snapshot().reports.size)
        assertTrue(coach.snapshot().runDrafts.isEmpty())
    }

    @Test fun `editing measurements preserves original occurrence precision unless date or time changes`() {
        val coach = TrainingCoach(store(), clock)
        coach.saveReport(ReportInput("precise", occurredAt = "2026-12-06T09:00:29.123Z", distanceKm = 5.0))
        val draft = coach.openRunDraft(reportId = "precise").copy(distance = "6")
        coach.finishRunDraft(draft, false)
        assertEquals("2026-12-06T09:00:29.123Z", coach.snapshot().reports.single().occurredAt)
        val moved = coach.openRunDraft(reportId = "precise").copy(time = "10:00")
        coach.finishRunDraft(moved, false)
        assertEquals("2026-12-06T10:00:00Z", coach.snapshot().reports.single().occurredAt)
    }

}
