package org.weather.ui.detail

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.weather.domain.model.WeatherForecast
import org.weather.domain.model.WeatherLocation
import org.weather.domain.usecase.GetForecastUseCase
import org.weather.ui.home.userMessage

enum class ForecastMode {
    Hourly,
    Daily,
}

data class DetailUiState(
    val location: WeatherLocation,
    val forecast: WeatherForecast? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
    val mode: ForecastMode = ForecastMode.Hourly,
)

@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getForecast: GetForecastUseCase,
) : ViewModel() {
    private val location = WeatherLocation(
        name = Uri.decode(savedStateHandle["name"] ?: "Локация"),
        latitude = savedStateHandle.get<String>("lat")?.toDoubleOrNull() ?: 0.0,
        longitude = savedStateHandle.get<String>("lon")?.toDoubleOrNull() ?: 0.0,
    )

    private val _state = MutableStateFlow(DetailUiState(location = location))
    val state: StateFlow<DetailUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            runCatching { getForecast(location) }
                .onSuccess { forecast ->
                    _state.update {
                        it.copy(
                            forecast = forecast,
                            isLoading = false,
                            error = null,
                        )
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = error.userMessage("Не удалось загрузить подробный прогноз"),
                        )
                    }
                }
        }
    }

    fun setMode(mode: ForecastMode) {
        _state.update { it.copy(mode = mode) }
    }
}
