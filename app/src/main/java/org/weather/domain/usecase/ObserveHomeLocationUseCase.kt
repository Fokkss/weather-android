package org.weather.domain.usecase

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.weather.domain.model.WeatherLocation
import org.weather.domain.repository.SavedLocationRepository

class ObserveHomeLocationUseCase @Inject constructor(
    private val repository: SavedLocationRepository,
) {
    operator fun invoke(): Flow<WeatherLocation> =
        repository.observeHomeLocation().map { it ?: WeatherLocation.defaultHome() }

    suspend fun current(): WeatherLocation = invoke().first()

    suspend fun currentOrNull(): WeatherLocation? = repository.observeHomeLocation().first()
}
