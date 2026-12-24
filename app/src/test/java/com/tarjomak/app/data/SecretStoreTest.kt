package com.tarjomak.app.data

import java.util.Base64
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SecretStoreTest {
    private class XorCipher(private val key: Int = 0x5A) : SecretCipher {
        private fun transform(text: String): ByteArray =
            text.toByteArray().map { (it.toInt() xor key).toByte() }.toByteArray()

        override fun encrypt(plain: String): String =
            Base64.getEncoder().encodeToString(transform(plain))

        override fun decrypt(cipherText: String): String =
            String(transform(String(Base64.getDecoder().decode(cipherText))))

        private fun ByteArray.toByteArray(): ByteArray = this
    }

    @Test
    fun vaultStoresOnlyCiphertextAndRoundTrips() {
        val vault = SecretVault(XorCipher())
        vault.save("deepl", "sk-secret-value")
        assertTrue(vault.has("deepl"))
        assertEquals("sk-secret-value", vault.load("deepl"))
        assertFalse(vault.backingValues().any { it.contains("secret-value") })
        vault.remove("deepl")
        assertNull(vault.load("deepl"))
        assertFalse(vault.has("deepl"))
    }

    @Test
    fun emptySecretsAreRejected() {
        val vault = SecretVault(XorCipher())
        assertTrue(runCatching { vault.save(" ", "x") }.isFailure)
        assertTrue(runCatching { vault.save("x", " ") }.isFailure)
    }
}
