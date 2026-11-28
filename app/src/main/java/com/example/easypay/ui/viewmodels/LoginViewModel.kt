package com.example.easypay.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.easypay.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    object Success : LoginState()
    data class Error(val message: String) : LoginState()
}

class LoginViewModel(private val repository: AuthRepository) : ViewModel() {
    private val _uiState = MutableStateFlow<LoginState>(LoginState.Idle)
    val uiState: StateFlow<LoginState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        if (_uiState.value is LoginState.Loading) return

        val trimmedEmail = email.trim()
        if (trimmedEmail.isBlank() || password.isBlank()) {
            _uiState.value = LoginState.Error("Please enter both your email address and password.")
            return
        }

        _uiState.value = LoginState.Loading
        viewModelScope.launch {
            val result = repository.login(trimmedEmail, password)
            if (result.isSuccess) {
                _uiState.value = LoginState.Success
            } else {
                _uiState.value = LoginState.Error(
                    result.exceptionOrNull()?.message
                        ?: "We couldn't sign you in. Please verify your details and try again."
                )
            }
        }
    }

    fun clearError() {
        if (_uiState.value is LoginState.Error) {
            _uiState.value = LoginState.Idle
        }
    }
}
