package com.happiguest.backend.commerce

import com.happiguest.backend.audit.writeAudit
import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.ErrorCode
import com.happiguest.backend.database.DatabaseFactory
import java.util.UUID

open class SandboxPayments(
    private val database: DatabaseFactory,
    private val enabled: Boolean,
    private val providerName: String = "SANDBOX",
) {
    fun settle(
        reference: String,
        externalId: String,
        amount: Long,
        currency: String,
        refund: Boolean,
    ) {
        if (!enabled) throw ApiException(403, ErrorCode.FORBIDDEN, "Fournisseur désactivé.")
        if (externalId.length !in 1..120) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Événement invalide.")
        database.transaction {
            val payment =
                prepareStatement(
                    """
                    SELECT p.id, p.order_id, p.status, o.organization_id, q.sku, q.quantity, q.total_minor, q.currency
                    FROM payment_attempts p JOIN commerce_orders o ON o.id=p.order_id JOIN commerce_quotes q ON q.id=o.quote_id
                    WHERE p.provider=? AND p.provider_reference=? FOR UPDATE OF p,o
                    """.trimIndent(),
                ).use {
                    it.setString(1, providerName)
                    it.setString(2, reference)
                    it.executeQuery().use { r ->
                        if (!r.next()) throw ApiException(404, ErrorCode.NOT_FOUND, "Paiement introuvable.")
                        PaymentRow(r.getObject(1, UUID::class.java), r.getObject(2, UUID::class.java), r.getString(3), r.getObject(4, UUID::class.java), r.getString(5), r.getInt(6), r.getLong(7), r.getString(8).trim())
                    }
                }
            if (payment.amount != amount || payment.currency != currency) throw ApiException(409, ErrorCode.CONFLICT, "Montant incohérent.")
            val kind = if (refund) "REFUNDED" else "CAPTURED"
            val inserted =
                prepareStatement("INSERT INTO payment_events(provider,external_id,attempt_id,kind) VALUES (?,?,?,?) ON CONFLICT DO NOTHING").use {
                    it.setString(1, providerName)
                    it.setString(2, externalId)
                    it.setObject(3, payment.id)
                    it.setString(4, kind)
                    it.executeUpdate()
                }
            if (inserted == 0) {
                val same =
                    prepareStatement("SELECT 1 FROM payment_events WHERE provider=? AND external_id=? AND attempt_id=? AND kind=?").use {
                        it.setString(1, providerName)
                        it.setString(2, externalId)
                        it.setObject(3, payment.id)
                        it.setString(4, kind)
                        it.executeQuery().use { r -> r.next() }
                    }
                if (!same) throw ApiException(409, ErrorCode.IDEMPOTENCY_CONFLICT, "Événement déjà utilisé.")
                return@transaction
            }
            if (payment.status == kind) return@transaction
            if ((!refund && payment.status != "PENDING") || (refund && payment.status != "CAPTURED")) throw ApiException(409, ErrorCode.CONFLICT, "Transition invalide.")
            if (refund) {
                val changed =
                    prepareStatement("UPDATE commercial_entitlements SET revoked=TRUE WHERE order_id=? AND consumed=0").use {
                        it.setObject(1, payment.order)
                        it.executeUpdate()
                    }
                if (changed != 1) throw ApiException(409, ErrorCode.CONFLICT, "Droits déjà consommés.")
            } else {
                prepareStatement("INSERT INTO commercial_entitlements(id,organization_id,order_id,sku,granted) VALUES (?,?,?,?,?)").use {
                    it.setObject(1, UUID.randomUUID())
                    it.setObject(2, payment.org)
                    it.setObject(3, payment.order)
                    it.setString(4, payment.sku)
                    it.setInt(5, payment.quantity)
                    it.executeUpdate()
                }
            }
            prepareStatement("UPDATE payment_attempts SET status=? WHERE id=?").use {
                it.setString(1, kind)
                it.setObject(2, payment.id)
                it.executeUpdate()
            }
            prepareStatement("UPDATE commerce_orders SET status=? WHERE id=?").use {
                it.setString(1, if (refund) "REFUNDED" else "PAID")
                it.setObject(2, payment.order)
                it.executeUpdate()
            }
            if (!refund) {
                prepareStatement("INSERT INTO commerce_funnel(organization_id,stage) VALUES (?,'PAYMENT_CONFIRMED')").use {
                    it.setObject(1, payment.org)
                    it.executeUpdate()
                }
            }
            writeAudit(null, if (refund) "ORDER_REFUNDED" else "ORDER_PAID", "ORDER", payment.order, requestId = externalId)
        }
    }

    private data class PaymentRow(
        val id: UUID,
        val order: UUID,
        val status: String,
        val org: UUID,
        val sku: String,
        val quantity: Int,
        val amount: Long,
        val currency: String,
    )
}
