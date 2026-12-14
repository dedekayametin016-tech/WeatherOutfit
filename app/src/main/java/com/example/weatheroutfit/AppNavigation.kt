package com.example.weatheroutfit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val prefs = remember { UserPrefs(context) }
    val navController = rememberNavController()

    // Daha önce kayıt olduysa doğrudan ana ekrandan başla
    val startRoute = remember { if (prefs.userName != null) "home" else "register" }

    NavHost(navController = navController, startDestination = startRoute) {
        composable("register") {
            RegisterScreen(
                onRegister = { name ->
                    prefs.userName = name
                    navController.navigate("home") {
                        popUpTo("register") { inclusive = true }
                    }
                }
            )
        }
        composable("home") {
            WeatherScreen(userName = prefs.userName ?: "")
        }
    }
}
