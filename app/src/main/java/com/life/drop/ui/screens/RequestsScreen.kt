package com.life.drop.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseUser
import com.life.drop.model.BloodRequest
import com.life.drop.viewmodel.AuthViewModel
import com.life.drop.viewmodel.RequestViewModel
//import com.life.drop.ui.navigation.Screen
import kotlinx.coroutines.flow.StateFlow
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestsScreen(
    navController: NavController,
    authViewModel: AuthViewModel = hiltViewModel(),
    requestViewModel: RequestViewModel = hiltViewModel()
) {
    // 1. Observe User State
    val currentUserFlow = authViewModel.currentUser as StateFlow<FirebaseUser?>
    val userState by currentUserFlow.collectAsState(initial = null) // Collect as State here

    val context = LocalContext.current

    // --- Form State ---
    // CRITICAL FIX: Ensure userState is handled safely.
    val initialContact = remember(userState) {
        // FirebaseUser.phoneNumber is often null for social sign-ins. Initialize to empty.
        userState?.phoneNumber ?: ""
    }

    var seekerName by remember { mutableStateOf(userState?.displayName ?: "") }
    var location by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf(initialContact) }
    var bagQuantity by remember { mutableStateOf("1") }

    // --- Blood Type Dropdown State ---
    val bloodTypes = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")
    var bloodType by remember { mutableStateOf(bloodTypes.first()) }
    var isExpanded by remember { mutableStateOf(false) }

    // --- Date/Time Picker State ---
    val defaultTimestamp = remember { Date().time + TimeUnit.HOURS.toMillis(4) }
    var neededTimestamp by remember { mutableStateOf(defaultTimestamp) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val dateFormat = remember { SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()) }

    // Handle submission status feedback
    LaunchedEffect(Unit) {
        requestViewModel.submissionStatus.collect { success ->
            if (success) {
                Toast.makeText(context, "Request submitted successfully! Matching donors notified.", Toast.LENGTH_LONG).show()

                navController.popBackStack(
                    route = Screen.Requests.route,
                    inclusive = true
                )
                navController.navigate(Screen.Home.route)
            } else {
                Toast.makeText(context, "Submission failed. Please try again.", Toast.LENGTH_LONG).show()
            }
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Seek Blood") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Request Blood Donation", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(16.dp))

            // Name Field
            OutlinedTextField(
                value = seekerName,
                onValueChange = { seekerName = it },
                label = { Text("Your Name") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))

            // Location Field
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location for Donation") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))

            // Contact Number Field
            OutlinedTextField(
                value = contact,
                onValueChange = { contact = it },
                label = { Text("Contact Number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))

            // Blood Type Dropdown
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
                            }
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))

            // Bag Quantity Field
            OutlinedTextField(
                value = bagQuantity,
                // Only allow number input
                onValueChange = { newValue ->
                    if (newValue.isEmpty() || newValue.toIntOrNull() != null) bagQuantity = newValue
                },
                label = { Text("Bag Quantity") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))

            // --- Date Picker Button ---
            OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.DateRange, contentDescription = "Select Date")
                Spacer(Modifier.width(8.dp))
                Text("Needed By: ${dateFormat.format(Date(neededTimestamp))}")
            }
            Spacer(Modifier.height(24.dp))

            // --- Submission Button ---
            Button(
                onClick = {
                    val user = userState // Safely use the collected state
                    val quantity = bagQuantity.toIntOrNull()

                    // CRITICAL: Check for essential nulls and validation before proceeding
                    if (user != null && quantity != null && quantity > 0 && seekerName.isNotBlank() && location.isNotBlank() && contact.isNotBlank()) {
                        val request = BloodRequest(
                            seekerId = user.uid,
                            seekerName = seekerName,
                            seekerContact = contact,
                            location = location,
                            bloodType = bloodType,
                            requiredQuantity = quantity, // Use the safely converted Int
                            neededTimestamp = neededTimestamp
                        )
                        requestViewModel.submitBloodRequest(request)
                    } else {
                        // Handle invalid state gracefully instead of crashing
                        Toast.makeText(context, "Please fill all fields correctly, including a valid bag quantity.", Toast.LENGTH_LONG).show()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                // Enable button based on minimal validation
                enabled = userState != null && seekerName.isNotBlank() && location.isNotBlank() && contact.isNotBlank() && bagQuantity.toIntOrNull() ?: 0 > 0
            ) {
                Text("Submit Request")
            }
        }
    }

    // =======================================================================
    // Date and Time Picker Dialogs (Rest of the screen code remains the same)
    // =======================================================================

    val currentCalendar = remember { Calendar.getInstance().apply { timeInMillis = neededTimestamp } }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = neededTimestamp
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDatePicker = false
                        datePickerState.selectedDateMillis?.let { newDateMillis ->
                            currentCalendar.timeInMillis = newDateMillis
                            neededTimestamp = currentCalendar.timeInMillis
                            showTimePicker = true
                        }
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = currentCalendar.get(Calendar.HOUR_OF_DAY),
            initialMinute = currentCalendar.get(Calendar.MINUTE)
        )

        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Select Time") },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showTimePicker = false
                        currentCalendar.set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                        currentCalendar.set(Calendar.MINUTE, timePickerState.minute)
                        neededTimestamp = currentCalendar.timeInMillis
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
