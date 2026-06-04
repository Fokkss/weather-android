package org.weather.domain.usecase

import javax.inject.Inject
import org.weather.domain.repository.SavedLocationRepository

class AddHomeToFavoritesUseCase @Inject constructor(
    private val repository: SavedLocationRepository,
    private val observeHomeLocation: ObserveHomeLocationUseCase,
) {
    suspend operator fun invoke(): Boolean {
        val location = observeHomeLocation.current()
        if (repository.isFavorite(location)) return false

        repository.addFavorite(location)
        return true
    }
}
