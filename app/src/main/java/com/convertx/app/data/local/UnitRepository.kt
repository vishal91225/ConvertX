package com.convertx.app.data.local

import com.convertx.app.data.local.units.*
import com.convertx.app.domain.model.Category
import com.convertx.app.domain.model.UnitItem
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UnitRepository @Inject constructor() {

    private val allUnits: Map<Category, List<UnitItem>> = mapOf(
        Category.LENGTH       to LengthUnits.all,
        Category.WEIGHT       to WeightUnits.all,
        Category.TEMPERATURE  to TemperatureUnits.all,
        Category.AREA         to AreaUnits.all,
        Category.VOLUME       to VolumeUnits.all,
        Category.SPEED        to SpeedUnits.all,
        Category.TIME         to TimeUnits.all,
        Category.ENERGY       to EnergyUnits.all,
        Category.POWER        to PowerUnits.all,
        Category.PRESSURE     to PressureUnits.all,
        Category.DATA         to DataStorageUnits.all,
        Category.ANGLE        to AngleUnits.all,
        Category.FUEL_ECONOMY to FuelEconomyUnits.all,
        Category.FREQUENCY    to FrequencyUnits.all,
        Category.COOKING      to CookingUnits.all,
        Category.CLOTHING     to ClothingSizeUnits.all,
        Category.NUMBER_SYSTEM to NumberSystemUnits.all,
        Category.FORCE        to ForceUnits.all,
        Category.TORQUE       to TorqueUnits.all,
        Category.CURRENCY     to emptyList(), // Currency from Room DB
    )

    fun getUnitsForCategory(category: Category): List<UnitItem> =
        allUnits[category] ?: emptyList()

    fun findUnit(id: String, category: Category): UnitItem? =
        allUnits[category]?.find { it.id == id }

    fun searchUnits(query: String): List<UnitItem> {
        if (query.isBlank()) return emptyList()
        val q = query.lowercase().trim()

        return allUnits.values.flatten()
            .mapNotNull { unit ->
                val score = calculateSearchScore(unit, q)
                if (score > 0) unit to score else null
            }
            .sortedByDescending { it.second }
            .map { it.first }
            .take(20)
    }

    private fun calculateSearchScore(unit: UnitItem, query: String): Int {
        var score = 0
        val name = unit.name.lowercase()
        val symbol = unit.symbol.lowercase()

        // Exact match — highest priority
        if (name == query || symbol == query) score += 100

        // Starts with query
        if (name.startsWith(query)) score += 50
        if (symbol.startsWith(query)) score += 60

        // Contains query
        if (name.contains(query)) score += 30
        if (symbol.contains(query)) score += 40

        // Alias match
        unit.aliases.forEach { alias ->
            if (alias.lowercase().contains(query)) score += 20
        }

        // Fuzzy — each char present
        if (query.length >= 2) {
            val matchedChars = query.count { name.contains(it) }
            if (matchedChars == query.length) score += 10
        }

        return score
    }


    fun getDefaultFromUnit(category: Category): UnitItem? =
        allUnits[category]?.firstOrNull()

    fun getDefaultToUnit(category: Category): UnitItem? =
        allUnits[category]?.getOrNull(3) ?: allUnits[category]?.getOrNull(1)

    fun getAllCategories(): List<Category> = Category.values().toList()
}