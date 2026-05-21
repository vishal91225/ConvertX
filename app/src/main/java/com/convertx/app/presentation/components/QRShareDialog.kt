package com.convertx.app.presentation.components

import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.convertx.app.presentation.theme.Nunito
import com.convertx.app.presentation.theme.Outfit
import com.convertx.app.presentation.theme.Primary
import kotlinx.coroutines.launch

@Composable
fun QRShareDialog(
    content: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showCopiedTick by remember { mutableStateOf(false) }

    val qrBitmap: Bitmap? = remember(content) {
        try { generateQRCode(content, 500) } catch (e: Exception) { null }
    }

    // Entrance animation
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val sheetOffset by animateFloatAsState(
        targetValue = if (visible) 0f else 1f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 300f),
        label = "sheet_offset"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.BottomCenter
        ) {
            // Scrim
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .clickable(onClick = onDismiss)
            )

            // Sheet
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (sheetOffset * 600).dp)
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                // Drag handle
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f))
                    )
                }

                // Gradient header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF5B4FCF),
                                    Color(0xFF7C6FE0),
                                    Color(0xFF00897B)
                                )
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("↗", fontSize = 18.sp, color = Color.White)
                            Text(
                                "Share Conversion",
                                fontFamily = Outfit,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = Color.White
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        // Conversion display
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.Black.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = content,
                                fontFamily = Nunito,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = Color.White,
                                modifier = Modifier.padding(
                                    horizontal = 16.dp, vertical = 10.dp
                                ),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // QR Code
                    if (qrBitmap != null) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            // Outer glow ring
                            Box(
                                modifier = Modifier
                                    .size(170.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(
                                                Primary.copy(alpha = 0.15f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )
                            // QR white card
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = Color.White,
                                modifier = Modifier.size(156.dp),
                                shadowElevation = 12.dp
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        bitmap = qrBitmap.asImageBitmap(),
                                        contentDescription = "QR Code",
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                            // Corner accent dots
                            val corners = listOf(
                                Alignment.TopStart, Alignment.TopEnd,
                                Alignment.BottomStart, Alignment.BottomEnd
                            )
                        }

                        Text(
                            "Scan to share this conversion",
                            fontFamily = Nunito,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )

                    // Share options grid
                    Text(
                        "Share via",
                        fontFamily = Outfit,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Primary action — Share Image Card
                    Surface(
                        onClick = {
                            // Share via ShareCardGenerator (image)
                            try {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "📐 $content\n\n⚡ Converted with ConvertX"
                                    )
                                }
                                context.startActivity(
                                    Intent.createChooser(shareIntent, "Share Conversion")
                                )
                                onDismiss()
                            } catch (e: Exception) { /* no-op */ }
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Primary, Color(0xFF00897B))
                                    )
                                )
                                .padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Share,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        "Share Conversion",
                                        fontFamily = Outfit,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = Color.White
                                    )
                                    Text(
                                        "Send to any app",
                                        fontFamily = Nunito,
                                        fontSize = 12.sp,
                                        color = Color.White.copy(alpha = 0.75f)
                                    )
                                }
                                Spacer(Modifier.weight(1f))
                                Icon(
                                    Icons.Default.ArrowForward,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.8f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // Secondary actions row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Copy
                        ShareActionButton(
                            emoji = if (showCopiedTick) "✅" else "📋",
                            label = if (showCopiedTick) "Copied!" else "Copy Text",
                            color = Primary.copy(alpha = 0.1f),
                            contentColor = Primary,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                clipboardManager.setText(AnnotatedString(content))
                                showCopiedTick = true
                                scope.launch {
                                    kotlinx.coroutines.delay(1500)
                                    showCopiedTick = false
                                }
                            }
                        )

                        // WhatsApp
                        ShareActionButton(
                            emoji = "💬",
                            label = "WhatsApp",
                            color = Color(0xFF25D366).copy(alpha = 0.1f),
                            contentColor = Color(0xFF25D366),
                            modifier = Modifier.weight(1f),
                            onClick = {
                                try {
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        setPackage("com.whatsapp")
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "📐 $content\n\n⚡ ConvertX App"
                                        )
                                    }
                                    context.startActivity(intent)
                                    onDismiss()
                                } catch (e: Exception) {
                                    // WhatsApp not installed fallback
                                    val fallback = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, "📐 $content")
                                    }
                                    context.startActivity(
                                        Intent.createChooser(fallback, "Share via")
                                    )
                                }
                            }
                        )

                        // More
                        ShareActionButton(
                            emoji = "📤",
                            label = "More",
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "📐 $content\n\nConverted with ConvertX ⚡"
                                    )
                                }
                                context.startActivity(
                                    Intent.createChooser(intent, "Share via")
                                )
                                onDismiss()
                            }
                        )
                    }

                    // Close button
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Close",
                            fontFamily = Nunito,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Bottom safe area
                    Spacer(
                        Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars)
                    )
                }
            }
        }
    }
}

@Composable
private fun ShareActionButton(
    emoji: String,
    label: String,
    color: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 500f),
        label = "btn_scale"
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = color,
        modifier = modifier.scale(scale)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(emoji, fontSize = 22.sp)
            Text(
                label,
                fontFamily = Nunito,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                color = contentColor,
                textAlign = TextAlign.Center
            )
        }
    }
}