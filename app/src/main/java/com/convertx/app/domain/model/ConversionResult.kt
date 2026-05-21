package com.convertx.app.domain.model

data class ConversionResult(
    val fromValue: Double,
    val fromUnit: UnitItem,
    val toValue: Double,
    val toUnit: UnitItem,
    val formula: String = "",
    val isError: Boolean = false,
    val errorMessage: String = ""
)

data class MultiConversionResult(
    val fromValue: Double,
    val fromUnit: UnitItem,
    val results: List<Pair<UnitItem, Double>>
)