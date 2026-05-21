package com.convertx.app.presentation.screens.calculators

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.convertx.app.presentation.theme.Nunito
import com.convertx.app.presentation.theme.Outfit
import com.convertx.app.presentation.theme.Primary
import kotlinx.coroutines.launch
import java.lang.Math.pow
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.*

// ── Tab Data ──────────────────────────────────────────────────────────────────
private data class CalcTab(
    val emoji: String,
    val label: String,
    val gradient: Pair<Color, Color>
)

private val calcTabs = listOf(
    CalcTab("🔬", "Scientific", Color(0xFF1A237E) to Color(0xFF3949AB)),
    CalcTab("📊", "Percent", Color(0xFF5B4FCF) to Color(0xFF7C6FE0)),
    CalcTab("💰", "Tip", Color(0xFF00897B) to Color(0xFF26A69A)),
    CalcTab("🏷️", "Discount", Color(0xFFE65100) to Color(0xFFF57C00)),
    CalcTab("⚖️", "BMI", Color(0xFF1E88E5) to Color(0xFF42A5F5)),
    CalcTab("📐", "Area", Color(0xFF6A1B9A) to Color(0xFF9C27B0)),
    CalcTab("🏦", "EMI", Color(0xFF43A047) to Color(0xFF66BB6A)),
    CalcTab("📅", "Age", Color(0xFFAD1457) to Color(0xFFE91E63)),
    CalcTab("⚡", "Speed", Color(0xFFFF6F00) to Color(0xFFFFA000)),
    CalcTab("⛽", "Fuel", Color(0xFF37474F) to Color(0xFF546E7A)),
    CalcTab("🍎", "Calorie", Color(0xFFC62828) to Color(0xFFEF5350)),
    CalcTab("💹", "Interest", Color(0xFF1B5E20) to Color(0xFF388E3C)),
    CalcTab("💼", "Salary", Color(0xFF4A148C) to Color(0xFF7B1FA2)),
    CalcTab("🛒", "Unit Price", Color(0xFF880E4F) to Color(0xFFC2185B)),
    CalcTab("📐", "Pythagoras", Color(0xFF283593) to Color(0xFF5C6BC0)),
    CalcTab("💊", "Medicine", Color(0xFF00897B) to Color(0xFF4DB6AC)),
    CalcTab("📆", "Date Diff", Color(0xFF6A1B9A) to Color(0xFFAB47BC)),
    CalcTab("📈", "CAGR", Color(0xFF2E7D32) to Color(0xFF66BB6A)),
    CalcTab("🏠", "Eligibility", Color(0xFFEF6C00) to Color(0xFFFFA726)),
    CalcTab("📱", "Screen", Color(0xFF1565C0) to Color(0xFF42A5F5)),
    CalcTab("🔋", "Battery", Color(0xFF37474F) to Color(0xFF78909C))
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorsScreen() {
    var selectedCalc by remember { mutableStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {

                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                "Smart Calculators",
                                fontFamily = Outfit,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            )
                            Text(
                                "14 powerful tools",
                                fontFamily = Nunito,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Tab Selector
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(calcTabs) { index, tab ->
                    CalcTabChip(
                        tab = tab,
                        isSelected = selectedCalc == index,
                        onClick = { selectedCalc = index }
                    )
                }
            }

            // Content
            AnimatedContent(
                targetState = selectedCalc,
                transitionSpec = {
                    slideInHorizontally(
                        animationSpec = tween(280),
                        initialOffsetX = { if (targetState > initialState) it else -it }
                    ) + fadeIn(tween(200)) togetherWith
                            slideOutHorizontally(
                                animationSpec = tween(280),
                                targetOffsetX = { if (targetState > initialState) -it else it }
                            ) + fadeOut(tween(200))
                },
                label = "calc_anim"
            ) { selected ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    when (selected) {
                        0  -> ScientificCalculator()
                        1  -> PercentageCalculator()
                        2  -> TipCalculator()
                        3  -> DiscountCalculator()
                        4  -> BMICalculator()
                        5  -> AreaShapeCalculator()
                        6  -> EMICalculator()
                        7  -> AgeCalculator()
                        8  -> SpeedDistanceTimeCalc()
                        9  -> FuelCostCalculator()
                        10 -> CalorieCalculator()
                        11 -> InterestCalculator()
                        12 -> SalaryCalculator()
                        13 -> UnitPriceCalculator()
                        14 -> PythagorasCalculator()
                        15 -> MedicineDoseCalculator()
                        16 -> DateDifferenceCalculator()
                        17 -> CAGRCalculator()
                        18 -> LoanEligibilityCalculator()
                        19 -> ScreenSizeCalculator()
                        20 -> BatteryLifeCalculator()
                    }
                }
            }
        }
    }
}

// ── Tab Chip ──────────────────────────────────────────────────────────────────
@Composable
private fun CalcTabChip(
    tab: CalcTab,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.06f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 500f),
        label = "chip_scale"
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .height(46.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale },
        color = Color.Transparent,
        border = if (!isSelected) BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant
        ) else null
    ) {
        Box(
            modifier = Modifier
                .background(
                    if (isSelected)
                        Brush.horizontalGradient(listOf(tab.gradient.first, tab.gradient.second))
                    else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                )
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(tab.emoji, fontSize = 13.sp)
                Text(
                    tab.label,
                    fontFamily = Nunito,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 12.sp,
                    color = if (isSelected) Color.White
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ── 1. SCIENTIFIC CALCULATOR ──────────────────────────────────────────────────
@Composable
private fun ScientificCalculator() {
    var expression by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    var history by remember { mutableStateOf(listOf<Pair<String, String>>()) }
    var isDeg by remember { mutableStateOf(true) }
    var showHistory by remember { mutableStateOf(false) }
    val clipboardManager = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun evaluate(expr: String): String {
        return try {
            var e = expr
                .replace("×", "*").replace("÷", "/")
                .replace("π", Math.PI.toString())
                .replace("%", "/100")

            e = e.replace(Regex("sin\\(([^)]+)\\)")) { mr ->
                val v = mr.groupValues[1].toDouble()
                kotlin.math.sin(if (isDeg) Math.toRadians(v) else v).toString()
            }.replace(Regex("cos\\(([^)]+)\\)")) { mr ->
                val v = mr.groupValues[1].toDouble()
                kotlin.math.cos(if (isDeg) Math.toRadians(v) else v).toString()
            }.replace(Regex("tan\\(([^)]+)\\)")) { mr ->
                val v = mr.groupValues[1].toDouble()
                kotlin.math.tan(if (isDeg) Math.toRadians(v) else v).toString()
            }.replace(Regex("asin\\(([^)]+)\\)")) { mr ->
                val v = kotlin.math.asin(mr.groupValues[1].toDouble())
                (if (isDeg) Math.toDegrees(v) else v).toString()
            }.replace(Regex("acos\\(([^)]+)\\)")) { mr ->
                val v = kotlin.math.acos(mr.groupValues[1].toDouble())
                (if (isDeg) Math.toDegrees(v) else v).toString()
            }.replace(Regex("atan\\(([^)]+)\\)")) { mr ->
                val v = kotlin.math.atan(mr.groupValues[1].toDouble())
                (if (isDeg) Math.toDegrees(v) else v).toString()
            }.replace(Regex("log\\(([^)]+)\\)")) { mr ->
                kotlin.math.log10(mr.groupValues[1].toDouble()).toString()
            }.replace(Regex("ln\\(([^)]+)\\)")) { mr ->
                kotlin.math.ln(mr.groupValues[1].toDouble()).toString()
            }.replace(Regex("√\\(([^)]+)\\)")) { mr ->
                kotlin.math.sqrt(mr.groupValues[1].toDouble()).toString()
            }.replace(Regex("∛\\(([^)]+)\\)")) { mr ->
                mr.groupValues[1].toDouble().pow(1.0 / 3.0).toString()
            }.replace(Regex("([\\d.]+)!")) { mr ->
                var n = mr.groupValues[1].toInt(); var f = 1L
                for (i in 2..n) f *= i; f.toString()
            }.replace(Regex("([\\d.]+)\\^([\\d.]+)")) { mr ->
                mr.groupValues[1].toDouble().pow(mr.groupValues[2].toDouble()).toString()
            }

            val res = evalSimple(e)
            if (res == res.toLong().toDouble()) res.toLong().toString()
            else "%.10f".format(res).trimEnd('0').trimEnd('.')
        } catch (ex: Exception) { "Error" }
    }

    // Fixed layout — display always visible
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Gradient header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(calcTabs[0].gradient.first, calcTabs[0].gradient.second)
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Column {
                    Text(
                        "🔬 Scientific Calculator",
                        fontFamily = Outfit,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Color.White
                    )

                    Spacer(Modifier.height(12.dp))

                    // DEG/RAD + History controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("DEG" to true, "RAD" to false).forEach { (label, isD) ->
                                Surface(
                                    onClick = { isDeg = isD },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isDeg == isD)
                                        Color.White else Color.White.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        label,
                                        fontFamily = Nunito,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = if (isDeg == isD)
                                            calcTabs[0].gradient.first else Color.White,
                                        modifier = Modifier.padding(
                                            horizontal = 10.dp, vertical = 6.dp
                                        )
                                    )
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(
                                onClick = { showHistory = !showHistory },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Default.History,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            if (result.isNotEmpty() && !isError) {
                                IconButton(
                                    onClick = {
                                        clipboardManager.setText(
                                            androidx.compose.ui.text.AnnotatedString(result)
                                        )
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Copied!")
                                        }
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        Icons.Default.ContentCopy,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // DISPLAY — always visible in header
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.Black.copy(alpha = 0.25f))
                            .padding(16.dp)
                    ) {
                        // Expression
                        Text(
                            text = expression.ifEmpty { "0" },
                            fontFamily = Nunito,
                            fontSize = when {
                                expression.length > 25 -> 13.sp
                                expression.length > 15 -> 16.sp
                                else -> 18.sp
                            },
                            color = Color.White.copy(alpha = 0.75f),
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        // Result
                        AnimatedContent(
                            targetState = result,
                            transitionSpec = {
                                slideInVertically { it } + fadeIn() togetherWith
                                        slideOutVertically { -it } + fadeOut()
                            },
                            label = "sci_res"
                        ) { res ->
                            Text(
                                text = if (res.isEmpty()) "" else "= $res",
                                fontFamily = Outfit,
                                fontWeight = FontWeight.Bold,
                                fontSize = when {
                                    res.length > 18 -> 20.sp
                                    res.length > 12 -> 26.sp
                                    else -> 34.sp
                                },
                                color = if (isError)
                                    Color(0xFFFF5252) else Color.White,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth(),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // BUTTONS — scrollable content below
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // History panel
                AnimatedVisibility(visible = showHistory && history.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "History",
                                fontFamily = Outfit,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                            TextButton(
                                onClick = { history = emptyList() },
                                contentPadding = PaddingValues(4.dp)
                            ) {
                                Text(
                                    "Clear",
                                    fontFamily = Nunito,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                        history.takeLast(5).reversed().forEach { (expr, res) ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable { expression = res },
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    expr,
                                    fontFamily = Nunito,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "= $res",
                                    fontFamily = Nunito,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Primary
                                )
                            }
                        }
                    }
                }

                // Scientific function rows
                val sciRows = listOf(
                    listOf("sin(", "cos(", "tan(", "log(", "ln("),
                    listOf("asin(", "acos(", "atan(", "√(", "∛("),
                    listOf("x²", "xⁿ", "!", "π", "e"),
                    listOf("(", ")", "%", "EE", "±")
                )

                sciRows.forEach { row ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        row.forEach { btn ->
                            Surface(
                                onClick = {
                                    when (btn) {
                                        "x²" -> expression += "^2"
                                        "xⁿ" -> expression += "^"
                                        "EE" -> expression += "e"
                                        "±"  -> expression = if (expression.startsWith("-"))
                                            expression.drop(1) else "-$expression"
                                        else -> expression += btn
                                    }
                                    val preview = evaluate(expression)
                                    if (preview != "Error") { result = preview; isError = false }
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                modifier = Modifier.weight(1f).height(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        btn,
                                        fontFamily = Nunito,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Main number pad
                val mainRows = listOf(
                    listOf("AC", "⌫", ".", "÷"),
                    listOf("7", "8", "9", "×"),
                    listOf("4", "5", "6", "−"),
                    listOf("1", "2", "3", "+"),
                    listOf("0", "00", "ANS", "=")
                )

                mainRows.forEach { row ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        row.forEach { btn ->
                            val isOperator = btn in listOf("÷", "×", "−", "+")
                            val isEquals = btn == "="
                            val isAction = btn in listOf("AC", "⌫", "ANS")

                            Surface(
                                onClick = {
                                    when (btn) {
                                        "AC"  -> { expression = ""; result = ""; isError = false }
                                        "⌫"   -> { expression = expression.dropLast(1)
                                            val p = evaluate(expression)
                                            if (p != "Error") { result = p; isError = false }
                                        }
                                        "ANS" -> if (result.isNotEmpty() && !isError)
                                            expression += result
                                        "="   -> {
                                            val res = evaluate(expression)
                                            isError = res == "Error"
                                            if (!isError) {
                                                history = history + (expression to res)
                                                result = res
                                            } else result = "Error"
                                        }
                                        "÷"   -> expression += "/"
                                        "×"   -> expression += "*"
                                        "−"   -> expression += "-"
                                        else  -> {
                                            expression += btn
                                            val p = evaluate(expression)
                                            if (p != "Error") { result = p; isError = false }
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = when {
                                    isEquals   -> Primary
                                    isOperator -> MaterialTheme.colorScheme.primaryContainer
                                    isAction   -> MaterialTheme.colorScheme.secondaryContainer
                                    else       -> MaterialTheme.colorScheme.surfaceVariant
                                },
                                modifier = Modifier.weight(1f).height(58.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        btn,
                                        fontFamily = Outfit,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = if (isEquals) 22.sp else 18.sp,
                                        color = when {
                                            isEquals   -> Color.White
                                            isOperator -> MaterialTheme.colorScheme.onPrimaryContainer
                                            isAction   -> MaterialTheme.colorScheme.onSecondaryContainer
                                            else       -> MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Use result
                if (result.isNotEmpty() && !isError) {
                    Button(
                        onClick = { expression = result },
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Text(
                            "Use result: $result",
                            fontFamily = Nunito,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }
    }
}

// ── 2. PERCENTAGE CALCULATOR ─────────────────────────────────────────────────
@Composable
private fun PercentageCalculator() {
    var value by remember { mutableStateOf("") }
    var percentage by remember { mutableStateOf("") }
    val v = value.toDoubleOrNull()
    val p = percentage.toDoubleOrNull()

    CalcCard(title = "📊 Percentage Calculator", gradient = calcTabs[1].gradient) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CalcInputField("Value", value, { value = it }, "e.g. 1500", Modifier.weight(1f))
            CalcInputField("Percentage (%)", percentage, { percentage = it }, "e.g. 18", Modifier.weight(1f))
        }

        // Quick % buttons
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(5, 10, 15, 18, 20, 25, 50).forEach { pct ->
                Surface(
                    onClick = { percentage = pct.toString() },
                    shape = RoundedCornerShape(8.dp),
                    color = if (percentage == pct.toString()) Primary
                    else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        "$pct%", fontFamily = Nunito, fontWeight = FontWeight.Bold,
                        fontSize = 11.sp, textAlign = TextAlign.Center,
                        color = if (percentage == pct.toString()) Color.White
                        else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }

        if (v != null && p != null) {
            HorizontalDivider()

            ResultGrid {
                ResultItem("$p% of $v", formatNum(v * p / 100), "🔢")
                ResultItem("$v + $p% (increase)", formatNum(v + v * p / 100), "⬆️", true)
                ResultItem("$v − $p% (decrease)", formatNum(v - v * p / 100), "⬇️", true)
                ResultItem("$v is what % of ${formatNum(v / (p / 100))}?", "$p%", "❓")
                ResultItem("What is ${formatNum(v / (p / 100))} + $p%?", formatNum(v / (p/100) + v), "💡")
            }

            // GST Breakdown
            SectionCard(title = "🧾 GST / Tax Breakdown", color = Color(0xFF1B5E20)) {
                val base = v / (1 + p / 100)
                val tax = v - base
                CalcResultRow("Original (pre-tax)", "₹${formatNum(base)}")
                CalcResultRow("Tax amount ($p%)", "₹${formatNum(tax)}", color = Color(0xFFFF7043))
                CalcResultRow("Total (with tax)", "₹${formatNum(v)}", bold = true)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                CalcResultRow("Effective rate on base", "${"%.2f".format(tax / base * 100)}%")
            }

            // Reverse percentage
            SectionCard(title = "🔄 Reverse Percentage", color = Color(0xFF4A148C)) {
                Text(
                    "If $p% of X = $v, then X = ?",
                    fontFamily = Nunito, fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                CalcResultRow("X =", formatNum(v / p * 100), bold = true, large = true, color = Primary)
            }
        }
    }
}

// ── 3. TIP CALCULATOR ─────────────────────────────────────────────────────────
@Composable
private fun TipCalculator() {
    var billAmount by remember { mutableStateOf("") }
    var tipPercent by remember { mutableStateOf(18f) }
    var people by remember { mutableStateOf("1") }
    var roundUp by remember { mutableStateOf(false) }
    var currency by remember { mutableStateOf("₹") }

    val bill = billAmount.toDoubleOrNull() ?: 0.0
    val persons = people.toIntOrNull()?.coerceAtLeast(1) ?: 1
    val tipAmount = bill * tipPercent / 100
    val totalAmount = if (roundUp) ceil(bill + tipAmount) else bill + tipAmount
    val perPerson = totalAmount / persons

    CalcCard(title = "💰 Tip Calculator", gradient = calcTabs[2].gradient) {
        // Currency selector
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Currency:", fontFamily = Nunito, fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            listOf("₹", "$", "€", "£").forEach { sym ->
                Surface(
                    onClick = { currency = sym },
                    shape = RoundedCornerShape(8.dp),
                    color = if (currency == sym) Primary else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        sym, fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                        color = if (currency == sym) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        CalcInputField("Bill Amount ($currency)", billAmount, { billAmount = it }, "e.g. 1,250")

        // Tip slider with emoji feedback
        Column {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Tip: ${tipPercent.toInt()}%", fontFamily = Nunito,
                    fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(
                    when {
                        tipPercent == 0f -> "😐 No tip"
                        tipPercent < 10 -> "🙁 Low"
                        tipPercent < 15 -> "🙂 Okay"
                        tipPercent < 20 -> "😊 Good"
                        tipPercent < 25 -> "😄 Great!"
                        else -> "🤩 Amazing!"
                    },
                    fontFamily = Nunito, fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Slider(
                value = tipPercent, onValueChange = { tipPercent = it },
                valueRange = 0f..30f, steps = 29,
                colors = SliderDefaults.colors(thumbColor = Primary, activeTrackColor = Primary)
            )
        }

        // Quick tip
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf(0, 10, 15, 18, 20, 25).forEach { pct ->
                Surface(
                    onClick = { tipPercent = pct.toFloat() },
                    shape = RoundedCornerShape(8.dp),
                    color = if (tipPercent.toInt() == pct) Primary
                    else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        "$pct%", fontFamily = Nunito, fontWeight = FontWeight.Bold,
                        fontSize = 11.sp, textAlign = TextAlign.Center,
                        color = if (tipPercent.toInt() == pct) Color.White
                        else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically) {
            CalcInputField("Split between (people)", people, { people = it }, "1",
                modifier = Modifier.weight(1f))
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Round up?", fontFamily = Nunito, fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Switch(checked = roundUp, onCheckedChange = { roundUp = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Primary))
            }
        }

        if (bill > 0) {
            HorizontalDivider()
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CalcResultRow("Bill", "$currency${formatNum(bill)}")
                    CalcResultRow("Tip (${tipPercent.toInt()}%)", "$currency${formatNum(tipAmount)}",
                        color = Color(0xFF4CAF50))
                    HorizontalDivider()
                    CalcResultRow("Total", "$currency${formatNum(totalAmount)}", bold = true, large = true)
                    if (persons > 1) {
                        Surface(shape = RoundedCornerShape(12.dp), color = Primary.copy(alpha = 0.1f)) {
                            CalcResultRow(
                                "Each person pays (÷$persons)",
                                "$currency${formatNum(perPerson)}",
                                bold = true, color = Primary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Show split breakdown
            if (persons > 1 && bill > 0) {
                SectionCard(title = "👥 Split Breakdown", color = Color(0xFF00897B)) {
                    (1..minOf(persons, 6)).forEach { i ->
                        CalcResultRow("Person $i pays", "$currency${formatNum(perPerson)}")
                    }
                    if (persons > 6) {
                        Text("... and ${persons - 6} more people",
                            fontFamily = Nunito, fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

// ── 4. DISCOUNT CALCULATOR ────────────────────────────────────────────────────
@Composable
private fun DiscountCalculator() {
    var originalPrice by remember { mutableStateOf("") }
    var discountPercent by remember { mutableStateOf("") }
    var salePrice by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("1") }

    val orig = originalPrice.toDoubleOrNull()
    val disc = discountPercent.toDoubleOrNull()
    val sale = salePrice.toDoubleOrNull()
    val qty = quantity.toIntOrNull() ?: 1

    CalcCard(title = "🏷️ Discount Calculator", gradient = calcTabs[3].gradient) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CalcInputField("Original Price (₹)", originalPrice, { originalPrice = it },
                "e.g. 2,999", Modifier.weight(1f))
            CalcInputField("Quantity", quantity, { quantity = it }, "1", Modifier.weight(0.5f))
        }

        // Mode 1
        Surface(shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
            modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("🏷️ Know the discount %", fontFamily = Nunito,
                    fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                CalcInputField("Discount (%)", discountPercent, { discountPercent = it }, "e.g. 30")
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf(5, 10, 20, 25, 30, 40, 50, 70).forEach { pct ->
                        Surface(
                            onClick = { discountPercent = pct.toString() },
                            shape = RoundedCornerShape(8.dp),
                            color = if (discountPercent == pct.toString()) Primary
                            else MaterialTheme.colorScheme.surface,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("$pct%", fontFamily = Nunito, fontWeight = FontWeight.Bold,
                                fontSize = 10.sp, textAlign = TextAlign.Center,
                                color = if (discountPercent == pct.toString()) Color.White
                                else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(vertical = 7.dp))
                        }
                    }
                }
                if (orig != null && disc != null) {
                    val save = orig * disc / 100
                    val finalP = orig - save
                    val totalSave = save * qty
                    val totalFinal = finalP * qty

                    Surface(shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF4CAF50).copy(alpha = 0.1f),
                        modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            CalcResultRow("You Save", "₹${formatNum(save)}", color = Color(0xFF4CAF50), bold = true)
                            CalcResultRow("Final Price (1 item)", "₹${formatNum(finalP)}", bold = true, large = true, color = Primary)
                            if (qty > 1) {
                                HorizontalDivider()
                                CalcResultRow("Total for $qty items", "₹${formatNum(totalFinal)}", bold = true)
                                CalcResultRow("Total savings", "₹${formatNum(totalSave)}", color = Color(0xFF4CAF50))
                            }
                            // Animated bar
                            val animRatio by animateFloatAsState(
                                targetValue = (disc / 100).toFloat().coerceIn(0f, 1f),
                                animationSpec = tween(600), label = "disc_bar"
                            )
                            Box(Modifier.fillMaxWidth().height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)) {
                                Box(Modifier.fillMaxWidth(animRatio).fillMaxHeight()
                                    .clip(RoundedCornerShape(4.dp)).background(Color(0xFF4CAF50)))
                            }
                            Text("${disc.toInt()}% off • ${(100 - disc).toInt()}% of original",
                                fontFamily = Nunito, fontSize = 11.sp, color = Color(0xFF4CAF50))
                        }
                    }
                }
            }
        }

        // Mode 2
        Surface(shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
            modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("🏷️ Know the sale price", fontFamily = Nunito,
                    fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                CalcInputField("Sale Price (₹)", salePrice, { salePrice = it }, "e.g. 1,999")
                if (orig != null && sale != null && orig > 0 && sale < orig) {
                    val discAmt = orig - sale
                    val discPct = discAmt / orig * 100
                    Surface(shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFF5722).copy(alpha = 0.1f),
                        modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            CalcResultRow("Discount %", "${formatNum(discPct)}%",
                                color = Color(0xFFFF5722), bold = true, large = true)
                            CalcResultRow("You Saved", "₹${formatNum(discAmt)}", color = Color(0xFF4CAF50))
                            if (qty > 1) CalcResultRow("Total saved ($qty items)",
                                "₹${formatNum(discAmt * qty)}", color = Color(0xFF4CAF50))
                        }
                    }
                }
            }
        }
    }
}

// ── 5. BMI CALCULATOR ─────────────────────────────────────────────────────────
@Composable
private fun BMICalculator() {
    var weight by remember { mutableStateOf("") }
    var heightCm by remember { mutableStateOf("") }
    var heightFt by remember { mutableStateOf("") }
    var heightIn by remember { mutableStateOf("") }
    var isMetric by remember { mutableStateOf(true) }

    val bmi = remember(weight, heightCm, heightFt, heightIn, isMetric) {
        val w = weight.toDoubleOrNull() ?: return@remember null
        if (isMetric) {
            val h = heightCm.toDoubleOrNull() ?: return@remember null
            if (h <= 0) return@remember null
            w / ((h / 100) * (h / 100))
        } else {
            val ft = heightFt.toDoubleOrNull() ?: 0.0
            val inch = heightIn.toDoubleOrNull() ?: 0.0
            val ti = ft * 12 + inch
            if (ti <= 0) return@remember null
            703 * w / (ti * ti)
        }
    }

    data class Cat(val label: String, val color: Color, val emoji: String, val advice: String)
    val cat = bmi?.let {
        when {
            it < 16   -> Cat("Severely Underweight", Color(0xFF1565C0), "🚨", "Please consult a doctor immediately.")
            it < 18.5 -> Cat("Underweight", Color(0xFF2196F3), "🥗", "Consider increasing caloric intake.")
            it < 25   -> Cat("Normal Weight ✓", Color(0xFF4CAF50), "✅", "Great! Maintain your healthy lifestyle.")
            it < 30   -> Cat("Overweight", Color(0xFFFF9800), "⚠️", "Consider more physical activity.")
            it < 35   -> Cat("Obese Class I", Color(0xFFFF5722), "🔴", "Consult a healthcare provider.")
            else      -> Cat("Obese Class II+", Color(0xFFB71C1C), "🚨", "Please seek medical advice.")
        }
    }

    CalcCard(title = "⚖️ BMI Calculator", gradient = calcTabs[4].gradient) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Metric (kg/cm)" to true, "Imperial (lb/in)" to false).forEach { (label, isM) ->
                Surface(onClick = { isMetric = isM }, shape = RoundedCornerShape(12.dp),
                    color = if (isMetric == isM) Primary else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.weight(1f)) {
                    Text(label, fontFamily = Nunito, fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp, textAlign = TextAlign.Center,
                        color = if (isMetric == isM) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(vertical = 10.dp))
                }
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CalcInputField(if (isMetric) "Weight (kg)" else "Weight (lbs)",
                weight, { weight = it }, if (isMetric) "70" else "154", Modifier.weight(1f))
            if (isMetric) {
                CalcInputField("Height (cm)", heightCm, { heightCm = it }, "175", Modifier.weight(1f))
            } else {
                CalcInputField("Ft", heightFt, { heightFt = it }, "5", Modifier.weight(0.5f))
                CalcInputField("In", heightIn, { heightIn = it }, "9", Modifier.weight(0.5f))
            }
        }

        if (bmi != null && cat != null) {
            Surface(shape = RoundedCornerShape(24.dp), color = cat.color.copy(alpha = 0.1f),
                modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(cat.emoji, fontSize = 48.sp)
                    Text("${"%.1f".format(bmi)}", fontFamily = Outfit, fontWeight = FontWeight.Bold,
                        fontSize = 56.sp, color = cat.color)
                    Text(cat.label, fontFamily = Outfit, fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp, color = cat.color)
                    Text(cat.advice, fontFamily = Nunito, fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                }
            }

            if (isMetric) {
                val h = heightCm.toDoubleOrNull() ?: 0.0
                if (h > 0) {
                    val hm = h / 100
                    val minW = 18.5 * hm * hm; val maxW = 24.9 * hm * hm
                    SectionCard("🎯 Healthy Weight Range", Color(0xFF4CAF50)) {
                        CalcResultRow("Minimum", "${formatNum(minW)} kg")
                        CalcResultRow("Maximum", "${formatNum(maxW)} kg")
                        val w = weight.toDoubleOrNull() ?: 0.0
                        if (bmi < 18.5) CalcResultRow("Need to gain",
                            "+${formatNum(minW - w)} kg", color = Color(0xFF2196F3))
                        else if (bmi >= 25) CalcResultRow("Target loss",
                            "-${formatNum(w - maxW)} kg", color = Color(0xFFFF5722))
                        else Text("✅ You're in the healthy range!", fontFamily = Nunito,
                            fontSize = 13.sp, color = Color(0xFF4CAF50))
                    }
                }
            }

            // BMI Scale
            HorizontalDivider()
            Text("BMI Scale", fontFamily = Outfit, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            listOf(
                Triple("< 18.5", "Underweight", Color(0xFF2196F3)),
                Triple("18.5 – 24.9", "Normal ✓", Color(0xFF4CAF50)),
                Triple("25.0 – 29.9", "Overweight", Color(0xFFFF9800)),
                Triple("30.0 – 34.9", "Obese I", Color(0xFFFF5722)),
                Triple("≥ 35.0", "Obese II+", Color(0xFFB71C1C))
            ).forEach { (range, label, color) ->
                val inRange = bmi.let {
                    when (range) {
                        "< 18.5" -> it < 18.5; "18.5 – 24.9" -> it in 18.5..24.9
                        "25.0 – 29.9" -> it in 25.0..29.9; "30.0 – 34.9" -> it in 30.0..34.9
                        else -> it >= 35
                    }
                }
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                        .background(if (inRange) color.copy(alpha = 0.12f) else Color.Transparent)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(range, fontFamily = Nunito, fontSize = 12.sp, color = color)
                    Text(label, fontFamily = Nunito, fontSize = 12.sp,
                        fontWeight = if (inRange) FontWeight.Bold else FontWeight.Normal, color = color)
                    if (inRange) Text("◀ You", fontFamily = Nunito, fontSize = 11.sp, color = color)
                }
            }
        }
    }
}

// ── 6. AREA CALCULATOR ────────────────────────────────────────────────────────
@Composable
private fun AreaShapeCalculator() {
    var selectedShape by remember { mutableStateOf(0) }
    var a by remember { mutableStateOf("") }
    var b by remember { mutableStateOf("") }
    var c by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("m") }

    data class Shape(val emoji: String, val name: String, val inputs: List<Pair<String, String>>)
    val shapes = listOf(
        Shape("⬛", "Rectangle", listOf("Length" to "10", "Width" to "5")),
        Shape("🔵", "Circle", listOf("Radius" to "7")),
        Shape("🔺", "Triangle", listOf("Base" to "8", "Height" to "6")),
        Shape("💎", "Rhombus", listOf("Diagonal1" to "10", "Diagonal2" to "6")),
        Shape("⬡", "Hexagon", listOf("Side" to "5")),
        Shape("🏠", "Trapezoid", listOf("SideA" to "10", "SideB" to "6", "Height" to "4")),
        Shape("🔷", "Ellipse", listOf("Semi-a" to "8", "Semi-b" to "5")),
        Shape("📐", "Right △", listOf("Base" to "3", "Height" to "4"))
    )

    data class Res(val area: Double, val perimeter: Double? = null, val extra: List<Pair<String, String>> = emptyList())
    val result = remember(selectedShape, a, b, c) {
        val av = a.toDoubleOrNull() ?: return@remember null
        val bv = b.toDoubleOrNull() ?: 0.0
        val cv = c.toDoubleOrNull() ?: 0.0
        when (selectedShape) {
            0 -> Res(av * bv, 2 * (av + bv), listOf("Diagonal" to formatNum(sqrt(av*av + bv*bv))))
            1 -> Res(Math.PI * av * av, 2 * Math.PI * av,
                listOf("Diameter" to formatNum(2 * av), "Circumference" to formatNum(2 * Math.PI * av)))
            2 -> Res(0.5 * av * bv, null, listOf("Hypotenuse (approx)" to formatNum(sqrt(av*av + bv*bv))))
            3 -> Res(0.5 * av * bv)
            4 -> Res((3 * sqrt(3.0) / 2) * av * av, 6 * av)
            5 -> Res(0.5 * (av + bv) * cv)
            6 -> Res(Math.PI * av * bv, null, listOf("Perimeter (approx)" to formatNum(2 * Math.PI * sqrt((av*av + bv*bv) / 2))))
            7 -> {
                val hyp = sqrt(av*av + bv*bv)
                Res(0.5 * av * bv, av + bv + hyp, listOf("Hypotenuse" to formatNum(hyp)))
            }
            else -> null
        }
    }

    CalcCard(title = "📐 Area & Geometry Calculator", gradient = calcTabs[5].gradient) {
        // Unit selector
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Unit:", fontFamily = Nunito, fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            listOf("cm", "m", "km", "ft", "in").forEach { u ->
                Surface(onClick = { unit = u }, shape = RoundedCornerShape(8.dp),
                    color = if (unit == u) Primary else MaterialTheme.colorScheme.surfaceVariant) {
                    Text(u, fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 11.sp,
                        color = if (unit == u) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp))
                }
            }
        }

        // Shape selector
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(shapes) { i, shape ->
                Surface(
                    onClick = { selectedShape = i; a = ""; b = ""; c = "" },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selectedShape == i) Primary else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.height(54.dp)
                ) {
                    Column(Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(shape.emoji, fontSize = 18.sp)
                        Text(shape.name, fontFamily = Nunito, fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selectedShape == i) Color.White else MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }

        // Inputs
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            shapes[selectedShape].inputs.forEachIndexed { i, (label, ph) ->
                val v = when(i) { 0 -> a; 1 -> b; else -> c }
                val set: (String) -> Unit = when(i) { 0 -> { v -> a = v }; 1 -> { v -> b = v }; else -> { v -> c = v } }
                CalcInputField("$label ($unit)", v, set, ph, Modifier.weight(1f))
            }
        }

        if (result != null) {
            Surface(shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(shapes[selectedShape].emoji, fontSize = 36.sp)
                    Text("${formatNum(result.area)} $unit²",
                        fontFamily = Outfit, fontWeight = FontWeight.Bold, fontSize = 28.sp,
                        color = Primary, textAlign = TextAlign.Center)
                    Text("Area", fontFamily = Nunito, fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (result.perimeter != null) {
                        HorizontalDivider()
                        CalcResultRow("Perimeter / Circumference", "${formatNum(result.perimeter)} $unit")
                    }
                    result.extra.forEach { (k, v) -> CalcResultRow(k, "$v $unit") }
                }
            }
        }
    }
}

// ── 7. EMI CALCULATOR ─────────────────────────────────────────────────────────
@Composable
private fun EMICalculator() {
    var principal by remember { mutableStateOf("") }
    var rate by remember { mutableStateOf("") }
    var tenure by remember { mutableStateOf("") }
    var isMonths by remember { mutableStateOf(false) }
    var loanType by remember { mutableStateOf("Home") }

    data class EMI(val emi: Double, val total: Double, val interest: Double, val months: Int)
    val res = remember(principal, rate, tenure, isMonths) {
        val p = principal.toDoubleOrNull() ?: return@remember null
        val r = rate.toDoubleOrNull() ?: return@remember null
        val t = tenure.toDoubleOrNull() ?: return@remember null
        if (p <= 0 || r <= 0 || t <= 0) return@remember null
        val m = if (isMonths) t.toInt() else (t * 12).toInt()
        val mr = r / 12 / 100
        val emi = if (mr == 0.0) p / m else p * mr * (1+mr).pow(m) / ((1+mr).pow(m) - 1)
        val total = emi * m
        EMI(emi, total, total - p, m)
    }

    // Preset rates
    val presets = mapOf(
        "Home" to "8.5", "Car" to "9.0", "Personal" to "13.5",
        "Education" to "7.5", "Gold" to "10.0"
    )

    CalcCard(title = "🏦 EMI / Loan Calculator", gradient = calcTabs[6].gradient) {
        // Loan type
        Text("Loan Type (fills rate):", fontFamily = Nunito, fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            itemsIndexed(presets.keys.toList()) { _, type ->
                Surface(onClick = { loanType = type; rate = presets[type] ?: "" },
                    shape = RoundedCornerShape(10.dp),
                    color = if (loanType == type) Primary else MaterialTheme.colorScheme.surfaceVariant) {
                    Text(type, fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 12.sp,
                        color = if (loanType == type) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                }
            }
        }

        CalcInputField("Loan Amount (₹)", principal, { principal = it }, "e.g. 5,00,000")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CalcInputField("Rate (%/yr)", rate, { rate = it }, "e.g. 8.5", Modifier.weight(1f))
            CalcInputField(if (isMonths) "Months" else "Years", tenure, { tenure = it },
                if (isMonths) "60" else "5", Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Years" to false, "Months" to true).forEach { (label, isM) ->
                Surface(onClick = { isMonths = isM }, shape = RoundedCornerShape(10.dp),
                    color = if (isMonths == isM) Primary else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.weight(1f)) {
                    Text(label, fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        color = if (isMonths == isM) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(vertical = 10.dp))
                }
            }
        }

        if (res != null) {
            // Big EMI
            Surface(shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Monthly EMI", fontFamily = Nunito, fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("₹${formatNum(res.emi)}", fontFamily = Outfit,
                        fontWeight = FontWeight.Bold, fontSize = 44.sp, color = Primary)
                    Text("for ${res.months} months", fontFamily = Nunito, fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Breakdown
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CalcResultRow("Principal", "₹${formatNum(principal.toDoubleOrNull() ?: 0.0)}")
                CalcResultRow("Total Interest", "₹${formatNum(res.interest)}", color = Color(0xFFFF5722))
                HorizontalDivider()
                CalcResultRow("Total Payable", "₹${formatNum(res.total)}", bold = true, large = true)
            }

            // Bar breakdown
            val pr = (principal.toDoubleOrNull() ?: 0.0) / res.total
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Loan Breakdown", fontFamily = Nunito, fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Box(Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFFFF5722))) {
                    val anim by animateFloatAsState(targetValue = pr.toFloat(),
                        animationSpec = tween(800), label = "emi_bar")
                    Box(Modifier.fillMaxWidth(anim).fillMaxHeight()
                        .clip(RoundedCornerShape(6.dp)).background(Primary))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    LegendDot(Primary, "Principal ${(pr * 100).toInt()}%")
                    LegendDot(Color(0xFFFF5722), "Interest ${((1-pr) * 100).toInt()}%")
                }
            }

            // Prepayment tip
            Surface(shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("💡 Smart Tips", fontFamily = Outfit, fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp)
                    Text("• Pay 1 extra EMI/year → save ~${res.months / 12} months",
                        fontFamily = Nunito, fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("• Even ₹500/month extra can save lakhs in interest!",
                        fontFamily = Nunito, fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("• Compare rates: even 0.5% less = ₹${formatNum(res.interest * 0.05)} savings",
                        fontFamily = Nunito, fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

// ── 8. AGE CALCULATOR ─────────────────────────────────────────────────────────
@Composable
private fun AgeCalculator() {
    var birthDay by remember { mutableStateOf("") }
    var birthMonth by remember { mutableStateOf("") }
    var birthYear by remember { mutableStateOf("") }
    var toDay by remember { mutableStateOf("") }
    var toMonth by remember { mutableStateOf("") }
    var toYear by remember { mutableStateOf("") }

    val today = Calendar.getInstance()
    if (toDay.isEmpty()) toDay = today.get(Calendar.DAY_OF_MONTH).toString()
    if (toMonth.isEmpty()) toMonth = (today.get(Calendar.MONTH) + 1).toString()
    if (toYear.isEmpty()) toYear = today.get(Calendar.YEAR).toString()

    data class AgeResult(
        val years: Int, val months: Int, val days: Int,
        val totalDays: Long, val totalHours: Long, val totalMinutes: Long,
        val nextBirthday: Int, val zodiac: String, val birthDay: String
    )

    val ageResult = remember(birthDay, birthMonth, birthYear, toDay, toMonth, toYear) {
        try {
            val bd = Calendar.getInstance().apply {
                set(birthYear.toInt(), birthMonth.toInt() - 1, birthDay.toInt(), 0, 0, 0)
            }
            val td = Calendar.getInstance().apply {
                set(toYear.toInt(), toMonth.toInt() - 1, toDay.toInt(), 0, 0, 0)
            }
            if (bd.after(td)) return@remember null

            var years = td.get(Calendar.YEAR) - bd.get(Calendar.YEAR)
            var months = td.get(Calendar.MONTH) - bd.get(Calendar.MONTH)
            var days = td.get(Calendar.DAY_OF_MONTH) - bd.get(Calendar.DAY_OF_MONTH)

            if (days < 0) { months--; val prevMonth = td.clone() as Calendar
                prevMonth.add(Calendar.MONTH, -1); days += prevMonth.getActualMaximum(Calendar.DAY_OF_MONTH) }
            if (months < 0) { years--; months += 12 }

            val totalDays = (td.timeInMillis - bd.timeInMillis) / 86400000L
            val totalHours = totalDays * 24
            val totalMinutes = totalHours * 60

            // Next birthday
            val nextBD = Calendar.getInstance().apply {
                set(td.get(Calendar.YEAR), bd.get(Calendar.MONTH), bd.get(Calendar.DAY_OF_MONTH))
                if (before(td)) add(Calendar.YEAR, 1)
            }
            val daysToNext = ((nextBD.timeInMillis - td.timeInMillis) / 86400000L).toInt()

            // Zodiac
            val m = birthMonth.toInt(); val d = birthDay.toInt()
            val zodiac = when {
                (m == 3 && d >= 21) || (m == 4 && d <= 19) -> "♈ Aries"
                (m == 4 && d >= 20) || (m == 5 && d <= 20) -> "♉ Taurus"
                (m == 5 && d >= 21) || (m == 6 && d <= 20) -> "♊ Gemini"
                (m == 6 && d >= 21) || (m == 7 && d <= 22) -> "♋ Cancer"
                (m == 7 && d >= 23) || (m == 8 && d <= 22) -> "♌ Leo"
                (m == 8 && d >= 23) || (m == 9 && d <= 22) -> "♍ Virgo"
                (m == 9 && d >= 23) || (m == 10 && d <= 22) -> "♎ Libra"
                (m == 10 && d >= 23) || (m == 11 && d <= 21) -> "♏ Scorpio"
                (m == 11 && d >= 22) || (m == 12 && d <= 21) -> "♐ Sagittarius"
                (m == 12 && d >= 22) || (m == 1 && d <= 19) -> "♑ Capricorn"
                (m == 1 && d >= 20) || (m == 2 && d <= 18) -> "♒ Aquarius"
                else -> "♓ Pisces"
            }

            // Day of week born
            val dayNames = arrayOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
            val bDayOfWeek = dayNames[bd.get(Calendar.DAY_OF_WEEK) - 1]

            AgeResult(years, months, days, totalDays, totalHours, totalMinutes, daysToNext, zodiac, bDayOfWeek)
        } catch (e: Exception) { null }
    }

    CalcCard(title = "📅 Age Calculator", gradient = calcTabs[7].gradient) {
        // Birth date
        Text("🎂 Date of Birth", fontFamily = Outfit, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CalcInputField("Day", birthDay, { birthDay = it }, "DD", Modifier.weight(1f))
            CalcInputField("Month", birthMonth, { birthMonth = it }, "MM", Modifier.weight(1f))
            CalcInputField("Year", birthYear, { birthYear = it }, "YYYY", Modifier.weight(1.5f))
        }

        Text("📆 Calculate Age As Of", fontFamily = Outfit, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CalcInputField("Day", toDay, { toDay = it }, "DD", Modifier.weight(1f))
            CalcInputField("Month", toMonth, { toMonth = it }, "MM", Modifier.weight(1f))
            CalcInputField("Year", toYear, { toYear = it }, "YYYY", Modifier.weight(1.5f))
        }

        if (ageResult != null) {
            // Main age display
            Surface(shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("🎂", fontSize = 48.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Bottom) {
                        AgeUnit(ageResult.years.toString(), "Years")
                        AgeUnit(ageResult.months.toString(), "Months")
                        AgeUnit(ageResult.days.toString(), "Days")
                    }
                }
            }

            // Fun stats
            SectionCard("⚡ Fun Statistics", Color(0xFFE65100)) {
                CalcResultRow("Total Days Lived", "${"%,d".format(ageResult.totalDays)} days")
                CalcResultRow("Total Hours", "${"%,d".format(ageResult.totalHours)} hours")
                CalcResultRow("Total Minutes", "${"%,d".format(ageResult.totalMinutes)} min")
                CalcResultRow("Heartbeats (approx)", "${"%,d".format(ageResult.totalMinutes * 72)} beats")
                CalcResultRow("Breaths (approx)", "${"%,d".format(ageResult.totalMinutes * 15)} breaths")
            }

            // Personal info
            SectionCard("✨ About You", Color(0xFF6A1B9A)) {
                CalcResultRow("You were born on", ageResult.birthDay)
                CalcResultRow("Zodiac Sign", ageResult.zodiac)
                CalcResultRow("Next Birthday in",
                    if (ageResult.nextBirthday == 0) "🎉 Today!" else "${ageResult.nextBirthday} days",
                    color = if (ageResult.nextBirthday <= 7) Color(0xFFE91E63) else Color.Unspecified)
            }
        }
    }
}

@Composable
private fun AgeUnit(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontFamily = Outfit, fontWeight = FontWeight.Bold,
            fontSize = 40.sp, color = Primary)
        Text(label, fontFamily = Nunito, fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// ── 9. SPEED / DISTANCE / TIME ────────────────────────────────────────────────
@Composable
private fun SpeedDistanceTimeCalc() {
    var speed by remember { mutableStateOf("") }
    var distance by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf(0) } // 0=find time, 1=find speed, 2=find distance
    var speedUnit by remember { mutableStateOf("km/h") }
    var distUnit by remember { mutableStateOf("km") }

    val speedFactor = when (speedUnit) { "m/s" -> 1.0; "mph" -> 1.60934; "knots" -> 1.852; else -> 1.0 }
    val distFactor = when (distUnit) { "m" -> 0.001; "miles" -> 1.60934; "ft" -> 0.0003048; else -> 1.0 }

    val computed = remember(speed, distance, time, mode) {
        val s = speed.toDoubleOrNull()
        val d = distance.toDoubleOrNull()
        val t = time.toDoubleOrNull()
        when (mode) {
            0 -> if (s != null && s > 0 && d != null) d / s else null
            1 -> if (d != null && t != null && t > 0) d / t else null
            2 -> if (s != null && t != null) s * t else null
            else -> null
        }
    }

    CalcCard(title = "⚡ Speed / Distance / Time", gradient = calcTabs[8].gradient) {
        // What to find
        Text("What do you want to find?", fontFamily = Nunito, fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("⏱ Time", "🚀 Speed", "📍 Distance").forEachIndexed { i, label ->
                Surface(onClick = { mode = i }, shape = RoundedCornerShape(12.dp),
                    color = if (mode == i) Primary else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.weight(1f)) {
                    Text(label, fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        color = if (mode == i) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(vertical = 10.dp))
                }
            }
        }

        // Units
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text("Speed:", fontFamily = Nunito, fontSize = 12.sp)
            listOf("km/h", "m/s", "mph", "knots").forEach { u ->
                Surface(onClick = { speedUnit = u }, shape = RoundedCornerShape(8.dp),
                    color = if (speedUnit == u) Primary else MaterialTheme.colorScheme.surfaceVariant) {
                    Text(u, fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 11.sp,
                        color = if (speedUnit == u) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                }
            }
        }

        // Inputs
        if (mode != 1) CalcInputField("Speed ($speedUnit)", speed, { speed = it }, "e.g. 60")
        if (mode != 2) CalcInputField("Distance ($distUnit)", distance, { distance = it }, "e.g. 100")
        if (mode != 0) CalcInputField("Time (hours)", time, { time = it }, "e.g. 2.5")

        if (computed != null) {
            Surface(shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(listOf("⏱", "🚀", "📍")[mode], fontSize = 48.sp)
                    when (mode) {
                        0 -> {
                            val hours = computed.toInt()
                            val mins = ((computed - hours) * 60).toInt()
                            Text("${hours}h ${mins}m", fontFamily = Outfit, fontWeight = FontWeight.Bold,
                                fontSize = 36.sp, color = Primary)
                            Text("Time to reach", fontFamily = Nunito, fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        1 -> {
                            Text("${formatNum(computed)} $speedUnit", fontFamily = Outfit,
                                fontWeight = FontWeight.Bold, fontSize = 36.sp, color = Primary)
                            Text("Average Speed", fontFamily = Nunito, fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        2 -> {
                            Text("${formatNum(computed)} $distUnit", fontFamily = Outfit,
                                fontWeight = FontWeight.Bold, fontSize = 36.sp, color = Primary)
                            Text("Distance covered", fontFamily = Nunito, fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // Extra info
            if (mode == 0) {
                SectionCard("🚗 Journey Comparison", Color(0xFFFF6F00)) {
                    val d = distance.toDoubleOrNull() ?: 0.0
                    listOf(30.0 to "City traffic", 60.0 to "Highway", 100.0 to "Expressway", 120.0 to "Max speed").forEach { (s, label) ->
                        val t = d / s
                        val h = t.toInt(); val m = ((t - h) * 60).toInt()
                        CalcResultRow("At $s $speedUnit ($label)", "${h}h ${m}m")
                    }
                }
            }
        }
    }
}

// ── 10. FUEL COST CALCULATOR ──────────────────────────────────────────────────
@Composable
private fun FuelCostCalculator() {
    var distance by remember { mutableStateOf("") }
    var fuelEff by remember { mutableStateOf("") }
    var pricePerLitre by remember { mutableStateOf("") }
    var passengers by remember { mutableStateOf("1") }
    var fuelType by remember { mutableStateOf("Petrol") }

    val avgPrices = mapOf("Petrol" to "102", "Diesel" to "89", "CNG" to "78", "EV (per unit)" to "8")

    val totalFuel = remember(distance, fuelEff) {
        val d = distance.toDoubleOrNull() ?: return@remember null
        val e = fuelEff.toDoubleOrNull() ?: return@remember null
        if (e <= 0) null else d / e
    }
    val totalCost = remember(totalFuel, pricePerLitre) {
        val f = totalFuel ?: return@remember null
        val p = pricePerLitre.toDoubleOrNull() ?: return@remember null
        f * p
    }

    CalcCard(title = "⛽ Fuel Cost Calculator", gradient = calcTabs[9].gradient) {
        // Fuel type
        Text("Fuel Type", fontFamily = Nunito, fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Petrol", "Diesel", "CNG", "EV (per unit)").forEach { type ->
                Surface(
                    onClick = { fuelType = type; pricePerLitre = avgPrices[type] ?: "" },
                    shape = RoundedCornerShape(10.dp),
                    color = if (fuelType == type) Primary else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(type.substringBefore(" "), fontFamily = Nunito, fontWeight = FontWeight.Bold,
                        fontSize = 11.sp, textAlign = TextAlign.Center,
                        color = if (fuelType == type) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(vertical = 8.dp))
                }
            }
        }

        CalcInputField("Distance (km)", distance, { distance = it }, "e.g. 300")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CalcInputField("Fuel efficiency (km/L)", fuelEff, { fuelEff = it }, "e.g. 15",
                modifier = Modifier.weight(1f))
            CalcInputField("Price per litre (₹)", pricePerLitre, { pricePerLitre = it }, "e.g. 102",
                modifier = Modifier.weight(1f))
        }
        CalcInputField("Number of passengers", passengers, { passengers = it }, "1")

        if (totalFuel != null && totalCost != null) {
            val pax = passengers.toIntOrNull() ?: 1
            Surface(shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CalcResultRow("Fuel needed", "${formatNum(totalFuel)} litres")
                    CalcResultRow("Total fuel cost", "₹${formatNum(totalCost)}", bold = true, large = true, color = Primary)
                    if (pax > 1) CalcResultRow("Per person (÷$pax)", "₹${formatNum(totalCost / pax)}",
                        bold = true, color = Color(0xFF4CAF50))
                    CalcResultRow("Cost per km", "₹${formatNum(totalCost / (distance.toDoubleOrNull() ?: 1.0))}")
                }
            }

            // Comparison
            SectionCard("🚗 Vehicle Comparison", Color(0xFF37474F)) {
                listOf(8.0 to "Old bike", 12.0 to "City car", 18.0 to "Hatchback",
                    25.0 to "Hybrid", 35.0 to "Efficient car").forEach { (eff, label) ->
                    val cost = (distance.toDoubleOrNull() ?: 0.0) / eff * (pricePerLitre.toDoubleOrNull() ?: 0.0)
                    if (cost > 0) CalcResultRow(label, "₹${formatNum(cost)}")
                }
            }
        }
    }
}

// ── 11. CALORIE CALCULATOR ────────────────────────────────────────────────────
@Composable
private fun CalorieCalculator() {
    var weight by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var isMale by remember { mutableStateOf(true) }
    var activityLevel by remember { mutableStateOf(1) }

    val activityMultipliers = listOf(1.2, 1.375, 1.55, 1.725, 1.9)
    val activityLabels = listOf("Sedentary", "Light", "Moderate", "Active", "Very Active")
    val activityDesc = listOf(
        "Desk job, no exercise",
        "Light exercise 1-3 days/week",
        "Moderate exercise 3-5 days",
        "Hard exercise 6-7 days",
        "Very hard or physical job"
    )

    val bmr = remember(weight, height, age, isMale) {
        val w = weight.toDoubleOrNull() ?: return@remember null
        val h = height.toDoubleOrNull() ?: return@remember null
        val a = age.toDoubleOrNull() ?: return@remember null
        if (isMale) 10 * w + 6.25 * h - 5 * a + 5
        else 10 * w + 6.25 * h - 5 * a - 161
    }

    val tdee = bmr?.times(activityMultipliers[activityLevel])

    CalcCard(title = "🍎 Calorie & Nutrition Calculator", gradient = calcTabs[10].gradient) {
        // Gender
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(onClick = { isMale = true }, shape = RoundedCornerShape(12.dp),
                color = if (isMale) Primary else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.weight(1f)) {
                Text("👨 Male", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    color = if (isMale) Color.White else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(vertical = 12.dp))
            }
            Surface(onClick = { isMale = false }, shape = RoundedCornerShape(12.dp),
                color = if (!isMale) Color(0xFFE91E63) else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.weight(1f)) {
                Text("👩 Female", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    color = if (!isMale) Color.White else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(vertical = 12.dp))
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CalcInputField("Weight (kg)", weight, { weight = it }, "70", Modifier.weight(1f))
            CalcInputField("Height (cm)", height, { height = it }, "175", Modifier.weight(1f))
            CalcInputField("Age", age, { age = it }, "25", Modifier.weight(0.8f))
        }

        // Activity level
        Text("Activity Level:", fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            activityLabels.forEachIndexed { i, label ->
                Surface(onClick = { activityLevel = i }, shape = RoundedCornerShape(12.dp),
                    color = if (activityLevel == i) Primary.copy(alpha = 0.15f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    border = if (activityLevel == i) BorderStroke(2.dp, Primary) else null,
                    modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(label, fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                                color = if (activityLevel == i) Primary else MaterialTheme.colorScheme.onSurface)
                            Text(activityDesc[i], fontFamily = Nunito, fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (activityLevel == i) Text("✓", fontFamily = Nunito,
                            fontWeight = FontWeight.Bold, color = Primary, fontSize = 16.sp)
                    }
                }
            }
        }

        if (bmr != null && tdee != null) {
            Surface(shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("🔥", fontSize = 40.sp)
                    Text("${formatNum(tdee)}", fontFamily = Outfit, fontWeight = FontWeight.Bold,
                        fontSize = 44.sp, color = Primary)
                    Text("calories/day to maintain weight", fontFamily = Nunito, fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                    Text("(BMR: ${formatNum(bmr)} kcal/day)", fontFamily = Nunito, fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            SectionCard("🎯 Calorie Goals", Color(0xFFC62828)) {
                CalcResultRow("Extreme loss (−1kg/week)", "₹${formatNum(tdee - 1000)} kcal",
                    color = Color(0xFFFF5722))
                CalcResultRow("Weight loss (−0.5kg/week)", "${formatNum(tdee - 500)} kcal",
                    color = Color(0xFFFF9800))
                CalcResultRow("✅ Maintain weight", "${formatNum(tdee)} kcal",
                    bold = true, color = Color(0xFF4CAF50))
                CalcResultRow("Weight gain (+0.5kg/week)", "${formatNum(tdee + 500)} kcal",
                    color = Color(0xFF2196F3))
                CalcResultRow("Bulk (+1kg/week)", "${formatNum(tdee + 1000)} kcal",
                    color = Color(0xFF1565C0))
            }

            SectionCard("🥗 Macro Breakdown (maintain)", Color(0xFF2E7D32)) {
                val protein = tdee * 0.30 / 4
                val carbs = tdee * 0.45 / 4
                val fat = tdee * 0.25 / 9
                CalcResultRow("🍗 Protein (30%)", "${formatNum(protein)} g/day")
                CalcResultRow("🍚 Carbs (45%)", "${formatNum(carbs)} g/day")
                CalcResultRow("🥑 Fat (25%)", "${formatNum(fat)} g/day")
                CalcResultRow("💧 Water intake", "${formatNum(weight.toDoubleOrNull()?.times(0.033) ?: 0.0)} L/day")
            }
        }
    }
}

// ── 12. INTEREST CALCULATOR ───────────────────────────────────────────────────
@Composable
private fun InterestCalculator() {
    var principal by remember { mutableStateOf("") }
    var rate by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var isCompound by remember { mutableStateOf(true) }
    var compoundFreq by remember { mutableStateOf(12) }

    val p = principal.toDoubleOrNull()
    val r = rate.toDoubleOrNull()
    val t = time.toDoubleOrNull()

    val simpleInterest = if (p != null && r != null && t != null)
        p * r * t / 100 else null

    val compoundAmount = if (p != null && r != null && t != null) {
        p * (1 + r / (100 * compoundFreq)).pow(compoundFreq * t)
    } else null

    val compoundInterest = compoundAmount?.minus(p!!)

    CalcCard(title = "💹 Interest Calculator", gradient = calcTabs[11].gradient) {
        CalcInputField("Principal Amount (₹)", principal, { principal = it }, "e.g. 1,00,000")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CalcInputField("Rate (%/year)", rate, { rate = it }, "e.g. 8", Modifier.weight(1f))
            CalcInputField("Time (years)", time, { time = it }, "e.g. 5", Modifier.weight(1f))
        }

        // Type toggle
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(onClick = { isCompound = false }, shape = RoundedCornerShape(12.dp),
                color = if (!isCompound) Primary else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.weight(1f)) {
                Text("📊 Simple Interest", fontFamily = Nunito, fontWeight = FontWeight.Bold,
                    fontSize = 12.sp, textAlign = TextAlign.Center,
                    color = if (!isCompound) Color.White else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(vertical = 10.dp))
            }
            Surface(onClick = { isCompound = true }, shape = RoundedCornerShape(12.dp),
                color = if (isCompound) Primary else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.weight(1f)) {
                Text("📈 Compound Interest", fontFamily = Nunito, fontWeight = FontWeight.Bold,
                    fontSize = 12.sp, textAlign = TextAlign.Center,
                    color = if (isCompound) Color.White else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(vertical = 10.dp))
            }
        }

        if (isCompound) {
            Text("Compounding Frequency:", fontFamily = Nunito, fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(1 to "Yearly", 4 to "Quarterly", 12 to "Monthly", 365 to "Daily").forEach { (freq, label) ->
                    Surface(onClick = { compoundFreq = freq }, shape = RoundedCornerShape(10.dp),
                        color = if (compoundFreq == freq) Primary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.weight(1f)) {
                        Text(label, fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 10.sp,
                            textAlign = TextAlign.Center,
                            color = if (compoundFreq == freq) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(vertical = 8.dp))
                    }
                }
            }
        }

        if (p != null && r != null && t != null) {
            if (isCompound && compoundAmount != null && compoundInterest != null) {
                Surface(shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                    modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        CalcResultRow("Principal", "₹${formatNum(p)}")
                        CalcResultRow("Interest Earned", "₹${formatNum(compoundInterest)}",
                            color = Color(0xFF4CAF50))
                        HorizontalDivider()
                        CalcResultRow("Total Amount", "₹${formatNum(compoundAmount)}", bold = true, large = true)
                    }
                }

                // Year by year breakdown
                SectionCard("📊 Year-by-Year Growth", Color(0xFF1B5E20)) {
                    (1..minOf(t.toInt(), 10)).forEach { yr ->
                        val amt = p * (1 + r / (100 * compoundFreq)).pow(compoundFreq * yr)
                        CalcResultRow("Year $yr", "₹${formatNum(amt)}")
                    }
                }

                // SI vs CI comparison
                if (simpleInterest != null) {
                    SectionCard("📊 Simple vs Compound", Color(0xFF4527A0)) {
                        CalcResultRow("Simple Interest", "₹${formatNum(simpleInterest)}")
                        CalcResultRow("Compound Interest", "₹${formatNum(compoundInterest)}", bold = true, color = Primary)
                        CalcResultRow("Extra with CI", "₹${formatNum(compoundInterest - simpleInterest)}", color = Color(0xFF4CAF50))
                    }
                }
            } else if (!isCompound && simpleInterest != null) {
                Surface(shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                    modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        CalcResultRow("Principal", "₹${formatNum(p)}")
                        CalcResultRow("Simple Interest", "₹${formatNum(simpleInterest)}", color = Color(0xFF4CAF50))
                        HorizontalDivider()
                        CalcResultRow("Total Amount", "₹${formatNum(p + simpleInterest)}", bold = true, large = true)
                    }
                }
            }
        }
    }
}

// ── 13. SALARY / TAX CALCULATOR ───────────────────────────────────────────────
@Composable
private fun SalaryCalculator() {
    var ctc by remember { mutableStateOf("") }
    var regime by remember { mutableStateOf("new") }

    val ctcVal = ctc.toDoubleOrNull()

    data class TaxResult(
        val basicSalary: Double, val hra: Double, val pf: Double,
        val grossSalary: Double, val tax: Double, val inHand: Double,
        val monthly: Double, val taxSlab: String
    )

    fun calcTax(ctcVal: Double, newRegime: Boolean): TaxResult {
        val basic = ctcVal * 0.40
        val hra = ctcVal * 0.20
        val pf = basic * 0.12
        val gross = ctcVal - pf * 2

        val taxable = if (newRegime) gross - 75000 else gross - 150000 - hra * 0.5

        val tax = if (newRegime) {
            when {
                taxable <= 300000 -> 0.0
                taxable <= 700000 -> (taxable - 300000) * 0.05
                taxable <= 1000000 -> 20000 + (taxable - 700000) * 0.10
                taxable <= 1200000 -> 50000 + (taxable - 1000000) * 0.15
                taxable <= 1500000 -> 80000 + (taxable - 1200000) * 0.20
                else -> 140000 + (taxable - 1500000) * 0.30
            }
        } else {
            when {
                taxable <= 250000 -> 0.0
                taxable <= 500000 -> (taxable - 250000) * 0.05
                taxable <= 1000000 -> 12500 + (taxable - 500000) * 0.20
                else -> 112500 + (taxable - 1000000) * 0.30
            }
        }

        val taxWithCess = tax * 1.04
        val inHand = gross - taxWithCess
        val slab = when {
            taxable <= 0 -> "0% (No Tax)"
            taxable <= (if (newRegime) 300000 else 250000) -> "0% - Nil slab"
            taxable <= (if (newRegime) 700000 else 500000) -> "5% slab"
            taxable <= 1000000 -> "10-20% slab"
            taxable <= 1500000 -> "20-30% slab"
            else -> "30% slab"
        }

        return TaxResult(basic, hra, pf, gross, taxWithCess, inHand, inHand / 12, slab)
    }

    CalcCard(title = "💼 Indian Salary & Tax Calculator", gradient = calcTabs[12].gradient) {
        CalcInputField("Annual CTC (₹)", ctc, { ctc = it }, "e.g. 12,00,000")

        // Regime
        Text("Tax Regime (FY 2024-25)", fontFamily = Nunito, fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(onClick = { regime = "new" }, shape = RoundedCornerShape(12.dp),
                color = if (regime == "new") Primary else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.weight(1f)) {
                Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("New Regime", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                        color = if (regime == "new") Color.White else MaterialTheme.colorScheme.onSurface)
                    Text("Lower rates, fewer deductions", fontFamily = Nunito, fontSize = 10.sp,
                        color = if (regime == "new") Color.White.copy(0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center)
                }
            }
            Surface(onClick = { regime = "old" }, shape = RoundedCornerShape(12.dp),
                color = if (regime == "old") Primary else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.weight(1f)) {
                Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Old Regime", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                        color = if (regime == "old") Color.White else MaterialTheme.colorScheme.onSurface)
                    Text("More deductions, higher rates", fontFamily = Nunito, fontSize = 10.sp,
                        color = if (regime == "old") Color.White.copy(0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center)
                }
            }
        }

        if (ctcVal != null && ctcVal > 0) {
            val res = calcTax(ctcVal, regime == "new")

            // Monthly take home — big display
            Surface(shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("💰", fontSize = 40.sp)
                    Text("₹${formatNum(res.monthly)}", fontFamily = Outfit,
                        fontWeight = FontWeight.Bold, fontSize = 40.sp, color = Primary)
                    Text("Monthly In-Hand Salary", fontFamily = Nunito, fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Tax Slab: ${res.taxSlab}", fontFamily = Nunito, fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            SectionCard("💼 Salary Breakdown (Annual)", Color(0xFF4A148C)) {
                CalcResultRow("CTC", "₹${formatNum(ctcVal)}")
                CalcResultRow("Basic Salary (40%)", "₹${formatNum(res.basicSalary)}")
                CalcResultRow("HRA (20%)", "₹${formatNum(res.hra)}")
                CalcResultRow("PF (Employee 12%)", "₹${formatNum(res.pf)}", color = Color(0xFFFF9800))
                CalcResultRow("PF (Employer 12%)", "₹${formatNum(res.pf)}", color = Color(0xFFFF9800))
                HorizontalDivider()
                CalcResultRow("Gross Salary", "₹${formatNum(res.grossSalary)}", bold = true)
                CalcResultRow("Income Tax + Cess", "₹${formatNum(res.tax)}", color = Color(0xFFFF5722))
                HorizontalDivider()
                CalcResultRow("Annual In-Hand", "₹${formatNum(res.inHand)}", bold = true, large = true, color = Primary)
            }

            // Old vs New comparison
            val oldRes = calcTax(ctcVal, false)
            val newRes = calcTax(ctcVal, true)
            SectionCard("📊 Old vs New Regime", Color(0xFF1B5E20)) {
                CalcResultRow("Tax (Old)", "₹${formatNum(oldRes.tax)}")
                CalcResultRow("Tax (New)", "₹${formatNum(newRes.tax)}")
                val saving = oldRes.tax - newRes.tax
                if (saving > 0) CalcResultRow("New regime saves", "₹${formatNum(saving)}", color = Color(0xFF4CAF50))
                else CalcResultRow("Old regime saves", "₹${formatNum(-saving)}", color = Color(0xFF4CAF50))
                CalcResultRow("Recommended", if (saving > 0) "✅ New Regime" else "✅ Old Regime",
                    bold = true, color = Primary)
            }
        }
    }
}

// ── 14. UNIT PRICE COMPARATOR ─────────────────────────────────────────────────
@Composable
private fun UnitPriceCalculator() {
    data class Product(
        var name: String = "", var price: String = "", var quantity: String = "", var unit: String = "g"
    )

    var products by remember { mutableStateOf(listOf(Product("Item A"), Product("Item B"))) }

    CalcCard(title = "🛒 Unit Price Comparator", gradient = calcTabs[13].gradient) {
        Text(
            "Find out which product gives better value for money!",
            fontFamily = Nunito, fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 20.sp
        )

        // Product inputs
        products.forEachIndexed { i, product ->
            val (gradStart, gradEnd) = listOf(
                Color(0xFF880E4F) to Color(0xFFC2185B),
                Color(0xFF1B5E20) to Color(0xFF388E3C),
                Color(0xFF0D47A1) to Color(0xFF1565C0),
                Color(0xFF4A148C) to Color(0xFF6A1B9A)
            )[i % 4]

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(28.dp).clip(CircleShape)
                                .background(Brush.horizontalGradient(listOf(gradStart, gradEnd))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${i+1}", color = Color.White, fontFamily = Nunito,
                                fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        OutlinedTextField(
                            value = product.name,
                            onValueChange = { new ->
                                products = products.toMutableList().also { it[i] = it[i].copy(name = new) }
                            },
                            placeholder = { Text("Item name", fontFamily = Nunito, fontSize = 12.sp) },
                            modifier = Modifier.weight(1f).padding(start = 8.dp),
                            singleLine = true,
                            textStyle = androidx.compose.ui.text.TextStyle(
                                fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 13.sp
                            ),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = gradStart)
                        )
                        if (i >= 2) {
                            IconButton(onClick = {
                                products = products.toMutableList().also { it.removeAt(i) }
                            }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.Close, contentDescription = null,
                                    modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = product.price,
                            onValueChange = { new ->
                                products = products.toMutableList().also { it[i] = it[i].copy(price = new) }
                            },
                            label = { Text("Price (₹)", fontFamily = Nunito, fontSize = 11.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Primary)
                        )
                        OutlinedTextField(
                            value = product.quantity,
                            onValueChange = { new ->
                                products = products.toMutableList().also { it[i] = it[i].copy(quantity = new) }
                            },
                            label = { Text("Quantity", fontFamily = Nunito, fontSize = 11.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Primary)
                        )
                        Column(Modifier.weight(0.8f)) {
                            Text("Unit", fontFamily = Nunito, fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 2.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf("g", "kg", "ml", "L").forEach { u ->
                                    Surface(
                                        onClick = { products = products.toMutableList().also { it[i] = it[i].copy(unit = u) } },
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (product.unit == u) gradStart else MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Text(u, fontFamily = Nunito, fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp,
                                            color = if (product.unit == u) Color.White else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 4.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Add product button
        if (products.size < 5) {
            OutlinedButton(onClick = {
                products = products + Product("Item ${products.size + 1}")
            }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Add Another Product", fontFamily = Nunito, fontWeight = FontWeight.SemiBold)
            }
        }

        // Results
        val pricePerUnit = products.map { p ->
            val price = p.price.toDoubleOrNull()
            val qty = p.quantity.toDoubleOrNull()
            val unitFactor = when (p.unit) { "kg" -> 1000.0; "L" -> 1000.0; else -> 1.0 }
            if (price != null && qty != null && qty > 0)
                Pair(p.name.ifEmpty { "Item" }, price / (qty * unitFactor))
            else null
        }

        if (pricePerUnit.filterNotNull().size >= 2) {
            val valid = pricePerUnit.filterNotNull().sortedBy { it.second }
            val cheapest = valid.first()
            val mostExpensive = valid.last()

            Surface(shape = RoundedCornerShape(20.dp),
                color = Color(0xFF4CAF50).copy(alpha = 0.1f),
                border = BorderStroke(2.dp, Color(0xFF4CAF50)),
                modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("🏆", fontSize = 28.sp)
                        Column {
                            Text("Best Value", fontFamily = Nunito, fontSize = 12.sp,
                                color = Color(0xFF4CAF50))
                            Text(cheapest.first, fontFamily = Outfit, fontWeight = FontWeight.Bold,
                                fontSize = 20.sp, color = Color(0xFF4CAF50))
                        }
                    }
                    Text("₹${formatNum(cheapest.second * 100)}/100g equivalent",
                        fontFamily = Nunito, fontSize = 13.sp, color = Color(0xFF4CAF50))
                }
            }

            // All comparison
            SectionCard("📊 Price Comparison", Color(0xFF880E4F)) {
                valid.forEachIndexed { i, (name, ppu) ->
                    val isBest = i == 0
                    val savings = if (!isBest) ((ppu - cheapest.second) / cheapest.second * 100) else 0.0
                    Row(Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isBest) Color(0xFF4CAF50).copy(alpha = 0.1f) else Color.Transparent)
                        .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(if (isBest) "🥇" else "🥈", fontSize = 14.sp)
                            Text(name, fontFamily = Nunito, fontWeight = if (isBest) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 13.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("₹${formatNum(ppu * 100)}/100g", fontFamily = Nunito,
                                fontWeight = if (isBest) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 12.sp, color = if (isBest) Color(0xFF4CAF50) else MaterialTheme.colorScheme.onSurface)
                            if (!isBest) Text("${formatNum(savings)}% costlier", fontFamily = Nunito,
                                fontSize = 10.sp, color = Color(0xFFFF5722))
                        }
                    }
                }
            }
        }
    }
}

// ── Shared Helpers ────────────────────────────────────────────────────────────
@Composable
private fun CalcCard(
    title: String,
    gradient: Pair<Color, Color>,
    content: @Composable ColumnScope.() -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier.fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(gradient.first, gradient.second)))
                    .padding(20.dp)
            ) {
                Text(title, fontFamily = Outfit, fontWeight = FontWeight.Bold,
                    fontSize = 20.sp, color = Color.White)
            }
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                content = content
            )
        }
    }
}

@Composable
private fun SectionCard(title: String, color: Color, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = color.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, fontFamily = Outfit, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = color)
            content()
        }
    }
}

@Composable
private fun CalcInputField(
    label: String, value: String, onValueChange: (String) -> Unit,
    placeholder: String = "", modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value, onValueChange = onValueChange,
        label = { Text(label, fontFamily = Nunito, fontSize = 12.sp) },
        placeholder = { Text(placeholder, fontFamily = Nunito) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Primary, focusedLabelColor = Primary),
        trailingIcon = {
            if (value.isNotEmpty()) {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }
    )
}

@Composable
private fun CalcResultRow(
    label: String, value: String, bold: Boolean = false, large: Boolean = false,
    color: Color = Color.Unspecified, modifier: Modifier = Modifier
) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontFamily = Nunito, fontSize = if (large) 14.sp else 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Text(value, fontFamily = Outfit, fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold,
            fontSize = if (large) 22.sp else 15.sp,
            color = when { color != Color.Unspecified -> color; bold -> Primary; else -> MaterialTheme.colorScheme.onSurface },
            textAlign = TextAlign.End)
    }
}

@Composable
private fun ResultGrid(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp), content = content
    )
}

@Composable
private fun ResultItem(label: String, value: String, icon: String, highlight: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
            .background(if (highlight) Primary.copy(alpha = 0.1f) else Color.Transparent)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(icon, fontSize = 14.sp)
            Text(label, fontFamily = Nunito, fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(value, fontFamily = Outfit, fontWeight = if (highlight) FontWeight.Bold else FontWeight.SemiBold,
            fontSize = if (highlight) 16.sp else 14.sp,
            color = if (highlight) Primary else MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(Modifier.size(10.dp).clip(RoundedCornerShape(2.dp)).background(color))
        Text(label, fontFamily = Nunito, fontSize = 11.sp)
    }
}

private fun formatNum(value: Double): String {
    return if (value == value.toLong().toDouble() && value < 1e15)
        "%,.0f".format(value)
    else if (kotlin.math.abs(value) < 0.01 || kotlin.math.abs(value) > 1e12)
        "%.4e".format(value)
    else "%.2f".format(value).trimEnd('0').trimEnd('.')
}
// File ke end mein — formatNum ke BAAD add karo
fun evalSimple(expr: String): Double {
    val cleaned = expr.replace(" ", "")
    if (cleaned.isEmpty()) return 0.0
    var i = cleaned.length - 1
    var depth = 0
    while (i >= 0) {
        when (cleaned[i]) {
            ')' -> depth++
            '(' -> depth--
            '+' -> if (depth == 0 && i > 0)
                return evalSimple(cleaned.substring(0, i)) + evalSimple(cleaned.substring(i + 1))
            '-' -> if (depth == 0 && i > 0 && cleaned[i-1] != '*' && cleaned[i-1] != '/')
                return evalSimple(cleaned.substring(0, i)) - evalSimple(cleaned.substring(i + 1))
        }
        i--
    }
    i = cleaned.length - 1; depth = 0
    while (i >= 0) {
        when (cleaned[i]) {
            ')' -> depth++
            '(' -> depth--
            '*' -> if (depth == 0)
                return evalSimple(cleaned.substring(0, i)) * evalSimple(cleaned.substring(i + 1))
            '/' -> if (depth == 0)
                return evalSimple(cleaned.substring(0, i)) / evalSimple(cleaned.substring(i + 1))
        }
        i--
    }
    if (cleaned.startsWith("(") && cleaned.endsWith(")"))
        return evalSimple(cleaned.drop(1).dropLast(1))
    if (cleaned.startsWith("-")) return -evalSimple(cleaned.drop(1))
    return cleaned.toDouble()
}


// ── PYTHAGORAS ────────────────────────────────────────────────────────────────
@Composable
private fun PythagorasCalculator() {
    var a by remember { mutableStateOf("") }
    var b by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf(0) } // 0=find C, 1=find A, 2=find B

    val result = remember(a, b, mode) {
        val x = a.toDoubleOrNull()
        val y = b.toDoubleOrNull()
        if (x != null && y != null && x > 0 && y > 0) {
            when (mode) {
                0 -> { // Find hypotenuse
                    val c = sqrt(x * x + y * y)
                    Triple(c, x * x + y * y, x + y + c)
                }
                1 -> { // Find side A from C and B
                    if (x > y) Triple(sqrt(x * x - y * y), x * x - y * y, null)
                    else null
                }
                2 -> { // Find side B from C and A
                    if (x > y) Triple(sqrt(x * x - y * y), x * x - y * y, null)
                    else null
                }
                else -> null
            }
        } else null
    }

    CalcCard("📐 Pythagorean Theorem", calcTabs[14].gradient) {
        Text(
            "a² + b² = c²",
            fontFamily = Outfit,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = Primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Text("What do you want to find?", fontFamily = Nunito, fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Hypotenuse (c)", "Side A", "Side B").forEachIndexed { i, label ->
                Surface(
                    onClick = { mode = i; a = ""; b = "" },
                    shape = RoundedCornerShape(10.dp),
                    color = if (mode == i) Primary else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(label, fontFamily = Nunito, fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp, textAlign = TextAlign.Center,
                        color = if (mode == i) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(vertical = 10.dp))
                }
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CalcInputField(
                when(mode) { 0 -> "Side A"; 1 -> "Hypotenuse (C)"; else -> "Hypotenuse (C)" },
                a, { a = it }, "3", Modifier.weight(1f)
            )
            CalcInputField(
                when(mode) { 0 -> "Side B"; 1 -> "Side B"; else -> "Side A" },
                b, { b = it }, "4", Modifier.weight(1f)
            )
        }

        if (result != null) {
            val (answer, sumSq, perimeter) = result
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("📏", fontSize = 40.sp)
                    Text(formatNum(answer), fontFamily = Outfit, fontWeight = FontWeight.Bold,
                        fontSize = 40.sp, color = Primary)
                    Text(
                        when(mode) { 0 -> "Hypotenuse (c)"; 1 -> "Side A"; else -> "Side B" },
                        fontFamily = Nunito, fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            SectionCard("📊 Triangle Details", Color(0xFF283593)) {
                CalcResultRow("a² + b²", formatNum(sumSq))
                if (perimeter != null) CalcResultRow("Perimeter", formatNum(perimeter))
                CalcResultRow("Triangle type", "Right-angled ✅", color = Color(0xFF4CAF50))
                val a = a.toDoubleOrNull() ?: 0.0
                val b = b.toDoubleOrNull() ?: 0.0
                if (a > 0 && b > 0 && mode == 0) {
                    val angleA = Math.toDegrees(atan(b / a))
                    val angleB = Math.toDegrees(atan(a / b))
                    CalcResultRow("Angle A", "${"%.1f".format(angleA)}°")
                    CalcResultRow("Angle B", "${"%.1f".format(angleB)}°")
                    CalcResultRow("Area", formatNum(0.5 * a * b) + " sq units")
                }
            }
        }
    }
}

// ── MEDICINE DOSE ─────────────────────────────────────────────────────────────
@Composable
private fun MedicineDoseCalculator() {
    var weight by remember { mutableStateOf("") }
    var dosePerKg by remember { mutableStateOf("") }
    var frequency by remember { mutableStateOf("2") }
    var days by remember { mutableStateOf("5") }

    val w = weight.toDoubleOrNull()
    val d = dosePerKg.toDoubleOrNull()
    val f = frequency.toDoubleOrNull() ?: 2.0
    val dy = days.toDoubleOrNull() ?: 5.0

    val perDose = if (w != null && d != null) w * d else null
    val daily = perDose?.times(f)
    val total = daily?.times(dy)

    CalcCard("💊 Medicine Dose Calculator", calcTabs[15].gradient) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFFFF5722).copy(alpha = 0.1f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("⚠️", fontSize = 16.sp)
                Text(
                    "Educational use only. Always consult a licensed doctor.",
                    fontFamily = Nunito, fontSize = 12.sp,
                    color = Color(0xFFB71C1C), lineHeight = 18.sp
                )
            }
        }

        CalcInputField("Patient Weight (kg)", weight, { weight = it }, "e.g. 70")
        CalcInputField("Prescribed dose (mg/kg)", dosePerKg, { dosePerKg = it }, "e.g. 10")

        Text("Frequency", fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("1" to "Once", "2" to "Twice", "3" to "TID", "4" to "QID").forEach { (n, label) ->
                Surface(
                    onClick = { frequency = n },
                    shape = RoundedCornerShape(10.dp),
                    color = if (frequency == n) Primary else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(n, fontFamily = Outfit, fontWeight = FontWeight.Bold, fontSize = 16.sp,
                            color = if (frequency == n) Color.White else MaterialTheme.colorScheme.onSurface)
                        Text(label, fontFamily = Nunito, fontSize = 9.sp,
                            color = if (frequency == n) Color.White.copy(0.8f) else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        CalcInputField("Treatment duration (days)", days, { days = it }, "5")

        if (perDose != null) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("💊", fontSize = 40.sp)
                    Text("${formatNum(perDose)} mg", fontFamily = Outfit,
                        fontWeight = FontWeight.Bold, fontSize = 40.sp, color = Primary)
                    Text("Per dose", fontFamily = Nunito, fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            SectionCard("📊 Dosing Schedule", Color(0xFF880E4F)) {
                CalcResultRow("Per dose", "${formatNum(perDose)} mg")
                if (daily != null) CalcResultRow("Daily total (${frequency}×)", "${formatNum(daily)} mg")
                if (total != null) CalcResultRow("${dy.toInt()}-day total", "${formatNum(total)} mg", bold = true)
                CalcResultRow("⚕️ Verify with", "Licensed doctor", color = Color(0xFFFF5722))
            }
        }
    }
}

// ── DATE DIFFERENCE ───────────────────────────────────────────────────────────
@Composable
private fun DateDifferenceCalculator() {
    var startDay by remember { mutableStateOf("") }
    var startMonth by remember { mutableStateOf("") }
    var startYear by remember { mutableStateOf("") }
    var endDay by remember { mutableStateOf("") }
    var endMonth by remember { mutableStateOf("") }
    var endYear by remember { mutableStateOf("") }

    val today = Calendar.getInstance()
    if (endDay.isEmpty()) endDay = today.get(Calendar.DAY_OF_MONTH).toString()
    if (endMonth.isEmpty()) endMonth = (today.get(Calendar.MONTH) + 1).toString()
    if (endYear.isEmpty()) endYear = today.get(Calendar.YEAR).toString()

    data class DateResult(
        val days: Long, val weeks: Long, val months: Long, val years: Long,
        val hours: Long, val minutes: Long, val dayOfWeek: String
    )

    val result = remember(startDay, startMonth, startYear, endDay, endMonth, endYear) {
        try {
            val d1 = Calendar.getInstance().apply {
                set(startYear.toInt(), startMonth.toInt() - 1, startDay.toInt(), 0, 0, 0)
            }
            val d2 = Calendar.getInstance().apply {
                set(endYear.toInt(), endMonth.toInt() - 1, endDay.toInt(), 0, 0, 0)
            }
            if (d1.after(d2)) return@remember null

            val diffMs = d2.timeInMillis - d1.timeInMillis
            val days = diffMs / 86400000L
            val dayNames = arrayOf("Sunday","Monday","Tuesday","Wednesday","Thursday","Friday","Saturday")
            val dow = dayNames[d1.get(Calendar.DAY_OF_WEEK) - 1]

            DateResult(
                days = days, weeks = days / 7,
                months = (d2.get(Calendar.YEAR) - d1.get(Calendar.YEAR)) * 12L +
                        (d2.get(Calendar.MONTH) - d1.get(Calendar.MONTH)),
                years = days / 365,
                hours = days * 24,
                minutes = days * 24 * 60,
                dayOfWeek = dow
            )
        } catch (e: Exception) { null }
    }

    CalcCard("📆 Date Difference Calculator", calcTabs[16].gradient) {
        Text("📅 Start Date", fontFamily = Outfit, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CalcInputField("Day", startDay, { startDay = it }, "DD", Modifier.weight(1f))
            CalcInputField("Month", startMonth, { startMonth = it }, "MM", Modifier.weight(1f))
            CalcInputField("Year", startYear, { startYear = it }, "YYYY", Modifier.weight(1.5f))
        }
        Text("📅 End Date", fontFamily = Outfit, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CalcInputField("Day", endDay, { endDay = it }, "DD", Modifier.weight(1f))
            CalcInputField("Month", endMonth, { endMonth = it }, "MM", Modifier.weight(1f))
            CalcInputField("Year", endYear, { endYear = it }, "YYYY", Modifier.weight(1.5f))
        }

        if (result != null) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("📅", fontSize = 40.sp)
                    Text("%,d".format(result.days), fontFamily = Outfit,
                        fontWeight = FontWeight.Bold, fontSize = 48.sp, color = Primary)
                    Text("Days", fontFamily = Nunito, fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            SectionCard("⏱️ Full Breakdown", Color(0xFF004D40)) {
                CalcResultRow("Weeks", "%,d".format(result.weeks))
                CalcResultRow("Months", "%,d".format(result.months))
                CalcResultRow("Years", "${result.years}")
                CalcResultRow("Hours", "%,d".format(result.hours))
                CalcResultRow("Minutes", "%,d".format(result.minutes))
            }
            SectionCard("ℹ️ Extra Info", Color(0xFF006064)) {
                CalcResultRow("Start day was", result.dayOfWeek)
                CalcResultRow("Weekends included", "${result.days / 7 * 2}")
                CalcResultRow("Weekdays", "${result.days - result.days / 7 * 2}")
            }
        }
    }
}

// ── CAGR ─────────────────────────────────────────────────────────────────────
@Composable
private fun CAGRCalculator() {
    var initial by remember { mutableStateOf("") }
    var final by remember { mutableStateOf("") }
    var years by remember { mutableStateOf("") }

    val iv = initial.toDoubleOrNull()
    val fv = final.toDoubleOrNull()
    val yr = years.toDoubleOrNull()

    val cagr = if (iv != null && fv != null && yr != null && iv > 0 && yr > 0)
        (Math.pow(fv / iv, 1.0 / yr) - 1) * 100 else null

    CalcCard("📈 CAGR Calculator", calcTabs[17].gradient) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CalcInputField("Initial Value (₹)", initial, { initial = it }, "10,000", Modifier.weight(1f))
            CalcInputField("Final Value (₹)", final, { final = it }, "15,000", Modifier.weight(1f))
        }
        CalcInputField("Number of Years", years, { years = it }, "3")

        if (cagr != null && iv != null && fv != null && yr != null) {
            val profit = fv - iv
            val multiple = fv / iv
            val isGain = fv > iv

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = (if (isGain) Color(0xFF4CAF50) else Color(0xFFFF5722)).copy(alpha = 0.1f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (isGain) "📈" else "📉", fontSize = 48.sp)
                    Text("${"%.2f".format(cagr)}%",
                        fontFamily = Outfit, fontWeight = FontWeight.Bold, fontSize = 48.sp,
                        color = if (isGain) Color(0xFF4CAF50) else Color(0xFFFF5722))
                    Text("Annual Growth Rate (CAGR)", fontFamily = Nunito, fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            SectionCard("📊 Investment Summary", Color(0xFF1B5E20)) {
                CalcResultRow("Initial Investment", "₹${formatNum(iv)}")
                CalcResultRow("Final Value", "₹${formatNum(fv)}")
                CalcResultRow(
                    if (isGain) "Total Profit" else "Total Loss",
                    "₹${formatNum(Math.abs(profit))}",
                    color = if (isGain) Color(0xFF4CAF50) else Color(0xFFFF5722)
                )
                CalcResultRow("Growth Multiple", "${formatNum(multiple)}×", bold = true)
                CalcResultRow(
                    "Total Return",
                    "${"%.1f".format((multiple - 1) * 100)}%",
                    color = if (isGain) Color(0xFF4CAF50) else Color(0xFFFF5722)
                )
            }

            // Year by year projection
            SectionCard("📅 Year-by-Year Value", Color(0xFF2E7D32)) {
                (1..minOf(yr.toInt(), 10)).forEach { y ->
                    val value = iv * Math.pow(1 + cagr / 100, y.toDouble())
                    CalcResultRow("Year $y", "₹${formatNum(value)}")
                }
            }
        }
    }
}

// ── LOAN ELIGIBILITY ──────────────────────────────────────────────────────────
@Composable
private fun LoanEligibilityCalculator() {
    var salary by remember { mutableStateOf("") }
    var obligations by remember { mutableStateOf("") }
    var rate by remember { mutableStateOf("8.5") }
    var tenure by remember { mutableStateOf("20") }
    var loanType by remember { mutableStateOf("Home") }

    val s = salary.toDoubleOrNull()
    val o = obligations.toDoubleOrNull() ?: 0.0
    val r = rate.toDoubleOrNull() ?: 8.5
    val t = tenure.toDoubleOrNull() ?: 20.0

    val result = if (s != null && s > 0) {
        val maxEmi = (s - o) * 0.40
        val months = t * 12
        val mr = r / 12 / 100
        val loan = if (mr == 0.0) maxEmi * months
        else maxEmi * ((1 + mr).pow(months) - 1) / (mr * (1 + mr).pow(months))
        Triple(maxEmi, loan, months)
    } else null

    val loanRates = mapOf(
        "Home" to "8.5", "Car" to "9.0", "Personal" to "13.5",
        "Education" to "7.5", "Business" to "11.0"
    )

    CalcCard("🏠 Loan Eligibility Calculator", calcTabs[18].gradient) {
        Text("Loan Type", fontFamily = Nunito, fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            itemsIndexed(loanRates.keys.toList()) { _, type ->
                Surface(
                    onClick = { loanType = type; rate = loanRates[type] ?: "8.5" },
                    shape = RoundedCornerShape(10.dp),
                    color = if (loanType == type) Primary else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(type, fontFamily = Nunito, fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = if (loanType == type) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                }
            }
        }

        CalcInputField("Monthly Salary (₹)", salary, { salary = it }, "e.g. 50,000")
        CalcInputField("Existing EMIs (₹)", obligations, { obligations = it }, "e.g. 5,000")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CalcInputField("Interest Rate (%)", rate, { rate = it }, "8.5", Modifier.weight(1f))
            CalcInputField("Tenure (years)", tenure, { tenure = it }, "20", Modifier.weight(1f))
        }

        if (result != null) {
            val (maxEmi, loan, months) = result
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("🏠", fontSize = 48.sp)
                    Text("₹${formatNum(loan)}", fontFamily = Outfit,
                        fontWeight = FontWeight.Bold, fontSize = 36.sp, color = Primary)
                    Text("Maximum $loanType Loan Eligible", fontFamily = Nunito, fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center)
                }
            }
            SectionCard("📊 Eligibility Details", Color(0xFFBF360C)) {
                CalcResultRow("Monthly salary", "₹${formatNum(s ?: 0.0)}")
                CalcResultRow("Existing obligations", "₹${formatNum(o)}")
                CalcResultRow("Max EMI capacity (40%)", "₹${formatNum(maxEmi)}", bold = true)
                CalcResultRow("Loan tenure", "${months.toInt()} months")
                CalcResultRow("Interest rate", "$rate% per year")
                HorizontalDivider()
                CalcResultRow("🏆 Eligible amount", "₹${formatNum(loan)}",
                    bold = true, large = true, color = Primary)
            }
            SectionCard("💡 Tips to Increase Eligibility", Color(0xFF1565C0)) {
                Text("• Add co-applicant to increase eligible amount",
                    fontFamily = Nunito, fontSize = 12.sp, lineHeight = 18.sp)
                Text("• Close existing loans to reduce obligations",
                    fontFamily = Nunito, fontSize = 12.sp, lineHeight = 18.sp)
                Text("• Longer tenure = higher eligibility",
                    fontFamily = Nunito, fontSize = 12.sp, lineHeight = 18.sp)
                Text("• Good credit score (750+) gets better rates",
                    fontFamily = Nunito, fontSize = 12.sp, lineHeight = 18.sp)
            }
        }
    }
}

// ── SCREEN SIZE ───────────────────────────────────────────────────────────────
@Composable
private fun ScreenSizeCalculator() {
    var widthPx by remember { mutableStateOf("") }
    var heightPx by remember { mutableStateOf("") }
    var ppi by remember { mutableStateOf("") }

    val w = widthPx.toDoubleOrNull()
    val h = heightPx.toDoubleOrNull()
    val p = ppi.toDoubleOrNull()

    val diagPx = if (w != null && h != null) sqrt(w * w + h * h) else null
    val diagInch = if (diagPx != null && p != null && p > 0) diagPx / p else null

    data class Preset(val label: String, val w: String, val h: String, val p: String)
    val presets = listOf(
        Preset("iPhone 15", "2556", "1179", "460"),
        Preset("Galaxy S24", "3088", "1440", "501"),
        Preset("iPad Pro 12.9\"", "2732", "2048", "265"),
        Preset("Full HD", "1920", "1080", "96")
    )

    CalcCard("📱 Screen Size Calculator", calcTabs[19].gradient) {
        Text("Quick Presets", fontFamily = Nunito, fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            itemsIndexed(presets) { _, preset ->
                Surface(
                    onClick = { widthPx = preset.w; heightPx = preset.h; ppi = preset.p },
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(preset.label, fontFamily = Nunito, fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp))
                }
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CalcInputField("Width (px)", widthPx, { widthPx = it }, "1920", Modifier.weight(1f))
            CalcInputField("Height (px)", heightPx, { heightPx = it }, "1080", Modifier.weight(1f))
        }
        CalcInputField("PPI / DPI (optional)", ppi, { ppi = it }, "e.g. 460")

        if (diagPx != null && w != null && h != null) {
            val ratio = w / h
            val gcd = { a: Long, b: Long ->
                var x = a; var y = b
                while (y != 0L) { val temp = y; y = x % y; x = temp }; x
            }
            val wl = w.toLong(); val hl = h.toLong()
            val g = gcd(wl, hl)
            val ratioStr = "${wl/g}:${hl/g}"

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("📱", fontSize = 40.sp)
                    if (diagInch != null) {
                        Text("${"%.1f".format(diagInch)}\"",
                            fontFamily = Outfit, fontWeight = FontWeight.Bold,
                            fontSize = 56.sp, color = Primary)
                        Text("Screen Size", fontFamily = Nunito, fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        Text("${"%,.0f".format(diagPx)} px", fontFamily = Outfit,
                            fontWeight = FontWeight.Bold, fontSize = 36.sp, color = Primary)
                        Text("Diagonal (pixels)", fontFamily = Nunito, fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            SectionCard("📊 Display Information", Color(0xFF1A237E)) {
                CalcResultRow("Resolution", "${w.toInt()} × ${h.toInt()} px")
                CalcResultRow("Diagonal", "${"%,.0f".format(diagPx)} px")
                if (diagInch != null) CalcResultRow("Physical size", "${"%.2f".format(diagInch)} inches")
                if (p != null) CalcResultRow("Pixel density", "${"%.0f".format(p)} PPI")
                CalcResultRow("Aspect ratio", ratioStr)
                CalcResultRow("Total pixels", "%,d".format((w * h).toLong()))
                val mpx = w * h / 1_000_000
                CalcResultRow("Megapixels", "${"%.1f".format(mpx)} MP")

                // Category
                val category = when {
                    diagInch == null -> "Unknown"
                    diagInch < 4.5 -> "📱 Compact phone"
                    diagInch < 6.0 -> "📱 Standard phone"
                    diagInch < 7.0 -> "📱 Large phone"
                    diagInch < 9.0 -> "📟 Phablet/Small tablet"
                    diagInch < 12.0 -> "💻 Tablet"
                    else -> "🖥️ Desktop/TV"
                }
                CalcResultRow("Device type", category)
            }
        }
    }
}

// ── BATTERY LIFE ──────────────────────────────────────────────────────────────
@Composable
private fun BatteryLifeCalculator() {
    var mah by remember { mutableStateOf("") }
    var efficiency by remember { mutableStateOf("85") }
    var usage by remember { mutableStateOf(0) } // index

    data class UsageProfile(
        val label: String, val emoji: String, val watts: Double, val desc: String
    )

    val profiles = listOf(
        UsageProfile("Standby",     "💤", 0.3,  "Screen off, minimal background"),
        UsageProfile("Light use",   "🌙", 1.0,  "Calls, messages, light apps"),
        UsageProfile("Normal use",  "📱", 2.5,  "Social media, browsing"),
        UsageProfile("Heavy use",   "🎮", 5.0,  "Gaming, video streaming"),
        UsageProfile("Charging",    "⚡", 20.0, "20W fast charging reference")
    )

    val m = mah.toDoubleOrNull()
    val eff = efficiency.toDoubleOrNull() ?: 85.0
    val currentProfile = profiles[usage]

    val result = if (m != null && m > 0) {
        val wh = (m / 1000.0) * 3.7 * (eff / 100.0)
        val hours = wh / currentProfile.watts
        Pair(wh, hours)
    } else null

    val devicePresets = listOf(
        Triple("iPhone 15", "3877", "80"),
        Triple("Galaxy S24", "4000", "85"),
        Triple("Pixel 8", "4575", "82"),
        Triple("OnePlus 12", "5400", "85"),
        Triple("Laptop 15\"", "56000", "90")
    )

    CalcCard("🔋 Battery Life Calculator", calcTabs[20].gradient) {
        Text("Device Presets", fontFamily = Nunito, fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            itemsIndexed(devicePresets) { _, (label, m, eff) ->
                Surface(
                    onClick = { mah = m; efficiency = eff },
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(label, fontFamily = Nunito, fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp))
                }
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CalcInputField("Battery capacity (mAh)", mah, { mah = it }, "5000",
                Modifier.weight(1f))
            CalcInputField("Efficiency (%)", efficiency, { efficiency = it }, "85",
                Modifier.weight(0.7f))
        }

        Text("Usage Profile", fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            profiles.dropLast(1).forEachIndexed { i, profile ->
                Surface(
                    onClick = { usage = i },
                    shape = RoundedCornerShape(12.dp),
                    color = if (usage == i) Primary.copy(alpha = 0.15f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    border = if (usage == i) BorderStroke(2.dp, Primary) else null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(profile.emoji, fontSize = 22.sp)
                            Column {
                                Text(profile.label, fontFamily = Nunito,
                                    fontWeight = FontWeight.Bold, fontSize = 13.sp,
                                    color = if (usage == i) Primary else MaterialTheme.colorScheme.onSurface)
                                Text(profile.desc, fontFamily = Nunito, fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Text("${profile.watts}W", fontFamily = Nunito,
                            fontWeight = FontWeight.Bold, fontSize = 12.sp,
                            color = if (usage == i) Primary else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        if (result != null) {
            val (wh, hours) = result
            val h = hours.toInt()
            val min = ((hours - h) * 60).toInt()

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(currentProfile.emoji, fontSize = 48.sp)
                    Text("${h}h ${min}m", fontFamily = Outfit,
                        fontWeight = FontWeight.Bold, fontSize = 48.sp, color = Primary)
                    Text("Estimated battery life (${currentProfile.label})",
                        fontFamily = Nunito, fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center)
                }
            }

            SectionCard("📊 Battery Details", Color(0xFF212121)) {
                CalcResultRow("Battery capacity", "${mah} mAh")
                CalcResultRow("Usable energy", "${"%.2f".format(wh)} Wh")
                CalcResultRow("Power draw", "${currentProfile.watts}W")
                CalcResultRow("Efficiency", "$efficiency%")
            }

            SectionCard("⏱️ All Usage Profiles", Color(0xFF37474F)) {
                val m2 = mah.toDoubleOrNull() ?: 0.0
                val wh2 = (m2 / 1000.0) * 3.7 * (eff / 100.0)
                profiles.dropLast(1).forEach { profile ->
                    val hrs = wh2 / profile.watts
                    val hh = hrs.toInt()
                    val mm = ((hrs - hh) * 60).toInt()
                    CalcResultRow("${profile.emoji} ${profile.label}", "${hh}h ${mm}m")
                }
            }
        }
    }
}