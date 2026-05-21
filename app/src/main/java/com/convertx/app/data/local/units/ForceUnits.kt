package com.convertx.app.data.local.units

import com.convertx.app.domain.model.Category
import com.convertx.app.domain.model.UnitItem

object ForceUnits {
    // Base: Newton
    val all = listOf(
        UnitItem("n", "Newton", "N", Category.FORCE,
            toBase = { it }, fromBase = { it }, isSI = true, groupLabel = "SI / Metric"),
        UnitItem("kn", "Kilonewton", "kN", Category.FORCE,
            toBase = { it * 1000.0 }, fromBase = { it / 1000.0 },
            isSI = true, groupLabel = "SI / Metric"),
        UnitItem("mn", "Meganewton", "MN", Category.FORCE,
            toBase = { it * 1e6 }, fromBase = { it / 1e6 },
            isSI = true, groupLabel = "SI / Metric"),
        UnitItem("gn", "Giganewton", "GN", Category.FORCE,
            toBase = { it * 1e9 }, fromBase = { it / 1e9 },
            isSI = true, groupLabel = "SI / Metric"),
        UnitItem("dyn", "Dyne", "dyn", Category.FORCE,
            toBase = { it * 1e-5 }, fromBase = { it / 1e-5 },
            isScientific = true, groupLabel = "CGS"),
        UnitItem("lbf", "Pound-force", "lbf", Category.FORCE,
            toBase = { it * 4.44822 }, fromBase = { it / 4.44822 },
            isImperial = true, groupLabel = "Imperial"),
        UnitItem("kgf", "Kilogram-force", "kgf", Category.FORCE,
            toBase = { it * 9.80665 }, fromBase = { it / 9.80665 },
            groupLabel = "Metric Technical"),
        UnitItem("pdl", "Poundal", "pdl", Category.FORCE,
            toBase = { it * 0.138255 }, fromBase = { it / 0.138255 },
            isImperial = true, groupLabel = "Imperial"),
        UnitItem("ozf", "Ounce-force", "ozf", Category.FORCE,
            toBase = { it * 0.278014 }, fromBase = { it / 0.278014 },
            isImperial = true, groupLabel = "Imperial"),
        UnitItem("tf_short", "Ton-force (short)", "tnf", Category.FORCE,
            toBase = { it * 8896.44 }, fromBase = { it / 8896.44 },
            isImperial = true, groupLabel = "Imperial"),
        UnitItem("sthene", "Sthène", "sn", Category.FORCE,
            toBase = { it * 1000.0 }, fromBase = { it / 1000.0 },
            groupLabel = "MTS"),
    )
}