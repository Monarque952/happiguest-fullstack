package com.happiguest.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.TableRestaurant
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String) {
    // Auth & Profile
    data object Login : Screen("login")
    data object Profile : Screen("profile")
    data object Settings : Screen("settings")

    // Bottom Bar Root Screens
    data object Dashboard : Screen("dashboard")
    data object Scanner : Screen("scanner")
    data object Invitations : Screen("invitations")
    data object Tables : Screen("tables")
    data object Audit : Screen("audit")

    // Scanner flows
    data object ManualQr : Screen("scanner/manual")
    data object ScanDecision : Screen("scanner/decision")

    // Invitation flows
    data object InvitationDetail : Screen("invitation/detail/{invitationId}") {
        fun createRoute(invitationId: String): String = "invitation/detail/$invitationId"
    }
    data object InvitationForm : Screen("invitation/form?invitationId={invitationId}") {
        fun createRoute(invitationId: String? = null): String =
            if (invitationId != null) "invitation/form?invitationId=$invitationId" else "invitation/form"
    }
    data object InvitationBlock : Screen("invitation/block/{invitationId}") {
        fun createRoute(invitationId: String): String = "invitation/block/$invitationId"
    }
    data object InvitationCancel : Screen("invitation/cancel/{invitationId}") {
        fun createRoute(invitationId: String): String = "invitation/cancel/$invitationId"
    }
    data object InvitationDelete : Screen("invitation/delete/{invitationId}") {
        fun createRoute(invitationId: String): String = "invitation/delete/$invitationId"
    }

    // Table flows
    data object TableDetail : Screen("table/detail/{tableId}") {
        fun createRoute(tableId: String): String = "table/detail/$tableId"
    }
    data object TableForm : Screen("table/form?tableId={tableId}") {
        fun createRoute(tableId: String? = null): String =
            if (tableId != null) "table/form?tableId=$tableId" else "table/form"
    }
    data object TableDelete : Screen("table/delete/{tableId}") {
        fun createRoute(tableId: String): String = "table/delete/$tableId"
    }

    // CheckIn / History & Stats flows
    data object CheckInList : Screen("checkins")
    data object CheckInDetail : Screen("checkin/detail/{checkInId}") {
        fun createRoute(checkInId: String): String = "checkin/detail/$checkInId"
    }
    data object CheckInReverse : Screen("checkin/reverse/{checkInId}") {
        fun createRoute(checkInId: String): String = "checkin/reverse/$checkInId"
    }
    data object Statistics : Screen("statistics")
}

data class BottomNavItem(
    val screen: Screen,
    val title: String,
    val icon: ImageVector,
    val testTag: String
)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Dashboard, "Accueil", Icons.Default.Dashboard, "nav_dashboard"),
    BottomNavItem(Screen.Scanner, "Scanner", Icons.Default.QrCodeScanner, "nav_scanner"),
    BottomNavItem(Screen.Invitations, "Invités", Icons.Default.People, "nav_invitations"),
    BottomNavItem(Screen.Tables, "Tables", Icons.Default.TableRestaurant, "nav_tables"),
    BottomNavItem(Screen.Audit, "Audit", Icons.Default.Security, "nav_audit")
)
