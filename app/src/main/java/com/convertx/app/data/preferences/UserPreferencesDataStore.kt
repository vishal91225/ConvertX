package com.convertx.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences>
        by preferencesDataStore(name = "user_preferences")

data class UserPreferences(
    val isOnboardingComplete: Boolean = false,
    val themeMode: String = "system",        // "system", "light", "dark"
    val dynamicColor: Boolean = true,
    val accentColor: String = "purple",
    val numberFormat: String = "1,000.00",   // "1,000.00" | "1.000,00" | "1 000,00"
    val decimalPlaces: Int = 6,
    val hapticFeedback: Boolean = true,
    val autoRefreshCurrency: Boolean = true,
    val currencyRefreshInterval: Int = 24,   // hours
    val baseCurrency: String = "USD",
    val interstitialCount: Int = 0,
    val lastInterstitialTime: Long = 0L,
    val sciNotationThreshold: Int = 12,      // 1e6 to 1e15
)

@Singleton
class UserPreferencesDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val ONBOARDING_COMPLETE   = booleanPreferencesKey("onboarding_complete")
        val THEME_MODE            = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR         = booleanPreferencesKey("dynamic_color")
        val ACCENT_COLOR          = stringPreferencesKey("accent_color")
        val NUMBER_FORMAT         = stringPreferencesKey("number_format")
        val DECIMAL_PLACES        = intPreferencesKey("decimal_places")
        val HAPTIC_FEEDBACK       = booleanPreferencesKey("haptic_feedback")
        val AUTO_REFRESH_CURRENCY = booleanPreferencesKey("auto_refresh_currency")
        val CURRENCY_REFRESH_INT  = intPreferencesKey("currency_refresh_interval")
        val BASE_CURRENCY         = stringPreferencesKey("base_currency")
        val IS_PRO                = booleanPreferencesKey("is_pro")
        val INTERSTITIAL_COUNT    = intPreferencesKey("interstitial_count")
        val LAST_INTERSTITIAL_TIME= longPreferencesKey("last_interstitial_time")
        val SCI_NOTATION_THRESHOLD= intPreferencesKey("sci_notation_threshold")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { prefs ->
            UserPreferences(
                isOnboardingComplete   = prefs[Keys.ONBOARDING_COMPLETE]    ?: false,
                themeMode              = prefs[Keys.THEME_MODE]              ?: "system",
                dynamicColor           = prefs[Keys.DYNAMIC_COLOR]           ?: true,
                accentColor            = prefs[Keys.ACCENT_COLOR]            ?: "purple",
                numberFormat           = prefs[Keys.NUMBER_FORMAT]           ?: "1,000.00",
                decimalPlaces          = prefs[Keys.DECIMAL_PLACES]          ?: 6,
                hapticFeedback         = prefs[Keys.HAPTIC_FEEDBACK]         ?: true,
                autoRefreshCurrency    = prefs[Keys.AUTO_REFRESH_CURRENCY]   ?: true,
                currencyRefreshInterval= prefs[Keys.CURRENCY_REFRESH_INT]    ?: 24,
                baseCurrency           = prefs[Keys.BASE_CURRENCY]           ?: "USD",

                interstitialCount      = prefs[Keys.INTERSTITIAL_COUNT]      ?: 0,
                lastInterstitialTime   = prefs[Keys.LAST_INTERSTITIAL_TIME]  ?: 0L,
                sciNotationThreshold   = prefs[Keys.SCI_NOTATION_THRESHOLD]  ?: 12,
            )
        }

    suspend fun setOnboardingComplete(value: Boolean) =
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETE] = value }

    suspend fun setThemeMode(mode: String) =
        context.dataStore.edit { it[Keys.THEME_MODE] = mode }

    suspend fun setDynamicColor(value: Boolean) =
        context.dataStore.edit { it[Keys.DYNAMIC_COLOR] = value }

    suspend fun setAccentColor(color: String) =
        context.dataStore.edit { it[Keys.ACCENT_COLOR] = color }

    suspend fun setNumberFormat(format: String) =
        context.dataStore.edit { it[Keys.NUMBER_FORMAT] = format }

    suspend fun setDecimalPlaces(places: Int) =
        context.dataStore.edit { it[Keys.DECIMAL_PLACES] = places }

    suspend fun setHapticFeedback(value: Boolean) =
        context.dataStore.edit { it[Keys.HAPTIC_FEEDBACK] = value }

    suspend fun setAutoRefreshCurrency(value: Boolean) =
        context.dataStore.edit { it[Keys.AUTO_REFRESH_CURRENCY] = value }

    suspend fun setCurrencyRefreshInterval(hours: Int) =
        context.dataStore.edit { it[Keys.CURRENCY_REFRESH_INT] = hours }

    suspend fun setBaseCurrency(code: String) =
        context.dataStore.edit { it[Keys.BASE_CURRENCY] = code }


    suspend fun incrementInterstitialCount() =
        context.dataStore.edit {
            it[Keys.INTERSTITIAL_COUNT] = (it[Keys.INTERSTITIAL_COUNT] ?: 0) + 1
        }

    suspend fun resetInterstitialCount() =
        context.dataStore.edit { it[Keys.INTERSTITIAL_COUNT] = 0 }

    suspend fun setLastInterstitialTime(time: Long) =
        context.dataStore.edit { it[Keys.LAST_INTERSTITIAL_TIME] = time }

    suspend fun setSciNotationThreshold(value: Int) =
        context.dataStore.edit { it[Keys.SCI_NOTATION_THRESHOLD] = value }
}