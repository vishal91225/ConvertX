package com.convertx.app.data.local.units

import com.convertx.app.domain.model.Category
import com.convertx.app.domain.model.UnitItem

object NumberSystemUnits {
    // All shown simultaneously — not formula-based
    val all = listOf(
        UnitItem("decimal", "Decimal", "Base 10", Category.NUMBER_SYSTEM,
            toBase = { it }, fromBase = { it }, groupLabel = "Number Base"),
        UnitItem("binary", "Binary", "Base 2", Category.NUMBER_SYSTEM,
            toBase = { it }, fromBase = { it }, groupLabel = "Number Base"),
        UnitItem("octal", "Octal", "Base 8", Category.NUMBER_SYSTEM,
            toBase = { it }, fromBase = { it }, groupLabel = "Number Base"),
        UnitItem("hex", "Hexadecimal", "Base 16", Category.NUMBER_SYSTEM,
            toBase = { it }, fromBase = { it }, groupLabel = "Number Base"),
        UnitItem("base32", "Base 32", "Base 32", Category.NUMBER_SYSTEM,
            toBase = { it }, fromBase = { it }, groupLabel = "Number Base"),
        UnitItem("base64val", "Base 64", "Base 64", Category.NUMBER_SYSTEM,
            toBase = { it }, fromBase = { it }, groupLabel = "Number Base"),
    )
}