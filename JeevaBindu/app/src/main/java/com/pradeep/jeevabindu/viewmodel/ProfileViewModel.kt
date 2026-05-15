package com.pradeep.jeevabindu.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pradeep.jeevabindu.model.AppUser
import com.pradeep.jeevabindu.repository.AuthRepository
import com.pradeep.jeevabindu.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(authRepository: AuthRepository, userRepository: UserRepository) : ViewModel() {
    private val auth = authRepository
    private val _user = MutableStateFlow<AppUser?>(null)
    val user: StateFlow<AppUser?> = _user

    init {
        authRepository.currentUserId()?.let { uid ->
            viewModelScope.launch { userRepository.observeUser(uid).collect { _user.value = it } }
        }
    }

    fun logout() {
        auth.signOut()
    }
}
