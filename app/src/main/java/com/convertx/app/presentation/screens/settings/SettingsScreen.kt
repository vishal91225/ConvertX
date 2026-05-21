package com.convertx.app.presentation.screens.settings

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.convertx.app.presentation.navigation.Screen
import com.convertx.app.presentation.theme.Nunito
import com.convertx.app.presentation.theme.Outfit
import com.convertx.app.presentation.theme.Primary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel(),
    navController: NavHostController
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val prefs = uiState.prefs
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current

    val csvImportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri -> uri?.let { viewModel.importFromCsv(context, it) } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Settings",
                        fontFamily = Outfit,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp, end = 16.dp,
                top = paddingValues.calculateTopPadding(),
                bottom = 40.dp
            ),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // App identity card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF1A0A3E),
                                    Color(0xFF0D1A35),
                                    Color(0xFF071E1C)
                                )
                            )
                        )
                        .padding(24.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(Primary, Color(0xFF00897B))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("⚡", fontSize = 28.sp)
                        }
                        Column {
                            Text(
                                "ConvertX",
                                fontFamily = Outfit,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = Color.White
                            )
                            Text(
                                "Version 1.0.0  •  500+ units",
                                fontFamily = Nunito,
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.55f)
                            )
                        }
                    }
                }
            }

            // APPEARANCE
            item { PremiumSectionHeader("🎨  Appearance") }
            item {
                PremiumCard {
                    // Theme
                    PremiumRow(icon = Icons.Outlined.DarkMode, title = "Theme") {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("System", "Light", "Dark").forEachIndexed { i, label ->
                                val sel = when (prefs.themeMode) {
                                    "light" -> 1; "dark" -> 2; else -> 0
                                }
                                Surface(
                                    onClick = {
                                        viewModel.setThemeMode(
                                            when (i) { 1 -> "light"; 2 -> "dark"; else -> "system" }
                                        )
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (sel == i) Primary else MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        label,
                                        fontFamily = Nunito,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        color = if (sel == i) Color.White else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }

                    PremiumDivider()

                    // Dynamic Color
                    PremiumToggleRow(
                        icon = Icons.Outlined.Palette,
                        title = "Material You",
                        subtitle = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
                            "Adapts to your wallpaper colors"
                        else "Requires Android 12+",
                        checked = prefs.dynamicColor,
                        onCheckedChange = viewModel::setDynamicColor,
                        enabled = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                    )

                    PremiumDivider()

                    // Accent color
                    PremiumRow(icon = Icons.Outlined.ColorLens, title = "Accent Color") {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf(
                                "purple" to Color(0xFF5B4FCF),
                                "teal" to Color(0xFF00897B),
                                "orange" to Color(0xFFF57C00),
                                "blue" to Color(0xFF1E88E5),
                                "green" to Color(0xFF43A047),
                                "pink" to Color(0xFFAD1457)
                            ).forEach { (name, color) ->
                                val isSelected = prefs.accentColor == name
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                        .border(
                                            if (isSelected) 3.dp else 0.dp,
                                            if (isSelected) MaterialTheme.colorScheme.onSurface
                                            else Color.Transparent,
                                            CircleShape
                                        )
                                        .clickable { viewModel.setAccentColor(name) }
                                ) {
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Color.Black.copy(alpha = 0.15f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("✓", fontSize = 13.sp, color = Color.White)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // PREFERENCES
            item { PremiumSectionHeader("⚙️  Preferences") }
            item {
                PremiumCard {
                    PremiumRow(icon = Icons.Outlined.Numbers, title = "Number Format") {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("1,000.00", "1.000,00", "1 000,00").forEach { fmt ->
                                Surface(
                                    onClick = { viewModel.setNumberFormat(fmt) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (prefs.numberFormat == fmt) Primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        fmt,
                                        fontFamily = Nunito,
                                        fontSize = 11.sp,
                                        color = if (prefs.numberFormat == fmt) Color.White
                                        else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }

                    PremiumDivider()

                    PremiumRow(icon = Icons.Outlined.Calculate, title = "Decimal Places") {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(2, 4, 6, 8, 10).forEach { n ->
                                Surface(
                                    onClick = { viewModel.setDecimalPlaces(n) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (prefs.decimalPlaces == n) Primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        "$n",
                                        fontFamily = Nunito,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = if (prefs.decimalPlaces == n) Color.White
                                        else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }

                    PremiumDivider()

                    PremiumToggleRow(
                        icon = Icons.Outlined.Vibration,
                        title = "Haptic Feedback",
                        subtitle = "Feel subtle vibrations on interactions",
                        checked = prefs.hapticFeedback,
                        onCheckedChange = viewModel::setHapticFeedback
                    )
                }
            }

            // CURRENCY
            item { PremiumSectionHeader("💱  Currency") }
            item {
                PremiumCard {
                    PremiumToggleRow(
                        icon = Icons.Outlined.Sync,
                        title = "Auto-refresh Rates",
                        subtitle = "Fetch latest exchange rates every 24 hours",
                        checked = prefs.autoRefreshCurrency,
                        onCheckedChange = viewModel::setAutoRefreshCurrency
                    )
                }
            }

            // DATA
            item { PremiumSectionHeader("🗃️  Data") }
            item {
                PremiumCard {
                    PremiumClickRow(
                        icon = Icons.Outlined.FileDownload,
                        title = "Export History as CSV",
                        subtitle = "Save all conversions to spreadsheet",
                        onClick = { viewModel.exportHistory(context) }
                    )
                    PremiumDivider()
                    PremiumClickRow(
                        icon = Icons.Outlined.FileUpload,
                        title = "Import from CSV",
                        subtitle = "Bulk import conversions",
                        onClick = { csvImportLauncher.launch("text/*") }
                    )
                    PremiumDivider()
                    PremiumClickRow(
                        icon = Icons.Outlined.CurrencyExchange,
                        title = "Clear Currency Cache",
                        subtitle = "Force refresh exchange rates",
                        onClick = viewModel::onShowClearCacheDialog
                    )
                    PremiumDivider()
                    PremiumClickRow(
                        icon = Icons.Outlined.DeleteSweep,
                        title = "Clear All History",
                        subtitle = "Permanently delete conversion history",
                        iconTint = MaterialTheme.colorScheme.error,
                        onClick = viewModel::onShowClearHistoryDialog
                    )
                }
            }

            // ABOUT
            item { PremiumSectionHeader("ℹ️  About") }
            item {
                PremiumCard {
                    // Feature guide - highlighted
                    Surface(
                        onClick = { navController.navigate(Screen.FeatureGuide.route) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color(0xFFFFC107).copy(alpha = 0.12f),
                                            Color(0xFFFF9800).copy(alpha = 0.06f)
                                        )
                                    )
                                )
                                .border(
                                    0.5.dp,
                                    Color(0xFFFFC107).copy(alpha = 0.4f),
                                    RoundedCornerShape(14.dp)
                                )
                                .padding(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text("✨", fontSize = 22.sp)
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        "Feature Guide",
                                        fontFamily = Nunito,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        "Discover all features — tap to explore",
                                        fontFamily = Nunito,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    tint = Color(0xFFFFC107),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    PremiumDivider()

                    PremiumClickRow(
                        icon = Icons.Outlined.Star,
                        title = "Rate on Play Store",
                        subtitle = "Love the app? Leave a review!",
                        iconTint = Color(0xFFFFC107),
                        onClick = { uriHandler.openUri("market://details?id=com.convertx.app") }
                    )
                    PremiumDivider()
                    PremiumClickRow(
                        icon = Icons.Outlined.PrivacyTip,
                        title = "Privacy Policy",
                        onClick = { navController.navigate(Screen.PrivacyPolicy.route) }
                    )
                    PremiumDivider()
                    PremiumClickRow(
                        icon = Icons.Outlined.Description,
                        title = "Terms of Service",
                        onClick = { navController.navigate(Screen.TermsOfService.route) }
                    )
                    PremiumDivider()
                    PremiumClickRow(
                        icon = Icons.Outlined.Email,
                        title = "Contact & Feedback",
                        subtitle = "examedge.service@gmail.com",
                        onClick = { uriHandler.openUri("mailto:examedge.service@gmail.com") }
                    )
                    PremiumDivider()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                Icons.Outlined.Info,
                                contentDescription = null,
                                tint = Primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                "Version",
                                fontFamily = Nunito,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                        }
                        Text(
                            "1.0.0 (build 1)",
                            fontFamily = Nunito,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // ADS
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text("📢", fontSize = 18.sp)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "Supported by Ads",
                                fontFamily = Nunito,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                            Text(
                                "ConvertX is free forever. Ads help us maintain live currency rates, add new features, and keep everything running.",
                                fontFamily = Nunito,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }
        }
    }

    // Dialogs
    if (uiState.showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = viewModel::onDismissClearHistoryDialog,
            title = { Text("Clear History?", fontFamily = Outfit, fontWeight = FontWeight.Bold) },
            text = { Text("All conversion history will be permanently deleted.", fontFamily = Nunito) },
            confirmButton = {
                Button(
                    onClick = viewModel::onClearHistory,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Delete", fontFamily = Nunito, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                OutlinedButton(onClick = viewModel::onDismissClearHistoryDialog, shape = RoundedCornerShape(12.dp)) {
                    Text("Cancel", fontFamily = Nunito)
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }

    if (uiState.showClearCacheDialog) {
        AlertDialog(
            onDismissRequest = viewModel::onDismissClearCacheDialog,
            title = { Text("Clear Currency Cache?", fontFamily = Outfit) },
            text = { Text("App will fetch fresh rates on next open.", fontFamily = Nunito) },
            confirmButton = {
                Button(onClick = viewModel::onClearCurrencyCache, shape = RoundedCornerShape(12.dp)) {
                    Text("Clear", fontFamily = Nunito, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = viewModel::onDismissClearCacheDialog, shape = RoundedCornerShape(12.dp)) {
                    Text("Cancel", fontFamily = Nunito)
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }
}

// ── Premium Reusable Components ───────────────────────────────────────────────
@Composable
private fun PremiumSectionHeader(title: String) {
    Text(
        text = title,
        fontFamily = Outfit,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        letterSpacing = 0.5.sp,
        modifier = Modifier.padding(start = 4.dp, top = 12.dp, bottom = 2.dp)
    )
}

@Composable
private fun PremiumCard(content: @Composable ColumnScope.() -> Unit) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content
        )
    }
}

@Composable
private fun PremiumDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
        thickness = 0.5.dp
    )
}

@Composable
private fun PremiumRow(icon: ImageVector, title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(Primary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = Primary, modifier = Modifier.size(17.dp))
            }
            Text(title, fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        }
        content()
    }
}

@Composable
private fun PremiumToggleRow(
    icon: ImageVector, title: String, subtitle: String = "",
    checked: Boolean, onCheckedChange: (Boolean) -> Unit, enabled: Boolean = true
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(
                        if (enabled) Primary.copy(alpha = 0.1f)
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon, null,
                    tint = if (enabled) Primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(17.dp)
                )
            }
            Column {
                Text(title, fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                if (subtitle.isNotEmpty()) {
                    Text(
                        subtitle, fontFamily = Nunito, fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Switch(
            checked = checked, onCheckedChange = onCheckedChange, enabled = enabled,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Primary)
        )
    }
}

@Composable
private fun PremiumClickRow(
    icon: ImageVector, title: String, subtitle: String = "",
    iconTint: Color = Primary, onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(iconTint.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = iconTint, modifier = Modifier.size(17.dp))
            }
            Column {
                Text(title, fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                if (subtitle.isNotEmpty()) {
                    Text(
                        subtitle, fontFamily = Nunito, fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Icon(
            Icons.Default.ChevronRight, null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
            modifier = Modifier.size(18.dp)
        )
    }
}