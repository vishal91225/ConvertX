package com.convertx.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fromValue: Double,
    val fromUnit: String,
    val fromUnitName: String,
    val fromUnitSymbol: String,
    val toValue: Double,
    val toUnit: String,
    val toUnitName: String,
    val toUnitSymbol: String,
    val category: String,
    val timestamp: Long = System.currentTimeMillis()
)