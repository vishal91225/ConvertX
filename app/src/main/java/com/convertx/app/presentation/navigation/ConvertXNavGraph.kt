package com.convertx.app.presentation.navigation

import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.convertx.app.data.preferences.UserPreferencesDataStore
import com.convertx.app.domain.model.Category
import com.convertx.app.presentation.screens.WebViewScreen
import com.convertx.app.presentation.screens.calculators.CalculatorsScreen
import com.convertx.app.presentation.screens.converter.ConverterScreen
import com.convertx.app.presentation.screens.favorites.FavoritesScreen
import com.convertx.app.presentation.screens.guide.FeatureGuideScreen
import com.convertx.app.presentation.screens.history.HistoryScreen
import com.convertx.app.presentation.screens.home.HomeScreen
import com.convertx.app.presentation.screens.onboarding.OnboardingScreen
import com.convertx.app.presentation.screens.settings.SettingsScreen
import com.convertx.app.presentation.screens.splash.SplashScreen
import kotlinx.coroutines.flow.map

@Composable
fun ConvertXNavGraph(
    navController: NavHostController,
    prefsDataStore: UserPreferencesDataStore,
    startDestination: String = Screen.Splash.route
) {
    val isOnboardingComplete by prefsDataStore.preferences
        .map { it.isOnboardingComplete }
        .collectAsState(initial = false)

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                isFirstLaunch = !isOnboardingComplete,
                onNavigateToOnboarding = {
                    navController.navigate(Screen.Onboarding.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onComplete = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                onCategoryClick = { category ->
                    navController.navigate(Screen.Converter.createRoute(category.name))
                },
                onHistoryItemClick = { historyItem ->
                    navController.navigate(
                        Screen.Converter.createRoute(historyItem.category.name)
                    )
                },
                onFavoriteClick = { favorite ->
                    navController.navigate(
                        Screen.Converter.createRoute(favorite.category.name)
                    )
                },
                onSettingsClick = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }

        // NavGraph mein:
        composable(Screen.History.route) {
            val navController = navController // outer scope se
            HistoryScreen(
                onItemClick = { historyItem ->
                    // ConverterViewModel mein prefill karna mushkil hai cross-screen
                    // Simpler: sirf category navigate karo
                    // Actual values ConverterScreen mein LaunchedEffect se load honge
                    navController.navigate(
                        Screen.Converter.createRouteFromHistory(
                            categoryId = historyItem.category.name,
                            fromValue = historyItem.fromValue,
                            fromUnit = historyItem.fromUnit,
                            toUnit = historyItem.toUnit
                        )
                    ) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Screen.FeatureGuide.route) {
            FeatureGuideScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateTo = { route -> navController.navigate(route) }
            )
        }

        composable(Screen.Favorites.route) {
            FavoritesScreen(
                onFavoriteClick = { favorite ->
                    navController.navigate(
                        Screen.Converter.createRoute(favorite.category.name)
                    )
                }
            )
        }
        composable(Screen.Calculators.route) {
            CalculatorsScreen()
        }
        composable(Screen.Settings.route) {
            SettingsScreen(navController = navController)
        }

        composable(Screen.PrivacyPolicy.route) {
            WebViewScreen(
                url = "file:///android_asset/privacy_policy.html",
                title = "Privacy Policy",
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.TermsOfService.route) {
            WebViewScreen(
                url = "file:///android_asset/terms_of_service.html",
                title = "Terms of Service",
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.Converter.route,
            arguments = listOf(
                navArgument("categoryId") { type = NavType.StringType },
                navArgument("fv") { type = NavType.StringType; defaultValue = "" },
                navArgument("fu") { type = NavType.StringType; defaultValue = "" },
                navArgument("tu") { type = NavType.StringType; defaultValue = "" }
            ),
            enterTransition = {
                slideInHorizontally(
                    initialOffsetX = { it },
                    animationSpec = tween(300, easing = EaseInOutCubic)
                ) + fadeIn(tween(300))
            },
            exitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { -it / 3 },
                    animationSpec = tween(300)
                ) + fadeOut(tween(300))
            },
            popEnterTransition = {
                slideInHorizontally(
                    initialOffsetX = { -it / 3 },
                    animationSpec = tween(300)
                ) + fadeIn(tween(300))
            },
            popExitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { it },
                    animationSpec = tween(300)
                ) + fadeOut(tween(300))
            }
        ) { backStackEntry ->
            val categoryId = backStackEntry.arguments?.getString("categoryId") ?: ""
            val fromValue = backStackEntry.arguments?.getString("fv") ?: ""
            val fromUnit = backStackEntry.arguments?.getString("fu") ?: ""
            val toUnit = backStackEntry.arguments?.getString("tu") ?: ""

            ConverterScreen(
                categoryId = categoryId,
                prefillFromValue = fromValue,
                prefillFromUnit = fromUnit,
                prefillToUnit = toUnit,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}