package io.github.pietvdberg.runningcoach

import kotlinx.serialization.Serializable

@Serializable data class DiscomfortReference(val reportId: String, val area: String)
data class DiscomfortGroup(val area: String, val targets: List<DiscomfortReference>)
@Serializable enum class CheckInAction { STILL_PRESENT, FELT_DURING_RUN, RESOLVED }
@Serializable data class CheckInAnswer(val area: String, val action: CheckInAction, val enteredAt: String)
@Serializable data class DiscomfortCheckIn(val reportId: String, val createdAt: String,
    val targets: List<DiscomfortReference>, val answers: List<CheckInAnswer> = emptyList(),
    val autoPrompt: Boolean = true, val laterAt: String? = null)

internal object FollowUps {
    fun unresolved(state: CoachState): List<DiscomfortReference> = state.reports.flatMap { report ->
        report.discomfort.filterNot { it.resolved }.map { DiscomfortReference(report.id, it.area) }
    }
    fun areas(state: CoachState, episode: DiscomfortCheckIn): List<String> {
        return episode.targets.filter { isActive(state, it) }.map { it.area }.distinctBy { it.areaKey() }.filter { area ->
            episode.answers.none { it.area.areaKey() == area.areaKey() }
        }
    }
    fun groups(state: CoachState, targets: List<DiscomfortReference>): List<DiscomfortGroup> = targets.filter { isActive(state, it) }
        .groupBy { it.area.areaKey() }.values.map { DiscomfortGroup(it.first().area, it) }
    private fun isActive(state: CoachState, ref: DiscomfortReference): Boolean = state.reports.any { report ->
        report.id == ref.reportId && report.discomfort.any { it.area.areaRecordKey() == ref.area.areaRecordKey() && !it.resolved }
    }
    fun afterReport(before: CoachState, next: CoachState, report: RunReport, now: String): CoachState {
        if (before.reports.any { it.id == report.id }) return next
        val addressed = report.discomfort.map { it.area.areaKey() }.toSet()
        val targets = unresolved(before).filter { it.area.areaKey() !in addressed }
        val episodes = next.checkIns.map { it.copy(autoPrompt = false) }
        return next.copy(checkIns = episodes + if (targets.isEmpty()) emptyList() else listOf(DiscomfortCheckIn(report.id, now, targets)))
    }
    fun answer(state: CoachState, reportId: String, area: String, action: CheckInAction, now: String): CoachState {
        val episode = requireNotNull(state.checkIns.find { it.reportId == reportId }) { "Check-in not found." }
        require(episode.targets.any { it.area.areaKey() == area.areaKey() }) { "Area is not part of this check-in." }
        if (episode.answers.lastOrNull { it.area.areaKey() == area.areaKey() }?.action == action) return state
        return state.copy(checkIns = state.checkIns.map {
            if (it.reportId == reportId) it.copy(answers = it.answers + CheckInAnswer(area, action, now)) else it
        })
    }
    fun resolve(state: CoachState, targets: List<DiscomfortReference>, now: String): CoachState {
        require(targets.isNotEmpty() && targets.distinct().size == targets.size && targets.map { it.area.areaKey() }.distinct().size == 1) { "Confirm a distinct group for one affected area." }
        targets.forEach { target ->
            require(state.reports.any { it.id == target.reportId && it.discomfort.any { flag -> flag.area.areaRecordKey() == target.area.areaRecordKey() } }) { "A selected flag changed. Review the current reports." }
        }
        val revisions = mutableListOf<ReportRevision>()
        val reports = state.reports.map { report ->
            val areas = targets.filter { it.reportId == report.id }.map { it.area.areaRecordKey() }.toSet()
            val flags = report.discomfort.map { if (it.area.areaRecordKey() in areas) it.copy(resolved = true) else it }
            if (flags == report.discomfort) report else {
                revisions += ReportRevision(report, now); report.copy(discomfort = flags, editedAt = now)
            }
        }
        return if (revisions.isEmpty()) state else state.copy(reports = reports, reportHistory = state.reportHistory + revisions, updatedAt = now)
    }
}
