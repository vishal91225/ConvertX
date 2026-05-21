package com.convertx.app.presentation.components

import android.content.Context
import androidx.compose.animation.core.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.convertx.app.presentation.theme.Nunito
import com.convertx.app.presentation.theme.Outfit
import com.convertx.app.presentation.theme.Primary

@Composable
fun RateAppDialog(
    onRate: () -> Unit,
    onRemindLater: () -> Unit,
    onNeverAsk: () -> Unit
) {
    val uriHandler = LocalUriHandler.current
    var selectedStars by remember { mutableStateOf(0) }

    AlertDialog(
        onDismissRequest = onRemindLater,
        shape = RoundedCornerShape(28.dp),
        title = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("⚡", fontSize = 48.sp)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Enjoying ConvertX?",
                    fontFamily = Outfit,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    textAlign = TextAlign.Center
                )
            }
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Your rating helps other users discover ConvertX " +
                            "and motivates us to keep improving! 🚀",
                    fontFamily = Nunito,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 22.sp
                )

                // Star rating
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    (1..5).forEach { star ->
                        val scale by animateFloatAsState(
                            targetValue = if (star <= selectedStars) 1.3f else 1.0f,
                            animationSpec = spring(
                                dampingRatio = 0.4f,
                                stiffness = 500f
                            ),
                            label = "star_$star"
                        )
                        Text(
                            text = if (star <= selectedStars) "⭐" else "☆",
                            fontSize = 36.sp,
                            modifier = Modifier
                                .scale(scale)
                                .clickable { selectedStars = star }
                        )
                    }
                }

                if (selectedStars > 0) {
                    Text(
                        text = when(selectedStars) {
                            5 -> "Amazing! Thank you! 🎉"
                            4 -> "Great! We're glad you like it!"
                            3 -> "We'd love to do better. Thank you!"
                            2 -> "We'll work hard to improve!"
                            else -> "We're sorry. Please share feedback!"
                        },
                        fontFamily = Nunito,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = Primary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        },
        confirmButton = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        uriHandler.openUri(
                            "market://details?id=com.convertx.app"
                        )
                        onRate()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary),
                    enabled = selectedStars > 0
                ) {
                    Text(
                        "⭐ Rate on Play Store",
                        fontFamily = Outfit,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    TextButton(onClick = onRemindLater) {
                        Text(
                            "Later",
                            fontFamily = Nunito,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(onClick = onNeverAsk) {
                        Text(
                            "Don't ask again",
                            fontFamily = Nunito,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        },
        dismissButton = {}
    )
}