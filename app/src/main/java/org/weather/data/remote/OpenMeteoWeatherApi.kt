package org.weather.data.remote

import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenMeteoWeatherApi {
    @GET("forecast")
    suspend fun forecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = CURRENT_FIELDS,
        @Query("hourly") hourly: String = HOURLY_FIELDS,
        @Query("daily") daily: String = DAILY_FIELDS,
        @Query("timezone") timezone: String = "auto",
        @Query("forecast_days") forecastDays: Int = 7,
    ): ResponseBody

    @GET("ecmwf")
    suspend fun ecmwfForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = CURRENT_FIELDS,
        @Query("hourly") hourly: String = HOURLY_FIELDS,
        @Query("daily") daily: String = DAILY_FIELDS,
        @Query("timezone") timezone: String = "auto",
        @Query("forecast_days") forecastDays: Int = 7,
    ): ResponseBody

    companion object {
        const val BASE_URL = "https://api.open-meteo.com/v1/"
        private const val CURRENT_FIELDS =
            "temperature_2m,weather_code,pressure_msl,wind_speed_10m,wind_direction_10m"
        private const val HOURLY_FIELDS =
            "temperature_2m,weather_code,precipitation_probability,pressure_msl,wind_speed_10m"
        private const val DAILY_FIELDS =
            "weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max,wind_speed_10m_max,sunrise,sunset"
    }
}
