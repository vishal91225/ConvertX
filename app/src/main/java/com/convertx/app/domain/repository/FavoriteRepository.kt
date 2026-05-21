package com.convertx.app.domain.repository

import com.convertx.app.domain.model.FavoriteItem
import kotlinx.coroutines.flow.Flow

interface FavoriteRepository {
    fun getAllFavorites(): Flow<List<FavoriteItem>>
    suspend fun addFavorite(item: FavoriteItem)
    suspend fun removeFavorite(id: String)
    suspend fun isFavorite(id: String): Boolean
    suspend fun updateLastValues(id: String, fromValue: Double, toValue: Double)
    suspend fun reorderFavorites(orderedIds: List<String>)
    suspend fun getFavoritesCount(): Int
}