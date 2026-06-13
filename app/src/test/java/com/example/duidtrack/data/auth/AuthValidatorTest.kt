package com.example.duidtrack.data.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthValidatorTest {
    @Test
    fun `valid register input passes with normalized email`() {
        val result = AuthValidator.validateRegister(
            displayName = " Ada ",
            email = " ADA@EXAMPLE.COM ",
            password = "secret12",
            confirmPassword = "secret12"
        )

        assertTrue(result is RegisterValidationResult.Valid)
        assertEquals("ada@example.com", (result as RegisterValidationResult.Valid).email)
        assertEquals("Ada", result.displayName)
    }

    @Test
    fun `register rejects blank display name`() {
        val result = AuthValidator.validateRegister(
            displayName = " ",
            email = "ada@example.com",
            password = "secret12",
            confirmPassword = "secret12"
        )

        assertEquals(RegisterValidationResult.Invalid(RegisterError.BlankDisplayName), result)
    }

    @Test
    fun `register rejects malformed email`() {
        val result = AuthValidator.validateRegister(
            displayName = "Ada",
            email = "ada",
            password = "secret12",
            confirmPassword = "secret12"
        )

        assertEquals(RegisterValidationResult.Invalid(RegisterError.InvalidEmail), result)
    }

    @Test
    fun `register rejects short password`() {
        val result = AuthValidator.validateRegister(
            displayName = "Ada",
            email = "ada@example.com",
            password = "short",
            confirmPassword = "short"
        )

        assertEquals(RegisterValidationResult.Invalid(RegisterError.ShortPassword), result)
    }

    @Test
    fun `register rejects whitespace only password`() {
        val result = AuthValidator.validateRegister(
            displayName = "Ada",
            email = "ada@example.com",
            password = "        ",
            confirmPassword = "        "
        )

        assertEquals(RegisterValidationResult.Invalid(RegisterError.ShortPassword), result)
    }

    @Test
    fun `register rejects password mismatch`() {
        val result = AuthValidator.validateRegister(
            displayName = "Ada",
            email = "ada@example.com",
            password = "secret12",
            confirmPassword = "secret13"
        )

        assertEquals(RegisterValidationResult.Invalid(RegisterError.PasswordMismatch), result)
    }

    @Test
    fun `valid login input passes with normalized email`() {
        val result = AuthValidator.validateLogin(
            email = " ADA@EXAMPLE.COM ",
            password = "secret12"
        )

        assertEquals(LoginValidationResult.Valid("ada@example.com", "secret12"), result)
    }

    @Test
    fun `login rejects malformed email`() {
        val result = AuthValidator.validateLogin(
            email = "ada",
            password = "secret12"
        )

        assertEquals(LoginValidationResult.Invalid(LoginError.InvalidEmail), result)
    }

    @Test
    fun `login rejects blank password`() {
        val result = AuthValidator.validateLogin(
            email = "ada@example.com",
            password = ""
        )

        assertEquals(LoginValidationResult.Invalid(LoginError.BlankPassword), result)
    }
}
