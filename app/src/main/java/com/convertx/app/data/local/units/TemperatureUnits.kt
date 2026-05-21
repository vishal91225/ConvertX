package com.convertx.app.data.local.units

import com.convertx.app.domain.model.Category
import com.convertx.app.domain.model.UnitItem

object TemperatureUnits {
    // Base: Kelvin (non-linear — each unit has its own formula)
    val all = listOf(
        UnitItem("k", "Kelvin", "K", Category.TEMPERATURE,
            toBase = { it },
            fromBase = { it },
            aliases = listOf("kelvin"), isSI = true, groupLabel = "Scientific"),
        UnitItem("c", "Celsius", "°C", Category.TEMPERATURE,
            toBase = { it + 273.15 },
            fromBase = { it - 273.15 },
            aliases = listOf("centigrade", "celsius"), groupLabel = "Common"),
        UnitItem("f", "Fahrenheit", "°F", Category.TEMPERATURE,
            toBase = { (it + 459.67) * 5.0 / 9.0 },
            fromBase = { it * 9.0 / 5.0 - 459.67 },
            aliases = listOf("fahrenheit"), isImperial = true, groupLabel = "Common"),
        UnitItem("r", "Rankine", "°R", Category.TEMPERATURE,
            toBase = { it * 5.0 / 9.0 },
            fromBase = { it * 9.0 / 5.0 },
            groupLabel = "Scientific"),
        UnitItem("de", "Delisle", "°De", Category.TEMPERATURE,
            toBase = { 373.15 - it * 2.0 / 3.0 },
            fromBase = { (373.15 - it) * 3.0 / 2.0 },
            groupLabel = "Historical"),
        UnitItem("n", "Newton", "°N", Category.TEMPERATURE,
            toBase = { it * 100.0 / 33.0 + 273.15 },
            fromBase = { (it - 273.15) * 33.0 / 100.0 },
            groupLabel = "Historical"),
    )
}