package com.tommasoberlose.anotherwidget.helpers

import com.tommasoberlose.anotherwidget.network.api.OpenMeteoResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class WeatherAlertHelperTest {
    private val now = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.parse("2026-12-29T10:00")!!.time

    @Test
    fun findsRainAtNextQuarterHour() {
        val response = response(
            times = listOf("2026-12-29T10:00", "2026-12-29T10:15", "2026-12-29T10:30"),
            precipitation = listOf(0.0, 0.2, 0.2),
            snowfall = listOf(0.0, 0.0, 0.0)
        )
        assertEquals(WeatherAlertHelper.Alert("RAIN", 15), WeatherAlertHelper.findNextAlert(response, now))
    }

    @Test
    fun distinguishesSnowFromRainUsingSnowWaterEquivalent() {
        val response = response(
            times = listOf("2026-12-29T10:00", "2026-12-29T10:15"),
            precipitation = listOf(0.0, 0.2),
            snowfall = listOf(0.0, 0.2)
        )
        assertEquals(WeatherAlertHelper.Alert("SNOW", 15), WeatherAlertHelper.findNextAlert(response, now))
    }

    @Test
    fun forecastsMixedPrecipitationAndHourlyFallback() {
        val mixed = response(
            times = listOf("2026-12-29T10:00", "2026-12-29T10:15"),
            precipitation = listOf(0.0, 1.0),
            snowfall = listOf(0.0, 0.2)
        )
        assertEquals(WeatherAlertHelper.Alert("MIXED", 15), WeatherAlertHelper.findNextAlert(mixed, now))

        val hourly = OpenMeteoResponse(
            current = null,
            timezone = "UTC",
            minutely15 = null,
            hourly = OpenMeteoResponse.Hourly(
                time = listOf("2026-12-29T10:00", "2026-12-29T11:00"),
                precipitation = listOf(0.0, 0.0),
                rain = listOf(0.0, 0.5),
                snowfall = listOf(0.0, 0.0)
            )
        )
        assertEquals(WeatherAlertHelper.Alert("RAIN", 60), WeatherAlertHelper.findNextAlert(hourly, now))
    }

    @Test
    fun ignoresTraceAndPrecipitationBeyondSixHours() {
        val trace = response(
            times = listOf("2026-12-29T10:15"),
            precipitation = listOf(0.03),
            snowfall = listOf(0.0)
        )
        assertNull(WeatherAlertHelper.findNextAlert(trace, now))

        val late = response(
            times = listOf("2026-12-29T16:15"),
            precipitation = listOf(0.5),
            snowfall = listOf(0.0)
        )
        assertNull(WeatherAlertHelper.findNextAlert(late, now))
    }

    private fun response(
        times: List<String>,
        precipitation: List<Double>,
        snowfall: List<Double>
    ) = OpenMeteoResponse(
        current = null,
        timezone = "UTC",
        minutely15 = OpenMeteoResponse.Minutely15(times, precipitation, snowfall),
        hourly = null
    )
}
