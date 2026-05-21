package com.convertx.app.domain.usecase

import com.convertx.app.data.local.entity.CurrencyRateEntity
import com.convertx.app.domain.repository.CurrencyRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCurrencyRatesUseCase @Inject constructor(
    private val repository: CurrencyRepository
) {
    fun observe(): Flow<List<CurrencyRateEntity>> =
        repository.getAllRates()

    suspend fun refresh(baseCurrency: String = "USD"): Result<Unit> =
        repository.fetchAndSaveRates(baseCurrency)

    suspend fun isRefreshNeeded(intervalHours: Int): Boolean =
        repository.isRefreshNeeded(intervalHours)

    suspend fun getLastUpdated(): Long? =
        repository.getLastUpdatedTime()
}