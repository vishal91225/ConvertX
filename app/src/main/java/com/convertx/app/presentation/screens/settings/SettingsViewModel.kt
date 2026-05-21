package com.convertx.app.presentation.screens.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.convertx.app.data.preferences.UserPreferences
import com.convertx.app.data.preferences.UserPreferencesDataStore
import com.convertx.app.domain.repository.CurrencyRepository
import com.convertx.app.domain.repository.HistoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val prefs: UserPreferences = UserPreferences(),
    val showClearHistoryDialog: Boolean = false,
    val showClearCacheDialog: Boolean = false,
    val exportSuccess: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val prefsDataStore: UserPreferencesDataStore,
    private val historyRepository: HistoryRepository,
    private val currencyRepository: CurrencyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            prefsDataStore.preferences.collect { prefs ->
                _uiState.update { it.copy(prefs = prefs) }
            }
        }
    }

    fun setThemeMode(mode: String) {
        viewModelScope.launch { prefsDataStore.setThemeMode(mode) }
    }

    fun setDynamicColor(value: Boolean) {
        viewModelScope.launch { prefsDataStore.setDynamicColor(value) }
    }

    fun setAccentColor(color: String) {
        viewModelScope.launch { prefsDataStore.setAccentColor(color) }
    }

    fun setNumberFormat(format: String) {
        viewModelScope.launch { prefsDataStore.setNumberFormat(format) }
    }

    fun setDecimalPlaces(places: Int) {
        viewModelScope.launch { prefsDataStore.setDecimalPlaces(places) }
    }

    fun setHapticFeedback(value: Boolean) {
        viewModelScope.launch { prefsDataStore.setHapticFeedback(value) }
    }

    fun setAutoRefreshCurrency(value: Boolean) {
        viewModelScope.launch { prefsDataStore.setAutoRefreshCurrency(value) }
    }

    fun setBaseCurrency(code: String) {
        viewModelScope.launch { prefsDataStore.setBaseCurrency(code) }
    }

    fun onShowClearHistoryDialog() =
        _uiState.update { it.copy(showClearHistoryDialog = true) }

    fun onDismissClearHistoryDialog() =
        _uiState.update { it.copy(showClearHistoryDialog = false) }

    fun onClearHistory() {
        viewModelScope.launch {
            historyRepository.clearAllHistory()
            _uiState.update { it.copy(showClearHistoryDialog = false) }
        }
    }

    fun onShowClearCacheDialog() =
        _uiState.update { it.copy(showClearCacheDialog = true) }

    fun onDismissClearCacheDialog() =
        _uiState.update { it.copy(showClearCacheDialog = false) }

    fun onClearCurrencyCache() {
        viewModelScope.launch {
            currencyRepository.clearCache()
            _uiState.update { it.copy(showClearCacheDialog = false) }
        }
    }
    fun importFromCsv(context: Context, uri: Uri) {
        viewModelScope.launch {
            try {
                val (list, result) = CsvImporter.importFromCsv(context, uri)

                historyRepository.insertAll(list)

                println("Imported: ${result.successCount}, Failed: ${result.failCount}")

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    fun exportHistory(context: Context) {
        viewModelScope.launch {
            val history = historyRepository.getAllHistory().first()
            CsvExporter.exportHistory(context, history)
        }
    }
}