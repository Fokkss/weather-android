package org.weather.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import org.weather.domain.model.WeatherLocation

@Entity(
    tableName = "favorite_locations",
    indices = [Index(value = ["latitude", "longitude"], unique = true)],
)
data class FavoriteLocationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val country: String?,
    val admin1: String?,
    val latitude: Double,
    val longitude: Double,
)

fun FavoriteLocationEntity.toDomain(): WeatherLocation = WeatherLocation(
    id = id,
    name = name,
    country = country,
    admin1 = admin1,
    latitude = latitude,
    longitude = longitude,
)

fun WeatherLocation.toFavoriteEntity(): FavoriteLocationEntity = FavoriteLocationEntity(
    id = id ?: 0,
    name = name,
    country = country,
    admin1 = admin1,
    latitude = latitude,
    longitude = longitude,
)
