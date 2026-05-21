package com.convertx.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "currency_rates")
data class CurrencyRateEntity(
    @PrimaryKey val code: String,
    val rateToUSD: Double,
    val name: String,
    val symbol: String,
    val flagEmoji: String,
    val lastUpdated: Long = System.currentTimeMillis(),
    val previousRate: Double = 0.0
)