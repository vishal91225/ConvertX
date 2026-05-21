package com.convertx.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.convertx.app.data.local.dao.CurrencyRateDao
import com.convertx.app.data.local.dao.CustomUnitDao
import com.convertx.app.data.local.dao.FavoriteDao
import com.convertx.app.data.local.dao.HistoryDao
import com.convertx.app.data.local.entity.CurrencyRateEntity
import com.convertx.app.data.local.entity.CustomUnitEntity
import com.convertx.app.data.local.entity.FavoriteEntity
import com.convertx.app.data.local.entity.HistoryEntity

@Database(
    entities = [
        HistoryEntity::class,
        FavoriteEntity::class,
        CurrencyRateEntity::class,
        CustomUnitEntity::class

    ],
    version = 2,
    exportSchema = true
)
abstract class ConvertXDatabase : RoomDatabase() {
    abstract fun historyDao(): HistoryDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun currencyRateDao(): CurrencyRateDao
    abstract fun customUnitDao(): CustomUnitDao
}