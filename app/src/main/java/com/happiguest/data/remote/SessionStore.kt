package com.happiguest.data.remote

import android.content.Context
import android.util.Base64
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import com.happiguest.domain.model.User
import com.happiguest.domain.model.UserRole
import kotlinx.serialization.json.Json

interface SessionStore {
    fun saveSession(tokens: SessionTokens)
    fun loadSession(): SessionTokens?
    fun clearSession()
    fun saveCachedUser(user: User) {}
    fun loadCachedUser(): User? = null
}

class KeystoreSessionStore(context: Context) : SessionStore {
    private val preferences = context.applicationContext.getSharedPreferences("happiguest_session", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }

    override fun saveSession(tokens: SessionTokens) {
        val value = json.encodeToString(SessionTokens.serializer(), tokens).toByteArray(StandardCharsets.UTF_8)
        val encrypted = encrypt(value)
        preferences.edit().putString(KEY, Base64.encodeToString(encrypted, Base64.NO_WRAP)).apply()
    }

    override fun loadSession(): SessionTokens? = runCatching {
        val encoded = preferences.getString(KEY, null) ?: return null
        val decoded = Base64.decode(encoded, Base64.NO_WRAP)
        json.decodeFromString(SessionTokens.serializer(), decrypt(decoded).toString(StandardCharsets.UTF_8))
    }.getOrNull()

    override fun clearSession() {
        preferences.edit().remove(KEY).remove(CACHED_USER_KEY).apply()
    }

    override fun saveCachedUser(user: User) {
        val value = json.encodeToString(CachedUser.serializer(), CachedUser(user.id, user.username, user.displayName, user.role.name, user.mustChangePassword))
        preferences.edit().putString(CACHED_USER_KEY, Base64.encodeToString(encrypt(value.toByteArray()), Base64.NO_WRAP)).apply()
    }

    override fun loadCachedUser(): User? = runCatching {
        val encoded = preferences.getString(CACHED_USER_KEY, null) ?: return null
        val cached = json.decodeFromString(CachedUser.serializer(), decrypt(Base64.decode(encoded, Base64.NO_WRAP)).toString(StandardCharsets.UTF_8))
        User(cached.id, cached.username, cached.displayName, UserRole.fromString(cached.role), cached.mustChangePassword)
    }.getOrNull()

    private fun encrypt(value: ByteArray): ByteArray {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey())
        return cipher.iv + cipher.doFinal(value)
    }

    private fun decrypt(value: ByteArray): ByteArray {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, secretKey(), GCMParameterSpec(128, value.copyOfRange(0, 12)))
        return cipher.doFinal(value.copyOfRange(12, value.size))
    }

    private fun secretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        return if (keyStore.containsAlias(KEY_ALIAS)) {
            (keyStore.getEntry(KEY_ALIAS, null) as KeyStore.SecretKeyEntry).secretKey
        } else {
            KeyGenerator.getInstance("AES", ANDROID_KEYSTORE).apply {
                init(
                    KeyGenParameterSpec.Builder(
                        KEY_ALIAS,
                        KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
                    ).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                        .setKeySize(256)
                        .build()
                )
            }.generateKey()
        }
    }

    private companion object {
        const val KEY = "encrypted_session"
        const val CACHED_USER_KEY = "encrypted_cached_user"
        const val KEY_ALIAS = "happiguest_session_key"
        const val ANDROID_KEYSTORE = "AndroidKeyStore"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
    }
}

@kotlinx.serialization.Serializable
private data class CachedUser(val id: String, val username: String, val displayName: String, val role: String, val mustChangePassword: Boolean = false)
