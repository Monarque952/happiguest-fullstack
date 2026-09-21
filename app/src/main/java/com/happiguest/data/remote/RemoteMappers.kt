package com.happiguest.data.remote

import com.happiguest.domain.model.EventTable
import com.happiguest.domain.model.Guest
import com.happiguest.domain.model.Invitation
import com.happiguest.domain.model.InvitationStatus
import com.happiguest.domain.model.InvitationType
import com.happiguest.domain.model.User
import com.happiguest.domain.model.UserRole
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

fun ApiUserDto.toDomainUser(): User = User(id, username, displayName, UserRole.fromString(role), mustChangePassword)

/**
 * Only server-issued guest UUIDs may cross the API boundary.
 * Local drafts deliberately have no persisted identity until the backend creates them.
 */
fun Guest.toRequestDto(): GuestDto = GuestDto(
    id = id.takeIf { it.isNotBlank() && runCatching { UUID.fromString(it) }.isSuccess },
    name = name,
)

fun InvitationDto.toDomainInvitation(): Invitation = Invitation(
    id = id,
    qrValue = qrValue.orEmpty(),
    displayName = displayName,
    type = InvitationType.fromString(type),
    capacity = capacity,
    admittedCount = admittedCount,
    tableId = tableId.orEmpty(),
    tableName = tableName.orEmpty(),
    phone = phone.orEmpty(),
    notes = notes.orEmpty(),
    status = InvitationStatus.fromString(status),
    guests = guests.map { Guest(it.id.orEmpty(), id, it.name) },
    createdAt = System.currentTimeMillis(),
    updatedAt = System.currentTimeMillis(),
)

fun TableDto.toDomainTable(): EventTable = EventTable(
    id = id,
    name = name,
    capacity = capacity,
    notes = notes.orEmpty(),
    invitationCount = invitationCount,
    assignedGuestsCount = assignedGuestsCount,
)

fun String.toEpochMillis(): Long = runCatching {
    val normalized = replace(Regex("\\.(\\d{3})\\d*Z$"), ".$1Z")
    val formatter = SimpleDateFormat(
        if (normalized.contains('.')) "yyyy-MM-dd'T'HH:mm:ss.SSSX" else "yyyy-MM-dd'T'HH:mm:ssX",
        Locale.US,
    ).apply { timeZone = TimeZone.getTimeZone("UTC") }
    formatter.parse(normalized)?.time ?: error("Invalid timestamp")
}.getOrDefault(System.currentTimeMillis())
