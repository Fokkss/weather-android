package org.weather.domain.usecase

import javax.inject.Inject
import org.weather.domain.repository.SavedLocationRepository

class DeleteFavoriteUseCase @Inject constructor(
    private val repository: SavedLocationRepository,
) {
    suspend operator fun invoke(id: Long) {
        repository.deleteFavorite(id)
    }
}
