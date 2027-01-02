package com.tommasoberlose.anotherwidget.helpers

import androidx.annotation.StringRes
import com.chibatching.kotpref.bulk
import com.tommasoberlose.anotherwidget.R
import com.tommasoberlose.anotherwidget.global.Constants
import com.tommasoberlose.anotherwidget.global.Preferences

/**
 * Ready-made looks. A style changes sizes and layout only: colors, fonts and what the
 * widget shows (events, weather, glance info) stay as the user set them.
 */
object WidgetStyles {

    enum class Style(
        @StringRes val title: Int,
        val showClock: Boolean = false,
        val align: Constants.WidgetAlign = Constants.WidgetAlign.CENTER,
        val mainSize: Float = 26f,
        val secondSize: Float = 18f,
        val clockSize: Float = 32f,
        val weatherBelow: Boolean = false,
        val dividers: Boolean = true,
        /** Opacity of the background card as two hex digits, "00" means no card. */
        val cardAlpha: String = "00",
    ) {
        DEFAULT(R.string.style_default, showClock = true, mainSize = 20f, secondSize = 20f, clockSize = 24f),
        CLASSIC(R.string.style_classic),
        BIG_CLOCK(R.string.style_big_clock, showClock = true, mainSize = 22f, secondSize = 16f, clockSize = 46f),
        MINIMAL(R.string.style_minimal, mainSize = 20f, secondSize = 14f, dividers = false),
        CARD(R.string.style_card, mainSize = 22f, secondSize = 16f, cardAlpha = "66"),
        LEFT(R.string.style_left, showClock = true, align = Constants.WidgetAlign.LEFT, mainSize = 22f, secondSize = 16f, clockSize = 36f, weatherBelow = true),
        RIGHT(R.string.style_right, showClock = true, align = Constants.WidgetAlign.RIGHT, mainSize = 22f, secondSize = 16f, clockSize = 36f, weatherBelow = true),
    }

    fun apply(style: Style) {
        Preferences.bulk {
            showClock = style.showClock
            widgetAlign = style.align.rawValue
            textMainSize = style.mainSize
            textSecondSize = style.secondSize
            clockTextSize = style.clockSize
            clockBottomMargin = Constants.ClockBottomMargin.SMALL.rawValue
            secondRowTopMargin = Constants.SecondRowTopMargin.NONE.rawValue
            weatherOnSeparateLine = style.weatherBelow
            showDividers = style.dividers
            backgroundCardAlpha = style.cardAlpha
            backgroundCardAlphaDark = style.cardAlpha
            textShadow = 1
            textShadowDark = 1
            if (style == Style.DEFAULT) {
                dateFormat = "EEEE, MMM dd, yyyy"
                isDateCapitalize = false
                isDateUppercase = false
                customFont = Constants.CUSTOM_FONT_GOOGLE_SANS
                customFontVariant = "500"
                weatherIconPack = Constants.WeatherIconPack.GOOGLE_NEWS.rawValue
                showNextEventOnMultipleLines = true
            }
        }
    }

    /**
     * Settings for a fresh install. Location and calendar choices are personal, so they are
     * not part of it. Events are switched on once the calendar permission is granted.
     */
    fun applyFirstRunDefaults() {
        apply(Style.DEFAULT)
        Preferences.bulk {
            showWeather = true
            weatherTempUnit = "C"
            openEventDetails = false
            showWallpaper = false
            firstRunPermissionsPending = true
        }
    }
}
