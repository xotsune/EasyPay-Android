package com.example.easypay.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.easypay.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class RegisterState {
    object Idle : RegisterState()
    object Loading : RegisterState()
    data class VerificationRequired(
        val message: String,
        val errorMessage: String? = null
    ) : RegisterState()
    object VerifyingToken : RegisterState()
    object VerificationSuccess : RegisterState()
    data class Error(val message: String) : RegisterState()
}

class RegisterViewModel(private val repository: AuthRepository) : ViewModel() {
    private val _uiState = MutableStateFlow<RegisterState>(RegisterState.Idle)
    val uiState: StateFlow<RegisterState> = _uiState.asStateFlow()

    private var lastVerificationInfoMessage: String =
        "Your account has been created. Enter the verification code or link sent to your email to activate it."

    fun register(email: String, password: String, passwordConfirm: String, displayName: String) {
        if (_uiState.value is RegisterState.Loading) return

        val trimmedEmail = email.trim()
        val trimmedName = displayName.trim()

        if (trimmedEmail.isBlank() || password.isBlank() || trimmedName.isBlank()) {
            _uiState.value = RegisterState.Error("Please fill in all required fields.")
            return
        }
        if (password != passwordConfirm) {
            _uiState.value = RegisterState.Error("Passwords do not match. Please re-enter your password.")
            return
        }

        _uiState.value = RegisterState.Loading
        viewModelScope.launch {
            val result = repository.register(trimmedEmail, password, passwordConfirm, trimmedName)
            if (result.isSuccess) {
                val detailMsg = result.getOrNull()?.detail
                    ?: "Your account has been created. Enter your verification code or link below to activate it."
                lastVerificationInfoMessage = detailMsg
                _uiState.value = RegisterState.VerificationRequired(message = detailMsg)
            } else {
                _uiState.value = RegisterState.Error(
                    result.exceptionOrNull()?.message
                        ?: "Registration failed. Please check your details and try again."
                )
            }
        }
    }

    fun verifyToken(input: String) {
        if (_uiState.value is RegisterState.VerifyingToken) return

        val trimmed = input.trim()
        if (trimmed.isBlank()) {
            _uiState.value = RegisterState.VerificationRequired(
                message = lastVerificationInfoMessage,
                errorMessage = "Please enter or paste your verification code or link."
            )
            return
        }

        // Extract token from full URL if user pasted the entire link
        val token = if (trimmed.contains("token=")) {
            trimmed.substringAfter("token=").substringBefore("&")
        } else {
            trimmed
        }

        _uiState.value = RegisterState.VerifyingToken
        viewModelScope.launch {
            val result = repository.verifyEmail(token)
            if (result.isSuccess) {
                _uiState.value = RegisterState.VerificationSuccess
            } else {
                _uiState.value = RegisterState.VerificationRequired(
                    message = lastVerificationInfoMessage,
                    errorMessage = "That verification code appears invalid or expired. Please check it and try again."
                )
            }
        }
    }

    fun clearError() {
        when (val current = _uiState.value) {
            is RegisterState.Error -> _uiState.value = RegisterState.Idle
            is RegisterState.VerificationRequired -> {
                if (current.errorMessage != null) {
                    _uiState.value = current.copy(errorMessage = null)
                }
            }
            else -> Unit
        }
    }

    fun resetState() {
        _uiState.value = RegisterState.Idle
    }
}
