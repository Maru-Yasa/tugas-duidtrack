package com.example.duidtrack.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duidtrack.data.auth.RegisterError
import com.example.duidtrack.data.repository.AuthRepository
import com.example.duidtrack.data.repository.AuthResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val displayName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val errorMessage: String? = null,
    val isSubmitting: Boolean = false,
    val isAuthenticated: Boolean = false
)

class RegisterViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onDisplayNameChange(value: String) {
        _uiState.update { it.copy(displayName = value, errorMessage = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update { it.copy(confirmPassword = value, errorMessage = null) }
    }

    fun register() {
        if (_uiState.value.isSubmitting) {
            return
        }

        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            try {
                when (val result = authRepository.register(state.displayName, state.email, state.password, state.confirmPassword)) {
                    is AuthResult.Success -> _uiState.update {
                        it.copy(isSubmitting = false, isAuthenticated = true)
                    }
                    is AuthResult.RegisterFailure -> _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            isAuthenticated = false,
                            errorMessage = result.error.toMessage()
                        )
                    }
                    is AuthResult.LoginFailure -> _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            isAuthenticated = false,
                            errorMessage = "Unable to create account."
                        )
                    }
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        isAuthenticated = false,
                        errorMessage = "Unable to create account."
                    )
                }
            }
        }
    }

    fun onAuthenticationHandled() {
        _uiState.update { it.copy(isAuthenticated = false) }
    }

    private fun RegisterError.toMessage(): String {
        return when (this) {
            RegisterError.BlankDisplayName -> "Enter a display name."
            RegisterError.InvalidEmail -> "Enter a valid email."
            RegisterError.ShortPassword -> "Use at least 8 characters."
            RegisterError.PasswordMismatch -> "Passwords do not match."
            RegisterError.DuplicateEmail -> "A local account already uses that email."
        }
    }
}
