package com.happiguest.navigation

import com.happiguest.domain.model.UserRole
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RouteAccessPolicyTest {
    @Test
    fun agentCannotOpenSupervisorOrAdminRoutes() {
        assertFalse(isRouteAllowed(Screen.Tables.route, UserRole.AGENT))
        assertFalse(isRouteAllowed(Screen.Audit.route, UserRole.AGENT))
        assertFalse(isRouteAllowed(Screen.CheckInList.route, UserRole.AGENT))
        assertFalse(isRouteAllowed(Screen.InvitationForm.route, UserRole.AGENT))
        assertFalse(isRouteAllowed(Screen.InvitationCancel.route, UserRole.AGENT))
        assertTrue(isRouteAllowed(Screen.Scanner.route, UserRole.AGENT))
        assertTrue(isRouteAllowed(Screen.Invitations.route, UserRole.AGENT))
    }

    @Test
    fun supervisorCanCorrectButCannotPrepareOrManageTables() {
        assertTrue(isRouteAllowed(Screen.Audit.route, UserRole.SUPERVISOR))
        assertTrue(isRouteAllowed(Screen.CheckInReverse.route, UserRole.SUPERVISOR))
        assertFalse(isRouteAllowed(Screen.InvitationForm.route, UserRole.SUPERVISOR))
        assertFalse(isRouteAllowed(Screen.InvitationCancel.createRoute("inv-1"), UserRole.SUPERVISOR))
        assertFalse(isRouteAllowed(Screen.Tables.route, UserRole.SUPERVISOR))
    }

    @Test
    fun unauthenticatedUsersCanOnlyOpenLogin() {
        assertTrue(isRouteAllowed(Screen.Login.route, null))
        assertFalse(isRouteAllowed(Screen.Dashboard.route, null))
    }

    @Test
    fun onlyAdminsCanOpenUserManagement() {
        assertTrue(isRouteAllowed(Screen.UserManagement.route, UserRole.ADMIN))
        assertFalse(isRouteAllowed(Screen.UserManagement.route, UserRole.SUPERVISOR))
        assertFalse(isRouteAllowed(Screen.UserManagement.route, UserRole.AGENT))
    }

    @Test
    fun authenticatedUsersCanOpenPasswordChange() {
        assertTrue(isRouteAllowed(Screen.ChangePassword.route, UserRole.AGENT))
        assertTrue(isRouteAllowed(Screen.ChangePassword.route, UserRole.SUPERVISOR))
        assertTrue(isRouteAllowed(Screen.ChangePassword.route, UserRole.ADMIN))
    }

    @Test
    fun forcedPasswordChangeUsersCannotOpenOtherRoutes() {
        assertTrue(isRouteAllowed(Screen.ChangePassword.route, UserRole.ADMIN, mustChangePassword = true))
        assertFalse(isRouteAllowed(Screen.Profile.route, UserRole.ADMIN, mustChangePassword = true))
        assertFalse(isRouteAllowed(Screen.Dashboard.route, UserRole.ADMIN, mustChangePassword = true))
    }
}
