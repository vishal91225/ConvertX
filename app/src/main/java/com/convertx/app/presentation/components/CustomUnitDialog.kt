package com.convertx.app.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.convertx.app.data.local.entity.CustomUnitEntity
import com.convertx.app.domain.model.Category
import com.convertx.app.presentation.theme.Nunito
import com.convertx.app.presentation.theme.Outfit
import com.convertx.app.presentation.theme.Primary

@Composable
fun CustomUnitDialog(
    category: Category,
    onDismiss: () -> Unit,
    onSave: (CustomUnitEntity) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var symbol by remember { mutableStateOf("") }
    var factor by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                "✏️ Add Custom Unit",
                fontFamily = Outfit,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Create your own unit for ${category.displayName}",
                    fontFamily = Nunito,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Unit Name", fontFamily = Nunito) },
                    placeholder = { Text("e.g. Chai Cup", fontFamily = Nunito) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Primary
                    )
                )

                OutlinedTextField(
                    value = symbol,
                    onValueChange = { symbol = it },
                    label = { Text("Symbol", fontFamily = Nunito) },
                    placeholder = { Text("e.g. chai", fontFamily = Nunito) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Primary
                    )
                )

                OutlinedTextField(
                    value = factor,
                    onValueChange = { factor = it; isError = false },
                    label = { Text("Factor to base unit", fontFamily = Nunito) },
                    placeholder = {
                        Text(
                            "e.g. 150 (1 chai = 150 mL)",
                            fontFamily = Nunito
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                    isError = isError,
                    supportingText = {
                        if (isError) Text("Enter a valid number")
                        else Text(
                            "1 ${symbol.ifEmpty { "unit" }} = ? base units",
                            fontFamily = Nunito,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Primary
                    )
                )

                // Example hint
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                ) {
                    Text(
                        text = "💡 Example: For cooking, '1 Chai Cup = 150 mL'. " +
                                "Base unit for Volume is mL, so factor = 150",
                        fontFamily = Nunito,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(10.dp),
                        lineHeight = 18.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val factorVal = factor.toDoubleOrNull()
                    if (name.isBlank() || symbol.isBlank() || factorVal == null || factorVal <= 0) {
                        isError = true
                        return@Button
                    }
                    onSave(
                        CustomUnitEntity(
                            id = "custom_${System.currentTimeMillis()}",
                            name = name.trim(),
                            symbol = symbol.trim(),
                            category = category.name,
                            factorToBase = factorVal
                        )
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary)
            ) {
                Text("Save Unit", fontFamily = Nunito, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", fontFamily = Nunito)
            }
        }
    )
}