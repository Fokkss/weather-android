package org.weather.data.remote

import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenMeteoGeocodingApi {
    @GET("search")
    suspend fun search(
        @Query("name") name: String,
        @Query("count") count: Int = 8,
        @Query("language") language: String = "ru",
        @Query("format") format: String = "json",
    ): ResponseBody

    companion object {
        const val BASE_URL = "https://geocoding-api.open-meteo.com/v1/"
    }
}
