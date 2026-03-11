package com.life.drop.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
//import com.life.drop.ui.navigation.Screen
import com.life.drop.viewmodel.AuthViewModel

@Composable
fun SplashScreen(
    navController: NavController,
    authViewModel: AuthViewModel
) {
    // 1. Use LaunchedEffect to run asynchronous logic once when the screen appears.
    LaunchedEffect(key1 = true) {
        // Wait a small amount of time (optional, for branding)
        // delay(1000L)

        // 2. Check login state
        val destination = if (authViewModel.isUserLoggedIn()) {
            Screen.Home.route
        } else {
            Screen.Login.route
        }

        // 3. Navigate to the final destination, clearing the splash screen from the stack
        navController.navigate(destination) {
            popUpTo(Screen.Splash.route) { inclusive = true }
        }
    }

    // 4. Display a simple loading indicator while the check runs.
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Display app name or a loading spinner
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
    }
}