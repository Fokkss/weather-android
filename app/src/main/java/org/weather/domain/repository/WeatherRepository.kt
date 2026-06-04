package org.weather.domain.repository

import org.weather.domain.model.WeatherForecast
import org.weather.domain.model.WeatherLocation

interface WeatherRepository {
    suspend fun getForecast(location: WeatherLocation): WeatherForecast
    suspend fun searchLocations(query: String): List<WeatherLocation>
}
