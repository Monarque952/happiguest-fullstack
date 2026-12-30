package com.happiguest.backend.tickets

import com.happiguest.backend.audit.writeAudit
import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.ErrorCode
import com.happiguest.backend.database.DatabaseFactory
import com.happiguest.backend.publicrsvp.InvitationAccessToken
import java.sql.Connection
import java.sql.Timestamp
import java.time.Instant
import java.util.UUID

/** P5 ticketing state machine. Paid tickets are never issued by this service without a verified provider settlement. */
class TicketService(
    private val database: DatabaseFactory,
    private val guestWebOrigin: String,
) {
    fun createCategory(
        eventId: UUID,
        organizationId: UUID,
        request: TicketCategoryRequest,
        actor: UUID,
        requestId: String,
    ): TicketCategoryView =
        database.transaction {
            val normalized = normalizeCategory(request)
            val id = UUID.randomUUID()
            try {
                prepareStatement("INSERT INTO ticket_categories(id,event_id,organization_id,code,name,kind,currency,price_minor,capacity,sale_starts_at,sale_ends_at,status,transfer_policy) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)").use {
                    it.setObject(1, id)
                    it.setObject(2, eventId)
                    it.setObject(3, organizationId)
                    it.setString(4, normalized.code)
                    it.setString(5, normalized.name)
                    it.setString(6, normalized.kind)
                    it.setString(7, normalized.currency)
                    it.setLong(8, normalized.priceMinor)
                    it.setObject(9, normalized.capacity)
                    it.setObject(10, normalized.saleStartsAt?.let(Timestamp::from))
                    it.setObject(11, normalized.saleEndsAt?.let(Timestamp::from))
                    it.setString(12, normalized.status)
                    it.setString(13, normalized.transferPolicy)
                    it.executeUpdate()
                }
            } catch (error: java.sql.SQLException) {
                if (error.sqlState == "23505") throw ApiException(409, ErrorCode.CONFLICT, "Cette catégorie existe déjà pour l’événement.")
                throw error
            }
            writeAudit(actor, "TICKET_CATEGORY_CREATED", "TICKET_CATEGORY", id, requestId = requestId, eventId = eventId)
            readCategory(this, eventId, id)!!
        }

    fun categories(eventId: UUID): List<TicketCategoryView> =
        database.transaction {
            releaseExpiredReservations(this, eventId)
            prepareStatement("SELECT * FROM ticket_categories WHERE event_id=? ORDER BY created_at,id").use {
                it.setObject(1, eventId)
                it.executeQuery().use { rows -> buildList { while (rows.next()) add(rows.toCategory()) } }
            }
        }

    fun createOrder(
        eventId: UUID,
        organizationId: UUID,
        request: TicketOrderRequest,
        actor: UUID,
        requestId: String,
    ): TicketOrderView =
        database.transaction {
            releaseExpiredReservations(this, eventId)
            if (request.requestKey.isBlank() || request.requestKey.length > 120) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Clé de requête invalide.")
            if (request.lines.isEmpty() || request.lines.size > 50 || request.lines.any { it.quantity !in 1..1000 }) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Lignes de commande invalides.")
            prepareStatement("SELECT pg_advisory_xact_lock(hashtextextended(?,0))").use {
                it.setString(1, "$eventId:${request.requestKey}")
                it.execute()
            }
            val existing =
                prepareStatement("SELECT id FROM ticket_orders WHERE event_id=? AND request_key=?").use {
                    it.setObject(1, eventId)
                    it.setString(2, request.requestKey)
                    it.executeQuery().use { rows -> if (rows.next()) readOrder(this, rows.getObject(1, UUID::class.java)) else null }
                }
            if (existing != null) return@transaction existing

            val categoryRows =
                request.lines.map { line ->
                    val category =
                        prepareStatement("SELECT * FROM ticket_categories WHERE id=? AND event_id=? FOR UPDATE").use {
                            it.setObject(1, UUID.fromString(line.categoryId))
                            it.setObject(2, eventId)
                            it.executeQuery().use { rows ->
                                if (rows.next()) rows.toCategoryRow() else throw ApiException(404, ErrorCode.NOT_FOUND, "Catégorie de billet introuvable.")
                            }
                        }
                    validateSale(category)
                    if (category.capacity != null && category.reservedCount + line.quantity > category.capacity) throw ApiException(409, ErrorCode.CAPACITY_EXCEEDED, "Capacité de la catégorie dépassée.")
                    category to line.quantity
                }
            val currencies = categoryRows.map { it.first.currency }.distinct()
            if (currencies.size != 1) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Une commande doit utiliser une seule devise.")
            val total = categoryRows.fold(0L) { sum, pair -> Math.addExact(sum, Math.multiplyExact(pair.first.priceMinor, pair.second.toLong())) }
            val orderId = UUID.randomUUID()
            val status = if (total == 0L) "COMPLIMENTARY" else "PENDING"
            prepareStatement(
                "INSERT INTO ticket_orders(id,event_id,organization_id,request_key,status,currency,total_minor,expires_at) VALUES (?,?,?,?,?,?,?,CASE WHEN ?='PENDING' THEN CURRENT_TIMESTAMP + INTERVAL '15 minutes' ELSE NULL END)",
            ).use {
                it.setObject(1, orderId)
                it.setObject(2, eventId)
                it.setObject(3, organizationId)
                it.setString(4, request.requestKey)
                it.setString(5, status)
                it.setString(6, currencies.single())
                it.setLong(7, total)
                it.setString(8, status)
                it.executeUpdate()
            }
            val credentials = mutableMapOf<UUID, String>()
            categoryRows.forEach { (category, quantity) ->
                prepareStatement("UPDATE ticket_categories SET reserved_count=reserved_count+?, updated_at=CURRENT_TIMESTAMP WHERE id=?").use {
                    it.setInt(1, quantity)
                    it.setObject(2, category.id)
                    it.executeUpdate()
                }
                val lineId = UUID.randomUUID()
                prepareStatement("INSERT INTO ticket_order_lines(id,order_id,event_id,category_id,quantity,unit_minor,total_minor) VALUES (?,?,?,?,?,?,?)").use {
                    it.setObject(1, lineId)
                    it.setObject(2, orderId)
                    it.setObject(3, eventId)
                    it.setObject(4, category.id)
                    it.setInt(5, quantity)
                    it.setLong(6, category.priceMinor)
                    it.setLong(7, Math.multiplyExact(category.priceMinor, quantity.toLong()))
                    it.executeUpdate()
                }
                if (status == "COMPLIMENTARY") credentials.putAll(issueTickets(this, lineId, eventId, category.id, quantity))
            }
            writeAudit(actor, "TICKET_ORDER_CREATED", "TICKET_ORDER", orderId, requestId = requestId, eventId = eventId)
            readOrder(this, orderId, credentials)!!
        }

    fun orders(eventId: UUID): List<TicketOrderView> =
        database.transaction {
            releaseExpiredReservations(this, eventId)
            prepareStatement("SELECT id FROM ticket_orders WHERE event_id=? ORDER BY created_at DESC,id DESC").use {
                it.setObject(1, eventId)
                it.executeQuery().use { rows -> buildList { while (rows.next()) add(readOrder(this@transaction, rows.getObject(1, UUID::class.java))!!) } }
            }
        }

    fun cancelOrder(
        eventId: UUID,
        orderId: UUID,
        actor: UUID,
        requestId: String,
    ) = database.transaction {
        releaseExpiredReservations(this, eventId)
        val status =
            prepareStatement("SELECT status FROM ticket_orders WHERE id=? AND event_id=? FOR UPDATE").use {
                it.setObject(1, orderId)
                it.setObject(2, eventId)
                it.executeQuery().use { rows ->
                    if (!rows.next()) throw ApiException(404, ErrorCode.NOT_FOUND, "Commande introuvable.")
                    rows.getString(1)
                }
            }
        if (status !in setOf("PENDING", "COMPLIMENTARY")) throw ApiException(409, ErrorCode.CONFLICT, "Cette commande ne peut plus être annulée.")
        prepareStatement("UPDATE ticket_orders SET status='CANCELLED',updated_at=CURRENT_TIMESTAMP WHERE id=?").use {
            it.setObject(1, orderId)
            it.executeUpdate()
        }
        prepareStatement("UPDATE ticket_categories c SET reserved_count=c.reserved_count-l.quantity, updated_at=CURRENT_TIMESTAMP FROM ticket_order_lines l WHERE l.order_id=? AND c.id=l.category_id").use {
            it.setObject(1, orderId)
            it.executeUpdate()
        }
        prepareStatement("UPDATE event_tickets SET status='CANCELLED' WHERE order_line_id IN (SELECT id FROM ticket_order_lines WHERE order_id=?)").use {
            it.setObject(1, orderId)
            it.executeUpdate()
        }
        writeAudit(actor, "TICKET_ORDER_CANCELLED", "TICKET_ORDER", orderId, requestId = requestId, eventId = eventId)
    }

    fun transferTicket(
        eventId: UUID,
        ticketId: UUID,
        request: TicketTransferRequest,
        actor: UUID,
        requestId: String,
    ): TicketView =
        database.transaction {
            val cleanName = request.holderName.trim()
            if (cleanName.isBlank() || cleanName.length > 160) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Nom du titulaire invalide.")
            if (request.holderEmail != null && (request.holderEmail.length > 320 || !request.holderEmail.contains("@"))) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "E-mail du titulaire invalide.")
            val policy =
                prepareStatement("SELECT c.transfer_policy,t.status FROM event_tickets t JOIN ticket_categories c ON c.id=t.category_id WHERE t.id=? AND t.event_id=? FOR UPDATE").use {
                    it.setObject(1, ticketId)
                    it.setObject(2, eventId)
                    it.executeQuery().use { rows ->
                        if (!rows.next()) throw ApiException(404, ErrorCode.NOT_FOUND, "Billet introuvable.")
                        rows.getString(1) to rows.getString(2)
                    }
                }
            if (policy.first != "ALLOWED") throw ApiException(409, ErrorCode.CONFLICT, "Le transfert n'est pas autorisé pour ce billet.")
            if (policy.second != "ISSUED") throw ApiException(409, ErrorCode.CONFLICT, "Ce billet n'est plus transférable.")
            prepareStatement("UPDATE event_tickets SET holder_name=?,holder_email=?,transfer_count=transfer_count+1 WHERE id=?").use {
                it.setString(1, cleanName)
                it.setString(2, request.holderEmail?.trim())
                it.setObject(3, ticketId)
                it.executeUpdate()
            }
            writeAudit(actor, "TICKET_TRANSFERRED", "TICKET", ticketId, requestId = requestId, eventId = eventId)
            readTicket(this, ticketId)!!
        }

    /** Called only by a verified provider webhook/reconciliation worker, never by a browser callback. */
    fun confirmPaidOrder(
        orderId: UUID,
        provider: String,
        paymentReference: String,
        requestId: String,
    ) = database.transaction {
        if (provider.isBlank() || paymentReference.isBlank()) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Référence de paiement invalide.")
        val eventId =
            prepareStatement("SELECT event_id,status FROM ticket_orders WHERE id=? FOR UPDATE").use {
                it.setObject(1, orderId)
                it.executeQuery().use { rows ->
                    if (!rows.next()) throw ApiException(404, ErrorCode.NOT_FOUND, "Commande introuvable.")
                    if (rows.getString(2) != "PENDING") throw ApiException(409, ErrorCode.CONFLICT, "Commande non confirmable.")
                    rows.getObject(1, UUID::class.java)
                }
            }
        prepareStatement("SELECT id,category_id,quantity FROM ticket_order_lines WHERE order_id=? FOR UPDATE").use {
            it.setObject(1, orderId)
            it.executeQuery().use { rows ->
                while (rows.next()) issueTickets(this, rows.getObject(1, UUID::class.java), eventId, rows.getObject(2, UUID::class.java), rows.getInt(3))
            }
        }
        prepareStatement("UPDATE ticket_orders SET status='PAID',payment_provider=?,payment_reference=?,updated_at=CURRENT_TIMESTAMP WHERE id=?").use {
            it.setString(1, provider)
            it.setString(2, paymentReference)
            it.setObject(3, orderId)
            it.executeUpdate()
        }
        writeAudit(null, "TICKET_ORDER_PAID", "TICKET_ORDER", orderId, requestId = requestId, eventId = eventId)
    }

    /** Called only after a verified refund/chargeback and before any future access admission. */
    fun revokePaidOrder(
        orderId: UUID,
        refund: Boolean,
        requestId: String,
    ) = database.transaction {
        val eventId =
            prepareStatement("SELECT event_id,status FROM ticket_orders WHERE id=? FOR UPDATE").use {
                it.setObject(1, orderId)
                it.executeQuery().use { rows ->
                    if (!rows.next()) throw ApiException(404, ErrorCode.NOT_FOUND, "Commande introuvable.")
                    if (rows.getString(2) != "PAID") throw ApiException(409, ErrorCode.CONFLICT, "Commande non remboursable.")
                    rows.getObject(1, UUID::class.java)
                }
            }
        prepareStatement("UPDATE event_tickets SET status=? WHERE order_line_id IN (SELECT id FROM ticket_order_lines WHERE order_id=?) AND status='ISSUED'").use {
            it.setString(1, if (refund) "REFUNDED" else "REVOKED")
            it.setObject(2, orderId)
            it.executeUpdate()
        }
        prepareStatement("UPDATE ticket_orders SET status=?,updated_at=CURRENT_TIMESTAMP WHERE id=?").use {
            it.setString(1, if (refund) "REFUNDED" else "CHARGEBACK")
            it.setObject(2, orderId)
            it.executeUpdate()
        }
        writeAudit(
            null,
            if (refund) "TICKET_ORDER_REFUNDED" else "TICKET_ORDER_CHARGEDBACK",
            "TICKET_ORDER",
            orderId,
            requestId = requestId,
            eventId = eventId,
        )
    }

    private fun releaseExpiredReservations(
        connection: Connection,
        eventId: UUID,
    ) {
        connection
            .prepareStatement(
                "UPDATE ticket_categories c SET reserved_count=c.reserved_count-l.quantity,updated_at=CURRENT_TIMESTAMP " +
                    "FROM ticket_order_lines l JOIN ticket_orders o ON o.id=l.order_id " +
                    "WHERE l.category_id=c.id AND o.event_id=? AND o.status='PENDING' AND o.expires_at<=CURRENT_TIMESTAMP",
            ).use {
                it.setObject(1, eventId)
                it.executeUpdate()
            }
        connection.prepareStatement("UPDATE ticket_orders SET status='EXPIRED',updated_at=CURRENT_TIMESTAMP WHERE event_id=? AND status='PENDING' AND expires_at<=CURRENT_TIMESTAMP").use {
            it.setObject(1, eventId)
            it.executeUpdate()
        }
    }

    private fun issueTickets(
        connection: Connection,
        lineId: UUID,
        eventId: UUID,
        categoryId: UUID,
        quantity: Int,
    ): Map<UUID, String> {
        val credentials = mutableMapOf<UUID, String>()
        repeat(quantity) {
            connection.prepareStatement("INSERT INTO event_tickets(id,order_line_id,event_id,category_id,public_reference,status) VALUES (?,?,?,?,?, 'ISSUED') RETURNING id").use { statement ->
                statement.setObject(1, UUID.randomUUID())
                statement.setObject(2, lineId)
                statement.setObject(3, eventId)
                statement.setObject(4, categoryId)
                statement.setString(5, "T-${UUID.randomUUID().toString().replace("-", "").take(20).uppercase()}")
                statement.executeQuery().use { rows ->
                    rows.next()
                    val ticketId = rows.getObject(1, UUID::class.java)
                    val token = InvitationAccessToken.generate()
                    connection.prepareStatement("INSERT INTO ticket_access_tokens(id,ticket_id,token_hash) VALUES (?,?,?)").use { tokenStatement ->
                        tokenStatement.setObject(1, UUID.randomUUID())
                        tokenStatement.setObject(2, ticketId)
                        tokenStatement.setString(3, token.hash)
                        tokenStatement.executeUpdate()
                    }
                    credentials[ticketId] = "$guestWebOrigin/i/${token.raw}"
                }
            }
        }
        connection.prepareStatement("UPDATE ticket_categories SET issued_count=issued_count+?,updated_at=CURRENT_TIMESTAMP WHERE id=?").use {
            it.setInt(1, quantity)
            it.setObject(2, categoryId)
            it.executeUpdate()
        }
        return credentials
    }

    private fun readOrder(
        connection: Connection,
        id: UUID,
        credentials: Map<UUID, String> = emptyMap(),
    ): TicketOrderView? =
        connection.prepareStatement("SELECT id,event_id,status,currency,total_minor,expires_at FROM ticket_orders WHERE id=?").use {
            it.setObject(1, id)
            it.executeQuery().use { rows ->
                if (!rows.next()) {
                    null
                } else {
                    val tickets =
                        connection
                            .prepareStatement(
                                "SELECT t.id, t.category_id, t.public_reference, t.status, t.issued_at FROM event_tickets t " +
                                    "JOIN ticket_order_lines l ON l.id=t.order_line_id " +
                                    "WHERE l.order_id=? ORDER BY t.issued_at,t.id",
                            ).use { s ->
                                s.setObject(1, id)
                                s.executeQuery().use { r ->
                                    buildList {
                                        while (r.next()) {
                                            add(
                                                TicketView(
                                                    r.getObject(1, UUID::class.java).toString(),
                                                    r.getObject(2, UUID::class.java).toString(),
                                                    r.getString(3),
                                                    r.getString(4),
                                                    r.getTimestamp(5).toInstant().toString(),
                                                    credentials[r.getObject(1, UUID::class.java)],
                                                ),
                                            )
                                        }
                                    }
                                }
                            }
                    TicketOrderView(
                        rows.getObject(1, UUID::class.java).toString(),
                        rows.getObject(2, UUID::class.java).toString(),
                        rows.getString(3),
                        rows.getString(4).trim(),
                        rows.getLong(5),
                        rows.getTimestamp(6)?.toInstant()?.toString(),
                        tickets,
                    )
                }
            }
        }

    private fun readCategory(
        connection: Connection,
        eventId: UUID,
        id: UUID,
    ): TicketCategoryView? =
        connection.prepareStatement("SELECT * FROM ticket_categories WHERE event_id=? AND id=?").use {
            it.setObject(1, eventId)
            it.setObject(2, id)
            it.executeQuery().use { rows -> if (rows.next()) rows.toCategory() else null }
        }

    private fun java.sql.ResultSet.toCategory() =
        TicketCategoryView(
            getObject(
                "id",
                UUID::class.java,
            ).toString(),
            getObject("event_id", UUID::class.java).toString(),
            getString("code"),
            getString("name"),
            getString("kind"),
            getString("currency").trim(),
            getLong("price_minor"),
            getObject("capacity")?.let {
                getInt("capacity")
            },
            getInt("reserved_count"),
            getInt("issued_count"),
            getTimestamp("sale_starts_at")?.toInstant()?.toString(),
            getTimestamp("sale_ends_at")?.toInstant()?.toString(),
            getString("status"),
            getString("transfer_policy"),
        )

    private fun readTicket(
        connection: Connection,
        ticketId: UUID,
    ): TicketView? =
        connection.prepareStatement("SELECT id,category_id,public_reference,status,issued_at FROM event_tickets WHERE id=?").use {
            it.setObject(1, ticketId)
            it.executeQuery().use { rows ->
                if (!rows.next()) null else TicketView(rows.getObject(1, UUID::class.java).toString(), rows.getObject(2, UUID::class.java).toString(), rows.getString(3), rows.getString(4), rows.getTimestamp(5).toInstant().toString())
            }
        }

    private data class CategoryRow(
        val id: UUID,
        val code: String,
        val kind: String,
        val currency: String,
        val priceMinor: Long,
        val capacity: Int?,
        val reservedCount: Int,
        val status: String,
        val saleStartsAt: Instant?,
        val saleEndsAt: Instant?,
    )

    private fun java.sql.ResultSet.toCategoryRow() =
        CategoryRow(
            getObject("id", UUID::class.java),
            getString("code"),
            getString("kind"),
            getString("currency").trim(),
            getLong("price_minor"),
            getObject("capacity")?.let {
                getInt("capacity")
            },
            getInt("reserved_count"),
            getString("status"),
            getTimestamp("sale_starts_at")?.toInstant(),
            getTimestamp("sale_ends_at")?.toInstant(),
        )

    private fun validateSale(category: CategoryRow) {
        val now = Instant.now()
        if (category.status !=
            "PUBLISHED"
        ) {
            throw ApiException(409, ErrorCode.CONFLICT, "Cette catégorie n'est pas ouverte à la vente.")
        }
        if (category.saleStartsAt?.isAfter(now) == true ||
            category.saleEndsAt?.isBefore(now) == true
        ) {
            throw ApiException(409, ErrorCode.CONFLICT, "La fenêtre de vente est fermée.")
        }
        if (category.kind == "FREE" &&
            category.priceMinor != 0L
        ) {
            throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Une catégorie gratuite doit avoir un prix nul.")
        }
        if (category.kind != "FREE" &&
            category.priceMinor == 0L
        ) {
            throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Une catégorie payante doit avoir un prix positif.")
        }
    }

    private data class NormalizedCategory(
        val code: String,
        val name: String,
        val kind: String,
        val currency: String,
        val priceMinor: Long,
        val capacity: Int?,
        val saleStartsAt: Instant?,
        val saleEndsAt: Instant?,
        val status: String,
        val transferPolicy: String,
    )

    private fun normalizeCategory(request: TicketCategoryRequest): NormalizedCategory {
        val code = request.code.trim().uppercase()
        val kind = request.kind.trim().uppercase()
        val currency = request.currency.trim().uppercase()
        val status = request.status.trim().uppercase()
        if (!Regex("^[A-Z0-9_-]{2,60}$").matches(code) ||
            request.name.trim().isBlank() ||
            kind !in setOf("FREE", "PAID", "VIP", "EARLY_BIRD") ||
            currency.length != 3 ||
            request.priceMinor < 0 ||
            request.capacity == 0 ||
            request.capacity ?: 1 < 0 ||
            status !in setOf("DRAFT", "PUBLISHED", "PAUSED", "CLOSED") ||
            request.transferPolicy.trim().uppercase() !in setOf("NON_TRANSFERABLE", "ALLOWED")
        ) {
            throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Catégorie de billet invalide.")
        }
        val start = request.saleStartsAt?.let { parseInstant(it, "saleStartsAt") }
        val end = request.saleEndsAt?.let { parseInstant(it, "saleEndsAt") }
        if (start !=
            null &&
            end != null &&
            !end.isAfter(start)
        ) {
            throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Fenêtre de vente invalide.")
        }
        if (kind == "FREE" && request.priceMinor != 0L ||
            kind != "FREE" && request.priceMinor == 0L
        ) {
            throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Prix incompatible avec le type de billet.")
        }
        return NormalizedCategory(
            code,
            request.name.trim(),
            kind,
            currency,
            request.priceMinor,
            request.capacity,
            start,
            end,
            status,
            request.transferPolicy.trim().uppercase(),
        )
    }

    private fun parseInstant(
        value: String,
        field: String,
    ) = runCatching { Instant.parse(value) }.getOrElse { throw ApiException(400, ErrorCode.VALIDATION_ERROR, "$field invalide.") }
}
