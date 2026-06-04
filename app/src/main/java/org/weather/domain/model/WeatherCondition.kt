package org.weather.domain.model

data class WeatherCondition(
    val title: String,
    val icon: String,
    val hasPrecipitation: Boolean,
)

object WeatherCodeMapper {
    fun fromCode(code: Int): WeatherCondition = when (code) {
        0 -> WeatherCondition("Ясно", "☀️", false)
        1, 2 -> WeatherCondition("Переменная облачность", "🌤️", false)
        3 -> WeatherCondition("Пасмурно", "☁️", false)
        45, 48 -> WeatherCondition("Туман", "🌫️", false)
        51, 53, 55 -> WeatherCondition("Морось", "🌦️", true)
        56, 57 -> WeatherCondition("Ледяная морось", "🌧️", true)
        61, 63, 65 -> WeatherCondition("Дождь", "🌧️", true)
        66, 67 -> WeatherCondition("Ледяной дождь", "🌧️", true)
        71, 73, 75 -> WeatherCondition("Снег", "🌨️", true)
        77 -> WeatherCondition("Снежные зерна", "🌨️", true)
        80, 81, 82 -> WeatherCondition("Ливень", "🌧️", true)
        85, 86 -> WeatherCondition("Снегопад", "🌨️", true)
        95 -> WeatherCondition("Гроза", "⛈️", true)
        96, 99 -> WeatherCondition("Гроза с градом", "⛈️", true)
        else -> WeatherCondition("Неизвестно", "🌡️", false)
    }
}
