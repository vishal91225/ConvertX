package com.convertx.app.di

import android.content.Context
import androidx.room.Room
import com.convertx.app.data.local.ConvertXDatabase
import com.convertx.app.data.local.dao.CurrencyRateDao
import com.convertx.app.data.local.dao.CustomUnitDao
import com.convertx.app.data.local.dao.FavoriteDao
import com.convertx.app.data.local.dao.HistoryDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ConvertXDatabase =
        Room.databaseBuilder(
            context,
            ConvertXDatabase::class.java,
            "convertx_database"
        )
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideHistoryDao(db: ConvertXDatabase): HistoryDao = db.historyDao()

    @Provides
    fun provideFavoriteDao(db: ConvertXDatabase): FavoriteDao = db.favoriteDao()

    @Provides
    fun provideCurrencyRateDao(db: ConvertXDatabase): CurrencyRateDao = db.currencyRateDao()

    @Provides
    fun provideCustomUnitDao(db: ConvertXDatabase): CustomUnitDao = db.customUnitDao()
}