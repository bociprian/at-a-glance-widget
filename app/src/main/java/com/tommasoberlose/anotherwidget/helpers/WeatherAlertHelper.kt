package com.tommasoberlose.anotherwidget.helpers

import android.content.Context
import com.tommasoberlose.anotherwidget.R
import com.tommasoberlose.anotherwidget.network.api.OpenMeteoResponse
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.ceil

object WeatherAlertHelper {
    data class Alert(val type: String, val minutes: Int)

    private const val MAX_LEAD_MINUTES = 6 * 60
    private const val RAIN_MM_THRESHOLD = 0.1
    private const val SNOW_CM_THRESHOLD = 0.05

    fun findNextAlert(response: OpenMeteoResponse, nowMillis: Long): Alert? {
        val zone = TimeZone.getTimeZone(response.timezone?.takeIf { it.isNotBlank() } ?: "UTC")
        val short = response.minutely15
        if (short?.time != null && short.precipitation != null && short.snowfall != null) {
            findInSeries(short.time, short.precipitation, short.snowfall, 15, zone, nowMillis, precipitationIncludesSnow = true)?.let { return it }
        }
        val hourly = response.hourly ?: return null
        val times = hourly.time ?: return null
        val snow = hourly.snowfall ?: return null
        val rain = hourly.rain ?: hourly.precipitation ?: return null
        return findInSeries(times, rain, snow, 60, zone, nowMillis, precipitationIncludesSnow = hourly.rain == null)
    }

    private fun findInSeries(
        times: List<String>, precipitation: List<Double>, snowfall: List<Double>,
        stepMinutes: Int, zone: TimeZone, nowMillis: Long,
        precipitationIncludesSnow: Boolean
    ): Alert? {
        val formatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US).apply {
            timeZone = zone
            isLenient = false
        }
        val count = minOf(times.size, precipitation.size, snowfall.size)
        for (i in 0 until count) {
            val intervalStart = try { formatter.parse(times[i])?.time ?: continue } catch (_: Exception) { continue }
            val intervalEnd = intervalStart + stepMinutes * 60_000L
            if (intervalEnd <= nowMillis) continue
            val delayMinutes = if (intervalStart <= nowMillis) 0 else ceil((intervalStart - nowMillis) / 60_000.0).toInt()
            if (delayMinutes > MAX_LEAD_MINUTES) break
            val snowAmount = snowfall[i]
            val rainAmount = if (precipitationIncludesSnow) (precipitation[i] - snowAmount * (10.0 / 7.0)).coerceAtLeast(0.0) else precipitation[i]
            val hasRain = rainAmount >= RAIN_MM_THRESHOLD
            val hasSnow = snowAmount >= SNOW_CM_THRESHOLD
            if (hasRain || hasSnow) {
                val type = when {
                    hasRain && hasSnow -> "MIXED"
                    hasSnow -> "SNOW"
                    else -> "RAIN"
                }
                val roundedMinutes = if (delayMinutes == 0) 0 else ((delayMinutes + 14) / 15) * 15
                return Alert(type, roundedMinutes)
            }
        }
        return null
    }

    fun getAlertText(context: Context, type: String, minutes: Int): String {
        val label = context.getString(when (type) {
            "SNOW" -> R.string.weather_alert_snow
            "MIXED" -> R.string.weather_alert_mixed
            else -> R.string.weather_alert_rain
        })
        return when {
            minutes <= 0 -> context.getString(R.string.weather_alert_now, label)
            minutes < 60 -> context.getString(R.string.weather_alert_in_minutes, label, minutes)
            minutes % 60 == 0 -> context.getString(R.string.weather_alert_in_hours, label, minutes / 60)
            else -> context.getString(R.string.weather_alert_in_hours_minutes, label, minutes / 60, minutes % 60)
        }
    }
}
