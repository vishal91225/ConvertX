package com.convertx.app.data.local.units

import com.convertx.app.domain.model.Category
import com.convertx.app.domain.model.UnitItem

object FuelEconomyUnits {
    // Base: km/L
    // IMPORTANT: L/100km is INVERSE — special handling needed
    val all = listOf(
        UnitItem("kml", "Km per Liter", "km/L", Category.FUEL_ECONOMY,
            toBase = { it }, fromBase = { it }, groupLabel = "Metric"),
        UnitItem("l100km", "Liters per 100km", "L/100km", Category.FUEL_ECONOMY,
            toBase = { if (it != 0.0) 100.0 / it else 0.0 },
            fromBase = { if (it != 0.0) 100.0 / it else 0.0 },
            groupLabel = "Metric"),
        UnitItem("mpg_us", "MPG (US)", "mpg", Category.FUEL_ECONOMY,
            toBase = { it * 0.425144 }, fromBase = { it / 0.425144 },
            isImperial = true, groupLabel = "US Imperial"),
        UnitItem("mpg_uk", "MPG (UK)", "mpg", Category.FUEL_ECONOMY,
            toBase = { it * 0.354006 }, fromBase = { it / 0.354006 },
            isImperial = true, groupLabel = "UK Imperial"),
        UnitItem("mil", "Miles per Liter", "mi/L", Category.FUEL_ECONOMY,
            toBase = { it * 1.60934 }, fromBase = { it / 1.60934 },
            groupLabel = "Mixed"),
        UnitItem("kmgal_us", "Km per US Gallon", "km/gal", Category.FUEL_ECONOMY,
            toBase = { it / 3.78541 }, fromBase = { it * 3.78541 },
            groupLabel = "Mixed"),
        UnitItem("kmgal_uk", "Km per UK Gallon", "km/gal", Category.FUEL_ECONOMY,
            toBase = { it / 4.54609 }, fromBase = { it * 4.54609 },
            groupLabel = "Mixed"),
    )
}