package com.tommasoberlose.anotherwidget.utils

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class LocaleMeasurementTest {
    @Test
    fun automaticTemperatureUnitsFollowSystemRegion() {
        assertFalse(Locale("en", "US").isMetric())
        assertTrue(Locale("en", "GB").isMetric())
        assertTrue(Locale("de", "DE").isMetric())
        assertFalse(Locale("my", "MM").isMetric())
    }
}
