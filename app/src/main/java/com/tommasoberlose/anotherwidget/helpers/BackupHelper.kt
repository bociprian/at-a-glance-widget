package com.tommasoberlose.anotherwidget.helpers

import android.content.Context
import android.net.Uri
import com.tommasoberlose.anotherwidget.global.Preferences
import org.json.JSONObject

/** Saves the widget settings to a JSON file chosen by the user, and reads them back. */
object BackupHelper {

    private const val APP_ID = "at-a-glance-widget"
    private const val FORMAT_VERSION = 1

    // Secrets, cached data and state that belongs to this phone only.
    private val excludedKeys = setOf(
        // API keys
        "PREF_WEATHER_PROVIDER_API_KEY", "weatherProviderApiHere", "weatherProviderApiWeatherApi",
        "weatherProviderApiWeatherBit", "weatherProviderApiAccuweather",
        // Cached weather
        "PREF_WEATHER_ICON", "PREF_WEATHER_TEMP", "PREF_WEATHER_REAL_TEMP_UNIT",
        "PREF_WEATHER_PRECIPITATION_TYPE", "PREF_WEATHER_PRECIPITATION_MINUTES",
        "weatherProviderError", "weatherProviderLocationError",
        "PREF_YR_LAST_REQUEST_AT", "PREF_YR_LAST_REQUEST_LOCATION",
        // Cached events, notifications, music and device state
        "PREF_NEXT_EVENT_ID", "PREF_NEXT_EVENT_NAME", "PREF_NEXT_EVENT_START_DATE",
        "PREF_NEXT_EVENT_ALL_DAY", "PREF_NEXT_EVENT_LOCATION", "PREF_NEXT_EVENT_END_DATE",
        "PREF_NEXT_EVENT_CALENDAR_ID",
        "lastNotificationId", "lastNotificationTitle", "lastNotificationIcon", "lastNotificationPackage",
        "mediaPlayerTitle", "mediaPlayerAlbum", "mediaPlayerArtist", "mediaPlayerPackage",
        "isBatteryLevelLow", "isCharging", "googleFitSteps", "installedIntegrations"
    )

    fun export(context: Context, uri: Uri) {
        val settings = JSONObject()
        Preferences.preferences.all.forEach { (key, value) ->
            if (key in excludedKeys) return@forEach
            val type = when (value) {
                is Boolean -> "boolean"
                is Int -> "int"
                is Long -> "long"
                is Float -> "float"
                is String -> "string"
                else -> return@forEach
            }
            settings.put(key, JSONObject().put("type", type).put("value", value))
        }
        val backup = JSONObject()
            .put("app", APP_ID)
            .put("version", FORMAT_VERSION)
            .put("settings", settings)

        context.contentResolver.openOutputStream(uri, "wt")!!.bufferedWriter().use {
            it.write(backup.toString(2))
        }
    }

    /** Throws if the file is not a valid backup. Nothing is changed in that case. */
    fun restore(context: Context, uri: Uri) {
        val text = context.contentResolver.openInputStream(uri)!!.bufferedReader().use { it.readText() }
        val backup = JSONObject(text)
        require(backup.getString("app") == APP_ID) { "Not a backup of this app" }
        require(backup.getInt("version") == FORMAT_VERSION) { "Unsupported backup version" }

        // Read and check everything before touching the current settings.
        val settings = backup.getJSONObject("settings")
        val current = Preferences.preferences.all
        val values = mutableMapOf<String, Any>()
        settings.keys().forEach { key ->
            if (key in excludedKeys) return@forEach
            val entry = settings.getJSONObject(key)
            val value: Any = when (entry.getString("type")) {
                "boolean" -> entry.getBoolean("value")
                "int" -> entry.getInt("value")
                "long" -> entry.getLong("value")
                "float" -> entry.getDouble("value").toFloat()
                "string" -> entry.getString("value")
                else -> throw IllegalArgumentException("Unknown setting type")
            }
            val old = current[key]
            require(old == null || old.javaClass == value.javaClass) { "Wrong type for $key" }
            values[key] = value
        }

        val editor = Preferences.preferences.edit()
        // Settings missing from the backup go back to their defaults.
        current.keys.filterNot { it in excludedKeys }.forEach { editor.remove(it) }
        values.forEach { (key, value) ->
            when (value) {
                is Boolean -> editor.putBoolean(key, value)
                is Int -> editor.putInt(key, value)
                is Long -> editor.putLong(key, value)
                is Float -> editor.putFloat(key, value)
                is String -> editor.putString(key, value)
            }
        }
        editor.commit()
    }
}
