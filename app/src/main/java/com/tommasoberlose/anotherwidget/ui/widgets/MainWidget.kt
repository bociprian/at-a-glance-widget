package com.tommasoberlose.anotherwidget.ui.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Resources
import android.graphics.Typeface
import android.os.Bundle
import android.widget.RemoteViews
import androidx.viewbinding.ViewBinding
import com.tommasoberlose.anotherwidget.R
import com.tommasoberlose.anotherwidget.global.Constants
import com.tommasoberlose.anotherwidget.global.Preferences
import com.tommasoberlose.anotherwidget.helpers.*
import com.tommasoberlose.anotherwidget.receivers.*
import com.tommasoberlose.anotherwidget.utils.isDarkTheme
import com.tommasoberlose.anotherwidget.utils.toPixel
import java.lang.Exception
import kotlin.math.min


class MainWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onAppWidgetOptionsChanged(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int, newOptions: Bundle?) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        updateAppWidget(context, appWidgetManager, appWidgetId)
    }

    override fun onEnabled(context: Context) {
        CalendarHelper.updateEventList(context)
        WeatherReceiver.setUpdates(context)
        MediaPlayerHelper.updatePlayingMediaInfo(context)

        if (Preferences.showEvents) {
            CalendarHelper.setEventUpdatesAndroidN(context)
        } else {
            CalendarHelper.removeEventUpdatesAndroidN(context)
        }
    }

    override fun onDisabled(context: Context) {
        if (getWidgetCount(context) == 0) {
            UpdatesReceiver.removeUpdates(context)
            WeatherReceiver.removeUpdates(context)
        }
    }

    companion object {

        fun updateWidget(context: Context) {
            context.sendBroadcast(IntentHelper.getWidgetUpdateIntent(context))
        }

        internal fun updateWidgets(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val widgetIds = appWidgetManager.getAppWidgetIds(ComponentName(context, MainWidget::class.java))
            widgetIds.forEach { updateAppWidget(context, appWidgetManager, it) }
        }

        private fun createDateFallbackRemoteViews(context: Context, appWidgetId: Int): RemoteViews {
            val layout = when (Preferences.widgetAlign) {
                Constants.WidgetAlign.LEFT.rawValue -> R.layout.left_aligned_widget_sans
                Constants.WidgetAlign.RIGHT.rawValue -> R.layout.right_aligned_widget_sans
                else -> R.layout.the_widget_sans
            }
            val views = RemoteViews(context.packageName, layout)
            views.setInt(
                R.id.widget_shape_background,
                "setColorFilter",
                ColorHelper.getBackgroundColorRgb(context.isDarkTheme())
            )
            views.setInt(
                R.id.widget_shape_background,
                "setImageAlpha",
                ColorHelper.getBackgroundAlpha(context.isDarkTheme())
            )
            WidgetHelper.setDateFallback(
                context,
                views,
                DateHelper.getDateText(context, java.util.Calendar.getInstance()),
                visible = true
            )
            views.setOnClickPendingIntent(
                R.id.widget_shape_background,
                PendingIntent.getBroadcast(
                    context,
                    appWidgetId,
                    IntentHelper.getWidgetUpdateIntent(context),
                    (PendingIntent.FLAG_UPDATE_CURRENT) or PendingIntent.FLAG_IMMUTABLE
                )
            )
            views.setOnClickPendingIntent(
                R.id.date_fallback,
                PendingIntent.getActivity(
                    context,
                    appWidgetId,
                    IntentHelper.getCalendarIntent(context),
                    (PendingIntent.FLAG_UPDATE_CURRENT) or PendingIntent.FLAG_IMMUTABLE
                )
            )
            return ClockWidget(context).updateClockView(views, appWidgetId)
        }

        fun getWidgetCount(context: Context): Int {
            val widgetManager = AppWidgetManager.getInstance(context)
            val widgetComponent = ComponentName(context, MainWidget::class.java)
            return widgetManager.getAppWidgetIds(widgetComponent).size
        }

        internal fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager,
                                     appWidgetId: Int) {
            val displayMetrics = Resources.getSystem().displayMetrics
            val width = displayMetrics.widthPixels
            val height = displayMetrics.heightPixels

            val dimensions = WidgetHelper.WidgetSizeProvider(context, appWidgetManager).getWidgetsSize(appWidgetId)
            val maxRenderWidth = (min(width, height) - 16.toPixel(context)).coerceAtLeast(1)
            val requestedRenderWidth = dimensions.first - 8.toPixel(context)
            // Lawnchair can momentarily report zero widget options after an app update. Never
            // pass that through to BitmapHelper, which would render a one-pixel transparent view.
            val renderWidth = if (requestedRenderWidth > 0) min(requestedRenderWidth, maxRenderWidth) else maxRenderWidth

            WidgetHelper.runWithCustomTypeface(context) {
                val views = when (Preferences.widgetAlign) {
                    Constants.WidgetAlign.LEFT.rawValue -> AlignedWidget(context).generateWidget(appWidgetId, renderWidth, it)
                    Constants.WidgetAlign.RIGHT.rawValue -> AlignedWidget(context, rightAligned = true).generateWidget(appWidgetId, renderWidth, it)
                    else -> StandardWidget(context).generateWidget(appWidgetId, renderWidth, it)
                }
                try {
                    val safeViews = views ?: createDateFallbackRemoteViews(context, appWidgetId)
                    appWidgetManager.updateAppWidget(appWidgetId, safeViews)
                } catch (ex: Exception) {
                    ex.printStackTrace()
                }
            }
        }

        fun getWidgetView(context: Context, typeface: Typeface?): ViewBinding? {
            return when (Preferences.widgetAlign) {
                Constants.WidgetAlign.LEFT.rawValue -> AlignedWidget(context).generateWidgetView(typeface)
                Constants.WidgetAlign.RIGHT.rawValue -> AlignedWidget(context, rightAligned = true).generateWidgetView(typeface)
                else -> StandardWidget(context).generateWidgetView(typeface)
            }
        }
    }
}

