package com.life.drop.di // CRITICAL FIX: Ensure the package declaration is present.

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.database.FirebaseDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth {
        return FirebaseAuth.getInstance()
    }

    // CRITICAL: Provides the FirebaseFirestore binding needed for profile count updates
    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore {
        return FirebaseFirestore.getInstance()
    }

    @Provides
    @Singleton
    fun provideFirebaseDatabase(): FirebaseDatabase {
        // NOTE: Ensure your correct Realtime Database URL is here
        return FirebaseDatabase.getInstance("https://lifedrop-4d23d-default-rtdb.asia-southeast1.firebasedatabase.app/")
    }
}
