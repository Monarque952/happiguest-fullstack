package com.happiguest.data.fake

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeAuthRepositoryTest {
    @Test
    fun onlyExactDemoUsernameAndPasswordCanLogin() = runBlocking {
        val audit = FakeAuditRepository()
        val auth = FakeAuthRepository(audit)
        auth.logout()

        assertTrue(auth.login("agent.jean", "agent123").isSuccess)
        auth.logout()
        assertFalse(auth.login("agent.jean", "wrong-password").isSuccess)
        assertFalse(auth.login("agent.jean-extra", "agent123").isSuccess)
    }

    @Test
    fun demoUsernameMatchingIgnoresCaseAndPeripheralSpaces() = runBlocking {
        val auth = FakeAuthRepository(FakeAuditRepository())
        auth.logout()

        assertTrue(auth.login("  AGENT.JEAN  ", "agent123").isSuccess)
    }

    @Test
    fun logoutClearsCurrentSession() = runBlocking {
        val auth = FakeAuthRepository(FakeAuditRepository())
        auth.login("admin.landry", "admin123")
        auth.logout()
        assertNull(auth.getCurrentUser())
    }
}
