package com.life.drop

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class LifeDrop : Application(){

    // FIX 2: Remove manual initialization (FirebaseApp.initializeApp(this))
    // Hilt handles this implicitly when providing Firebase dependencies in FirebaseModule.

    // You can keep the empty onCreate if needed for other code, or omit the override completely.
    override fun onCreate() {
        super.onCreate()
    }
}