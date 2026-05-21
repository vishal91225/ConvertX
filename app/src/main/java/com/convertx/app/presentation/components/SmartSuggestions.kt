package com.convertx.app.presentation.components

import com.convertx.app.domain.model.Category
import com.convertx.app.domain.model.UnitItem

data class SmartSuggestion(
    val label: String,
    val fromUnitId: String,
    val toUnitId: String,
    val description: String
)

object SmartSuggestionsProvider {

    // Most commonly used conversions per category
    private val suggestions = mapOf(
        Category.LENGTH to listOf(
            SmartSuggestion("km → mi", "km", "mi", "Kilometers to Miles"),
            SmartSuggestion("m → ft", "m", "ft", "Meter to Feet"),
            SmartSuggestion("cm → in", "cm", "in", "Centimeter to Inch"),
            SmartSuggestion("ft → m", "ft", "m", "Feet to Meter")
        ),
        Category.WEIGHT to listOf(
            SmartSuggestion("kg → lb", "kg", "lb", "Kilogram to Pound"),
            SmartSuggestion("g → oz", "g", "oz", "Gram to Ounce"),
            SmartSuggestion("kg → g", "kg", "g", "Kilogram to Gram"),
            SmartSuggestion("lb → kg", "lb", "kg", "Pound to Kilogram")
        ),
        Category.TEMPERATURE to listOf(
            SmartSuggestion("°C → °F", "c", "f", "Celsius to Fahrenheit"),
            SmartSuggestion("°F → °C", "f", "c", "Fahrenheit to Celsius"),
            SmartSuggestion("°C → K", "c", "k", "Celsius to Kelvin")
        ),
        Category.AREA to listOf(
            SmartSuggestion("m² → ft²", "m2", "ft2", "Square Meter to Sq Foot"),
            SmartSuggestion("acre → m²", "acre", "m2", "Acre to Square Meter"),
            SmartSuggestion("km² → mi²", "km2", "mi2", "Sq Km to Sq Mile")
        ),
        Category.VOLUME to listOf(
            SmartSuggestion("L → gal", "l", "us_gal", "Liter to US Gallon"),
            SmartSuggestion("mL → tsp", "ml", "us_tsp", "Milliliter to Teaspoon"),
            SmartSuggestion("L → fl oz", "l", "us_floz", "Liter to Fluid Ounce")
        ),
        Category.SPEED to listOf(
            SmartSuggestion("km/h → mph", "kmh", "mph", "KM/H to MPH"),
            SmartSuggestion("mph → km/h", "mph", "kmh", "MPH to KM/H"),
            SmartSuggestion("m/s → km/h", "ms", "kmh", "M/S to KM/H")
        ),
        Category.DATA to listOf(
            SmartSuggestion("GB → MB", "gb", "mb", "Gigabyte to Megabyte"),
            SmartSuggestion("MB → KB", "mb", "kb", "Megabyte to Kilobyte"),
            SmartSuggestion("TB → GB", "tb", "gb", "Terabyte to Gigabyte")
        ),
        Category.CURRENCY to listOf(
            SmartSuggestion("USD → INR", "USD", "INR", "Dollar to Rupee"),
            SmartSuggestion("EUR → USD", "EUR", "USD", "Euro to Dollar"),
            SmartSuggestion("GBP → INR", "GBP", "INR", "Pound to Rupee"),
            SmartSuggestion("USD → EUR", "USD", "EUR", "Dollar to Euro")
        ),
        Category.TIME to listOf(
            SmartSuggestion("hr → min", "hr", "min", "Hour to Minute"),
            SmartSuggestion("day → hr", "day", "hr", "Day to Hour"),
            SmartSuggestion("min → s", "min", "s", "Minute to Second")
        ),
        Category.ENERGY to listOf(
            SmartSuggestion("kJ → kcal", "kj", "kcal", "Kilojoule to Calorie"),
            SmartSuggestion("kWh → J", "kwh", "j", "KWH to Joule"),
            SmartSuggestion("kcal → kJ", "kcal", "kj", "Calorie to Kilojoule")
        )
    )

    fun getSuggestions(category: Category): List<SmartSuggestion> =
        suggestions[category] ?: emptyList()
}