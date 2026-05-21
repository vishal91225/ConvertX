package com.convertx.app.widget

import android.content.Context
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.*
import androidx.glance.action.*
import androidx.glance.appwidget.*
import androidx.glance.appwidget.action.*
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.*
import androidx.glance.text.*
import androidx.glance.color.ColorProvider
import com.convertx.app.data.local.UnitRepository
import com.convertx.app.domain.ConversionEngine
import com.convertx.app.domain.model.Category
import com.convertx.app.MainActivity
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

// ── Entry Point for Hilt in Widget ───────────────────────────────────────────
@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetEntryPoint {
    fun unitRepository(): UnitRepository
}

// ── Widget Data ───────────────────────────────────────────────────────────────
data class WidgetConversion(
    val categoryName: String,
    val fromValue: String,
    val fromSymbol: String,
    val toValue: String,
    val toSymbol: String,
    val emoji: String
)

// ── Main Widget ───────────────────────────────────────────────────────────────
class ConvertXWidget : GlanceAppWidget() {

    override val sizeMode = SizeMode.Responsive(
        setOf(
            DpSize(110.dp, 40.dp),   // 2×1 small
            DpSize(220.dp, 40.dp),   // 4×1 medium
            DpSize(220.dp, 110.dp)   // 4×2 large
        )
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        // Get quick conversions
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            WidgetEntryPoint::class.java
        )
        val unitRepo = entryPoint.unitRepository()

        // Default: 1 km → miles
        val kmUnit = unitRepo.findUnit("km", Category.LENGTH)
        val miUnit = unitRepo.findUnit("mi", Category.LENGTH)
        val result = if (kmUnit != null && miUnit != null) {
            ConversionEngine.convert(1.0, kmUnit, miUnit)
        } else null

        val conversion = WidgetConversion(
            categoryName = "Length",
            fromValue = "1",
            fromSymbol = "km",
            toValue = result?.let {
                ConversionEngine.formatResult(it.toValue, 4)
            } ?: "0.6214",
            toSymbol = "mi",
            emoji = "📏"
        )

        provideContent {
            val size = LocalSize.current
            when {
                size.width >= 220.dp && size.height >= 110.dp ->
                    LargeWidget(context, conversion)
                size.width >= 220.dp ->
                    MediumWidget(context, conversion)
                else ->
                    SmallWidget(context, conversion)
            }
        }
    }
}

// ── Small Widget 2×1 ─────────────────────────────────────────────────────────
@Composable
private fun SmallWidget(context: Context, data: WidgetConversion) {
    GlanceTheme {
        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(Color(0xFF5B4FCF))
                .cornerRadius(16.dp)
                .clickable(
                    onClick = actionStartActivity<MainActivity>()
                ),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "${data.emoji} ${data.fromValue}${data.fromSymbol}→${data.toValue}${data.toSymbol}",
                    style = TextStyle(
                        color = ColorProvider(
                            day = Color.White,
                            night = Color.White
                        ),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

// ── Medium Widget 4×1 ────────────────────────────────────────────────────────
@Composable
private fun MediumWidget(context: Context, data: WidgetConversion) {
    GlanceTheme {
        Row(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(Color(0xFF5B4FCF))
                .cornerRadius(16.dp)
                .padding(12.dp)
                .clickable(actionStartActivity<MainActivity>()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = data.emoji,
                style = TextStyle(fontSize = 24.sp)
            )
            Spacer(GlanceModifier.width(12.dp))
            Column(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${data.fromValue} ${data.fromSymbol}",
                    style = TextStyle(
                        color = ColorProvider(
                            day = Color.White,
                            night = Color.White
                        )    ,                )
                )
                Text(
                    text = "= ${data.toValue} ${data.toSymbol}",
                    style = TextStyle(
                        color = ColorProvider(
                            day = Color.White,
                            night = Color.White
                        ),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            Spacer(GlanceModifier.defaultWeight())
            // Open app button
            Box(
                modifier = GlanceModifier
                    .size(36.dp)
                    .background(Color.White.copy(alpha = 0.2f))
                    .cornerRadius(18.dp)
                    .clickable(actionStartActivity<MainActivity>()),
                contentAlignment = Alignment.Center
            ) {
                Text("→", style = TextStyle(
                    color = ColorProvider(
                        day = Color.White,
                        night = Color.White
                    ),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                ))
            }
        }
    }
}

// ── Large Widget 4×2 ─────────────────────────────────────────────────────────
@Composable
private fun LargeWidget(context: Context, data: WidgetConversion) {
    GlanceTheme {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(Color(0xFF5B4FCF))
                .cornerRadius(20.dp)
                .padding(16.dp)
                .clickable(actionStartActivity<MainActivity>())
        ) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "⚡ ConvertX",
                    style = TextStyle(
                        color = ColorProvider(
                            day = Color.White,
                            night = Color.White
                        ),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(GlanceModifier.defaultWeight())
                Text(
                    text = data.emoji,
                    style = TextStyle(fontSize = 16.sp)
                )
            }

            Spacer(GlanceModifier.height(12.dp))

            // Main conversion display
            Text(
                text = "${data.fromValue} ${data.fromSymbol}",
                style = TextStyle(
                    color = ColorProvider(
                        day = Color.White,
                        night = Color.White
                    ),
                    fontSize = 16.sp
                )
            )
            Text(
                text = "= ${data.toValue} ${data.toSymbol}",
                style = TextStyle(
                    color = ColorProvider(
                        day = Color.White,
                        night = Color.White
                    ),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            )

            Spacer(GlanceModifier.height(12.dp))

            // Quick access buttons
            Row(horizontalAlignment = Alignment.CenterHorizontally) {
                listOf("📏 Length", "⚖️ Weight", "💱 Currency").forEach { label ->
                    Box(
                        modifier = GlanceModifier
                            .defaultWeight()
                            .background(Color.White.copy(alpha = 0.15f))
                            .cornerRadius(10.dp)
                            .padding(horizontal = 4.dp, vertical = 6.dp)
                            .clickable(actionStartActivity<MainActivity>()),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = TextStyle(
                                color = ColorProvider(
                                    day = Color.White,
                                    night = Color.White
                                ),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            maxLines = 1
                        )
                    }
                    if (label != "💱 Currency") {
                        Spacer(GlanceModifier.width(6.dp))
                    }
                }
            }
        }
    }
}

// ── Widget Receiver ───────────────────────────────────────────────────────────
class ConvertXWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = ConvertXWidget()
}