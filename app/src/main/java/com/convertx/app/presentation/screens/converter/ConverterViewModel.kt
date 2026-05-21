package com.convertx.app.presentation.screens.converter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.convertx.app.data.local.UnitRepository
import com.convertx.app.data.local.dao.CustomUnitDao
import com.convertx.app.data.preferences.UserPreferencesDataStore
import com.convertx.app.domain.ConversionEngine
import com.convertx.app.domain.model.Category
import com.convertx.app.domain.model.UnitItem
import com.convertx.app.domain.repository.CurrencyRepository
import com.convertx.app.domain.usecase.GetCurrencyRatesUseCase
import com.convertx.app.domain.usecase.SaveToHistoryUseCase
import com.convertx.app.domain.usecase.ToggleFavoriteUseCase
import com.convertx.app.presentation.AdManager
import com.convertx.app.presentation.RateAppManager
import com.convertx.app.presentation.components.HapticManager
import com.convertx.app.presentation.components.SmartSuggestion
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

// ── UI State ──────────────────────────────────────────────────────────────────
data class ConverterUiState(
    val category: Category = Category.LENGTH,
    val allUnits: List<UnitItem> = emptyList(),
    val fromUnit: UnitItem? = null,
    val toUnit: UnitItem? = null,
    val inputValue: String = "",
    val resultValue: String = "",
    val isError: Boolean = false,
    val errorMessage: String = "",
    val multiResults: List<Pair<UnitItem, String>> = emptyList(),
    val showAllUnits: Boolean = false,
    val isFavorite: Boolean = false,
    val formula: String = "",
    val didYouKnow: String = "",
    val isLoadingCurrency: Boolean = false,
    val currencyLastUpdated: Long? = null,
    val currencyOffline: Boolean = false,
    val decimalPlaces: Int = 6,
    val shouldShowAd: Boolean = false,
    val conversionCountForAd: Int = 0,
    val shouldCheckRateDialog: Boolean = false,
    val shouldVibrateError: Boolean = false,
    val prefilledFromValue: String = "",

    // Advanced features
    val showComparisonBars: Boolean = false,
    val comparisonData: List<ComparisonBarData> = emptyList(),
    val showTeacherMode: Boolean = false,
    val teacherSteps: List<String> = emptyList(),
    val conversionChain: List<ChainStep> = emptyList(),
    val showConversionChain: Boolean = false,
    val numberSystemResults: Map<String, String> = emptyMap(),
    val mathExpressionError: String = ""
)

data class ComparisonBarData(
    val unit: UnitItem,
    val value: Double,
    val normalizedRatio: Float,
    val formattedValue: String
)

data class ChainStep(
    val fromUnit: UnitItem,
    val toUnit: UnitItem,
    val fromValue: String,
    val toValue: String,
    val formula: String
)

// ── ViewModel ─────────────────────────────────────────────────────────────────
@HiltViewModel
class ConverterViewModel @Inject constructor(
    private val unitRepository: UnitRepository,
    private val saveToHistoryUseCase: SaveToHistoryUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val getCurrencyRatesUseCase: GetCurrencyRatesUseCase,
    private val currencyRepository: CurrencyRepository,
    private val prefsDataStore: UserPreferencesDataStore,
    private val adManager: AdManager,
    private val rateAppManager: RateAppManager,
    private val customUnitDao: CustomUnitDao ,
    private val hapticManager: HapticManager
) : ViewModel(){

    private val _uiState = MutableStateFlow(ConverterUiState())
    val uiState: StateFlow<ConverterUiState> = _uiState.asStateFlow()


    // ── Init ─────────────────────────────────────────────────────────────────
    fun initCategory(categoryName: String) {
        val category = try {
            Category.valueOf(categoryName)
        } catch (e: Exception) {
            Category.LENGTH
        }


        val units = unitRepository.getUnitsForCategory(category)
        val fromUnit = unitRepository.getDefaultFromUnit(category)
        val toUnit = unitRepository.getDefaultToUnit(category)


        val baseUnits = unitRepository.getUnitsForCategory(category)

        _uiState.update {
            it.copy(
                category = category,
                allUnits = baseUnits,
                fromUnit = fromUnit,
                toUnit = toUnit,
                didYouKnow = getDidYouKnow(category)
            )
        }

// 👇 CUSTOM UNITS OBSERVE
        // 👇 CUSTOM UNITS OBSERVE FIXED
        viewModelScope.launch {
            customUnitDao.getCustomUnitsForCategory(category.name)
                .collectLatest { customEntities ->

                    val customUnitItems = customEntities.map { entity ->
                        UnitItem(
                            id = entity.id,
                            name = entity.name,
                            symbol = entity.symbol,
                            category = category,
                            toBase = { it * entity.factorToBase },
                            fromBase = { it / entity.factorToBase },
                            groupLabel = "Custom ✏️"
                        )
                    }

                    _uiState.update { state ->
                        val baseUnitsFresh = unitRepository.getUnitsForCategory(category)
                        state.copy(allUnits = baseUnitsFresh + customUnitItems)
                    }
                }
        }

        // Load preferences
        viewModelScope.launch {
            prefsDataStore.preferences.collect { prefs ->
                _uiState.update {
                    it.copy(
                        decimalPlaces = prefs.decimalPlaces,

                    )
                }
            }
        }

        // Currency special handling
        if (category == Category.CURRENCY) {
            observeCurrencyRates()
            refreshCurrencyIfNeeded()
        }
    }

    fun initFromHistory(
        categoryName: String,
        fromValue: Double,
        fromUnitId: String,
        toUnitId: String
    ) {
        initCategory(categoryName)

        viewModelScope.launch {
            kotlinx.coroutines.delay(100)

            val state = _uiState.value

            val from = state.allUnits.find { it.id == fromUnitId }
            val to = state.allUnits.find { it.id == toUnitId }

            _uiState.update {
                it.copy(
                    fromUnit = from ?: it.fromUnit,
                    toUnit = to ?: it.toUnit,
                    inputValue = fromValue.toString()
                )
            }

            performConversion(fromValue)
        }
    }

    // ── Input Handling ────────────────────────────────────────────────────────
    fun onInputChange(raw: String) {
        // Math expression detection e.g. "5+3"
        val mathOps = listOf('+', '-', '*', '/')
        val hasMathOp = raw.any { it in mathOps } &&
                raw.indexOfFirst { it in mathOps } > 0

        if (hasMathOp) {
            // Try parse math expression
            val value = ConversionEngine.parseMathExpression(
                raw.substringBefore(' ').trim()
            )
            if (value != null) {
                _uiState.update {
                    it.copy(
                        inputValue = raw,
                        mathExpressionError = ""
                    )
                }
                performConversion(value)
                return
            } else {
                _uiState.update {
                    it.copy(
                        inputValue = raw,
                        mathExpressionError = "Invalid expression"
                    )
                }
                return
            }
        }

        _uiState.update { it.copy(inputValue = raw, mathExpressionError = "") }

        val value = raw.toDoubleOrNull()
        if (raw.isEmpty() || raw == "-") {
            _uiState.update {
                it.copy(resultValue = "", isError = false, multiResults = emptyList())
            }
            return
        }
        if (value == null) {
            _uiState.update {
                it.copy(
                    isError = true,
                    errorMessage = "Invalid number",
                    shouldVibrateError = true   // ⭐ ADD THIS
                )
            }
            return
        }
        performConversion(value)
    }

    fun setHapticFeedback(value: Boolean) {
        viewModelScope.launch {
            prefsDataStore.setHapticFeedback(value)
            hapticManager.isEnabled = value
        }
    }
    fun onErrorVibrated() {
        _uiState.update { it.copy(shouldVibrateError = false) }
    }

    fun prefillFromHistory(
        fromValue: String,
        fromUnitId: String,
        toUnitId: String
    ) {
        val state = _uiState.value
        val from = state.allUnits.find { it.id == fromUnitId }
        val to = state.allUnits.find { it.id == toUnitId }
        if (from != null) {
            _uiState.update { it.copy(fromUnit = from) }
        }
        if (to != null) {
            _uiState.update { it.copy(toUnit = to) }
        }
        if (fromValue.isNotEmpty() && fromValue != "0") {
            onInputChange(fromValue)
        }
    }
    fun saveCustomUnit(entity: com.convertx.app.data.local.entity.CustomUnitEntity) {
        viewModelScope.launch {
            customUnitDao.insertCustomUnit(entity)

            val newUnit = UnitItem(
                id = entity.id,
                name = entity.name,
                symbol = entity.symbol,
                category = _uiState.value.category,
                toBase = { it * entity.factorToBase },
                fromBase = { it / entity.factorToBase },
                groupLabel = "Custom ✏️"
            )

            _uiState.update {
                it.copy(allUnits = it.allUnits + newUnit)
            }
        }
    }

    private fun performConversion(value: Double) {
        val state = _uiState.value
        val fromUnit = state.fromUnit ?: return
        val toUnit = state.toUnit ?: return

        // Number System — special
        if (state.category == Category.NUMBER_SYSTEM) {
            val fromBase = getNumberBase(fromUnit.id)
            val results = ConversionEngine.NumberSystem.convertAll(
                _uiState.value.inputValue.trim(), fromBase
            )
            if (results != null) {
                _uiState.update {
                    it.copy(
                        numberSystemResults = results,
                        isError = false,
                        resultValue = results[toUnit.id] ?: ""
                    )
                }
            } else {
                _uiState.update {
                    it.copy(isError = true, errorMessage = "Invalid ${fromUnit.name} input")
                }
            }
            return
        }

        val result = ConversionEngine.convert(value, fromUnit, toUnit)

        if (result.isError) {
            _uiState.update {
                it.copy(isError = true, errorMessage = result.errorMessage)
            }
            return
        }

        val formattedResult = ConversionEngine.formatResult(
            result.toValue, state.decimalPlaces
        )

        // Multi results
        val multiResults = state.allUnits.map { unit ->
            val r = ConversionEngine.convert(value, fromUnit, unit)
            unit to ConversionEngine.formatResult(r.toValue, state.decimalPlaces)
        }

        // Teacher mode steps
        val teacherSteps = buildTeacherSteps(value, fromUnit, toUnit, result.toValue)

        // Comparison bars
        val comparisonData = buildComparisonBars(value, fromUnit, state.allUnits)

        _uiState.update {
            it.copy(
                resultValue = formattedResult,
                isError = false,
                errorMessage = "",
                formula = result.formula,
                multiResults = multiResults,
                teacherSteps = teacherSteps,
                comparisonData = comparisonData
            )
        }
        val newCount = _uiState.value.conversionCountForAd + 1
        _uiState.update {
            it.copy(
                conversionCountForAd = newCount,
                shouldShowAd = newCount % 8 == 0
            )
        }
        // ⭐ RATE APP LOGIC
        if (newCount % 10 == 0) {
            _uiState.update { it.copy(shouldCheckRateDialog = true) }
        }

        // Save to history
        viewModelScope.launch {
            saveToHistoryUseCase(value, fromUnit, result.toValue, toUnit)
        }
    }

    // ── Unit Selection ────────────────────────────────────────────────────────
    fun onFromUnitChange(unit: UnitItem) {
        _uiState.update { it.copy(fromUnit = unit) }
        val value = _uiState.value.inputValue.toDoubleOrNull() ?: return
        performConversion(value)
    }

    fun onRateDialogChecked() {
        _uiState.update { it.copy(shouldCheckRateDialog = false) }
    }

    fun onToUnitChange(unit: UnitItem) {
        _uiState.update { it.copy(toUnit = unit) }
        val value = _uiState.value.inputValue.toDoubleOrNull() ?: return
        performConversion(value)
    }

    fun onSwap() {
        val state = _uiState.value
        _uiState.update {
            it.copy(
                fromUnit = state.toUnit,
                toUnit = state.fromUnit,
                inputValue = if (state.resultValue.isNotEmpty()) state.resultValue else state.inputValue
            )
        }
        val value = _uiState.value.inputValue.toDoubleOrNull() ?: return
        performConversion(value)
    }

    // ── Advanced Features ─────────────────────────────────────────────────────
    fun onToggleAllUnits() {
        _uiState.update { it.copy(showAllUnits = !it.showAllUnits) }
    }

    fun onToggleComparisonBars() {
        _uiState.update { it.copy(showComparisonBars = !it.showComparisonBars) }
    }

    fun onToggleTeacherMode() {
        _uiState.update { it.copy(showTeacherMode = !it.showTeacherMode) }
    }

    fun onToggleConversionChain() {
        _uiState.update { it.copy(showConversionChain = !it.showConversionChain) }
    }

    fun onAddChainStep(toUnit: UnitItem) {
        val state = _uiState.value
        val lastToUnit = state.conversionChain.lastOrNull()?.toUnit
            ?: state.fromUnit
            ?: return
        val lastToValue = state.conversionChain.lastOrNull()?.toValue
            ?: state.inputValue
        val value = lastToValue.toDoubleOrNull() ?: return
        val result = ConversionEngine.convert(value, lastToUnit, toUnit)
        val step = ChainStep(
            fromUnit = lastToUnit,
            toUnit = toUnit,
            fromValue = ConversionEngine.formatResult(value, state.decimalPlaces),
            toValue = ConversionEngine.formatResult(result.toValue, state.decimalPlaces),
            formula = result.formula
        )
        _uiState.update { it.copy(conversionChain = it.conversionChain + step) }
    }

    fun onClearChain() {
        _uiState.update { it.copy(conversionChain = emptyList()) }
    }

    fun onRefreshDidYouKnow() {
        _uiState.update {
            it.copy(didYouKnow = getDidYouKnow(it.category))
        }
    }

    fun onMultiResultTap(unit: UnitItem) {
        onToUnitChange(unit)
    }

    // ── Favorites ─────────────────────────────────────────────────────────────
    fun onToggleFavorite() {
        viewModelScope.launch {
            val state = _uiState.value
            val from = state.fromUnit ?: return@launch
            val to = state.toUnit ?: return@launch
            val isFav = toggleFavoriteUseCase(
                fromUnit = from,
                toUnit = to,
                fromValue = state.inputValue.toDoubleOrNull() ?: 0.0,
                toValue = state.resultValue.toDoubleOrNull() ?: 0.0
            )
            _uiState.update { it.copy(isFavorite = isFav) }
        }
    }

    // ── Currency ──────────────────────────────────────────────────────────────
    private fun observeCurrencyRates() {
        viewModelScope.launch {
            getCurrencyRatesUseCase.observe().collect { rates ->
                val units = rates.map { rate ->
                    UnitItem(
                        id = rate.code,
                        name = "${rate.flagEmoji} ${rate.name}",
                        symbol = rate.symbol,
                        category = Category.CURRENCY,
                        toBase = { it / rate.rateToUSD },
                        fromBase = { it * rate.rateToUSD }
                    )
                }
                val lastUpdated = getCurrencyRatesUseCase.getLastUpdated()
                _uiState.update {
                    it.copy(
                        allUnits = units,
                        currencyLastUpdated = lastUpdated,
                        isLoadingCurrency = false
                    )
                }
                if (units.isNotEmpty() && _uiState.value.fromUnit == null) {
                    val usd = units.find { it.id == "USD" }
                    val inr = units.find { it.id == "INR" }
                    _uiState.update { it.copy(fromUnit = usd, toUnit = inr) }
                }
            }
        }
    }

    private fun refreshCurrencyIfNeeded() {
        viewModelScope.launch {
            val needed = getCurrencyRatesUseCase.isRefreshNeeded(24)
            if (needed) {
                _uiState.update { it.copy(isLoadingCurrency = true) }
                val result = getCurrencyRatesUseCase.refresh()
                _uiState.update {
                    it.copy(
                        isLoadingCurrency = false,
                        currencyOffline = result.isFailure
                    )
                }
            }
        }
    }

    fun onManualCurrencyRefresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingCurrency = true) }
            val result = getCurrencyRatesUseCase.refresh()
            _uiState.update {
                it.copy(
                    isLoadingCurrency = false,
                    currencyOffline = result.isFailure
                )
            }
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private fun buildTeacherSteps(
        value: Double,
        fromUnit: UnitItem,
        toUnit: UnitItem,
        result: Double
    ): List<String> {
        val baseValue = fromUnit.toBase(value)
        return listOf(
            "Step 1: Start with ${ConversionEngine.formatResult(value)} ${fromUnit.symbol}",
            "Step 2: Convert to base unit → ${ConversionEngine.formatResult(baseValue)} (base)",
            "Step 3: Apply ${toUnit.name} factor",
            "Step 4: Result = ${ConversionEngine.formatResult(result)} ${toUnit.symbol}",
            "✅ ${ConversionEngine.formatResult(value)} ${fromUnit.symbol} = ${ConversionEngine.formatResult(result)} ${toUnit.symbol}"
        )
    }

    private fun buildComparisonBars(
        value: Double,
        fromUnit: UnitItem,
        allUnits: List<UnitItem>
    ): List<ComparisonBarData> {
        val results = allUnits.take(8).mapNotNull { unit ->
            val r = ConversionEngine.convert(value, fromUnit, unit)
            if (!r.isError && r.toValue > 0) {
                unit to r.toValue
            } else null
        }
        val maxVal = results.maxOfOrNull { it.second } ?: return emptyList()
        return results.map { (unit, v) ->
            ComparisonBarData(
                unit = unit,
                value = v,
                normalizedRatio = (v / maxVal).toFloat().coerceIn(0.02f, 1f),
                formattedValue = ConversionEngine.formatResult(v, 4)
            )
        }
    }

    private fun getNumberBase(unitId: String): Int = when (unitId) {
        "binary"  -> 2
        "octal"   -> 8
        "decimal" -> 10
        "hex"     -> 16
        "base32"  -> 32
        else      -> 10
    }

    private fun getDidYouKnow(category: Category): String {
        val facts = didYouKnowFacts[category] ?: genericFacts
        return facts.random()
    }

    fun onSmartSuggestion(suggestion: SmartSuggestion) {
        val from = unitRepository.findUnit(suggestion.fromUnitId, _uiState.value.category)
            ?: return
        val to = unitRepository.findUnit(suggestion.toUnitId, _uiState.value.category)
            ?: return
        _uiState.update { it.copy(fromUnit = from, toUnit = to) }
        val value = _uiState.value.inputValue.toDoubleOrNull() ?: return
        performConversion(value)
    }
    private val genericFacts = listOf(
        "✨ ConvertX supports 500+ units across 20 categories!",
        "🌍 All conversions work completely offline.",
        "⚡ Tap any result row to set it as your target unit.",
        "📌 Star any conversion to pin it to your home screen.",
        "🔗 Use Chain mode to convert A → B → C in steps!"
    )
    private val didYouKnowFacts = mapOf(
        Category.LENGTH to listOf(
            "🌍 A light-year is about 9.46 trillion kilometers!",
            "📏 The meter was originally 1/10,000,000 of the distance from equator to North Pole.",
            "👣 An average human step is about 0.75 meters.",
            "🌊 The Mariana Trench is about 11 km deep.",
            "🚀 The Moon is ~384,400 km from Earth."
        ),
        Category.WEIGHT to listOf(
            "⚖️ The kilogram was defined by a platinum cylinder until 2019.",
            "🐋 A blue whale can weigh up to 200,000 kg!",
            "💎 One carat = 0.2 grams — used for gemstones.",
            "🌍 Earth weighs about 5.97 × 10²⁴ kg.",
            "🧂 A grain was literally the weight of a grain of wheat."
        ),
        Category.TEMPERATURE to listOf(
            "🥶 Absolute zero is -273.15°C — the coldest possible temperature.",
            "☀️ The surface of the Sun is about 5,500°C.",
            "🫀 Normal human body temp is 37°C / 98.6°F.",
            "💧 Water boils at 100°C at sea level.",
            "🧊 Water freezes at 0°C / 32°F."
        ),
        Category.SPEED to listOf(
            "💡 Light travels at 299,792,458 m/s — fastest in universe!",
            "🚄 The fastest train (maglev) reached 603 km/h.",
            "🌪️ The fastest wind gust recorded was 408 km/h.",
            "🐆 Cheetahs can run up to 120 km/h.",
            "🚀 Escape velocity from Earth is ~11.2 km/s."
        ),
        Category.CURRENCY to listOf(
            "💱 Over 180 currencies are recognized by the UN.",
            "💵 The US Dollar is used in 11 countries.",
            "🪙 The oldest currency still in use is the British Pound.",
            "💰 The most expensive currency is the Kuwaiti Dinar.",
            "📈 Currency exchange rates change every second!"
        ),
        Category.DATA to listOf(
            "💾 1 byte = 8 bits — enough to store one character.",
            "🧠 The human brain stores ~2.5 petabytes of memory.",
            "🌐 The internet generates ~2.5 quintillion bytes of data daily.",
            "📱 A typical photo is about 3-5 megabytes.",
            "🎬 A 4K movie is about 100 gigabytes uncompressed."
        ),
        Category.TIME to listOf(
            "⏰ A day on Venus is longer than its year!",
            "🌍 Earth is about 4.5 billion years old.",
            "⚡ The shortest time unit is Planck time: 5.39 × 10⁻⁴⁴ seconds.",
            "🌙 A lunar month is about 29.5 days.",
            "📅 A leap year has 366 days to account for Earth's orbit."
        ),
        Category.ENERGY to listOf(
            "⚡ A lightning bolt has about 1 billion joules of energy.",
            "🍎 An apple contains about 80 food calories (kcal).",
            "☀️ The Sun emits 3.8 × 10²⁶ watts per second.",
            "💡 A 60W bulb uses 60 joules every second.",
            "🔋 A AA battery stores about 9,000 joules."
        ),
        Category.AREA to listOf(
            "🌍 Russia is the largest country — over 17 million km²!",
            "🏠 An average Indian home is about 100 m².",
            "⚽ A football field is about 0.7 hectares.",
            "🇮🇳 India has 1 Bigha = ~1,337 m² (varies by state).",
            "🌾 1 Acre = 43,560 square feet — used in land measurement."
        ),
        Category.VOLUME to listOf(
            "🌊 All Earth's oceans hold ~1.335 billion km³ of water.",
            "🩸 An adult human body has ~5 liters of blood.",
            "🛢️ 1 oil barrel = 42 US gallons = 159 liters.",
            "🧃 A standard can of soda is 355 mL (US).",
            "🌧️ 1 inch of rainfall = 27,154 gallons per acre!"
        ),
        Category.PRESSURE to listOf(
            "🌊 Deep ocean pressure can exceed 1,000 atm.",
            "🩺 Normal blood pressure is 120/80 mmHg.",
            "🌍 Standard atmosphere = 101,325 Pascals.",
            "🚗 Car tires are inflated to ~30-35 PSI.",
            "⛰️ At Everest summit, pressure is only ~33 kPa."
        ),
        Category.POWER to listOf(
            "💡 A human body at rest uses about 80 watts.",
            "⚡ A lightning bolt releases ~1 terawatt for microseconds.",
            "🚗 A typical car engine is 100–200 horsepower.",
            "☀️ A solar panel generates ~300-400 watts.",
            "🏃 Usain Bolt peaked at ~2,600 watts during his sprint!"
        ),
        Category.ANGLE to listOf(
            "🔵 A full circle = 360° or 2π radians.",
            "📐 The Egyptians used angles to build the pyramids!",
            "🎯 A right angle is exactly 90° or π/2 radians.",
            "🌍 Earth tilts at 23.5° — causing our seasons.",
            "🧭 Gradians divide a circle into 400 parts, not 360."
        ),
        Category.COOKING to listOf(
            "🥄 A metric tablespoon = 15 mL, US = 14.79 mL.",
            "☕ A standard coffee cup is 240 mL in the US.",
            "🍳 A 'pinch' is officially about 0.308 mL.",
            "🇯🇵 Japanese cups are smaller — just 200 mL!",
            "🧂 A dash of salt is about 0.616 mL."
        ),
        Category.FORCE to listOf(
            "💪 1 kgf = 9.80665 N (your 1 kg bag pulls with 9.8 N).",
            "🚀 Rocket engines produce millions of Newtons of thrust.",
            "🕷️ A spider silk thread can hold 4× its weight.",
            "🌍 Gravity on Earth = 9.81 m/s² = 9.81 N per kg.",
            "🏋️ The world record deadlift is about 5,000 Newtons!"
        ),
        Category.FREQUENCY to listOf(
            "🎵 Human hearing range is 20 Hz to 20,000 Hz.",
            "📻 FM radio uses frequencies between 87.5–108 MHz.",
            "📱 WiFi operates at 2.4 GHz or 5 GHz.",
            "💡 AC power in India runs at 50 Hz.",
            "🧠 Human brain waves range from 0.5 to 100 Hz."
        ),
        Category.FUEL_ECONOMY to listOf(
            "🚗 Average car gets ~30 mpg (US) or ~12.7 km/L.",
            "⚡ Electric cars consume ~15–20 kWh per 100 km.",
            "✈️ A Boeing 747 burns ~4 L of fuel per second!",
            "🛵 A scooter can do 40+ km/L — very efficient!",
            "🌍 L/100km is used in Europe; mpg is used in USA/UK."
        ),
        Category.CLOTHING to listOf(
            "👟 Shoe sizes differ drastically across USA, EU, and UK!",
            "👕 An XL in USA might be XXL in Asia.",
            "📏 Always measure in cm for most accurate size conversion.",
            "🇯🇵 Japanese clothing sizes run smaller than Western sizes.",
            "👗 EU sizes for women's clothing add ~30 to US sizes."
        ),
        Category.NUMBER_SYSTEM to listOf(
            "💻 Computers use binary (0s and 1s) at their core.",
            "🎨 Colors in HTML use hexadecimal — #FF0000 is red!",
            "🕗 Ancient Babylonians used base-60 — that's why 60 min/hour.",
            "🔢 Hexadecimal makes binary easier — 1 hex = 4 bits.",
            "📱 IPv6 addresses are written in hexadecimal."
        ),
        Category.TORQUE to listOf(
            "🔧 Car engines produce 150–400 N·m of torque typically.",
            "🚗 Torque is rotational force — like tightening a bolt.",
            "⚡ Electric motors have high torque from 0 RPM!",
            "🔩 A standard bolt needs about 20–50 N·m to tighten.",
            "🏎️ F1 cars produce over 600 N·m of torque."
        ),
    )
}