package com.convertx.app.data.local.dao

import androidx.room.*
import com.convertx.app.data.local.entity.FavoriteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {

    @Query("SELECT * FROM favorites ORDER BY displayOrder ASC, createdAt ASC")
    fun getAllFavorites(): Flow<List<FavoriteEntity>>

    @Query("SELECT COUNT(*) FROM favorites")
    suspend fun getFavoritesCount(): Int

    @Query("SELECT * FROM favorites WHERE id = :id")
    suspend fun getFavoriteById(id: String): FavoriteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteEntity)

    @Delete
    suspend fun deleteFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE id = :id")
    suspend fun deleteFavoriteById(id: String)

    @Query("UPDATE favorites SET lastFromValue = :fromValue, lastToValue = :toValue WHERE id = :id")
    suspend fun updateLastValues(id: String, fromValue: Double, toValue: Double)

    @Query("UPDATE favorites SET displayOrder = :order WHERE id = :id")
    suspend fun updateDisplayOrder(id: String, order: Int)

    @Transaction
    suspend fun reorderFavorites(orderedIds: List<String>) {
        orderedIds.forEachIndexed { index, id ->
            updateDisplayOrder(id, index)
        }
    }
}