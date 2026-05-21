package com.convertx.app.presentation.screens.converter

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.convertx.app.data.local.units.ClothingSizeTables
import com.convertx.app.domain.model.Category
import com.convertx.app.domain.model.UnitItem
import com.convertx.app.presentation.components.*
import com.convertx.app.presentation.theme.Nunito
import com.convertx.app.presentation.theme.Outfit
import com.convertx.app.presentation.theme.Primary
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConverterScreen(
    categoryId: String,
    prefillFromValue: String = "",
    prefillFromUnit: String = "",
    prefillToUnit: String = "",
    onNavigateBack: () -> Unit,
    viewModel: ConverterViewModel = hiltViewModel()
) {
    LaunchedEffect(categoryId) { viewModel.initCategory(categoryId) }
    LaunchedEffect(prefillFromValue, prefillFromUnit, prefillToUnit) {
        if (prefillFromValue.isNotEmpty()) {
            kotlinx.coroutines.delay(200)
            viewModel.initFromHistory(
                categoryName = categoryId,
                fromValue = prefillFromValue.toDoubleOrNull() ?: 0.0,
                fromUnitId = prefillFromUnit,
                toUnitId = prefillToUnit
            )
        }
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val clipboardManager = LocalClipboardManager.current
    val sheetState = rememberModalBottomSheetState()
    var showFormulaSheet by remember { mutableStateOf(false) }
    var showCookingMode by remember { mutableStateOf(false) }
    var showQRDialog by remember { mutableStateOf(false) }  // Share dialog trigger
    var showCalculator by remember { mutableStateOf(false) }
    var showCustomUnitDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val adManager = remember {
        dagger.hilt.android.EntryPointAccessors
            .fromApplication(context.applicationContext,
                com.convertx.app.di.AdManagerEntryPoint::class.java).adManager()
    }
    val hapticManager = remember {
        dagger.hilt.android.EntryPointAccessors
            .fromApplication(context.applicationContext,
                com.convertx.app.di.HapticEntryPoint::class.java).hapticManager()
    }
    val rateAppManager = remember {
        dagger.hilt.android.EntryPointAccessors
            .fromApplication(context.applicationContext,
                com.convertx.app.di.RateAppEntryPoint::class.java).rateAppManager()
    }

    var showRateDialog by remember { mutableStateOf(false) }
    val activity = context as? android.app.Activity

    LaunchedEffect(uiState.shouldShowAd) {
        if (uiState.shouldShowAd && activity != null) adManager.onConversionPerformed(activity)
    }
    LaunchedEffect(uiState.shouldCheckRateDialog) {
        if (uiState.shouldCheckRateDialog) {
            showRateDialog = rateAppManager.shouldShowRateDialog(context)
            viewModel.onRateDialogChecked()
        }
    }
    LaunchedEffect(uiState.shouldVibrateError) {
        if (uiState.shouldVibrateError) {
            hapticManager.vibrateError()
            viewModel.onErrorVibrated()
        }
    }

    // Gradient colors for this category
    val (gradStart, gradEnd) = getCategoryGradient(uiState.category)

    Scaffold(
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = RoundedCornerShape(16.dp),
                    containerColor = MaterialTheme.colorScheme.inverseSurface,
                    contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        },
        topBar = {
            PremiumConverterTopBar(
                category = uiState.category,
                isFavorite = uiState.isFavorite,
                gradStart = gradStart,
                gradEnd = gradEnd,
                onBack = onNavigateBack,
                onToggleFavorite = viewModel::onToggleFavorite,
                onShare = { showQRDialog = true }
            )
        },
        bottomBar = { /* Ad removed for now = AdBannerView() */ },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            // ── Hero gradient header extension ────────────────────────────────
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    gradStart.copy(alpha = 0.08f),
                                    Color.Transparent
                                )
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    SmartSuggestionsRow(
                        category = uiState.category,
                        onSuggestionClick = { viewModel.onSmartSuggestion(it) }
                    )
                }
            }

            // ── Cooking mode button ───────────────────────────────────────────
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                    Surface(
                        onClick = { showCookingMode = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                        color = Color.Transparent
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    0.5.dp,
                                    gradStart.copy(alpha = 0.4f),
                                    RoundedCornerShape(14.dp)
                                )
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            gradStart.copy(alpha = 0.06f),
                                            gradEnd.copy(alpha = 0.03f)
                                        )
                                    ),
                                    RoundedCornerShape(14.dp)
                                )
                                .padding(horizontal = 20.dp, vertical = 12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("🍳", fontSize = 18.sp)
                                Text(
                                    "Cooking Mode",
                                    fontFamily = Nunito,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.weight(1f))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = gradStart.copy(alpha = 0.12f)
                                ) {
                                    Text(
                                        "Large display",
                                        fontFamily = Nunito,
                                        fontSize = 11.sp,
                                        color = gradStart,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Icon(
                                    Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                )
                            }
                        }
                    }
                }
            }

            // ── Currency offline banner ───────────────────────────────────────
            if (uiState.category == Category.CURRENCY && uiState.currencyOffline) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                        CurrencyOfflineBanner()
                    }
                }
            }

            // ── Currency loading shimmer ──────────────────────────────────────
            if (uiState.isLoadingCurrency) {
                item {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        repeat(3) { ShimmerRow() }
                    }
                }
                return@LazyColumn
            }

            // ── Converter core block ──────────────────────────────────────────
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    ConverterCore(
                        uiState = uiState,
                        onFromUnitChange = viewModel::onFromUnitChange,
                        onInputChange = viewModel::onInputChange,
                        onToUnitChange = viewModel::onToUnitChange,
                        onCopy = {
                            hapticManager.vibrateSuccess()
                            clipboardManager.setText(AnnotatedString(uiState.resultValue))
                        },
                        onSwap = {
                            hapticManager.vibrateMedium()
                            viewModel.onSwap()
                        },
                        gradStart = gradStart,
                        gradEnd = gradEnd
                    )
                }
            }

            // ── Action chips ──────────────────────────────────────────────────
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    PremiumActionRow(
                        resultValue = uiState.resultValue,
                        fromUnit = uiState.fromUnit,
                        toUnit = uiState.toUnit,
                        inputValue = uiState.inputValue,
                        onCopy = {
                            hapticManager.vibrateSuccess()
                            clipboardManager.setText(AnnotatedString(uiState.resultValue))
                            scope.launch {
                                snackbarHostState.showSnackbar("Copied! 📋")
                            }
                        },
                        onFormula = { showFormulaSheet = true },
                        onShare = {
                            if (uiState.resultValue.isNotEmpty()) showQRDialog = true
                        },
                        onCalculator = { showCalculator = true },
                        gradStart = gradStart,
                        gradEnd = gradEnd
                    )
                }
            }

            // ── Custom unit ───────────────────────────────────────────────────
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 0.dp)) {
                    TextButton(
                        onClick = { showCustomUnitDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            Icons.Outlined.Add,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "Add Custom Unit",
                            fontFamily = Nunito,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            // ── Number System card ────────────────────────────────────────────
            if (uiState.category == Category.NUMBER_SYSTEM &&
                uiState.numberSystemResults.isNotEmpty()
            ) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                        NumberSystemCard(results = uiState.numberSystemResults)
                    }
                }
            }

            // ── Advanced features ─────────────────────────────────────────────
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                    PremiumAdvancedRow(
                        showBars = uiState.showComparisonBars,
                        showTeacher = uiState.showTeacherMode,
                        showChain = uiState.showConversionChain,
                        onToggleBars = viewModel::onToggleComparisonBars,
                        onToggleTeacher = viewModel::onToggleTeacherMode,
                        onToggleChain = viewModel::onToggleConversionChain
                    )
                }
            }

            if (uiState.showComparisonBars && uiState.comparisonData.isNotEmpty()) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                        ComparisonBarsCard(data = uiState.comparisonData)
                    }
                }
            }
            if (uiState.showTeacherMode && uiState.teacherSteps.isNotEmpty()) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                        TeacherModeCard(steps = uiState.teacherSteps)
                    }
                }
            }
            if (uiState.showConversionChain) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                        ConversionChainCard(
                            chain = uiState.conversionChain,
                            allUnits = uiState.allUnits,
                            onAddStep = viewModel::onAddChainStep,
                            onClearChain = viewModel::onClearChain
                        )
                    }
                }
            }

            // ── All units ─────────────────────────────────────────────────────
            if (uiState.category != Category.NUMBER_SYSTEM &&
                uiState.category != Category.CLOTHING
            ) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                        MultiConvertSection(
                            showAll = uiState.showAllUnits,
                            multiResults = uiState.multiResults,
                            fromUnit = uiState.fromUnit,
                            onToggle = viewModel::onToggleAllUnits,
                            onUnitTap = viewModel::onMultiResultTap
                        )
                    }
                }
            }

            if (uiState.category == Category.CLOTHING) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                        ClothingSizeSection()
                    }
                }
            }

            if (uiState.category == Category.CURRENCY) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                        CurrencyInfoCard(
                            lastUpdated = uiState.currencyLastUpdated,
                            isLoading = uiState.isLoadingCurrency,
                            onRefresh = viewModel::onManualCurrencyRefresh
                        )
                    }
                }
            }

            if (uiState.didYouKnow.isNotEmpty()) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                        DidYouKnowCard(
                            fact = uiState.didYouKnow,
                            onRefresh = viewModel::onRefreshDidYouKnow
                        )
                    }
                }
            }
        }
    }

    // ── Overlays ──────────────────────────────────────────────────────────────
    if (showFormulaSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFormulaSheet = false },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            FormulaSheetContent(
                formula = uiState.formula,
                fromUnit = uiState.fromUnit,
                toUnit = uiState.toUnit,
                category = uiState.category
            )
        }
    }

    if (showRateDialog) {
        RateAppDialog(
            onRate = {
                scope.launch { rateAppManager.markAsRated(context) }
                showRateDialog = false
            },
            onRemindLater = {
                scope.launch { rateAppManager.markAsRemindLater(context) }
                showRateDialog = false
            },
            onNeverAsk = {
                scope.launch { rateAppManager.markAsRated(context) }
                showRateDialog = false
            }
        )
    }

    AnimatedVisibility(
        visible = showCookingMode,
        enter = slideInVertically { it } + fadeIn(tween(300)),
        exit = slideOutVertically { it } + fadeOut(tween(250))
    ) {
        val voiceLauncher = rememberVoiceLauncher { result ->
            result.parsedValue?.let { viewModel.onInputChange(it) }
        }
        CookingModeScreen(
            inputValue = uiState.inputValue,
            resultValue = uiState.resultValue,
            fromUnitSymbol = uiState.fromUnit?.symbol ?: "",
            toUnitSymbol = uiState.toUnit?.symbol ?: "",
            onInputChange = viewModel::onInputChange,
            onClose = { showCookingMode = false },
            onVoiceInput = { voiceLauncher() }
        )
    }

    // ✅ SHARE DIALOG — properly triggered
    if (showQRDialog && uiState.resultValue.isNotEmpty()) {
        QRShareDialog(
            content = "${uiState.inputValue} ${uiState.fromUnit?.symbol ?: ""} = " +
                    "${uiState.resultValue} ${uiState.toUnit?.symbol ?: ""}",
            onDismiss = { showQRDialog = false }
        )
    }

    if (showCalculator) {
        ModalBottomSheet(
            onDismissRequest = { showCalculator = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            ScientificCalculatorSheet(
                onResult = { value ->
                    viewModel.onInputChange(value)
                    showCalculator = false
                },
                onDismiss = { showCalculator = false }
            )
        }
    }

    if (showCustomUnitDialog) {
        CustomUnitDialog(
            category = uiState.category,
            onDismiss = { showCustomUnitDialog = false },
            onSave = { entity ->
                viewModel.saveCustomUnit(entity)
                showCustomUnitDialog = false
            }
        )
    }
}

// ── Premium Top Bar ───────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PremiumConverterTopBar(
    category: Category,
    isFavorite: Boolean,
    gradStart: Color,
    gradEnd: Color,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onShare: () -> Unit
) {
    val starScale by animateFloatAsState(
        targetValue = if (isFavorite) 1.25f else 1f,
        animationSpec = spring(dampingRatio = 0.4f, stiffness = 600f),
        label = "star"
    )

    TopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Category badge
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Brush.linearGradient(listOf(gradStart, gradEnd))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(getCategoryEmoji(category), fontSize = 18.sp)
                }
                Column {
                    Text(
                        text = category.displayName,
                        fontFamily = Outfit,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${category.unitCount}+ units",
                        fontFamily = Nunito,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        },
        actions = {
            // Favorite
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                    contentDescription = null,
                    tint = if (isFavorite) Color(0xFFFFC107)
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(22.dp)
                        .graphicsLayer { scaleX = starScale; scaleY = starScale }
                )
            }
            // Share — FIXED trigger
            IconButton(onClick = onShare) {
                Icon(
                    Icons.Outlined.Share,
                    contentDescription = "Share",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}

// ── Converter Core — From + Swap + To combined ────────────────────────────────
@Composable
private fun ConverterCore(
    uiState: ConverterUiState,
    onFromUnitChange: (UnitItem) -> Unit,
    onInputChange: (String) -> Unit,
    onToUnitChange: (UnitItem) -> Unit,
    onCopy: () -> Unit,
    onSwap: () -> Unit,
    gradStart: Color,
    gradEnd: Color
) {
    var rotationState by remember { mutableStateOf(0f) }
    val rotation by animateFloatAsState(
        targetValue = rotationState,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 350f),
        label = "swap_rot"
    )

    val voiceLauncher = rememberVoiceLauncher { result ->
        result.parsedValue?.let { onInputChange(it) }
    }

    // Outer glass card container
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle gradient stripe at top
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(Brush.horizontalGradient(listOf(gradStart, gradEnd)))
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 3.dp)
            ) {
                // ── FROM section ──────────────────────────────────────────────
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // FROM label
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "FROM",
                            fontFamily = Nunito,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = gradStart,
                            letterSpacing = 1.sp
                        )
                        // Voice button
                        Surface(
                            onClick = { voiceLauncher() },
                            shape = RoundedCornerShape(10.dp),
                            color = gradStart.copy(alpha = 0.1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Default.Mic,
                                    contentDescription = null,
                                    modifier = Modifier.size(13.dp),
                                    tint = gradStart
                                )
                                Text(
                                    "Voice",
                                    fontFamily = Nunito,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = gradStart
                                )
                            }
                        }
                    }

                    // Unit dropdown
                    PremiumUnitDropdown(
                        selectedUnit = uiState.fromUnit,
                        allUnits = uiState.allUnits,
                        onUnitChange = onFromUnitChange,
                        category = uiState.category,
                        accentColor = gradStart
                    )

                    // Input field
                    PremiumInputField(
                        value = uiState.inputValue,
                        onValueChange = onInputChange,
                        isError = uiState.isError,
                        errorMessage = uiState.errorMessage,
                        mathExpressionError = uiState.mathExpressionError,
                        accentColor = gradStart
                    )
                }

                // ── SWAP divider ──────────────────────────────────────────────
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Divider line
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(0.5.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color.Transparent,
                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    // Swap button
                    Surface(
                        onClick = {
                            rotationState += 180f
                            onSwap()
                        },
                        shape = CircleShape,
                        modifier = Modifier.size(44.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            Brush.linearGradient(listOf(gradStart, gradEnd))
                        ),
                        shadowElevation = 6.dp
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            gradStart.copy(alpha = 0.1f),
                                            gradEnd.copy(alpha = 0.05f)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.SwapVert,
                                contentDescription = "Swap",
                                tint = gradStart,
                                modifier = Modifier
                                    .size(20.dp)
                                    .rotate(rotation)
                            )
                        }
                    }
                }

                // ── TO section ────────────────────────────────────────────────
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "TO",
                        fontFamily = Nunito,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = gradEnd,
                        letterSpacing = 1.sp
                    )

                    PremiumUnitDropdown(
                        selectedUnit = uiState.toUnit,
                        allUnits = uiState.allUnits,
                        onUnitChange = onToUnitChange,
                        category = uiState.category,
                        accentColor = gradEnd
                    )

                    // Result display
                    PremiumResultDisplay(
                        resultValue = uiState.resultValue,
                        onCopy = onCopy,
                        accentColor = gradStart,
                        gradStart = gradStart,
                        gradEnd = gradEnd
                    )
                }
            }
        }
    }
}

// ── Premium Unit Dropdown ─────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PremiumUnitDropdown(
    selectedUnit: UnitItem?,
    allUnits: List<UnitItem>,
    onUnitChange: (UnitItem) -> Unit,
    category: Category,
    accentColor: Color
) {
    var expanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredUnits = remember(searchQuery, allUnits) {
        if (searchQuery.isEmpty()) allUnits
        else allUnits.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                    it.symbol.contains(searchQuery, ignoreCase = true)
        }
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = Modifier.fillMaxWidth()
    ) {
        // Custom trigger
        Surface(
            onClick = { expanded = true },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            border = BorderStroke(
                width = if (expanded) 1.5.dp else 0.5.dp,
                color = if (expanded) accentColor else MaterialTheme.colorScheme.outlineVariant
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (selectedUnit != null) {
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = accentColor.copy(alpha = 0.12f)
                        ) {
                            Text(
                                selectedUnit.symbol,
                                fontFamily = Nunito,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = accentColor,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = selectedUnit?.name ?: "Select unit",
                        fontFamily = Nunito,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = if (selectedUnit != null) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = if (expanded) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false; searchQuery = "" },
            modifier = Modifier
                .heightIn(max = 380.dp)
                .background(MaterialTheme.colorScheme.surface)
        ) {
            // Search
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text("Search units...", fontFamily = Nunito, fontSize = 13.sp)
                },
                leadingIcon = {
                    Icon(Icons.Default.Search, null, modifier = Modifier.size(18.dp), tint = accentColor)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, null, modifier = Modifier.size(16.dp))
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = accentColor)
            )

            val grouped = filteredUnits.groupBy { it.groupLabel.ifEmpty { "Other" } }
            grouped.forEach { (group, units) ->
                if (grouped.size > 1) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                group, fontSize = 11.sp,
                                color = accentColor, fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        },
                        onClick = {}, enabled = false
                    )
                }
                units.forEach { unit ->
                    val isSelected = unit == selectedUnit
                    DropdownMenuItem(
                        text = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    unit.name,
                                    fontFamily = Nunito,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) accentColor
                                    else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 14.sp
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (isSelected) accentColor.copy(alpha = 0.12f)
                                    else MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        unit.symbol,
                                        fontSize = 11.sp,
                                        fontFamily = Nunito,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isSelected) accentColor
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        },
                        onClick = { onUnitChange(unit); expanded = false; searchQuery = "" },
                        modifier = Modifier.background(
                            if (isSelected) accentColor.copy(alpha = 0.06f)
                            else Color.Transparent
                        )
                    )
                }
            }
        }
    }
}

// ── Premium Input Field ───────────────────────────────────────────────────────
@Composable
private fun PremiumInputField(
    value: String,
    onValueChange: (String) -> Unit,
    isError: Boolean,
    errorMessage: String,
    mathExpressionError: String,
    accentColor: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    "0",
                    fontFamily = Outfit,
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                )
            },
            textStyle = androidx.compose.ui.text.TextStyle(
                fontFamily = Outfit,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                color = MaterialTheme.colorScheme.onSurface
            ),
            trailingIcon = {
                if (value.isNotEmpty()) {
                    IconButton(onClick = { onValueChange("") }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.Clear, null, modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            },
            isError = isError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = accentColor,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                errorBorderColor = MaterialTheme.colorScheme.error
            ),
            shape = RoundedCornerShape(14.dp)
        )
        // Status text
        AnimatedVisibility(
            visible = isError || mathExpressionError.isNotEmpty() ||
                    value.any { it in listOf('+', '-', '*', '/') }
        ) {
            when {
                isError -> Text(
                    errorMessage,
                    fontFamily = Nunito, fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(start = 4.dp)
                )
                mathExpressionError.isNotEmpty() -> Text(
                    mathExpressionError,
                    fontFamily = Nunito, fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(start = 4.dp)
                )
                else -> Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(start = 4.dp)
                ) {
                    Text("✨", fontSize = 11.sp)
                    Text(
                        "Math expression detected",
                        fontFamily = Nunito, fontSize = 12.sp,
                        color = accentColor
                    )
                }
            }
        }
    }
}

// ── Premium Result Display ────────────────────────────────────────────────────
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PremiumResultDisplay(
    resultValue: String,
    onCopy: () -> Unit,
    accentColor: Color,
    gradStart: Color,
    gradEnd: Color
) {
    var copyFlash by remember { mutableStateOf(false) }
    val flashAlpha by animateFloatAsState(
        targetValue = if (copyFlash) 0.15f else 0f,
        animationSpec = tween(200),
        label = "flash"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = BorderStroke(0.5.dp, accentColor.copy(alpha = 0.2f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = {},
                    onLongClick = {
                        onCopy()
                        copyFlash = true
                    }
                )
        ) {
            // Copy flash overlay
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(accentColor.copy(alpha = flashAlpha), RoundedCornerShape(14.dp))
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Result value
                AnimatedContent(
                    targetState = resultValue,
                    transitionSpec = {
                        (slideInVertically { it / 2 } + fadeIn(tween(200))) togetherWith
                                (slideOutVertically { -it / 2 } + fadeOut(tween(150)))
                    },
                    label = "result_anim",
                    modifier = Modifier.weight(1f)
                ) { value ->
                    Text(
                        text = if (value.isEmpty()) "—" else value,
                        fontFamily = Outfit,
                        fontWeight = FontWeight.Bold,
                        fontSize = when {
                            value.length > 18 -> 22.sp
                            value.length > 12 -> 30.sp
                            else -> 38.sp
                        },
                        color = if (value.isEmpty())
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                        else {
                            // Gradient text using brush
                            accentColor
                        },
                        maxLines = 2
                    )
                }

                // Copy button
                if (resultValue.isNotEmpty()) {
                    Surface(
                        onClick = { onCopy(); copyFlash = true },
                        shape = RoundedCornerShape(10.dp),
                        color = accentColor.copy(alpha = 0.1f),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Outlined.ContentCopy,
                                contentDescription = "Copy",
                                modifier = Modifier.size(16.dp),
                                tint = accentColor
                            )
                        }
                    }
                }
            }

            // Long press hint
            if (resultValue.isNotEmpty()) {
                Text(
                    "Long press to copy",
                    fontFamily = Nunito,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 10.dp, bottom = 4.dp)
                )
            }
        }
    }
}

// ── Premium Action Row ────────────────────────────────────────────────────────
@Composable
private fun PremiumActionRow(
    resultValue: String,
    fromUnit: UnitItem?,
    toUnit: UnitItem?,
    inputValue: String,
    onCopy: () -> Unit,
    onFormula: () -> Unit,
    onShare: () -> Unit,
    onCalculator: () -> Unit,
    gradStart: Color,
    gradEnd: Color
) {
    data class Action(
        val icon: androidx.compose.ui.graphics.vector.ImageVector,
        val label: String,
        val onClick: () -> Unit,
        val enabled: Boolean = true,
        val isHighlighted: Boolean = false
    )

    val actions = listOf(
        Action(Icons.Outlined.ContentCopy, "Copy", onCopy, resultValue.isNotEmpty()),
        Action(Icons.Outlined.Functions, "Formula", onFormula),
        Action(Icons.Outlined.Share, "Share", onShare, resultValue.isNotEmpty(), true),
        Action(Icons.Outlined.Calculate, "Calc", onCalculator)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        actions.forEach { action ->
            Surface(
                onClick = { if (action.enabled) action.onClick() },
                shape = RoundedCornerShape(14.dp),
                color = when {
                    action.isHighlighted -> Color.Transparent
                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                },
                modifier = Modifier.weight(1f),
                enabled = action.enabled
            ) {
                Box(
                    modifier = if (action.isHighlighted) Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(listOf(gradStart, gradEnd)),
                            RoundedCornerShape(14.dp)
                        )
                    else Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            action.icon,
                            contentDescription = action.label,
                            modifier = Modifier.size(18.dp),
                            tint = when {
                                !action.enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                                action.isHighlighted -> Color.White
                                else -> MaterialTheme.colorScheme.onSurface
                            }
                        )
                        Text(
                            action.label,
                            fontFamily = Nunito,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = when {
                                !action.enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                                action.isHighlighted -> Color.White
                                else -> MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                }
            }
        }
    }
}

// ── Premium Advanced Row ──────────────────────────────────────────────────────
@Composable
private fun PremiumAdvancedRow(
    showBars: Boolean,
    showTeacher: Boolean,
    showChain: Boolean,
    onToggleBars: () -> Unit,
    onToggleTeacher: () -> Unit,
    onToggleChain: () -> Unit
) {
    data class AdvancedItem(
        val label: String, val icon: String,
        val selected: Boolean, val onClick: () -> Unit
    )

    val items = listOf(
        AdvancedItem("Bars", "📊", showBars, onToggleBars),
        AdvancedItem("Teacher", "🎓", showTeacher, onToggleTeacher),
        AdvancedItem("Chain", "🔗", showChain, onToggleChain)
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(14.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Primary)
            )
            Text(
                "Advanced Features",
                fontFamily = Outfit,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items.forEach { item ->
                Surface(
                    onClick = item.onClick,
                    shape = RoundedCornerShape(14.dp),
                    color = if (item.selected) Primary.copy(alpha = 0.12f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = if (item.selected) BorderStroke(1.dp, Primary.copy(alpha = 0.4f))
                    else null,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(item.icon, fontSize = 14.sp)
                        Text(
                            item.label,
                            fontFamily = Nunito,
                            fontWeight = if (item.selected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.sp,
                            color = if (item.selected) Primary
                            else MaterialTheme.colorScheme.onSurface
                        )
                        if (item.selected) {
                            Spacer(Modifier.weight(1f))
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(Primary)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ── Smart Suggestions ─────────────────────────────────────────────────────────
@Composable
fun SmartSuggestionsRow(
    category: Category,
    onSuggestionClick: (SmartSuggestion) -> Unit
) {
    val suggestions = remember(category) {
        SmartSuggestionsProvider.getSuggestions(category)
    }
    if (suggestions.isEmpty()) return

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "Quick conversions",
            fontFamily = Nunito,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 0.3.sp
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(suggestions) { suggestion ->
                Surface(
                    onClick = { onSuggestionClick(suggestion) },
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    border = BorderStroke(
                        0.5.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text("⚡", fontSize = 11.sp)
                        Text(
                            suggestion.label,
                            fontFamily = Nunito,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

// ── Multi Convert ─────────────────────────────────────────────────────────────
@Composable
private fun MultiConvertSection(
    showAll: Boolean,
    multiResults: List<Pair<UnitItem, String>>,
    fromUnit: UnitItem?,
    onToggle: () -> Unit,
    onUnitTap: (UnitItem) -> Unit
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().clickable { onToggle() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("🔢", fontSize = 16.sp)
                    Text("All Units", fontFamily = Outfit, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    if (showAll) {
                        Surface(shape = RoundedCornerShape(6.dp), color = Primary.copy(alpha = 0.1f)) {
                            Text("${multiResults.size}", fontFamily = Nunito, fontWeight = FontWeight.Bold,
                                fontSize = 11.sp, color = Primary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                }
                Icon(
                    imageVector = if (showAll) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(
                visible = showAll,
                enter = expandVertically(spring(dampingRatio = 0.8f)) + fadeIn(),
                exit = shrinkVertically(tween(200)) + fadeOut()
            ) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    multiResults.forEach { (unit, value) ->
                        val isCurrentFrom = unit.id == fromUnit?.id
                        val isHighlighted = unit.isSI || unit.isImperial

                        Surface(
                            onClick = { onUnitTap(unit) },
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                isCurrentFrom -> Primary.copy(alpha = 0.1f)
                                isHighlighted -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                else -> Color.Transparent
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    unit.name,
                                    fontFamily = Nunito,
                                    fontWeight = if (isHighlighted || isCurrentFrom) FontWeight.SemiBold else FontWeight.Normal,
                                    fontSize = 13.sp,
                                    color = if (isCurrentFrom) Primary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "$value ${unit.symbol}",
                                    fontFamily = Nunito, fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = if (isCurrentFrom) Primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.End
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ── Comparison Bars ───────────────────────────────────────────────────────────
@Composable
private fun ComparisonBarsCard(data: List<ComparisonBarData>) {
    ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("📊", fontSize = 16.sp)
                Text("Unit Comparison", fontFamily = Outfit, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            }
            data.forEach { item ->
                val (gradStart, gradEnd) = getCategoryGradient(item.unit.category)
                val animRatio by animateFloatAsState(
                    targetValue = item.normalizedRatio, animationSpec = tween(700), label = "bar"
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(item.unit.symbol, fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        Text(item.formattedValue, fontFamily = Nunito, fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Box(Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)) {
                        Box(Modifier.fillMaxWidth(animRatio).fillMaxHeight()
                            .clip(RoundedCornerShape(4.dp))
                            .background(Brush.horizontalGradient(listOf(gradStart, gradEnd))))
                    }
                }
            }
        }
    }
}

// ── Teacher Mode ──────────────────────────────────────────────────────────────
@Composable
private fun TeacherModeCard(steps: List<String>) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Gradient header bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF4527A0), Color(0xFF7B1FA2))
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🎓", fontSize = 14.sp)
                    }
                    Text(
                        "Step-by-Step Explanation",
                        fontFamily = Outfit,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.White
                    )
                }
            }

            // Steps
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                steps.forEachIndexed { index, step ->
                    val isLast = index == steps.size - 1

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Left timeline
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(32.dp)
                        ) {
                            if (!isLast) {
                                // Step circle
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                listOf(Color(0xFF4527A0), Color(0xFF7B1FA2))
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "${index + 1}",
                                        color = Color.White,
                                        fontFamily = Nunito,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                                // Connector line
                                if (index < steps.size - 2) {
                                    Box(
                                        modifier = Modifier
                                            .width(2.dp)
                                            .height(28.dp)
                                            .clip(RoundedCornerShape(1.dp))
                                            .background(
                                                Color(0xFF4527A0).copy(alpha = 0.2f)
                                            )
                                    )
                                }
                            } else {
                                // Final checkmark
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF2E7D32).copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("✓", fontSize = 16.sp, color = Color(0xFF2E7D32))
                                }
                            }
                        }

                        // Step text
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(bottom = if (index < steps.size - 1) 16.dp else 0.dp)
                        ) {
                            if (isLast) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xFF2E7D32).copy(alpha = 0.08f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        step,
                                        fontFamily = Nunito,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color(0xFF2E7D32),
                                        lineHeight = 20.sp,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            } else {
                                Text(
                                    step,
                                    fontFamily = Nunito,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 20.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ── Conversion Chain ──────────────────────────────────────────────────────────
@Composable
private fun ConversionChainCard(
    chain: List<ChainStep>,
    allUnits: List<UnitItem>,
    onAddStep: (UnitItem) -> Unit,
    onClearChain: () -> Unit
) {
    var showPicker by remember { mutableStateOf(false) }

    ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("🔗", fontSize = 16.sp)
                    Text("Chain Conversions", fontFamily = Outfit, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                }
                if (chain.isNotEmpty()) {
                    TextButton(onClick = onClearChain) {
                        Text("Clear", fontFamily = Nunito, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                    }
                }
            }
            if (chain.isEmpty()) {
                Surface(shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()) {
                    Text("A → B → C: chain multiple conversions.\nTap '+' to add a step.",
                        fontFamily = Nunito, fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 20.sp,
                        modifier = Modifier.padding(12.dp))
                }
            } else {
                chain.forEach { step ->
                    Surface(shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically) {
                            Text("${step.fromValue} ${step.fromUnit.symbol}", fontFamily = Nunito,
                                fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Icon(Icons.Default.ArrowForward, null, tint = Primary, modifier = Modifier.size(16.dp))
                            Text("${step.toValue} ${step.toUnit.symbol}", fontFamily = Nunito,
                                fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Primary)
                        }
                    }
                }
            }
            Button(
                onClick = { showPicker = true },
                modifier = Modifier.fillMaxWidth().height(44.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary)
            ) {
                Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Add Step", fontFamily = Nunito, fontWeight = FontWeight.Bold)
            }
            if (showPicker) {
                Column(Modifier.fillMaxWidth().heightIn(max = 180.dp).verticalScrollIfNeeded()) {
                    allUnits.take(15).forEach { unit ->
                        TextButton(onClick = { onAddStep(unit); showPicker = false },
                            modifier = Modifier.fillMaxWidth()) {
                            Text("${unit.name} (${unit.symbol})", fontFamily = Nunito, fontSize = 13.sp,
                                textAlign = TextAlign.Start, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Modifier.verticalScrollIfNeeded() = this.verticalScroll(rememberScrollState())

// ── Number System Card ────────────────────────────────────────────────────────
@Composable
private fun NumberSystemCard(results: Map<String, String>) {
    ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("🔢", fontSize = 16.sp)
                Text("All Number Systems", fontFamily = Outfit, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            }
            HorizontalDivider()
            mapOf(
                "decimal" to "Decimal (Base 10)", "binary" to "Binary (Base 2)",
                "octal" to "Octal (Base 8)", "hex_upper" to "Hex (Uppercase)",
                "hex_lower" to "Hex (Lowercase)", "base32" to "Base 32"
            ).forEach { (key, label) ->
                val value = results[key]
                if (value != null) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(label, fontFamily = Nunito, fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                        Text(value, fontFamily = Nunito, fontWeight = FontWeight.Bold,
                            fontSize = 13.sp, color = Primary)
                    }
                }
            }
        }
    }
}

// ── Clothing Size ─────────────────────────────────────────────────────────────
@Composable
private fun ClothingSizeSection() {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("👕 Shirts", "👟 Shoes", "👖 Pants")
    ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("👕 Clothing Size Converter", fontFamily = Outfit, fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp, modifier = Modifier.padding(bottom = 12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                tabs.forEachIndexed { i, tab ->
                    FilterChip(selected = selectedTab == i, onClick = { selectedTab = i },
                        label = { Text(tab, fontSize = 12.sp, fontFamily = Nunito) })
                }
            }
            Spacer(Modifier.height(12.dp))
            when (selectedTab) {
                0 -> ClothingShirtTable(); 1 -> ClothingShoeTable(); 2 -> ClothingPantsInfo()
            }
        }
    }
}

@Composable
private fun ClothingShirtTable() {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("Label", "US", "EU", "UK", "JP").forEach { header ->
                Text(header, fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 12.sp,
                    modifier = Modifier.weight(1f), textAlign = TextAlign.Center, color = Primary)
            }
        }
        HorizontalDivider()
        ClothingSizeTables.shirts.forEach { size ->
            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                listOf(size.label, size.us, size.eu, size.uk, size.jp).forEach { cell ->
                    Text(cell, fontFamily = Nunito, fontSize = 12.sp,
                        modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
private fun ClothingShoeTable() {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth()) {
            listOf("US(M)", "US(F)", "EU", "UK", "JP").forEach { header ->
                Text(header, fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 11.sp,
                    modifier = Modifier.weight(1f), textAlign = TextAlign.Center, color = Primary)
            }
        }
        HorizontalDivider()
        ClothingSizeTables.shoes.take(8).forEach { size ->
            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                listOf(size.us_men, size.us_women, size.eu, size.uk, size.jp).forEach { cell ->
                    Text(cell, fontFamily = Nunito, fontSize = 11.sp,
                        modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
private fun ClothingPantsInfo() {
    Text(
        "Pants sizes vary by region:\n• US/UK: Waist in inches (28–48)\n• EU: Waist in cm (38–64)",
        fontFamily = Nunito, fontSize = 13.sp, lineHeight = 20.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

// ── Currency Cards ────────────────────────────────────────────────────────────
@Composable
private fun CurrencyInfoCard(lastUpdated: Long?, isLoading: Boolean, onRefresh: () -> Unit) {
    ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
        Row(Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("💱 Exchange Rate Info", fontFamily = Outfit, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                if (lastUpdated != null) {
                    Text(
                        "Updated: ${SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(lastUpdated))}",
                        fontFamily = Nunito, fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (isLoading) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp, color = Primary)
            else IconButton(onClick = onRefresh) {
                Icon(Icons.Default.Refresh, null, tint = Primary, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun CurrencyOfflineBanner() {
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
        color = Color(0xFFFFF3E0)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("⚠️", fontSize = 16.sp)
            Text("Using cached rates — no internet connection", fontFamily = Nunito,
                fontSize = 13.sp, color = Color(0xFFE65100))
        }
    }
}

// ── Did You Know ──────────────────────────────────────────────────────────────
@Composable
private fun DidYouKnowCard(fact: String, onRefresh: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = BorderStroke(
            0.5.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Icon badge
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFFF57C00), Color(0xFFFF9800))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("💡", fontSize = 18.sp)
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    "Did You Know?",
                    fontFamily = Outfit,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = Color(0xFFF57C00),
                    letterSpacing = 0.3.sp
                )
                Text(
                    fact,
                    fontFamily = Nunito,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Refresh
            Surface(
                onClick = onRefresh,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// ── Formula Sheet ─────────────────────────────────────────────────────────────
@Composable
private fun FormulaSheetContent(
    formula: String,
    fromUnit: UnitItem?,
    toUnit: UnitItem?,
    category: Category
) {
    Column(Modifier.fillMaxWidth().padding(24.dp).padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("📐 Conversion Formula", fontFamily = Outfit, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        if (formula.isNotEmpty()) {
            Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer) {
                Text(formula, fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(16.dp), textAlign = TextAlign.Center)
            }
        }
        if (fromUnit != null && toUnit != null) {
            Text("Converting from ${fromUnit.name} (${fromUnit.symbol}) to ${toUnit.name} (${toUnit.symbol})",
                fontFamily = Nunito, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        val desc = when (category) {
            Category.TEMPERATURE -> "Temperature uses non-linear formulas — each scale has its own zero point."
            Category.CURRENCY -> "Rates are fetched live from open.er-api.com and cached locally."
            Category.FUEL_ECONOMY -> "L/100km is inverse — higher = worse. km/L uses 100/x formula."
            Category.NUMBER_SYSTEM -> "Same mathematical value, expressed in different bases."
            else -> "Conversion: Value × (from_unit_base) ÷ (to_unit_base)"
        }
        Text(desc, fontFamily = Nunito, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 20.sp)
    }
}

private fun graphicsLayerModifier(block: androidx.compose.ui.graphics.layer.GraphicsLayer.() -> Unit) = Modifier