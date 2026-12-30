package com.tommasoberlose.anotherwidget.network.api

import com.google.gson.annotations.SerializedName

data class OpenMeteoResponse(
    val current: Current?,
    val timezone: String?,
    @SerializedName("minutely_15") val minutely15: Minutely15?,
    val hourly: Hourly?
) {
    data class Minutely15(
        val time: List<String>?,
        val precipitation: List<Double>?,
        val snowfall: List<Double>?
    )

    data class Hourly(
        val time: List<String>?,
        val precipitation: List<Double>?,
        val rain: List<Double>?,
        val snowfall: List<Double>?
    )
    data class Current(
        @SerializedName("temperature_2m") val temperature: Double,
        @SerializedName("weather_code") val weatherCode: Int,
        @SerializedName("is_day") val isDay: Int
    )
}
