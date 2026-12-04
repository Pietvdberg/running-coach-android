package io.github.pietvdberg.runningcoach

import java.security.MessageDigest
import java.time.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
internal data class BackupEnvelope(val formatVersion: Int, val sourceRevision: String, val policyVersion: String,
    val exportedAt: String, val state: CoachState)
data class BackupPreview(val goalDistanceMillimetres: Long?, val goalLabel: String, val workoutCount: Int,
    val reportCount: Int, val reportRevisionCount: Int, val fingerprint: String)

internal object ManualBackups {
    const val MAX_BYTES = 64 * 1024 * 1024
    fun export(state: CoachState, now: String): String = Json.encodeToString(BackupEnvelope(1, ZonedCatalogue.revision, TrainingPolicy.VERSION, now, state)).also {
        require(it.toByteArray(Charsets.UTF_8).size <= MAX_BYTES) { "Backup exceeds the supported 64 MiB size. No data has been truncated." }
    }
    fun decode(raw: String, today: LocalDate): BackupEnvelope {
        require(raw.toByteArray(Charsets.UTF_8).size <= MAX_BYTES) { "Backup exceeds the supported 64 MiB size." }
        val envelope = runCatching { Json.decodeFromString<BackupEnvelope>(raw) }.getOrElse { throw IllegalArgumentException("This file is not a compatible Running Coach backup.") }
        require(envelope.formatVersion == 1 && envelope.state.schemaVersion == 1) { "Unsupported backup version." }
        require(envelope.sourceRevision == ZonedCatalogue.revision && envelope.policyVersion == TrainingPolicy.VERSION) { "Unsupported training source or policy version." }
        require(runCatching { Instant.parse(envelope.exportedAt) }.isSuccess) { "Invalid export timestamp in backup." }
        BackupValidation.validate(envelope.state, today)
        return envelope
    }
    fun preview(raw: String, today: LocalDate): BackupPreview {
        val state = decode(raw, today).state
        return BackupPreview(state.goal?.distance?.millimetres, state.goal?.let { "${it.distance.label} in ${ReminderPlanning.duration(it.targetSeconds)}" } ?: "No goal",
            state.workouts.size, state.reports.size, state.reportHistory.size, fingerprint(raw))
    }
    fun fingerprint(raw: String): String = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
}
