package org.weather.domain.model

data class WeatherForecast(
    val location: WeatherLocation,
    val current: CurrentWeather,
    val hourly: List<HourlyForecast>,
    val daily: List<DailyForecast>,
)

data class CurrentWeather(
    val temperature: Double,
    val condition: WeatherCondition,
    val pressure: Double,
    val windSpeed: Double,
    val windDirection: Double,
    val sunrise: String,
    val sunset: String,
)

data class HourlyForecast(
    val time: String,
    val temperature: Double,
    val condition: WeatherCondition,
    val precipitationProbability: Int,
    val pressure: Double,
    val windSpeed: Double,
)

data class DailyForecast(
    val date: String,
    val minTemperature: Double,
    val maxTemperature: Double,
    val condition: WeatherCondition,
    val precipitationProbability: Int,
    val windSpeed: Double,
    val sunrise: String,
    val sunset: String,
)
