package com.happiguest.backend.auth

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.happiguest.backend.config.AppConfig
import java.time.Instant
import java.util.Date
import java.util.UUID

class JwtService(
    private val config: AppConfig,
) {
    private val algorithm = Algorithm.HMAC256(config.jwtSecret)

    fun createAccessToken(
        user: AuthenticatedUser,
        now: Instant = Instant.now(),
    ): Pair<String, Instant> {
        val expiresAt = now.plusSeconds(config.accessTokenTtlMinutes * 60)
        val token =
            JWT
                .create()
                .withIssuer(config.jwtIssuer)
                .withAudience(config.jwtAudience)
                .withSubject(user.id)
                .withClaim("username", user.username)
                .withClaim("role", user.role)
                .withClaim("jti", UUID.randomUUID().toString())
                .withIssuedAt(Date.from(now))
                .withExpiresAt(Date.from(expiresAt))
                .sign(algorithm)
        return token to expiresAt
    }

    fun verifier() =
        JWT
            .require(algorithm)
            .withIssuer(config.jwtIssuer)
            .withAudience(config.jwtAudience)
            .build()
}
