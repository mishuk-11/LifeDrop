package com.life.drop.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.life.drop.viewmodel.AuthViewModel
import com.life.drop.viewmodel.HomeViewModel
import android.widget.Toast

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    navController: NavController,
    authViewModel: AuthViewModel = hiltViewModel(),
    homeViewModel: HomeViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    // Collect the donor profile state
    val donorProfile by homeViewModel.donorProfile.collectAsState()

    // We move local state initialization *inside* the null check below.

    var isLoading by remember { mutableStateOf(false) }

    // CRITICAL FIX 1: Ensure the latest profile is fetched when entering this screen.
    // The key is Unit, so it runs once on composition.
    LaunchedEffect(Unit) {
        homeViewModel.fetchDonorProfile()
    }

    // CRITICAL FIX 2: Handle Update Status Feedback
    LaunchedEffect(authViewModel) {
        authViewModel.updateProfileEvent.collect { success ->
            isLoading = false
            if (success) {
                // Display success message and force data refresh
                Toast.makeText(context, "Profile updated successfully!", Toast.LENGTH_SHORT).show()
                homeViewModel.fetchDonorProfile()
                navController.popBackStack()
            } else {
                Toast.makeText(context, "Failed to update profile. Check console for details.", Toast.LENGTH_LONG).show()
            }
        }
    }


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Profile Details") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        // Check if the profile data is still loading
        if (donorProfile == null) {
            Box(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                // Show a proper loading indicator
                CircularProgressIndicator()
            }
        } else {
            // FIX: Initialize local state *ONLY* when donorProfile is not null.
            // This prevents crashes related to accessing null data during initial composition.
            var phone by remember(donorProfile) { mutableStateOf(donorProfile!!.phoneNumber) }
            var address by remember(donorProfile) { mutableStateOf(donorProfile!!.address) }

            // Profile data is available, render the form
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Update your contact information and address.",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Phone Number Field
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(16.dp))

                // Address Field
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Address (Street, City, Postal Code)") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(32.dp))

                Button(
                    onClick = {
                        isLoading = true
                        authViewModel.updateDonorProfile(phone, address)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading && phone.isNotBlank() && address.isNotBlank()
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                    } else {
                        Text("Save Changes")
                    }
                }
            }
        }
    }
}
