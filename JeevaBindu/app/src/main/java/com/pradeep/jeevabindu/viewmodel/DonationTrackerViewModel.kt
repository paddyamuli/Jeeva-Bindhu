package com.pradeep.jeevabindu.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pradeep.jeevabindu.model.AppUser
import com.pradeep.jeevabindu.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DonationTrackerViewModel(private val authRepository: AuthRepository) : ViewModel() {
    private val _user = MutableStateFlow<AppUser?>(null)
    val user: StateFlow<AppUser?> = _user

    init {
        viewModelScope.launch { _user.value = authRepository.getCurrentUser() }
    }
}
