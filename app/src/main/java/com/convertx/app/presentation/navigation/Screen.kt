package com.convertx.app.presentation.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Home : Screen("home")
    object History : Screen("history")
    object Favorites : Screen("favorites")
    object Settings : Screen("settings")
    object Calculators : Screen("calculators")
    object FeatureGuide : Screen("feature_guide")
    object PrivacyPolicy : Screen("privacy_policy")
    object TermsOfService : Screen("terms_of_service")
    object Converter : Screen("converter/{categoryId}?fv={fv}&fu={fu}&tu={tu}") {

        fun createRoute(categoryId: String) =
            "converter/$categoryId?fv=&fu=&tu="

        fun createRouteFromHistory(
            categoryId: String,
            fromValue: Double,
            fromUnit: String,
            toUnit: String
        ) = "converter/$categoryId?fv=$fromValue&fu=$fromUnit&tu=$toUnit"
    }
}