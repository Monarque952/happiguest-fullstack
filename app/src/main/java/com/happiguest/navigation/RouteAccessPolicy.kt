package com.happiguest.navigation

import com.happiguest.domain.model.UserRole

fun isRouteAllowed(route: String?, role: UserRole?): Boolean {
    if (route == null || route == Screen.Login.route) return true
    if (role == null) return false

    return when {
        route == Screen.Tables.route || route.startsWith("table/") -> role.canManageTables
        route == Screen.Audit.route -> role.canViewAudit
        route == Screen.CheckInList.route || route.startsWith("checkin/") -> role.canViewStatistics
        route == Screen.Statistics.route -> role.canViewStatistics
        route == Screen.InvitationForm.route || route.startsWith("invitation/form") -> role.canManageInvitations
        route == Screen.InvitationBlock.route || route.startsWith("invitation/block") -> role.canBlockInvitation
        route == Screen.InvitationCancel.route || route.startsWith("invitation/cancel") -> role.canCancelInvitation
        route == Screen.InvitationDelete.route || route.startsWith("invitation/delete") -> role.canDeleteInvitation
        else -> true
    }
}
