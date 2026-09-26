package com.happiguest.backend.organizations

import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.CurrentUser
import com.happiguest.backend.common.ErrorCode
import com.happiguest.backend.database.DatabaseFactory
import java.sql.Connection
import java.util.UUID

class JdbcOrganizationService(
    private val database: DatabaseFactory,
) : OrganizationService {
    override fun create(
        name: String,
        slug: String,
        actor: CurrentUser,
    ): OrganizationDto =
        database.transaction {
            if (actor.role.name != "ADMIN") {
                throw ApiException(403, ErrorCode.FORBIDDEN, "Seul un administrateur peut créer une organisation.")
            }
            val id = UUID.randomUUID()
            try {
                prepareStatement("INSERT INTO organizations(id, name, slug) VALUES (?, ?, ?)").use {
                    it.setObject(1, id)
                    it.setString(2, name.trim())
                    it.setString(3, slug.trim())
                    it.executeUpdate()
                }
            } catch (_: java.sql.SQLException) {
                throw ApiException(409, ErrorCode.CONFLICT, "Le nom ou le slug de l'organisation existe déjà.")
            }
            OrganizationDto(id.toString(), name.trim(), slug.trim())
        }

    override fun get(
        id: UUID,
        actor: CurrentUser,
    ): OrganizationDto =
        database.transaction {
            val organization = find(id) ?: throw ApiException(404, ErrorCode.NOT_FOUND, "Organisation introuvable.")
            if (actor.role.name != "ADMIN" && !hasActiveMembership(actor.id, id)) {
                throw ApiException(403, ErrorCode.FORBIDDEN, "Accès à cette organisation refusé.")
            }
            organization
        }

    private fun Connection.find(id: UUID): OrganizationDto? =
        prepareStatement("SELECT id, name, slug FROM organizations WHERE id = ?").use { statement ->
            statement.setObject(1, id)
            statement.executeQuery().use { rows ->
                if (!rows.next()) null else OrganizationDto(rows.getObject("id", UUID::class.java).toString(), rows.getString("name"), rows.getString("slug"))
            }
        }

    private fun Connection.hasActiveMembership(
        userId: UUID,
        organizationId: UUID,
    ): Boolean =
        prepareStatement(
            """
            SELECT 1 FROM event_memberships em
            JOIN events e ON e.id = em.event_id
            WHERE em.user_id = ? AND e.organization_id = ?
              AND em.status = 'ACTIVE'
              AND (em.expires_at IS NULL OR em.expires_at > CURRENT_TIMESTAMP)
            LIMIT 1
            """.trimIndent(),
        ).use { statement ->
            statement.setObject(1, userId)
            statement.setObject(2, organizationId)
            statement.executeQuery().use { it.next() }
        }
}
