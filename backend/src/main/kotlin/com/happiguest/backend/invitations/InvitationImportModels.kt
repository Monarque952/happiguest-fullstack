package com.happiguest.backend.invitations

import kotlinx.serialization.Serializable

@Serializable
data class InvitationImportPreview(
    val schemaVersion: Int,
    val totalRows: Int,
    val validRows: Int,
    val duplicateRows: Int,
    val invalidRows: Int,
    val rows: List<InvitationImportPreviewRow>,
)

@Serializable
data class InvitationImportPreviewRow(
    val rowNumber: Int,
    val displayName: String,
    val type: String,
    val capacity: Int? = null,
    val phone: String? = null,
    val notes: String? = null,
    val tableName: String? = null,
    val guestNames: List<String> = emptyList(),
    val status: String,
    val issues: List<String> = emptyList(),
)
