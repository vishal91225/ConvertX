package com.convertx.app.di

import com.convertx.app.presentation.RateAppManager
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface RateAppEntryPoint {
    fun rateAppManager(): RateAppManager
}