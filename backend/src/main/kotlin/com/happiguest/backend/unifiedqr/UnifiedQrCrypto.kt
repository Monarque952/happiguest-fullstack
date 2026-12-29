package com.happiguest.backend.unifiedqr

import java.nio.ByteBuffer
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/** Encrypts the bearer token at rest; the raw token is never written to logs. */
class UnifiedQrCrypto(
    secret: String,
) {
    private val random = SecureRandom()
    private val key = SecretKeySpec(MessageDigest.getInstance("SHA-256").digest(secret.toByteArray()), "AES")

    fun encrypt(raw: String): String {
        val nonce = ByteArray(12).also(random::nextBytes)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(128, nonce))
        val encrypted = cipher.doFinal(raw.toByteArray())
        return Base64.getUrlEncoder().withoutPadding().encodeToString(
            ByteBuffer
                .allocate(nonce.size + encrypted.size)
                .put(nonce)
                .put(encrypted)
                .array(),
        )
    }

    fun decrypt(encoded: String): String {
        val value = Base64.getUrlDecoder().decode(encoded)
        require(value.size > 12) { "Invalid encrypted credential" }
        val nonce = value.copyOfRange(0, 12)
        val ciphertext = value.copyOfRange(12, value.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, nonce))
        return cipher.doFinal(ciphertext).toString(Charsets.UTF_8)
    }
}
