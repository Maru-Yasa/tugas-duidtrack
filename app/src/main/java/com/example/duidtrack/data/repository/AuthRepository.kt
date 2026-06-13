package com.example.duidtrack.data.repository

import android.database.sqlite.SQLiteConstraintException
import com.example.duidtrack.data.auth.AuthSessionStore
import com.example.duidtrack.data.auth.AuthValidator
import com.example.duidtrack.data.auth.LoginError
import com.example.duidtrack.data.auth.LoginValidationResult
import com.example.duidtrack.data.auth.PasswordHasher
import com.example.duidtrack.data.auth.RegisterError
import com.example.duidtrack.data.auth.RegisterValidationResult
import com.example.duidtrack.data.database.dao.UserDao
import com.example.duidtrack.data.database.entities.UserEntity
import kotlinx.coroutines.flow.first

class AuthRepository(
    private val userDao: UserDao,
    private val sessionStore: AuthSessionStore
) {
    suspend fun register(
        displayName: String,
        email: String,
        password: String,
        confirmPassword: String
    ): AuthResult {
        return when (val validation = AuthValidator.validateRegister(displayName, email, password, confirmPassword)) {
            is RegisterValidationResult.Invalid -> AuthResult.RegisterFailure(validation.error)
            is RegisterValidationResult.Valid -> {
                if (userDao.countByEmail(validation.email) > 0) {
                    return AuthResult.RegisterFailure(RegisterError.DuplicateEmail)
                }

                val passwordHash = PasswordHasher.hash(validation.password)
                val userId = try {
                    userDao.insert(
                        UserEntity(
                            displayName = validation.displayName,
                            email = validation.email,
                            passwordHash = passwordHash.hash,
                            passwordSalt = passwordHash.salt
                        )
                    )
                } catch (_: SQLiteConstraintException) {
                    return AuthResult.RegisterFailure(RegisterError.DuplicateEmail)
                }
                sessionStore.saveCurrentUserId(userId)
                AuthResult.Success(userId)
            }
        }
    }

    suspend fun login(email: String, password: String): AuthResult {
        return when (val validation = AuthValidator.validateLogin(email, password)) {
            is LoginValidationResult.Invalid -> AuthResult.LoginFailure(validation.error)
            is LoginValidationResult.Valid -> {
                val user = userDao.getByEmail(validation.email)
                    ?: return AuthResult.LoginFailure(LoginError.AccountNotFound)

                if (!PasswordHasher.verify(validation.password, user.passwordSalt, user.passwordHash)) {
                    return AuthResult.LoginFailure(LoginError.WrongPassword)
                }

                sessionStore.saveCurrentUserId(user.id)
                AuthResult.Success(user.id)
            }
        }
    }

    suspend fun hasValidSession(): Boolean {
        val userId = sessionStore.currentUserId.first() ?: return false
        return userDao.getById(userId) != null
    }

    suspend fun logout() {
        sessionStore.clear()
    }
}

sealed interface AuthResult {
    data class Success(val userId: Long) : AuthResult
    data class RegisterFailure(val error: RegisterError) : AuthResult
    data class LoginFailure(val error: LoginError) : AuthResult
}
