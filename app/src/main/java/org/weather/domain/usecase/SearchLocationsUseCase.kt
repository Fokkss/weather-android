package org.weather.domain.usecase

import javax.inject.Inject
import org.weather.domain.model.WeatherLocation
import org.weather.domain.repository.WeatherRepository

class SearchLocationsUseCase @Inject constructor(
    private val repository: WeatherRepository,
) {
    suspend operator fun invoke(query: String): List<WeatherLocation> {
        if (query.trim().length < 2) return emptyList()
        return repository.searchLocations(query.trim())
    }
}
