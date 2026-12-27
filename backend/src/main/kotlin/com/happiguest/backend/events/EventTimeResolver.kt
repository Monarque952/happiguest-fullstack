package com.happiguest.backend.events

import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.ErrorCode
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

object EventTimeResolver {
    fun resolve(
        instant: String?,
        local: String?,
        zone: String,
        field: String,
    ): Instant? {
        fun invalid(): Nothing = throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Date invalide pour $field.")
        if (instant != null && local != null) invalid()
        if (instant != null) return runCatching { Instant.parse(instant) }.getOrElse { invalid() }
        if (local == null) return null
        val date = runCatching { LocalDateTime.parse(local) }.getOrElse { invalid() }
        val zoneId = runCatching { ZoneId.of(zone) }.getOrElse { invalid() }
        val offsets = zoneId.rules.getValidOffsets(date)
        if (offsets.size != 1) invalid()
        return date.toInstant(offsets.single())
    }
}
