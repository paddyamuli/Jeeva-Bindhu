package com.pradeep.jeevabindu.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pradeep.jeevabindu.model.AppUser
import com.pradeep.jeevabindu.model.UserRole
import com.pradeep.jeevabindu.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val loading: Boolean = false,
    val currentUser: AppUser? = null,
    val error: String? = null,
    val message: String? = null
)

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState

    fun hasFirebaseSession(): Boolean = repository.currentUserId() != null

    fun loginWithPhone(phone: String) = viewModelScope.launch {
        _uiState.update { it.copy(loading = true, error = null, message = null) }
        repository.loginWithPhone(phone).fold(
            onSuccess = { user ->
                _uiState.update {
                    it.copy(
                        loading = false,
                        currentUser = user,
                        message = if (user == null) "No account found. Please register first." else "Login successful"
                    )
                }
            },
            onFailure = { e -> _uiState.update { it.copy(loading = false, error = e.message) } }
        )
    }

    fun register(user: AppUser) = viewModelScope.launch {
        _uiState.update { it.copy(loading = true, error = null, message = null) }
        repository.register(user).fold(
            onSuccess = { saved ->
                _uiState.update {
                    it.copy(
                        loading = false,
                        currentUser = saved,
                        message = "Registration successful"
                    )
                }
            },
            onFailure = { e -> _uiState.update { it.copy(loading = false, error = e.message) } }
        )
    }

    fun roleRoute(user: AppUser?): String = if (user?.role == UserRole.ADMIN.name) "admin" else "donor"
}
