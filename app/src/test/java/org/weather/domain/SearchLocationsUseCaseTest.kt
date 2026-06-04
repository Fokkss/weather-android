package org.weather.domain

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.weather.domain.model.WeatherForecast
import org.weather.domain.model.WeatherLocation
import org.weather.domain.repository.WeatherRepository
import org.weather.domain.usecase.SearchLocationsUseCase

class SearchLocationsUseCaseTest {
    @Test
    fun `short query returns empty list without touching repository`() = runTest {
        val repository = FakeWeatherRepository()
        val useCase = SearchLocationsUseCase(repository)

        val result = useCase("п")

        assertEquals(emptyList<WeatherLocation>(), result)
        assertFalse(repository.wasSearchCalled)
    }
}

private class FakeWeatherRepository : WeatherRepository {
    var wasSearchCalled = false

    override suspend fun getForecast(location: WeatherLocation): WeatherForecast {
        error("Not needed in this test")
    }

    override suspend fun searchLocations(query: String): List<WeatherLocation> {
        wasSearchCalled = true
        return emptyList()
    }
}
