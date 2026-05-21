package com.convertx.app.presentation

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.convertx.app.presentation.navigation.Screen
import com.convertx.app.presentation.theme.Nunito
import com.convertx.app.presentation.theme.Primary

private data class BottomNavItem(
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val label: String,
    val emoji: String
)

private val bottomNavItems = listOf(
    BottomNavItem(Screen.Home.route,
        Icons.Filled.Home, Icons.Outlined.Home, "Home", "🏠"),
    BottomNavItem(Screen.History.route,
        Icons.Filled.History, Icons.Outlined.History, "History", "🕐"),
    BottomNavItem(Screen.Calculators.route,
        Icons.Filled.Calculate, Icons.Outlined.Calculate, "Tools", "🧮"),
    BottomNavItem(Screen.Favorites.route,
        Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder, "Saved", "❤️"),
    BottomNavItem(Screen.Settings.route,
        Icons.Filled.Settings, Icons.Outlined.Settings, "Settings", "⚙️")
)

private val bottomBarRoutes = bottomNavItems.map { it.route }.toSet()

@Composable
fun MainScreen(
    navController: NavHostController,
    content: @Composable (PaddingValues) -> Unit
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in bottomBarRoutes

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                // Floating glass nav bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    // Glass container
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(28.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
                                    )
                                )
                            )
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        bottomNavItems.forEach { item ->
                            val isSelected = currentRoute == item.route

                            val iconScale by animateFloatAsState(
                                targetValue = if (isSelected) 1.15f else 1f,
                                animationSpec = spring(
                                    dampingRatio = 0.5f,
                                    stiffness = 600f
                                ),
                                label = "scale_${item.route}"
                            )

                            val indicatorAlpha by animateFloatAsState(
                                targetValue = if (isSelected) 1f else 0f,
                                animationSpec = tween(300),
                                label = "ind_${item.route}"
                            )

                            val indicatorWidth by animateDpAsState(
                                targetValue = if (isSelected) 28.dp else 0.dp,
                                animationSpec = spring(
                                    dampingRatio = 0.65f,
                                    stiffness = 500f
                                ),
                                label = "width_${item.route}"
                            )

                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                // Nav item button
                                IconButton(
                                    onClick = {
                                        if (currentRoute != item.route) {
                                            navController.navigate(item.route) {
                                                popUpTo(Screen.Home.route) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    },
                                    modifier = Modifier.size(52.dp)
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        // Selected background pill
                                        Box(
                                            modifier = Modifier
                                                .size(width = 46.dp, height = 32.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(
                                                    if (isSelected)
                                                        Brush.horizontalGradient(
                                                            colors = listOf(
                                                                Primary.copy(alpha = 0.18f * indicatorAlpha),
                                                                Color(0xFF00897B).copy(alpha = 0.12f * indicatorAlpha)
                                                            )
                                                        )
                                                    else Brush.horizontalGradient(
                                                        colors = listOf(Color.Transparent, Color.Transparent)
                                                    )
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (isSelected) item.selectedIcon
                                                else item.unselectedIcon,
                                                contentDescription = item.label,
                                                tint = if (isSelected) Primary
                                                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f),
                                                modifier = Modifier
                                                    .size(22.dp)
                                                    .scale(iconScale)
                                            )
                                        }

                                        // Animated pill indicator dot
                                        Box(
                                            modifier = Modifier
                                                .width(indicatorWidth)
                                                .height(3.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                                .alpha(indicatorAlpha)
                                                .background(
                                                    Brush.horizontalGradient(
                                                        colors = listOf(
                                                            Primary,
                                                            Color(0xFF00897B)
                                                        )
                                                    )
                                                )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        content(paddingValues)
    }
}