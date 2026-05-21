package com.convertx.app.data.repository

import com.convertx.app.data.local.dao.HistoryDao
import com.convertx.app.data.local.entity.HistoryEntity
import com.convertx.app.domain.model.Category
import com.convertx.app.domain.model.HistoryItem
import com.convertx.app.domain.repository.HistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class HistoryRepositoryImpl @Inject constructor(
    private val dao: HistoryDao
) : HistoryRepository {

    override fun getAllHistory(): Flow<List<HistoryItem>> =
        dao.getAllHistory().map { list -> list.map { it.toDomain() } }

    override fun getLimitedHistory(limit: Int): Flow<List<HistoryItem>> =
        dao.getHistoryLimited(limit).map { list -> list.map { it.toDomain() } }

    override fun getRecentHistory(): Flow<List<HistoryItem>> =
        dao.getRecentHistory().map { list -> list.map { it.toDomain() } }

    override suspend fun saveToHistory(item: HistoryItem) =
        dao.insertHistory(item.toEntity()).let {}

    override suspend fun deleteFromHistory(id: Long) =
        dao.deleteHistoryById(id)

    override suspend fun clearAllHistory() =
        dao.clearAllHistory()

    override suspend fun getHistoryCount(): Int =
        dao.getHistoryCount()

    override suspend fun insertAll(historyList: List<HistoryEntity>) {
        dao.insertAll(historyList)
    }

    private fun HistoryEntity.toDomain() = HistoryItem(
        id = id,
        fromValue = fromValue,
        fromUnit = fromUnit,
        fromUnitName = fromUnitName,
        fromUnitSymbol = fromUnitSymbol,
        toValue = toValue,
        toUnit = toUnit,
        toUnitName = toUnitName,
        toUnitSymbol = toUnitSymbol,
        category = Category.valueOf(category),
        timestamp = timestamp
    )

    private fun HistoryItem.toEntity() = HistoryEntity(
        id = id,
        fromValue = fromValue,
        fromUnit = fromUnit,
        fromUnitName = fromUnitName,
        fromUnitSymbol = fromUnitSymbol,
        toValue = toValue,
        toUnit = toUnit,
        toUnitName = toUnitName,
        toUnitSymbol = toUnitSymbol,
        category = category.name,
        timestamp = timestamp
    )
}