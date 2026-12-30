package com.tommasoberlose.anotherwidget.network

import android.content.Context
import android.util.Log
import com.chibatching.kotpref.Kotpref
import com.google.gson.internal.LinkedTreeMap
import com.haroldadmin.cnradapter.NetworkResponse
import com.haroldadmin.cnradapter.executeWithRetry
import com.kwabenaberko.openweathermaplib.constant.Units
import com.kwabenaberko.openweathermaplib.implementation.OpenWeatherMapHelper
import com.kwabenaberko.openweathermaplib.implementation.callback.CurrentWeatherCallback
import com.kwabenaberko.openweathermaplib.model.currentweather.CurrentWeather
import com.tommasoberlose.anotherwidget.R
import com.tommasoberlose.anotherwidget.global.Constants
import com.tommasoberlose.anotherwidget.global.Preferences
import com.tommasoberlose.anotherwidget.helpers.WeatherHelper
import com.tommasoberlose.anotherwidget.helpers.WeatherAlertHelper
import com.tommasoberlose.anotherwidget.network.repository.*
import com.tommasoberlose.anotherwidget.ui.fragments.MainFragment
import com.tommasoberlose.anotherwidget.ui.widgets.MainWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import java.lang.Exception
import java.text.SimpleDateFormat
import java.util.*

private const val MIN_YR_REQUEST_INTERVAL_MS = 3 * 60 * 60 * 1000L

class WeatherNetworkApi(val context: Context) {
    suspend fun updateWeather() {
        Kotpref.init(context)
        Preferences.weatherProviderError = "-"
        Preferences.weatherProviderLocationError = ""

        if (Preferences.showWeatherAlerts && Preferences.showWeather && Preferences.customLocationLat.isNotBlank() && Preferences.customLocationLon.isNotBlank()) {
            CoroutineScope(Dispatchers.IO).launch { updatePrecipitationAlert(context.applicationContext) }
        } else {
            Preferences.weatherPrecipitationType = ""
            Preferences.weatherPrecipitationMinutes = -1
        }

        if (Preferences.showWeather && Preferences.customLocationLat != "" && Preferences.customLocationLon != "") {
            when (Constants.WeatherProvider.fromInt(Preferences.weatherProvider)) {
                Constants.WeatherProvider.OPEN_WEATHER -> useOpenWeatherMap(context)
                Constants.WeatherProvider.WEATHER_GOV -> useWeatherGov(context)
                Constants.WeatherProvider.WEATHER_BIT -> useWeatherBitProvider(context)
                Constants.WeatherProvider.WEATHER_API -> useWeatherApiProvider(context)
                Constants.WeatherProvider.HERE -> useHereProvider(context)
                Constants.WeatherProvider.ACCUWEATHER -> useAccuweatherProvider(context)
                Constants.WeatherProvider.YR -> useYrProvider(context)
                Constants.WeatherProvider.OPEN_METEO -> useOpenMeteoProvider(context)
                Constants.WeatherProvider.BRIGHT_SKY -> useBrightSkyProvider(context)
                else -> {
                    WeatherHelper.removeWeather(context)
                }
            }
        } else {
            WeatherHelper.removeWeather(
                context
            )

            EventBus.getDefault().post(MainFragment.UpdateUiMessageEvent())
        }
    }

    private fun useOpenWeatherMap(context: Context) {
        if (Preferences.weatherProviderApiOpen != "") {
            val helper = OpenWeatherMapHelper(Preferences.weatherProviderApiOpen)
            helper.setUnits(if (WeatherHelper.getTemperatureUnit(context) == "F") Units.IMPERIAL else Units.METRIC)
            helper.getCurrentWeatherByGeoCoordinates(Preferences.customLocationLat.toDouble(), Preferences.customLocationLon.toDouble(), object :
                CurrentWeatherCallback {
                override fun onSuccess(currentWeather: CurrentWeather?) {
                    currentWeather?.let {
                        Preferences.weatherTemp = currentWeather.main.temp.toFloat()
                        Preferences.weatherIcon = currentWeather.weather[0].icon
                        Preferences.weatherRealTempUnit = WeatherHelper.getTemperatureUnit(context)
                        MainWidget.updateWidget(context)
                    }

                    Preferences.weatherProviderError = ""
                    Preferences.weatherProviderLocationError = ""
                    EventBus.getDefault().post(MainFragment.UpdateUiMessageEvent())
                }

                override fun onFailure(throwable: Throwable?) {
                    Preferences.weatherProviderError = context.getString(R.string.weather_provider_error_generic)
                    Preferences.weatherProviderLocationError = ""
                    EventBus.getDefault().post(MainFragment.UpdateUiMessageEvent())
                }
            })
        } else {
            Preferences.weatherProviderError = context.getString(R.string.weather_provider_error_missing_key)
            Preferences.weatherProviderLocationError = ""

            WeatherHelper.removeWeather(
                context
            )
            EventBus.getDefault().post(MainFragment.UpdateUiMessageEvent())
        }
    }

    private suspend fun useWeatherGov(context: Context) {
        val repository = WeatherGovRepository()
        val pointsResponse = executeWithRetry(times = 5) {
            repository.getGridPoints(
                Preferences.customLocationLat,
                Preferences.customLocationLon
            )
        }

        when (pointsResponse) {
            is NetworkResponse.Success -> {
                try {
                    val pp = pointsResponse.body["properties"] as LinkedTreeMap<*, *>
                    val gridId = pp["gridId"] as String
                    val gridX = pp["gridX"] as Double
                    val gridY = pp["gridY"] as Double

                    when (val weatherResponse = repository.getWeather(
                        gridId,
                        gridX,
                        gridY,
                        if (WeatherHelper.getTemperatureUnit(context) == "F") "us" else "si"
                    )) {
                        is NetworkResponse.Success -> {
                            try {
                                val props =
                                    weatherResponse.body["properties"] as LinkedTreeMap<*, *>
                                val periods = props["periods"] as List<*>
                                val now = periods[0] as LinkedTreeMap<*, *>

                                val temp = now["temperature"] as Double
                                val fullIcon = now["icon"] as String
                                val isDaytime = now["isDaytime"] as Boolean

                                Preferences.weatherTemp = temp.toFloat()
                                Preferences.weatherIcon = WeatherHelper.getWeatherGovIcon(fullIcon, isDaytime)
                                Preferences.weatherRealTempUnit = WeatherHelper.getTemperatureUnit(context)

                                Preferences.weatherProviderError = ""
                                Preferences.weatherProviderLocationError = ""

                                MainWidget.updateWidget(context)
                            } catch (ex: Exception) {
                                Preferences.weatherProviderError = context.getString(R.string.weather_provider_error_generic)
                                Preferences.weatherProviderLocationError = ""
                            } finally {
                                EventBus.getDefault().post(MainFragment.UpdateUiMessageEvent())
                            }
                        }
                        else -> {
                            Preferences.weatherProviderError = context.getString(R.string.weather_provider_error_connection)
                            Preferences.weatherProviderLocationError = ""
                        }
                    }
                } catch(ex: Exception) {
                    Preferences.weatherProviderError = context.getString(R.string.weather_provider_error_generic)
                    Preferences.weatherProviderLocationError = ""
                } finally {
                    EventBus.getDefault().post(MainFragment.UpdateUiMessageEvent())
                }
            }
            is NetworkResponse.ServerError -> {
                if (pointsResponse.body?.containsKey("status") == true && (pointsResponse.body?.get("status") as Double).toInt() == 404) {
                    Preferences.weatherProviderError = ""
                    Preferences.weatherProviderLocationError = context.getString(R.string.weather_provider_error_wrong_location)
                } else {
                    Preferences.weatherProviderError = context.getString(R.string.weather_provider_error_generic)
                    Preferences.weatherProviderLocationError = ""
                }

                WeatherHelper.removeWeather(
                    context
                )
                EventBus.getDefault().post(MainFragment.UpdateUiMessageEvent())
            }
            else -> {
                Preferences.weatherProviderError = context.getString(R.string.weather_provider_error_connection)
                Preferences.weatherProviderLocationError = ""
                EventBus.getDefault().post(MainFragment.UpdateUiMessageEvent())
            }
        }
    }

    private suspend fun useHereProvider(context: Context) {
        if (Preferences.weatherProviderApiHere != "") {
            val repository = HereRepository()

            when (val response = repository.getWeather()) {
                is NetworkResponse.Success -> {
                    try {
                        Log.d("ciao - here", response.body.toString())
                        Preferences.weatherProviderError = ""
                        Preferences.weatherProviderLocationError = ""
                    } catch(ex: Exception) {
                        Preferences.weatherProviderError = context.getString(R.string.weather_provider_error_generic)
                        Preferences.weatherProviderLocationError = ""
                    } finally {
                        EventBus.getDefault().post(MainFragment.UpdateUiMessageEvent())
                    }
                }
                is NetworkResponse.ServerError -> {
                    Preferences.weatherProviderError = context.getString(R.string.weather_provider_error_generic)
                    Preferences.weatherProviderLocationError = ""
                    WeatherHelper.removeWeather(
                        context
                    )
                    EventBus.getDefault().post(MainFragment.UpdateUiMessageEvent())
                }
                else -> {
                    Preferences.weatherProviderError = context.getString(R.string.weather_provider_error_connection)
                    Preferences.weatherProviderLocationError = ""
                    EventBus.getDefault().post(MainFragment.UpdateUiMessageEvent())
                }
            }
        } else {
            Preferences.weatherProviderError = context.getString(R.string.weather_provider_error_missing_key)
            Preferences.weatherProviderLocationError = ""

            WeatherHelper.removeWeather(
                context
            )
            EventBus.getDefault().post(MainFragment.UpdateUiMessageEvent())
        }
    }

    private suspend fun useWeatherBitProvider(context: Context) {
        if (Preferences.weatherProviderApiWeatherBit != "") {
            val repository = WeatherbitRepository()

            when (val response = repository.getWeather()) {
                is NetworkResponse.Success -> {
                    try {
                        val data = response.body["data"] as List<LinkedTreeMap<String, Any>>?
                        data?.first()?.let {
                            val temp = it["temp"] as Double
                            val weatherInfo = it["weather"] as LinkedTreeMap<String, Any>
                            val iconCode = weatherInfo["icon"] as String

                            Preferences.weatherTemp = temp.toFloat()
                            Preferences.weatherIcon = WeatherHelper.getWeatherBitIcon(iconCode)
                            Preferences.weatherRealTempUnit = WeatherHelper.getTemperatureUnit(context)
                            MainWidget.updateWidget(context)

                            Preferences.weatherProviderError = ""
                            Preferences.weatherProviderLocationError = ""

                            EventBus.getDefault().post(MainFragment.UpdateUiMessageEvent())
                        }
                    } catch(ex: Exception) {
                        Preferences.weatherProviderError = context.getString(R.string.weather_provider_error_generic)
                        Preferences.weatherProviderLocationError = ""
                    } finally {
                        EventBus.getDefault().post(MainFragment.UpdateUiMessageEvent())
                    }
                }
                is NetworkResponse.ServerError -> {
                    when (response.code) {
                        403 -> {
                            Preferences.weatherProviderError = context.getString(R.string.weather_provider_error_invalid_key)
                            Preferences.weatherProviderLocationError = ""
                        }
                        else -> {
                            Preferences.weatherProviderError = context.getString(R.string.weather_provider_error_generic)
                            Preferences.weatherProviderLocationError = ""
                        }
                    }
                    WeatherHelper.removeWeather(
                        context
                    )
                    EventBus.getDefault().post(MainFragment.UpdateUiMessageEvent())
                }
                else -> {
                    Preferences.weatherProviderError = context.getString(R.string.weather_provider_error_connection)
                    Preferences.weatherProviderLocationError = ""
                    EventBus.getDefault().post(MainFragment.UpdateUiMessageEvent())
                }
            }
        } else {
            Preferences.weatherProviderError = context.getString(R.string.weather_provider_error_missing_key)
            Preferences.weatherProviderLocationError = ""

            WeatherHelper.removeWeather(
                context
            )
            EventBus.getDefault().post(MainFragment.UpdateUiMessageEvent())
        }
    }

    private suspend fun useWeatherApiProvider(context: Context) {
        if (Preferences.weatherProviderApiWeatherApi != "") {
            val repository = WeatherApiRepository()

            when (val response = repository.getWeather()) {
                is NetworkResponse.Success -> {
                    try {
                        val current = response.body["current"] as LinkedTreeMap<String, Any>?
                        current?.let {
                            val tempC = current["temp_c"] as Double
                            val tempF = current["temp_f"] as Double
                            val isDay = current["is_day"] as Double
                            val condition = current["condition"] as LinkedTreeMap<String, Any>
                            val iconCode = condition["code"] as Double

                            Preferences.weatherTemp = if (WeatherHelper.getTemperatureUnit(context) == "F") tempF.toFloat() else tempC.toFloat()
                            Preferences.weatherIcon = WeatherHelper.getWeatherApiIcon(iconCode.toInt(), isDay.toInt() == 1)
                            Preferences.weatherRealTempUnit = WeatherHelper.getTemperatureUnit(context)
                            MainWidget.updateWidget(context)

                            Preferences.weatherProviderError = ""
                            Preferences.weatherProviderLocationError = ""

                            EventBus.getDefault().post(MainFragment.UpdateUiMessageEvent())
                        }
                    } catch(ex: Exception) {
                        Preferences.weatherProviderError = context.getString(R.string.weather_provider_error_generic)
                        Preferences.weatherProviderLocationError = ""
                    } finally {
                        EventBus.getDefault().post(MainFragment.UpdateUiMessageEvent())
                    }
                }
                is NetworkResponse.ServerError -> {
                    when (response.code) {
                        401 -> {
                            Preferences.weatherProviderError = context.getString(R.string.weather_provider_error_invalid_key)
                            Preferences.weatherProviderLocationError = ""
                        }
                        403 -> {
                            Preferences.weatherProviderError = context.getString(R.string.weather_provider_error_expired_key)
                            Preferences.weatherProviderLocationError = ""
                        }
                        else -> {
                            Preferences.weatherProviderError = context.getString(R.string.weather_provider_error_generic)
                            Preferences.weatherProviderLocationError = ""
                        }
                    }

                    WeatherHelper.removeWeather(
                        context
                    )
                    EventBus.getDefault().post(MainFragment.UpdateUiMessageEvent())
                }
                else -> {
                    Preferences.weatherProviderError = context.getString(R.string.weather_provider_error_connection)
                    Preferences.weatherProviderLocationError = ""
                    EventBus.getDefault().post(MainFragment.UpdateUiMessageEvent())
                }
            }
        } else {
            Preferences.weatherProviderError = context.getString(R.string.weather_provider_error_missing_key)
            Preferences.weatherProviderLocationError = ""

            WeatherHelper.removeWeather(
                context
            )
            EventBus.getDefault().post(MainFragment.UpdateUiMessageEvent())
        }
    }

    private suspend fun useAccuweatherProvider(context: Context) {
        if (Preferences.weatherProviderApiAccuweather != "") {
//                val repository = AccuweatherRepository()

    //            when (val response = repository.getWeather()) {
    //                is NetworkResponse.Success -> {
    //                    try {
    //                        Log.d("ciao", response.body.toString())
    //                    } catch(ex: Exception) {
    //
//                Preferences.weatherProviderError = context.getString(R.string.weather_provider_error_missing_key)
//                Preferences.weatherProviderLocationError = ""
    //                    }
    //                }
    //                is NetworkResponse.ServerError -> {
    //                    WeatherHelper.removeWeather(
    //                        context
    //                    )
    //                }
//                Preferences.weatherProviderError = context.getString(R.string.weather_provider_error_missing_key)
//                Preferences.weatherProviderLocationError = ""
    //            EventBus.getDefault().post(MainFragment.UpdateUiMessageEvent())
    //            }

        } else {
            Preferences.weatherProviderError = context.getString(R.string.weather_provider_error_missing_key)
            Preferences.weatherProviderLocationError = ""

            WeatherHelper.removeWeather(
                context
            )
            EventBus.getDefault().post(MainFragment.UpdateUiMessageEvent())
        }
    }

    private suspend fun updatePrecipitationAlert(context: Context) {
        val requestedLat = Preferences.customLocationLat
        val requestedLon = Preferences.customLocationLon
        fun requestIsStillCurrent() = Preferences.showWeatherAlerts && Preferences.showWeather &&
            Preferences.customLocationLat == requestedLat && Preferences.customLocationLon == requestedLon

        try {
            val repository = OpenMeteoRepository()
            when (val response = executeWithRetry(times = 2) {
                repository.getPrecipitationForecast(requestedLat.toDouble(), requestedLon.toDouble())
            }) {
                is NetworkResponse.Success -> {
                    if (!requestIsStillCurrent()) return
                    val alert = WeatherAlertHelper.findNextAlert(response.body, System.currentTimeMillis())
                    Preferences.weatherPrecipitationType = alert?.type.orEmpty()
                    Preferences.weatherPrecipitationMinutes = alert?.minutes ?: -1
                }
                else -> {
                    if (requestIsStillCurrent()) {
                        Preferences.weatherPrecipitationType = ""
                        Preferences.weatherPrecipitationMinutes = -1
                    }
                }
            }
        } catch (ex: Exception) {
            Log.w("WeatherAlert", "Unable to refresh precipitation forecast", ex)
            if (requestIsStillCurrent()) {
                Preferences.weatherPrecipitationType = ""
                Preferences.weatherPrecipitationMinutes = -1
            }
        }
        if (requestIsStillCurrent()) {
            MainWidget.updateWidget(context)
            EventBus.getDefault().post(MainFragment.UpdateUiMessageEvent())
        }
    }

    private suspend fun useOpenMeteoProvider(context: Context) {
        // Keep the requested unit paired with this response. The user's setting may change
        // while the request is in flight; reading it again on response would mislabel F as C.
        val requestedUnit = WeatherHelper.getTemperatureUnit(context)
        val temperatureUnit = if (requestedUnit == "F") "fahrenheit" else "celsius"
        val repository = OpenMeteoRepository()
        when (val response = executeWithRetry(times = 3) {
            repository.getCurrentWeather(
                Preferences.customLocationLat.toDouble(),
                Preferences.customLocationLon.toDouble(),
                temperatureUnit
            )
        }) {
            is NetworkResponse.Success -> {
                try {
                    if (!WeatherHelper.isWeatherUnitStillSelected(
                            requestedUnit,
                            WeatherHelper.getTemperatureUnit(context)
                        )) {
                        Log.i("OpenMeteo", "Ignoring response fetched in $requestedUnit; current selection changed")
                        return
                    }
                    val current = response.body.current
                        ?: throw IllegalStateException("Open-Meteo response did not include current conditions")
                    Preferences.weatherTemp = current.temperature.toFloat()
                    Preferences.weatherIcon = WeatherHelper.getOpenMeteoIcon(current.weatherCode, current.isDay == 1)
                    Preferences.weatherRealTempUnit = requestedUnit
                    Preferences.weatherProviderError = ""
                    Preferences.weatherProviderLocationError = ""
                    MainWidget.updateWidget(context)
                } catch (ex: Exception) {
                    Log.e("OpenMeteo", "Unable to read current weather", ex)
                    Preferences.weatherProviderError = context.getString(R.string.weather_provider_error_generic)
                    Preferences.weatherProviderLocationError = ""
                    WeatherHelper.removeWeather(context)
                } finally {
                    EventBus.getDefault().post(MainFragment.UpdateUiMessageEvent())
                }
            }
            is NetworkResponse.ServerError -> {
                Preferences.weatherProviderError = context.getString(R.string.weather_provider_error_generic)
                Preferences.weatherProviderLocationError = ""
                WeatherHelper.removeWeather(context)
                EventBus.getDefault().post(MainFragment.UpdateUiMessageEvent())
            }
            else -> {
                Preferences.weatherProviderError = context.getString(R.string.weather_provider_error_connection)
                Preferences.weatherProviderLocationError = ""
                EventBus.getDefault().post(MainFragment.UpdateUiMessageEvent())
            }
        }
    }

    private suspend fun useBrightSkyProvider(context: Context) {
        val repository = BrightSkyRepository()
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date())

        when (val response = repository.getForecast(
            Preferences.customLocationLat.toDouble(),
            Preferences.customLocationLon.toDouble(),
            date
        )) {
            is NetworkResponse.Success -> {
                try {
                    val records = response.body.weather.orEmpty()
                    val formatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
                        timeZone = TimeZone.getTimeZone("UTC")
                    }
                    val now = System.currentTimeMillis()
                    val closest = records.mapNotNull { record ->
                        val temperature = record.temperature ?: return@mapNotNull null
                        val timestamp = runCatching { formatter.parse(record.timestamp.take(19))?.time }.getOrNull()
                            ?: return@mapNotNull null
                        Triple(record, temperature, timestamp)
                    }.minByOrNull { kotlin.math.abs(it.third - now) }
                        ?: throw IllegalStateException("Bright Sky returned no usable forecast for $date")

                    val (record, celsius, timestamp) = closest
                    val targetUnit = WeatherHelper.getTemperatureUnit(context)
                    val daytime = runCatching {
                        val hour = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = timestamp }
                            .get(Calendar.HOUR_OF_DAY)
                        hour in 7..19
                    }.getOrDefault(true)
                    Preferences.weatherTemp = if (targetUnit == "F") (celsius * 9.0 / 5.0 + 32.0).toFloat() else celsius.toFloat()
                    Preferences.weatherIcon = WeatherHelper.getBrightSkyIcon(record.icon, daytime)
                    Preferences.weatherRealTempUnit = targetUnit
                    Preferences.weatherProviderError = ""
                    Preferences.weatherProviderLocationError = ""
                    MainWidget.updateWidget(context)
                } catch (ex: Exception) {
                    Log.e("BrightSky", "Unable to read forecast", ex)
                    Preferences.weatherProviderError = context.getString(R.string.weather_provider_error_generic)
                    Preferences.weatherProviderLocationError = ""
                    WeatherHelper.removeWeather(context)
                } finally {
                    EventBus.getDefault().post(MainFragment.UpdateUiMessageEvent())
                }
            }
            is NetworkResponse.ServerError -> {
                Preferences.weatherProviderError = context.getString(R.string.weather_provider_error_generic)
                Preferences.weatherProviderLocationError = ""
                WeatherHelper.removeWeather(context)
                EventBus.getDefault().post(MainFragment.UpdateUiMessageEvent())
            }
            else -> {
                Preferences.weatherProviderError = context.getString(R.string.weather_provider_error_connection)
                Preferences.weatherProviderLocationError = ""
                EventBus.getDefault().post(MainFragment.UpdateUiMessageEvent())
            }
        }
    }

    private suspend fun useYrProvider(context: Context) {
        val repository = YrRepository()
        val locationKey = "${repository.formatYrCoordinate(Preferences.customLocationLat)},${repository.formatYrCoordinate(Preferences.customLocationLon)}"
        val nowMillis = System.currentTimeMillis()
        if (!YrRepository.shouldFetchWeather(
                nowMillis,
                Preferences.yrLastRequestAt,
                Preferences.yrLastRequestLocation,
                locationKey,
                MIN_YR_REQUEST_INTERVAL_MS
            )) {
            Log.i("YrWeather", "Skipping identical request within MET Norway's minimum cache interval")
            return
        }
        // Record attempts too: a failed request must not be retried against the same
        // coordinates until the provider's minimum interval has elapsed.
        Preferences.yrLastRequestAt = nowMillis
        Preferences.yrLastRequestLocation = locationKey

        when (val response = repository.getWeather()) {
            is NetworkResponse.Success -> {
                try {
                    val pp = response.body["properties"] as LinkedTreeMap<*, *>
                    val data = pp["timeseries"] as List<LinkedTreeMap<String, Any>>?
                    data?.let {
                        val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'")
                        for (item in data) {
                            val time = Calendar.getInstance().apply { time = format.parse(item["time"] as String)!! }
                            val now = Calendar.getInstance()
                            if (time.timeInMillis >= now.timeInMillis) {
                                val dd = item["data"] as LinkedTreeMap<*, *>
                                val instant = dd["instant"] as LinkedTreeMap<*, *>
                                val next = dd["next_1_hours"] as LinkedTreeMap<*, *>

                                val details = instant["details"] as LinkedTreeMap<*, *>
                                val temp = details["air_temperature"] as Double

                                val summary = next["summary"] as LinkedTreeMap<*, *>
                                val iconCode = summary["symbol_code"] as String

                                val targetUnit = WeatherHelper.getTemperatureUnit(context)
                                Preferences.weatherTemp = if (targetUnit == "F") (temp * 9.0 / 5.0 + 32.0).toFloat() else temp.toFloat()
                                Preferences.weatherIcon = WeatherHelper.getYRIcon(iconCode, now.get(Calendar.HOUR_OF_DAY) >= 22 || now.get(Calendar.HOUR_OF_DAY) <= 8)
                                Preferences.weatherRealTempUnit = targetUnit
                                MainWidget.updateWidget(context)

                                Preferences.weatherProviderError = ""
                                Preferences.weatherProviderLocationError = ""
                                break
                            }
                        }
                    }



                } catch(ex: Exception) {
                    ex.printStackTrace()
                    Preferences.weatherProviderError = context.getString(R.string.weather_provider_error_generic)
                    Preferences.weatherProviderLocationError = ""
                } finally {
                    EventBus.getDefault().post(MainFragment.UpdateUiMessageEvent())
                }
            }
            is NetworkResponse.ServerError -> {
                Preferences.weatherProviderError = context.getString(R.string.weather_provider_error_generic)
                Preferences.weatherProviderLocationError = ""
                WeatherHelper.removeWeather(
                    context
                )
                EventBus.getDefault().post(MainFragment.UpdateUiMessageEvent())
            }
            else -> {
                Preferences.weatherProviderError = context.getString(R.string.weather_provider_error_connection)
                Preferences.weatherProviderLocationError = ""
                EventBus.getDefault().post(MainFragment.UpdateUiMessageEvent())
            }
        }
    }
}