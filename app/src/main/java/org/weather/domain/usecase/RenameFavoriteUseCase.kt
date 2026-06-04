package org.weather.domain.usecase

import javax.inject.Inject
import org.weather.domain.repository.SavedLocationRepository

class RenameFavoriteUseCase @Inject constructor(
    private val repository: SavedLocationRepository,
) {
    suspend operator fun invoke(id: Long, name: String) {
        require(name.isNotBlank()) { "Название не может быть пустым" }
        repository.renameFavorite(id, name.trim())
    }
}
