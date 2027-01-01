package com.tommasoberlose.anotherwidget.receivers

import com.tommasoberlose.anotherwidget.utils.setExactIfAllowed
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.tommasoberlose.anotherwidget.db.EventRepository
import com.tommasoberlose.anotherwidget.global.Actions
import com.tommasoberlose.anotherwidget.global.Constants
import com.tommasoberlose.anotherwidget.global.Preferences
import com.tommasoberlose.anotherwidget.helpers.*
import com.tommasoberlose.anotherwidget.models.Event
import com.tommasoberlose.anotherwidget.ui.widgets.MainWidget


class UpdatesReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_LOCALE_CHANGED,
            Intent.ACTION_DATE_CHANGED,
            Actions.ACTION_CALENDAR_UPDATE -> {
                ActiveNotificationsHelper.clearLastNotification(context)
                MediaPlayerHelper.updatePlayingMediaInfo(context)
                CalendarHelper.updateEventList(context)
                // Android forgets these on restart, so set them up again.
                GreetingsHelper.toggleGreetings(context)
                if (Preferences.showEvents) CalendarHelper.setEventUpdatesAndroidN(context)
            }

            "com.sec.android.widgetapp.APPWIDGET_RESIZE",
            AlarmManager.ACTION_NEXT_ALARM_CLOCK_CHANGED,
            Actions.ACTION_ALARM_UPDATE,
            Actions.ACTION_TIME_UPDATE -> {
                MainWidget.updateWidget(context)
                if (intent.hasExtra(EVENT_ID)) {
                    setUpdates(context, intent.getLongExtra(EVENT_ID, -1))
                }
            }

            Actions.ACTION_CLEAR_NOTIFICATION -> {
                ActiveNotificationsHelper.clearLastNotification(context)
                MainWidget.updateWidget(context)
            }
            Actions.ACTION_UPDATE_GREETINGS -> {
                MainWidget.updateWidget(context)
            }

            Actions.ACTION_REFRESH -> {
                CalendarHelper.updateEventList(context)
                MediaPlayerHelper.updatePlayingMediaInfo(context)
                WeatherReceiver.refreshNow(context)
            }
        }
    }

    companion object {
        const val EVENT_ID = "EVENT_ID"

        fun setUpdates(context: Context, eventId: Long? = null) {
            val eventRepository = EventRepository(context)
            if (eventId == null) {
                removeUpdates(context)

                eventRepository.getFutureEvents().forEach { event ->
                    setEventUpdate(context, event)
                }
            } else {
                val event = eventRepository.getEventByEventId(eventId)
                if (event != null) {
                    setEventUpdate(context, event)
                }
            }
            eventRepository.close()
        }

        private fun setEventUpdate(context: Context, event: Event) {
            val window = 60 * 1000L * when (Preferences.showUntil) {
                0 -> 60 * 3
                1 -> 60 * 6
                2 -> 60 * 12
                3 -> 60 * 24
                4 -> 60 * 24 * 3
                5 -> 60 * 24 * 7
                6 -> 30
                7 -> 60
                else -> 60 * 6
            }
            val minuteMarks = when (Preferences.widgetUpdateFrequency) {
                Constants.WidgetUpdateFrequency.DEFAULT.rawValue -> listOf(50, 30, 15)
                Constants.WidgetUpdateFrequency.HIGH.rawValue -> (5..55 step 5).toList()
                else -> emptyList()
            }
            val time = EventAlarmTimes.next(System.currentTimeMillis(), event.startDate, event.endDate, window, minuteMarks) ?: return

            (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).setExactIfAllowed(
                AlarmManager.RTC,
                time,
                eventIntent(context, event.eventID)
            )
        }

        private fun eventIntent(context: Context, eventId: Long): PendingIntent = PendingIntent.getBroadcast(
            context,
            eventId.toInt(),
            Intent(context, UpdatesReceiver::class.java).apply {
                action = Actions.ACTION_TIME_UPDATE
                putExtra(EVENT_ID, eventId)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        fun removeUpdates(context: Context) {
            with(context.getSystemService(Context.ALARM_SERVICE) as AlarmManager) {
                val eventRepository = EventRepository(context)
                eventRepository.getFutureEvents().forEach {
                    cancel(eventIntent(context, it.eventID))
                }
                eventRepository.close()
            }
        }
    }
}
