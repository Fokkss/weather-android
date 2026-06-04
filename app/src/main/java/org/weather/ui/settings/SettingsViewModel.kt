package org.weather.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.weather.domain.model.AppSettings
import org.weather.domain.model.TemperatureUnit
import org.weather.domain.model.ThemeMode
import org.weather.domain.usecase.ObserveSettingsUseCase
import org.weather.domain.usecase.SetTemperatureUnitUseCase
import org.weather.domain.usecase.SetThemeModeUseCase

@HiltViewModel
class SettingsViewModel @Inject constructor(
    observeSettings: ObserveSettingsUseCase,
    private val setTemperatureUnit: SetTemperatureUnitUseCase,
    private val setThemeMode: SetThemeModeUseCase,
) : ViewModel() {
    private val _settings = MutableStateFlow(AppSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    init {
        viewModelScope.launch {
            observeSettings().collect { settings ->
                _settings.update { settings }
            }
        }
    }

    fun selectTemperatureUnit(unit: TemperatureUnit) {
        viewModelScope.launch {
            setTemperatureUnit(unit)
        }
    }

    fun selectThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            setThemeMode(mode)
        }
    }
}
