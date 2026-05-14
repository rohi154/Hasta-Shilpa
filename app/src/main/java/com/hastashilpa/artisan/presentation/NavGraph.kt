package com.hastashilpa.artisan.presentation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.hastashilpa.artisan.presentation.home.HomeScreen
import com.hastashilpa.artisan.presentation.blueprint.BlueprintScreen
import com.hastashilpa.artisan.presentation.tracker.TrackerScreen
import com.hastashilpa.artisan.presentation.marketplace.MarketplaceScreen

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(onNavigateToBlueprint = { designId ->
                navController.navigate("blueprint/$designId")
            })
        }
        composable("blueprint/{designId}") { backStackEntry ->
            val designId = backStackEntry.arguments?.getString("designId")?.toIntOrNull() ?: 0
            BlueprintScreen(designId = designId, onNavigateBack = {
                navController.popBackStack()
            }, onNavigateToTracker = {
                navController.navigate("tracker")
            })
        }
        composable("tracker") {
            TrackerScreen()
        }
        composable("marketplace") {
            MarketplaceScreen()
        }
        composable("settings") {
            com.hastashilpa.artisan.presentation.settings.SettingsScreen()
        }
    }
}
