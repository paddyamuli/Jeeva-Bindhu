package com.pradeep.jeevabindu.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.storage.FirebaseStorage

class FirebaseService {
    val auth: FirebaseAuth = FirebaseAuth.getInstance()
    val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
    val realtimeDatabase: FirebaseDatabase = FirebaseDatabase.getInstance()
    val messaging: FirebaseMessaging = FirebaseMessaging.getInstance()
    val storage: FirebaseStorage = FirebaseStorage.getInstance()
}
