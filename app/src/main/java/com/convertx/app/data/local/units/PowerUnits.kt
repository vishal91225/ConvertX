package com.convertx.app.data.local.units

import com.convertx.app.domain.model.Category
import com.convertx.app.domain.model.UnitItem

object PowerUnits {
    // Base: Watt
    val all = listOf(
        UnitItem("w", "Watt", "W", Category.POWER,
            toBase = { it }, fromBase = { it }, isSI = true, groupLabel = "SI / Metric"),
        UnitItem("kw", "Kilowatt", "kW", Category.POWER,
            toBase = { it * 1000.0 }, fromBase = { it / 1000.0 },
            isSI = true, groupLabel = "SI / Metric"),
        UnitItem("mw", "Megawatt", "MW", Category.POWER,
            toBase = { it * 1e6 }, fromBase = { it / 1e6 },
            isSI = true, groupLabel = "SI / Metric"),
        UnitItem("gw", "Gigawatt", "GW", Category.POWER,
            toBase = { it * 1e9 }, fromBase = { it / 1e9 },
            isSI = true, groupLabel = "SI / Metric"),
        UnitItem("tw", "Terawatt", "TW", Category.POWER,
            toBase = { it * 1e12 }, fromBase = { it / 1e12 },
            isSI = true, groupLabel = "SI / Metric"),
        UnitItem("hp_mech", "Horsepower (mechanical)", "hp", Category.POWER,
            toBase = { it * 745.7 }, fromBase = { it / 745.7 },
            isImperial = true, groupLabel = "Horsepower"),
        UnitItem("hp_metric", "Horsepower (metric)", "PS", Category.POWER,
            toBase = { it * 735.499 }, fromBase = { it / 735.499 },
            groupLabel = "Horsepower"),
        UnitItem("hp_elec", "Horsepower (electric)", "hp", Category.POWER,
            toBase = { it * 746.0 }, fromBase = { it / 746.0 },
            groupLabel = "Horsepower"),
        UnitItem("btu_hr", "BTU per Hour", "BTU/hr", Category.POWER,
            toBase = { it * 0.29307 }, fromBase = { it / 0.29307 },
            isImperial = true, groupLabel = "Thermal"),
        UnitItem("btu_min", "BTU per Minute", "BTU/min", Category.POWER,
            toBase = { it * 17.5843 }, fromBase = { it / 17.5843 },
            isImperial = true, groupLabel = "Thermal"),
        UnitItem("cals", "Calorie per Second", "cal/s", Category.POWER,
            toBase = { it * 4.184 }, fromBase = { it / 4.184 },
            groupLabel = "Thermal"),
        UnitItem("ftlbs", "Foot-pound per Second", "ft·lbf/s", Category.POWER,
            toBase = { it * 1.35582 }, fromBase = { it / 1.35582 },
            isImperial = true, groupLabel = "Imperial"),
        UnitItem("ergs", "Erg per Second", "erg/s", Category.POWER,
            toBase = { it * 1e-7 }, fromBase = { it / 1e-7 },
            isScientific = true, groupLabel = "Scientific"),
    )
}