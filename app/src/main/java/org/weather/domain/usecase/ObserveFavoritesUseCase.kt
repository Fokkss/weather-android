package org.weather.domain.usecase

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import org.weather.domain.model.WeatherLocation
import org.weather.domain.repository.SavedLocationRepository

class ObserveFavoritesUseCase @Inject constructor(
    private val repository: SavedLocationRepository,
) {
    operator fun invoke(): Flow<List<WeatherLocation>> = repository.observeFavorites()
}
