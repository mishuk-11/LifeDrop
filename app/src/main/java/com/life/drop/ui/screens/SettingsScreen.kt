package com.life.drop.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
//import com.life.drop.ui.navigation.Screen
import com.life.drop.viewmodel.AuthViewModel

// Placeholder function for toggling theme
fun toggleTheme(isDark: Boolean) {
    // This is a placeholder for your theme logic.
}

// --- NEW: Contributor Dialog Composable ---
@Composable
fun ContributorsDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("App Contributors") },
        text = {
            Column {
                Text(
                    "Developer:",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text("Inzamam Islam", style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(16.dp))

                Text(
                    "Team Contributors:",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text("- Antor Kanti Dey- 0222310005101095", style = MaterialTheme.typography.bodyMedium)
                Text("- Mohammad Saiful Alam - 0222310005101109", style = MaterialTheme.typography.bodyMedium)
                Text("Shahriar Alam - 0222310005101102", style = MaterialTheme.typography.bodyMedium)
                Text("Salma Najnin Saima - 0222310005101060", style = MaterialTheme.typography.bodyMedium)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("CLOSE")
            }
        }
    )
}
// ------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavController,
    authViewModel: AuthViewModel = hiltViewModel()
) {
    var isDarkMode by remember { mutableStateOf(false) }
    // State to control the visibility of the Contributor dialog
    var showContributorDialog by remember { mutableStateOf(false) }


    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("Settings") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // --- 1. Donor/Profile Section ---
            Text("Profile & Status", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))

            // Become a Donor Button
            SettingsRow(
                headline = "Complete Donor Profile",
                supportingText = "Add details to accept blood requests.",
                icon = Icons.Default.Edit,
                onClick = { navController.navigate(Screen.DonorSetup.route) }
            )
            Divider(Modifier.padding(vertical = 8.dp))

            // Edit Profile Details (NOW IMPLEMENTED)
            SettingsRow(
                headline = "Edit Contact/Address",
                supportingText = "Update phone number and address.",
                icon = Icons.Default.Edit,
                // FIX: Navigate to the new EditProfileScreen
                onClick = { navController.navigate(Screen.EditProfile.route) }
            )

            Spacer(Modifier.height(24.dp))

            // --- 2. App Preferences Section ---
            Text("Preferences", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))

            // Theme Toggle

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .clickable {
                        isDarkMode = !isDarkMode
                        toggleTheme(isDarkMode)
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Using the generic Settings icon for theme mode
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Theme",
                    modifier = Modifier.padding(end = 16.dp)
                )
                Column(Modifier.weight(1f)) {
                    Text("App Theme", style = MaterialTheme.typography.bodyLarge)
                    Text(if (isDarkMode) "Dark Mode" else "Light Mode", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
                Switch(
                    checked = isDarkMode,
                    onCheckedChange = {
                        isDarkMode = it
                        toggleTheme(it)
                    }
                )
            }

            // --- 3. About Section ---
            Spacer(Modifier.height(24.dp))
            Text("About", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))

            // Contributor/Developer Info
            SettingsRow(
                headline = "Contributors",
                // FIX: Updated supporting text to reflect top developer
                supportingText = "Developer: Inzamam Islam 0222310005101082",
                icon = Icons.Default.Info,
                onClick = { showContributorDialog = true } // Show dialog on click
            )

            Spacer(Modifier.height(32.dp))

            // --- 4. Sign Out Button ---
            Button(
                onClick = {
                    authViewModel.signOut()
                    // Navigate back to the login screen, clearing the entire back stack
                    navController.navigate(Screen.Login.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ExitToApp, contentDescription = "Sign Out")
                    Spacer(Modifier.width(8.dp))
                    Text("Sign Out")
                }
            }
        }
    }

    // Show the dialog if the state is true
    if (showContributorDialog) {
        ContributorsDialog(onDismiss = { showContributorDialog = false })
    }
}

// Reusable Composable for uniform setting rows
@Composable
fun SettingsRow(
    headline: String,
    supportingText: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = headline,
            modifier = Modifier.padding(end = 16.dp)
        )
        Column(Modifier.weight(1f)) {
            Text(headline, style = MaterialTheme.typography.bodyLarge)
            Text(supportingText, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }
        // Using ArrowForward icon for navigation indicator
        Icon(
            imageVector = Icons.Default.ArrowForward,
            contentDescription = null,
            modifier = Modifier.size(16.dp)
        )
    }
}
