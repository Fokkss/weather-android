package org.weather.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.weather.domain.model.WeatherLocation
import org.weather.domain.usecase.AddFavoriteUseCase
import org.weather.domain.usecase.DeleteFavoriteUseCase
import org.weather.domain.usecase.ObserveFavoritesUseCase
import org.weather.domain.usecase.RenameFavoriteUseCase
import org.weather.domain.usecase.ReplaceFavoriteUseCase
import org.weather.domain.usecase.SearchLocationsUseCase
import org.weather.ui.home.userMessage

data class FavoritesUiState(
    val favorites: List<WeatherLocation> = emptyList(),
    val query: String = "",
    val searchResults: List<WeatherLocation> = emptyList(),
    val isSearching: Boolean = false,
    val error: String? = null,
    val message: String? = null,
    val editor: FavoriteEditorState? = null,
)

data class FavoriteEditorState(
    val location: WeatherLocation,
    val name: String,
    val query: String,
    val results: List<WeatherLocation> = emptyList(),
    val isSearching: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    observeFavorites: ObserveFavoritesUseCase,
    private val searchLocations: SearchLocationsUseCase,
    private val addFavorite: AddFavoriteUseCase,
    private val deleteFavorite: DeleteFavoriteUseCase,
    private val renameFavorite: RenameFavoriteUseCase,
    private val replaceFavorite: ReplaceFavoriteUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(FavoritesUiState())
    val state: StateFlow<FavoritesUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            observeFavorites().collect { favorites ->
                _state.update { it.copy(favorites = favorites) }
            }
        }
    }

    fun search(query: String) {
        _state.update {
            it.copy(
                query = query,
                searchResults = if (query.length < 2) emptyList() else it.searchResults,
                error = null,
            )
        }
        if (query.length < 2) return

        viewModelScope.launch {
            _state.update { it.copy(isSearching = true) }
            runCatching { searchLocations(query) }
                .onSuccess { results ->
                    _state.update {
                        it.copy(
                            searchResults = results,
                            isSearching = false,
                            error = if (results.isEmpty()) "Ничего не найдено" else null,
                        )
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isSearching = false,
                            error = error.userMessage("Не удалось найти город"),
                        )
                    }
                }
        }
    }

    fun add(location: WeatherLocation) {
        viewModelScope.launch {
            runCatching { addFavorite(location) }
                .onSuccess {
                    _state.update {
                        it.copy(
                            query = "",
                            searchResults = emptyList(),
                            message = "Локация добавлена",
                        )
                    }
                }
                .onFailure { error ->
                    _state.update { it.copy(message = error.userMessage("Не удалось добавить локацию")) }
                }
        }
    }

    fun delete(location: WeatherLocation) {
        val id = location.id ?: return
        viewModelScope.launch {
            runCatching { deleteFavorite(id) }
                .onSuccess { _state.update { it.copy(message = "Локация удалена") } }
                .onFailure { error ->
                    _state.update { it.copy(message = error.userMessage("Не удалось удалить локацию")) }
                }
        }
    }

    fun startEditing(location: WeatherLocation) {
        _state.update {
            it.copy(
                editor = FavoriteEditorState(
                    location = location,
                    name = location.name,
                    query = location.name,
                )
            )
        }
    }

    fun dismissEditor() {
        _state.update { it.copy(editor = null) }
    }

    fun changeEditorName(name: String) {
        _state.update { state ->
            state.copy(editor = state.editor?.copy(name = name, error = null))
        }
    }

    fun saveEditorName() {
        val editor = state.value.editor ?: return
        val id = editor.location.id ?: return
        viewModelScope.launch {
            runCatching { renameFavorite(id, editor.name) }
                .onSuccess {
                    _state.update { it.copy(editor = null, message = "Название обновлено") }
                }
                .onFailure { error ->
                    _state.update { state ->
                        state.copy(editor = state.editor?.copy(error = error.userMessage("Не удалось переименовать")))
                    }
                }
        }
    }

    fun searchEditor(query: String) {
        _state.update { state ->
            state.copy(
                editor = state.editor?.copy(
                    query = query,
                    results = if (query.length < 2) emptyList() else state.editor.results,
                    error = null,
                )
            )
        }
        if (query.length < 2) return

        viewModelScope.launch {
            _state.update { state -> state.copy(editor = state.editor?.copy(isSearching = true)) }
            runCatching { searchLocations(query) }
                .onSuccess { results ->
                    _state.update { state ->
                        state.copy(
                            editor = state.editor?.copy(
                                results = results,
                                isSearching = false,
                                error = if (results.isEmpty()) "Ничего не найдено" else null,
                            )
                        )
                    }
                }
                .onFailure { error ->
                    _state.update { state ->
                        state.copy(
                            editor = state.editor?.copy(
                                isSearching = false,
                                error = error.userMessage("Не удалось найти город"),
                            )
                        )
                    }
                }
        }
    }

    fun replaceWith(location: WeatherLocation) {
        val editor = state.value.editor ?: return
        val id = editor.location.id ?: return
        viewModelScope.launch {
            runCatching { replaceFavorite(id, location) }
                .onSuccess { _state.update { it.copy(editor = null, message = "Локация обновлена") } }
                .onFailure { error ->
                    _state.update { state ->
                        state.copy(editor = state.editor?.copy(error = error.userMessage("Не удалось заменить локацию")))
                    }
                }
        }
    }

    fun clearMessage() {
        _state.update { it.copy(message = null) }
    }
}
