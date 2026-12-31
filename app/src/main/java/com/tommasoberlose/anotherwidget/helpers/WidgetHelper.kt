package com.tommasoberlose.anotherwidget.helpers

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.res.Configuration.ORIENTATION_PORTRAIT
import android.graphics.Typeface
import android.util.TypedValue
import android.view.View
import android.widget.LinearLayout
import android.widget.RemoteViews
import android.widget.TextView
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.util.Log
import androidx.core.provider.FontRequest
import androidx.core.provider.FontsContractCompat
import com.tommasoberlose.anotherwidget.R
import com.tommasoberlose.anotherwidget.db.EventRepository
import com.tommasoberlose.anotherwidget.global.Preferences
import com.tommasoberlose.anotherwidget.ui.widgets.MainWidget
import com.tommasoberlose.anotherwidget.utils.isDarkTheme
import com.tommasoberlose.anotherwidget.utils.toPixel
import kotlin.math.min

object WidgetHelper {
    class WidgetSizeProvider(
        private val context: Context,
        private val appWidgetManager: AppWidgetManager
    ) {

        fun getWidgetsSize(widgetId: Int): Pair<Int, Int> {
            val width = getWidgetWidth(widgetId)
            val height = getWidgetHeight(widgetId)
            val widthInPx = context.dip(width)
            val heightInPx = context.dip(height)
            return widthInPx to heightInPx
        }

        private fun getWidgetWidth(widgetId: Int): Int = getWidgetSizeInDp(widgetId, AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH)

        private fun getWidgetHeight(widgetId: Int): Int = getWidgetSizeInDp(widgetId, AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT)

        private fun getWidgetSizeInDp(widgetId: Int, key: String): Int =
            appWidgetManager.getAppWidgetOptions(widgetId).getInt(key, 0)

        private fun Context.dip(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    }

    fun configureWeatherHitTargets(views: RemoteViews) {
        // RemoteViews cannot change orientation dynamically, so select the matching static hit-target layout.
        val separate = Preferences.weatherOnSeparateLine
        views.setViewVisibility(R.id.first_line_vertical_rect, if (separate) View.VISIBLE else View.GONE)
        views.setViewVisibility(R.id.first_line_horizontal_rect, if (separate) View.GONE else View.VISIBLE)
    }

    fun setWeatherHitTargetVisibility(views: RemoteViews, visible: Boolean) {
        val visibility = if (visible) View.VISIBLE else View.GONE
        views.setViewVisibility(R.id.weather_rect, visibility)
        views.setViewVisibility(R.id.weather_rect_horizontal, visibility)
    }

    fun setWeatherHitTargetBitmap(views: RemoteViews, bitmap: android.graphics.Bitmap) {
        views.setImageViewBitmap(R.id.weather_rect, bitmap)
        views.setImageViewBitmap(R.id.weather_rect_horizontal, bitmap)
    }

    fun setWeatherHitTargetClick(views: RemoteViews, pendingIntent: android.app.PendingIntent) {
        views.setOnClickPendingIntent(R.id.weather_rect, pendingIntent)
        views.setOnClickPendingIntent(R.id.weather_rect_horizontal, pendingIntent)
    }

    fun setDateHitTargetBitmap(views: RemoteViews, bitmap: android.graphics.Bitmap) {
        views.setImageViewBitmap(R.id.date_rect, bitmap)
        views.setImageViewBitmap(R.id.date_rect_horizontal, bitmap)
    }

    fun setDateHitTargetClick(views: RemoteViews, pendingIntent: android.app.PendingIntent) {
        views.setOnClickPendingIntent(R.id.date_rect, pendingIntent)
        views.setOnClickPendingIntent(R.id.date_rect_horizontal, pendingIntent)
    }

    fun configureWeatherPosition(
        context: Context,
        dateLayout: LinearLayout,
        date: TextView,
        weatherLine: LinearLayout,
        divider: TextView? = null,
        aligned: Boolean = false
    ) {
        val separate = Preferences.weatherOnSeparateLine
        dateLayout.orientation = if (separate) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
        if (!aligned) {
            val dateParams = date.layoutParams as LinearLayout.LayoutParams
            // Only as wide as the text, so the weather stays next to the date.
            dateParams.width = if (separate) LinearLayout.LayoutParams.MATCH_PARENT else LinearLayout.LayoutParams.WRAP_CONTENT
            dateParams.weight = 0f
            date.layoutParams = dateParams
        }
        val weatherParams = weatherLine.layoutParams as LinearLayout.LayoutParams
        weatherParams.marginStart = if (separate) 0 else (if (aligned) 8 else 4).toPixel(context)
        weatherLine.layoutParams = weatherParams
        divider?.visibility = if (separate) View.GONE else View.VISIBLE
    }

    fun setDateFallback(context: Context, views: RemoteViews, dateText: CharSequence, visible: Boolean) {
        views.setTextViewText(R.id.date_fallback, dateText)
        views.setTextColor(R.id.date_fallback, ColorHelper.getFontColor(context.isDarkTheme()))
        views.setTextViewTextSize(R.id.date_fallback, TypedValue.COMPLEX_UNIT_SP, Preferences.textMainSize)
        views.setViewVisibility(R.id.date_fallback, if (visible) View.VISIBLE else View.GONE)
    }

    fun Pair<Int, Int>.reduceDimensionWithMaxWidth(width: Int): Pair<Int, Int> {
        return if (first < width) {
            this
        } else {
            val factor = width / first
            width to second * factor
        }
    }

    fun runWithCustomTypeface(context: Context, function: (typeface: Typeface?) -> Unit) {
        if (Preferences.customFontFile != "") {
            val request = FontRequest(
                "com.google.android.gms.fonts",
                "com.google.android.gms",
                Preferences.customFontFile,
                R.array.com_google_android_gms_fonts_certs
            )

            val callback = object : FontsContractCompat.FontRequestCallback() {
                override fun onTypefaceRetrieved(typeface: Typeface) {
                    function.invoke(typeface)
                }

                override fun onTypefaceRequestFailed(reason: Int) {
                    function.invoke(null)
                }
            }

            val handlerThread = HandlerThread("generateView")
            handlerThread.start()
            if (Looper.myLooper() == null) {
                Looper.prepare()
            }

            Handler(handlerThread.looper).run {
                FontsContractCompat.requestFont(context, request, callback, this)
            }
        } else {
            function.invoke(null)
        }
    }
}