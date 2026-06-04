package org.weather.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val WeatherColorScheme = lightColorScheme(
    primary = Color(0xFF0B6E75),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFA7F3F0),
    onPrimaryContainer = Color(0xFF063B40),
    secondary = Color(0xFF5C6BC0),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE3E7FF),
    tertiary = Color(0xFFE08E20),
    onTertiary = Color.White,
    background = Color(0xFFF7FAFA),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE7EEEE),
    onSurface = Color(0xFF172121),
    onSurfaceVariant = Color(0xFF536161),
    error = Color(0xFFB3261E),
)

@Composable
fun WeatherTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WeatherColorScheme,
        content = content,
    )
}
