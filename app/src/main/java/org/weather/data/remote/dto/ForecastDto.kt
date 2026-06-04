package org.weather.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ForecastDto(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val timezone: String? = null,
    val current: CurrentWeatherDto? = null,
    val hourly: HourlyDto? = null,
    val daily: DailyDto? = null,
)

@Serializable
data class CurrentWeatherDto(
    val time: String? = null,
    @SerialName("temperature_2m")
    val temperature: Double? = null,
    @SerialName("weather_code")
    val weatherCode: Int? = null,
    @SerialName("pressure_msl")
    val pressure: Double? = null,
    @SerialName("wind_speed_10m")
    val windSpeed: Double? = null,
    @SerialName("wind_direction_10m")
    val windDirection: Double? = null,
)

@Serializable
data class HourlyDto(
    val time: List<String> = emptyList(),
    @SerialName("temperature_2m")
    val temperature: List<Double?> = emptyList(),
    @SerialName("weather_code")
    val weatherCode: List<Int?> = emptyList(),
    @SerialName("precipitation_probability")
    val precipitationProbability: List<Int?> = emptyList(),
    @SerialName("pressure_msl")
    val pressure: List<Double?> = emptyList(),
    @SerialName("wind_speed_10m")
    val windSpeed: List<Double?> = emptyList(),
)

@Serializable
data class DailyDto(
    val time: List<String> = emptyList(),
    @SerialName("weather_code")
    val weatherCode: List<Int?> = emptyList(),
    @SerialName("temperature_2m_max")
    val maxTemperature: List<Double?> = emptyList(),
    @SerialName("temperature_2m_min")
    val minTemperature: List<Double?> = emptyList(),
    @SerialName("precipitation_probability_max")
    val precipitationProbability: List<Int?> = emptyList(),
    @SerialName("wind_speed_10m_max")
    val windSpeed: List<Double?> = emptyList(),
    val sunrise: List<String> = emptyList(),
    val sunset: List<String> = emptyList(),
)
