package com.life.drop.data

import com.google.android.gms.tasks.Task
import com.google.firebase.database.*
import com.life.drop.model.BloodRequest
import com.life.drop.model.DonorAcceptance
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import java.util.Calendar // Import for date manipulation

@Singleton
class RequestRepository @Inject constructor(
    private val database: FirebaseDatabase,
    private val firestore: FirebaseFirestore
) {
    private val requestsRef = database.getReference("blood_requests")
    private val firestoreProfileCollection = firestore.collection("profiles")

    fun submitRequest(request: BloodRequest): Task<Void> {
        val key = requestsRef.push().key ?: throw Exception("Could not generate unique key")
        val requestWithKey = request.copy(requestId = key)
        return requestsRef.child(key).setValue(requestWithKey)
    }

    fun getAllRequests(): Flow<List<BloodRequest>> = callbackFlow {
        val listener = requestsRef
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val requests = snapshot.children.mapNotNull {
                        it.getValue(BloodRequest::class.java)
                    }
                    trySend(requests).isSuccess
                }

                override fun onCancelled(error: DatabaseError) {
                    close(error.toException())
                }
            })

        awaitClose { requestsRef.removeEventListener(listener) }
    }


    fun attemptAcceptRequest(
        request: BloodRequest,
        donorInfo: DonorAcceptance
    ): Task<Void> {
        // Create the new list by appending the accepted donor (1 entry = 1 bag)
        val updatedDonors = request.acceptedDonors + donorInfo

        // Check if the required quantity is now met
        val newStatus = if (updatedDonors.size >= request.requiredQuantity) {
            "FULFILLED" // Fully matched, waiting for donation/receipt
        } else {
            "PENDING" // Still needs more bags
        }

        val updates = mapOf<String, Any>(
            "acceptedDonors" to updatedDonors,
            "status" to newStatus
        )

        return requestsRef.child(request.requestId).updateChildren(updates)
    }

    fun updateRequest(requestId: String, updates: Map<String, Any>): Task<Void> {
        return requestsRef.child(requestId).updateChildren(updates)
    }

    // UPDATED: Now calculates and sets the next donation date (4 months out) for the donor.
    fun updateDonorCounts(userId: String, isDonation: Boolean, isSeeking: Boolean): Task<Void> {
        val updates = mutableMapOf<String, Any>()

        if (isDonation) {
            // 1. Increment total donation count
            updates["totalDonationCount"] = FieldValue.increment(1)

            // 2. Calculate next donation date (current time + 4 months)
            val nextDonationCalendar = Calendar.getInstance().apply {
                add(Calendar.MONTH, 4)
            }
            // Store the timestamp in milliseconds
            updates["nextDonationDate"] = nextDonationCalendar.timeInMillis
        }
        if (isSeeking) {
            updates["totalRequestsSought"] = FieldValue.increment(1)
        }

        if (updates.isNotEmpty()) {
            return firestoreProfileCollection.document(userId).update(updates)
        } else {
            return com.google.android.gms.tasks.Tasks.forResult(null)
        }
    }
}
