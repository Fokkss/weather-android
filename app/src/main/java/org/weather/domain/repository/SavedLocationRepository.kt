package org.weather.domain.repository

import kotlinx.coroutines.flow.Flow
import org.weather.domain.model.WeatherLocation

interface SavedLocationRepository {
    fun observeHomeLocation(): Flow<WeatherLocation?>
    fun observeFavorites(): Flow<List<WeatherLocation>>
    suspend fun saveHomeLocation(location: WeatherLocation)
    suspend fun addFavorite(location: WeatherLocation)
    suspend fun deleteFavorite(id: Long)
    suspend fun renameFavorite(id: Long, name: String)
    suspend fun replaceFavorite(id: Long, location: WeatherLocation)
    suspend fun isFavorite(location: WeatherLocation): Boolean
}
