package io.github.pietvdberg.runningcoach

import org.junit.Assert.*
import org.junit.Test

class PerformanceInputTest {
    @Test fun baselineFinishingTimesPreserveSecondsAndRejectInvalidMeasurements() {
        assertEquals(1500, parsePerformance("25:00"))
        assertEquals(1515, parsePerformance("25.25"))
        assertEquals(2701, parsePerformance("45:01"))
        for (invalid in listOf("0", "NaN", "Infinity", "-1", "12:60", "999999999999:00", "1:02:03")) {
            assertThrows("Invalid baseline: $invalid", IllegalArgumentException::class.java) { parsePerformance(invalid) }
        }
    }
}
