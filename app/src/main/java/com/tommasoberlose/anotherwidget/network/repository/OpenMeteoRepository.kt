package com.tommasoberlose.anotherwidget.network.repository

import com.haroldadmin.cnradapter.NetworkResponseAdapterFactory
import com.tommasoberlose.anotherwidget.network.api.ApiServices
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class OpenMeteoRepository {
    private val service = getRetrofit().create(ApiServices.OpenMeteoService::class.java)

    suspend fun getCurrentWeather(latitude: Double, longitude: Double, temperatureUnit: String) =
        service.getCurrentWeather(latitude, longitude, temperatureUnit = temperatureUnit)

    suspend fun getPrecipitationForecast(latitude: Double, longitude: Double) =
        service.getPrecipitationForecast(latitude, longitude)

    companion object {
        private const val BASE_URL = "https://api.open-meteo.com/"

        private fun getRetrofit(): Retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .addCallAdapterFactory(NetworkResponseAdapterFactory())
            .build()
    }
}
