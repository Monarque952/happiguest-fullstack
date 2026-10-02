package com.happiguest.backend.publicrsvp

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

data class GeneratedInvitationAccessToken(
    val raw: String,
    val hash: String,
)

object InvitationAccessToken {
    private val random = SecureRandom()

    fun generate(): GeneratedInvitationAccessToken {
        val bytes = ByteArray(32)
        random.nextBytes(bytes)
        val raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
        return GeneratedInvitationAccessToken(raw, hash(raw))
    }

    fun hash(raw: String): String =
        MessageDigest
            .getInstance("SHA-256")
            .digest(raw.toByteArray(Charsets.UTF_8))
            .joinToString("") { byte -> "%02x".format(byte) }

    fun matches(
        raw: String,
        expectedHash: String,
    ): Boolean {
        val actual = hash(raw).toByteArray(Charsets.US_ASCII)
        val expected = expectedHash.lowercase().toByteArray(Charsets.US_ASCII)
        return MessageDigest.isEqual(actual, expected)
    }
}
