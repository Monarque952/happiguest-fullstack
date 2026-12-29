package com.happiguest.backend.invitations

import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.ErrorCode

private const val MAX_CSV_BYTES = 2 * 1024 * 1024
private const val MAX_ROWS = 1_000
private const val MAX_FIELD_LENGTH = 500
private const val SCHEMA_VERSION = 1

private val expectedHeaders =
    listOf("display_name", "type", "capacity", "phone", "notes", "table_name", "guest_names")

object InvitationCsvParser {
    fun preview(csv: String): InvitationImportPreview {
        if (csv.toByteArray(Charsets.UTF_8).size > MAX_CSV_BYTES) {
            throw ApiException(413, ErrorCode.VALIDATION_ERROR, "Le fichier CSV dépasse la taille maximale de 2 Mo.")
        }
        val records = parseRecords(csv)
        if (records.isEmpty()) {
            throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Le fichier CSV est vide.")
        }
        val headers = records.first().map { normalizeHeader(it) }
        if (headers != expectedHeaders) {
            throw ApiException(
                400,
                ErrorCode.VALIDATION_ERROR,
                "En-têtes CSV attendus : ${expectedHeaders.joinToString(",")}",
            )
        }
        val data = records.drop(1)
        if (data.size > MAX_ROWS) {
            throw ApiException(413, ErrorCode.VALIDATION_ERROR, "Le fichier CSV dépasse la limite de $MAX_ROWS lignes.")
        }
        val seen = mutableSetOf<String>()
        val rows = data.mapIndexed { index, values -> parseRow(index + 2, values, seen) }
        return InvitationImportPreview(
            schemaVersion = SCHEMA_VERSION,
            totalRows = rows.size,
            validRows = rows.count { it.status == "VALID" },
            duplicateRows = rows.count { it.status == "DUPLICATE" },
            invalidRows = rows.count { it.status == "INVALID" },
            rows = rows,
        )
    }

    private fun parseRow(
        rowNumber: Int,
        values: List<String>,
        seen: MutableSet<String>,
    ): InvitationImportPreviewRow {
        val fields = values.take(expectedHeaders.size) + List((expectedHeaders.size - values.size).coerceAtLeast(0)) { "" }
        val issues = mutableListOf<String>()
        if (values.size != expectedHeaders.size) issues += "Nombre de colonnes invalide."
        if (fields.any { it.length > MAX_FIELD_LENGTH }) issues += "Un champ dépasse 500 caractères."

        val displayName = fields[0].trim()
        val type = fields[1].trim().uppercase()
        val capacity = fields[2].trim().toIntOrNull()
        val phone = fields[3].trim().takeIf(String::isNotBlank)
        val notes = fields[4].trim().takeIf(String::isNotBlank)
        val tableName = fields[5].trim().takeIf(String::isNotBlank)
        val guestNames = fields[6].split('|').map { it.trim() }.filter(String::isNotBlank)

        if (displayName.isBlank()) issues += "display_name est obligatoire."
        if (type !in setOf("SINGLE", "COUPLE", "GROUP")) issues += "type doit être SINGLE, COUPLE ou GROUP."
        if (capacity == null || capacity !in 1..10_000) issues += "capacity doit être un entier entre 1 et 10000."
        if (capacity != null && guestNames.size > capacity) issues += "guest_names dépasse la capacité."

        val duplicateKey = duplicateKey(displayName, phone, guestNames)
        val duplicate = issues.isEmpty() && !seen.add(duplicateKey)
        if (duplicate) issues += "Doublon détecté dans le fichier."
        val status =
            when {
                issues.any { it.startsWith("Doublon") } -> "DUPLICATE"
                issues.isNotEmpty() -> "INVALID"
                else -> "VALID"
            }
        return InvitationImportPreviewRow(
            rowNumber,
            displayName,
            type,
            capacity,
            phone,
            notes,
            tableName,
            guestNames,
            status,
            issues,
        )
    }

    private fun duplicateKey(
        displayName: String,
        phone: String?,
        guests: List<String>,
    ): String =
        phone?.filter(Char::isDigit)?.takeIf(String::isNotBlank)?.let { "phone:$it" }
            ?: "name:${displayName.lowercase().collapseWhitespace()}|guests:${guests.joinToString("|") { it.lowercase().collapseWhitespace() }}"

    private fun String.collapseWhitespace(): String = trim().replace(Regex("\\s+"), " ")

    private fun normalizeHeader(value: String): String = value.removePrefix("\uFEFF").trim().lowercase()

    private fun parseRecords(csv: String): List<List<String>> {
        val result = mutableListOf<List<String>>()
        var record = mutableListOf<String>()
        val field = StringBuilder()
        var quoted = false
        var index = 0
        while (index < csv.length) {
            val char = csv[index]
            when {
                char == '"' && quoted && index + 1 < csv.length && csv[index + 1] == '"' -> {
                    field.append('"')
                    index++
                }
                char == '"' -> quoted = !quoted
                char == ',' && !quoted -> {
                    record += field.toString()
                    field.clear()
                }
                (char == '\n' || char == '\r') && !quoted -> {
                    record += field.toString()
                    field.clear()
                    if (record.any { it.isNotBlank() }) result += record
                    record = mutableListOf()
                    if (char == '\r' && index + 1 < csv.length && csv[index + 1] == '\n') index++
                }
                else -> field.append(char)
            }
            index++
        }
        if (quoted) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Le fichier CSV contient une chaîne entre guillemets non fermée.")
        record += field.toString()
        if (record.any { it.isNotBlank() }) result += record
        return result
    }
}
