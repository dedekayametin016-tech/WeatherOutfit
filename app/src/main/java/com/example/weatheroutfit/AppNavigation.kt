package com.example.weatheroutfit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val prefs = remember { UserPrefs(context) }
    val wardrobePrefs = remember { WardrobePrefs(context) }
    val navController = rememberNavController()

    // Uygulama hangi ekranla açılsın?
    val startRoute = remember {
        when {
            prefs.userName == null -> "register"
            !wardrobePrefs.setupDone -> "wardrobe"
            else -> "home"
        }
    }

    NavHost(navController = navController, startDestination = startRoute) {
        composable("register") {
            RegisterScreen(
                onRegister = { name ->
                    prefs.userName = name
                    navController.navigate("wardrobe") {
                        popUpTo("register") { inclusive = true }
                    }
                }
            )
        }
        composable("wardrobe") {
            WardrobeScreen(
                onDone = {
                    wardrobePrefs.setupDone = true
                    // Ana ekrandan geldiysek oraya dön, ilk kurulumdaysak ana ekrana git
                    if (!navController.popBackStack("home", false)) {
                        navController.navigate("home") {
                            popUpTo("wardrobe") { inclusive = true }
                        }
                    }
                }
            )
        }
        composable("home") {
            var userName by remember { mutableStateOf(prefs.userName ?: "") }
            // Gardıroptaki parçaları oku (kategori adı -> sahip olunan renkler)
            val wardrobe = remember {
                clothingCategories.associate { it.name to wardrobePrefs.getColors(it.name) }
            }
            WeatherScreen(
                userName = userName,
                onOpenWardrobe = { navController.navigate("wardrobe") },
                onChangeName = { newName ->
                    prefs.userName = newName
                    userName = newName
                },
                onLogout = {
                    prefs.clear()
                    wardrobePrefs.clear()
                    navController.navigate("register") {
                        popUpTo("home") { inclusive = true }
                    }
                },
                wardrobe = wardrobe
            )
        }
    }
}