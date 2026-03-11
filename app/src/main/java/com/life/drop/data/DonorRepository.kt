package com.life.drop.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton
import com.google.firebase.database.*
/**
 * Manages operations for the Firebase Realtime Database (for Donor data).
 */
@Singleton
class DonorRepository @Inject constructor(
    private val database: FirebaseDatabase
) {
    private val donorsRef: DatabaseReference by lazy {
        database.getReference("donors")
    }

    // Writes a new donor to the database
    fun addDonor(donor: Donor) {
        val key = donorsRef.push().key ?: return
        val donorWithId = donor.copy(id = key)
        donorsRef.child(key).setValue(donorWithId)
    }

    // Fetches all donors as a Flow, which emits updates in real-time
    fun getAllDonors(): Flow<List<Donor>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val donors = snapshot.children.mapNotNull {
                    it.getValue(Donor::class.java)
                }
                trySend(donors)
            }

            override fun onCancelled(error: DatabaseError) {
                // Handle error
                close(error.toException())
            }
        }

        donorsRef.addValueEventListener(listener)
        awaitClose { donorsRef.removeEventListener(listener) }
    }
}