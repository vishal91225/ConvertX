package com.convertx.app.presentation.screens.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.convertx.app.presentation.theme.Outfit
import kotlinx.coroutines.delay
import kotlin.math.*
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle

@Composable
fun SplashScreen(
    onNavigateToOnboarding: () -> Unit,
    onNavigateToHome: () -> Unit,
    isFirstLaunch: Boolean
) {
    // Animation states
    var phase by remember { mutableIntStateOf(0) }

    val logoScale by animateFloatAsState(
        targetValue = when(phase) { 0 -> 0.3f; 1 -> 1.1f; else -> 1f },
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 200f),
        label = "logo_scale"
    )
    val logoAlpha by animateFloatAsState(
        targetValue = if (phase >= 1) 1f else 0f,
        animationSpec = tween(500),
        label = "logo_alpha"
    )
    val nameAlpha by animateFloatAsState(
        targetValue = if (phase >= 2) 1f else 0f,
        animationSpec = tween(600),
        label = "name_alpha"
    )
    val nameOffset by animateFloatAsState(
        targetValue = if (phase >= 2) 0f else 30f,
        animationSpec = tween(600, easing = EaseOutCubic),
        label = "name_offset"
    )
    val tagAlpha by animateFloatAsState(
        targetValue = if (phase >= 3) 1f else 0f,
        animationSpec = tween(500),
        label = "tag_alpha"
    )

    // Ring animation
    val infiniteTransition = rememberInfiniteTransition(label = "rings")
    val ringProgress by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_progress"
    )

    // Particle animations (5 particles)
    val particles = List(5) { i ->
        val delay = i * 600
        infiniteTransition.animateFloat(
            initialValue = 0f, targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(4000 + i * 300, easing = LinearEasing, delayMillis = delay),
                repeatMode = RepeatMode.Restart
            ),
            label = "particle_$i"
        )
    }

    // Background gradient shift
    val bgShift by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(5000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bg_shift"
    )

    LaunchedEffect(Unit) {
        phase = 1; delay(200)
        phase = 2; delay(250)
        phase = 3; delay(1000)
        if (isFirstLaunch) onNavigateToOnboarding() else onNavigateToHome()
    }

    // Particle x positions
    val particleXFractions = listOf(0.18f, 0.38f, 0.55f, 0.72f, 0.88f)

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Layered dark gradient background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0D0620),
                            Color(0xFF0D1A35),
                            Color(0xFF071E1C)
                        )
                    )
                )
        )

        // Animated ambient glow blobs
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent)
        ) {
            // Top blob
            Box(
                modifier = Modifier
                    .size((150 + bgShift * 30).dp)
                    .offset(x = (40 + bgShift * 20).dp, y = (60 + bgShift * 15).dp)
                    .blur(80.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF5B4FCF).copy(alpha = 0.25f + bgShift * 0.1f))
            )
            // Bottom blob
            Box(
                modifier = Modifier
                    .size((120 + bgShift * 25).dp)
                    .align(Alignment.BottomEnd)
                    .offset(x = (-30).dp, y = (-80 + bgShift * 20).dp)
                    .blur(70.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF00897B).copy(alpha = 0.2f + bgShift * 0.08f))
            )
            // Mid blob
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .align(Alignment.CenterStart)
                    .offset(x = (20 + bgShift * 10).dp)
                    .blur(60.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF7C6FE0).copy(alpha = 0.15f))
            )
        }

        // Particle Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            particles.forEachIndexed { i, progress ->
                val xFrac = particleXFractions[i]
                val x = size.width * xFrac
                val y = size.height - (size.height * progress.value) - 10f
                val alpha = when {
                    progress.value < 0.08f -> progress.value / 0.08f
                    progress.value > 0.85f -> (1f - progress.value) / 0.15f
                    else -> 1f
                }
                val baseColor = if (i % 2 == 0) Color(0xFF7C6FE0) else Color(0xFF26A69A)
                // Large soft glow
                drawCircle(
                    color = baseColor.copy(alpha = alpha * 0.15f),
                    radius = 10f,
                    center = Offset(x, y)
                )
                // Core dot
                drawCircle(
                    color = baseColor.copy(alpha = alpha * 0.7f),
                    radius = 2.5f,
                    center = Offset(x, y)
                )
            }
        }

        // Pulsing rings Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2
            val cy = size.height / 2
            val numRings = 4
            val maxRadius = minOf(size.width, size.height) * 0.46f

            for (i in 0 until numRings) {
                val offset = i.toFloat() / numRings
                val rawProgress = (ringProgress + offset) % 1f
                val radius = maxRadius * rawProgress
                val alpha = (1f - rawProgress) * 0.5f * sin(rawProgress * PI).toFloat()

                val ringColor = if (i % 2 == 0)
                    Color(0xFF5B4FCF).copy(alpha = alpha)
                else
                    Color(0xFF00897B).copy(alpha = alpha * 0.7f)

                drawCircle(
                    color = ringColor,
                    radius = radius,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.5f)
                )
            }
        }

        // Center content
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logo card
            Box(
                modifier = Modifier
                    .scale(logoScale)
                    .alpha(logoAlpha)
                    .size(88.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF5B4FCF),
                                Color(0xFF7C6FE0),
                                Color(0xFF5BA0CF)
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(88f, 88f)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Inner gloss highlight
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.18f),
                                    Color.Transparent
                                ),
                                endY = 60f
                            )
                        )
                )
                Text(
                    text = "⚡",
                    fontSize = 42.sp
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // App name
            Text(
                text = "ConvertX",
                fontFamily = Outfit,
                fontWeight = FontWeight.Bold,
                fontSize = 44.sp,
                letterSpacing = (-1.5).sp,
                style = TextStyle(   // ✅ FIX
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.White,
                            Color(0xFFB8B0F0)
                        )
                    )
                ),
                modifier = Modifier
                    .alpha(nameAlpha)
                    .offset(y = nameOffset.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Tagline chips row
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.alpha(tagAlpha)
            ) {
                listOf("500+ Units", "20 Categories", "Live Rates").forEach { chip ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White.copy(alpha = 0.1f))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = chip,
                            fontFamily = Outfit,
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.65f),
                            letterSpacing = 0.3.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(60.dp))

            // Loading indicator
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.alpha(tagAlpha)
            ) {
                repeat(3) { i ->
                    val dotAlpha by infiniteTransition.animateFloat(
                        initialValue = 0.3f, targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(600),
                            repeatMode = RepeatMode.Reverse,
                            initialStartOffset = StartOffset(i * 200)
                        ),
                        label = "dot_$i"
                    )
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .alpha(dotAlpha)
                            .background(Color.White.copy(alpha = 0.6f))
                    )
                }
            }
        }
    }
}

private val EaseOutCubic = CubicBezierEasing(0.33f, 1f, 0.68f, 1f)