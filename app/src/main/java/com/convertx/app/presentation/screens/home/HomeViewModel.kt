package com.convertx.app.presentation.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.convertx.app.data.local.UnitRepository
import com.convertx.app.data.preferences.UserPreferencesDataStore
import com.convertx.app.domain.model.Category
import com.convertx.app.domain.model.FavoriteItem
import com.convertx.app.domain.model.HistoryItem
import com.convertx.app.domain.model.UnitItem
import com.convertx.app.domain.usecase.GetFavoritesUseCase
import com.convertx.app.domain.usecase.GetHistoryUseCase
import com.convertx.app.domain.usecase.SearchUnitsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val categories: List<Category> = Category.values().toList(),
    val recentHistory: List<HistoryItem> = emptyList(),
    val favorites: List<FavoriteItem> = emptyList(),
    val searchQuery: String = "",
    val searchResults: List<UnitItem> = emptyList(),
    val isSearchActive: Boolean = false,
    val isLoading: Boolean = false,
    val isDarkTheme: Boolean = false,
    val dynamicColor: Boolean = true
)

@OptIn(FlowPreview::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val unitRepository: UnitRepository,
    private val getFavoritesUseCase: GetFavoritesUseCase,
    private val getHistoryUseCase: GetHistoryUseCase,
    private val searchUnitsUseCase: SearchUnitsUseCase,
    private val prefsDataStore: UserPreferencesDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")

    init {
        loadData()
        observeSearch()
    }

    private fun loadData() {
        viewModelScope.launch {
            prefsDataStore.preferences.collect { prefs ->
                _uiState.update {
                    it.copy(
                        isDarkTheme = prefs.themeMode == "dark",
                        dynamicColor = prefs.dynamicColor
                    )
                }
            }
        }

        viewModelScope.launch {
            getFavoritesUseCase().collect { favorites ->
                _uiState.update { it.copy(favorites = favorites) }
            }
        }

        viewModelScope.launch {
            getHistoryUseCase(isPro = false).collect { history ->
                _uiState.update { it.copy(recentHistory = history.take(5)) }
            }
        }
    }

    @OptIn(FlowPreview::class)
    private fun observeSearch() {
        viewModelScope.launch {
            _searchQuery
                .debounce(200)
                .collect { query ->
                    val results = if (query.isBlank()) emptyList()
                    else searchUnitsUseCase(query)
                    _uiState.update {
                        it.copy(
                            searchQuery = query,
                            searchResults = results
                        )
                    }
                }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onSearchActiveChange(active: Boolean) {
        _uiState.update { it.copy(isSearchActive = active) }
        if (!active) {
            _searchQuery.value = ""
        }
    }
}