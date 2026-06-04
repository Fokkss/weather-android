package org.weather.ui.format

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt
import org.weather.domain.model.TemperatureUnit

private val DateFormatter = DateTimeFormatter.ofPattern("d MMM", Locale.forLanguageTag("ru"))

fun Double.temperatureText(unit: TemperatureUnit): String {
    val value = when (unit) {
        TemperatureUnit.Celsius -> this
        TemperatureUnit.Fahrenheit -> this * 9.0 / 5.0 + 32.0
        TemperatureUnit.Kelvin -> this + 273.15
    }
    return "${value.roundToInt()}${unit.symbol}"
}

fun Double.pressureText(): String = "${roundToInt()} гПа"

fun Double.windSpeedText(): String = "${roundToInt()} км/ч"

fun String.clockText(): String =
    substringAfter("T", this).takeIf { it.length >= 5 }?.take(5) ?: this

fun String.dateText(): String =
    runCatching { LocalDate.parse(this).format(DateFormatter) }.getOrDefault(this)
