package com.convertx.app.data.repository

import com.convertx.app.data.local.dao.FavoriteDao
import com.convertx.app.data.local.entity.FavoriteEntity
import com.convertx.app.domain.model.Category
import com.convertx.app.domain.model.FavoriteItem
import com.convertx.app.domain.repository.FavoriteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class FavoriteRepositoryImpl @Inject constructor(
    private val dao: FavoriteDao
) : FavoriteRepository {

    override fun getAllFavorites(): Flow<List<FavoriteItem>> =
        dao.getAllFavorites().map { list -> list.map { it.toDomain() } }

    override suspend fun addFavorite(item: FavoriteItem) =
        dao.insertFavorite(item.toEntity())

    override suspend fun removeFavorite(id: String) =
        dao.deleteFavoriteById(id)

    override suspend fun isFavorite(id: String): Boolean =
        dao.getFavoriteById(id) != null

    override suspend fun updateLastValues(id: String, fromValue: Double, toValue: Double) =
        dao.updateLastValues(id, fromValue, toValue)

    override suspend fun reorderFavorites(orderedIds: List<String>) =
        dao.reorderFavorites(orderedIds)

    override suspend fun getFavoritesCount(): Int =
        dao.getFavoritesCount()

    private fun FavoriteEntity.toDomain() = FavoriteItem(
        id = id,
        fromUnit = fromUnit,
        toUnit = toUnit,
        category = Category.valueOf(category),
        lastFromValue = lastFromValue,
        lastToValue = lastToValue,
        displayOrder = displayOrder,
        createdAt = createdAt
    )

    private fun FavoriteItem.toEntity() = FavoriteEntity(
        id = id,
        fromUnit = fromUnit,
        toUnit = toUnit,
        category = category.name,
        lastFromValue = lastFromValue,
        lastToValue = lastToValue,
        displayOrder = displayOrder,
        createdAt = createdAt
    )
}