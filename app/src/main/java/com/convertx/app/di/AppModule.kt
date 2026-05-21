package com.convertx.app.di

import android.content.Context
import com.convertx.app.data.preferences.UserPreferencesDataStore
import com.convertx.app.presentation.AdManager
import com.convertx.app.presentation.RateAppManager
import com.convertx.app.presentation.components.HapticManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAdManager(
        @ApplicationContext context: Context
    ): AdManager = AdManager(context)

    @Provides
    @Singleton
    fun provideRateAppManager(): RateAppManager = RateAppManager()

    @Provides
    @Singleton
    fun provideHapticManager(
        @ApplicationContext context: Context
    ): HapticManager = HapticManager(context)

    @Provides
    @Singleton
    fun provideUserPreferencesDataStore(
        @ApplicationContext context: Context
    ): UserPreferencesDataStore = UserPreferencesDataStore(context)
}