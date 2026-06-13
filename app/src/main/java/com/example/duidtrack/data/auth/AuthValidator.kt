package com.example.duidtrack.data.auth

import java.util.Locale

object AuthValidator {
    const val MIN_PASSWORD_LENGTH = 8

    private val emailRegex = Regex(
        pattern = "^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$",
        option = RegexOption.IGNORE_CASE
    )

    fun validateRegister(
        displayName: String,
        email: String,
        password: String,
        confirmPassword: String
    ): RegisterValidationResult {
        val trimmedDisplayName = displayName.trim()
        val normalizedEmail = normalizeEmail(email)

        return when {
            trimmedDisplayName.isBlank() -> {
                RegisterValidationResult.Invalid(RegisterError.BlankDisplayName)
            }
            !emailRegex.matches(normalizedEmail) -> {
                RegisterValidationResult.Invalid(RegisterError.InvalidEmail)
            }
            password.isBlank() || password.length < MIN_PASSWORD_LENGTH -> {
                RegisterValidationResult.Invalid(RegisterError.ShortPassword)
            }
            password != confirmPassword -> {
                RegisterValidationResult.Invalid(RegisterError.PasswordMismatch)
            }
            else -> {
                RegisterValidationResult.Valid(trimmedDisplayName, normalizedEmail, password)
            }
        }
    }

    fun validateLogin(email: String, password: String): LoginValidationResult {
        val normalizedEmail = normalizeEmail(email)

        return when {
            !emailRegex.matches(normalizedEmail) -> {
                LoginValidationResult.Invalid(LoginError.InvalidEmail)
            }
            password.isBlank() -> {
                LoginValidationResult.Invalid(LoginError.BlankPassword)
            }
            else -> {
                LoginValidationResult.Valid(normalizedEmail, password)
            }
        }
    }

    private fun normalizeEmail(email: String): String = email.trim().lowercase(Locale.ROOT)
}

sealed interface RegisterValidationResult {
    data class Valid(
        val displayName: String,
        val email: String,
        val password: String
    ) : RegisterValidationResult

    data class Invalid(val error: RegisterError) : RegisterValidationResult
}

enum class RegisterError {
    BlankDisplayName,
    InvalidEmail,
    ShortPassword,
    PasswordMismatch,
    DuplicateEmail
}

sealed interface LoginValidationResult {
    data class Valid(
        val email: String,
        val password: String
    ) : LoginValidationResult

    data class Invalid(val error: LoginError) : LoginValidationResult
}

enum class LoginError {
    InvalidEmail,
    BlankPassword,
    AccountNotFound,
    WrongPassword
}
