package com.convertx.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: String,
    val fromUnit: String,
    val toUnit: String,
    val category: String,
    val lastFromValue: Double,
    val lastToValue: Double,
    val displayOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)