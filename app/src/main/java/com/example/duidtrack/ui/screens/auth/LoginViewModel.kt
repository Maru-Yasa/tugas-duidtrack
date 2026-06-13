package com.example.duidtrack.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duidtrack.data.auth.LoginError
import com.example.duidtrack.data.repository.AuthRepository
import com.example.duidtrack.data.repository.AuthResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val errorMessage: String? = null,
    val isSubmitting: Boolean = false,
    val isAuthenticated: Boolean = false
)

class LoginViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun login() {
        if (_uiState.value.isSubmitting) {
            return
        }

        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            try {
                when (val result = authRepository.login(state.email, state.password)) {
                    is AuthResult.Success -> _uiState.update {
                        it.copy(isSubmitting = false, isAuthenticated = true)
                    }
                    is AuthResult.LoginFailure -> _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            isAuthenticated = false,
                            errorMessage = result.error.toMessage()
                        )
                    }
                    is AuthResult.RegisterFailure -> _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            isAuthenticated = false,
                            errorMessage = "Unable to sign in."
                        )
                    }
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        isAuthenticated = false,
                        errorMessage = "Unable to sign in."
                    )
                }
            }
        }
    }

    fun onAuthenticationHandled() {
        _uiState.update { it.copy(isAuthenticated = false) }
    }

    private fun LoginError.toMessage(): String {
        return when (this) {
            LoginError.InvalidEmail -> "Enter a valid email."
            LoginError.BlankPassword -> "Enter your password."
            LoginError.AccountNotFound -> "No local account found for that email."
            LoginError.WrongPassword -> "Password does not match this account."
        }
    }
}
