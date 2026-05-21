package com.convertx.app.presentation

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import com.convertx.app.presentation.theme.Nunito
import com.convertx.app.presentation.theme.Outfit

@Composable
fun ConvertXErrorDialog(
    message: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Something went wrong", fontFamily = Outfit, fontWeight = FontWeight.Bold)
        },
        text = {
            Text(message, fontFamily = Nunito)
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("OK", fontFamily = Nunito, fontWeight = FontWeight.Bold)
            }
        }
    )
}