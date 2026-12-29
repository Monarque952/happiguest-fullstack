package com.happiguest.backend.invitations

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class InvitationCsvParserTest {
    @Test
    fun `preview validates rows and detects duplicates`() {
        val result =
            InvitationCsvParser.preview(
                "display_name,type,capacity,phone,notes,table_name,guest_names\n" +
                    "Famille K,group,4,+243 800 111,Note,A1,Alice|Bob\n" +
                    "Famille K,group,4,+243 800 111,,,Alice|Bob\n" +
                    "Sans capacité,single,, ,,,",
            )

        assertEquals(3, result.totalRows)
        assertEquals(1, result.validRows)
        assertEquals(1, result.duplicateRows)
        assertEquals(1, result.invalidRows)
        assertEquals("DUPLICATE", result.rows[1].status)
    }

    @Test
    fun `preview supports quoted commas and rejects malformed headers`() {
        val result =
            InvitationCsvParser.preview(
                "display_name,type,capacity,phone,notes,table_name,guest_names\n" +
                    "\"Famille, K\",GROUP,2,,,A1,\"Alice|Bob\"",
            )
        assertEquals("Famille, K", result.rows.single().displayName)

        val failure =
            assertFailsWith<Exception> {
                InvitationCsvParser.preview("name,type,capacity\nTest,SINGLE,1")
            }
        assertTrue(failure.message.orEmpty().contains("En-têtes"))
    }
}
