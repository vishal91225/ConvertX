package com.convertx.app.data.local.dao

import androidx.room.*
import com.convertx.app.data.local.entity.CurrencyRateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CurrencyRateDao {

    @Query("SELECT * FROM currency_rates ORDER BY code ASC")
    fun getAllRates(): Flow<List<CurrencyRateEntity>>

    @Query("SELECT * FROM currency_rates WHERE code = :code")
    suspend fun getRateByCode(code: String): CurrencyRateEntity?

    @Query("SELECT lastUpdated FROM currency_rates LIMIT 1")
    suspend fun getLastUpdatedTime(): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRate(rate: CurrencyRateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllRates(rates: List<CurrencyRateEntity>)

    @Query("DELETE FROM currency_rates")
    suspend fun clearAllRates()

    @Query("SELECT COUNT(*) FROM currency_rates")
    suspend fun getRatesCount(): Int
}