package com.convertx.app.domain.model

enum class Category(
    val displayName: String,
    val icon: String,
    val unitCount: Int
) {
    LENGTH("Length", "straighten", 30),
    WEIGHT("Weight", "scale", 22),
    TEMPERATURE("Temperature", "thermostat", 6),
    AREA("Area", "square_foot", 16),
    VOLUME("Volume", "water_drop", 24),
    SPEED("Speed", "speed", 12),
    TIME("Time", "schedule", 17),
    ENERGY("Energy", "bolt", 17),
    POWER("Power", "power", 13),
    PRESSURE("Pressure", "compress", 18),
    DATA("Data Storage", "storage", 17),
    ANGLE("Angle", "360", 8),
    FUEL_ECONOMY("Fuel Economy", "local_gas_station", 7),
    FREQUENCY("Frequency", "waves", 11),
    COOKING("Cooking", "restaurant", 20),
    CLOTHING("Clothing Size", "checkroom", 6),
    NUMBER_SYSTEM("Number System", "calculate", 6),
    FORCE("Force", "fitness_center", 11),
    TORQUE("Torque", "settings", 10),
    CURRENCY("Currency", "currency_exchange", 170)
}