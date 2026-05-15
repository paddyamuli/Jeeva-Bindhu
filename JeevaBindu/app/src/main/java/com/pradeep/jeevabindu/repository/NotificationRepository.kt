package com.pradeep.jeevabindu.repository

import com.google.firebase.firestore.Query
import com.pradeep.jeevabindu.firebase.FirebaseService
import com.pradeep.jeevabindu.model.AppNotification
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class NotificationRepository(private val firebase: FirebaseService) {
    fun observeNotifications(): Flow<List<AppNotification>> = callbackFlow {
        val listener = firebase.firestore.collection("notifications")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                trySend(snapshot?.documents.orEmpty().mapNotNull { it.toObject(AppNotification::class.java) })
            }
        awaitClose { listener.remove() }
    }
}
