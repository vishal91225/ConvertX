package com.convertx.app.data.local.units

import com.convertx.app.domain.model.Category
import com.convertx.app.domain.model.UnitItem
import kotlin.math.PI

object AngleUnits {
    // Base: Degree
    val all = listOf(
        UnitItem("deg", "Degree", "°", Category.ANGLE,
            toBase = { it }, fromBase = { it }, groupLabel = "Common"),
        UnitItem("rad", "Radian", "rad", Category.ANGLE,
            toBase = { it * (180.0 / PI) }, fromBase = { it * (PI / 180.0) },
            isSI = true, groupLabel = "SI / Metric"),
        UnitItem("grad", "Gradian", "grad", Category.ANGLE,
            toBase = { it * 0.9 }, fromBase = { it / 0.9 },
            aliases = listOf("gon"), groupLabel = "Common"),
        UnitItem("arcmin", "Arcminute", "′", Category.ANGLE,
            toBase = { it / 60.0 }, fromBase = { it * 60.0 },
            groupLabel = "Subdivisions"),
        UnitItem("arcsec", "Arcsecond", "″", Category.ANGLE,
            toBase = { it / 3600.0 }, fromBase = { it * 3600.0 },
            groupLabel = "Subdivisions"),
        UnitItem("turn", "Turn (Revolution)", "rev", Category.ANGLE,
            toBase = { it * 360.0 }, fromBase = { it / 360.0 },
            aliases = listOf("revolution"), groupLabel = "Common"),
        UnitItem("mrad", "Milliradian", "mrad", Category.ANGLE,
            toBase = { it * (180.0 / PI) / 1000.0 },
            fromBase = { it / (180.0 / PI) * 1000.0 },
            groupLabel = "Scientific"),
        UnitItem("binary_deg", "Binary Degree", "brad", Category.ANGLE,
            toBase = { it * 360.0 / 256.0 }, fromBase = { it / 360.0 * 256.0 },
            groupLabel = "Computing"),
    )
}