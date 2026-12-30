package com.tommasoberlose.anotherwidget.helpers

import android.Manifest
import android.content.Context
import androidx.core.os.ConfigurationCompat
import com.chibatching.kotpref.Kotpref
import com.tommasoberlose.anotherwidget.R
import com.tommasoberlose.anotherwidget.global.Constants
import com.tommasoberlose.anotherwidget.global.Preferences
import com.tommasoberlose.anotherwidget.network.WeatherNetworkApi
import com.tommasoberlose.anotherwidget.services.LocationService
import com.tommasoberlose.anotherwidget.ui.widgets.MainWidget
import com.tommasoberlose.anotherwidget.utils.checkGrantedPermission
import com.tommasoberlose.anotherwidget.utils.isDarkTheme
import com.tommasoberlose.anotherwidget.utils.isMetric
import java.util.Locale


/**
 * Created by tommaso on 08/10/17.
 */

object WeatherHelper {

    /** Resolves the saved override or follows the OS-configured locale region in automatic mode. */
    fun getTemperatureUnit(context: Context): String = when (Preferences.weatherTempUnit) {
        "C", "F" -> Preferences.weatherTempUnit
        else -> if (ConfigurationCompat.getLocales(context.resources.configuration)[0]!!.isMetric()) "C" else "F"
    }

    /** A network response is usable only while its captured unit is still selected. */
    fun isWeatherUnitStillSelected(requestedUnit: String, selectedUnit: String): Boolean =
        requestedUnit == selectedUnit

    suspend fun updateWeather(context: Context) {
        Kotpref.init(context)
        val networkApi = WeatherNetworkApi(context)
        if (Preferences.customLocationAdd != "") {
            networkApi.updateWeather()
        } else if (context.checkGrantedPermission(Manifest.permission.ACCESS_FINE_LOCATION)) {
            LocationService.requestNewLocation(context)
        }
    }

    fun removeWeather(context: Context) {
        Preferences.remove(Preferences::weatherTemp)
        Preferences.remove(Preferences::weatherRealTempUnit)
        Preferences.remove(Preferences::weatherIcon)
        MainWidget.updateWidget(context)
    }

    fun getProviderName(context: Context, provider: Constants.WeatherProvider = Constants.WeatherProvider.fromInt(Preferences.weatherProvider)!!): String {
        return context.getString(when(provider) {
            Constants.WeatherProvider.OPEN_WEATHER -> R.string.settings_weather_provider_open_weather
            Constants.WeatherProvider.WEATHER_BIT -> R.string.settings_weather_provider_weatherbit
            Constants.WeatherProvider.WEATHER_API -> R.string.settings_weather_provider_weather_api
            Constants.WeatherProvider.HERE -> R.string.settings_weather_provider_here
            Constants.WeatherProvider.ACCUWEATHER -> R.string.settings_weather_provider_accuweather
            Constants.WeatherProvider.WEATHER_GOV -> R.string.settings_weather_provider_weather_gov
            Constants.WeatherProvider.YR -> R.string.settings_weather_provider_yr
            Constants.WeatherProvider.OPEN_METEO -> R.string.settings_weather_provider_open_meteo
            Constants.WeatherProvider.BRIGHT_SKY -> R.string.settings_weather_provider_bright_sky
        })
    }

    fun getProviderInfoTitle(context: Context, provider: Constants.WeatherProvider? = Constants.WeatherProvider.fromInt(Preferences.weatherProvider)!!): String {
        return context.getString(when(provider) {
            Constants.WeatherProvider.OPEN_WEATHER -> R.string.weather_provider_info_open_weather_title
            Constants.WeatherProvider.WEATHER_BIT -> R.string.weather_provider_info_weatherbit_title
            Constants.WeatherProvider.WEATHER_API -> R.string.weather_provider_info_weatherapi_title
            Constants.WeatherProvider.HERE -> R.string.weather_provider_info_here_title
            Constants.WeatherProvider.ACCUWEATHER -> R.string.weather_provider_info_accuweather_title
            Constants.WeatherProvider.WEATHER_GOV -> R.string.weather_provider_info_weather_gov_title
            Constants.WeatherProvider.YR -> R.string.weather_provider_info_yr_title
            Constants.WeatherProvider.OPEN_METEO -> R.string.weather_provider_info_open_meteo_title
            Constants.WeatherProvider.BRIGHT_SKY -> R.string.weather_provider_info_bright_sky_title
            else -> R.string.nothing
        })
    }

    fun getProviderInfoSubtitle(context: Context, provider: Constants.WeatherProvider? = Constants.WeatherProvider.fromInt(Preferences.weatherProvider)!!): String {
        return context.getString(when(provider) {
            Constants.WeatherProvider.OPEN_WEATHER -> R.string.weather_provider_info_open_weather_subtitle
            Constants.WeatherProvider.WEATHER_BIT -> R.string.weather_provider_info_weatherbit_subtitle
            Constants.WeatherProvider.WEATHER_API -> R.string.weather_provider_info_weatherapi_subtitle
            Constants.WeatherProvider.HERE -> R.string.weather_provider_info_here_subtitle
            Constants.WeatherProvider.ACCUWEATHER -> R.string.weather_provider_info_accuweather_subtitle
            Constants.WeatherProvider.WEATHER_GOV -> R.string.weather_provider_info_weather_gov_subtitle
            Constants.WeatherProvider.YR -> R.string.weather_provider_info_yr_subtitle
            Constants.WeatherProvider.OPEN_METEO -> R.string.weather_provider_info_open_meteo_subtitle
            Constants.WeatherProvider.BRIGHT_SKY -> R.string.weather_provider_info_bright_sky_subtitle
            else -> R.string.nothing
        })
    }

    fun getProviderLink(provider: Constants.WeatherProvider? = Constants.WeatherProvider.fromInt(Preferences.weatherProvider)!!): String {
        return when(provider) {
            Constants.WeatherProvider.OPEN_WEATHER -> "https://home.openweathermap.org/users/sign_in"
            Constants.WeatherProvider.WEATHER_BIT -> "https://www.weatherbit.io/account/login"
            Constants.WeatherProvider.WEATHER_API -> "https://www.weatherapi.com/login.aspx"
            Constants.WeatherProvider.HERE -> "https://developer.here.com/login"
            Constants.WeatherProvider.ACCUWEATHER -> "https://developer.accuweather.com/user/login"
            Constants.WeatherProvider.WEATHER_GOV -> "https://www.weather.gov/"
            Constants.WeatherProvider.YR -> "https://www.yr.no/"
            Constants.WeatherProvider.OPEN_METEO -> "https://open-meteo.com/"
            Constants.WeatherProvider.BRIGHT_SKY -> "https://brightsky.dev/"
            else -> ""
        }
    }

    fun isKeyRequired(provider: Constants.WeatherProvider? = Constants.WeatherProvider.fromInt(Preferences.weatherProvider)!!): Boolean = when (provider) {
        Constants.WeatherProvider.OPEN_WEATHER,
        Constants.WeatherProvider.WEATHER_BIT,
        Constants.WeatherProvider.WEATHER_API,
        Constants.WeatherProvider.HERE,
        Constants.WeatherProvider.ACCUWEATHER -> true

        Constants.WeatherProvider.WEATHER_GOV,
        Constants.WeatherProvider.YR,
        Constants.WeatherProvider.OPEN_METEO,
        Constants.WeatherProvider.BRIGHT_SKY -> false
        else -> true
    }

    fun getApiKey(provider: Constants.WeatherProvider? = Constants.WeatherProvider.fromInt(Preferences.weatherProvider)!!): String = when (provider) {
        Constants.WeatherProvider.OPEN_WEATHER -> Preferences.weatherProviderApiOpen
        Constants.WeatherProvider.WEATHER_BIT -> Preferences.weatherProviderApiWeatherBit
        Constants.WeatherProvider.WEATHER_API -> Preferences.weatherProviderApiWeatherApi
        Constants.WeatherProvider.HERE -> Preferences.weatherProviderApiHere
        Constants.WeatherProvider.ACCUWEATHER -> Preferences.weatherProviderApiAccuweather
        Constants.WeatherProvider.WEATHER_GOV -> ""
        Constants.WeatherProvider.YR -> ""
        else -> ""
    }

    fun getWeatherIconPackName(context: Context, style: Int = Preferences.weatherIconPack): String = when (style) {
        Constants.WeatherIconPack.GOOGLE_NEWS.rawValue -> context.getString(R.string.weather_icon_pack_google_news)
        Constants.WeatherIconPack.WHITE_OUTLINE.rawValue -> context.getString(R.string.weather_icon_pack_white_outline)
        Constants.WeatherIconPack.COLOR_OUTLINE.rawValue -> context.getString(R.string.weather_icon_pack_color_outline)
        else -> context.getString(R.string.settings_weather_icon_pack_default).format(style + 1)
    }

    internal fun getBrightSkyIcon(icon: String?, isDaytime: Boolean): String {
        return when (icon?.lowercase(Locale.ROOT)) {
            "clear-day" -> "01d"
            "clear-night" -> "01n"
            "partly-cloudy-day" -> "02d"
            "partly-cloudy-night" -> "02n"
            "cloudy" -> if (isDaytime) "03d" else "03n"
            "fog" -> if (isDaytime) "50d" else "50n"
            "rain" -> if (isDaytime) "10d" else "10n"
            "sleet", "snow", "hail" -> if (isDaytime) "13d" else "13n"
            "thunderstorm" -> if (isDaytime) "11d" else "11n"
            else -> if (isDaytime) "03d" else "03n"
        }
    }

    internal fun getOutlineWeatherIconResource(icon: String, style: Int): Int? {
        val suffix = when (icon) {
            "01d" -> "clear_day"
            "01n" -> "clear_night"
            "02d" -> "partly_day"
            "02n" -> "partly_night"
            "03d", "03n" -> "partly_cloudy"
            "04d", "04n" -> "cloudy"
            "09d", "09n", "10d", "10n" -> "rain"
            "11d", "11n" -> "thunder"
            "13d", "13n" -> "snow"
            "50d", "50n" -> "fog"
            "80d", "80n" -> "wind"
            "81d", "81n" -> "sleet"
            "82d", "82n" -> "fog"
            else -> return null
        }
        val colored = style == Constants.WeatherIconPack.COLOR_OUTLINE.rawValue
        return when (suffix) {
            "clear_day" -> if (colored) R.drawable.weather_color_clear_day else R.drawable.weather_outline_clear_day
            "clear_night" -> if (colored) R.drawable.weather_color_clear_night else R.drawable.weather_outline_clear_night
            "partly_day" -> if (colored) R.drawable.weather_color_partly_day else R.drawable.weather_outline_partly_day
            "partly_night" -> if (colored) R.drawable.weather_color_partly_night else R.drawable.weather_outline_partly_night
            "partly_cloudy" -> if (colored) R.drawable.weather_color_partly_day else R.drawable.weather_outline_partly_day
            "cloudy" -> if (colored) R.drawable.weather_color_cloudy else R.drawable.weather_outline_cloudy
            "rain" -> if (colored) R.drawable.weather_color_rain else R.drawable.weather_outline_rain
            "thunder" -> if (colored) R.drawable.weather_color_thunder else R.drawable.weather_outline_thunder
            "snow" -> if (colored) R.drawable.weather_color_snow else R.drawable.weather_outline_snow
            "fog" -> if (colored) R.drawable.weather_color_fog else R.drawable.weather_outline_fog
            "wind" -> if (colored) R.drawable.weather_color_wind else R.drawable.weather_outline_wind
            "sleet" -> if (colored) R.drawable.weather_color_sleet else R.drawable.weather_outline_sleet
            else -> null
        }
    }

    fun getWeatherIconResource(context: Context, icon: String, style: Int = Preferences.weatherIconPack): Int {
        if (style == Constants.WeatherIconPack.WHITE_OUTLINE.rawValue || style == Constants.WeatherIconPack.COLOR_OUTLINE.rawValue) {
            getOutlineWeatherIconResource(icon, style)?.let { return it }
        }
        return when (icon) {
            "01d" -> {
                when (style) {
                    Constants.WeatherIconPack.COOL.rawValue -> R.drawable.clear_day_3
                    Constants.WeatherIconPack.MINIMAL.rawValue -> R.drawable.clear_day_2
                    Constants.WeatherIconPack.GOOGLE_NEWS.rawValue -> R.drawable.clear_day_4
                    else -> if (context.isDarkTheme()) R.drawable.clear_day_5 else R.drawable.clear_day_5_light
                }
            }
            "02d" -> {
                when (style) {
                    Constants.WeatherIconPack.COOL.rawValue -> R.drawable.partly_cloudy_3
                    Constants.WeatherIconPack.MINIMAL.rawValue -> R.drawable.partly_cloudy_2
                    Constants.WeatherIconPack.GOOGLE_NEWS.rawValue -> R.drawable.partly_cloudy_4
                    else -> if (context.isDarkTheme()) R.drawable.partly_cloudy_5 else R.drawable.partly_cloudy_5_light
                }
            }
            "03d" -> {
                when (style) {
                    Constants.WeatherIconPack.COOL.rawValue -> R.drawable.mostly_cloudy_3
                    Constants.WeatherIconPack.MINIMAL.rawValue -> R.drawable.mostly_cloudy_2
                    Constants.WeatherIconPack.GOOGLE_NEWS.rawValue -> R.drawable.mostly_cloudy_4
                    else -> if (context.isDarkTheme()) R.drawable.mostly_cloudy_5 else R.drawable.mostly_cloudy_5_light
                }
            }
            "04d" -> {
                when (style) {
                    Constants.WeatherIconPack.COOL.rawValue -> R.drawable.cloudy_weather_3
                    Constants.WeatherIconPack.MINIMAL.rawValue -> R.drawable.cloudy_weather_2
                    Constants.WeatherIconPack.GOOGLE_NEWS.rawValue -> R.drawable.cloudy_weather_4
                    else -> if (context.isDarkTheme()) R.drawable.cloudy_weather_5 else R.drawable.cloudy_weather_5_light
                }
            }
            "09d" -> {
                when (style) {
                    Constants.WeatherIconPack.COOL.rawValue -> R.drawable.storm_weather_day_3
                    Constants.WeatherIconPack.MINIMAL.rawValue -> R.drawable.storm_weather_day_2
                    Constants.WeatherIconPack.GOOGLE_NEWS.rawValue -> R.drawable.storm_weather_day_4
                    else -> if (context.isDarkTheme()) R.drawable.storm_weather_day_5 else R.drawable.storm_weather_day_5_light
                }
            }
            "10d" -> {
                when (style) {
                    Constants.WeatherIconPack.COOL.rawValue -> R.drawable.rainy_day_3
                    Constants.WeatherIconPack.MINIMAL.rawValue -> R.drawable.rainy_day_2
                    Constants.WeatherIconPack.GOOGLE_NEWS.rawValue -> R.drawable.rainy_day_4
                    else -> if (context.isDarkTheme()) R.drawable.rainy_day_5 else R.drawable.rainy_day_5_light
                }
            }
            "11d" -> {
                when (style) {
                    Constants.WeatherIconPack.COOL.rawValue -> R.drawable.thunder_day_3
                    Constants.WeatherIconPack.MINIMAL.rawValue -> R.drawable.thunder_day_2
                    Constants.WeatherIconPack.GOOGLE_NEWS.rawValue -> R.drawable.thunder_day_4
                    else -> if (context.isDarkTheme()) R.drawable.thunder_day_5 else R.drawable.thunder_day_5_light
                }
            }
            "13d" -> {
                when (style) {
                    Constants.WeatherIconPack.COOL.rawValue -> R.drawable.snow_day_3
                    Constants.WeatherIconPack.MINIMAL.rawValue -> R.drawable.snow_day_2
                    Constants.WeatherIconPack.GOOGLE_NEWS.rawValue -> R.drawable.snow_day_4
                    else -> if (context.isDarkTheme()) R.drawable.snow_day_5 else R.drawable.snow_day_5_light
                }
            }
            "50d" -> {
                when (style) {
                    Constants.WeatherIconPack.COOL.rawValue -> R.drawable.haze_day_3
                    Constants.WeatherIconPack.MINIMAL.rawValue -> R.drawable.haze_day_2
                    Constants.WeatherIconPack.GOOGLE_NEWS.rawValue -> R.drawable.haze_day_4
                    else -> if (context.isDarkTheme()) R.drawable.haze_day_5 else R.drawable.haze_day_5_light
                }
            }
            "80d" -> {
                when (style) {
                    Constants.WeatherIconPack.COOL.rawValue -> R.drawable.windy_day_3
                    Constants.WeatherIconPack.MINIMAL.rawValue -> R.drawable.windy_day_2
                    Constants.WeatherIconPack.GOOGLE_NEWS.rawValue -> R.drawable.windy_day_4
                    else -> if (context.isDarkTheme()) R.drawable.windy_day_5 else R.drawable.windy_day_5_light
                }
            }
            "81d" -> {
                when (style) {
                    Constants.WeatherIconPack.COOL.rawValue -> R.drawable.rain_snow_day_3
                    Constants.WeatherIconPack.MINIMAL.rawValue -> R.drawable.rain_snow_day_2
                    Constants.WeatherIconPack.GOOGLE_NEWS.rawValue -> R.drawable.rain_snow_day_4
                    else -> if (context.isDarkTheme()) R.drawable.rain_snow_day_5 else R.drawable.rain_snow_day_5_light
                }
            }
            "82d" -> {
                when (style) {
                    Constants.WeatherIconPack.COOL.rawValue -> R.drawable.haze_weather_3
                    Constants.WeatherIconPack.MINIMAL.rawValue -> R.drawable.haze_weather_2
                    Constants.WeatherIconPack.GOOGLE_NEWS.rawValue -> R.drawable.haze_weather_4
                    else -> if (context.isDarkTheme()) R.drawable.haze_weather_5 else R.drawable.haze_weather_5_light
                }
            }



            "01n" -> {
                when (style) {
                    Constants.WeatherIconPack.COOL.rawValue -> R.drawable.clear_night_3
                    Constants.WeatherIconPack.MINIMAL.rawValue -> R.drawable.clear_night_2
                    Constants.WeatherIconPack.GOOGLE_NEWS.rawValue -> R.drawable.clear_night_4
                    else -> if (context.isDarkTheme()) R.drawable.clear_night_5 else R.drawable.clear_night_5_light
                }
            }
            "02n" -> {
                when (style) {
                    Constants.WeatherIconPack.COOL.rawValue -> R.drawable.partly_cloudy_night_3
                    Constants.WeatherIconPack.MINIMAL.rawValue -> R.drawable.partly_cloudy_night_2
                    Constants.WeatherIconPack.GOOGLE_NEWS.rawValue -> R.drawable.partly_cloudy_night_4
                    else -> if (context.isDarkTheme()) R.drawable.partly_cloudy_night_5 else R.drawable.partly_cloudy_night_5_light
                }
            }
            "03n" -> {
                when (style) {
                    Constants.WeatherIconPack.COOL.rawValue -> R.drawable.mostly_cloudy_night_3
                    Constants.WeatherIconPack.MINIMAL.rawValue -> R.drawable.mostly_cloudy_night_2
                    Constants.WeatherIconPack.GOOGLE_NEWS.rawValue -> R.drawable.mostly_cloudy_night_4
                    else -> if (context.isDarkTheme()) R.drawable.mostly_cloudy_night_5 else R.drawable.mostly_cloudy_night_5_light
                }
            }
            "04n" -> {
                when (style) {
                    Constants.WeatherIconPack.COOL.rawValue -> R.drawable.cloudy_weather_3
                    Constants.WeatherIconPack.MINIMAL.rawValue -> R.drawable.cloudy_weather_2
                    Constants.WeatherIconPack.GOOGLE_NEWS.rawValue -> R.drawable.cloudy_weather_4
                    else -> if (context.isDarkTheme()) R.drawable.cloudy_weather_5 else R.drawable.cloudy_weather_5_light
                }
            }
            "09n" -> {
                when (style) {
                    Constants.WeatherIconPack.COOL.rawValue -> R.drawable.storm_weather_night_3
                    Constants.WeatherIconPack.MINIMAL.rawValue -> R.drawable.storm_weather_night_2
                    Constants.WeatherIconPack.GOOGLE_NEWS.rawValue -> R.drawable.storm_weather_night_4
                    else -> if (context.isDarkTheme()) R.drawable.storm_weather_night_5 else R.drawable.storm_weather_night_5_light
                }
            }
            "10n" -> {
                when (style) {
                    Constants.WeatherIconPack.COOL.rawValue -> R.drawable.rainy_night_3
                    Constants.WeatherIconPack.MINIMAL.rawValue -> R.drawable.rainy_night_2
                    Constants.WeatherIconPack.GOOGLE_NEWS.rawValue -> R.drawable.rainy_night_4
                    else -> if (context.isDarkTheme()) R.drawable.rainy_night_5 else R.drawable.rainy_night_5_light
                }
            }
            "11n" -> {
                when (style) {
                    Constants.WeatherIconPack.COOL.rawValue -> R.drawable.thunder_night_3
                    Constants.WeatherIconPack.MINIMAL.rawValue -> R.drawable.thunder_night_2
                    Constants.WeatherIconPack.GOOGLE_NEWS.rawValue -> R.drawable.thunder_night_4
                    else -> if (context.isDarkTheme()) R.drawable.thunder_night_5 else R.drawable.thunder_night_5_light
                }
            }
            "13n" -> {
                when (style) {
                    Constants.WeatherIconPack.COOL.rawValue -> R.drawable.snow_night_3
                    Constants.WeatherIconPack.MINIMAL.rawValue -> R.drawable.snow_night_2
                    Constants.WeatherIconPack.GOOGLE_NEWS.rawValue -> R.drawable.snow_night_4
                    else -> if (context.isDarkTheme()) R.drawable.snow_night_5 else R.drawable.snow_night_5_light
                }
            }
            "50n" -> {
                when (style) {
                    Constants.WeatherIconPack.COOL.rawValue -> R.drawable.haze_night_3
                    Constants.WeatherIconPack.MINIMAL.rawValue -> R.drawable.haze_night_2
                    Constants.WeatherIconPack.GOOGLE_NEWS.rawValue -> R.drawable.haze_night_4
                    else -> if (context.isDarkTheme()) R.drawable.haze_night_5 else R.drawable.haze_night_5_light
                }
            }
            "80n" -> {
                when (style) {
                    Constants.WeatherIconPack.COOL.rawValue -> R.drawable.windy_night_3
                    Constants.WeatherIconPack.MINIMAL.rawValue -> R.drawable.windy_night_2
                    Constants.WeatherIconPack.GOOGLE_NEWS.rawValue -> R.drawable.windy_night_4
                    else -> if (context.isDarkTheme()) R.drawable.windy_night_5 else R.drawable.windy_night_5_light
                }
            }
            "81n" -> {
                when (style) {
                    Constants.WeatherIconPack.COOL.rawValue -> R.drawable.rain_snow_night_3
                    Constants.WeatherIconPack.MINIMAL.rawValue -> R.drawable.rain_snow_night_2
                    Constants.WeatherIconPack.GOOGLE_NEWS.rawValue -> R.drawable.rain_snow_night_4
                    else -> if (context.isDarkTheme()) R.drawable.rain_snow_night_5 else R.drawable.rain_snow_night_5_light
                }
            }
            "82n" -> {
                when (style) {
                    Constants.WeatherIconPack.COOL.rawValue -> R.drawable.haze_weather_3
                    Constants.WeatherIconPack.MINIMAL.rawValue -> R.drawable.haze_weather_2
                    Constants.WeatherIconPack.GOOGLE_NEWS.rawValue -> R.drawable.haze_weather_4
                    else -> if (context.isDarkTheme()) R.drawable.haze_weather_5 else R.drawable.haze_weather_5_light
                }
            }
            else -> {
                return if (context.isDarkTheme()) R.drawable.unknown_dark else R.drawable.unknown_light
            }
        }
    }

    fun getWeatherGovIcon(iconString: String, isDaytime: Boolean): String = when {
        iconString.contains("skc") -> "01"
        iconString.contains("few") -> "02"
        iconString.contains("sct") -> "03"
        iconString.contains("bkn") -> "04"
        iconString.contains("ovc") -> "04"
        iconString.contains("wind_skc") -> "01"
        iconString.contains("wind_few") -> "02"
        iconString.contains("wind_sct") -> "03"
        iconString.contains("wind_bkn") -> "04"
        iconString.contains("wind_ovc") -> "04"
        iconString.contains("snow") -> "13"
        iconString.contains("rain_snow") -> "81"
        iconString.contains("rain_sleet") -> "81"
        iconString.contains("snow_sleet") -> "81"
        iconString.contains("fzra") -> "81"
        iconString.contains("rain_fzra") -> "81"
        iconString.contains("snow_fzra") -> "81"
        iconString.contains("sleet") -> "81"
        iconString.contains("rain") -> "10"
        iconString.contains("rain_showers") -> "10"
        iconString.contains("rain_showers_hi") -> "10"
        iconString.contains("tsra") -> "82"
        iconString.contains("tsra_sct") -> "82"
        iconString.contains("tsra_hi") -> "82"
        iconString.contains("tornado") -> "80"
        iconString.contains("hurricane") -> "80"
        iconString.contains("tropical_storm") -> "09"
        iconString.contains("dust") -> "Dust"
        iconString.contains("smoke") -> "Smoke"
        iconString.contains("haze") -> "50"
        iconString.contains("hot") -> "01"
        iconString.contains("cold") -> "13"
        iconString.contains("blizzard") -> "80"
        iconString.contains("fog") -> "82"
        else -> ""
    } + if (isDaytime) "d" else "n"

    fun getWeatherBitIcon(iconString: String): String = when {
        iconString.contains("t01") -> "11"
        iconString.contains("t02") -> "09"
        iconString.contains("t03") -> "09"
        iconString.contains("t04") -> "09"
        iconString.contains("t05") -> "09"
        iconString.contains("d01") -> "10"
        iconString.contains("d02") -> "10"
        iconString.contains("d03") -> "10"
        iconString.contains("r01") -> "10"
        iconString.contains("r02") -> "10"
        iconString.contains("r03") -> "10"
        iconString.contains("f01") -> "10"
        iconString.contains("r04") -> "10"
        iconString.contains("r05") -> "10"
        iconString.contains("r06") -> "10"
        iconString.contains("s01") -> "13"
        iconString.contains("s02") -> "13"
        iconString.contains("s03") -> "13"
        iconString.contains("s04") -> "81"
        iconString.contains("s05") -> "90"
        iconString.contains("s06") -> "13"
        iconString.contains("a01") -> "82"
        iconString.contains("a02") -> "82"
        iconString.contains("a03") -> "82"
        iconString.contains("a04") -> "82"
        iconString.contains("a05") -> "82"
        iconString.contains("a06") -> "82"
        iconString.contains("c01") -> "01"
        iconString.contains("c02") -> "02"
        iconString.contains("c03") -> "04"
        iconString.contains("c04") -> "04"
        else -> ""
    } + if (iconString.contains("d")) "d" else "n"

    fun getWeatherApiIcon(icon: Int, isDaytime: Boolean): String = when(icon) {
        1000 -> "01"
        1003 -> "02"
        1006 -> "03"
        1009 -> "04"
        1030 -> "82"
        1063 -> "10"
        1066 -> "10"
        1069 -> "10"
        1072 -> "81"
        1087 -> "11"
        1114 -> "13"
        1117 -> "09"
        1135 -> "82"
        1147 -> "82"
        1150 -> "10"
        1153 -> "10"
        1168 -> "10"
        1171 -> "10"
        1180 -> "10"
        1183 -> "10"
        1186 -> "10"
        1189 -> "10"
        1192 -> "10"
        1195 -> "10"
        1198 -> "81"
        1201 -> "81"
        1204 -> "13"
        1207 -> "13"
        1210 -> "13"
        1213 -> "13"
        1216 -> "13"
        1219 -> "13"
        1222 -> "13"
        1225 -> "13"
        1237 -> "13"
        1240 -> "10"
        1243 -> "10"
        1246 -> "10"
        1249 -> "13"
        1252 -> "13"
        1255 -> "13"
        1258 -> "13"
        1261 -> "13"
        1264 -> "13"
        1273 -> "09"
        1276 -> "09"
        1279 -> "13"
        1282 -> "13"
        else -> ""
    } + if (isDaytime) "d" else "n"

    fun getOpenMeteoIcon(weatherCode: Int, isDaytime: Boolean): String = when (weatherCode) {
        0 -> "01"
        1, 2 -> "02"
        3 -> "04"
        45, 48 -> "50"
        51, 53, 55, 56, 57 -> "10"
        61, 63, 65 -> "10"
        66, 67 -> "81"
        71, 73, 75, 77, 85, 86 -> "13"
        80, 81, 82 -> "10"
        95, 96, 99 -> "11"
        else -> ""
    } + if (isDaytime) "d" else "n"

    fun getYRIcon(iconCode: String, isDaytime: Boolean): String = when {
        iconCode.contains("clearsky") -> "01"
        iconCode.contains("cloudy") -> "04"
        iconCode.contains("fair") -> "02"
        iconCode.contains("fog") -> "82"
        iconCode.contains("heavyrain") -> "10"
        iconCode.contains("heavyrainandthunder") -> "11"
        iconCode.contains("heavyrainshowers") -> "10"
        iconCode.contains("heavyrainshowersandthunder") -> "11"
        iconCode.contains("heavysleet") -> "10"
        iconCode.contains("heavysleetandthunder") -> "11"
        iconCode.contains("heavysleetshowers") -> "10"
        iconCode.contains("heavysleetshowersandthunder") -> "11"
        iconCode.contains("heavysnow") -> "13"
        iconCode.contains("heavysnowandthunder") -> "13"
        iconCode.contains("heavysnowshowers") -> "13"
        iconCode.contains("heavysnowshowersandthunder") -> "13"
        iconCode.contains("lightrain") -> "10"
        iconCode.contains("lightrainandthunder") -> "11"
        iconCode.contains("lightrainshowers") -> "10"
        iconCode.contains("lightrainshowersandthunder") -> "11"
        iconCode.contains("lightsleet") -> "10"
        iconCode.contains("lightsleetandthunder") -> "11"
        iconCode.contains("lightsleetshowers") -> "10"
        iconCode.contains("lightsnow") -> "13"
        iconCode.contains("lightsnowandthunder") -> "13"
        iconCode.contains("lightsnowshowers") -> "13"
        iconCode.contains("lightssleetshowersandthunder") -> "81"
        iconCode.contains("lightssnowshowersandthunder") -> "81"
        iconCode.contains("partlycloudy") -> "03"
        iconCode.contains("rain") -> "10"
        iconCode.contains("rainandthunder") -> "11"
        iconCode.contains("rainshowers") -> "10"
        iconCode.contains("rainshowersandthunder") -> "11"
        iconCode.contains("sleet") -> "10"
        iconCode.contains("sleetandthunder") -> "11"
        iconCode.contains("sleetshowers") -> "10"
        iconCode.contains("sleetshowersandthunder") -> "11"
        iconCode.contains("snow") -> "13"
        iconCode.contains("snowandthunder") -> "13"
        iconCode.contains("snowshowers") -> "13"
        iconCode.contains("snowshowersandthunder") -> "13"
        else -> ""
    } + if (isDaytime) "d" else "n"

}