package org.weather.ui.format

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

private val DateFormatter = DateTimeFormatter.ofPattern("d MMM", Locale.forLanguageTag("ru"))

fun Double.temperatureText(): String = "${roundToInt()}°C"

fun Double.pressureText(): String = "${roundToInt()} гПа"

fun Double.windSpeedText(): String = "${roundToInt()} км/ч"

fun String.clockText(): String =
    substringAfter("T", this).takeIf { it.length >= 5 }?.take(5) ?: this

fun String.dateText(): String =
    runCatching { LocalDate.parse(this).format(DateFormatter) }.getOrDefault(this)
