package org.weather.domain.model

data class AppSettings(
    val temperatureUnit: TemperatureUnit = TemperatureUnit.Celsius,
    val themeMode: ThemeMode = ThemeMode.System,
)

enum class TemperatureUnit(val label: String, val symbol: String) {
    Celsius("Цельсий", "°C"),
    Fahrenheit("Фаренгейт", "°F"),
    Kelvin("Кельвин", "K"),
}

enum class ThemeMode(val label: String) {
    System("Как в системе"),
    Light("Светлая"),
    Dark("Темная"),
}
