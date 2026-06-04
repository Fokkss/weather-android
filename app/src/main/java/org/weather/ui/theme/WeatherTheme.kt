package org.weather.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.graphics.Color
import org.weather.domain.model.ThemeMode

private val LightWeatherColorScheme = lightColorScheme(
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

private val DarkWeatherColorScheme = darkColorScheme(
    primary = Color(0xFF84DCD6),
    onPrimary = Color(0xFF063B40),
    primaryContainer = Color(0xFF0B4E55),
    onPrimaryContainer = Color(0xFFA7F3F0),
    secondary = Color(0xFFBDC5FF),
    onSecondary = Color(0xFF24316C),
    secondaryContainer = Color(0xFF39448A),
    tertiary = Color(0xFFFFC47A),
    onTertiary = Color(0xFF4A2A00),
    background = Color(0xFF111718),
    surface = Color(0xFF182122),
    surfaceVariant = Color(0xFF243133),
    onSurface = Color(0xFFE6F0EF),
    onSurfaceVariant = Color(0xFFB7C8C7),
    error = Color(0xFFFFB4AB),
)

@Composable
fun WeatherTheme(
    themeMode: ThemeMode,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }

    MaterialTheme(
        colorScheme = if (darkTheme) DarkWeatherColorScheme else LightWeatherColorScheme,
        content = content,
    )
}
