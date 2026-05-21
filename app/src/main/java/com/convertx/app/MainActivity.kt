package com.convertx.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.rememberNavController
import com.convertx.app.data.preferences.UserPreferencesDataStore
import com.convertx.app.presentation.MainScreen
import com.convertx.app.presentation.navigation.ConvertXNavGraph
import com.convertx.app.presentation.navigation.Screen
import com.convertx.app.presentation.theme.ConvertXTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var prefsDataStore: UserPreferencesDataStore

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val themeMode by prefsDataStore.preferences
                .map { it.themeMode }
                .collectAsState(initial = "system")

            val dynamicColor by prefsDataStore.preferences
                .map { it.dynamicColor }
                .collectAsState(initial = true)

            val isDarkTheme = when (themeMode) {
                "dark"  -> true
                "light" -> false
                else    -> isSystemInDarkTheme()
            }

            ConvertXTheme(darkTheme = isDarkTheme, dynamicColor = dynamicColor) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val navController = rememberNavController()

                    MainScreen(navController = navController) { paddingValues ->
                        Box(modifier = Modifier.padding(paddingValues)) {
                            ConvertXNavGraph(
                                navController = navController,
                                prefsDataStore = prefsDataStore
                            )
                        }
                    }
                }
            }
        }
    }

    // Deep link support
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Deep links handled via NavController in Compose
    }
}

@Composable
private fun isSystemInDarkTheme(): Boolean =
    androidx.compose.foundation.isSystemInDarkTheme()