package org.weather.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.weather.domain.model.TemperatureUnit
import org.weather.domain.model.DailyForecast
import org.weather.domain.model.HourlyForecast
import org.weather.ui.common.ErrorCard
import org.weather.ui.common.GlassCard
import org.weather.ui.common.LoadingCard
import org.weather.ui.common.MetricChip
import org.weather.ui.common.weatherScreenBackground
import org.weather.ui.format.clockText
import org.weather.ui.format.dateText
import org.weather.ui.format.pressureText
import org.weather.ui.format.temperatureText
import org.weather.ui.format.windSpeedText

@Composable
fun DetailRoute(
    temperatureUnit: TemperatureUnit,
    onBack: () -> Unit,
    viewModel: DetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    DetailScreen(
        state = state,
        temperatureUnit = temperatureUnit,
        onBack = onBack,
        onRetry = viewModel::load,
        onModeChange = viewModel::setMode,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailScreen(
    state: DetailUiState,
    temperatureUnit: TemperatureUnit,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onModeChange: (ForecastMode) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = state.location.name,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = onRetry) {
                        Icon(Icons.Default.Refresh, contentDescription = "Обновить")
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .weatherScreenBackground(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            when {
                state.isLoading -> item { LoadingCard("Загружаю подробный прогноз") }
                state.error != null -> item { ErrorCard(text = state.error, onRetry = onRetry) }
                state.forecast != null -> {
                    item {
                        CurrentDetailsCard(
                            state = state,
                            temperatureUnit = temperatureUnit,
                        )
                    }
                    item {
                        ForecastTabs(
                            selected = state.mode,
                            onModeChange = onModeChange,
                        )
                    }
                    if (state.mode == ForecastMode.Hourly) {
                        items(state.forecast.hourly) { forecast ->
                            HourlyForecastRow(
                                forecast = forecast,
                                temperatureUnit = temperatureUnit,
                            )
                        }
                    } else {
                        items(state.forecast.daily) { forecast ->
                            DailyForecastRow(
                                forecast = forecast,
                                temperatureUnit = temperatureUnit,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CurrentDetailsCard(
    state: DetailUiState,
    temperatureUnit: TemperatureUnit,
) {
    val forecast = state.forecast ?: return
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = forecast.location.displayName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = forecast.current.condition.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = forecast.current.condition.icon,
                    fontSize = 46.sp,
                    lineHeight = 48.sp,
                )
            }
            Text(
                text = forecast.current.temperature.temperatureText(temperatureUnit),
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricChip("Давление", forecast.current.pressure.pressureText())
                    MetricChip("Ветер", forecast.current.windSpeed.windSpeedText())
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricChip("Рассвет", forecast.current.sunrise.clockText())
                    MetricChip("Закат", forecast.current.sunset.clockText())
                }
            }
        }
    }
}

@Composable
private fun ForecastTabs(
    selected: ForecastMode,
    onModeChange: (ForecastMode) -> Unit,
) {
    PrimaryTabRow(selectedTabIndex = if (selected == ForecastMode.Hourly) 0 else 1) {
        Tab(
            selected = selected == ForecastMode.Hourly,
            onClick = { onModeChange(ForecastMode.Hourly) },
            text = { Text("По часам") },
        )
        Tab(
            selected = selected == ForecastMode.Daily,
            onClick = { onModeChange(ForecastMode.Daily) },
            text = { Text("7 дней") },
        )
    }
}

@Composable
private fun HourlyForecastRow(
    forecast: HourlyForecast,
    temperatureUnit: TemperatureUnit,
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = forecast.time.clockText(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.width(54.dp),
            )
            Text(
                text = forecast.condition.icon,
                fontSize = 28.sp,
                lineHeight = 30.sp,
                modifier = Modifier.size(34.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = forecast.condition.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Осадки ${forecast.precipitationProbability}% · ${forecast.pressure.pressureText()}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = forecast.temperature.temperatureText(temperatureUnit),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun DailyForecastRow(
    forecast: DailyForecast,
    temperatureUnit: TemperatureUnit,
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = forecast.condition.icon,
                        fontSize = 28.sp,
                        lineHeight = 30.sp,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = forecast.date.dateText(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = forecast.condition.title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Text(
                    text = "${forecast.minTemperature.temperatureText(temperatureUnit)} / ${forecast.maxTemperature.temperatureText(temperatureUnit)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricChip("Осадки", "${forecast.precipitationProbability}%")
                MetricChip("Ветер", forecast.windSpeed.windSpeedText())
                MetricChip("Свет", "${forecast.sunrise.clockText()}-${forecast.sunset.clockText()}")
            }
        }
    }
}
