package com.life.drop.ui.navigation

import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.life.drop.ui.screens.MainAppScreen
import com.life.drop.ui.screens.LoginScreen
import com.life.drop.ui.screens.DonorSetupScreen
import com.life.drop.ui.screens.SplashScreen
import com.life.drop.viewmodel.AuthViewModel

// Note: The sealed class Screen is in its own file (Screen.kt)

@Composable
fun NavGraph(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel,
    googleSignInIntent: Intent,
    signInLauncher: ActivityResultLauncher<Intent>
) {
    // Define the start destination using the correct object route
    val startDestination = Screen.Splash.route // Evaluates to "splash_screen"

    NavHost(navController = navController, startDestination = startDestination) {

        // 1. SPLASH SCREEN
        composable(Screen.Splash.route) {
            SplashScreen(
                navController = navController,
                authViewModel = authViewModel
            )
        }

        // 2. LOGIN SCREEN (Passed the required navigation lambda)
        composable(Screen.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                googleSignInIntent = googleSignInIntent,
                signInLauncher = signInLauncher,
                navigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        // 3. HOME SCREEN (CRITICAL FIX: Calls the MainAppScreen shell)
        composable(Screen.Home.route) {
            MainAppScreen(rootNavController = navController)
        }

        // 4. DONOR SETUP SCREEN
        composable(Screen.DonorSetup.route) {
            DonorSetupScreen(navController = navController)
        }

        // Note: All other screens (Requests, MySeeking, DonorCard, Settings)
        // are navigated to via the MainAppScreen (Bottom Navigation)
    }
}