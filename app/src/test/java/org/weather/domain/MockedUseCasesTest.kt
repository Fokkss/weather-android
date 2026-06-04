package org.weather.domain

import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.weather.domain.model.TemperatureUnit
import org.weather.domain.model.ThemeMode
import org.weather.domain.model.WeatherForecast
import org.weather.domain.model.WeatherLocation
import org.weather.domain.repository.SavedLocationRepository
import org.weather.domain.repository.SettingsRepository
import org.weather.domain.repository.WeatherRepository
import org.weather.domain.usecase.AddHomeToFavoritesUseCase
import org.weather.domain.usecase.GetForecastUseCase
import org.weather.domain.usecase.ObserveHomeLocationUseCase
import org.weather.domain.usecase.RenameFavoriteUseCase
import org.weather.domain.usecase.SearchLocationsUseCase
import org.weather.domain.usecase.SetTemperatureUnitUseCase
import org.weather.domain.usecase.SetThemeModeUseCase

class MockedUseCasesTest {
    private val location = WeatherLocation(
        id = 7,
        name = "Санкт-Петербург",
        country = "Россия",
        latitude = 59.9386,
        longitude = 30.3141,
    )

    @Test
    fun `search trims query and delegates to weather repository`() = runTest {
        val repository = mockk<WeatherRepository>()
        coEvery { repository.searchLocations(any()) } returns emptyList()
        val useCase = SearchLocationsUseCase(repository)

        val result = useCase("  питер  ")

        assertEquals(emptyList<WeatherLocation>(), result)
        coVerify(exactly = 1) { repository.searchLocations("питер") }
    }

    @Test
    fun `short search query does not call weather repository`() = runTest {
        val repository = mockk<WeatherRepository>(relaxed = true)
        val useCase = SearchLocationsUseCase(repository)

        val result = useCase("п")

        assertEquals(emptyList<WeatherLocation>(), result)
        coVerify(exactly = 0) { repository.searchLocations(any()) }
    }

    @Test
    fun `get forecast delegates to weather repository`() = runTest {
        val repository = mockk<WeatherRepository>()
        val forecast = mockk<WeatherForecast>()
        coEvery { repository.getForecast(location) } returns forecast
        val useCase = GetForecastUseCase(repository)

        val result = useCase(location)

        assertEquals(forecast, result)
        coVerify(exactly = 1) { repository.getForecast(location) }
    }

    @Test
    fun `add home to favorites stores location when it is not duplicated`() = runTest {
        val repository = mockk<SavedLocationRepository>()
        every { repository.observeHomeLocation() } returns flowOf(location)
        coEvery { repository.isFavorite(location) } returns false
        coEvery { repository.addFavorite(location) } just Runs
        val useCase = AddHomeToFavoritesUseCase(
            repository = repository,
            observeHomeLocation = ObserveHomeLocationUseCase(repository),
        )

        val added = useCase()

        assertTrue(added)
        coVerify(exactly = 1) { repository.addFavorite(location) }
    }

    @Test
    fun `add home to favorites skips duplicate location`() = runTest {
        val repository = mockk<SavedLocationRepository>()
        every { repository.observeHomeLocation() } returns flowOf(location)
        coEvery { repository.isFavorite(location) } returns true
        val useCase = AddHomeToFavoritesUseCase(
            repository = repository,
            observeHomeLocation = ObserveHomeLocationUseCase(repository),
        )

        val added = useCase()

        assertFalse(added)
        coVerify(exactly = 0) { repository.addFavorite(any()) }
    }

    @Test
    fun `rename favorite trims non blank name before saving`() = runTest {
        val repository = mockk<SavedLocationRepository>()
        coEvery { repository.renameFavorite(7, "Питер") } just Runs
        val useCase = RenameFavoriteUseCase(repository)

        useCase(7, "  Питер  ")

        coVerify(exactly = 1) { repository.renameFavorite(7, "Питер") }
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rename favorite rejects blank name`() = runTest {
        val repository = mockk<SavedLocationRepository>(relaxed = true)
        val useCase = RenameFavoriteUseCase(repository)

        useCase(7, "   ")
    }

    @Test
    fun `settings use cases delegate selected values`() = runTest {
        val repository = mockk<SettingsRepository>()
        coEvery { repository.setTemperatureUnit(TemperatureUnit.Fahrenheit) } just Runs
        coEvery { repository.setThemeMode(ThemeMode.Dark) } just Runs

        SetTemperatureUnitUseCase(repository)(TemperatureUnit.Fahrenheit)
        SetThemeModeUseCase(repository)(ThemeMode.Dark)

        coVerify(exactly = 1) { repository.setTemperatureUnit(TemperatureUnit.Fahrenheit) }
        coVerify(exactly = 1) { repository.setThemeMode(ThemeMode.Dark) }
    }
}
