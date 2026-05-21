package com.convertx.app.domain.repository

import com.convertx.app.data.local.entity.CurrencyRateEntity
import kotlinx.coroutines.flow.Flow

interface CurrencyRepository {
    fun getAllRates(): Flow<List<CurrencyRateEntity>>
    suspend fun fetchAndSaveRates(baseCurrency: String = "USD"): Result<Unit>
    suspend fun getRate(code: String): CurrencyRateEntity?
    suspend fun getLastUpdatedTime(): Long?
    suspend fun isRefreshNeeded(intervalHours: Int): Boolean
    suspend fun clearCache()
}