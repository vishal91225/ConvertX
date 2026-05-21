package com.convertx.app.presentation.components

import android.content.Context
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import java.util.*

data class VoiceInputResult(
    val rawText: String,
    val parsedValue: String?,
    val parsedFromUnit: String?,
    val parsedToUnit: String?
)

// Parse "5 kilometers to miles" → value=5, from=km, to=mi
fun parseVoiceInput(text: String): VoiceInputResult {
    val lower = text.lowercase(Locale.getDefault()).trim()

    // Extract number
    val numberRegex = Regex("""[\d.]+""")
    val numberMatch = numberRegex.find(lower)
    val parsedValue = numberMatch?.value

    // Extract units (simple keyword matching)
    val fromUnit = extractUnit(lower.substringBefore(" to "))
    val toUnit = extractUnit(lower.substringAfter(" to "))

    return VoiceInputResult(
        rawText = text,
        parsedValue = parsedValue,
        parsedFromUnit = fromUnit,
        parsedToUnit = toUnit
    )
}

private fun extractUnit(text: String): String? {
    val unitKeywords = mapOf(
        "kilometer" to "km", "kilometres" to "km", "km" to "km",
        "meter" to "m", "metre" to "m",
        "centimeter" to "cm", "centimetre" to "cm",
        "millimeter" to "mm",
        "mile" to "mi", "miles" to "mi",
        "foot" to "ft", "feet" to "ft",
        "inch" to "in", "inches" to "in",
        "yard" to "yd", "yards" to "yd",
        "kilogram" to "kg", "kilograms" to "kg",
        "gram" to "g", "grams" to "g",
        "pound" to "lb", "pounds" to "lb",
        "ounce" to "oz", "ounces" to "oz",
        "celsius" to "c", "fahrenheit" to "f", "kelvin" to "k",
        "liter" to "l", "litre" to "l", "liters" to "l",
        "gallon" to "us_gal", "gallons" to "us_gal",
        "second" to "s", "seconds" to "s",
        "minute" to "min", "minutes" to "min",
        "hour" to "hr", "hours" to "hr",
        "dollar" to "USD", "euro" to "EUR",
        "rupee" to "INR", "rupees" to "INR",
        "joule" to "j", "joules" to "j",
        "watt" to "w", "watts" to "w",
        "kilowatt" to "kw"
    )
    return unitKeywords.entries
        .firstOrNull { text.contains(it.key) }
        ?.value
}

@Composable
fun rememberVoiceLauncher(
    onResult: (VoiceInputResult) -> Unit
): () -> Unit {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val matches = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
        val text = matches?.firstOrNull() ?: return@rememberLauncherForActivityResult
        onResult(parseVoiceInput(text))
    }

    return {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Say: '5 kilometers to miles'")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        launcher.launch(intent)
    }
}