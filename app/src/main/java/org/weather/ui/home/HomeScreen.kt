package org.weather.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import org.weather.domain.model.TemperatureUnit
import org.weather.domain.model.WeatherLocation
import org.weather.ui.common.ErrorCard
import org.weather.ui.common.LoadingCard
import org.weather.ui.common.LocationSearchPanel
import org.weather.ui.common.MessageBanner
import org.weather.ui.common.SectionTitle
import org.weather.ui.common.WeatherForecastCard
import org.weather.ui.common.weatherScreenBackground
import org.weather.ui.rememberLocationPermissionAction

@Composable
fun HomeRoute(
    temperatureUnit: TemperatureUnit,
    onOpenForecast: (WeatherLocation) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val detectLocation = rememberLocationPermissionAction(
        onPermissionGranted = viewModel::detectCurrentLocation,
        onPermissionDenied = viewModel::onPermissionDenied,
    )

    LaunchedEffect(state.message) {
        if (state.message != null) {
            delay(3500)
            viewModel.clearMessage()
        }
    }

    LaunchedEffect(state.shouldRequestLocationOnStart) {
        if (state.shouldRequestLocationOnStart) {
            viewModel.onStartupLocationRequestConsumed()
            detectLocation()
        }
    }

    HomeScreen(
        state = state,
        onQueryChange = viewModel::search,
        onSelectLocation = viewModel::selectHomeLocation,
        onDetectLocation = detectLocation,
        onRetry = viewModel::retry,
        onOpenForecast = onOpenForecast,
        onAddToFavorites = viewModel::addCurrentToFavorites,
        temperatureUnit = temperatureUnit,
    )
}

@Composable
private fun HomeScreen(
    state: HomeUiState,
    onQueryChange: (String) -> Unit,
    onSelectLocation: (WeatherLocation) -> Unit,
    onDetectLocation: () -> Unit,
    onRetry: () -> Unit,
    onOpenForecast: (WeatherLocation) -> Unit,
    onAddToFavorites: () -> Unit,
    temperatureUnit: TemperatureUnit,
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
                title = "Погода",
                subtitle = "Текущая локация, краткая сводка и быстрый выбор города",
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ElevatedButton(
                    onClick = onDetectLocation,
                    modifier = Modifier.weight(1f),
                    enabled = !state.isDetectingLocation,
                ) {
                    if (state.isDetectingLocation) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .height(18.dp)
                                .width(18.dp),
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Icon(Icons.Default.MyLocation, contentDescription = null)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Авто")
                }
                OutlinedButton(
                    onClick = onRetry,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Обновить")
                }
            }
        }

        item {
            MessageBanner(text = state.message)
        }

        item {
            LocationSearchPanel(
                query = state.query,
                onQueryChange = onQueryChange,
                results = state.searchResults,
                isSearching = state.isSearching,
                error = state.searchError,
                onSelect = onSelectLocation,
                label = "Указать город вручную",
                selectLabel = "Сделать главной",
            )
        }

        item {
            when {
                state.isWeatherLoading -> LoadingCard("Загружаю прогноз")
                state.weatherError != null -> ErrorCard(
                    text = state.weatherError,
                    onRetry = onRetry,
                )
                state.forecast != null -> WeatherForecastCard(
                    forecast = state.forecast,
                    temperatureUnit = temperatureUnit,
                    onOpenForecast = { onOpenForecast(state.forecast.location) },
                    action = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Нажмите на карточку",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = "Откроется прогноз по часам и на 7 дней",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Button(onClick = onAddToFavorites) {
                                Icon(Icons.Default.Favorite, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("В избранное")
                            }
                        }
                    },
                )
            }
        }
    }
}
