package org.weather.data.remote

import javax.inject.Inject
import kotlinx.serialization.json.Json
import org.weather.data.remote.dto.DailyDto
import org.weather.data.remote.dto.ForecastDto
import org.weather.data.remote.dto.GeocodingResponseDto
import org.weather.data.remote.dto.HourlyDto
import org.weather.domain.model.CurrentWeather
import org.weather.domain.model.DailyForecast
import org.weather.domain.model.HourlyForecast
import org.weather.domain.model.WeatherCodeMapper
import org.weather.domain.model.WeatherForecast
import org.weather.domain.model.WeatherLocation
import org.weather.domain.repository.WeatherRepository

class OpenMeteoWeatherRepository @Inject constructor(
    private val weatherApi: OpenMeteoWeatherApi,
    private val geocodingApi: OpenMeteoGeocodingApi,
    private val json: Json,
) : WeatherRepository {
    override suspend fun getForecast(location: WeatherLocation): WeatherForecast {
        val body = runCatching {
            weatherApi.forecast(
                latitude = location.latitude,
                longitude = location.longitude,
            ).string()
        }.getOrElse {
            weatherApi.ecmwfForecast(
                latitude = location.latitude,
                longitude = location.longitude,
            ).string()
        }

        return json.decodeFromString<ForecastDto>(body).toDomain(location)
    }

    override suspend fun searchLocations(query: String): List<WeatherLocation> {
        val locations = linkedMapOf<String, WeatherLocation>()

        for (candidate in query.searchCandidates()) {
            val body = geocodingApi.search(name = candidate).string()
            val results = json.decodeFromString<GeocodingResponseDto>(body)
                .results
                .map {
                    WeatherLocation(
                        name = it.name,
                        country = it.country,
                        admin1 = it.admin1,
                        latitude = it.latitude,
                        longitude = it.longitude,
                    )
                }

            results.forEach { location ->
                locations[location.coordinateKey()] = location
            }
            if (locations.isNotEmpty()) break
        }

        return locations.values.toList()
    }
}

private fun String.searchCandidates(): List<String> {
    val original = trim()
    val normalized = original
        .lowercase()
        .replace("ё", "е")
        .replace(Regex("[\\s\\-.]+"), " ")
        .trim()

    val aliases = when (normalized) {
        "питер", "спб", "санкт петербург", "ленинград", "saint petersburg", "st petersburg" ->
            listOf("Санкт-Петербург", "Saint Petersburg")

        "мск", "москва", "moscow" ->
            listOf("Москва", "Moscow")

        "нижний новгород", "нн", "nizhny novgorod" ->
            listOf("Нижний Новгород", "Nizhny Novgorod")

        "екатеринбург", "екб", "yekaterinburg", "ekaterinburg" ->
            listOf("Екатеринбург", "Yekaterinburg")

        else -> emptyList()
    }

    return (listOf(original) + aliases)
        .filter { it.isNotBlank() }
        .distinct()
}

private fun WeatherLocation.coordinateKey(): String =
    "%.4f:%.4f".format(latitude, longitude)

private fun ForecastDto.toDomain(location: WeatherLocation): WeatherForecast {
    val currentDto = requireNotNull(current) { "Open-Meteo не вернул текущую погоду" }
    val dailyDto = daily ?: DailyDto()
    val hourlyDto = hourly ?: HourlyDto()

    val currentWeatherCode = currentDto.weatherCode ?: 0
    val current = CurrentWeather(
        temperature = currentDto.temperature ?: 0.0,
        condition = WeatherCodeMapper.fromCode(currentWeatherCode),
        pressure = currentDto.pressure ?: 0.0,
        windSpeed = currentDto.windSpeed ?: 0.0,
        windDirection = currentDto.windDirection ?: 0.0,
        sunrise = dailyDto.sunrise.firstOrNull().orEmpty(),
        sunset = dailyDto.sunset.firstOrNull().orEmpty(),
    )

    return WeatherForecast(
        location = location,
        current = current,
        hourly = hourlyDto.toDomain(),
        daily = dailyDto.toDomain(),
    )
}

private fun HourlyDto.toDomain(): List<HourlyForecast> =
    time.take(24).mapIndexed { index, timeValue ->
        val weatherCode = weatherCode.getOrNull(index) ?: 0
        HourlyForecast(
            time = timeValue,
            temperature = temperature.getOrNull(index) ?: 0.0,
            condition = WeatherCodeMapper.fromCode(weatherCode),
            precipitationProbability = precipitationProbability.getOrNull(index) ?: 0,
            pressure = pressure.getOrNull(index) ?: 0.0,
            windSpeed = windSpeed.getOrNull(index) ?: 0.0,
        )
    }

private fun DailyDto.toDomain(): List<DailyForecast> =
    time.mapIndexed { index, date ->
        val weatherCode = weatherCode.getOrNull(index) ?: 0
        DailyForecast(
            date = date,
            minTemperature = minTemperature.getOrNull(index) ?: 0.0,
            maxTemperature = maxTemperature.getOrNull(index) ?: 0.0,
            condition = WeatherCodeMapper.fromCode(weatherCode),
            precipitationProbability = precipitationProbability.getOrNull(index) ?: 0,
            windSpeed = windSpeed.getOrNull(index) ?: 0.0,
            sunrise = sunrise.getOrNull(index).orEmpty(),
            sunset = sunset.getOrNull(index).orEmpty(),
        )
    }
