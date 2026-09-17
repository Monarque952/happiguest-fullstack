package com.happiguest.core.di

import androidx.compose.runtime.staticCompositionLocalOf
import com.happiguest.data.fake.FakeAuditRepository
import com.happiguest.data.fake.FakeAuthRepository
import com.happiguest.data.fake.FakeCheckInRepository
import com.happiguest.data.fake.FakeInvitationRepository
import com.happiguest.data.fake.FakeSettingsRepository
import com.happiguest.data.fake.FakeStatisticsRepository
import com.happiguest.data.fake.FakeTableRepository
import com.happiguest.domain.repository.AuditRepository
import com.happiguest.domain.repository.AuthRepository
import com.happiguest.domain.repository.CheckInRepository
import com.happiguest.domain.repository.InvitationRepository
import com.happiguest.domain.repository.SettingsRepository
import com.happiguest.domain.repository.StatisticsRepository
import com.happiguest.domain.repository.TableRepository

interface AppContainer {
    val authRepository: AuthRepository
    val invitationRepository: InvitationRepository
    val checkInRepository: CheckInRepository
    val tableRepository: TableRepository
    val auditRepository: AuditRepository
    val statisticsRepository: StatisticsRepository
    val settingsRepository: SettingsRepository
}

class DefaultAppContainer : AppContainer {
    override val auditRepository: AuditRepository by lazy {
        FakeAuditRepository()
    }

    override val authRepository: AuthRepository by lazy {
        FakeAuthRepository(auditRepository)
    }

    override val tableRepository: TableRepository by lazy {
        FakeTableRepository()
    }

    override val invitationRepository: InvitationRepository by lazy {
        FakeInvitationRepository(tableRepository)
    }

    override val checkInRepository: CheckInRepository by lazy {
        FakeCheckInRepository(invitationRepository, auditRepository)
    }

    override val statisticsRepository: StatisticsRepository by lazy {
        FakeStatisticsRepository(invitationRepository, checkInRepository, tableRepository)
    }

    override val settingsRepository: SettingsRepository by lazy {
        FakeSettingsRepository()
    }
}

val LocalAppContainer = staticCompositionLocalOf<AppContainer> {
    error("AppContainer must be provided by HappiGuestApplication")
}
