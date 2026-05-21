package com.convertx.app.data.local.units

import com.convertx.app.domain.model.Category
import com.convertx.app.domain.model.UnitItem

object TorqueUnits {
    // Base: Newton-meter
    val all = listOf(
        UnitItem("nm", "Newton-meter", "N·m", Category.TORQUE,
            toBase = { it }, fromBase = { it }, isSI = true, groupLabel = "SI / Metric"),
        UnitItem("knm", "Kilonewton-meter", "kN·m", Category.TORQUE,
            toBase = { it * 1000.0 }, fromBase = { it / 1000.0 },
            isSI = true, groupLabel = "SI / Metric"),
        UnitItem("ncm", "Newton-centimeter", "N·cm", Category.TORQUE,
            toBase = { it * 0.01 }, fromBase = { it / 0.01 },
            isSI = true, groupLabel = "SI / Metric"),
        UnitItem("dyncm", "Dyne-centimeter", "dyn·cm", Category.TORQUE,
            toBase = { it * 1e-7 }, fromBase = { it / 1e-7 },
            isScientific = true, groupLabel = "CGS"),
        UnitItem("ftlbf", "Pound-foot", "ft·lbf", Category.TORQUE,
            toBase = { it * 1.35582 }, fromBase = { it / 1.35582 },
            isImperial = true, groupLabel = "Imperial"),
        UnitItem("inlbf", "Pound-inch", "in·lbf", Category.TORQUE,
            toBase = { it * 0.112985 }, fromBase = { it / 0.112985 },
            isImperial = true, groupLabel = "Imperial"),
        UnitItem("kgfm", "Kilogram-force-meter", "kgf·m", Category.TORQUE,
            toBase = { it * 9.80665 }, fromBase = { it / 9.80665 },
            groupLabel = "Metric Technical"),
        UnitItem("kgfcm", "Kilogram-force-centimeter", "kgf·cm", Category.TORQUE,
            toBase = { it * 0.0980665 }, fromBase = { it / 0.0980665 },
            groupLabel = "Metric Technical"),
        UnitItem("ozin", "Ounce-inch", "oz·in", Category.TORQUE,
            toBase = { it * 0.00706155 }, fromBase = { it / 0.00706155 },
            isImperial = true, groupLabel = "Imperial"),
        UnitItem("ozft", "Ounce-foot", "oz·ft", Category.TORQUE,
            toBase = { it * 0.0847386 }, fromBase = { it / 0.0847386 },
            isImperial = true, groupLabel = "Imperial"),
    )
}