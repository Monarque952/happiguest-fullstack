package com.happiguest.backend.organizations

import com.happiguest.backend.audit.writeAudit
import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.CurrentUser
import com.happiguest.backend.common.ErrorCode
import com.happiguest.backend.database.DatabaseFactory
import java.sql.Connection
import java.util.UUID

class JdbcOrganizationService(
    private val database: DatabaseFactory,
) : OrganizationService {
    override fun list(actor: CurrentUser): List<OrganizationDto> {
        if (actor.role.name != "ADMIN") throw ApiException(403, ErrorCode.FORBIDDEN, "Seul un administrateur peut lister les organisations.")
        return database.transaction {
            prepareStatement("SELECT id, name, slug, status, archived_at FROM organizations ORDER BY name, id").use { statement ->
                statement.executeQuery().use { rows ->
                    buildList {
                        while (rows.next()) add(rows.toOrganization())
                    }
                }
            }
        }
    }

    override fun create(
        name: String,
        slug: String,
        actor: CurrentUser,
    ): OrganizationDto =
        database.transaction {
            if (actor.role.name != "ADMIN") {
                throw ApiException(403, ErrorCode.FORBIDDEN, "Seul un administrateur peut créer une organisation.")
            }
            validate(name, slug)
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
            if (actor.role.name != "ADMIN" && !hasActiveMembership(actor.id, id) && !isOwner(actor.id, id)) {
                throw ApiException(403, ErrorCode.FORBIDDEN, "Accès à cette organisation refusé.")
            }
            organization
        }

    override fun update(
        id: UUID,
        body: UpdateOrganizationRequest,
        actor: CurrentUser,
        requestId: String,
    ): OrganizationDto =
        database.transaction {
            requireAdmin(actor)
            validate(body.name, body.slug)
            val current = lock(id) ?: throw ApiException(404, ErrorCode.NOT_FOUND, "Organisation introuvable.")
            if (current.status == OrganizationStatus.ARCHIVED) throw ApiException(409, ErrorCode.CONFLICT, "Une organisation archivée doit être restaurée avant modification.")
            try {
                prepareStatement("UPDATE organizations SET name = ?, slug = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?").use { statement ->
                    statement.setString(1, body.name.trim())
                    statement.setString(2, body.slug.trim())
                    statement.setObject(3, id)
                    statement.executeUpdate()
                }
            } catch (_: java.sql.SQLException) {
                throw ApiException(409, ErrorCode.CONFLICT, "Le nom ou le slug de l'organisation existe déjà.")
            }
            writeAudit(actor.id, "ORGANIZATION_UPDATED", "ORGANIZATION", id, requestId = requestId)
            find(id)!!
        }

    override fun archive(
        id: UUID,
        actor: CurrentUser,
        requestId: String,
    ): OrganizationDto = changeArchiveState(id, actor, requestId, archived = true)

    override fun restore(
        id: UUID,
        actor: CurrentUser,
        requestId: String,
    ): OrganizationDto = changeArchiveState(id, actor, requestId, archived = false)

    private fun Connection.isOwner(
        userId: UUID,
        organizationId: UUID,
    ): Boolean =
        prepareStatement("SELECT 1 FROM organization_owners WHERE user_id = ? AND organization_id = ?").use {
            it.setObject(1, userId)
            it.setObject(2, organizationId)
            it.executeQuery().use { rows -> rows.next() }
        }

    private fun Connection.find(id: UUID): OrganizationDto? =
        prepareStatement("SELECT id, name, slug, status, archived_at FROM organizations WHERE id = ?").use { statement ->
            statement.setObject(1, id)
            statement.executeQuery().use { rows ->
                if (!rows.next()) null else rows.toOrganization()
            }
        }

    private fun Connection.lock(id: UUID): OrganizationDto? =
        prepareStatement("SELECT id, name, slug, status, archived_at FROM organizations WHERE id = ? FOR UPDATE").use { statement ->
            statement.setObject(1, id)
            statement.executeQuery().use { rows -> if (!rows.next()) null else rows.toOrganization() }
        }

    private fun changeArchiveState(
        id: UUID,
        actor: CurrentUser,
        requestId: String,
        archived: Boolean,
    ): OrganizationDto =
        database.transaction {
            requireAdmin(actor)
            val current = lock(id) ?: throw ApiException(404, ErrorCode.NOT_FOUND, "Organisation introuvable.")
            val target = if (archived) OrganizationStatus.ARCHIVED else OrganizationStatus.ACTIVE
            if (current.status == target) return@transaction current
            prepareStatement("UPDATE organizations SET status = ?, archived_at = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?").use { statement ->
                statement.setString(1, target.name)
                statement.setTimestamp(2, if (archived) java.sql.Timestamp.from(java.time.Instant.now()) else null)
                statement.setObject(3, id)
                statement.executeUpdate()
            }
            writeAudit(actor.id, if (archived) "ORGANIZATION_ARCHIVED" else "ORGANIZATION_RESTORED", "ORGANIZATION", id, requestId = requestId)
            find(id)!!
        }

    private fun requireAdmin(actor: CurrentUser) {
        if (actor.role.name != "ADMIN") throw ApiException(403, ErrorCode.FORBIDDEN, "Seul un administrateur peut gérer les organisations.")
    }

    private fun validate(
        name: String,
        slug: String,
    ) {
        if (name.trim().isBlank() || name.trim().length > 200 || slug.trim().isBlank() || slug.trim().length > 120 || !slug.trim().matches(Regex("[a-z0-9]+(?:-[a-z0-9]+)*"))) {
            throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Nom ou slug d'organisation invalide.")
        }
    }

    private fun java.sql.ResultSet.toOrganization() =
        OrganizationDto(
            getObject("id", UUID::class.java).toString(),
            getString("name"),
            getString("slug"),
            OrganizationStatus.valueOf(getString("status")),
            getTimestamp("archived_at")?.toInstant()?.toString(),
        )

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
