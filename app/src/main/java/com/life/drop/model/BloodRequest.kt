package com.life.drop.model

import com.google.firebase.database.IgnoreExtraProperties

// Data class to track one bag accepted by one donor
// Includes donor's contact info for the seeker, and dual status tracking
@IgnoreExtraProperties
data class DonorAcceptance(
    val donorId: String = "",
    val donorName: String = "",
    val donorContact: String = "", // Used by seeker to contact donor
    val acceptedTimestamp: Long = System.currentTimeMillis(),
    val donorStatus: String = "ACCEPTED", // Status flow: ACCEPTED -> DONATED
    val seekerStatus: String = "PENDING_RECEIVE" // Status flow: PENDING_RECEIVE -> RECEIVED
)

// Main request data structure
@IgnoreExtraProperties
data class BloodRequest(
    val requestId: String = "",
    val seekerId: String = "",
    val seekerName: String = "",
    val seekerContact: String = "",
    val location: String = "",
    val bloodType: String = "",
    val requiredQuantity: Int = 1, // Total bags needed (max 2 bags at the time of seeking)
    val neededTimestamp: Long = System.currentTimeMillis(),
    val status: String = "PENDING", // PENDING, FULFILLED (all bags accepted), COMPLETED (all bags received/donated), CANCELLED

    // List to track individual donor acceptances (1 entry = 1 bag)
    val acceptedDonors: List<DonorAcceptance> = emptyList()
)
