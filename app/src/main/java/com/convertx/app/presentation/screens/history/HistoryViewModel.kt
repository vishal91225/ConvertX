package com.convertx.app.presentation.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.convertx.app.data.preferences.UserPreferencesDataStore
import com.convertx.app.domain.model.HistoryItem
import com.convertx.app.domain.usecase.GetHistoryUseCase
import com.convertx.app.domain.repository.HistoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

data class GroupedHistory(
    val label: String,
    val items: List<HistoryItem>
)

data class HistoryUiState(
    val groupedHistory: List<GroupedHistory> = emptyList(),
    val totalCount: Int = 0,
    val isLoading: Boolean = true,
    val showClearDialog: Boolean = false,
    val selectedItem: HistoryItem? = null
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val getHistoryUseCase: GetHistoryUseCase,
    private val historyRepository: HistoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getHistoryUseCase(true).collect { history ->
                val grouped = groupHistory(history)
                _uiState.update {
                    it.copy(
                        groupedHistory = grouped,
                        totalCount = history.size,
                        isLoading = false
                    )
                }
            }
        }
    }

    private fun groupHistory(items: List<HistoryItem>): List<GroupedHistory> {
        val now = Calendar.getInstance()
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val yesterday = today - 86400000L
        val weekAgo = today - 7 * 86400000L

        val groups = linkedMapOf(
            "Today" to mutableListOf<HistoryItem>(),
            "Yesterday" to mutableListOf(),
            "This Week" to mutableListOf(),
            "Earlier" to mutableListOf()
        )

        items.forEach { item ->
            when {
                item.timestamp >= today -> groups["Today"]!!.add(item)
                item.timestamp >= yesterday -> groups["Yesterday"]!!.add(item)
                item.timestamp >= weekAgo -> groups["This Week"]!!.add(item)
                else -> groups["Earlier"]!!.add(item)
            }
        }

        return groups
            .filter { it.value.isNotEmpty() }
            .map { GroupedHistory(it.key, it.value) }
    }

    fun onDeleteItem(id: Long) {
        viewModelScope.launch {
            historyRepository.deleteFromHistory(id)
        }
    }

    fun onItemSelected(item: HistoryItem) {
        _uiState.update { it.copy(selectedItem = item) }
    }
    fun onItemNavigated() {
        _uiState.update { it.copy(selectedItem = null) }
    }
    fun onShowClearDialog() {
        _uiState.update { it.copy(showClearDialog = true) }
    }

    fun onDismissClearDialog() {
        _uiState.update { it.copy(showClearDialog = false) }
    }

    fun onClearAll() {
        viewModelScope.launch {
            historyRepository.clearAllHistory()
            _uiState.update { it.copy(showClearDialog = false) }
        }
    }
}