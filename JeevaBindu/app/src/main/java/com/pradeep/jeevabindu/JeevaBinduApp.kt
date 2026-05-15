package com.pradeep.jeevabindu

import android.app.Application
import com.google.firebase.FirebaseApp
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings

class JeevaBinduApp : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)

        // Firestore offline persistence keeps donor and alert data usable on weak rural networks.
        FirebaseFirestore.getInstance().firestoreSettings = FirebaseFirestoreSettings.Builder()
            .setPersistenceEnabled(true)
            .build()

        // Realtime Database persistence supports live "I'm Coming" state during reconnection.
        FirebaseDatabase.getInstance().setPersistenceEnabled(true)
    }
}
