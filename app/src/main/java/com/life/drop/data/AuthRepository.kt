package com.life.drop.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.life.drop.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton
import com.google.android.gms.tasks.Task
import com.life.drop.model.DonorProfile
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.SetOptions
import android.util.Log

/**
 * Manages operations for Firebase Authentication and DonorProfile data storage (Firestore).
 */

@Singleton
class AuthRepository @Inject constructor(
    // Exposed for HomeViewModel and other repositories to access current user data
    val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    // Current user status exposed as a StateFlow
    private val _currentUser = MutableStateFlow<FirebaseUser?> (auth.currentUser)
    val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

    /**
     * Fetches the DonorProfile document from Firestore for a given user ID.
     */
    suspend fun getDonorProfile(userId: String): DonorProfile? {
        return try {
            firestore.collection("profiles")
                .document(userId)
                .get()
                .await()
                .toObject(DonorProfile::class.java)
        } catch (e: Exception) {
            // Log error
            Log.e("AuthRepository", "Error fetching donor profile for userId: $userId", e)
            null
        }
    }

    /**
     * Authenticates with Firebase using a Google ID token.
     */
    suspend fun signInWithGoogle(idToken: String): Resource<User> {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = auth.signInWithCredential(credential).await()
            val firebaseUser = result.user

            val user = firebaseUser?.let {
                User(it.uid, it.displayName, it.email)
            } ?: throw IllegalStateException("Firebase User is null after sign in.")

            // Update the internal StateFlow
            _currentUser.value = firebaseUser
            Resource.Success(user)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "An unknown error occurred during Google Sign-In.")
        }
    }

    /**
     * Checks if a user is currently logged in.
     */
    fun isUserLoggedIn(): Boolean {
        return auth.currentUser != null
    }

    /**
     * Signs the current user out.
     */
    fun signOut() {
        auth.signOut()
        _currentUser.value = null
    }

    /**
     * Updates specific profile fields (like phone number and address) using SetOptions.merge().
     * This is used for both initial setup (via AuthViewModel) and profile editing.
     */
    fun updateProfileFields(userId: String, updates: Map<String, Any>): Task<Void> {
        // Use SetOptions.merge() to ensure we only update the specified fields
        // and preserve existing statistics (totalDonationCount, nextDonationDate, etc.)
        return firestore.collection("profiles")
            .document(userId)
            .set(updates, SetOptions.merge())
    }
}