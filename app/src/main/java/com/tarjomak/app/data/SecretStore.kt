package com.tarjomak.app.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

interface SecretCipher {
    fun encrypt(plain: String): String
    fun decrypt(cipherText: String): String
}

/** Pure vault around any cipher; stores only ciphertext in the backing map. */
class SecretVault(
    private val cipher: SecretCipher,
    private val backing: MutableMap<String, String> = mutableMapOf(),
) {
    fun save(name: String, secret: String) {
        require(name.isNotBlank() && secret.isNotBlank()) { "empty secret" }
        backing[name] = cipher.encrypt(secret)
    }

    fun load(name: String): String? = backing[name]?.let { runCatching { cipher.decrypt(it) }.getOrNull() }

    fun has(name: String): Boolean = backing.containsKey(name)

    fun remove(name: String) {
        backing.remove(name)
    }

    fun backingValues(): Collection<String> = backing.values.toList()
}

/** Android Keystore AES-GCM cipher; key never leaves Keystore. */
class AndroidKeystoreCipher : SecretCipher {
    private fun key(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(
                ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build(),
        )
        return generator.generateKey()
    }

    override fun encrypt(plain: String): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key())
        val encrypted = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
        val combined = cipher.iv + encrypted
        return Base64.encodeToString(combined, Base64.NO_WRAP)
    }

    override fun decrypt(cipherText: String): String {
        val combined = Base64.decode(cipherText, Base64.NO_WRAP)
        require(combined.size > IV_SIZE) { "corrupt secret" }
        val iv = combined.copyOfRange(0, IV_SIZE)
        val payload = combined.copyOfRange(IV_SIZE, combined.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, iv))
        return String(cipher.doFinal(payload), Charsets.UTF_8)
    }

    private companion object {
        const val ALIAS = "tarjomak_online_provider_keys"
        const val IV_SIZE = 12
    }
}

/** Provider keys are stored encrypted in app-private prefs backed by Android Keystore. */
class SecretStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("tarjomak_secrets", Context.MODE_PRIVATE)
    private val vault = SecretVault(AndroidKeystoreCipher(), mutableMapOf())

    fun save(provider: String, key: String) {
        vault.save(provider, key)
        prefs.edit().putString(provider, vault.backingValues().last()).apply()
    }

    fun has(provider: String): Boolean = prefs.contains(provider)

    fun load(provider: String): String? {
        val stored = prefs.getString(provider, null) ?: return null
        return runCatching { AndroidKeystoreCipher().decrypt(stored) }.getOrNull()
    }

    fun remove(provider: String) {
        prefs.edit().remove(provider).apply()
    }
}
