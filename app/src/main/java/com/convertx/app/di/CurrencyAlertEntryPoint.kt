package com.convertx.app.di

import com.convertx.app.data.local.dao.CurrencyRateDao
import com.convertx.app.data.remote.CurrencyApiService
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface CurrencyAlertEntryPoint {
    fun currencyRateDao(): CurrencyRateDao
    fun currencyApiService(): CurrencyApiService
}