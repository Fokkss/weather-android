package org.weather.domain.usecase

import javax.inject.Inject
import org.weather.domain.model.WeatherLocation
import org.weather.domain.repository.SavedLocationRepository

class ReplaceFavoriteUseCase @Inject constructor(
    private val repository: SavedLocationRepository,
) {
    suspend operator fun invoke(id: Long, location: WeatherLocation) {
        repository.replaceFavorite(id, location)
    }
}
