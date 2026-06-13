package com.example.duidtrack.data.auth

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {
    @Test
    fun `hash does not expose raw password`() {
        val result = PasswordHasher.hash("secret12")

        assertNotEquals("secret12", result.hash)
        assertFalse(result.hash.contains("secret12"))
        assertTrue(result.salt.isNotBlank())
    }

    @Test
    fun `verify accepts the original password`() {
        val result = PasswordHasher.hash("secret12")

        assertTrue(PasswordHasher.verify("secret12", result.salt, result.hash))
    }

    @Test
    fun `verify rejects a different password`() {
        val result = PasswordHasher.hash("secret12")

        assertFalse(PasswordHasher.verify("wrongpass", result.salt, result.hash))
    }
}
