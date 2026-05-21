package com.convertx.app.di

import com.convertx.app.data.repository.CurrencyRepositoryImpl
import com.convertx.app.data.repository.FavoriteRepositoryImpl
import com.convertx.app.data.repository.HistoryRepositoryImpl
import com.convertx.app.domain.repository.CurrencyRepository
import com.convertx.app.domain.repository.FavoriteRepository
import com.convertx.app.domain.repository.HistoryRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindHistoryRepository(
        impl: HistoryRepositoryImpl
    ): HistoryRepository

    @Binds
    @Singleton
    abstract fun bindFavoriteRepository(
        impl: FavoriteRepositoryImpl
    ): FavoriteRepository

    @Binds
    @Singleton
    abstract fun bindCurrencyRepository(
        impl: CurrencyRepositoryImpl
    ): CurrencyRepository
}