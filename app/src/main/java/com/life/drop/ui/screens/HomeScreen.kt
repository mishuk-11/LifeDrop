package com.life.drop.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.life.drop.model.BloodRequest
import com.life.drop.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestFeedPost(
    request: BloodRequest,
    onAccept: (BloodRequest) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                // FIX 1: Change 'bagQuantity' to 'requiredQuantity'
                text = "Blood Type: ${request.bloodType} (${request.requiredQuantity} Bags)",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Needed at: ${request.location}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Seeker: ${request.seekerName}",
                style = MaterialTheme.typography.bodySmall
            )

            Spacer(Modifier.height(8.dp))

            Button(onClick = { onAccept(request) }) {
                Text("Accept Request")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BloodRequestFeedScreen(
    navController: NavController,
    homeViewModel: HomeViewModel = hiltViewModel()
) {
    val requests by homeViewModel.bloodRequests.collectAsState()
    val donorProfile by homeViewModel.donorProfile.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Blood Requests (${donorProfile?.bloodType ?: "Loading..."})") }
            )
        }
    ) { padding ->
        Column(modifier = Modifier
            .padding(padding)
            .fillMaxSize()
            .padding(horizontal = 8.dp)
        ) {
            if (requests.isEmpty()) {
                Text(
                    text = "No matching requests right now for ${donorProfile?.bloodType ?: "your blood type"}.",
                    modifier = Modifier
                        .padding(24.dp)
                        .align(Alignment.CenterHorizontally)
                )
            } else {
                LazyColumn(contentPadding = PaddingValues(top = 8.dp)) {
                    items(requests) { request ->
                        RequestFeedPost(
                            request = request,
                            onAccept = { acceptedRequest: BloodRequest ->
                                homeViewModel.acceptRequest(acceptedRequest)
                            }
                        )
                    }
                }
            }
        }
    }
}
