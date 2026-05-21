package com.convertx.app.data.local.units

import com.convertx.app.domain.model.Category
import com.convertx.app.domain.model.UnitItem

object DataStorageUnits {
    // Base: Bit
    val all = listOf(
        UnitItem("bit", "Bit", "bit", Category.DATA,
            toBase = { it }, fromBase = { it }, groupLabel = "Decimal (SI)"),
        UnitItem("nibble", "Nibble", "nibble", Category.DATA,
            toBase = { it * 4.0 }, fromBase = { it / 4.0 }, groupLabel = "Decimal (SI)"),
        UnitItem("byte", "Byte", "B", Category.DATA,
            toBase = { it * 8.0 }, fromBase = { it / 8.0 }, groupLabel = "Decimal (SI)"),
        UnitItem("kb", "Kilobyte", "KB", Category.DATA,
            toBase = { it * 8000.0 }, fromBase = { it / 8000.0 }, groupLabel = "Decimal (SI)"),
        UnitItem("mb", "Megabyte", "MB", Category.DATA,
            toBase = { it * 8e6 }, fromBase = { it / 8e6 }, groupLabel = "Decimal (SI)"),
        UnitItem("gb", "Gigabyte", "GB", Category.DATA,
            toBase = { it * 8e9 }, fromBase = { it / 8e9 }, groupLabel = "Decimal (SI)"),
        UnitItem("tb", "Terabyte", "TB", Category.DATA,
            toBase = { it * 8e12 }, fromBase = { it / 8e12 }, groupLabel = "Decimal (SI)"),
        UnitItem("pb", "Petabyte", "PB", Category.DATA,
            toBase = { it * 8e15 }, fromBase = { it / 8e15 }, groupLabel = "Decimal (SI)"),
        UnitItem("eb", "Exabyte", "EB", Category.DATA,
            toBase = { it * 8e18 }, fromBase = { it / 8e18 }, groupLabel = "Decimal (SI)"),
        UnitItem("zb", "Zettabyte", "ZB", Category.DATA,
            toBase = { it * 8e21 }, fromBase = { it / 8e21 }, groupLabel = "Decimal (SI)"),
        UnitItem("yb", "Yottabyte", "YB", Category.DATA,
            toBase = { it * 8e24 }, fromBase = { it / 8e24 }, groupLabel = "Decimal (SI)"),
        // Binary (IEC)
        UnitItem("kib", "Kibibyte", "KiB", Category.DATA,
            toBase = { it * 8192.0 }, fromBase = { it / 8192.0 }, groupLabel = "Binary (IEC)"),
        UnitItem("mib", "Mebibyte", "MiB", Category.DATA,
            toBase = { it * 8388608.0 }, fromBase = { it / 8388608.0 }, groupLabel = "Binary (IEC)"),
        UnitItem("gib", "Gibibyte", "GiB", Category.DATA,
            toBase = { it * 8589934592.0 }, fromBase = { it / 8589934592.0 }, groupLabel = "Binary (IEC)"),
        UnitItem("tib", "Tebibyte", "TiB", Category.DATA,
            toBase = { it * 8.796e12 }, fromBase = { it / 8.796e12 }, groupLabel = "Binary (IEC)"),
        UnitItem("pib", "Pebibyte", "PiB", Category.DATA,
            toBase = { it * 9.007e15 }, fromBase = { it / 9.007e15 }, groupLabel = "Binary (IEC)"),
        UnitItem("eib", "Exbibyte", "EiB", Category.DATA,
            toBase = { it * 9.223e18 }, fromBase = { it / 9.223e18 }, groupLabel = "Binary (IEC)"),
    )
}