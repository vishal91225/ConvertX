package com.convertx.app.presentation.screens.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.convertx.app.data.local.UnitRepository
import com.convertx.app.data.preferences.UserPreferencesDataStore
import com.convertx.app.domain.model.Category
import com.convertx.app.domain.model.FavoriteItem
import com.convertx.app.domain.usecase.GetFavoritesUseCase
import com.convertx.app.domain.repository.FavoriteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FavoritesUiState(
    val favorites: List<FavoriteItem> = emptyList(),

    val isLoading: Boolean = true
)

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val getFavoritesUseCase: GetFavoritesUseCase,
    private val favoriteRepository: FavoriteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FavoritesUiState())
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    init {

        viewModelScope.launch {
            getFavoritesUseCase().collect { favorites ->
                _uiState.update {
                    it.copy(favorites = favorites, isLoading = false)
                }
            }
        }
    }

    fun onRemoveFavorite(id: String) {
        viewModelScope.launch {
            favoriteRepository.removeFavorite(id)
        }
    }

    fun onReorder(orderedIds: List<String>) {
        viewModelScope.launch {
            favoriteRepository.reorderFavorites(orderedIds)
        }
    }
}