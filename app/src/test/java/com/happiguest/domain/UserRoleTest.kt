package com.happiguest.domain

import com.happiguest.domain.model.UserRole
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UserRoleTest {
    @Test
    fun agentHasOnlyControlCapabilities() {
        assertFalse(UserRole.AGENT.canAccessPreparation)
        assertFalse(UserRole.AGENT.canViewAudit)
        assertFalse(UserRole.AGENT.canReverseCheckIn)
        assertFalse(UserRole.AGENT.canViewFullQr)
    }

    @Test
    fun supervisorGetsCorrectionCapabilitiesButNotPreparation() {
        assertTrue(UserRole.SUPERVISOR.canReverseCheckIn)
        assertTrue(UserRole.SUPERVISOR.canBlockInvitation)
        assertFalse(UserRole.SUPERVISOR.canCancelInvitation)
        assertTrue(UserRole.SUPERVISOR.canViewAudit)
        assertFalse(UserRole.SUPERVISOR.canAccessPreparation)
        assertFalse(UserRole.SUPERVISOR.canManageTables)
    }

    @Test
    fun adminGetsPreparationAndSensitiveCapabilities() {
        assertTrue(UserRole.ADMIN.canAccessPreparation)
        assertTrue(UserRole.ADMIN.canManageInvitations)
        assertTrue(UserRole.ADMIN.canManageTables)
        assertTrue(UserRole.ADMIN.canViewFullQr)
        assertTrue(UserRole.ADMIN.canCancelInvitation)
    }
}
