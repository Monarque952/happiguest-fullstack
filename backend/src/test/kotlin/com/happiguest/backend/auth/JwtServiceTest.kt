package com.happiguest.backend.auth

import com.happiguest.backend.config.AppConfig
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class JwtServiceTest {
    @Test
    fun `access token contains only operational identity claims and short expiry`() {
        val config = AppConfig.fromEnvironment(mapOf("JWT_SECRET" to "12345678901234567890123456789012"))
        val now = Instant.now()
        val (token, expiresAt) = JwtService(config).createAccessToken(AuthenticatedUser("u", "agent", "AGENT"), now)
        val decoded = JwtService(config).verifier().verify(token)

        assertEquals("u", decoded.subject)
        assertEquals("AGENT", decoded.getClaim("role").asString())
        assertTrue(expiresAt.isAfter(now))
        assertTrue(expiresAt.isBefore(now.plusSeconds(901)))
        assertTrue(decoded.claims.keys.none { it.contains("password", ignoreCase = true) })
    }
}
