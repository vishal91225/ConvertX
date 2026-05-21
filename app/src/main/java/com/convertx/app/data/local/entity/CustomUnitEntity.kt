package com.convertx.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "custom_units")
data class CustomUnitEntity(
    @PrimaryKey val id: String,
    val name: String,
    val symbol: String,
    val category: String,
    val factorToBase: Double, // 1 custom_unit = factorToBase base_units
    val createdAt: Long = System.currentTimeMillis()
)