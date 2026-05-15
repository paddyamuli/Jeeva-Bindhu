package com.pradeep.jeevabindu.data

import android.content.Context
import com.pradeep.jeevabindu.firebase.FirebaseService
import com.pradeep.jeevabindu.repository.AuthRepository
import com.pradeep.jeevabindu.repository.EmergencyRepository
import com.pradeep.jeevabindu.repository.NotificationRepository
import com.pradeep.jeevabindu.repository.UserRepository

class AppContainer(context: Context) {
    val firebaseService = FirebaseService()
    val authRepository = AuthRepository(firebaseService, context.applicationContext)
    val userRepository = UserRepository(firebaseService)
    val emergencyRepository = EmergencyRepository(firebaseService)
    val notificationRepository = NotificationRepository(firebaseService)
    val appContext: Context = context.applicationContext
}
