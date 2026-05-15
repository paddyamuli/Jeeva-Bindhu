package com.pradeep.jeevabindu.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pradeep.jeevabindu.model.AppUser
import com.pradeep.jeevabindu.model.DonorResponse
import com.pradeep.jeevabindu.model.EmergencyAlert
import com.pradeep.jeevabindu.repository.AuthRepository
import com.pradeep.jeevabindu.repository.EmergencyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class EmergencyDetailsState(
    val user: AppUser? = null,
    val alert: EmergencyAlert? = null,
    val responses: List<DonorResponse> = emptyList(),
    val responding: Boolean = false,
    val error: String? = null
)

class EmergencyDetailsViewModel(
    private val authRepository: AuthRepository,
    private val emergencyRepository: EmergencyRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(EmergencyDetailsState())
    val uiState: StateFlow<EmergencyDetailsState> = _uiState

    fun load(alertId: String) = viewModelScope.launch {
        val user = authRepository.getCurrentUser()
        combine(emergencyRepository.observeAlert(alertId), emergencyRepository.observeResponses(alertId)) { alert, responses ->
            EmergencyDetailsState(
                user = user,
                alert = alert,
                responses = responses,
                responding = responses.any { it.donorId == user?.id }
            )
        }.collect { _uiState.value = it }
    }

    fun imComing() = viewModelScope.launch {
        val state = _uiState.value
        val user = state.user ?: return@launch
        val alertId = state.alert?.id ?: return@launch
        emergencyRepository.markImComing(alertId, user).onFailure {
            _uiState.value = _uiState.value.copy(error = it.message)
        }
    }
}
