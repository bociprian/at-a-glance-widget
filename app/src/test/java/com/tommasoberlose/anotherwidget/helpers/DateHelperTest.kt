package com.tommasoberlose.anotherwidget.helpers

import org.junit.Assert.assertEquals
import org.junit.Test

class DateHelperTest {
    @Test
    fun upcomingAllDayEventUsesItsStartDateEvenAcrossYearBoundary() {
        val today = 1_735_689_600_000L // 2025-01-01 UTC
        val nextYear = 1_767_225_600_000L // 2026-01-01 UTC

        assertEquals(nextYear, DateHelper.getAllDayEventDisplayTimestamp(today, nextYear))
    }

    @Test
    fun ongoingAllDayEventUsesTodayAfterItHasStarted() {
        val eventStart = 1_735_603_200_000L // 2024-12-31 UTC
        val today = 1_735_689_600_000L // 2025-01-01 UTC

        assertEquals(today, DateHelper.getAllDayEventDisplayTimestamp(today, eventStart))
    }
}
