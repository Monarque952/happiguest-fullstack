package com.happiguest.navigation

import com.happiguest.domain.model.UserRole

fun isRouteAllowed(route: String?, role: UserRole?, mustChangePassword: Boolean = false): Boolean {
    if (route == null || route == Screen.Login.route) return true
    if (role == null) return false
    if (mustChangePassword) return route == Screen.ChangePassword.route

    return when {
        route == Screen.UserManagement.route -> role == UserRole.ADMIN
        route == Screen.Tables.route || route.startsWith("table/") -> role.canManageTables
        route == Screen.Audit.route -> role.canViewAudit
        route == Screen.CheckInList.route || route.startsWith("checkin/") -> role.canViewStatistics
        route == Screen.Statistics.route -> role.canViewStatistics
        route == Screen.InvitationForm.route || route.startsWith("invitation/form") -> role.canManageInvitations
        route == Screen.InvitationBlock.route || route.startsWith("invitation/block") -> role.canBlockInvitation
        route == Screen.InvitationCancel.route || route.startsWith("invitation/cancel") -> role.canCancelInvitation
        else -> true
    }
}
