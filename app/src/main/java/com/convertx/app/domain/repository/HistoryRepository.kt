package com.convertx.app.domain.repository

import com.convertx.app.domain.model.HistoryItem
import kotlinx.coroutines.flow.Flow

interface HistoryRepository {
    fun getAllHistory(): Flow<List<HistoryItem>>
    fun getLimitedHistory(limit: Int): Flow<List<HistoryItem>>
    fun getRecentHistory(): Flow<List<HistoryItem>>
    suspend fun saveToHistory(item: HistoryItem)
    suspend fun deleteFromHistory(id: Long)
    suspend fun clearAllHistory()
    suspend fun getHistoryCount(): Int

    suspend fun insertAll(historyList: List<com.convertx.app.data.local.entity.HistoryEntity>)

}