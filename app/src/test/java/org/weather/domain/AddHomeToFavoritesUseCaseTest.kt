package org.weather.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.weather.domain.model.WeatherLocation
import org.weather.domain.repository.SavedLocationRepository
import org.weather.domain.usecase.AddHomeToFavoritesUseCase
import org.weather.domain.usecase.ObserveHomeLocationUseCase

class AddHomeToFavoritesUseCaseTest {
    private val home = WeatherLocation(
        name = "Санкт-Петербург",
        country = "Россия",
        latitude = 59.9386,
        longitude = 30.3141,
    )

    @Test
    fun `adds home location when it is not favorite yet`() = runTest {
        val repository = FakeSavedLocationRepository(homeLocation = home)
        val useCase = AddHomeToFavoritesUseCase(
            repository = repository,
            observeHomeLocation = ObserveHomeLocationUseCase(repository),
        )

        val added = useCase()

        assertTrue(added)
        assertEquals(listOf(home), repository.favoriteSnapshot())
    }

    @Test
    fun `does not add duplicate favorite`() = runTest {
        val repository = FakeSavedLocationRepository(homeLocation = home)
        repository.addFavorite(home)
        val useCase = AddHomeToFavoritesUseCase(
            repository = repository,
            observeHomeLocation = ObserveHomeLocationUseCase(repository),
        )

        val added = useCase()

        assertFalse(added)
        assertEquals(1, repository.favoriteSnapshot().size)
    }
}

private class FakeSavedLocationRepository(
    homeLocation: WeatherLocation?,
) : SavedLocationRepository {
    private val home = MutableStateFlow(homeLocation)
    private val favorites = MutableStateFlow<List<WeatherLocation>>(emptyList())

    override fun observeHomeLocation(): Flow<WeatherLocation?> = home

    override fun observeFavorites(): Flow<List<WeatherLocation>> = favorites

    override suspend fun saveHomeLocation(location: WeatherLocation) {
        home.value = location
    }

    override suspend fun addFavorite(location: WeatherLocation) {
        favorites.value = favorites.value + location
    }

    override suspend fun deleteFavorite(id: Long) {
        favorites.value = favorites.value.filterNot { it.id == id }
    }

    override suspend fun renameFavorite(id: Long, name: String) {
        favorites.value = favorites.value.map {
            if (it.id == id) it.copy(name = name) else it
        }
    }

    override suspend fun replaceFavorite(id: Long, location: WeatherLocation) {
        favorites.value = favorites.value.map {
            if (it.id == id) location.copy(id = id) else it
        }
    }

    override suspend fun isFavorite(location: WeatherLocation): Boolean =
        favorites.value.any { it.sameCoordinatesAs(location) }

    fun favoriteSnapshot(): List<WeatherLocation> = favorites.value
}
