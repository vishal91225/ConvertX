package com.convertx.app.presentation.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.convertx.app.domain.model.Category
import com.convertx.app.presentation.theme.*

@Composable
fun CategoryCard(
    category: Category,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
        label = "card_scale"
    )
    val (gradStart, gradEnd) = getCategoryGradient(category)
    val unitCount = category.unitCount

    Box(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(22.dp))
            .aspectRatio(1f)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        // Rich layered background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(gradStart, gradEnd),
                        start = androidx.compose.ui.geometry.Offset(0f, 0f),
                        end = androidx.compose.ui.geometry.Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                    )
                )
        )

        // Subtle pattern overlay — large translucent circle top-right
        Box(
            modifier = Modifier
                .size(120.dp)
                .offset(x = 30.dp, y = (-30).dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.06f))
                .align(Alignment.TopEnd)
        )
        Box(
            modifier = Modifier
                .size(80.dp)
                .offset(x = 20.dp, y = 20.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.04f))
                .align(Alignment.TopEnd)
        )

        // Bottom left small circle accent
        Box(
            modifier = Modifier
                .size(50.dp)
                .offset(x = (-15).dp, y = 15.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.06f))
                .align(Alignment.BottomStart)
        )

        // Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Emoji in frosted pill
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.18f))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = getCategoryEmoji(category),
                    fontSize = 24.sp
                )
            }

            // Name + count
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = category.displayName,
                    fontFamily = Outfit,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    letterSpacing = (-0.2).sp
                )
                // Unit count pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Black.copy(alpha = 0.2f))
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "$unitCount+ units",
                        fontFamily = Nunito,
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.9f),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

fun getCategoryGradient(category: Category): Pair<Color, Color> = when (category) {
    Category.LENGTH       -> Pair(LengthStart, LengthEnd)
    Category.WEIGHT       -> Pair(WeightStart, WeightEnd)
    Category.TEMPERATURE  -> Pair(TemperatureStart, TemperatureEnd)
    Category.AREA         -> Pair(AreaStart, AreaEnd)
    Category.VOLUME       -> Pair(VolumeStart, VolumeEnd)
    Category.SPEED        -> Pair(SpeedStart, SpeedEnd)
    Category.TIME         -> Pair(TimeStart, TimeEnd)
    Category.ENERGY       -> Pair(EnergyStart, EnergyEnd)
    Category.POWER        -> Pair(PowerStart, PowerEnd)
    Category.PRESSURE     -> Pair(PressureStart, PressureEnd)
    Category.DATA         -> Pair(DataStart, DataEnd)
    Category.ANGLE        -> Pair(AngleStart, AngleEnd)
    Category.FUEL_ECONOMY -> Pair(FuelStart, FuelEnd)
    Category.FREQUENCY    -> Pair(FrequencyStart, FrequencyEnd)
    Category.COOKING      -> Pair(CookingStart, CookingEnd)
    Category.CLOTHING     -> Pair(ClothingStart, ClothingEnd)
    Category.NUMBER_SYSTEM-> Pair(NumberStart, NumberEnd)
    Category.FORCE        -> Pair(ForceStart, ForceEnd)
    Category.TORQUE       -> Pair(TorqueStart, TorqueEnd)
    Category.CURRENCY     -> Pair(CurrencyStart, CurrencyEnd)
}

fun getCategoryEmoji(category: Category): String = when (category) {
    Category.LENGTH        -> "📏"
    Category.WEIGHT        -> "⚖️"
    Category.TEMPERATURE   -> "🌡️"
    Category.AREA          -> "📐"
    Category.VOLUME        -> "🧪"
    Category.SPEED         -> "🚀"
    Category.TIME          -> "⏱️"
    Category.ENERGY        -> "⚡"
    Category.POWER         -> "🔋"
    Category.PRESSURE      -> "🌬️"
    Category.DATA          -> "💾"
    Category.ANGLE         -> "📐"
    Category.FUEL_ECONOMY  -> "⛽"
    Category.FREQUENCY     -> "〰️"
    Category.COOKING       -> "🍳"
    Category.CLOTHING      -> "👕"
    Category.NUMBER_SYSTEM -> "🔢"
    Category.FORCE         -> "💪"
    Category.TORQUE        -> "🔧"
    Category.CURRENCY      -> "💱"
}