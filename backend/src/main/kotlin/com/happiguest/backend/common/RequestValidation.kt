package com.happiguest.backend.common

import java.util.UUID

fun parseUuidOrThrow(
    value: String?,
    field: String,
): UUID =
    runCatching { UUID.fromString(value ?: "") }
        .getOrElse { throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Le champ $field doit être un UUID valide.") }

fun canonicalIdempotencyKey(
    header: String?,
    body: String?,
): String? {
    val headerKey = header?.takeIf { it.isNotBlank() }
    val bodyKey = body?.takeIf { it.isNotBlank() }
    if (headerKey != null && bodyKey != null && headerKey != bodyKey) {
        throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Idempotency-Key et clientRequestId doivent être identiques.")
    }
    return headerKey ?: bodyKey
}
