package com.pradeep.jeevabindu.repository

import android.content.Context
import com.google.firebase.messaging.FirebaseMessaging
import com.pradeep.jeevabindu.firebase.FirebaseService
import com.pradeep.jeevabindu.model.AppUser
import com.pradeep.jeevabindu.model.BloodGroup
import com.pradeep.jeevabindu.utils.ValidationUtils
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val firebase: FirebaseService,
    context: Context
) {
    private val prefs = context.getSharedPreferences("jeeva_session", Context.MODE_PRIVATE)

    fun currentUserId(): String? = prefs.getString(KEY_ACTIVE_USER_ID, null)

    suspend fun loginWithPhone(phoneNumber: String): Result<AppUser?> {
        return try {
            ensureBackendSession()
            val phoneId = phoneId(phoneNumber)
            val directDoc = firebase.firestore.collection("users").document(phoneId).get().await()
            val user = directDoc.toObject(AppUser::class.java) ?: findLegacyUserByPhone(phoneNumber)
            user?.let { saveActiveUserId(it.id) }
            Result.success(user)
        } catch (error: Exception) {
            Result.failure(IllegalStateException(readableFirebaseError(error)))
        }
    }

    suspend fun register(user: AppUser): Result<AppUser> {
        return try {
            ensureBackendSession()
            val phoneId = phoneId(user.phoneNumber)
            val token = runCatching { FirebaseMessaging.getInstance().token.await() }.getOrDefault("")
            val saved = user.copy(
                id = phoneId,
                phoneNumber = phoneId,
                fcmToken = token,
                updatedAt = System.currentTimeMillis()
            )
            firebase.firestore.collection("users").document(phoneId).set(saved).await()
            saveActiveUserId(saved.id)

            // Topic subscription improves emergency delivery, but registration should succeed once
            // the profile is stored. Rural networks can delay FCM, so this is intentionally best-effort.
            runCatching { subscribeToTopics(saved) }
            Result.success(saved)
        } catch (error: Exception) {
            Result.failure(IllegalStateException(readableFirebaseError(error)))
        }
    }

    suspend fun getCurrentUser(): AppUser? {
        ensureBackendSession()
        val uid = currentUserId() ?: return null
        return firebase.firestore.collection("users").document(uid).get().await().toObject(AppUser::class.java)
    }

    fun signOut() {
        prefs.edit().remove(KEY_ACTIVE_USER_ID).apply()
        firebase.auth.signOut()
    }

    private suspend fun ensureBackendSession() {
        if (firebase.auth.currentUser == null) {
            firebase.auth.signInAnonymously().await()
        }
    }

    private suspend fun findLegacyUserByPhone(phoneNumber: String): AppUser? {
        val digits = phoneId(phoneNumber)
        val possibleValues = listOf(digits, "+91$digits").distinct()
        for (value in possibleValues) {
            val snapshot = firebase.firestore.collection("users")
                .whereEqualTo("phoneNumber", value)
                .limit(1)
                .get()
                .await()
            val user = snapshot.documents.firstOrNull()?.toObject(AppUser::class.java)
            if (user != null) return user
        }
        return null
    }

    private fun saveActiveUserId(userId: String) {
        prefs.edit().putString(KEY_ACTIVE_USER_ID, userId).apply()
    }

    private fun phoneId(phoneNumber: String): String {
        val digits = phoneNumber.filter(Char::isDigit).takeLast(10)
        require(ValidationUtils.isValidPhone(digits)) { "Enter a valid 10 digit phone number." }
        return digits
    }

    private fun readableFirebaseError(error: Exception): String {
        val message = error.message.orEmpty()
        return when {
            message.contains("CONFIGURATION_NOT_FOUND", ignoreCase = true) ->
                "Enable Anonymous sign-in in Firebase Authentication. OTP/Phone billing is no longer required."
            message.contains("PERMISSION_DENIED", ignoreCase = true) ->
                "Firebase permission denied. Deploy the updated Firestore rules or use test mode for the demo."
            else -> message.ifBlank { "Something went wrong while connecting to Firebase." }
        }
    }

    private suspend fun subscribeToTopics(user: AppUser) {
        val bloodTopic = BloodGroup.fromLabel(user.bloodGroup).topicKey
        val townTopic = "${bloodTopic}_${ValidationUtils.sanitizedTopicPart(user.town)}"
        val talukaTopic = "${bloodTopic}_${ValidationUtils.sanitizedTopicPart(user.taluka)}"
        firebase.messaging.subscribeToTopic(bloodTopic).await()
        firebase.messaging.subscribeToTopic(townTopic).await()
        firebase.messaging.subscribeToTopic(talukaTopic).await()
    }

    private companion object {
        const val KEY_ACTIVE_USER_ID = "active_user_id"
    }
}
