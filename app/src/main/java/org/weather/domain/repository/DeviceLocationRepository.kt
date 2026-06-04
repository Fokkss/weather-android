package org.weather.domain.repository

import org.weather.domain.model.WeatherLocation

interface DeviceLocationRepository {
    suspend fun getCurrentLocation(): WeatherLocation?
}
