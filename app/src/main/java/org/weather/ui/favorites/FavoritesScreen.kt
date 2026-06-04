package org.weather.ui.favorites

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import org.weather.domain.model.WeatherLocation
import org.weather.ui.common.LocationSearchPanel
import org.weather.ui.common.MessageBanner
import org.weather.ui.common.SectionTitle

@Composable
fun FavoritesRoute(
    onOpenForecast: (WeatherLocation) -> Unit,
    viewModel: FavoritesViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.message) {
        if (state.message != null) {
            delay(3500)
            viewModel.clearMessage()
        }
    }

    FavoritesScreen(
        state = state,
        onQueryChange = viewModel::search,
        onAdd = viewModel::add,
        onDelete = viewModel::delete,
        onEdit = viewModel::startEditing,
        onOpenForecast = onOpenForecast,
        onDismissEditor = viewModel::dismissEditor,
        onEditorNameChange = viewModel::changeEditorName,
        onSaveEditorName = viewModel::saveEditorName,
        onEditorQueryChange = viewModel::searchEditor,
        onReplaceFavorite = viewModel::replaceWith,
    )
}

@Composable
private fun FavoritesScreen(
    state: FavoritesUiState,
    onQueryChange: (String) -> Unit,
    onAdd: (WeatherLocation) -> Unit,
    onDelete: (WeatherLocation) -> Unit,
    onEdit: (WeatherLocation) -> Unit,
    onOpenForecast: (WeatherLocation) -> Unit,
    onDismissEditor: () -> Unit,
    onEditorNameChange: (String) -> Unit,
    onSaveEditorName: () -> Unit,
    onEditorQueryChange: (String) -> Unit,
    onReplaceFavorite: (WeatherLocation) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            SectionTitle(
                title = "Избранное",
                subtitle = "Сохраняйте города и открывайте прогноз одним нажатием",
            )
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
                error = state.error,
                onSelect = onAdd,
                label = "Добавить город",
                selectLabel = "Добавить",
            )
        }

        if (state.favorites.isEmpty()) {
            item {
                EmptyFavoritesCard()
            }
        } else {
            items(state.favorites, key = { it.id ?: it.displayName }) { location ->
                FavoriteLocationCard(
                    location = location,
                    onOpenForecast = { onOpenForecast(location) },
                    onEdit = { onEdit(location) },
                    onDelete = { onDelete(location) },
                )
            }
        }
    }

    state.editor?.let { editor ->
        FavoriteEditorDialog(
            editor = editor,
            onDismiss = onDismissEditor,
            onNameChange = onEditorNameChange,
            onSaveName = onSaveEditorName,
            onQueryChange = onEditorQueryChange,
            onReplace = onReplaceFavorite,
        )
    }
}

@Composable
private fun FavoriteLocationCard(
    location: WeatherLocation,
    onOpenForecast: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenForecast),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(Icons.Default.LocationOn, contentDescription = null)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = location.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = location.subtitle.ifBlank { "${location.latitude}, ${location.longitude}" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Изменить")
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Удалить")
            }
        }
    }
}

@Composable
private fun EmptyFavoritesCard() {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Пока нет избранных локаций",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "Добавьте город через поиск выше или сохраните текущую локацию на главном экране.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun FavoriteEditorDialog(
    editor: FavoriteEditorState,
    onDismiss: () -> Unit,
    onNameChange: (String) -> Unit,
    onSaveName: () -> Unit,
    onQueryChange: (String) -> Unit,
    onReplace: (WeatherLocation) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Изменить локацию") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.heightIn(max = 560.dp),
            ) {
                OutlinedTextField(
                    value = editor.name,
                    onValueChange = onNameChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Название в списке") },
                    singleLine = true,
                )
                TextButton(
                    onClick = onSaveName,
                    enabled = editor.name.isNotBlank(),
                    modifier = Modifier.align(Alignment.End),
                ) {
                    Text("Сохранить название")
                }
                HorizontalDivider()
                LocationSearchPanel(
                    query = editor.query,
                    onQueryChange = onQueryChange,
                    results = editor.results,
                    isSearching = editor.isSearching,
                    error = editor.error,
                    onSelect = onReplace,
                    label = "Заменить город",
                    selectLabel = "Заменить",
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Готово")
            }
        },
    )
}
