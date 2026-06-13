package com.example.duidtrack.data.auth

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

object PasswordHasher {
    private const val SALT_BYTES = 16
    private const val ALGORITHM = "SHA-256"

    fun hash(password: String): PasswordHash {
        val saltBytes = ByteArray(SALT_BYTES)
        SecureRandom().nextBytes(saltBytes)
        val salt = Base64.getEncoder().encodeToString(saltBytes)
        return PasswordHash(
            salt = salt,
            hash = hashWithSalt(password, salt)
        )
    }

    fun verify(password: String, salt: String, expectedHash: String): Boolean {
        return hashWithSalt(password, salt) == expectedHash
    }

    private fun hashWithSalt(password: String, salt: String): String {
        val digest = MessageDigest.getInstance(ALGORITHM)
        val bytes = digest.digest("$salt:$password".toByteArray(Charsets.UTF_8))
        return Base64.getEncoder().encodeToString(bytes)
    }
}

data class PasswordHash(
    val salt: String,
    val hash: String
)
