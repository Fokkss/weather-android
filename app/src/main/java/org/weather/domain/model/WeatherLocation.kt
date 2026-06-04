package org.weather.domain.model

import kotlin.math.abs

data class WeatherLocation(
    val id: Long? = null,
    val name: String,
    val country: String? = null,
    val admin1: String? = null,
    val latitude: Double,
    val longitude: Double,
) {
    val subtitle: String
        get() = listOfNotNull(admin1, country).distinct().joinToString(", ")

    val displayName: String
        get() = if (subtitle.isBlank()) name else "$name, $subtitle"

    fun sameCoordinatesAs(other: WeatherLocation): Boolean =
        abs(latitude - other.latitude) < COORDINATE_EPSILON &&
            abs(longitude - other.longitude) < COORDINATE_EPSILON

    companion object {
        private const val COORDINATE_EPSILON = 0.0001

        fun defaultHome(): WeatherLocation = WeatherLocation(
            name = "Санкт-Петербург",
            country = "Россия",
            latitude = 59.9386,
            longitude = 30.3141,
        )
    }
}
