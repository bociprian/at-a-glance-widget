package com.tommasoberlose.anotherwidget.helpers

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EventAlarmTimesTest {
    private val minute = 60_000L
    private val hour = 60 * minute
    private val start = 1_800_000_000_000L
    private val end = start + hour
    private val window = 6 * hour
    private val marks = listOf(50, 30, 15)

    private fun next(now: Long) = EventAlarmTimes.next(now, start, end, window, marks)

    @Test fun waitsUntilTheEventEntersTheWindow() = assertEquals(start - window, next(start - 48 * hour))
    @Test fun stepsHourByHour() = assertEquals(start - 2 * hour, next(start - 2 * hour - 10 * minute))
    @Test fun usesMinuteMarks() = assertEquals(start - 30 * minute, next(start - 40 * minute))
    @Test fun thenStart() = assertEquals(start, next(start - 10 * minute))
    @Test fun thenEnd() = assertEquals(end, next(start))
    @Test fun stopsAfterTheEnd() = assertNull(next(end))

    @Test fun alwaysMovesForwardWithFewRedraws() {
        var now = start - 48 * hour
        var redraws = 0
        while (true) {
            val time = next(now) ?: break
            assertTrue(time > now)
            now = time
            redraws++
        }
        assertEquals(11, redraws)
    }
}
