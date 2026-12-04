package io.github.pietvdberg.runningcoach

import java.time.*
import java.time.format.DateTimeFormatter
import java.util.UUID
import kotlinx.serialization.Serializable
import kotlin.math.roundToInt

@Serializable data class RunDraft(
    val id: String = UUID.randomUUID().toString(), val workoutId: String? = null,
    val date: String, val time: String, val distance: String = "", val elapsed: String = "", val rpe: Int? = null,
    val deviation: String = "", val unfinished: Boolean = false, val context: EffortContext = EffortContext.UNANSWERED,
    val discomfort: List<Discomfort> = emptyList(), val originalReport: RunReport? = null, val declaredType: RunType? = null, val sessionId: String = UUID.randomUUID().toString(),
    val openedDate: String = date, val openedTime: String = time
)
data class LogSaveResult(val completed: Boolean, val reportId: String? = null, val message: String)

internal object RunLogging {
    fun open(state: CoachState, clock: Clock, workoutId: String?, reportId: String?): RunDraft {
        val report = if (reportId != null) requireNotNull(state.reports.find { it.id == reportId }) { "Report not found." }
            else workoutId?.let { id -> state.reports.find { it.workoutId == id } }
        val linkedId = report?.workoutId ?: workoutId
        val workout = linkedId?.let { id -> requireNotNull(state.workouts.find { it.id == id }) { "Workout not found." } }
        state.runDrafts.firstOrNull { if (report != null) it.id == report.id else it.originalReport == null && it.workoutId == linkedId }?.let { return it }
        val occurred = report?.let { Instant.parse(it.occurredAt).atZone(clock.zone) } ?: clock.instant().atZone(clock.zone)
        return RunDraft(id = report?.id ?: UUID.randomUUID().toString(), workoutId = linkedId,
            date = report?.let { occurred.toLocalDate().toString() } ?: workout?.date ?: occurred.toLocalDate().toString(),
            time = occurred.format(DateTimeFormatter.ofPattern("HH:mm")), distance = report?.distanceKm?.toString().orEmpty(),
            elapsed = report?.elapsedSeconds?.let(ReminderPlanning::duration).orEmpty(), rpe = report?.rpe,
            deviation = report?.deviation.orEmpty(), unfinished = report?.unfinished ?: false,
            context = report?.context ?: EffortContext.UNANSWERED, discomfort = report?.discomfort.orEmpty(), originalReport = report, declaredType = report?.declaredType)
    }
    fun isUntouched(draft: RunDraft): Boolean = draft.originalReport == null && draft.date == draft.openedDate && draft.time == draft.openedTime &&
        draft.distance.isBlank() && draft.elapsed.isBlank() && draft.rpe == null && draft.deviation.isBlank() && !draft.unfinished &&
        draft.context == EffortContext.UNANSWERED && draft.discomfort.isEmpty() && draft.declaredType == null

    fun checkpoint(state: CoachState, draft: RunDraft): CoachState {
        require(draft.id.isNotBlank()) { "A draft needs an identity." }
        require(draft.workoutId == null || state.workouts.any { it.id == draft.workoutId }) { "Draft workout is no longer available." }
        // A delayed UI checkpoint must not resurrect a draft after it was committed.
        if (draft.originalReport == null && state.reports.any { it.id == draft.id }) return state
        if (state.runDrafts.any { it == draft }) return state
        return state.copy(runDrafts = state.runDrafts.filterNot { it.id == draft.id } + draft)
    }
    fun input(draft: RunDraft, zone: ZoneId): ReportInput {
        val originalLocal = draft.originalReport?.let { Instant.parse(it.occurredAt).atZone(zone) }
        val unchangedTime = originalLocal != null && draft.date == originalLocal.toLocalDate().toString() &&
            draft.time == originalLocal.format(DateTimeFormatter.ofPattern("HH:mm"))
        val occurred = if (unchangedTime) draft.originalReport!!.occurredAt else runCatching { LocalDateTime.of(LocalDate.parse(draft.date), LocalTime.parse(draft.time)).atZone(zone).toInstant().toString() }
            .getOrElse { throw IllegalArgumentException("Enter a valid run date and local time.") }
        val distance = draft.distance.trim().takeIf { it.isNotEmpty() }?.let {
            requireNotNull(it.toDoubleOrNull()) { "Enter a valid distance or leave it blank." }
        }
        val elapsed = draft.elapsed.trim().takeIf { it.isNotEmpty() }?.let(::parseElapsedDuration)
        return ReportInput(draft.id, draft.workoutId, occurred, distance, elapsed, draft.rpe,
            draft.deviation, draft.unfinished, draft.context, draft.discomfort, draft.declaredType)
    }
}

fun parseElapsedDuration(value: String): Int {
    val parts = value.trim().split(':')
    val seconds = if (parts.size == 2) {
        val minutes = parts[0].toLongOrNull() ?: error("Use minutes or mm:ss for elapsed time.")
        val remainder = parts[1].toIntOrNull() ?: error("Use minutes or mm:ss for elapsed time.")
        require(minutes in 0..Int.MAX_VALUE / 60L && remainder in 0..59) { "Use valid minutes and seconds." }
        minutes * 60.0 + remainder
    } else {
        require(parts.size == 1) { "Use minutes or mm:ss for elapsed time." }
        (value.trim().toDoubleOrNull() ?: error("Use minutes or mm:ss for elapsed time.")) * 60
    }
    require(seconds.isFinite() && seconds >= 1 && seconds <= Int.MAX_VALUE) { "Elapsed time must be positive." }
    return seconds.roundToInt()
}
