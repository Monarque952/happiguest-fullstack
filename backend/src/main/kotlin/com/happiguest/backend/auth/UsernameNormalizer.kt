package com.happiguest.backend.auth

import java.util.Locale

/** Canonical identifier policy. Passwords must never pass through this type. */
object UsernameNormalizer {
    fun stored(username: String): String = username.trim()

    fun key(username: String): String = stored(username).lowercase(Locale.ROOT)
}
