package io.github.pietvdberg.runningcoach

import kotlinx.serialization.json.*

/** Pinned bundled data; this adapter performs no runtime network requests. */
internal object ZonedCatalogue {
    private val data: JsonObject by lazy {
        val stream = checkNotNull(javaClass.getResourceAsStream("/zoned/workouts.json")) {
            "The bundled training catalogue is unavailable."
        }
        Json.parseToJsonElement(stream.bufferedReader().use { it.readText() }).jsonObject
    }
    val ids: Set<String> get() = data.getValue("templates").jsonArray.map { it.jsonObject.getValue("id").jsonPrimitive.content }.toSet()
    val revision: String get() = data.getValue("sourceCommit").jsonPrimitive.content

    fun template(id: String): JsonObject = data.getValue("templates").jsonArray
        .map { it.jsonObject }.first { it.getValue("id").jsonPrimitive.content == id }

    fun introductorySegments(maxSeconds: Int): List<WorkoutSegment> {
        val recipe = template("REC-002")
        val warm = segments(recipe, "warmupStructure", SegmentPhase.WARM_UP)
        val cool = segments(recipe, "cooldownStructure", SegmentPhase.COOL_DOWN)
        val main = recipe.getValue("mainSetStructure").jsonArray.single().jsonObject
        val description = main.getValue("descriptionEn").jsonPrimitive.content
        val pattern = checkNotNull(Regex("Alternating\\s+(\\d+)min.*?/\\s*(\\d+)min", RegexOption.IGNORE_CASE).find(description))
        val jogSeconds = pattern.groupValues[1].toInt() * 60
        val walkSeconds = pattern.groupValues[2].toInt() * 60
        val cycle = jogSeconds + walkSeconds
        val fixed = (warm + cool).sumOf { it.durationSeconds }
        val originalCycles = main.getValue("durationSec").jsonPrimitive.int / cycle
        val count = minOf(originalCycles, (maxSeconds - fixed) / cycle)
        val minimum = recipe.getValue("typicalDuration").jsonObject.getValue("min").jsonPrimitive.int * 60
        require(count > 0 && fixed + count * cycle >= minimum) {
            "This walk/run session needs at least ${minimum / 60} minutes, including warm-up and cooldown."
        }
        val repetitions = (1..count).flatMap {
            listOf(WorkoutSegment("Jog easily", jogSeconds, SegmentPhase.MAIN),
                WorkoutSegment("Walk", walkSeconds, SegmentPhase.RECOVERY))
        }
        return warm + repetitions + cool
    }

    fun sourceSegments(id: String): List<WorkoutSegment> {
        val recipe = template(id)
        return segments(recipe, "warmupStructure", SegmentPhase.WARM_UP) +
            expand(recipe.getValue("mainSetStructure").jsonArray) +
            segments(recipe, "cooldownStructure", SegmentPhase.COOL_DOWN)
    }

    fun title(id: String): String = template(id).getValue("nameEn").jsonPrimitive.content

    private fun expand(entries: JsonArray): List<WorkoutSegment> = entries.flatMap { entry ->
        val part = entry.jsonObject
        if (part.getValue("kind").jsonPrimitive.content == "repeat") {
            val count = part.getValue("count").jsonPrimitive.int
            (0 until count).flatMap { repetition ->
                expand(part.getValue("steps").jsonArray) +
                    if (repetition < count - 1) expand(part["between"]?.jsonArray ?: JsonArray(emptyList())) else emptyList()
            }
        } else {
            val description = part.getValue("descriptionEn").jsonPrimitive.content
                .replace(Regex("^\\d+\\s*(?:s|sec|seconds|min|minutes)\\s*", RegexOption.IGNORE_CASE), "")
            listOf(WorkoutSegment(description, part.getValue("durationSec").jsonPrimitive.int,
                if (part["role"]?.jsonPrimitive?.content == "recovery") SegmentPhase.RECOVERY else SegmentPhase.MAIN))
        }
    }

    private fun segments(recipe: JsonObject, key: String, phase: SegmentPhase): List<WorkoutSegment> =
        recipe[key]?.jsonArray.orEmpty().map { entry ->
            val part = entry.jsonObject
            WorkoutSegment(part.getValue("descriptionEn").jsonPrimitive.content,
                part.getValue("durationSec").jsonPrimitive.int, phase)
        }
}
