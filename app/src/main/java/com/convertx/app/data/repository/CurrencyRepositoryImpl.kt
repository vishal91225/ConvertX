package com.convertx.app.data.repository

import com.convertx.app.data.local.CurrencyMetadata
import com.convertx.app.data.local.dao.CurrencyRateDao
import com.convertx.app.data.local.entity.CurrencyRateEntity
import com.convertx.app.data.remote.CurrencyApiService
import com.convertx.app.domain.repository.CurrencyRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class CurrencyRepositoryImpl @Inject constructor(
    private val dao: CurrencyRateDao,
    private val api: CurrencyApiService
) : CurrencyRepository {

    override fun getAllRates(): Flow<List<CurrencyRateEntity>> =
        dao.getAllRates()

    override suspend fun fetchAndSaveRates(baseCurrency: String): Result<Unit> {
        return try {
            val response = api.getRates(baseCurrency)
            if (response.result == "success") {
                val now = System.currentTimeMillis()
                val entities = response.rates.map { (code, rate) ->
                    val info = CurrencyMetadata.getInfo(code)
                    CurrencyRateEntity(
                        code = code,
                        rateToUSD = rate,
                        name = info.name,
                        symbol = info.symbol,
                        flagEmoji = info.flag,
                        lastUpdated = now
                    )
                }
                dao.insertAllRates(entities)
                Result.success(Unit)
            } else {
                Result.failure(Exception("API returned: ${response.result}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getRate(code: String): CurrencyRateEntity? =
        dao.getRateByCode(code)

    override suspend fun getLastUpdatedTime(): Long? =
        dao.getLastUpdatedTime()

    override suspend fun isRefreshNeeded(intervalHours: Int): Boolean {
        val lastUpdated = dao.getLastUpdatedTime() ?: return true
        val intervalMs = intervalHours * 60 * 60 * 1000L
        return System.currentTimeMillis() - lastUpdated > intervalMs
    }

    override suspend fun clearCache() =
        dao.clearAllRates()
}