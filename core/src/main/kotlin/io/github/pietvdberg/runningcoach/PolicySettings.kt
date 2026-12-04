package io.github.pietvdberg.runningcoach

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class PolicySettings(
    val version: String,
    val minimumDetailedReports: Int,
    val minimumCompletionPercent: Int,
    val maximumIncreasePercent: Int,
    val exceptionalMinimumRpe: Int,
    val unexpectedEffortExcess: Int,
    val exceptionalReductionPercent: Int,
    val patternWindow: Int,
    val patternCount: Int,
    val weeklyReductionPercent: Int,
    val recurrenceDays: Int,
    val recurrenceCount: Int,
    val expectedRpe: Map<String, List<Int>>
) {
    companion object {
        internal val current: PolicySettings by lazy {
            Json.decodeFromString<PolicySettings>(PolicySettings::class.java.getResource("/policy/prototype-1.json")!!.readText())
                .also { require(it.version == TrainingPolicy.VERSION) }
        }
    }
}
