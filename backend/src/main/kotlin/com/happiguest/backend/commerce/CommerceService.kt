package com.happiguest.backend.commerce

import com.happiguest.backend.audit.writeAudit
import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.ErrorCode
import com.happiguest.backend.database.DatabaseFactory
import kotlinx.serialization.Serializable
import java.math.BigDecimal
import java.sql.Connection
import java.util.UUID

@Serializable
data class QuoteRequest(
    val sku: String,
    val country: String,
    val currency: String,
    val quantity: Int,
)

@Serializable
data class QuoteView(
    val id: String,
    val sku: String,
    val currency: String,
    val quantity: Int,
    val unitMinor: Long,
    val discountMinor: Long,
    val taxMinor: Long,
    val totalMinor: Long,
    val expiresAt: String,
)

@Serializable
data class OrderView(
    val id: String,
    val quoteId: String,
    val status: String,
)

class CommerceService(
    private val database: DatabaseFactory,
    private val sandboxEnabled: Boolean = false,
    private val pawaPay: PawaPayClient? = null,
) {
    private fun Connection.requireOwner(
        user: UUID,
        org: UUID,
    ) {
        val allowed =
            prepareStatement("SELECT 1 FROM organization_owners o JOIN organizations g ON g.id=o.organization_id WHERE o.user_id=? AND o.organization_id=? AND g.status='ACTIVE'").use {
                it.setObject(1, user)
                it.setObject(2, org)
                it.executeQuery().use { rows -> rows.next() }
            }
        if (!allowed) throw ApiException(403, ErrorCode.FORBIDDEN, "Accès à cette organisation refusé.")
    }

    fun quote(
        user: UUID,
        org: UUID,
        input: QuoteRequest,
    ): QuoteView =
        database.transaction {
            requireOwner(user, org)
            if (input.sku != "HG-INV-SELF") {
                throw ApiException(409, ErrorCode.CONFLICT, "Cette prestation nécessite un devis avec réservation.")
            }
            val row =
                prepareStatement("SELECT * FROM commerce_catalog WHERE sku=? AND country=? AND currency=? AND published ORDER BY version DESC LIMIT 1").use {
                    it.setString(1, input.sku)
                    it.setString(2, input.country)
                    it.setString(3, input.currency)
                    it.executeQuery().use { r ->
                        if (!r.next()) throw ApiException(404, ErrorCode.NOT_FOUND, "Offre indisponible.")
                        listOf(r.getLong("version"), r.getLong("unit_minor"), r.getLong("min_qty"), r.getLong("max_qty"), r.getLong("discount_bps"), r.getLong("tax_bps"))
                    }
                }
            if (input.quantity.toLong() !in row[2]..row[3] || input.quantity > 1_000_000) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Quantité invalide.")
            val base = Math.multiplyExact(row[1], input.quantity.toLong())
            val discount = Math.multiplyExact(base, row[4]) / 10000
            val tax = Math.multiplyExact(base - discount, row[5]) / 10000
            val total = Math.addExact(base - discount, tax)
            if (total <= 0) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Total invalide.")
            val id = UUID.randomUUID()
            val expiry =
                prepareStatement(
                    "INSERT INTO commerce_quotes(id,organization_id,catalog_version,sku,country,currency,quantity,unit_minor,discount_minor,tax_minor,total_minor,expires_at) VALUES (?,?,?,?,?,?,?,?,?,?,?,CURRENT_TIMESTAMP + INTERVAL '15 minutes') RETURNING expires_at",
                ).use {
                    it.setObject(1, id)
                    it.setObject(2, org)
                    it.setInt(3, row[0].toInt())
                    it.setString(4, input.sku)
                    it.setString(5, input.country)
                    it.setString(6, input.currency)
                    it.setInt(7, input.quantity)
                    it.setLong(8, row[1])
                    it.setLong(9, discount)
                    it.setLong(10, tax)
                    it.setLong(11, total)
                    it.executeQuery().use { r ->
                        r.next()
                        r.getTimestamp(1).toInstant().toString()
                    }
                }
            prepareStatement("INSERT INTO commerce_funnel(organization_id,stage) VALUES (?,'QUOTE_CREATED')").use {
                it.setObject(1, org)
                it.executeUpdate()
            }
            QuoteView(id.toString(), input.sku, input.currency, input.quantity, row[1], discount, tax, total, expiry)
        }

    fun order(
        user: UUID,
        org: UUID,
        quoteId: UUID,
        key: String,
        requestId: String,
    ): OrderView =
        database.transaction {
            requireOwner(user, org)
            if (key.length !in 1..120 || key.isBlank()) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Clé de requête invalide.")
            prepareStatement("SELECT pg_advisory_xact_lock(hashtextextended(?, 0))").use {
                it.setString(1, "$org:$key")
                it.execute()
            }
            val existing =
                prepareStatement("SELECT id,quote_id,status FROM commerce_orders WHERE organization_id=? AND request_key=?").use {
                    it.setObject(1, org)
                    it.setString(2, key)
                    it.executeQuery().use { r -> if (r.next()) OrderView(r.getObject(1).toString(), r.getObject(2).toString(), r.getString(3)) else null }
                }
            if (existing != null) {
                if (existing.quoteId != quoteId.toString()) throw ApiException(409, ErrorCode.IDEMPOTENCY_CONFLICT, "Clé déjà utilisée.")
                return@transaction existing
            }
            val valid =
                prepareStatement("SELECT 1 FROM commerce_quotes WHERE id=? AND organization_id=? AND expires_at>CURRENT_TIMESTAMP FOR UPDATE").use {
                    it.setObject(1, quoteId)
                    it.setObject(2, org)
                    it.executeQuery().use { r -> r.next() }
                }
            if (!valid) throw ApiException(404, ErrorCode.NOT_FOUND, "Devis introuvable ou expiré.")
            val id = UUID.randomUUID()
            try {
                prepareStatement("INSERT INTO commerce_orders(id,organization_id,quote_id,request_key,status) VALUES (?,?,?,?,'PENDING')").use {
                    it.setObject(1, id)
                    it.setObject(2, org)
                    it.setObject(3, quoteId)
                    it.setString(4, key)
                    it.executeUpdate()
                }
            } catch (e: java.sql.SQLException) {
                if (e.sqlState == "23505") throw ApiException(409, ErrorCode.CONFLICT, "Devis déjà commandé.")
                throw e
            }
            prepareStatement("INSERT INTO commerce_funnel(organization_id,stage) VALUES (?,'ORDER_CREATED')").use {
                it.setObject(1, org)
                it.executeUpdate()
            }
            writeAudit(user, "ORDER_CREATED", "ORDER", id, requestId = requestId)
            OrderView(id.toString(), quoteId.toString(), "PENDING")
        }

    fun orders(
        user: UUID,
        org: UUID,
    ): List<OrderView> =
        database.transaction {
            requireOwner(user, org)
            prepareStatement("SELECT id,quote_id,status FROM commerce_orders WHERE organization_id=? ORDER BY created_at DESC").use {
                it.setObject(1, org)
                it.executeQuery().use { r -> buildList { while (r.next()) add(OrderView(r.getObject(1).toString(), r.getObject(2).toString(), r.getString(3))) } }
            }
        }

    fun startPayment(
        user: UUID,
        org: UUID,
        orderId: UUID,
        phoneNumber: String? = null,
        provider: String? = null,
    ): String =
        database.transaction {
            requireOwner(user, org)
            val enabled =
                prepareStatement("SELECT checkout_enabled FROM commerce_flags WHERE organization_id=?").use {
                    it.setObject(1, org)
                    it.executeQuery().use { r -> r.next() && r.getBoolean(1) }
                }
            if ((!sandboxEnabled && pawaPay == null) || !enabled) throw ApiException(409, ErrorCode.CONFLICT, "Paiement indisponible.")
            val status =
                prepareStatement("SELECT status FROM commerce_orders WHERE id=? AND organization_id=? FOR UPDATE").use {
                    it.setObject(1, orderId)
                    it.setObject(2, org)
                    it.executeQuery().use { r ->
                        if (!r.next()) throw ApiException(404, ErrorCode.NOT_FOUND, "Commande introuvable.")
                        r.getString(1)
                    }
                }
            if (status != "PENDING") throw ApiException(409, ErrorCode.CONFLICT, "Commande non payable.")
            if (pawaPay != null) {
                val details =
                    prepareStatement("SELECT q.total_minor, q.currency FROM commerce_orders o JOIN commerce_quotes q ON q.id=o.quote_id WHERE o.id=? AND o.organization_id=?").use {
                        it.setObject(1, orderId)
                        it.setObject(2, org)
                        it.executeQuery().use { r ->
                            if (!r.next()) throw ApiException(404, ErrorCode.NOT_FOUND, "Commande introuvable.")
                            r.getLong(1) to r.getString(2).trim()
                        }
                    }
                if (phoneNumber.isNullOrBlank() || provider.isNullOrBlank()) {
                    throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Téléphone et opérateur requis pour PawaPay.")
                }
                val reference = UUID.randomUUID()
                prepareStatement("INSERT INTO payment_attempts(id,order_id,provider,provider_reference,status) VALUES (?,?, 'PAWAPAY',?,'PENDING') ON CONFLICT (order_id) DO NOTHING").use {
                    it.setObject(1, UUID.randomUUID())
                    it.setObject(2, orderId)
                    it.setString(3, reference.toString())
                    it.executeUpdate()
                }
                val storedReference =
                    prepareStatement("SELECT provider_reference FROM payment_attempts WHERE order_id=? AND provider='PAWAPAY'").use {
                        it.setObject(1, orderId)
                        it.executeQuery().use { r -> if (r.next()) UUID.fromString(r.getString(1)) else reference }
                    }
                val result =
                    pawaPay.initiateDeposit(
                        storedReference,
                        phoneNumber,
                        provider,
                        BigDecimal.valueOf(details.first, 2).toPlainString(),
                        details.second,
                        orderId.toString(),
                        "HappiGuest",
                    )
                if (result.status == "REJECTED") throw ApiException(409, ErrorCode.CONFLICT, "Paiement PawaPay refusé.")
                storedReference.toString()
            } else {
                val sandbox: PaymentProvider = SandboxPaymentProvider()
                val reference = sandbox.initiate(orderId)
                prepareStatement("INSERT INTO payment_attempts(id,order_id,provider,provider_reference,status) VALUES (?,?,?,?,'PENDING') ON CONFLICT (order_id) DO NOTHING").use {
                    it.setObject(1, UUID.randomUUID())
                    it.setObject(2, orderId)
                    it.setString(3, sandbox.name)
                    it.setString(4, reference)
                    it.executeUpdate()
                }
                reference
            }
        }

    fun consume(
        connection: Connection,
        org: UUID,
        sku: String,
        quantity: Int,
        key: String,
    ) {
        if (quantity <= 0 || key.length !in 1..120) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Consommation invalide.")
        with(connection) {
            prepareStatement("SELECT pg_advisory_xact_lock(hashtextextended(?, 0))").use {
                it.setString(1, "$org:$sku:$key")
                it.execute()
            }
            val prior =
                prepareStatement("SELECT l.delta FROM entitlement_ledger l JOIN commercial_entitlements e ON e.id=l.entitlement_id WHERE e.organization_id=? AND e.sku=? AND l.operation_key=?").use {
                    it.setObject(1, org)
                    it.setString(2, sku)
                    it.setString(3, key)
                    it.executeQuery().use { r -> if (r.next()) r.getInt(1) else null }
                }
            if (prior != null) {
                if (prior != quantity) throw ApiException(409, ErrorCode.IDEMPOTENCY_CONFLICT, "Clé déjà utilisée.")
                return
            }
            val entitlement =
                prepareStatement("SELECT id FROM commercial_entitlements WHERE organization_id=? AND sku=? AND NOT revoked AND granted-consumed>=? ORDER BY id LIMIT 1 FOR UPDATE").use {
                    it.setObject(1, org)
                    it.setString(2, sku)
                    it.setInt(3, quantity)
                    it.executeQuery().use { r -> if (r.next()) r.getObject(1, UUID::class.java) else null }
                } ?: throw ApiException(409, ErrorCode.CAPACITY_EXCEEDED, "Droits insuffisants.")
            prepareStatement("INSERT INTO entitlement_ledger(id,entitlement_id,operation_key,delta) VALUES (?,?,?,?)").use {
                it.setObject(1, UUID.randomUUID())
                it.setObject(2, entitlement)
                it.setString(3, key)
                it.setInt(4, quantity)
                it.executeUpdate()
            }
            prepareStatement("UPDATE commercial_entitlements SET consumed=consumed+? WHERE id=?").use {
                it.setInt(1, quantity)
                it.setObject(2, entitlement)
                it.executeUpdate()
            }
        }
    }

    fun entitlements(
        user: UUID,
        org: UUID,
    ): List<Map<String, String>> =
        database.transaction {
            requireOwner(user, org)
            prepareStatement("SELECT id,sku,granted,consumed,revoked FROM commercial_entitlements WHERE organization_id=? ORDER BY id").use {
                it.setObject(1, org)
                it.executeQuery().use { r ->
                    buildList {
                        while (r.next()) add(mapOf("id" to r.getObject(1).toString(), "sku" to r.getString(2), "granted" to r.getInt(3).toString(), "consumed" to r.getInt(4).toString(), "revoked" to r.getBoolean(5).toString()))
                    }
                }
            }
        }

    fun setFlag(
        org: UUID,
        enabled: Boolean,
        actor: UUID,
        requestId: String,
    ) = database.transaction {
        prepareStatement("INSERT INTO commerce_flags(organization_id,checkout_enabled) VALUES (?,?) ON CONFLICT (organization_id) DO UPDATE SET checkout_enabled=EXCLUDED.checkout_enabled").use {
            it.setObject(1, org)
            it.setBoolean(2, enabled)
            it.executeUpdate()
        }
        writeAudit(actor, "CHECKOUT_FLAG_UPDATED", "ORGANIZATION", org, requestId = requestId)
    }

    /** Internal consistency check. A real provider must additionally reconcile against its own ledger. */
    fun reconciliation(org: UUID): Map<String, Int> =
        database.transaction {
            prepareStatement(
                """
                SELECT
                  count(*) FILTER (WHERE o.status = 'PAID' AND
                    (p.status IS DISTINCT FROM 'CAPTURED' OR e.id IS NULL OR e.revoked OR
                     NOT EXISTS (SELECT 1 FROM payment_events v WHERE v.attempt_id=p.id AND v.kind='CAPTURED'))),
                  count(*) FILTER (WHERE o.status = 'REFUNDED' AND
                    (p.status IS DISTINCT FROM 'REFUNDED' OR e.id IS NULL OR NOT e.revoked OR e.consumed <> 0 OR
                     NOT EXISTS (SELECT 1 FROM payment_events v WHERE v.attempt_id=p.id AND v.kind='REFUNDED'))),
                  count(*) FILTER (WHERE o.status = 'PENDING' AND
                    (p.status IN ('CAPTURED','REFUNDED') OR e.id IS NOT NULL))
                FROM commerce_orders o
                LEFT JOIN payment_attempts p ON p.order_id=o.id
                LEFT JOIN commercial_entitlements e ON e.order_id=o.id
                WHERE o.organization_id=?
                """.trimIndent(),
            ).use {
                it.setObject(1, org)
                it.executeQuery().use { rows ->
                    rows.next()
                    mapOf("paidMismatches" to rows.getInt(1), "refundMismatches" to rows.getInt(2), "pendingMismatches" to rows.getInt(3))
                }
            }
        }

    fun organizations(user: UUID): List<Map<String, String>> =
        database.transaction {
            prepareStatement("SELECT g.id,g.name FROM organizations g JOIN organization_owners o ON o.organization_id=g.id WHERE o.user_id=? AND g.status='ACTIVE'").use {
                it.setObject(1, user)
                it.executeQuery().use { r ->
                    buildList {
                        while (r.next()) add(mapOf("id" to r.getObject(1).toString(), "name" to r.getString(2)))
                    }
                }
            }
        }

    fun publishCatalog(
        input: CatalogRequest,
        actor: UUID,
        requestId: String,
    ) = database.transaction {
        if (input.sku !in setOf("HG-INV-SELF", "HG-INV-ASSIST", "HG-INV-PRINT") ||
            input.country.length != 2 || input.currency != "USD" || input.version < 1 ||
            input.unitMinor !in 1..100000000 || input.minQty < 1 || input.maxQty !in input.minQty..1000000 ||
            input.discountBps !in 0..9999 || input.taxBps !in 0..10000
        ) {
            throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Catalogue invalide.")
        }
        prepareStatement("INSERT INTO commerce_catalog(version,sku,country,currency,unit_minor,min_qty,max_qty,discount_bps,tax_bps,published) VALUES (?,?,?,?,?,?,?,?,?,TRUE)").use {
            it.setInt(1, input.version)
            it.setString(2, input.sku)
            it.setString(3, input.country)
            it.setString(4, input.currency)
            it.setLong(5, input.unitMinor)
            it.setInt(6, input.minQty)
            it.setInt(7, input.maxQty)
            it.setInt(8, input.discountBps)
            it.setInt(9, input.taxBps)
            try {
                it.executeUpdate()
            } catch (e: java.sql.SQLException) {
                if (e.sqlState == "23505") throw ApiException(409, ErrorCode.CONFLICT, "Version déjà publiée.")
                throw e
            }
        }
        writeAudit(actor, "CATALOG_PUBLISHED", "CATALOG", null, requestId = requestId)
    }
}
