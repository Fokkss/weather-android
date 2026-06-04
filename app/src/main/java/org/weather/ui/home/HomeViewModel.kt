package org.weather.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.weather.domain.model.WeatherForecast
import org.weather.domain.model.WeatherLocation
import org.weather.domain.usecase.AddHomeToFavoritesUseCase
import org.weather.domain.usecase.GetCurrentDeviceLocationUseCase
import org.weather.domain.usecase.GetForecastUseCase
import org.weather.domain.usecase.ObserveHomeLocationUseCase
import org.weather.domain.usecase.SaveHomeLocationUseCase
import org.weather.domain.usecase.SearchLocationsUseCase
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

data class HomeUiState(
    val forecast: WeatherForecast? = null,
    val isWeatherLoading: Boolean = true,
    val weatherError: String? = null,
    val shouldRequestLocationOnStart: Boolean = false,
    val query: String = "",
    val searchResults: List<WeatherLocation> = emptyList(),
    val isSearching: Boolean = false,
    val searchError: String? = null,
    val isDetectingLocation: Boolean = false,
    val message: String? = null,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val observeHomeLocation: ObserveHomeLocationUseCase,
    private val getForecast: GetForecastUseCase,
    private val searchLocations: SearchLocationsUseCase,
    private val saveHomeLocation: SaveHomeLocationUseCase,
    private val getCurrentDeviceLocation: GetCurrentDeviceLocationUseCase,
    private val addHomeToFavorites: AddHomeToFavoritesUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            _state.update {
                it.copy(shouldRequestLocationOnStart = observeHomeLocation.currentOrNull() == null)
            }
        }
        viewModelScope.launch {
            observeHomeLocation().collectLatest { location ->
                loadWeather(location)
            }
        }
    }

    fun retry() {
        viewModelScope.launch {
            loadWeather(observeHomeLocation.current())
        }
    }

    fun onStartupLocationRequestConsumed() {
        _state.update { it.copy(shouldRequestLocationOnStart = false) }
    }

    fun search(query: String) {
        _state.update {
            it.copy(
                query = query,
                searchResults = if (query.length < 2) emptyList() else it.searchResults,
                searchError = null,
            )
        }

        if (query.length < 2) return

        viewModelScope.launch {
            _state.update { it.copy(isSearching = true) }
            runCatching { searchLocations(query) }
                .onSuccess { results ->
                    _state.update {
                        it.copy(
                            searchResults = results,
                            isSearching = false,
                            searchError = if (results.isEmpty()) "Ничего не найдено" else null,
                        )
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isSearching = false,
                            searchError = error.userMessage("Не удалось найти город"),
                        )
                    }
                }
        }
    }

    fun selectHomeLocation(location: WeatherLocation) {
        viewModelScope.launch {
            saveHomeLocation(location)
            _state.update {
                it.copy(
                    query = "",
                    searchResults = emptyList(),
                    searchError = null,
                    message = "Локация обновлена",
                )
            }
        }
    }

    fun detectCurrentLocation() {
        viewModelScope.launch {
            _state.update { it.copy(isDetectingLocation = true, message = null) }
            runCatching {
                getCurrentDeviceLocation() ?: error("Не удалось получить координаты.")
            }.onSuccess { location ->
                saveHomeLocation(location)
                _state.update {
                    it.copy(
                        isDetectingLocation = false,
                        message = "Текущая локация сохранена",
                    )
                }
            }.onFailure { error ->
                _state.update {
                    it.copy(
                        isDetectingLocation = false,
                        message = error.userMessage("Не удалось определить локацию"),
                    )
                }
            }
        }
    }

    fun onPermissionDenied() {
        _state.update { it.copy(message = "Без разрешения можно выбрать город вручную") }
    }

    fun addCurrentToFavorites() {
        viewModelScope.launch {
            runCatching { addHomeToFavorites() }
                .onSuccess { added ->
                    _state.update {
                        it.copy(message = if (added) "Добавлено в избранное" else "Эта локация уже в избранном")
                    }
                }
                .onFailure { error ->
                    _state.update { it.copy(message = error.userMessage("Не удалось добавить в избранное")) }
                }
        }
    }

    fun clearMessage() {
        _state.update { it.copy(message = null) }
    }

    private suspend fun loadWeather(location: WeatherLocation) {
        _state.update {
            it.copy(
                isWeatherLoading = true,
                weatherError = null,
                forecast = null,
            )
        }
        runCatching { getForecast(location) }
            .onSuccess { forecast ->
                _state.update {
                    it.copy(
                        forecast = forecast,
                        isWeatherLoading = false,
                        weatherError = null,
                    )
                }
            }
            .onFailure { error ->
                _state.update {
                    it.copy(
                        isWeatherLoading = false,
                        weatherError = error.userMessage("Не удалось загрузить прогноз"),
                    )
                }
            }
    }
}

fun Throwable.userMessage(fallback: String): String {
    val rawMessage = localizedMessage.orEmpty()
    return when {
        this is UnknownHostException || rawMessage.contains("Unable to resolve host", ignoreCase = true) ->
            "Нет доступа к Open-Meteo."

        this is SocketTimeoutException ->
            "Open-Meteo отвечает слишком долго. Попробуйте еще раз."

        this is IOException ->
            "Не удалось подключиться к Open-Meteo. "

        rawMessage.isNotBlank() -> rawMessage
        else -> fallback
    }
}
