package com.life.drop.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseUser
import com.life.drop.model.DonorProfile
import com.life.drop.viewmodel.AuthViewModel
//import com.life.drop.ui.navigation.Screen
import androidx.compose.runtime.collectAsState
import kotlinx.coroutines.flow.StateFlow
import androidx.compose.material3.ExperimentalMaterial3Api // Required for ExposedDropdownMenuBox

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DonorSetupScreen(
    authViewModel: AuthViewModel = hiltViewModel(),
    navController: NavController
) {
    // 1. User State and Input Fields
    val currentUserFlow = authViewModel.currentUser as StateFlow<FirebaseUser?>
    val userState = currentUserFlow.collectAsState(initial = null)
    val focusManager = LocalFocusManager.current

    var phone by remember { mutableStateOf("") }

    // Blood Type Selection State
    val bloodTypes = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")
    var bloodType by remember { mutableStateOf(bloodTypes.first()) }
    var isExpanded by remember { mutableStateOf(false) }

    // Logic for profile submission (reused by button and keyboard action)
    val submitProfile: () -> Unit = {
        val user = userState.value

        if (user != null) {
            // CRITICAL FIX: Pass only the user-editable fields to the ViewModel
            authViewModel.saveDonorProfile(
                phoneNumber = phone,
                bloodType = bloodType
            )
            focusManager.clearFocus() // Dismiss keyboard after submission attempt
        }
    }


    // 2. CRITICAL: LaunchedEffect observes the ViewModel event before navigating.
    LaunchedEffect(Unit) {
        authViewModel.saveProfileEvent.collect { success ->
            if (success) {
                // FIX 1: Simply pop back to the previous screen (Home, or Settings if editing)
                navController.popBackStack()
            } else {
                // Handle failure (e.g., show a Toast or Log the error)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Complete Your Donor Profile", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(32.dp))

        // Phone Number Field
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Phone Number") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Done // FIX 2a: Set IME action to Done
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    submitProfile() // FIX 2b: Call submission logic on 'Done' press
                }
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        // Blood Type Selection Dropdown
        ExposedDropdownMenuBox(
            expanded = isExpanded,
            onExpandedChange = { isExpanded = !isExpanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                modifier = Modifier.menuAnchor(),
                readOnly = true,
                value = bloodType,
                onValueChange = {},
                label = { Text("Blood Type") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isExpanded) },
                colors = ExposedDropdownMenuDefaults.textFieldColors(),
                singleLine = true
            )
            ExposedDropdownMenu(
                expanded = isExpanded,
                onDismissRequest = { isExpanded = false }
            ) {
                bloodTypes.forEach { selectionOption ->
                    DropdownMenuItem(
                        text = { Text(selectionOption) },
                        onClick = {
                            bloodType = selectionOption
                            isExpanded = false
                        },
                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Button now uses the common submission logic
        Button(
            onClick = submitProfile,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Become a Donor")
        }
    }
}