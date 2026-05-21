package com.convertx.app.presentation

import android.content.Context
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.rateDataStore by preferencesDataStore("rate_prefs")

@Singleton
class RateAppManager @Inject constructor() {

    companion object {
        private val CONVERSION_COUNT = intPreferencesKey("rate_conversion_count")
        private val FIRST_OPEN_TIME  = longPreferencesKey("rate_first_open")
        private val HAS_RATED        = booleanPreferencesKey("has_rated")
        private val LAST_ASKED_TIME  = longPreferencesKey("rate_last_asked")

        // Show dialog after 10 conversions AND 3 days after install
        private const val MIN_CONVERSIONS = 10
        private const val MIN_DAYS = 3L
        private const val REMIND_DAYS = 7L
    }

    suspend fun trackConversion(context: Context) {
        context.rateDataStore.edit { prefs ->
            // Set first open time
            if (prefs[FIRST_OPEN_TIME] == null) {
                prefs[FIRST_OPEN_TIME] = System.currentTimeMillis()
            }
            prefs[CONVERSION_COUNT] = (prefs[CONVERSION_COUNT] ?: 0) + 1
        }
    }

    suspend fun shouldShowRateDialog(context: Context): Boolean {
        val prefs = context.rateDataStore.data.first()

        val hasRated = prefs[HAS_RATED] ?: false
        if (hasRated) return false

        val conversionCount = prefs[CONVERSION_COUNT] ?: 0
        if (conversionCount < MIN_CONVERSIONS) return false

        val firstOpenTime = prefs[FIRST_OPEN_TIME] ?: System.currentTimeMillis()
        val daysSinceInstall = (System.currentTimeMillis() - firstOpenTime) /
                (1000 * 60 * 60 * 24)
        if (daysSinceInstall < MIN_DAYS) return false

        val lastAskedTime = prefs[LAST_ASKED_TIME] ?: 0L
        val daysSinceLastAsked = (System.currentTimeMillis() - lastAskedTime) /
                (1000 * 60 * 60 * 24)
        if (lastAskedTime > 0 && daysSinceLastAsked < REMIND_DAYS) return false

        return true
    }

    suspend fun markAsRated(context: Context) {
        context.rateDataStore.edit { it[HAS_RATED] = true }
    }

    suspend fun markAsRemindLater(context: Context) {
        context.rateDataStore.edit {
            it[LAST_ASKED_TIME] = System.currentTimeMillis()
        }
    }
}