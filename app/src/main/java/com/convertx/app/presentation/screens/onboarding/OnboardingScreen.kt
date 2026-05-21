package com.convertx.app.presentation.screens.onboarding

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.convertx.app.presentation.theme.Nunito
import com.convertx.app.presentation.theme.Outfit
import kotlinx.coroutines.launch
import kotlin.math.sin

data class OnboardingPage(
    val emoji: String,
    val title: String,
    val description: String,
    val bgColors: List<Color>,
    val accentColor: Color,
    val features: List<Pair<String, String>>
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(onComplete: () -> Unit) {
    val pages = listOf(
        OnboardingPage(
            emoji = "📏",
            title = "500+ Units\nAll in One Place",
            description = "Length, weight, temperature, currency and 16 more. Everything a student, engineer, or traveller needs.",
            bgColors = listOf(Color(0xFF0D0620), Color(0xFF1A0A3E), Color(0xFF0D1A35)),
            accentColor = Color(0xFF7C6FE0),
            features = listOf(
                "📐" to "20 Categories",
                "⚡" to "Instant Results",
                "🌡️" to "Temperature, Area, Volume..."
            )
        ),
        OnboardingPage(
            emoji = "💱",
            title = "Live Currency\nExchange Rates",
            description = "170+ world currencies with automatic 24-hour refresh. Travel smart with always-accurate rates.",
            bgColors = listOf(Color(0xFF1A0600), Color(0xFF3D0E00), Color(0xFF1A1200)),
            accentColor = Color(0xFFF57C00),
            features = listOf(
                "🌍" to "170+ Currencies",
                "🔄" to "Auto Refresh",
                "🏦" to "Bank-grade Rates"
            )
        ),
        OnboardingPage(
            emoji = "📶",
            title = "Fully Offline\nAlways Ready",
            description = "All 500+ conversions work without internet. Perfect for travel, lab work, or anywhere you go.",
            bgColors = listOf(Color(0xFF001A14), Color(0xFF002E20), Color(0xFF001820)),
            accentColor = Color(0xFF00BFA5),
            features = listOf(
                "✈️" to "Works Offline",
                "🔋" to "Zero Data Usage",
                "📦" to "Cached Currency"
            )
        )
    )

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    // Infinite rotation for floating elements
    val infiniteTransition = rememberInfiniteTransition(label = "ob")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(4000, easing = LinearEasing),
            RepeatMode.Reverse
        ), label = "float"
    )
    val rotateAnim by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(
            tween(20000, easing = LinearEasing)
        ), label = "rotate"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Background
        val currentPage = pages[pagerState.currentPage]
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.radialGradient(currentPage.bgColors))
        )

        // Decorative orbiting ring
        Box(
            modifier = Modifier
                .size(340.dp)
                .align(Alignment.Center)
                .offset(y = (-60).dp)
                .rotate(rotateAnim)
                .border(
                    width = 0.5.dp,
                    brush = Brush.sweepGradient(
                        listOf(
                            currentPage.accentColor.copy(alpha = 0.4f),
                            Color.Transparent,
                            currentPage.accentColor.copy(alpha = 0.15f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        // Outer ring
        Box(
            modifier = Modifier
                .size(260.dp)
                .align(Alignment.Center)
                .offset(y = (-60).dp)
                .border(
                    width = 0.5.dp,
                    brush = Brush.sweepGradient(
                        listOf(
                            Color.Transparent,
                            currentPage.accentColor.copy(alpha = 0.25f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        // Ambient glow blob
        Box(
            modifier = Modifier
                .size((180 + floatOffset * 20).dp)
                .align(Alignment.Center)
                .offset(y = (-60).dp)
                .blur(60.dp)
                .clip(CircleShape)
                .background(currentPage.accentColor.copy(alpha = 0.12f))
        )

        // Pager
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val pg = pages[page]

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Emoji in glowing circle
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    pg.accentColor.copy(alpha = 0.25f),
                                    pg.accentColor.copy(alpha = 0.05f)
                                )
                            )
                        )
                        .border(1.dp, pg.accentColor.copy(alpha = 0.35f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = pg.emoji,
                        fontSize = 52.sp,
                        modifier = Modifier.offset(
                            y = (-floatOffset * 6f).dp
                        )
                    )
                }

                Spacer(Modifier.height(36.dp))

                Text(
                    text = pg.title,
                    fontFamily = Outfit,
                    fontWeight = FontWeight.Bold,
                    fontSize = 34.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    lineHeight = 42.sp,
                    letterSpacing = (-0.5).sp
                )

                Spacer(Modifier.height(16.dp))

                Text(
                    text = pg.description,
                    fontFamily = Nunito,
                    fontSize = 15.sp,
                    color = Color.White.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp
                )

                Spacer(Modifier.height(32.dp))

                // Feature pills
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    pg.features.forEach { (icon, label) ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.08f))
                                .border(
                                    0.5.dp,
                                    pg.accentColor.copy(alpha = 0.3f),
                                    RoundedCornerShape(14.dp)
                                )
                                .padding(vertical = 12.dp, horizontal = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(icon, fontSize = 20.sp)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    label,
                                    fontFamily = Nunito,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.sp,
                                    color = Color.White.copy(alpha = 0.8f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }

        // Skip
        TextButton(
            onClick = onComplete,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 52.dp, end = 16.dp)
        ) {
            Text(
                "Skip",
                color = Color.White.copy(alpha = 0.55f),
                fontFamily = Nunito,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
        }

        // Bottom controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 28.dp, end = 28.dp, bottom = 52.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            // Animated dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(pages.size) { index ->
                    val isSelected = pagerState.currentPage == index
                    val width by animateDpAsState(
                        targetValue = if (isSelected) 28.dp else 8.dp,
                        animationSpec = spring(stiffness = 400f),
                        label = "dot"
                    )
                    val alpha by animateFloatAsState(
                        targetValue = if (isSelected) 1f else 0.35f,
                        label = "dot_alpha"
                    )
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(width)
                            .clip(RoundedCornerShape(4.dp))
                            .alpha(alpha)
                            .background(
                                if (isSelected)
                                    Brush.horizontalGradient(
                                        listOf(
                                            pages[pagerState.currentPage].accentColor,
                                            Color.White
                                        )
                                    )
                                else Brush.horizontalGradient(
                                    listOf(Color.White, Color.White)
                                )
                            )
                    )
                }
            }

            // CTA Button
            val isLast = pagerState.currentPage == pages.size - 1
            val btnColor = pages[pagerState.currentPage].accentColor

            Surface(
                onClick = {
                    if (isLast) onComplete()
                    else scope.launch {
                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(18.dp),
                color = Color.Transparent
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.White, Color.White.copy(alpha = 0.9f))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isLast) "Get Started  🚀" else "Continue  →",
                        fontFamily = Outfit,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = btnColor
                    )
                }
            }
        }
    }
}

@Composable
private fun rememberCoroutines() = rememberCoroutineScope()