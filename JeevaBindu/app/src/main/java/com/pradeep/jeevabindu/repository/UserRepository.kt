package com.pradeep.jeevabindu.repository

import com.google.firebase.firestore.Query
import com.pradeep.jeevabindu.firebase.FirebaseService
import com.pradeep.jeevabindu.model.AppUser
import com.pradeep.jeevabindu.model.UserRole
import com.pradeep.jeevabindu.utils.EligibilityUtils
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class UserRepository(private val firebase: FirebaseService) {
    fun observeUser(uid: String): Flow<AppUser?> = callbackFlow {
        val listener = firebase.firestore.collection("users").document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) trySend(null)
                else trySend(snapshot?.toObject(AppUser::class.java))
            }
        awaitClose { listener.remove() }
    }

    fun observeAvailableEligibleDonors(
        bloodGroup: String? = null,
        taluka: String? = null,
        town: String? = null
    ): Flow<List<AppUser>> = callbackFlow {
        var query: Query = firebase.firestore.collection("users")
            .whereEqualTo("role", UserRole.DONOR.name)
            .whereEqualTo("available", true)
        if (!bloodGroup.isNullOrBlank()) query = query.whereEqualTo("bloodGroup", bloodGroup)
        if (!taluka.isNullOrBlank()) query = query.whereEqualTo("taluka", taluka)
        if (!town.isNullOrBlank()) query = query.whereEqualTo("town", town)

        val listener = query.addSnapshotListener { snapshot, _ ->
            val donors = snapshot?.documents.orEmpty()
                .mapNotNull { it.toObject(AppUser::class.java) }
                .filter { EligibilityUtils.isEligible(it.lastDonationDate) }
            trySend(donors)
        }
        awaitClose { listener.remove() }
    }

    suspend fun updateAvailability(uid: String, available: Boolean) {
        firebase.firestore.collection("users").document(uid)
            .update(mapOf("available" to available, "updatedAt" to System.currentTimeMillis()))
            .await()
    }
}
