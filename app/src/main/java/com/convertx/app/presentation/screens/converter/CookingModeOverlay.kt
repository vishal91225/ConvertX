package com.convertx.app.presentation.screens.converter

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.convertx.app.presentation.theme.Outfit
import com.convertx.app.presentation.theme.Nunito
import com.convertx.app.presentation.theme.Primary

@Composable
fun CookingModeScreen(
    inputValue: String,
    resultValue: String,
    fromUnitSymbol: String,
    toUnitSymbol: String,
    onInputChange: (String) -> Unit,
    onClose: () -> Unit,
    onVoiceInput: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A1A2E))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🍳 Cooking Mode",
                    fontFamily = Outfit,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color.White
                )
                IconButton(onClick = onClose) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Exit cooking mode",
                        tint = Color.White
                    )
                }
            }

            // Input — Large
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val inputFontSize = when {
                    inputValue.length > 10 -> 36.sp
                    inputValue.length > 7  -> 52.sp
                    inputValue.length > 4  -> 64.sp
                    else                   -> 80.sp
                }
                AutoSizeText(
                    text = if (inputValue.isEmpty()) "0" else inputValue,
                    fontFamily = Outfit,
                    fontWeight = FontWeight.Bold,
                    fontSize = inputFontSize,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.fillMaxWidth(),
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = fromUnitSymbol,
                    fontFamily = Nunito,
                    fontSize = 28.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }

            // Arrow
            Text("↓", fontSize = 40.sp, color = Primary)

            // Result — Large
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val inputFontSize = when {
                    inputValue.length > 10 -> 36.sp
                    inputValue.length > 7  -> 52.sp
                    inputValue.length > 4  -> 64.sp
                    else                   -> 80.sp
                }
                AutoSizeText(
                    text = if (resultValue.isEmpty()) "0" else resultValue,
                    fontFamily = Outfit,
                    fontWeight = FontWeight.Bold,
                    fontSize = inputFontSize,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.fillMaxWidth(),
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = toUnitSymbol,
                    fontFamily = Nunito,
                    fontSize = 28.sp,
                    color = Primary.copy(alpha = 0.8f)
                )
            }

            // Large number pad
            CookingNumberPad(
                onNumber = { digit ->
                    if (inputValue == "0" || inputValue.isEmpty()) onInputChange(digit)
                    else onInputChange(inputValue + digit)
                },
                onDecimal = {
                    if (!inputValue.contains('.')) onInputChange("$inputValue.")
                },
                onDelete = {
                    if (inputValue.isNotEmpty())
                        onInputChange(inputValue.dropLast(1))
                },
                onVoice = onVoiceInput,
                onClear = { onInputChange("") }
            )
        }
    }
}

@Composable
private fun CookingNumberPad(
    onNumber: (String) -> Unit,
    onDecimal: () -> Unit,
    onDelete: () -> Unit,
    onVoice: () -> Unit,
    onClear: () -> Unit
) {
    val buttons = listOf(
        listOf("7", "8", "9"),
        listOf("4", "5", "6"),
        listOf("1", "2", "3"),
        listOf(".", "0", "⌫")
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        buttons.forEach { row ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                row.forEach { label ->
                    Button(
                        onClick = {
                            when (label) {
                                "⌫" -> onDelete()
                                "." -> onDecimal()
                                else -> onNumber(label)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(68.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White.copy(alpha = 0.15f),
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = label,
                            fontFamily = Outfit,
                            fontWeight = FontWeight.Bold,
                            fontSize = 28.sp
                        )
                    }
                }
            }
        }

        // Bottom row: Clear + Voice
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = onClear,
                modifier = Modifier.weight(1f).height(68.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                    contentColor = Color.White
                )
            ) {
                Text("C", fontFamily = Outfit, fontWeight = FontWeight.Bold, fontSize = 28.sp)
            }
            Button(
                onClick = onVoice,
                modifier = Modifier.weight(1f).height(68.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary,
                    contentColor = Color.White
                )
            ) {
                Icon(Icons.Default.Mic, contentDescription = "Voice", modifier = Modifier.size(28.dp))
            }
        }
    }
}

@Composable
fun AutoSizeText(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 40.sp,
    color: Color = Color.Black,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    textAlign: TextAlign = TextAlign.Start,
    maxLines: Int = 1,
    overflow: TextOverflow = TextOverflow.Clip
) {
    var textSize by remember { mutableStateOf(fontSize) }

    Text(
        text = text,
        fontSize = textSize,
        color = color,
        fontWeight = fontWeight,
        fontFamily = fontFamily,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = overflow,
        modifier = modifier,
        onTextLayout = { result ->
            if (result.didOverflowWidth && textSize > 12.sp) {
                textSize *= 0.9f
            }
        }
    )
}