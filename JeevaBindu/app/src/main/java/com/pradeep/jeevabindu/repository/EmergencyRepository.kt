package com.pradeep.jeevabindu.repository

import com.google.firebase.database.ServerValue
import com.pradeep.jeevabindu.firebase.FirebaseService
import com.pradeep.jeevabindu.model.AppNotification
import com.pradeep.jeevabindu.model.AppUser
import com.pradeep.jeevabindu.model.BloodGroup
import com.pradeep.jeevabindu.model.DonorResponse
import com.pradeep.jeevabindu.model.EmergencyAlert
import com.pradeep.jeevabindu.utils.ValidationUtils
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class EmergencyRepository(private val firebase: FirebaseService) {
    fun observeActiveAlerts(): Flow<List<EmergencyAlert>> = callbackFlow {
        val listener = firebase.firestore.collection("emergency_alerts")
            .whereEqualTo("active", true)
            .addSnapshotListener { snapshot, _ ->
                val alerts = snapshot?.documents.orEmpty()
                    .mapNotNull { it.toObject(EmergencyAlert::class.java) }
                    .sortedByDescending { it.timestamp }
                trySend(alerts)
            }
        awaitClose { listener.remove() }
    }

    fun observeAlert(alertId: String): Flow<EmergencyAlert?> = callbackFlow {
        val listener = firebase.firestore.collection("emergency_alerts").document(alertId)
            .addSnapshotListener { snapshot, _ -> trySend(snapshot?.toObject(EmergencyAlert::class.java)) }
        awaitClose { listener.remove() }
    }

    suspend fun createAlert(alert: EmergencyAlert, creator: AppUser): Result<EmergencyAlert> = runCatching {
        val doc = firebase.firestore.collection("emergency_alerts").document()
        val saved = alert.copy(id = doc.id, createdBy = creator.id, timestamp = System.currentTimeMillis())
        doc.set(saved).await()

        runCatching {
            firebase.realtimeDatabase.reference.child("live_emergency_status").child(saved.id)
                .setValue(mapOf("active" to true, "respondingCount" to 0, "updatedAt" to ServerValue.TIMESTAMP))
                .await()
        }

        // A client can subscribe recipients to FCM topics. Sending to topics requires a trusted server,
        // so the app stores notification records and documents the Cloud Function handoff in README.
        val notification = AppNotification(
            id = saved.id,
            title = "URGENT ${saved.bloodGroupRequired} Blood Needed",
            body = "Emergency at ${saved.hospitalName}, ${saved.town}",
            emergencyId = saved.id
        )
        runCatching {
            firebase.firestore.collection("notifications").document(notification.id).set(notification).await()
        }
        saved
    }

    fun observeResponses(alertId: String): Flow<List<DonorResponse>> = callbackFlow {
        val ref = firebase.realtimeDatabase.reference.child("emergency_responses").child(alertId)
        val listener = ref.addValueEventListener(object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                val responses = snapshot.children.mapNotNull { it.getValue(DonorResponse::class.java) }
                trySend(responses)
            }

            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                trySend(emptyList())
            }
        })
        awaitClose { ref.removeEventListener(listener) }
    }

    suspend fun markImComing(alertId: String, user: AppUser): Result<Unit> = runCatching {
        val response = DonorResponse(
            donorId = user.id,
            donorName = user.name,
            phoneNumber = user.phoneNumber,
            bloodGroup = user.bloodGroup,
            town = user.town
        )
        val ref = firebase.realtimeDatabase.reference
        ref.child("emergency_responses").child(alertId).child(user.id).setValue(response).await()
        val count = ref.child("emergency_responses").child(alertId).get().await().childrenCount
        ref.child("live_emergency_status").child(alertId)
            .updateChildren(mapOf("respondingCount" to count, "updatedAt" to ServerValue.TIMESTAMP))
            .await()
    }

    fun notificationTopicsFor(alert: EmergencyAlert): List<String> {
        val blood = BloodGroup.fromLabel(alert.bloodGroupRequired).topicKey
        return listOf(
            blood,
            "${blood}_${ValidationUtils.sanitizedTopicPart(alert.town)}",
            "${blood}_${ValidationUtils.sanitizedTopicPart(alert.taluka)}"
        )
    }
}
