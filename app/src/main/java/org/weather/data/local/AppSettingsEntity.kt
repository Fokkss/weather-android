package org.weather.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.weather.domain.model.AppSettings
import org.weather.domain.model.TemperatureUnit
import org.weather.domain.model.ThemeMode

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey
    val id: Int = APP_SETTINGS_ID,
    val temperatureUnit: String = TemperatureUnit.Celsius.name,
    val themeMode: String = ThemeMode.System.name,
)

const val APP_SETTINGS_ID = 0

fun AppSettingsEntity.toDomain(): AppSettings = AppSettings(
    temperatureUnit = enumValueOrDefault(temperatureUnit, TemperatureUnit.Celsius),
    themeMode = enumValueOrDefault(themeMode, ThemeMode.System),
)

fun AppSettings.toEntity(): AppSettingsEntity = AppSettingsEntity(
    temperatureUnit = temperatureUnit.name,
    themeMode = themeMode.name,
)

private inline fun <reified T : Enum<T>> enumValueOrDefault(value: String, default: T): T =
    runCatching { enumValueOf<T>(value) }.getOrDefault(default)
