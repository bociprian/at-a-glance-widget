package com.tommasoberlose.anotherwidget.receivers

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.tommasoberlose.anotherwidget.global.Actions
import com.tommasoberlose.anotherwidget.global.Preferences
import com.tommasoberlose.anotherwidget.services.UpdateWeatherWorker
import java.util.concurrent.TimeUnit


class WeatherReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_LOCALE_CHANGED,
            Intent.ACTION_TIME_CHANGED -> setUpdates(context)

            Actions.ACTION_WEATHER_UPDATE -> refreshNow(context)
        }
    }

    companion object {
        private const val PERIODIC_WORK = "weather-periodic"
        private const val ONCE_WORK = "weather-now"

        private val networkRequired
            get() = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()

        fun setUpdates(context: Context) {
            if (!Preferences.showWeather) {
                removeUpdates(context)
                return
            }
            cancelOldAlarms(context)

            val minutes = when (Preferences.weatherRefreshPeriod) {
                0 -> 30L
                1 -> 60L
                2 -> 60L * 3
                3 -> 60L * 6
                4 -> 60L * 12
                5 -> 60L * 24
                else -> 60L
            }
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                PERIODIC_WORK,
                ExistingPeriodicWorkPolicy.UPDATE,
                PeriodicWorkRequestBuilder<UpdateWeatherWorker>(minutes, TimeUnit.MINUTES)
                    .setConstraints(networkRequired)
                    .build()
            )
            refreshNow(context)
        }

        fun refreshNow(context: Context) {
            WorkManager.getInstance(context).enqueueUniqueWork(
                ONCE_WORK,
                ExistingWorkPolicy.REPLACE,
                OneTimeWorkRequestBuilder<UpdateWeatherWorker>()
                    .setConstraints(networkRequired)
                    .build()
            )
        }

        fun removeUpdates(context: Context) {
            cancelOldAlarms(context)
            with(WorkManager.getInstance(context)) {
                cancelUniqueWork(PERIODIC_WORK)
                cancelUniqueWork(ONCE_WORK)
            }
        }

        /** Earlier versions scheduled weather with alarms. Clear any that are still pending. */
        private fun cancelOldAlarms(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            listOf(0, 10, 20, 30).forEach {
                alarmManager.cancel(PendingIntent.getBroadcast(context, it, Intent(context, WeatherReceiver::class.java).apply { action = Actions.ACTION_WEATHER_UPDATE }, PendingIntent.FLAG_IMMUTABLE))
            }
        }
    }
}
