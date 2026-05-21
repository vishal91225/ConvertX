package com.convertx.app.presentation.components

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.convertx.app.domain.ConversionEngine
import com.convertx.app.presentation.theme.Nunito
import com.convertx.app.presentation.theme.Outfit
import com.convertx.app.presentation.theme.Primary
import kotlin.math.*

@Composable
fun ScientificCalculatorSheet(
    onResult: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var expression by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "🧮 Calculator",
                fontFamily = Outfit,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
            TextButton(onClick = onDismiss) {
                Text("Close", fontFamily = Nunito)
            }
        }

        // Display
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = expression.ifEmpty { "0" },
                    fontFamily = Nunito,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End,
                    maxLines = 2
                )
                Text(
                    text = result,
                    fontFamily = Outfit,
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp,
                    color = if (isError) MaterialTheme.colorScheme.error else Primary,
                    textAlign = TextAlign.End
                )
            }
        }

        // Scientific functions row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("sin", "cos", "tan", "√", "x²").forEach { fn ->
                OutlinedButton(
                    onClick = {
                        expression = when (fn) {
                            "sin" -> "sin($expression)"
                            "cos" -> "cos($expression)"
                            "tan" -> "tan($expression)"
                            "√"   -> "√($expression)"
                            "x²"  -> "$expression²"
                            else  -> expression
                        }
                        evaluateExpression(expression) { res, err ->
                            result = res
                            isError = err
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(4.dp)
                ) {
                    Text(fn, fontFamily = Nunito, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Standard buttons
        val rows = listOf(
            listOf("(", ")", "%", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "−"),
            listOf("1", "2", "3", "+"),
            listOf("±", "0", ".", "=")
        )

        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                row.forEach { btn ->
                    val isOperator = btn in listOf("÷", "×", "−", "+", "=", "%")
                    val isEquals = btn == "="

                    Button(
                        onClick = {
                            when (btn) {
                                "=" -> {
                                    evaluateExpression(expression) { res, err ->
                                        result = res
                                        isError = err
                                        if (!err) {
                                            expression = res
                                        }
                                    }
                                }
                                "⌫" -> expression = expression.dropLast(1)
                                "±" -> expression = if (expression.startsWith("-"))
                                    expression.drop(1) else "-$expression"
                                "÷" -> expression += "/"
                                "×" -> expression += "*"
                                "−" -> expression += "-"
                                else -> expression += btn
                            }
                            if (btn != "=") {
                                evaluateExpression(expression) { res, err ->
                                    result = res
                                    isError = err
                                }
                            }
                        },
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when {
                                isEquals -> Primary
                                isOperator -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            contentColor = when {
                                isEquals -> Color.White
                                isOperator -> MaterialTheme.colorScheme.onPrimaryContainer
                                else -> MaterialTheme.colorScheme.onSurface
                            }
                        )
                    ) {
                        Text(
                            btn,
                            fontFamily = Outfit,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                }
            }
        }

        // Use result button
        if (result.isNotEmpty() && !isError) {
            Button(
                onClick = { onResult(result) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary)
            ) {
                Text(
                    "Use $result in Converter →",
                    fontFamily = Nunito,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private fun evaluateExpression(
    expr: String,
    onResult: (String, Boolean) -> Unit
) {
    if (expr.isEmpty()) { onResult("", false); return }
    try {
        val cleaned = expr
            .replace("√(", "sqrt(")
            .replace("²", "^2")
            .replace(",", "")

        val value = ConversionEngine.parseMathExpression(cleaned)
        if (value != null) {
            onResult(ConversionEngine.formatResult(value, 6), false)
        } else {
            onResult("Error", true)
        }
    } catch (e: Exception) {
        onResult("Error", true)
    }
}