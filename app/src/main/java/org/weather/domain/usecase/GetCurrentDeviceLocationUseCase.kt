package org.weather.domain.usecase

import javax.inject.Inject
import org.weather.domain.model.WeatherLocation
import org.weather.domain.repository.DeviceLocationRepository

class GetCurrentDeviceLocationUseCase @Inject constructor(
    private val repository: DeviceLocationRepository,
) {
    suspend operator fun invoke(): WeatherLocation? = repository.getCurrentLocation()
}
