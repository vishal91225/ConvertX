package com.convertx.app.domain.model

data class UnitItem(
    val id: String,
    val name: String,
    val symbol: String,
    val category: Category,
    val toBase: (Double) -> Double,
    val fromBase: (Double) -> Double,
    val aliases: List<String> = emptyList(),
    val isSI: Boolean = false,
    val isImperial: Boolean = false,
    val isIndian: Boolean = false,
    val isScientific: Boolean = false,
    val groupLabel: String = ""   // "SI / Metric", "Imperial", "Astronomical" etc
)