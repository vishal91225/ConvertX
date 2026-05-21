package com.convertx.app.domain.model

data class FavoriteItem(
    val id: String,
    val fromUnit: String,
    val toUnit: String,
    val category: Category,
    val lastFromValue: Double = 0.0,
    val lastToValue: Double = 0.0,
    val displayOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)