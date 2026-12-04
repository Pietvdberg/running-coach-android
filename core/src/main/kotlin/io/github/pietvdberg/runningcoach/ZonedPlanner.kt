package io.github.pietvdberg.runningcoach

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

internal object ZonedPlanner {
    fun generate(goal: Goal, profile: RunnerProfile, today: LocalDate): Pair<TrainingBlock, List<Workout>> {
        val start = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY))
        val paces = profile.performances.maxByOrNull { it.distanceMetres }?.let(ZonedPaces::fromPerformance)
        val weeklyBudget = if (paces != null) profile.weeklyKm?.let {
            it * (paces.easy.fasterMinutesPerKm + paces.easy.slowerMinutesPerKm) / 2 * 60
        } else null
        val introductory = paces == null || profile.weeklyKm == null || (weeklyBudget != null && weeklyBudget < 75 * 60)
        val introductoryReason = when {
            paces == null -> "No performance baseline is known."
            profile.weeklyKm == null -> "Current weekly volume is unknown; your measured performance is retained."
            else -> "Current weekly volume is below the introductory threshold."
        }
        val defaultWeeks = if (introductory) 8 else when (goal.distance) {
            GoalDistance.FIVE_K -> 10
            GoalDistance.TEN_K -> 12
            GoalDistance.HALF_MARATHON -> 14
        }
        val weeks = goal.deadline?.let { deadline ->
            val available = (ChronoUnit.DAYS.between(start, LocalDate.parse(deadline)) + 1) / 7
            require(available >= 4) { "A supported block needs at least four weeks. Choose a later date or a flexible timeline." }
            minOf(defaultWeeks.toLong(), available).toInt()
        } ?: defaultWeeks
        require(weeks >= 4) {
            "A supported block needs at least four weeks. Choose a later date or a flexible timeline."
        }
        val days = introductoryDays(profile)
        val block = TrainingBlock(startDate = start.toString(), endDate = start.plusWeeks(weeks.toLong()).minusDays(1).toString(),
            description = "Provisional ${if (introductory) "walk/run" else goal.distance.label} block. Its completion window is not a prediction of goal achievement." +
                if (paces != null && ZonedPaces.goalDemand(goal, paces) > 1.15)
                    " Zoned's provisional model flags a large gap from current performance. Consider a slower target or a longer timeline; this is a source heuristic, not a finding of physiological impossibility. Training starts from current fitness."
                else "",
            sourceCommit = ZonedCatalogue.revision, goal = goal)
        if (!introductory) return knownPlan(goal, profile, block, start, weeks, days, paces!!, weeklyBudget)
        val workouts = (0 until weeks).flatMap { week -> days.map { day ->
            Workout(blockId = block.id, date = start.plusWeeks(week.toLong()).plusDays(day - 1L).toString(),
                sourceId = "REC-002", title = "Walk / run introduction",
                segments = ZonedCatalogue.introductorySegments(minOf(Int.MAX_VALUE.toLong(), profile.availableMinutes.getValue(day).toLong() * 60).toInt()),
                kind = WorkoutKind.WALK_RUN, expectedRpeMin = PolicySettings.current.expectedRpe["REC-002"]?.first(), expectedRpeMax = PolicySettings.current.expectedRpe["REC-002"]?.last(),
                explanation = "Beginner pathway: $introductoryReason Expected effort is a provisional prototype setting.")
        } }
        return block to workouts
    }

    private fun knownPlan(
        goal: Goal, profile: RunnerProfile, block: TrainingBlock, start: LocalDate, weeks: Int,
        days: List<Int>, paces: TrainingPaces, weeklyBudget: Double?
    ): Pair<TrainingBlock, List<Workout>> {
        val qualityDay = days.first { it != profile.longRunDay && it != days.first() }
        var week = days.map { day ->
            var source = when {
                day == profile.longRunDay -> if (goal.distance == GoalDistance.HALF_MARATHON) "LR-013" else "LR-014"
                day == qualityDay -> "FAR-010"
                else -> "END-013"
            }
            val maximum = minOf(Int.MAX_VALUE.toLong(), profile.availableMinutes.getValue(day).toLong() * 60).toInt()
            var segments = fitSegments(ZonedCatalogue.sourceSegments(source), maximum)
            if (segments == null) {
                source = "REC-001"
                segments = fitSegments(ZonedCatalogue.sourceSegments(source), maximum)
            }
            requireNotNull(segments) { "No complete session fits ${profile.availableMinutes.getValue(day)} minutes. Add session time or choose another day." }
            val kind = when { source.startsWith("LR-") -> WorkoutKind.LONG_RUN; source.startsWith("FAR-") -> WorkoutKind.QUALITY; else -> WorkoutKind.EASY }
            Workout(blockId = block.id, date = start.plusDays(day - 1L).toString(), sourceId = source,
                title = ZonedCatalogue.title(source), segments = segments, kind = kind,
                expectedRpeMin = PolicySettings.current.expectedRpe[source]?.first(),
                expectedRpeMax = PolicySettings.current.expectedRpe[source]?.last(),
                pace = if (kind == WorkoutKind.QUALITY) paces.threshold else paces.easy,
                explanation = "Based on current reported performance, not the desired race pace. Effort ranges are provisional prototype settings.")
        }
        if (weeklyBudget != null) week = limitWeeklyDuration(week, weeklyBudget.toInt())
        val workouts = (0 until weeks).flatMap { weekIndex -> week.map { workout ->
            workout.copy(id = java.util.UUID.randomUUID().toString(), date = LocalDate.parse(workout.date).plusWeeks(weekIndex.toLong()).toString())
        } }
        return block to workouts
    }

    fun limitWeeklyDuration(workouts: List<Workout>, maximum: Int): List<Workout> = workouts
        .groupBy { LocalDate.parse(it.date).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)) }
        .values.flatMap { week ->
            val total = week.sumOf { it.durationSeconds }
            if (total <= maximum) week else {
                val fixed = week.sumOf { fixedDuration(it.segments) }
                val ratio = (maximum - fixed).toDouble() / (total - fixed)
                require(ratio > 0) { "These complete sessions cannot fit the current training level. Keep the current block or revise the goal and availability." }
                week.map { workout ->
                    val fixedPart = fixedDuration(workout.segments)
                    val target = fixedPart + ((workout.durationSeconds - fixedPart) * ratio).toInt()
                    val fitted = fitSegments(workout.segments, target)
                    requireNotNull(fitted) { "These session structures cannot fit the current training level. Keep the current block or use a beginner pathway." }
                    workout.copy(segments = fitted)
                }
            }
        }

    fun resizeWeek(workouts: List<Workout>, target: Int, profile: RunnerProfile): List<Workout>? {
        val total = workouts.sumOf { it.durationSeconds }
        if (total == 0) return workouts
        val fixed = workouts.sumOf { fixedDuration(it.segments) }
        if (target <= fixed || total <= fixed) return null
        val ratio = (target - fixed).toDouble() / (total - fixed)
        return workouts.map { workout ->
            val fixedPart = fixedDuration(workout.segments)
            val cap = (profile.availableMinutes[LocalDate.parse(workout.date).dayOfWeek.value]?.toLong() ?: 0) * 60
            val seconds = minOf(cap, fixedPart + ((workout.durationSeconds - fixedPart) * ratio).toLong()).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            val segments = fitSegments(workout.segments, seconds, allowGrowth = true) ?: return null
            workout.copy(segments = segments)
        }
    }

    private fun isFixed(segment: WorkoutSegment) = segment.phase == SegmentPhase.WARM_UP || segment.phase == SegmentPhase.COOL_DOWN
    private fun fixedDuration(segments: List<WorkoutSegment>) = segments.filter(::isFixed).sumOf { it.durationSeconds }

    private fun fitSegments(segments: List<WorkoutSegment>, maximum: Int, allowGrowth: Boolean = false): List<WorkoutSegment>? {
        val total = segments.sumOf { it.durationSeconds }
        if (total <= maximum && !allowGrowth) return segments
        val fixed = fixedDuration(segments)
        if (maximum <= fixed) return null
        val ratio = (maximum - fixed).toDouble() / (total - fixed)
        val fitted = segments.map { segment ->
            if (isFixed(segment)) segment
            else segment.copy(durationSeconds = (segment.durationSeconds * ratio).toInt())
        }
        return fitted.takeIf { it.all { segment -> segment.durationSeconds >= if (segment.phase == SegmentPhase.RECOVERY) 30 else 15 } }
    }

    private fun introductoryDays(profile: RunnerProfile): List<Int> {
        val days = profile.availableMinutes.filterValues { it >= 25 }.keys.sorted()
        for (a in days.indices) for (b in a + 1 until days.size) for (c in b + 1 until days.size) {
            val selected = listOf(days[a], days[b], days[c])
            val gaps = listOf(selected[1] - selected[0], selected[2] - selected[1], 7 + selected[0] - selected[2])
            if (profile.longRunDay in selected && gaps.all { it >= 2 }) return selected
        }
        error("Choose three spaced training days, including your preferred longer-run day, with at least 25 minutes each. Add time or choose different days.")
    }
}
