package com.convertx.app.domain.model

data class HistoryItem(
    val id: Long = 0,
    val fromValue: Double,
    val fromUnit: String,
    val fromUnitName: String,
    val fromUnitSymbol: String,
    val toValue: Double,
    val toUnit: String,
    val toUnitName: String,
    val toUnitSymbol: String,
    val category: Category,
    val timestamp: Long = System.currentTimeMillis()
)