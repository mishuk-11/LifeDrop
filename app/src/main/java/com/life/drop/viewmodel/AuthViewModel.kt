package com.life.drop.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.util.Log
import com.life.drop.data.AuthRepository
import com.life.drop.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.life.drop.model.DonorProfile
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import com.life.drop.data.User

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val firebaseAuth: FirebaseAuth,
    private val firebaseFirestore: FirebaseFirestore
) : ViewModel() {

    private val _signInState = MutableStateFlow<Resource<User>?>(null)
    val signInState: StateFlow<Resource<User>?> = _signInState

    val currentUser = authRepository.currentUser

    private val _saveProfileEvent = MutableSharedFlow<Boolean>()
    val saveProfileEvent: SharedFlow<Boolean> = _saveProfileEvent

    // NEW: Event flow for profile update status
    private val _updateProfileEvent = MutableSharedFlow<Boolean>()
    val updateProfileEvent: SharedFlow<Boolean> = _updateProfileEvent


    fun handleSignInResult(idToken: String) {
        _signInState.value = Resource.Loading()
        viewModelScope.launch(Dispatchers.IO) {
            _signInState.value = authRepository.signInWithGoogle(idToken)
        }
    }

    fun isUserLoggedIn(): Boolean {
        return authRepository.isUserLoggedIn()
    }

    fun resetSignInState() {
        _signInState.value = null
    }

    fun signOut() {
        authRepository.signOut()
    }

    /**
     * CRITICAL FIX: Modified to accept individual fields and use the safe update
     * method (AuthRepository.updateProfileFields), preventing the overwrite of stats
     * by DonorProfile's default zero values.
     */
    fun saveDonorProfile(phoneNumber: String, bloodType: String) {
        viewModelScope.launch {
            val user = firebaseAuth.currentUser
            val userId = user?.uid ?: run {
                Log.e("AuthViewModel", "User ID not found during profile save.")
                return@launch
            }

            // The data required for initial profile creation or update.
            // Note: Stats fields (counts, nextDonationDate) are intentionally omitted
            // so SetOptions.merge() preserves them.
            val updates = mapOf<String, Any>(
                "phoneNumber" to phoneNumber,
                "bloodType" to bloodType,
                "name" to (user?.displayName ?: "Donor"),
                "email" to (user?.email ?: ""),
                "address" to "" // Initialize address if it doesn't exist
            )

            // Use the generic update function which relies on SetOptions.merge()
            authRepository.updateProfileFields(userId, updates)
                .addOnSuccessListener {
                    viewModelScope.launch {
                        _saveProfileEvent.emit(true)
                    }
                }
                .addOnFailureListener { e ->
                    Log.e("AuthViewModel", "Error saving donor profile", e)
                    viewModelScope.launch {
                        _saveProfileEvent.emit(false)
                    }
                }
        }
    }

    // NEW: Function to handle profile updates
    fun updateDonorProfile(phoneNumber: String, address: String) {
        viewModelScope.launch {
            val userId = firebaseAuth.currentUser?.uid ?: run {
                Log.e("AuthViewModel", "User ID not found during profile update.")
                viewModelScope.launch { _updateProfileEvent.emit(false) }
                return@launch
            }

            val updates = mapOf(
                "phoneNumber" to phoneNumber,
                "address" to address
            )

            authRepository.updateProfileFields(userId, updates)
                .addOnSuccessListener {
                    // Update successful: emit true
                    viewModelScope.launch {
                        _updateProfileEvent.emit(true)
                    }
                }
                .addOnFailureListener { e ->
                    Log.e("AuthViewModel", "Error updating donor profile fields", e)
                    // Update failed: emit false
                    viewModelScope.launch {
                        _updateProfileEvent.emit(false)
                    }
                }
        }
    }
}