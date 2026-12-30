package com.tommasoberlose.anotherwidget.helpers

import com.tommasoberlose.anotherwidget.R
import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherHelperTest {
    @Test
    fun whiteAndColorOutlinePacksMapDayNightAndConditions() {
        assertEquals(R.drawable.weather_outline_clear_day, WeatherHelper.getOutlineWeatherIconResource("01d", 4))
        assertEquals(R.drawable.weather_color_clear_night, WeatherHelper.getOutlineWeatherIconResource("01n", 5))
        assertEquals(R.drawable.weather_color_rain, WeatherHelper.getOutlineWeatherIconResource("10n", 5))
        assertEquals(R.drawable.weather_outline_thunder, WeatherHelper.getOutlineWeatherIconResource("11d", 4))
        assertEquals(R.drawable.weather_color_snow, WeatherHelper.getOutlineWeatherIconResource("13n", 5))
        assertEquals(null, WeatherHelper.getOutlineWeatherIconResource("unknown", 4))
    }

    @Test
    fun brightSkyConditionsMapToExistingWeatherIcons() {
        assertEquals("01d", WeatherHelper.getBrightSkyIcon("clear-day", true))
        assertEquals("01n", WeatherHelper.getBrightSkyIcon("clear-night", false))
        assertEquals("02d", WeatherHelper.getBrightSkyIcon("partly-cloudy-day", true))
        assertEquals("03n", WeatherHelper.getBrightSkyIcon("cloudy", false))
        assertEquals("10d", WeatherHelper.getBrightSkyIcon("rain", true))
        assertEquals("13n", WeatherHelper.getBrightSkyIcon("snow", false))
        assertEquals("11d", WeatherHelper.getBrightSkyIcon("thunderstorm", true))
    }

    @Test
    fun staleWeatherUnitResponsesAreRejected() {
        assertEquals(true, WeatherHelper.isWeatherUnitStillSelected("C", "C"))
        assertEquals(true, WeatherHelper.isWeatherUnitStillSelected("F", "F"))
        assertEquals(false, WeatherHelper.isWeatherUnitStillSelected("F", "C"))
        assertEquals(false, WeatherHelper.isWeatherUnitStillSelected("C", "F"))
    }

    @Test
    fun openMeteoConditionsMapToExistingWeatherIcons() {
        assertEquals("01d", WeatherHelper.getOpenMeteoIcon(0, true))
        assertEquals("50n", WeatherHelper.getOpenMeteoIcon(45, false))
        assertEquals("10d", WeatherHelper.getOpenMeteoIcon(61, true))
        assertEquals("13n", WeatherHelper.getOpenMeteoIcon(85, false))
        assertEquals("11d", WeatherHelper.getOpenMeteoIcon(95, true))
        assertEquals("d", WeatherHelper.getOpenMeteoIcon(999, true))
    }
}
