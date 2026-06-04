package org.weather.domain.repository

import kotlinx.coroutines.flow.Flow
import org.weather.domain.model.AppSettings
import org.weather.domain.model.TemperatureUnit
import org.weather.domain.model.ThemeMode

interface SettingsRepository {
    fun observeSettings(): Flow<AppSettings>
    suspend fun setTemperatureUnit(unit: TemperatureUnit)
    suspend fun setThemeMode(mode: ThemeMode)
}
