package com.pradeep.jeevabindu.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pradeep.jeevabindu.model.AppUser
import com.pradeep.jeevabindu.model.EmergencyAlert
import com.pradeep.jeevabindu.repository.AuthRepository
import com.pradeep.jeevabindu.repository.EmergencyRepository
import com.pradeep.jeevabindu.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class AdminDashboardState(
    val user: AppUser? = null,
    val donors: List<AppUser> = emptyList(),
    val alerts: List<EmergencyAlert> = emptyList(),
    val loading: Boolean = true,
    val error: String? = null,
    val message: String? = null
)

class AdminDashboardViewModel(
    private val authRepository: AuthRepository,
    userRepository: UserRepository,
    private val emergencyRepository: EmergencyRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(AdminDashboardState())
    val uiState: StateFlow<AdminDashboardState> = _uiState

    init {
        viewModelScope.launch {
            val user = authRepository.getCurrentUser()
            combine(
                userRepository.observeAvailableEligibleDonors(),
                emergencyRepository.observeActiveAlerts()
            ) { donors, alerts ->
                AdminDashboardState(user = user, donors = donors, alerts = alerts, loading = false)
            }.collect { _uiState.value = it }
        }
    }

    fun createAlert(alert: EmergencyAlert) = viewModelScope.launch {
        val creator = _uiState.value.user ?: authRepository.getCurrentUser()
        if (creator == null) {
            _uiState.value = _uiState.value.copy(error = "Admin login required")
            return@launch
        }
        emergencyRepository.createAlert(alert, creator).fold(
            onSuccess = { saved ->
                val topics = emergencyRepository.notificationTopicsFor(saved).joinToString()
                _uiState.value = _uiState.value.copy(message = "Emergency saved. Notify topics: $topics")
            },
            onFailure = { _uiState.value = _uiState.value.copy(error = it.message) }
        )
    }

    fun logout() {
        authRepository.signOut()
    }
}
