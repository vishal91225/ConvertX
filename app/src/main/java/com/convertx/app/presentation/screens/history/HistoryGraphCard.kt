package com.convertx.app.presentation.screens.history

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.convertx.app.domain.model.Category
import com.convertx.app.domain.model.HistoryItem
import com.convertx.app.presentation.theme.Nunito
import com.convertx.app.presentation.theme.Outfit
import com.convertx.app.presentation.theme.Primary
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HistoryGraphCard(history: List<HistoryItem>) {
    if (history.isEmpty()) return

    val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())
    val today = Calendar.getInstance()
    val last7Days = (6 downTo 0).map { daysAgo ->
        Calendar.getInstance().apply {
            timeInMillis = today.timeInMillis
            add(Calendar.DAY_OF_YEAR, -daysAgo)
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
    }
    val dailyCounts = last7Days.map { day ->
        val start = day.timeInMillis
        val count = history.count { it.timestamp in start until start + 86400000L }
        dayFormat.format(day.time) to count
    }

    val categoryDistribution = history
        .groupBy { it.category }
        .mapValues { it.value.size }
        .entries
        .sortedByDescending { it.value }
        .take(5)

    val totalThisWeek = dailyCounts.sumOf { it.second }
    val maxDay = dailyCounts.maxByOrNull { it.second }

    val animProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(1200, easing = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)),
        label = "graph_anim"
    )

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Header with stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Activity",
                        fontFamily = Outfit,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        "Last 7 days",
                        fontFamily = Nunito,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                // Stat chips
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatChip(
                        value = "$totalThisWeek",
                        label = "This Week",
                        color = Primary
                    )
                    if (maxDay != null && maxDay.second > 0) {
                        StatChip(
                            value = "${maxDay.second}",
                            label = "Peak (${maxDay.first})",
                            color = Color(0xFF00BFA5)
                        )
                    }
                }
            }

            // Smooth bezier line chart
            val maxCount = (dailyCounts.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
            val primaryColor = Primary

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                val w = size.width
                val h = size.height
                val padH = 16.dp.toPx()
                val padV = 12.dp.toPx()
                val chartW = w - padH * 2
                val chartH = h - padV * 2

                val points = dailyCounts.mapIndexed { i, (_, count) ->
                    Offset(
                        x = padH + (i.toFloat() / (dailyCounts.size - 1)) * chartW,
                        y = padV + chartH - (count.toFloat() / maxCount) * chartH * animProgress
                    )
                }

                if (points.size >= 2) {
                    // Grid lines
                    repeat(4) { i ->
                        val y = padV + chartH * (i / 3f)
                        drawLine(
                            color = Color.Gray.copy(alpha = 0.1f),
                            start = Offset(padH, y),
                            end = Offset(w - padH, y),
                            strokeWidth = 0.5.dp.toPx()
                        )
                    }

                    // Bezier fill path
                    val fillPath = Path()
                    fillPath.moveTo(points.first().x, h)
                    fillPath.lineTo(points.first().x, points.first().y)

                    for (i in 0 until points.size - 1) {
                        val cp1 = Offset((points[i].x + points[i+1].x) / 2, points[i].y)
                        val cp2 = Offset((points[i].x + points[i+1].x) / 2, points[i+1].y)
                        fillPath.cubicTo(cp1.x, cp1.y, cp2.x, cp2.y, points[i+1].x, points[i+1].y)
                    }
                    fillPath.lineTo(points.last().x, h)
                    fillPath.close()

                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                primaryColor.copy(alpha = 0.25f),
                                primaryColor.copy(alpha = 0.0f)
                            ),
                            startY = padV,
                            endY = h
                        )
                    )

                    // Bezier line
                    val linePath = Path()
                    linePath.moveTo(points.first().x, points.first().y)
                    for (i in 0 until points.size - 1) {
                        val cp1 = Offset((points[i].x + points[i+1].x) / 2, points[i].y)
                        val cp2 = Offset((points[i].x + points[i+1].x) / 2, points[i+1].y)
                        linePath.cubicTo(cp1.x, cp1.y, cp2.x, cp2.y, points[i+1].x, points[i+1].y)
                    }
                    drawPath(
                        path = linePath,
                        color = primaryColor,
                        style = Stroke(
                            width = 2.5.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )

                    // Dots
                    points.forEach { pt ->
                        val isMax = pt.y == points.minByOrNull { it.y }?.y
                        drawCircle(
                            color = if (isMax) Color(0xFF00BFA5) else primaryColor,
                            radius = if (isMax) 6.dp.toPx() else 4.dp.toPx(),
                            center = pt
                        )
                        drawCircle(
                            color = Color.White,
                            radius = if (isMax) 3.5.dp.toPx() else 2.dp.toPx(),
                            center = pt
                        )
                    }
                }
            }

            // Day labels
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                dailyCounts.forEach { (day, count) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "$count",
                            fontFamily = Nunito,
                            fontWeight = if (count > 0) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 12.sp,
                            color = if (count > 0) Primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            day,
                            fontFamily = Nunito,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Category bars
            if (categoryDistribution.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Text(
                    "By Category",
                    fontFamily = Outfit,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    categoryDistribution.forEach { (category, count) ->
                        val ratio = count.toFloat() / history.size.coerceAtLeast(1)
                        val animRatio by animateFloatAsState(
                            targetValue = ratio,
                            animationSpec = tween(900),
                            label = "cat_$category"
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                getCategoryEmojiForGraph(category),
                                fontSize = 15.sp,
                                modifier = Modifier.width(20.dp)
                            )
                            Text(
                                category.displayName,
                                fontFamily = Nunito,
                                fontSize = 12.sp,
                                modifier = Modifier.width(76.dp),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(animRatio)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(Primary, Color(0xFF00897B))
                                            )
                                        )
                                )
                            }
                            Text(
                                "$count",
                                fontFamily = Nunito,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = Primary,
                                modifier = Modifier.width(24.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatChip(value: String, label: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.1f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                value,
                fontFamily = Outfit,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = color
            )
            Text(
                label,
                fontFamily = Nunito,
                fontSize = 10.sp,
                color = color.copy(alpha = 0.7f)
            )
        }
    }
}

private fun getCategoryEmojiForGraph(category: Category) = when(category) {
    Category.LENGTH -> "📏"; Category.WEIGHT -> "⚖️"; Category.TEMPERATURE -> "🌡️"
    Category.CURRENCY -> "💱"; Category.AREA -> "📐"; Category.VOLUME -> "🧪"
    Category.SPEED -> "🚀"; Category.DATA -> "💾"; Category.TIME -> "⏱️"
    Category.ENERGY -> "⚡"; else -> "🔢"
}

private val EaseInOutCubic = CubicBezierEasing(0.645f, 0.045f, 0.355f, 1.0f)