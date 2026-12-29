package com.happiguest.backend.fairscale

import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.CurrentUser
import com.happiguest.backend.common.ErrorCode
import com.happiguest.backend.common.Role
import com.happiguest.backend.database.DatabaseFactory
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.sql.Connection
import java.time.Instant
import java.util.UUID
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

class FairScaleBillingService(
    private val database: DatabaseFactory,
    private val client: FairScaleClient,
    private val webhookSecret: String,
) {
    fun checkoutQuote(
        organizationId: UUID,
        request: FairScaleQuoteCheckoutRequest,
        actor: CurrentUser,
    ): FairScaleOrderCheckoutResponse {
        requireOrganizationAccess(organizationId, actor)
        val quoteId =
            try {
                UUID.fromString(request.quoteId.trim())
            } catch (_: IllegalArgumentException) {
                throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Devis invalide.")
            }
        val country = request.country.trim().uppercase()
        val phone = request.phone.trim()
        if (country.length !in 2..3 || phone.length !in 5..40) {
            throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Pays ou téléphone invalides.")
        }
        val snapshot =
            database.transaction {
                prepareStatement(
                    "SELECT id, sku, currency, total_minor FROM commerce_quotes WHERE id=? AND organization_id=? AND expires_at>CURRENT_TIMESTAMP",
                ).use {
                    it.setObject(1, quoteId)
                    it.setObject(2, organizationId)
                    it.executeQuery().use { rows ->
                        if (!rows.next()) throw ApiException(404, ErrorCode.NOT_FOUND, "Devis introuvable ou expiré.")
                        QuoteSnapshot(
                            rows.getObject("id", UUID::class.java),
                            rows.getString("sku"),
                            rows.getString("currency").trim(),
                            rows.getLong("total_minor"),
                        )
                    }
                }
            }
        val externalRef = "happiguest:organization:$organizationId:quote:${snapshot.id}"
        val existing = database.transaction { findByExternalRef(externalRef) }
        if (existing != null) return existing.toOrderResponse(snapshot.id.toString())
        return createOneTimeBilling(
            organizationId,
            FairScaleOrderCheckoutRequest(
                orderRef = snapshot.id.toString(),
                currency = snapshot.currency,
                country = country,
                phone = phone,
                lineItems = listOf(FairScaleOrderLine(snapshot.sku, "HappiGuest ${snapshot.sku}", 1, snapshot.totalMinor)),
            ),
            externalRef,
        )
    }

    fun checkoutOrder(
        organizationId: UUID,
        request: FairScaleOrderCheckoutRequest,
        actor: CurrentUser,
    ): FairScaleOrderCheckoutResponse {
        requireOrganizationAccess(organizationId, actor)
        val normalizedRequest = FairScaleRequestValidator.order(request)
        val externalRef = "happiguest:organization:$organizationId:order:${normalizedRequest.orderRef}"
        val existing = database.transaction { findByExternalRef(externalRef) }
        if (existing != null) {
            return existing.toOrderResponse(normalizedRequest.orderRef)
        }
        return createOneTimeBilling(organizationId, normalizedRequest, externalRef)
    }

    private fun createOneTimeBilling(
        organizationId: UUID,
        normalizedRequest: FairScaleOrderCheckoutRequest,
        externalRef: String,
    ): FairScaleOrderCheckoutResponse {
        val remote =
            client.checkoutOrder(
                externalRef,
                normalizedRequest,
                organizationId.toString(),
                "happiguest:$organizationId:order:${normalizedRequest.orderRef}",
            )
        val id = UUID.randomUUID()
        database.transaction {
            prepareStatement(
                """
                INSERT INTO fairscale_billing_records(
                    id, organization_id, external_ref, fairscale_invoice_id,
                    fairscale_payment_intent_id, plan_code, billing_period,
                    billing_mode, line_items, amount_minor, currency, status
                ) VALUES (?, ?, ?, ?, ?, 'ORDER', 'ONE_TIME', 'ONE_TIME', ?::jsonb, ?, ?, ?)
                """.trimIndent(),
            ).use {
                it.setObject(1, id)
                it.setObject(2, organizationId)
                it.setString(3, externalRef)
                it.setString(4, remote.invoiceId)
                it.setString(5, remote.paymentIntentId)
                it.setString(6, Json.encodeToString(normalizedRequest.lineItems))
                it.setLong(7, remote.amountMinor.toLong())
                it.setString(8, remote.currency)
                it.setString(9, remote.status)
                it.executeUpdate()
            }
        }
        return FairScaleOrderCheckoutResponse(
            billingId = id.toString(),
            organizationId = organizationId.toString(),
            orderRef = normalizedRequest.orderRef,
            amountMinor = remote.amountMinor,
            currency = remote.currency,
            status = remote.status,
            fairscaleInvoiceId = remote.invoiceId,
            fairscalePaymentIntentId = remote.paymentIntentId,
        )
    }

    fun list(
        organizationId: UUID,
        actor: CurrentUser,
    ): List<FairScaleBillingSummary> {
        requireOrganizationAccess(organizationId, actor)
        return database.transaction {
            prepareStatement(
                "SELECT id, plan_code, billing_period, amount_minor, currency, status, created_at FROM fairscale_billing_records WHERE organization_id=? ORDER BY created_at DESC LIMIT 100",
            ).use {
                it.setObject(1, organizationId)
                it.executeQuery().use { rows ->
                    buildList {
                        while (rows.next()) {
                            add(
                                FairScaleBillingSummary(
                                    billingId = rows.getObject("id", UUID::class.java).toString(),
                                    planCode = rows.getString("plan_code"),
                                    billingPeriod = rows.getString("billing_period"),
                                    amountMinor = rows.getLong("amount_minor").toString(),
                                    currency = rows.getString("currency").trim(),
                                    status = rows.getString("status"),
                                    createdAt = rows.getTimestamp("created_at").toInstant().toString(),
                                ),
                            )
                        }
                    }
                }
            }
        }
    }

    fun checkout(
        organizationId: UUID,
        request: FairScaleCheckoutRequest,
        actor: CurrentUser,
    ): FairScaleCheckoutResponse {
        requireOrganizationAccess(organizationId, actor)
        val normalizedRequest = FairScaleRequestValidator.subscription(request)
        val externalRef = "happiguest:organization:$organizationId:${normalizedRequest.planCode}:${normalizedRequest.billingPeriod}"
        val existing = database.transaction { findByExternalRef(externalRef) }
        if (existing != null) return existing.toResponse()
        val remote =
            client.checkout(
                externalRef,
                normalizedRequest,
                organizationId.toString(),
                "happiguest:$organizationId:${normalizedRequest.planCode}:${normalizedRequest.billingPeriod}",
            )
        val id = UUID.randomUUID()
        database.transaction {
            prepareStatement(
                """
                INSERT INTO fairscale_billing_records(
                    id, organization_id, external_ref, fairscale_quote_id,
                    fairscale_subscription_id, fairscale_invoice_id,
                    fairscale_payment_intent_id, plan_code, billing_period,
                    amount_minor, currency, status
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """.trimIndent(),
            ).use {
                it.setObject(1, id)
                it.setObject(2, organizationId)
                it.setString(3, externalRef)
                it.setString(4, remote.quoteId)
                it.setString(5, remote.subscriptionId)
                it.setString(6, remote.invoiceId)
                it.setString(7, remote.paymentIntentId)
                it.setString(8, normalizedRequest.planCode)
                it.setString(9, normalizedRequest.billingPeriod)
                it.setLong(10, remote.amountMinor.toLong())
                it.setString(11, remote.currency)
                it.setString(12, remote.status)
                it.executeUpdate()
            }
        }
        return FairScaleCheckoutResponse(
            billingId = id.toString(),
            organizationId = organizationId.toString(),
            planCode = normalizedRequest.planCode,
            billingPeriod = normalizedRequest.billingPeriod,
            amountMinor = remote.amountMinor,
            currency = remote.currency,
            status = remote.status,
            fairscaleSubscriptionId = remote.subscriptionId,
            fairscaleInvoiceId = remote.invoiceId,
            fairscalePaymentIntentId = remote.paymentIntentId,
        )
    }

    fun status(
        organizationId: UUID,
        billingId: UUID,
        actor: CurrentUser,
    ): FairScaleBillingStatus {
        requireOrganizationAccess(organizationId, actor)
        return database.transaction {
            findById(organizationId, billingId)?.toStatus()
                ?: throw ApiException(404, ErrorCode.NOT_FOUND, "Facturation introuvable.")
        }
    }

    fun receiveWebhook(
        rawBody: String,
        signature: String?,
        eventId: String?,
        eventType: String?,
    ): Boolean {
        verifySignature(rawBody, signature)
        val id = eventId?.trim().takeUnless { it.isNullOrBlank() } ?: throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Identifiant de webhook manquant.")
        return database.transaction {
            val inserted =
                prepareStatement("INSERT INTO fairscale_webhook_events(event_id, event_type) VALUES (?, ?) ON CONFLICT (event_id) DO NOTHING").use {
                    it.setString(1, id)
                    it.setString(2, eventType ?: "unknown")
                    it.executeUpdate()
                }
            if (inserted == 0) return@transaction false
            val data = Json.parseToJsonElement(rawBody).jsonObject["data"]?.jsonObject ?: return@transaction true
            val paymentIntentId = data["paymentIntentId"]?.jsonPrimitive?.content
            val invoiceId = data["invoiceId"]?.jsonPrimitive?.content
            val subscriptionId = data["subscriptionId"]?.jsonPrimitive?.content
            val status =
                data["status"]?.jsonPrimitive?.content ?: when (eventType) {
                    "invoice.paid" -> "SUCCEEDED"
                    else -> null
                }
            if (status != null) {
                val matches =
                    prepareStatement("SELECT id, status FROM fairscale_billing_records WHERE fairscale_payment_intent_id = ? OR fairscale_invoice_id = ? OR fairscale_subscription_id = ? FOR UPDATE").use {
                        it.setString(1, paymentIntentId)
                        it.setString(2, invoiceId)
                        it.setString(3, subscriptionId)
                        it.executeQuery().use { rows ->
                            buildList {
                                while (rows.next()) add(rows.getObject("id", UUID::class.java) to rows.getString("status"))
                            }
                        }
                    }
                matches.forEach { (billingId, currentStatus) ->
                    if (FairScaleStatusPolicy.shouldApply(currentStatus, status)) {
                        prepareStatement("UPDATE fairscale_billing_records SET status = ?, last_event_id = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?").use {
                            it.setString(1, status)
                            it.setString(2, id)
                            it.setObject(3, billingId)
                            it.executeUpdate()
                        }
                    }
                }
            }
            true
        }
    }

    private fun verifySignature(
        rawBody: String,
        header: String?,
    ) {
        if (webhookSecret.isBlank()) throw ApiException(503, ErrorCode.INTERNAL_ERROR, "Webhook FairScale non configuré.")
        val values =
            header
                .orEmpty()
                .split(',')
                .mapNotNull { part -> part.split('=', limit = 2).takeIf { it.size == 2 }?.let { it[0] to it[1] } }
                .toMap()
        val timestamp = values["t"] ?: throw ApiException(401, ErrorCode.UNAUTHORIZED, "Signature FairScale absente.")
        val provided = values["v1"] ?: throw ApiException(401, ErrorCode.UNAUTHORIZED, "Signature FairScale invalide.")
        val epoch = timestamp.toLongOrNull() ?: throw ApiException(401, ErrorCode.UNAUTHORIZED, "Signature FairScale invalide.")
        if (kotlin.math.abs(Instant.now().epochSecond - epoch) > 300) throw ApiException(401, ErrorCode.UNAUTHORIZED, "Signature FairScale expirée.")
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(webhookSecret.toByteArray(), "HmacSHA256"))
        val expected = mac.doFinal("$timestamp.$rawBody".toByteArray()).joinToString("") { "%02x".format(it) }
        if (!java.security.MessageDigest.isEqual(expected.toByteArray(), provided.toByteArray())) throw ApiException(401, ErrorCode.UNAUTHORIZED, "Signature FairScale invalide.")
    }

    private fun requireOrganizationAccess(
        id: UUID,
        actor: CurrentUser,
    ) {
        database.transaction {
            val allowed =
                actor.role == Role.ADMIN ||
                    prepareStatement("SELECT 1 FROM event_memberships em JOIN events e ON e.id = em.event_id WHERE em.user_id = ? AND e.organization_id = ? AND em.status = 'ACTIVE' AND em.role IN ('ORG_ADMIN', 'EVENT_OWNER') LIMIT 1").use {
                        it.setObject(1, actor.id)
                        it.setObject(2, id)
                        it.executeQuery().use { rows ->
                            rows.next()
                        }
                    }
            if (!allowed) throw ApiException(403, ErrorCode.FORBIDDEN, "Accès à cette organisation refusé.")
        }
    }

    private fun Connection.findByExternalRef(ref: String) =
        prepareStatement("SELECT * FROM fairscale_billing_records WHERE external_ref = ?").use {
            it.setString(1, ref)
            it.executeQuery().use { rows -> if (rows.next()) read(rows) else null }
        }

    private fun Connection.findById(
        org: UUID,
        id: UUID,
    ) = prepareStatement("SELECT * FROM fairscale_billing_records WHERE id = ? AND organization_id = ?").use {
        it.setObject(1, id)
        it.setObject(2, org)
        it.executeQuery().use { rows -> if (rows.next()) read(rows) else null }
    }

    private fun read(rows: java.sql.ResultSet) =
        FairScaleBillingRow(
            rows.getObject("id", UUID::class.java),
            rows.getObject("organization_id", UUID::class.java),
            rows.getString("plan_code"),
            rows.getString("billing_period"),
            rows.getLong("amount_minor").toString(),
            rows.getString("currency").trim(),
            rows.getString("status"),
            rows.getString("fairscale_subscription_id"),
            rows.getString("fairscale_invoice_id"),
            rows.getString("fairscale_payment_intent_id"),
        )

    private fun FairScaleBillingRow.toResponse() = FairScaleCheckoutResponse(id.toString(), organizationId.toString(), planCode, billingPeriod, amountMinor, currency, status, subscriptionId!!, invoiceId!!, paymentIntentId!!)

    private fun FairScaleBillingRow.toStatus() = FairScaleBillingStatus(id.toString(), status, subscriptionId, invoiceId, paymentIntentId)

    private fun FairScaleBillingRow.toOrderResponse(orderRef: String) = FairScaleOrderCheckoutResponse(id.toString(), organizationId.toString(), orderRef, amountMinor, currency, status, invoiceId!!, paymentIntentId!!)
}

private data class QuoteSnapshot(
    val id: UUID,
    val sku: String,
    val currency: String,
    val totalMinor: Long,
)

private data class FairScaleBillingRow(
    val id: UUID,
    val organizationId: UUID,
    val planCode: String,
    val billingPeriod: String,
    val amountMinor: String,
    val currency: String,
    val status: String,
    val subscriptionId: String?,
    val invoiceId: String?,
    val paymentIntentId: String?,
)
