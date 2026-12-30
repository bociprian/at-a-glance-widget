package com.tommasoberlose.anotherwidget.network.repository

import com.haroldadmin.cnradapter.NetworkResponseAdapterFactory
import com.tommasoberlose.anotherwidget.network.api.ApiServices
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class BrightSkyRepository {
    private val service = getRetrofit().create(ApiServices.BrightSkyService::class.java)

    suspend fun getForecast(latitude: Double, longitude: Double, date: String) =
        service.getForecast(latitude, longitude, date)

    companion object {
        private const val BASE_URL = "https://api.brightsky.dev/"

        private fun getRetrofit(): Retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .addCallAdapterFactory(NetworkResponseAdapterFactory())
            .build()
    }
}
