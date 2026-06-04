package org.weather.data.local

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.weather.domain.model.AppSettings
import org.weather.domain.model.TemperatureUnit
import org.weather.domain.model.ThemeMode
import org.weather.domain.repository.SettingsRepository

class RoomSettingsRepository @Inject constructor(
    private val dao: SettingsDao,
) : SettingsRepository {
    override fun observeSettings(): Flow<AppSettings> =
        dao.observeSettings().map { it?.toDomain() ?: AppSettings() }

    override suspend fun setTemperatureUnit(unit: TemperatureUnit) {
        val current = observeSettings().first()
        dao.saveSettings(current.copy(temperatureUnit = unit).toEntity())
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        val current = observeSettings().first()
        dao.saveSettings(current.copy(themeMode = mode).toEntity())
    }
}
