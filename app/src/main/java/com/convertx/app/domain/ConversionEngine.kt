package com.convertx.app.domain

import com.convertx.app.domain.model.Category
import com.convertx.app.domain.model.ConversionResult
import com.convertx.app.domain.model.MultiConversionResult
import com.convertx.app.domain.model.UnitItem
import kotlin.math.abs

object ConversionEngine {

    /**
     * Main conversion: fromUnit → toUnit via base unit
     */
    fun convert(
        value: Double,
        fromUnit: UnitItem,
        toUnit: UnitItem
    ): ConversionResult {
        if (value.isNaN() || value.isInfinite()) {
            return ConversionResult(
                fromValue = value,
                fromUnit = fromUnit,
                toValue = 0.0,
                toUnit = toUnit,
                isError = true,
                errorMessage = "Invalid number"
            )
        }

        return try {
            val baseValue = fromUnit.toBase(value)
            val result = toUnit.fromBase(baseValue)

            if (result.isNaN() || result.isInfinite()) {
                ConversionResult(
                    fromValue = value,
                    fromUnit = fromUnit,
                    toValue = 0.0,
                    toUnit = toUnit,
                    isError = true,
                    errorMessage = "Result is undefined"
                )
            } else {
                ConversionResult(
                    fromValue = value,
                    fromUnit = fromUnit,
                    toValue = result,
                    toUnit = toUnit,
                    formula = buildFormula(value, fromUnit, toUnit, result)
                )
            }
        } catch (e: Exception) {
            ConversionResult(
                fromValue = value,
                fromUnit = fromUnit,
                toValue = 0.0,
                toUnit = toUnit,
                isError = true,
                errorMessage = e.message ?: "Conversion error"
            )
        }
    }

    /**
     * Convert to ALL units in the same category at once
     */
    fun convertAll(
        value: Double,
        fromUnit: UnitItem,
        allUnits: List<UnitItem>
    ): MultiConversionResult {
        val results = allUnits.map { unit ->
            val baseValue = fromUnit.toBase(value)
            val converted = unit.fromBase(baseValue)
            unit to converted
        }
        return MultiConversionResult(value, fromUnit, results)
    }

    /**
     * Format result for display
     */
    fun formatResult(
        value: Double,
        decimalPlaces: Int = 6,
        forceScientific: Boolean = false
    ): String {
        if (value == 0.0) return "0"

        val absVal = abs(value)

        return if (forceScientific || absVal >= 1e12 || (absVal < 1e-6 && absVal > 0)) {
            "%.${decimalPlaces}e".format(value)
                .replace("e+0", "e")
                .replace("e+", "e")
                .replace("e0", "")
        } else {
            val formatted = "%.${decimalPlaces}f".format(value)
            // Remove trailing zeros after decimal
            if (formatted.contains('.')) {
                formatted.trimEnd('0').trimEnd('.')
            } else formatted
        }
    }

    /**
     * Parse math expressions like "5+3 km to miles"
     */
    fun parseMathExpression(input: String): Double? {
        return try {
            val cleaned = input.trim()
            // Simple expression evaluator
            evaluateExpression(cleaned)
        } catch (e: Exception) {
            null
        }
    }

    private fun evaluateExpression(expr: String): Double {
        val tokens = expr.trim()
        // Handle basic +, -, *, /
        return when {
            tokens.contains('+') && !tokens.startsWith('-') -> {
                val parts = tokens.split('+')
                parts.sumOf { evaluateExpression(it) }
            }
            tokens.lastIndexOf('-') > 0 -> {
                val idx = tokens.lastIndexOf('-')
                evaluateExpression(tokens.substring(0, idx)) -
                        evaluateExpression(tokens.substring(idx + 1))
            }
            tokens.contains('*') -> {
                val parts = tokens.split('*')
                parts.fold(1.0) { acc, s -> acc * evaluateExpression(s) }
            }
            tokens.contains('/') -> {
                val parts = tokens.split('/')
                parts.drop(1).fold(evaluateExpression(parts[0])) { acc, s ->
                    val divisor = evaluateExpression(s)
                    if (divisor == 0.0) throw ArithmeticException("Division by zero")
                    acc / divisor
                }
            }
            else -> tokens.trim().toDouble()
        }
    }

    private fun buildFormula(
        value: Double,
        fromUnit: UnitItem,
        toUnit: UnitItem,
        result: Double
    ): String {
        return "${formatResult(value)} ${fromUnit.symbol} = ${formatResult(result)} ${toUnit.symbol}"
    }

    /**
     * Number System conversions
     */
    object NumberSystem {
        fun decimalToBinary(decimal: Long): String = decimal.toString(2)
        fun decimalToOctal(decimal: Long): String = decimal.toString(8)
        fun decimalToHex(decimal: Long): String = decimal.toString(16).uppercase()
        fun decimalToBase32(decimal: Long): String = decimal.toString(32).uppercase()
        fun decimalToBase64Value(decimal: Long): String = decimal.toString() // shown as-is

        fun fromBase(value: String, base: Int): Long? {
            return try { value.toLong(base) } catch (e: Exception) { null }
        }

        fun validateInput(input: String, base: Int): Boolean {
            val validChars = when (base) {
                2 -> "01"
                8 -> "01234567"
                10 -> "0123456789"
                16 -> "0123456789ABCDEFabcdef"
                32 -> "0123456789ABCDEFGHIJKLMNOPQRSTUVabcdefghijklmnopqrstuv"
                else -> return false
            }
            return input.all { it in validChars }
        }

        fun convertAll(input: String, fromBase: Int): Map<String, String>? {
            val decimal = fromBase(input, fromBase) ?: return null
            return mapOf(
                "decimal" to decimal.toString(),
                "binary" to decimalToBinary(decimal),
                "octal" to decimalToOctal(decimal),
                "hex_upper" to decimalToHex(decimal),
                "hex_lower" to decimal.toString(16).lowercase(),
                "base32" to decimalToBase32(decimal)
            )
        }
    }
}