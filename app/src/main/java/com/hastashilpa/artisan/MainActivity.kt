package com.hastashilpa.artisan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.hastashilpa.artisan.presentation.NavGraph
import com.hastashilpa.artisan.ui.theme.HastaShilpaTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HastaShilpaTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                
                Scaffold(
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(
                                icon = { Icon(painterResource(id = android.R.drawable.ic_menu_compass), contentDescription = "Home") },
                                label = { Text("Home") },
                                selected = currentRoute == "home",
                                onClick = { navController.navigate("home") }
                            )
                            NavigationBarItem(
                                icon = { Icon(painterResource(id = android.R.drawable.ic_menu_edit), contentDescription = "Tracker") },
                                label = { Text("Tracker") },
                                selected = currentRoute == "tracker",
                                onClick = { navController.navigate("tracker") }
                            )
                            NavigationBarItem(
                                icon = { Icon(painterResource(id = android.R.drawable.ic_menu_sort_by_size), contentDescription = "Marketplace") },
                                label = { Text("Marketplace") },
                                selected = currentRoute == "marketplace",
                                onClick = { navController.navigate("marketplace") }
                            )
                            NavigationBarItem(
                                icon = { Icon(painterResource(id = android.R.drawable.ic_menu_manage), contentDescription = "Settings") },
                                label = { Text("Settings") },
                                selected = currentRoute == "settings",
                                onClick = { navController.navigate("settings") }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        NavGraph(navController = navController)
                    }
                }
            }
        }
    }
}
