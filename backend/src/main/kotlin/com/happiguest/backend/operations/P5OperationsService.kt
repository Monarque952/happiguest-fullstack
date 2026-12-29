package com.happiguest.backend.operations

import com.happiguest.backend.audit.writeAudit
import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.ErrorCode
import com.happiguest.backend.database.DatabaseFactory
import java.sql.Timestamp
import java.time.Instant
import java.util.UUID

class P5OperationsService(
    private val database: DatabaseFactory,
) {
    fun createTask(
        eventId: UUID,
        organizationId: UUID,
        actor: UUID,
        request: EventTaskRequest,
        requestId: String,
    ): EventTaskView =
        database.transaction {
            val title = request.title.trim()
            val status = request.status.uppercase()
            val priority = request.priority.uppercase()
            validateText(title, 200, "Titre")
            if (status !in setOf("TODO", "IN_PROGRESS", "DONE", "BLOCKED") || priority !in setOf("LOW", "NORMAL", "HIGH", "URGENT")) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Statut ou priorité invalide.")
            val id = UUID.randomUUID()
            val assignee = request.assigneeUserId?.let { value -> uuid(value, "assigneeUserId").also { requireEventMember(this, eventId, it) } }
            prepareStatement("INSERT INTO event_tasks(id,event_id,organization_id,title,description,status,priority,due_at,assignee_user_id,created_by) VALUES (?,?,?,?,?,?,?,?,?,?)").use {
                it.setObject(1, id)
                it.setObject(2, eventId)
                it.setObject(3, organizationId)
                it.setString(4, title)
                it.setString(5, request.description?.trim())
                it.setString(6, status)
                it.setString(7, priority)
                it.setObject(8, parseInstant(request.dueAt, "dueAt")?.let(Timestamp::from))
                it.setObject(
                    9,
                    assignee,
                )
                it.setObject(10, actor)
                it.executeUpdate()
            }
            writeAudit(actor, "EVENT_TASK_CREATED", "EVENT_TASK", id, requestId = requestId, eventId = eventId)
            readTask(this, id)!!
        }

    fun tasks(eventId: UUID): List<EventTaskView> =
        database.transaction {
            prepareStatement("SELECT * FROM event_tasks WHERE event_id=? ORDER BY due_at NULLS LAST,priority DESC,id").use {
                it.setObject(1, eventId)
                it.executeQuery().use { rows -> buildList { while (rows.next()) add(rows.toTask()) } }
            }
        }

    fun updateTask(
        eventId: UUID,
        taskId: UUID,
        actor: UUID,
        request: EventTaskRequest,
        requestId: String,
    ): EventTaskView =
        database.transaction {
            val status = request.status.uppercase()
            val priority = request.priority.uppercase()
            validateText(request.title.trim(), 200, "Titre")
            if (status !in setOf("TODO", "IN_PROGRESS", "DONE", "BLOCKED") || priority !in setOf("LOW", "NORMAL", "HIGH", "URGENT")) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Statut ou priorité invalide.")
            val assignee = request.assigneeUserId?.let { value -> uuid(value, "assigneeUserId").also { requireEventMember(this, eventId, it) } }
            prepareStatement("UPDATE event_tasks SET title=?,description=?,status=?,priority=?,due_at=?,assignee_user_id=?,updated_at=CURRENT_TIMESTAMP WHERE id=? AND event_id=?").use {
                it.setString(1, request.title.trim())
                it.setString(2, request.description?.trim())
                it.setString(3, status)
                it.setString(4, priority)
                it.setObject(5, parseInstant(request.dueAt, "dueAt")?.let(Timestamp::from))
                it.setObject(
                    6,
                    assignee,
                )
                it.setObject(7, taskId)
                it.setObject(8, eventId)
                if (it.executeUpdate() ==
                    0
                ) {
                    throw ApiException(404, ErrorCode.NOT_FOUND, "Tâche introuvable.")
                }
            }
            writeAudit(actor, "EVENT_TASK_UPDATED", "EVENT_TASK", taskId, requestId = requestId, eventId = eventId)
            readTask(this, taskId)!!
        }

    fun createProvider(
        eventId: UUID,
        organizationId: UUID,
        actor: UUID,
        request: EventProviderRequest,
        requestId: String,
    ): EventProviderView =
        database.transaction {
            val name = request.name.trim()
            val category = request.category.trim()
            validateText(name, 200, "Nom")
            validateText(category, 80, "Catégorie")
            val status = request.status.uppercase()
            if (status !in setOf("PLANNED", "CONFIRMED", "CANCELLED")) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Statut prestataire invalide.")
            val id = UUID.randomUUID()
            prepareStatement("INSERT INTO event_providers(id,event_id,organization_id,name,category,contact_name,contact_phone,contact_email,status,notes) VALUES (?,?,?,?,?,?,?,?,?,?)").use {
                it.setObject(1, id)
                it.setObject(2, eventId)
                it.setObject(3, organizationId)
                it.setString(4, name)
                it.setString(5, category)
                it.setString(6, request.contactName?.trim())
                it.setString(7, request.contactPhone?.trim())
                it.setString(8, request.contactEmail?.trim())
                it.setString(9, status)
                it.setString(10, request.notes?.trim())
                it.executeUpdate()
            }
            writeAudit(actor, "EVENT_PROVIDER_CREATED", "EVENT_PROVIDER", id, requestId = requestId, eventId = eventId)
            readProvider(this, id)!!
        }

    fun providers(eventId: UUID): List<EventProviderView> =
        database.transaction {
            prepareStatement("SELECT * FROM event_providers WHERE event_id=? ORDER BY name,id").use {
                it.setObject(1, eventId)
                it.executeQuery().use { rows -> buildList { while (rows.next())add(rows.toProvider()) } }
            }
        }

    fun createResource(
        eventId: UUID,
        organizationId: UUID,
        actor: UUID,
        request: EventResourceRequest,
        requestId: String,
    ): EventResourceView =
        database.transaction {
            val name = request.name.trim()
            val kind = request.kind.trim()
            val currency = request.currency.uppercase()
            validateText(name, 200, "Nom")
            validateText(kind, 80, "Type")
            if (request.capacity <= 0 || request.unitCostMinor < 0 || currency.length != 3 || request.status.uppercase() !in setOf("AVAILABLE", "PAUSED", "RETIRED"))throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Ressource invalide.")
            val id = UUID.randomUUID()
            prepareStatement("INSERT INTO event_resources(id,event_id,organization_id,name,kind,capacity,currency,unit_cost_minor,status) VALUES (?,?,?,?,?,?,?,?,?)").use {
                it.setObject(1, id)
                it.setObject(2, eventId)
                it.setObject(3, organizationId)
                it.setString(4, name)
                it.setString(5, kind)
                it.setInt(6, request.capacity)
                it.setString(7, currency)
                it.setLong(8, request.unitCostMinor)
                it.setString(9, request.status.uppercase())
                it.executeUpdate()
            }
            writeAudit(actor, "EVENT_RESOURCE_CREATED", "EVENT_RESOURCE", id, requestId = requestId, eventId = eventId)
            readResource(this, id)!!
        }

    fun resources(eventId: UUID): List<EventResourceView> =
        database.transaction {
            prepareStatement("SELECT * FROM event_resources WHERE event_id=? ORDER BY kind,name,id").use {
                it.setObject(1, eventId)
                it.executeQuery().use { rows -> buildList { while (rows.next())add(rows.toResource()) } }
            }
        }

    fun reserveResource(
        eventId: UUID,
        actor: UUID,
        request: ResourceReservationRequest,
        requestId: String,
    ): ResourceReservationView =
        database.transaction {
            val key = request.requestKey.trim()
            if (key.isBlank() || key.length > 120 || request.quantity <= 0)throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Réservation invalide.")
            val start =
                parseInstant(request.startsAt, "startsAt") ?: throw ApiException(400, ErrorCode.VALIDATION_ERROR, "startsAt obligatoire.")
            val end =
                parseInstant(request.endsAt, "endsAt") ?: throw ApiException(400, ErrorCode.VALIDATION_ERROR, "endsAt obligatoire.")
            if (!end.isAfter(start))throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Créneau invalide.")
            prepareStatement("SELECT id FROM event_resource_reservations WHERE event_id=? AND request_key=?").use {
                it.setObject(1, eventId)
                it.setString(2, key)
                it.executeQuery().use { rows ->
                    if (rows.next())return@transaction readReservation(this, rows.getObject(1, UUID::class.java))!!
                }
            }
            val resourceId = uuid(request.resourceId, "resourceId")
            val resource =
                prepareStatement("SELECT capacity,currency,unit_cost_minor,status FROM event_resources WHERE id=? AND event_id=? FOR UPDATE").use {
                    it.setObject(1, resourceId)
                    it.setObject(2, eventId)
                    it.executeQuery().use { rows ->
                        if (!rows.next())throw ApiException(404, ErrorCode.NOT_FOUND, "Ressource introuvable.")
                        listOf(rows.getInt(1), rows.getString(2).trim(), rows.getLong(3), rows.getString(4))
                    }
                }
            if (resource[3] != "AVAILABLE")throw ApiException(409, ErrorCode.CONFLICT, "Ressource indisponible.")
            val used =
                prepareStatement("SELECT COALESCE(SUM(quantity),0) FROM event_resource_reservations WHERE resource_id=? AND status IN ('REQUESTED','CONFIRMED') AND starts_at < ? AND ends_at > ?").use {
                    it.setObject(1, resourceId)
                    it.setTimestamp(2, Timestamp.from(end))
                    it.setTimestamp(3, Timestamp.from(start))
                    it.executeQuery().use { rows ->
                        rows.next()
                        rows.getInt(1)
                    }
                }
            if (used + request.quantity > resource[0] as Int)throw ApiException(409, ErrorCode.CAPACITY_EXCEEDED, "Capacité de la ressource dépassée.")
            val id = UUID.randomUUID()
            val status = request.status.uppercase()
            if (status !in
                setOf("REQUESTED", "CONFIRMED")
            ) {
                throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Statut de réservation invalide.")
            }
            val total = Math.multiplyExact(resource[2] as Long, request.quantity.toLong())
            val providerId = request.providerId?.let { value -> uuid(value, "providerId").also { requireProvider(this, eventId, it) } }
            prepareStatement("INSERT INTO event_resource_reservations(id,event_id,resource_id,provider_id,request_key,quantity,starts_at,ends_at,currency,quoted_total_minor,status,created_by) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)").use {
                it.setObject(1, id)
                it.setObject(2, eventId)
                it.setObject(3, resourceId)
                it.setObject(
                    4,
                    providerId,
                )
                it.setString(5, key)
                it.setInt(6, request.quantity)
                it.setTimestamp(7, Timestamp.from(start))
                it.setTimestamp(8, Timestamp.from(end))
                it.setString(9, resource[1] as String)
                it.setLong(10, total)
                it.setString(11, status)
                it.setObject(12, actor)
                it.executeUpdate()
            }
            writeAudit(actor, "RESOURCE_RESERVED", "RESOURCE_RESERVATION", id, requestId = requestId, eventId = eventId)
            readReservation(this, id)!!
        }

    fun reservations(eventId: UUID): List<ResourceReservationView> =
        database.transaction {
            prepareStatement("SELECT * FROM event_resource_reservations WHERE event_id=? ORDER BY starts_at,id").use {
                it.setObject(1, eventId)
                it.executeQuery().use { rows -> buildList { while (rows.next())add(rows.toReservation()) } }
            }
        }

    fun summary(eventId: UUID): OperationsSummaryView =
        database.transaction {
            fun count(sql: String): Int =
                prepareStatement(sql).use {
                    it.setObject(1, eventId)
                    it.executeQuery().use { rows ->
                        rows.next()
                        rows.getInt(1)
                    }
                }
            OperationsSummaryView(
                count("SELECT count(*) FROM event_tasks WHERE event_id=? AND status='TODO'"),
                count("SELECT count(*) FROM event_tasks WHERE event_id=? AND status='IN_PROGRESS'"),
                count("SELECT count(*) FROM event_tasks WHERE event_id=? AND status='DONE'"),
                count("SELECT count(*) FROM event_providers WHERE event_id=? AND status='CONFIRMED'"),
                count("SELECT count(*) FROM event_resources WHERE event_id=? AND status='AVAILABLE'"),
                count("SELECT count(*) FROM event_resource_reservations WHERE event_id=? AND status='REQUESTED'"),
                count("SELECT count(*) FROM event_resource_reservations WHERE event_id=? AND status='CONFIRMED'"),
                count("SELECT count(*) FROM event_tickets WHERE event_id=? AND status='ISSUED'"),
                count("SELECT count(*) FROM event_tickets WHERE event_id=? AND status='USED'"),
                count("SELECT count(*) FROM event_tickets WHERE event_id=? AND status IN ('REFUNDED','REVOKED','CANCELLED')"),
            )
        }

    private fun readTask(
        c: java.sql.Connection,
        id: UUID,
    ) = c.prepareStatement("SELECT * FROM event_tasks WHERE id=?").use {
        it.setObject(1, id)
        it.executeQuery().use { r -> if (r.next())r.toTask()else null }
    }

    private fun readProvider(
        c: java.sql.Connection,
        id: UUID,
    ) = c.prepareStatement("SELECT * FROM event_providers WHERE id=?").use {
        it.setObject(1, id)
        it.executeQuery().use { r -> if (r.next())r.toProvider()else null }
    }

    private fun readResource(
        c: java.sql.Connection,
        id: UUID,
    ) = c.prepareStatement("SELECT * FROM event_resources WHERE id=?").use {
        it.setObject(1, id)
        it.executeQuery().use { r -> if (r.next())r.toResource()else null }
    }

    private fun readReservation(
        c: java.sql.Connection,
        id: UUID,
    ) = c.prepareStatement("SELECT * FROM event_resource_reservations WHERE id=?").use {
        it.setObject(1, id)
        it.executeQuery().use { r -> if (r.next())r.toReservation()else null }
    }

    private fun java.sql.ResultSet.toTask() =
        EventTaskView(
            getObject("id", UUID::class.java).toString(),
            getObject("event_id", UUID::class.java).toString(),
            getString("title"),
            getString("description"),
            getString("status"),
            getString("priority"),
            getTimestamp("due_at")?.toInstant()?.toString(),
            getObject("assignee_user_id")?.toString(),
        )

    private fun java.sql.ResultSet.toProvider() =
        EventProviderView(
            getObject("id", UUID::class.java).toString(),
            getObject("event_id", UUID::class.java).toString(),
            getString("name"),
            getString("category"),
            getString("contact_name"),
            getString("contact_phone"),
            getString("contact_email"),
            getString("status"),
            getString("notes"),
        )

    private fun java.sql.ResultSet.toResource() =
        EventResourceView(
            getObject("id", UUID::class.java).toString(),
            getObject("event_id", UUID::class.java).toString(),
            getString("name"),
            getString("kind"),
            getInt("capacity"),
            getString("currency").trim(),
            getLong("unit_cost_minor"),
            getString("status"),
        )

    private fun java.sql.ResultSet.toReservation() =
        ResourceReservationView(
            getObject("id", UUID::class.java).toString(),
            getObject("event_id", UUID::class.java).toString(),
            getObject("resource_id", UUID::class.java).toString(),
            getObject("provider_id")?.toString(),
            getInt("quantity"),
            getTimestamp("starts_at").toInstant().toString(),
            getTimestamp("ends_at").toInstant().toString(),
            getString("currency").trim(),
            getLong("quoted_total_minor"),
            getString("status"),
        )

    private fun validateText(
        value: String,
        max: Int,
        label: String,
    ) {
        if (value.isBlank() || value.length > max)throw ApiException(400, ErrorCode.VALIDATION_ERROR, "$label invalide.")
    }

    private fun uuid(
        value: String,
        label: String,
    ) = runCatching { UUID.fromString(value) }.getOrElse { throw ApiException(400, ErrorCode.VALIDATION_ERROR, "$label invalide.") }

    private fun parseInstant(
        value: String?,
        label: String,
    ): Instant? = value?.let { runCatching { Instant.parse(it) }.getOrElse { throw ApiException(400, ErrorCode.VALIDATION_ERROR, "$label invalide.") } }

    private fun requireEventMember(
        connection: java.sql.Connection,
        eventId: UUID,
        userId: UUID,
    ) {
        connection.prepareStatement("SELECT 1 FROM event_memberships WHERE event_id=? AND user_id=? AND status='ACTIVE'").use {
            it.setObject(1, eventId)
            it.setObject(2, userId)
            it.executeQuery().use { rows -> if (!rows.next()) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Utilisateur non membre de l'événement.") }
        }
    }

    private fun requireProvider(
        connection: java.sql.Connection,
        eventId: UUID,
        providerId: UUID,
    ) {
        connection.prepareStatement("SELECT 1 FROM event_providers WHERE event_id=? AND id=? AND status<>'CANCELLED'").use {
            it.setObject(1, eventId)
            it.setObject(2, providerId)
            it.executeQuery().use { rows -> if (!rows.next()) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Prestataire étranger à l'événement.") }
        }
    }
}
