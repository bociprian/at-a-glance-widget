package com.tommasoberlose.anotherwidget.services

import android.Manifest
import android.content.Context
import com.tommasoberlose.anotherwidget.db.EventRepository
import com.tommasoberlose.anotherwidget.global.Preferences
import com.tommasoberlose.anotherwidget.helpers.CalendarHelper
import com.tommasoberlose.anotherwidget.helpers.CalendarHelper.applyFilters
import com.tommasoberlose.anotherwidget.helpers.CalendarHelper.sortEvents
import com.tommasoberlose.anotherwidget.models.Event
import com.tommasoberlose.anotherwidget.receivers.UpdatesReceiver
import com.tommasoberlose.anotherwidget.ui.fragments.MainFragment
import com.tommasoberlose.anotherwidget.ui.widgets.MainWidget
import com.tommasoberlose.anotherwidget.utils.checkGrantedPermission
import kotlinx.coroutines.Dispatchers
import de.derteufel.providers.android.calendar.CalendarProvider
import org.greenrobot.eventbus.EventBus
import java.util.*
import kotlin.collections.ArrayList
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import kotlinx.coroutines.withContext

/** Reloads calendar events. Runs through WorkManager, so no foreground service is needed. */
class UpdateCalendarWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        update(applicationContext)
        Result.success()
    }

    // Not a suspend function: Realm instances must be used and closed on one thread.
    private fun update(context: Context) {
        val eventRepository = EventRepository(context)
        if (Preferences.showEvents) {
            val eventList = ArrayList<Event>()

            val now = Calendar.getInstance()
            val begin = Calendar.getInstance().apply {
                set(Calendar.MILLISECOND, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.HOUR_OF_DAY, 0)
            }
            val limit = Calendar.getInstance().apply {
                when (Preferences.showUntil) {
                    0 -> add(Calendar.HOUR, 3)
                    1 -> add(Calendar.HOUR, 6)
                    2 -> add(Calendar.HOUR, 12)
                    3 -> add(Calendar.DAY_OF_MONTH, 1)
                    4 -> add(Calendar.DAY_OF_MONTH, 3)
                    5 -> add(Calendar.DAY_OF_MONTH, 7)
                    6 -> add(Calendar.MINUTE, 30)
                    7 -> add(Calendar.HOUR, 1)
                    else -> add(Calendar.HOUR, 6)
                }
            }

            if (!context.checkGrantedPermission(
                    Manifest.permission.READ_CALENDAR
                )
            ) {
                eventRepository.resetNextEventData()
            } else {
                try {
                    val provider = CalendarProvider(context)
                    val data = provider.getInstances(begin.timeInMillis, limit.timeInMillis)
                    if (data != null) {
                        val instances = data.list
                        for (instance in instances) {
                            if (instance == null) {
                                continue
                            }

                            try {
                                val e = provider.getEvent(instance.eventId)
                                if (e != null && !e.deleted && instance.begin <= limit.timeInMillis && now.timeInMillis < instance.end && !CalendarHelper.getFilteredCalendarIdList()
                                        .contains(e.calendarId)
                                ) {
                                    if (e.allDay) {
                                        val start = Calendar.getInstance()
                                        start.timeInMillis = instance.begin
                                        val end = Calendar.getInstance()
                                        end.timeInMillis = instance.end
                                        instance.begin =
                                            start.timeInMillis - start.timeZone.getOffset(start.timeInMillis)
                                        instance.end =
                                            end.timeInMillis - end.timeZone.getOffset(end.timeInMillis)
                                    }

                                    // Check all day events
                                    val startDate = Calendar.getInstance()
                                    startDate.timeInMillis = instance.begin
                                    val endDate = Calendar.getInstance()
                                    endDate.timeInMillis = instance.end

                                    val isAllDay = e.allDay || (
                                            startDate.get(Calendar.MILLISECOND) == 0
                                                    && startDate.get(Calendar.SECOND) == 0
                                                    && startDate.get(Calendar.MINUTE) == 0
                                                    && startDate.get(Calendar.HOUR_OF_DAY) == 0
                                                    && endDate.get(Calendar.MILLISECOND) == 0
                                                    && endDate.get(Calendar.SECOND) == 0
                                                    && endDate.get(Calendar.MINUTE) == 0
                                                    && endDate.get(Calendar.HOUR_OF_DAY) == 0
                                            )

                                    eventList.add(
                                        Event(
                                            id = instance.id,
                                            eventID = e.id,
                                            title = e.title ?: "",
                                            startDate = instance.begin,
                                            endDate = instance.end,
                                            calendarID = e.calendarId.toInt(),
                                            allDay = isAllDay,
                                            address = e.eventLocation ?: "",
                                            selfAttendeeStatus = e.selfAttendeeStatus?.toInt()
                                                ?: -1,
                                            availability = e.availability
                                        )
                                    )
                                }
                            } catch (ignored: Exception) {
                            }
                        }
                    }

                    val sortedEvents = eventList.sortEvents()
                    val filteredEventList = sortedEvents
                        .applyFilters()

                    if (filteredEventList.isEmpty()) {
                        eventRepository.resetNextEventData()
                        eventRepository.clearEvents()
                    } else {
                        eventRepository.saveEvents(
                            sortedEvents
                        )
                        val selectedEvent = filteredEventList.firstOrNull {
                            it.eventID == Preferences.nextEventId
                        } ?: filteredEventList.first()
                        eventRepository.saveNextEventData(selectedEvent)
                    }
                } catch (ignored: java.lang.Exception) {

                }
            }
        } else {
            eventRepository.resetNextEventData()
        }

        UpdatesReceiver.setUpdates(context)
        MainWidget.updateWidget(context)

        EventBus.getDefault().post(MainFragment.UpdateUiMessageEvent())
        eventRepository.close()
    }

    companion object {
        fun enqueue(context: Context) {
            WorkManager.getInstance(context).enqueueUniqueWork(
                "calendar-update",
                ExistingWorkPolicy.REPLACE,
                OneTimeWorkRequestBuilder<UpdateCalendarWorker>().build()
            )
        }
    }
}
