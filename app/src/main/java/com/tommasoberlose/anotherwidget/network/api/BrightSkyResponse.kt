package com.tommasoberlose.anotherwidget.network.api

data class BrightSkyResponse(
    val weather: List<WeatherRecord>?
) {
    data class WeatherRecord(
        val timestamp: String,
        val temperature: Double?,
        val icon: String?
    )
}
