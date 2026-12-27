package com.happiguest.backend.onboarding

import com.happiguest.backend.audit.writeAudit
import com.happiguest.backend.auth.PasswordHasher
import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.ErrorCode
import com.happiguest.backend.database.DatabaseFactory
import java.security.MessageDigest
import java.security.SecureRandom
import java.sql.Connection
import java.util.Base64
import java.util.Locale
import java.util.UUID

fun interface ContactDelivery {
    fun send(
        email: String,
        purpose: String,
        token: String,
    )
}

class OnboardingService(
    private val database: DatabaseFactory,
    private val delivery: ContactDelivery,
    private val hasher: PasswordHasher = PasswordHasher(),
) {
    private val random = SecureRandom()

    fun requestSignup(
        email: String,
        organization: String,
    ) {
        if (organization.trim().length !in 1..200) invalid()
        issue(email, "SIGNUP", organization.trim())
    }

    fun requestReset(email: String) = issue(email, "RESET", "")

    private fun issue(
        rawEmail: String,
        purpose: String,
        organization: String,
    ) {
        val email = rawEmail.trim().lowercase(Locale.ROOT)
        if (email.length > 120 || !Regex("[^\\s@]+@[^\\s@]+\\.[^\\s@]+").matches(email)) invalid()
        val token = Base64.getUrlEncoder().withoutPadding().encodeToString(ByteArray(32).also(random::nextBytes))
        val send =
            database.transaction {
                // Serialize requests for the same contact across backend instances.
                prepareStatement("SELECT pg_advisory_xact_lock(hashtextextended(?, 0))").use {
                    it.setString(1, email)
                    it.execute()
                }
                val recent =
                    prepareStatement("SELECT count(*) FROM onboarding_challenges WHERE email = ? AND created_at > CURRENT_TIMESTAMP - INTERVAL '1 hour'").use {
                        it.setString(1, email)
                        it.executeQuery().use { rows ->
                            rows.next()
                            rows.getInt(1)
                        }
                    }
                if (recent >= 5) return@transaction false
                val exists =
                    prepareStatement("SELECT 1 FROM account_contacts WHERE email = ?").use {
                        it.setString(1, email)
                        it.executeQuery().use { rows -> rows.next() }
                    }
                if ((purpose == "SIGNUP" && exists) || (purpose == "RESET" && !exists)) return@transaction false
                prepareStatement("INSERT INTO onboarding_challenges(id, purpose, email, token_hash, payload, expires_at) VALUES (?, ?, ?, ?, jsonb_build_object('organization', ?::text), CURRENT_TIMESTAMP + INTERVAL '30 minutes')").use {
                    it.setObject(1, UUID.randomUUID())
                    it.setString(2, purpose)
                    it.setString(3, email)
                    it.setString(4, digest(token))
                    it.setString(5, organization)
                    it.executeUpdate()
                }
                true
            }
        if (send) {
            try {
                delivery.send(email, purpose, token)
            } catch (_: Exception) {
                // A failed delivery must not disclose whether an account exists.
                // The challenge expires and the caller can request another message.
            }
        }
    }

    fun complete(
        token: String,
        password: String,
        purpose: String,
        requestId: String,
    ): String {
        if (password.length !in 10..128 || token.length !in 32..100) invalid()
        // Reject random tokens before the expensive password hash. Recheck under lock below.
        val valid =
            database.transaction {
                prepareStatement("SELECT 1 FROM onboarding_challenges WHERE token_hash=? AND purpose=? AND consumed_at IS NULL AND expires_at>CURRENT_TIMESTAMP").use {
                    it.setString(1, digest(token))
                    it.setString(2, purpose)
                    it.executeQuery().use { rows -> rows.next() }
                }
            }
        if (!valid) invalid()
        val passwordHash = hasher.hash(password)
        return database.transaction {
            val challenge =
                prepareStatement("SELECT id, email, payload->>'organization' AS organization FROM onboarding_challenges WHERE token_hash = ? AND purpose = ? AND consumed_at IS NULL AND expires_at > CURRENT_TIMESTAMP FOR UPDATE").use {
                    it.setString(1, digest(token))
                    it.setString(2, purpose)
                    it.executeQuery().use { rows ->
                        if (!rows.next()) invalid()
                        Triple(rows.getObject("id", UUID::class.java), rows.getString("email"), rows.getString("organization"))
                    }
                }
            val userId =
                if (purpose == "SIGNUP") {
                    val id = UUID.randomUUID()
                    val org = UUID.randomUUID()
                    val inserted =
                        prepareStatement("INSERT INTO users(id, username, display_name, password_hash, role) VALUES (?, ?, ?, ?, 'AGENT') ON CONFLICT DO NOTHING").use {
                            it.setObject(1, id)
                            it.setString(2, challenge.second)
                            it.setString(3, challenge.second.substringBefore('@').take(200))
                            it.setString(4, passwordHash)
                            it.executeUpdate()
                        }
                    if (inserted != 1) throw ApiException(409, ErrorCode.CONFLICT, "Inscription indisponible.")
                    prepareStatement("INSERT INTO organizations(id, name, slug) VALUES (?, ?, ?)").use {
                        it.setObject(1, org)
                        it.setString(2, challenge.third)
                        it.setString(3, "org-$org")
                        it.executeUpdate()
                    }
                    prepareStatement("INSERT INTO organization_owners(organization_id, user_id) VALUES (?, ?)").use {
                        it.setObject(1, org)
                        it.setObject(2, id)
                        it.executeUpdate()
                    }
                    prepareStatement("INSERT INTO account_contacts(user_id, email) VALUES (?, ?)").use {
                        it.setObject(1, id)
                        it.setString(2, challenge.second)
                        it.executeUpdate()
                    }
                    prepareStatement("INSERT INTO commerce_funnel(organization_id,stage) VALUES (?,'ORGANIZATION_CREATED')").use {
                        it.setObject(1, org)
                        it.executeUpdate()
                    }
                    writeAudit(id, "SELF_SERVICE_ORGANIZATION_CREATED", "ORGANIZATION", org, requestId = requestId)
                    id
                } else {
                    val id =
                        prepareStatement("SELECT user_id FROM account_contacts WHERE email = ? FOR UPDATE").use {
                            it.setString(1, challenge.second)
                            it.executeQuery().use { rows ->
                                if (!rows.next()) invalid()
                                rows.getObject(1, UUID::class.java)
                            }
                        }
                    prepareStatement("UPDATE users SET password_hash = ?, must_change_password = FALSE, updated_at = CURRENT_TIMESTAMP WHERE id = ? AND active").use {
                        it.setString(1, passwordHash)
                        it.setObject(2, id)
                        if (it.executeUpdate() != 1) invalid()
                    }
                    prepareStatement("UPDATE refresh_tokens SET revoked_at = CURRENT_TIMESTAMP WHERE user_id = ? AND revoked_at IS NULL").use {
                        it.setObject(1, id)
                        it.executeUpdate()
                    }
                    prepareStatement("UPDATE onboarding_challenges SET consumed_at=CURRENT_TIMESTAMP WHERE email=? AND purpose='RESET' AND consumed_at IS NULL").use {
                        it.setString(1, challenge.second)
                        it.executeUpdate()
                    }
                    writeAudit(id, "PASSWORD_RECOVERED", "USER", id, requestId = requestId)
                    id
                }
            prepareStatement("UPDATE onboarding_challenges SET consumed_at = CURRENT_TIMESTAMP WHERE id = ?").use {
                it.setObject(1, challenge.first)
                it.executeUpdate()
            }
            userId.toString()
        }
    }

    private fun digest(value: String): String = MessageDigest.getInstance("SHA-256").digest(value.toByteArray()).joinToString("") { "%02x".format(it) }

    private fun invalid(): Nothing = throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Demande invalide ou lien expiré.")
}
