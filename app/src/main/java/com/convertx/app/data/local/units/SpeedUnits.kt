package com.convertx.app.data.local.units

import com.convertx.app.domain.model.Category
import com.convertx.app.domain.model.UnitItem

object SpeedUnits {
    // Base: m/s
    val all = listOf(
        UnitItem("ms", "Meter per Second", "m/s", Category.SPEED,
            toBase = { it }, fromBase = { it },
            isSI = true, groupLabel = "SI / Metric"),
        UnitItem("kmh", "Kilometer per Hour", "km/h", Category.SPEED,
            toBase = { it / 3.6 }, fromBase = { it * 3.6 },
            aliases = listOf("kph"), isSI = true, groupLabel = "SI / Metric"),
        UnitItem("cms", "Centimeter per Second", "cm/s", Category.SPEED,
            toBase = { it / 100.0 }, fromBase = { it * 100.0 },
            isSI = true, groupLabel = "SI / Metric"),
        UnitItem("mph", "Miles per Hour", "mph", Category.SPEED,
            toBase = { it * 0.44704 }, fromBase = { it / 0.44704 },
            isImperial = true, groupLabel = "Imperial"),
        UnitItem("fps", "Foot per Second", "ft/s", Category.SPEED,
            toBase = { it * 0.3048 }, fromBase = { it / 0.3048 },
            isImperial = true, groupLabel = "Imperial"),
        UnitItem("fpm", "Foot per Minute", "ft/min", Category.SPEED,
            toBase = { it * 0.00508 }, fromBase = { it / 0.00508 },
            isImperial = true, groupLabel = "Imperial"),
        UnitItem("knot", "Knot", "kn", Category.SPEED,
            toBase = { it * 0.514444 }, fromBase = { it / 0.514444 },
            aliases = listOf("knots"), groupLabel = "Nautical"),
        UnitItem("mach", "Mach", "Ma", Category.SPEED,
            toBase = { it * 343.0 }, fromBase = { it / 343.0 },
            aliases = listOf("mach number"), isScientific = true, groupLabel = "Scientific"),
        UnitItem("c", "Speed of Light", "c", Category.SPEED,
            toBase = { it * 299792458.0 }, fromBase = { it / 299792458.0 },
            isScientific = true, groupLabel = "Scientific"),
        UnitItem("sound_water", "Speed of Sound (water)", "m/s", Category.SPEED,
            toBase = { it * 1481.0 }, fromBase = { it / 1481.0 },
            isScientific = true, groupLabel = "Scientific"),
        UnitItem("sound_steel", "Speed of Sound (steel)", "m/s", Category.SPEED,
            toBase = { it * 5960.0 }, fromBase = { it / 5960.0 },
            isScientific = true, groupLabel = "Scientific"),
    )
}