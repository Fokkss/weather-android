package org.weather.domain.usecase

import javax.inject.Inject
import org.weather.domain.model.WeatherLocation
import org.weather.domain.repository.SavedLocationRepository

class SaveHomeLocationUseCase @Inject constructor(
    private val repository: SavedLocationRepository,
) {
    suspend operator fun invoke(location: WeatherLocation) {
        repository.saveHomeLocation(location)
    }
}
