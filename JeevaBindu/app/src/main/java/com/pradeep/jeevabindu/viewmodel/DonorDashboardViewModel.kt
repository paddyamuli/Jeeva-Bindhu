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

data class DonorDashboardState(
    val user: AppUser? = null,
    val alerts: List<EmergencyAlert> = emptyList(),
    val loading: Boolean = true,
    val error: String? = null
)

class DonorDashboardViewModel(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    emergencyRepository: EmergencyRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(DonorDashboardState())
    val uiState: StateFlow<DonorDashboardState> = _uiState

    init {
        val uid = authRepository.currentUserId()
        if (uid == null) {
            _uiState.value = DonorDashboardState(loading = false, error = "Login required")
        } else {
            viewModelScope.launch {
                combine(userRepository.observeUser(uid), emergencyRepository.observeActiveAlerts()) { user, alerts ->
                    DonorDashboardState(
                        user = user,
                        alerts = alerts.filter { alert -> user != null && alert.matchesDonor(user) },
                        loading = false
                    )
                }.collect { _uiState.value = it }
            }
        }
    }

    fun updateAvailability(available: Boolean) = viewModelScope.launch {
        authRepository.currentUserId()?.let { userRepository.updateAvailability(it, available) }
    }

    fun logout() {
        authRepository.signOut()
    }

    private fun EmergencyAlert.matchesDonor(user: AppUser): Boolean {
        val sameBlood = bloodGroupRequired.normalized() == user.bloodGroup.normalized()
        val sameTown = town.normalized() == user.town.normalized()
        val sameTaluka = taluka.normalized() == user.taluka.normalized()

        // Emergency visibility is intentionally generous: exact blood matches nearby donors,
        // and all users in the same town/taluka see local emergency alerts.
        return sameTown || sameTaluka || (sameBlood && (sameTown || sameTaluka))
    }

    private fun String.normalized(): String = trim().lowercase().replace(" ", "")
}
