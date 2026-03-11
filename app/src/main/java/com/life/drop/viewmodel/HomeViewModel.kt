package com.life.drop.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.util.Log
import com.life.drop.data.AuthRepository
import com.life.drop.data.RequestRepository
import com.life.drop.model.DonorProfile
import com.life.drop.model.BloodRequest
import com.life.drop.model.DonorAcceptance
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    val authRepository: AuthRepository,
    private val requestRepository: RequestRepository
) : ViewModel() {

    private val _donorProfile = MutableStateFlow<DonorProfile?>(null)
    val donorProfile: StateFlow<DonorProfile?> = _donorProfile

    private val _bloodRequests = MutableStateFlow<List<BloodRequest>>(emptyList())
    val bloodRequests: StateFlow<List<BloodRequest>> = _bloodRequests

    private val _seekingHistory = MutableStateFlow<List<BloodRequest>>(emptyList())
    val seekingHistory: StateFlow<List<BloodRequest>> = _seekingHistory

    init {
        fetchDonorProfileAndRequests()
    }

    fun fetchDonorProfile() {
        viewModelScope.launch {
            val userId = authRepository.auth.currentUser?.uid ?: return@launch
            val profile = authRepository.getDonorProfile(userId)
            _donorProfile.value = profile
        }
    }

    private fun fetchDonorProfileAndRequests() {
        viewModelScope.launch {
            val userId = authRepository.auth.currentUser?.uid ?: return@launch

            // 1. Fetch Profile on init
            fetchDonorProfile()

            // 2. Start streaming ALL requests
            requestRepository.getAllRequests()
                .collect { allRequests ->
                    val bloodType = _donorProfile.value?.bloodType ?: ""
                    val currentUserId = authRepository.auth.currentUser?.uid ?: return@collect

                    // Filter 1: Donor Feed
                    val feedRequests = allRequests.filter { request ->
                        request.bloodType == bloodType && request.status != "COMPLETED" &&
                                request.seekerId != currentUserId &&
                                request.acceptedDonors.none { acceptance -> acceptance.donorId == currentUserId }
                    }
                    _bloodRequests.value = feedRequests

                    // Filter 2: Seeking/Involved History
                    // CRITICAL FIX: Include requests where the current user is the seeker OR an accepted donor.
                    val history = allRequests.filter { request ->
                        // Is the user the seeker?
                        request.seekerId == currentUserId ||
                                // Has the user accepted a bag in this request?
                                request.acceptedDonors.any { acceptance -> acceptance.donorId == currentUserId }
                    }
                    _seekingHistory.value = history
                }
        }
    }

    fun acceptRequest(request: BloodRequest) {
        viewModelScope.launch {
            val user = authRepository.auth.currentUser
            val profile = donorProfile.value
            if (user == null || profile == null) return@launch

            val donorInfo = DonorAcceptance(
                donorId = user.uid,
                donorName = user.displayName ?: profile.name,
                donorContact = profile.phoneNumber
            )

            requestRepository.attemptAcceptRequest(request, donorInfo)
                .addOnFailureListener { e ->
                    Log.e("HomeViewModel", "Failed to accept request ${request.requestId}", e)
                }
        }
    }

    fun donorMarkDonated(requestId: String, donorId: String) {
        viewModelScope.launch {
            val request = _seekingHistory.value.find { it.requestId == requestId } ?: return@launch

            val updatedDonors = request.acceptedDonors.map { acceptance ->
                if (acceptance.donorId == donorId) {
                    acceptance.copy(donorStatus = "DONATED")
                } else {
                    acceptance
                }
            }

            val allDonatedAndReceived = updatedDonors.all {
                it.donorStatus == "DONATED" && it.seekerStatus == "RECEIVED"
            }

            val updates = mapOf<String, Any>(
                "acceptedDonors" to updatedDonors,
                "status" to if (allDonatedAndReceived) "COMPLETED" else request.status
            )

            requestRepository.updateRequest(requestId, updates)
                .addOnFailureListener { Log.e("HomeViewModel", "Failed to mark donated", it) }
        }
    }

    fun seekerMarkReceived(requestId: String, donorId: String) {
        viewModelScope.launch {
            val request = _seekingHistory.value.find { it.requestId == requestId } ?: return@launch
            val targetAcceptance = request.acceptedDonors.firstOrNull { it.donorId == donorId } ?: return@launch

            val updatedDonors = request.acceptedDonors.map { acceptance ->
                if (acceptance.donorId == donorId) {
                    acceptance.copy(seekerStatus = "RECEIVED")
                } else {
                    acceptance
                }
            }

            val bagsFullyConfirmed = updatedDonors.all {
                it.donorStatus == "DONATED" && it.seekerStatus == "RECEIVED"
            }

            val updates = mapOf<String, Any>(
                "acceptedDonors" to updatedDonors,
                "status" to if (bagsFullyConfirmed) "COMPLETED" else request.status
            )

            requestRepository.updateRequest(requestId, updates)
                .addOnSuccessListener {
                    // A. Update DONOR's count
                    if (targetAcceptance.donorStatus == "DONATED") {
                        requestRepository.updateDonorCounts(
                            userId = donorId,
                            isDonation = true,
                            isSeeking = false
                        )
                    }

                    // B. Update SEEKER's count
                    if (bagsFullyConfirmed) {
                        requestRepository.updateDonorCounts(
                            userId = request.seekerId,
                            isDonation = false,
                            isSeeking = true
                        )
                    }

                    // CRITICAL FIX: Refresh profile to update Donor Card display immediately after status update succeeds.
                    fetchDonorProfile()
                }
                .addOnFailureListener { Log.e("HomeViewModel", "Failed to mark received", it) }
        }
    }
}
