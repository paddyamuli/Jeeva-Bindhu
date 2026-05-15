package com.pradeep.jeevabindu.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.pradeep.jeevabindu.data.AppContainer

class ViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when (modelClass) {
            AuthViewModel::class.java -> AuthViewModel(container.authRepository) as T
            DonorDashboardViewModel::class.java -> DonorDashboardViewModel(
                container.authRepository,
                container.userRepository,
                container.emergencyRepository
            ) as T
            AdminDashboardViewModel::class.java -> AdminDashboardViewModel(
                container.authRepository,
                container.userRepository,
                container.emergencyRepository
            ) as T
            EmergencyDetailsViewModel::class.java -> EmergencyDetailsViewModel(
                container.authRepository,
                container.emergencyRepository
            ) as T
            NotificationsViewModel::class.java -> NotificationsViewModel(container.notificationRepository) as T
            ProfileViewModel::class.java -> ProfileViewModel(container.authRepository, container.userRepository) as T
            DonationTrackerViewModel::class.java -> DonationTrackerViewModel(container.authRepository) as T
            SplashViewModel::class.java -> SplashViewModel(container.authRepository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel ${modelClass.name}")
        }
    }
}
