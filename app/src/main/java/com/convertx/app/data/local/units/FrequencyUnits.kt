package com.convertx.app.data.local.units

import com.convertx.app.domain.model.Category
import com.convertx.app.domain.model.UnitItem
import kotlin.math.PI

object FrequencyUnits {
    // Base: Hertz
    val all = listOf(
        UnitItem("hz", "Hertz", "Hz", Category.FREQUENCY,
            toBase = { it }, fromBase = { it }, isSI = true, groupLabel = "SI / Metric"),
        UnitItem("khz", "Kilohertz", "kHz", Category.FREQUENCY,
            toBase = { it * 1000.0 }, fromBase = { it / 1000.0 },
            isSI = true, groupLabel = "SI / Metric"),
        UnitItem("mhz", "Megahertz", "MHz", Category.FREQUENCY,
            toBase = { it * 1e6 }, fromBase = { it / 1e6 },
            isSI = true, groupLabel = "SI / Metric"),
        UnitItem("ghz", "Gigahertz", "GHz", Category.FREQUENCY,
            toBase = { it * 1e9 }, fromBase = { it / 1e9 },
            isSI = true, groupLabel = "SI / Metric"),
        UnitItem("thz", "Terahertz", "THz", Category.FREQUENCY,
            toBase = { it * 1e12 }, fromBase = { it / 1e12 },
            isSI = true, groupLabel = "SI / Metric"),
        UnitItem("phz", "Petahertz", "PHz", Category.FREQUENCY,
            toBase = { it * 1e15 }, fromBase = { it / 1e15 },
            isSI = true, groupLabel = "SI / Metric"),
        UnitItem("rpm", "RPM", "rpm", Category.FREQUENCY,
            toBase = { it / 60.0 }, fromBase = { it * 60.0 },
            aliases = listOf("revolutions per minute"), groupLabel = "Rotational"),
        UnitItem("rps", "RPS", "rps", Category.FREQUENCY,
            toBase = { it }, fromBase = { it },
            aliases = listOf("revolutions per second"), groupLabel = "Rotational"),
        UnitItem("bpm", "BPM", "bpm", Category.FREQUENCY,
            toBase = { it / 60.0 }, fromBase = { it * 60.0 },
            aliases = listOf("beats per minute"), groupLabel = "Rotational"),
        UnitItem("rads", "Radians per Second", "rad/s", Category.FREQUENCY,
            toBase = { it / (2 * PI) }, fromBase = { it * (2 * PI) },
            groupLabel = "Angular"),
        UnitItem("degs", "Degrees per Second", "°/s", Category.FREQUENCY,
            toBase = { it / 360.0 }, fromBase = { it * 360.0 },
            groupLabel = "Angular"),
    )
}