package com.life.drop.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.life.drop.viewmodel.HomeViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

// --- Donor Rank Logic ---
fun getDonorRank(count: Int): String {
    return when {
        count >= 15 -> "Diamond"
        count >= 8 -> "Gold"
        count >= 4 -> "Silver"
        count >= 1 -> "Bronze"
        else -> "No Tier"
    }
}

// Helper Composable for Statistic Items
@Composable
fun StatItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        Icon(icon, contentDescription = label, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(text = "$label: ", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
        Text(text = value, style = MaterialTheme.typography.bodyMedium)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DonorCardScreen(
    navController: NavController,
    homeViewModel: HomeViewModel = hiltViewModel()
) {
    // CRITICAL FIX: Use LaunchedEffect(true) to trigger a refresh every time this Composable is shown
    // This ensures the latest data, including updated totalRequestsSought, is fetched.
    LaunchedEffect(true) {
        homeViewModel.fetchDonorProfile()
    }

    // 1. Fetch Profile Data
    val donorProfile by homeViewModel.donorProfile.collectAsState()

    val profile = donorProfile
    val user = homeViewModel.authRepository.auth.currentUser

    val nextDonationDate = profile?.nextDonationDate?.let {
        SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(it))
    } ?: "N/A"

    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("My Donor Card") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (profile == null) {
                // Display loading state
                Card(modifier = Modifier.fillMaxWidth().height(200.dp)) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Loading Donor Profile...", style = MaterialTheme.typography.titleMedium)
                    }
                }
            } else {
                // --- Donor Card UI ---
                Card(
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {

                        // 2. Photo and Name (Top Section)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Fetch Google Profile Picture using Coil
                            AsyncImage(
                                model = user?.photoUrl ?: "",
                                contentDescription = "Donor Photo",
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(Modifier.width(16.dp))
                            Column {
                                Text(profile.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                                Text(profile.email, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            }
                        }

                        Divider(Modifier.padding(vertical = 16.dp))

                        // 3. Core Stats Section
                        StatItem(Icons.Default.LocationOn, "Address (Placeholder)", "City, Country")
                        StatItem(Icons.Default.LocationOn, "Blood Group", profile.bloodType)
                        StatItem(Icons.Default.Person, "Phone", profile.phoneNumber)

                        Divider(Modifier.padding(vertical = 16.dp))

                        // 4. Donation/Tier/Date Stats

                        // Rank
                        val currentRank = getDonorRank(profile.totalDonationCount)
                        StatItem(
                            icon = Icons.Default.DateRange,
                            label = "Current Tier",
                            value = currentRank
                        )

                        // Total Donations
                        StatItem(
                            icon = Icons.Default.LocationOn,
                            label = "Total Donations",
                            value = profile.totalDonationCount.toString()
                        )

                        // Seeking Count (Total bags successfully received by this user)
                        StatItem(
                            icon = Icons.Default.Person,
                            label = "Total Bags Received",
                            value = profile.totalRequestsSought.toString() // This value is now refreshed
                        )

                        Divider(Modifier.padding(vertical = 16.dp))

                        // Next Donation Date
                        StatItem(
                            icon = Icons.Default.DateRange,
                            label = "Next Donation",
                            value = nextDonationDate
                        )
                    }
                }
            }
        }
    }
}
