package com.life.drop.model

import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class DonorProfile(
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val bloodType: String = "",
    val totalDonationCount: Int = 0, // Successfully donated bags (Donor Card stat)
    val totalRequestsSought: Int = 0, // Successfully received bags (Seeker Card stat)
    val nextDonationDate: Long = 0L,
    val address: String = ""
    // Add other profile fields here (address, etc.)
)
