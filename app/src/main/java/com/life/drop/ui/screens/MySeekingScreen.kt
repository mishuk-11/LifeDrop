package com.life.drop.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.life.drop.model.BloodRequest
import com.life.drop.model.DonorAcceptance
import com.life.drop.viewmodel.HomeViewModel
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MySeekingScreen(
    navController: NavController,
    homeViewModel: HomeViewModel = hiltViewModel()
) {
    // Observe the seeking history stream from the ViewModel
    val seekingHistory by homeViewModel.seekingHistory.collectAsState()
    val userId = homeViewModel.authRepository.auth.currentUser?.uid ?: return

    // Calculate unfulfilled bags needed
    val totalUnfulfilled = seekingHistory.sumOf { req ->
        req.requiredQuantity - req.acceptedDonors.size
    }

    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("My Seeking History") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 8.dp)
        ) {
            Text(
                text = "Total Bags Still Needed: $totalUnfulfilled",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(16.dp).align(Alignment.CenterHorizontally)
            )

            if (seekingHistory.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("You have no active or historical blood requests.")
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp)) {
                    items(seekingHistory.sortedByDescending { it.neededTimestamp }) { request ->
                        // Pass current userId for detailed role checking inside the card
                        SeekerRequestCard(request = request, homeViewModel = homeViewModel, currentUserId = userId)
                    }
                }
            }
        }
    }
}

// Composable for a single seeker's request card
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeekerRequestCard(
    request: BloodRequest,
    homeViewModel: HomeViewModel,
    currentUserId: String
) {
    Card(modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 8.dp)
        .clickable { /* Expand details */ }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            val neededDateFormat = remember { SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()) }

            Text(
                "Request ID: ${request.requestId.substring(0, 8)}...",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
            Text(
                "Needed: ${request.bloodType} (${request.requiredQuantity} bags)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                "Location: ${request.location} | By: ${neededDateFormat.format(Date(request.neededTimestamp))}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                "Overall Status: ${request.status}",
                style = MaterialTheme.typography.bodyMedium,
                color = when(request.status) {
                    "PENDING" -> Color(0xFFFFA000)
                    "FULFILLED" -> Color(0xFF388E3C)
                    "COMPLETED" -> Color(0xFF0288D1)
                    else -> Color.Gray
                }
            )

            Spacer(Modifier.height(12.dp))

            // Donor Details (Accepted Bags)
            Text("Accepted Bags (${request.acceptedDonors.size}/${request.requiredQuantity}):", style = MaterialTheme.typography.titleSmall)

            request.acceptedDonors.forEach { acceptance ->
                DonorAcceptanceRow(acceptance = acceptance, request = request, homeViewModel = homeViewModel, currentUserId = currentUserId)
            }
        }
    }
}

// Composable for an individual accepted bag/donor status
@Composable
fun DonorAcceptanceRow(
    acceptance: DonorAcceptance,
    request: BloodRequest,
    homeViewModel: HomeViewModel,
    currentUserId: String
) {
    val context = LocalContext.current
    val isDonorInThisRow = currentUserId == acceptance.donorId
    val isSeeker = currentUserId == request.seekerId

    val statusText = if (isDonorInThisRow) {
        acceptance.donorStatus
    } else if (isSeeker) {
        acceptance.seekerStatus
    } else {
        "N/A"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp, top = 4.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left side: Donor Info and Status
        Column(Modifier.weight(1f)) {
            Text(
                text = if (isDonorInThisRow) "You accepted this bag" else "Donor: ${acceptance.donorName}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isDonorInThisRow) FontWeight.Bold else FontWeight.Normal
            )
            Text(
                text = "Status: $statusText",
                style = MaterialTheme.typography.bodySmall,
                color = if (statusText == "RECEIVED" || statusText == "DONATED") Color(0xFF388E3C) else Color(0xFFE57373)
            )
        }

        // Right side: Actions container
        Row(
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Action for the DONOR
            if (isDonorInThisRow && acceptance.donorStatus == "ACCEPTED") {
                Button(
                    onClick = {
                        homeViewModel.donorMarkDonated(request.requestId, acceptance.donorId)
                        Toast.makeText(context, "Marked as Donated!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.width(120.dp),
                    contentPadding = PaddingValues(4.dp)
                ) {
                    Text("Mark Donated", style = MaterialTheme.typography.labelSmall)
                }
            }

            // 2. Action for the SEEKER (Mark Received)
            val showSeekerReceiveButton = isSeeker &&
                    acceptance.donorStatus == "DONATED" &&
                    acceptance.seekerStatus == "PENDING_RECEIVE"

            if (showSeekerReceiveButton) {
                Button(
                    onClick = {
                        homeViewModel.seekerMarkReceived(request.requestId, acceptance.donorId)
                        Toast.makeText(context, "Marked as Received! Donor profile updated.", Toast.LENGTH_LONG).show()
                    },
                    modifier = Modifier.width(120.dp),
                    contentPadding = PaddingValues(4.dp)
                ) {
                    Text("Mark Received", style = MaterialTheme.typography.labelSmall)
                }
            }

            // 3. Contact Button (Always show for the Seeker if status is ACCEPTED or DONATED, and not RECEIVED)
            val showContactButton = isSeeker && acceptance.seekerStatus != "RECEIVED"

            if (showContactButton) {
                Spacer(Modifier.width(8.dp))
                IconButton(onClick = {
                    Toast.makeText(context, "Contact: ${acceptance.donorContact}", Toast.LENGTH_LONG).show()
                }) {
                    Icon(Icons.Default.Info, contentDescription = "Contact Donor")
                }
            }
        }
    }
}
