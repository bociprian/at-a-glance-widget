package com.tommasoberlose.anotherwidget.network.repository

import com.haroldadmin.cnradapter.NetworkResponseAdapterFactory
import com.tommasoberlose.anotherwidget.global.Preferences
import com.tommasoberlose.anotherwidget.network.api.ApiServices
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.math.BigDecimal
import java.math.RoundingMode

class YrRepository {

    /* YR */
    private val apiServiceYr: ApiServices.YrService = getRetrofit().create(ApiServices.YrService::class.java)
    suspend fun getWeather() = apiServiceYr.getWeather(
        formatCoordinate(Preferences.customLocationLat),
        formatCoordinate(Preferences.customLocationLon)
    )

    private fun formatCoordinate(value: String): String = formatYrCoordinate(value)

    internal fun formatYrCoordinate(value: String): String =
        BigDecimal(value).setScale(4, RoundingMode.DOWN).toPlainString()

    companion object {
        internal fun shouldFetchWeather(
            nowMillis: Long,
            lastRequestAt: Long,
            lastRequestLocation: String,
            currentLocation: String,
            minimumIntervalMillis: Long = 3 * 60 * 60 * 1000L
        ): Boolean = lastRequestAt == 0L || lastRequestLocation != currentLocation ||
            nowMillis - lastRequestAt >= minimumIntervalMillis

        private const val BASE_URL_YR = "https://api.met.no/weatherapi/locationforecast/2.0/"

        private fun getRetrofit(): Retrofit {
            return Retrofit.Builder()
                .baseUrl(BASE_URL_YR)
                .addConverterFactory(GsonConverterFactory.create())
                .addCallAdapterFactory(NetworkResponseAdapterFactory())
                .build()
        }
    }
}