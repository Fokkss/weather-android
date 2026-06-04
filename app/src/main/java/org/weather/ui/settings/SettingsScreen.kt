package org.weather.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.weather.domain.model.TemperatureUnit
import org.weather.domain.model.ThemeMode
import org.weather.ui.common.GlassCard
import org.weather.ui.common.SectionTitle
import org.weather.ui.common.weatherScreenBackground

@Composable
fun SettingsRoute(
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    SettingsScreen(
        temperatureUnit = settings.temperatureUnit,
        themeMode = settings.themeMode,
        onTemperatureUnitClick = viewModel::selectTemperatureUnit,
        onThemeModeClick = viewModel::selectThemeMode,
    )
}

@Composable
private fun SettingsScreen(
    temperatureUnit: TemperatureUnit,
    themeMode: ThemeMode,
    onTemperatureUnitClick: (TemperatureUnit) -> Unit,
    onThemeModeClick: (ThemeMode) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .weatherScreenBackground(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            SectionTitle(
                title = "Настройки",
                subtitle = "Единицы измерения и внешний вид приложения",
            )
        }

        item {
            SettingsGroup(title = "Температура") {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TemperatureUnit.entries.forEach { unit ->
                        FilterChip(
                            selected = temperatureUnit == unit,
                            onClick = { onTemperatureUnitClick(unit) },
                            label = { Text("${unit.symbol} ${unit.label}") },
                        )
                    }
                }
            }
        }

        item {
            SettingsGroup(title = "Тема") {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = themeMode == mode,
                            onClick = { onThemeModeClick(mode) },
                            label = { Text(mode.label) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsGroup(
    title: String,
    content: @Composable () -> Unit,
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            content()
        }
    }
}
