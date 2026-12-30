package com.happiguest.backend.tickets

import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.ErrorCode
import com.happiguest.backend.database.DatabaseFactory
import com.happiguest.backend.publicrsvp.InvitationAccessToken
import com.happiguest.backend.publicrsvp.PublicRsvpRepository

/** Public, read-only ticket projection. It never returns the bearer token or credential URL. */
class PublicTicketService(
    private val database: DatabaseFactory,
    private val rateRepository: PublicRsvpRepository = PublicRsvpRepository(),
) {
    fun resolve(
        rawToken: String,
        rateKey: String,
    ): PublicTicketView =
        database.transaction {
            if (!rateRepository.allowResolve(this, "ticket-resolve:$rateKey")) {
                throw ApiException(429, ErrorCode.RATE_LIMITED, "Trop de demandes. Réessayez plus tard.")
            }
            if (rawToken.isBlank() || rawToken.length > 512) throw notFound()
            prepareStatement(
                "SELECT t.event_id,e.name,c.name,t.public_reference,t.status,t.issued_at,t.holder_name " +
                    "FROM ticket_access_tokens a JOIN event_tickets t ON t.id=a.ticket_id " +
                    "JOIN events e ON e.id=t.event_id JOIN ticket_categories c ON c.id=t.category_id " +
                    "JOIN ticket_order_lines l ON l.id=t.order_line_id JOIN ticket_orders o ON o.id=l.order_id " +
                    "WHERE a.token_hash=? AND a.revoked_at IS NULL AND a.token_kind='UQR' " +
                    "AND e.status='ACTIVE' AND t.status IN ('ISSUED','USED') AND o.status IN ('PAID','COMPLIMENTARY')",
            ).use {
                it.setString(1, InvitationAccessToken.hash(rawToken))
                it.executeQuery().use { rows ->
                    if (!rows.next()) throw notFound()
                    PublicTicketView(
                        eventId = rows.getObject(1).toString(),
                        eventName = rows.getString(2),
                        categoryName = rows.getString(3),
                        publicReference = rows.getString(4),
                        status = rows.getString(5),
                        issuedAt = rows.getTimestamp(6).toInstant().toString(),
                        holderName = rows.getString(7),
                    )
                }
            }
        }

    private fun notFound() = ApiException(404, ErrorCode.NOT_FOUND, "Ce billet est inconnu, révoqué ou indisponible.")
}
