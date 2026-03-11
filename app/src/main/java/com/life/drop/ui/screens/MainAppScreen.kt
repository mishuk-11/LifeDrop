package com.life.drop.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search // Using search for requests or list for history
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.currentBackStackEntryAsState
//import com.life.drop.ui.navigation.Screen as NavScreen
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.compose.foundation.layout.padding

// Define the destinations for the Bottom Nav Bar
sealed class BottomNavItem(
    val route: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val label: String
) {
    object Home : BottomNavItem(Screen.Home.route, Icons.Default.Home, "Donors")
    object Requests : BottomNavItem(Screen.Requests.route, Icons.Default.Search, "Seek Blood") // Request creation
    object MySeeking : BottomNavItem(Screen.MySeeking.route, Icons.Default.List, "My Seeking") // Seeking History
    object DonorCard : BottomNavItem(Screen.DonorCard.route, Icons.Default.Person, "My Card")
    object Settings : BottomNavItem(Screen.Settings.route, Icons.Default.Settings, "Settings")
}

val bottomNavItems = listOf(
    BottomNavItem.Home,
    BottomNavItem.Requests,
    BottomNavItem.MySeeking, // Added to bottom nav
    BottomNavItem.DonorCard,
    BottomNavItem.Settings
)

@OptIn(ExperimentalMaterial3Api::class) // Needed for NavHost/Scaffold compatibility
@Composable
fun MainAppScreen(rootNavController: NavController) {
    // The NavController for the content INSIDE the bottom navigation shell
    val bottomNavController = rememberNavController()

    Scaffold(
        bottomBar = { BottomBar(bottomNavController = bottomNavController) }
    ) { padding ->
        // This NavHost manages the content of the bottom navigation tabs
        NavHost(
            navController = bottomNavController,
            startDestination = BottomNavItem.Home.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(BottomNavItem.Home.route) {
                BloodRequestFeedScreen(navController = rootNavController)
            }

            composable(BottomNavItem.Requests.route) {
                RequestsScreen(navController = rootNavController)
            }

            composable(BottomNavItem.MySeeking.route) {
                MySeekingScreen(navController = rootNavController) // NEW
            }

            composable(BottomNavItem.DonorCard.route) {
                DonorCardScreen(navController = rootNavController)
            }

            composable(BottomNavItem.Settings.route) {
                SettingsScreen(navController = rootNavController)
            }
        }
    }
}

@Composable
fun BottomBar(bottomNavController: NavController) {
    NavigationBar {
        val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        bottomNavItems.forEach { item ->
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) },
                selected = currentRoute == item.route,
                onClick = {
                    bottomNavController.navigate(item.route) {
                        popUpTo(bottomNavController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}
