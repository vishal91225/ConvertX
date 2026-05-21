package com.convertx.app.data.local.units

import com.convertx.app.domain.model.Category
import com.convertx.app.domain.model.UnitItem

// Clothing uses lookup tables — these UnitItems just define the "types"
// Actual lookup tables are in ClothingSizeTables.kt
object ClothingSizeUnits {
    val all = listOf(
        UnitItem("shirts", "Shirts / Tops", "tops", Category.CLOTHING,
            toBase = { it }, fromBase = { it }, groupLabel = "Category"),
        UnitItem("pants", "Pants (Waist)", "pants", Category.CLOTHING,
            toBase = { it }, fromBase = { it }, groupLabel = "Category"),
        UnitItem("shoes_men", "Shoes (Men)", "shoes", Category.CLOTHING,
            toBase = { it }, fromBase = { it }, groupLabel = "Category"),
        UnitItem("shoes_women", "Shoes (Women)", "shoes", Category.CLOTHING,
            toBase = { it }, fromBase = { it }, groupLabel = "Category"),
        UnitItem("kids_shoes", "Kids Shoes", "shoes", Category.CLOTHING,
            toBase = { it }, fromBase = { it }, groupLabel = "Category"),
        UnitItem("bra", "Bra Sizes", "bra", Category.CLOTHING,
            toBase = { it }, fromBase = { it }, groupLabel = "Category"),
    )
}

// ── Clothing Size Lookup Tables ────────────────────────────────────────────────
object ClothingSizeTables {

    data class ShirtSize(
        val label: String,   // XS, S, M, L, XL
        val us: String, val eu: String, val uk: String, val jp: String
    )

    val shirts = listOf(
        ShirtSize("XS",  "XS", "32-34", "XS", "5-7"),
        ShirtSize("S",   "S",  "36-38", "S",  "9-11"),
        ShirtSize("M",   "M",  "40-42", "M",  "13"),
        ShirtSize("L",   "L",  "44-46", "L",  "15"),
        ShirtSize("XL",  "XL", "48-50", "XL", "17"),
        ShirtSize("XXL", "XXL","52-54", "XXL","19"),
        ShirtSize("XXXL","3XL","56",    "XXXL","21"),
    )

    data class ShoeSize(
        val us_men: String, val us_women: String,
        val eu: String, val uk: String, val jp: String, val cn: String
    )

    val shoes = listOf(
        ShoeSize("6",   "7",   "38-39", "5.5", "24",   "38"),
        ShoeSize("6.5", "7.5", "39",    "6",   "24.5", "39"),
        ShoeSize("7",   "8",   "40",    "6.5", "25",   "40"),
        ShoeSize("7.5", "8.5", "40-41", "7",   "25.5", "40-41"),
        ShoeSize("8",   "9",   "41",    "7.5", "26",   "41"),
        ShoeSize("8.5", "9.5", "41-42", "8",   "26.5", "41-42"),
        ShoeSize("9",   "10",  "42",    "8.5", "27",   "42"),
        ShoeSize("9.5", "10.5","42-43", "9",   "27.5", "42-43"),
        ShoeSize("10",  "11",  "43",    "9.5", "28",   "43"),
        ShoeSize("10.5","11.5","43-44", "10",  "28.5", "43-44"),
        ShoeSize("11",  "12",  "44",    "10.5","29",   "44"),
        ShoeSize("12",  "13",  "45",    "11.5","30",   "45"),
        ShoeSize("13",  "14",  "46",    "12.5","31",   "46"),
    )
}