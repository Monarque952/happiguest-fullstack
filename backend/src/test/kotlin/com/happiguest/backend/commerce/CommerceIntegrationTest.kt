package com.happiguest.backend.commerce

import com.happiguest.backend.common.ApiException
import com.happiguest.backend.config.AppConfig
import com.happiguest.backend.database.DatabaseFactory
import com.happiguest.backend.onboarding.ContactDelivery
import com.happiguest.backend.onboarding.OnboardingService
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.postgresql.PostgreSQLContainer
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull

@Testcontainers
class CommerceIntegrationTest {
    companion object {
        @Container
        @JvmStatic
        val postgres = PostgreSQLContainer("postgres:16-alpine")
    }

    @Test
    fun `verified signup quote order settlement and quota remain isolated and idempotent`() {
        val config =
            AppConfig.fromEnvironment(
                mapOf(
                    "DATABASE_URL" to postgres.jdbcUrl,
                    "DATABASE_USER" to postgres.username,
                    "DATABASE_PASSWORD" to postgres.password,
                    "JWT_SECRET" to "12345678901234567890123456789012",
                ),
            )
        val db = DatabaseFactory(config)
        db.connect()
        try {
            var token: String? = null
            val onboarding = OnboardingService(db, ContactDelivery { _, _, value -> token = value })
            onboarding.requestSignup("owner@example.test", "Test organization")
            val user = UUID.fromString(onboarding.complete(assertNotNull(token), "test-password-123", "SIGNUP", "signup"))
            assertFailsWith<ApiException> { onboarding.complete(assertNotNull(token), "test-password-123", "SIGNUP", "repeat") }
            val commerce = CommerceService(db, true)
            val flags = FeatureFlagService(db)
            val org = UUID.fromString(commerce.organizations(user).single().getValue("id"))
            val other = UUID.randomUUID()
            assertFailsWith<ApiException> { commerce.quote(other, org, QuoteRequest("HG-INV-SELF", "CD", "USD", 2)) }
            commerce.publishCatalog(CatalogRequest(1, "HG-INV-SELF", "CD", "USD", 130, 1, 100, 0, 0), user, "catalog")
            commerce.publishCatalog(CatalogRequest(1, "HG-INV-ASSIST", "CD", "USD", 250, 1, 100, 0, 0), user, "assist")
            assertEquals(listOf("HG-INV-ASSIST", "HG-INV-SELF"), commerce.catalog(" cd ", " usd ").map { it.sku })
            assertEquals(true, commerce.catalog("CD", "USD").single { it.sku == "HG-INV-ASSIST" }.reservationRequired)
            assertFailsWith<ApiException> { commerce.quote(user, org, QuoteRequest("HG-INV-ASSIST", "CD", "USD", 2)) }
            val quote = commerce.quote(user, org, QuoteRequest("HG-INV-SELF", "CD", "USD", 2))
            assertEquals(260, quote.totalMinor)
            val order = commerce.order(user, org, UUID.fromString(quote.id), "order-key", "order")
            assertEquals(order, commerce.order(user, org, UUID.fromString(quote.id), "order-key", "repeat"))
            assertFailsWith<ApiException> { commerce.startPayment(user, org, UUID.fromString(order.id)) }
            commerce.setFlag(org, true, user, "flag")
            val reference = commerce.startPayment(user, org, UUID.fromString(order.id))
            val sandbox = SandboxPayments(db, true)
            assertFailsWith<ApiException> { sandbox.settle(reference, "bad", 1, "USD", false) }
            sandbox.settle(reference, "capture", 260, "USD", false)
            assertEquals(0, commerce.reconciliation(org).values.sum())
            sandbox.settle(reference, "capture", 260, "USD", false)
            db.transaction { commerce.consume(this, org, "HG-INV-SELF", 1, "issue-1") }
            db.transaction { commerce.consume(this, org, "HG-INV-SELF", 1, "issue-1") }
            assertFailsWith<ApiException> { sandbox.settle(reference, "refund", 260, "USD", true) }
            assertFailsWith<ApiException> { db.transaction { commerce.consume(this, org, "HG-INV-SELF", 2, "issue-2") } }
            db.transaction {
                prepareStatement("UPDATE commerce_orders SET status='PENDING' WHERE id=?").use {
                    it.setObject(1, UUID.fromString(order.id))
                    it.executeUpdate()
                }
            }
            assertEquals(1, commerce.reconciliation(org).getValue("pendingMismatches"))
            flags.update(org, "p2.checkout", FeatureFlagUpdate(enabled = true), user, "flag-update")
            assertEquals(true, flags.list(user, org).single { it.flagKey == "p2.checkout" }.enabled)
            assertEquals(true, flags.isEnabled(org, "p2.checkout", user))
            assertFailsWith<ApiException> { flags.update(org, "Invalid Key", FeatureFlagUpdate(true), user, "invalid") }
        } finally {
            db.close()
        }
    }
}
