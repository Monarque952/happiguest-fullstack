package com.happiguest.data.fake

import com.happiguest.domain.model.AuditAction
import com.happiguest.domain.model.AuditLog
import com.happiguest.domain.model.CheckIn
import com.happiguest.domain.model.CheckInStatus
import com.happiguest.domain.model.EventTable
import com.happiguest.domain.model.Guest
import com.happiguest.domain.model.Invitation
import com.happiguest.domain.model.InvitationStatus
import com.happiguest.domain.model.InvitationType
import com.happiguest.domain.model.User
import com.happiguest.domain.model.UserRole

object DemoData {

    val demoUsers = listOf(
        User(
            id = "usr-1",
            username = "agent.jean",
            displayName = "Jean (Agent)",
            role = UserRole.AGENT
        ),
        User(
            id = "usr-2",
            username = "supervisor.ruth",
            displayName = "Ruth (Superviseur)",
            role = UserRole.SUPERVISOR
        ),
        User(
            id = "usr-3",
            username = "admin.landry",
            displayName = "Landry (Admin)",
            role = UserRole.ADMIN
        )
    )

    val demoTables = listOf(
        EventTable(id = "tbl-1", name = "Table 1 (Table d'Honneur)", capacity = 10, notes = "Mariés et parents proches"),
        EventTable(id = "tbl-2", name = "Table 2 (Famille Winnie)", capacity = 12, notes = "Famille côté mariée"),
        EventTable(id = "tbl-3", name = "Table 3 (Famille Landry)", capacity = 12, notes = "Famille côté marié"),
        EventTable(id = "tbl-4", name = "Table 4 (Amis d'Enfance)", capacity = 8, notes = "Amis école et université"),
        EventTable(id = "tbl-5", name = "Table 5 (Collègues & Partenaires)", capacity = 8, notes = "Réseau pro"),
        EventTable(id = "tbl-8", name = "Table 8 (Famille Élargie)", capacity = 10, notes = "Oncles et tantes"),
        EventTable(id = "tbl-12", name = "Table 12 (VIP & Spéciaux)", capacity = 10, notes = "Dignitaires et témoins"),
        EventTable(id = "tbl-15", name = "Table 15 (Jeunesse & Amis)", capacity = 8, notes = "Cousins et amis")
    )

    fun initialTables() = demoTables

    fun initialInvitations(): List<Invitation> {
        val now = System.currentTimeMillis()
        return listOf(
            Invitation(
                id = "inv-1",
                qrValue = "I1.yCOwiaPXkVxmnoUpqAK-V9kN48_U5IsAoKoyGO0l3Q4",
                displayName = "Ameno",
                type = InvitationType.COUPLE,
                capacity = 2,
                admittedCount = 0,
                tableId = "tbl-12",
                tableName = "Table 12 (VIP & Spéciaux)",
                phone = "+243 81 234 5678",
                notes = "Invité d'honneur",
                status = InvitationStatus.ACTIVE,
                guests = listOf(
                    Guest("g-1", "inv-1", "Ameno"),
                    Guest("g-2", "inv-1", "Accompagnateur Ameno")
                ),
                createdAt = now - 86400000 * 5,
                updatedAt = now - 86400000 * 5
            ),
            Invitation(
                id = "inv-2",
                qrValue = "HG-INV-MWINE-5541",
                displayName = "Famille Mwine",
                type = InvitationType.GROUP,
                capacity = 5,
                admittedCount = 3,
                tableId = "tbl-8",
                tableName = "Table 8 (Famille Élargie)",
                phone = "+243 89 333 4455",
                notes = "Arrivée échelonnée prévue",
                status = InvitationStatus.PARTIALLY_USED,
                guests = listOf(
                    Guest("g-3", "inv-2", "Papa Mwine"),
                    Guest("g-4", "inv-2", "Maman Mwine"),
                    Guest("g-5", "inv-2", "Eric Mwine"),
                    Guest("g-6", "inv-2", "Sarah Mwine"),
                    Guest("g-7", "inv-2", "Joel Mwine")
                ),
                createdAt = now - 86400000 * 4,
                updatedAt = now - 3600000
            ),
            Invitation(
                id = "inv-3",
                qrValue = "HG-INV-KALALA-1029",
                displayName = "Jean Kalala",
                type = InvitationType.SINGLE,
                capacity = 1,
                admittedCount = 1,
                tableId = "tbl-4",
                tableName = "Table 4 (Amis d'Enfance)",
                phone = "+243 99 876 5432",
                notes = "Témoin civil",
                status = InvitationStatus.USED,
                guests = listOf(
                    Guest("g-8", "inv-3", "Jean Kalala")
                ),
                createdAt = now - 86400000 * 6,
                updatedAt = now - 7200000
            ),
            Invitation(
                id = "inv-4",
                qrValue = "HG-INV-MBUYI-7712",
                displayName = "Famille Mbuyi",
                type = InvitationType.GROUP,
                capacity = 6,
                admittedCount = 0,
                tableId = "tbl-2",
                tableName = "Table 2 (Famille Winnie)",
                phone = "+243 82 111 2233",
                notes = "Invitation suspendue temporairement - confirmation superviseur requise",
                status = InvitationStatus.BLOCKED,
                guests = listOf(
                    Guest("g-9", "inv-4", "Joseph Mbuyi"),
                    Guest("g-10", "inv-4", "Marie Mbuyi"),
                    Guest("g-11", "inv-4", "David Mbuyi"),
                    Guest("g-12", "inv-4", "Grace Mbuyi"),
                    Guest("g-13", "inv-4", "Jonathan Mbuyi"),
                    Guest("g-14", "inv-4", "Naomi Mbuyi")
                ),
                createdAt = now - 86400000 * 3,
                updatedAt = now - 86400000
            ),
            Invitation(
                id = "inv-5",
                qrValue = "HG-INV-DUPONT-3320",
                displayName = "Claire & Patrick Dupont",
                type = InvitationType.COUPLE,
                capacity = 2,
                admittedCount = 0,
                tableId = "tbl-5",
                tableName = "Table 5 (Collègues & Partenaires)",
                phone = "+33 6 12 34 56 78",
                notes = "Collègues de Winnie",
                status = InvitationStatus.ACTIVE,
                guests = listOf(
                    Guest("g-15", "inv-5", "Claire Dupont"),
                    Guest("g-16", "inv-5", "Patrick Dupont")
                ),
                createdAt = now - 86400000 * 2,
                updatedAt = now - 86400000 * 2
            ),
            Invitation(
                id = "inv-6",
                qrValue = "HG-INV-NGO-8841",
                displayName = "Marcelle Ngo",
                type = InvitationType.SINGLE,
                capacity = 1,
                admittedCount = 0,
                tableId = "tbl-3",
                tableName = "Table 3 (Famille Landry)",
                phone = "+243 85 999 0011",
                notes = "",
                status = InvitationStatus.ACTIVE,
                guests = listOf(
                    Guest("g-17", "inv-6", "Marcelle Ngo")
                ),
                createdAt = now - 86400000,
                updatedAt = now - 86400000
            ),
            Invitation(
                id = "inv-7",
                qrValue = "HG-INV-TSHIM-4419",
                displayName = "Famille Tshimanga",
                type = InvitationType.GROUP,
                capacity = 4,
                admittedCount = 2,
                tableId = "tbl-8",
                tableName = "Table 8 (Famille Élargie)",
                phone = "+243 81 777 8899",
                notes = "2 personnes arriveront plus tard",
                status = InvitationStatus.PARTIALLY_USED,
                guests = listOf(
                    Guest("g-18", "inv-7", "Alidor Tshimanga"),
                    Guest("g-19", "inv-7", "Therese Tshimanga"),
                    Guest("g-20", "inv-7", "Junior Tshimanga"),
                    Guest("g-21", "inv-7", "Cynthia Tshimanga")
                ),
                createdAt = now - 86400000 * 3,
                updatedAt = now - 5400000
            ),
            Invitation(
                id = "inv-8",
                qrValue = "HG-INV-DIDI-9912",
                displayName = "Didier & Sandrine",
                type = InvitationType.COUPLE,
                capacity = 2,
                admittedCount = 2,
                tableId = "tbl-12",
                tableName = "Table 12 (VIP & Spéciaux)",
                phone = "+243 90 444 5566",
                notes = "",
                status = InvitationStatus.USED,
                guests = listOf(
                    Guest("g-22", "inv-8", "Didier"),
                    Guest("g-23", "inv-8", "Sandrine")
                ),
                createdAt = now - 86400000 * 4,
                updatedAt = now - 9000000
            ),
            Invitation(
                id = "inv-9",
                qrValue = "HG-INV-KAS-0012",
                displayName = "Alain Kasongo",
                type = InvitationType.SINGLE,
                capacity = 1,
                admittedCount = 0,
                tableId = "tbl-1",
                tableName = "Table 1 (Table d'Honneur)",
                phone = "+243 82 555 6677",
                notes = "Invitation annulée sur demande de l'invité",
                status = InvitationStatus.CANCELLED,
                guests = listOf(
                    Guest("g-24", "inv-9", "Alain Kasongo")
                ),
                createdAt = now - 86400000 * 7,
                updatedAt = now - 86400000 * 2
            ),
            Invitation(
                id = "inv-10",
                qrValue = "HG-INV-KABEYA-6601",
                displayName = "Professeur Kabeya & Épouse",
                type = InvitationType.COUPLE,
                capacity = 2,
                admittedCount = 0,
                tableId = "tbl-12",
                tableName = "Table 12 (VIP & Spéciaux)",
                phone = "+243 81 000 1122",
                notes = "Doyen Faculté",
                status = InvitationStatus.ACTIVE,
                guests = listOf(
                    Guest("g-25", "inv-10", "Prof. Kabeya"),
                    Guest("g-26", "inv-10", "Mme Kabeya")
                ),
                createdAt = now - 86400000 * 2,
                updatedAt = now - 86400000 * 2
            )
        )
    }

    fun initialCheckIns(): List<CheckIn> {
        val now = System.currentTimeMillis()
        return listOf(
            CheckIn(
                id = "chk-1",
                invitationId = "inv-8",
                invitationName = "Didier & Sandrine",
                countAdmitted = 2,
                agentId = "usr-1",
                agentName = "Jean (Agent)",
                timestamp = now - 9000000,
                status = CheckInStatus.ACCEPTED,
                tableName = "Table 12 (VIP & Spéciaux)"
            ),
            CheckIn(
                id = "chk-2",
                invitationId = "inv-3",
                invitationName = "Jean Kalala",
                countAdmitted = 1,
                agentId = "usr-2",
                agentName = "Ruth (Superviseur)",
                timestamp = now - 7200000,
                status = CheckInStatus.ACCEPTED,
                tableName = "Table 4 (Amis d'Enfance)"
            ),
            CheckIn(
                id = "chk-3",
                invitationId = "inv-7",
                invitationName = "Famille Tshimanga",
                countAdmitted = 2,
                agentId = "usr-1",
                agentName = "Jean (Agent)",
                timestamp = now - 5400000,
                status = CheckInStatus.ACCEPTED,
                tableName = "Table 8 (Famille Élargie)"
            ),
            CheckIn(
                id = "chk-4",
                invitationId = "inv-2",
                invitationName = "Famille Mwine",
                countAdmitted = 3,
                agentId = "usr-2",
                agentName = "Ruth (Superviseur)",
                timestamp = now - 3600000,
                status = CheckInStatus.ACCEPTED,
                tableName = "Table 8 (Famille Élargie)"
            ),
            CheckIn(
                id = "chk-5",
                invitationId = null,
                invitationName = "QR Inconnu",
                countAdmitted = 0,
                agentId = "usr-1",
                agentName = "Jean (Agent)",
                timestamp = now - 1800000,
                status = CheckInStatus.REFUSED,
                refusalReason = "QR code inconnu (QR: HG-UNKNOWN-999)",
                notes = "Invité prétendant être sur la liste sans QR valide"
            ),
            CheckIn(
                id = "chk-6",
                invitationId = "inv-4",
                invitationName = "Famille Mbuyi",
                countAdmitted = 0,
                agentId = "usr-1",
                agentName = "Jean (Agent)",
                timestamp = now - 900000,
                status = CheckInStatus.INCIDENT,
                refusalReason = "Invitation bloquée - orientation vers superviseur",
                tableName = "Table 2 (Famille Winnie)"
            )
        )
    }

    fun initialAuditLogs(): List<AuditLog> {
        val now = System.currentTimeMillis()
        return listOf(
            AuditLog(
                id = "aud-1",
                timestamp = now - 86400000 * 2,
                userId = "usr-3",
                userName = "Landry (Admin)",
                action = AuditAction.LOGIN,
                description = "Connexion administrateur réussie"
            ),
            AuditLog(
                id = "aud-2",
                timestamp = now - 86400000,
                userId = "usr-3",
                userName = "Landry (Admin)",
                action = AuditAction.INVITATION_BLOCKED,
                invitationId = "inv-4",
                invitationName = "Famille Mbuyi",
                description = "Blocage temporaire pour vérification"
            ),
            AuditLog(
                id = "aud-3",
                timestamp = now - 9000000,
                userId = "usr-1",
                userName = "Jean (Agent)",
                action = AuditAction.CHECKIN_CREATED,
                invitationId = "inv-8",
                invitationName = "Didier & Sandrine",
                description = "Entrée validée pour 2 personnes (Table 12)"
            ),
            AuditLog(
                id = "aud-4",
                timestamp = now - 3600000,
                userId = "usr-2",
                userName = "Ruth (Superviseur)",
                action = AuditAction.CHECKIN_CREATED,
                invitationId = "inv-2",
                invitationName = "Famille Mwine",
                description = "Entrée partielle validée pour 3/5 personnes (Table 8)"
            ),
            AuditLog(
                id = "aud-5",
                timestamp = now - 1800000,
                userId = "usr-1",
                userName = "Jean (Agent)",
                action = AuditAction.UNKNOWN_QR_SCANNED,
                description = "Tentative de scan avec un QR code inexistant (HG-UNKNOWN-999)"
            )
        )
    }
}
