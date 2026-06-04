package org.weather.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.weather.domain.model.WeatherLocation

@Entity(tableName = "home_location")
data class HomeLocationEntity(
    @PrimaryKey
    val id: Int = HOME_LOCATION_ID,
    val name: String,
    val country: String?,
    val admin1: String?,
    val latitude: Double,
    val longitude: Double,
)

const val HOME_LOCATION_ID = 0

fun HomeLocationEntity.toDomain(): WeatherLocation = WeatherLocation(
    name = name,
    country = country,
    admin1 = admin1,
    latitude = latitude,
    longitude = longitude,
)

fun WeatherLocation.toHomeEntity(): HomeLocationEntity = HomeLocationEntity(
    name = name,
    country = country,
    admin1 = admin1,
    latitude = latitude,
    longitude = longitude,
)
