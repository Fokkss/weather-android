package org.weather.domain.usecase

import javax.inject.Inject
import org.weather.domain.model.WeatherForecast
import org.weather.domain.model.WeatherLocation
import org.weather.domain.repository.WeatherRepository

class GetForecastUseCase @Inject constructor(
    private val repository: WeatherRepository,
) {
    suspend operator fun invoke(location: WeatherLocation): WeatherForecast =
        repository.getForecast(location)
}
