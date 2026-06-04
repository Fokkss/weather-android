package org.weather.data.local

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.weather.domain.model.WeatherLocation
import org.weather.domain.repository.SavedLocationRepository

class RoomSavedLocationRepository @Inject constructor(
    private val dao: LocationDao,
) : SavedLocationRepository {
    override fun observeHomeLocation(): Flow<WeatherLocation?> =
        dao.observeHomeLocation().map { it?.toDomain() }

    override fun observeFavorites(): Flow<List<WeatherLocation>> =
        dao.observeFavorites().map { favorites -> favorites.map { it.toDomain() } }

    override suspend fun saveHomeLocation(location: WeatherLocation) {
        dao.saveHomeLocation(location.toHomeEntity())
    }

    override suspend fun addFavorite(location: WeatherLocation) {
        dao.upsertFavorite(location.copy(id = null).toFavoriteEntity())
    }

    override suspend fun deleteFavorite(id: Long) {
        dao.deleteFavorite(id)
    }

    override suspend fun renameFavorite(id: Long, name: String) {
        dao.renameFavorite(id, name)
    }

    override suspend fun replaceFavorite(id: Long, location: WeatherLocation) {
        dao.replaceFavorite(
            id = id,
            name = location.name,
            country = location.country,
            admin1 = location.admin1,
            latitude = location.latitude,
            longitude = location.longitude,
        )
    }

    override suspend fun isFavorite(location: WeatherLocation): Boolean =
        dao.existsByCoordinates(location.latitude, location.longitude)
}
