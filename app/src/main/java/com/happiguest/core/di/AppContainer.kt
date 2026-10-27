package com.happiguest.core.di

import androidx.compose.runtime.staticCompositionLocalOf
import android.content.Context
import com.happiguest.core.sync.DataRefreshCoordinator
import com.happiguest.data.local.LocalSettingsRepository
import com.happiguest.data.remote.KeystoreSessionStore
import com.happiguest.data.remote.RemoteAuditRepository
import com.happiguest.data.remote.RemoteAuthRepository
import com.happiguest.data.remote.RemoteCheckInRepository
import com.happiguest.data.remote.RemoteHttpClient
import com.happiguest.data.remote.RemoteInvitationRepository
import com.happiguest.data.remote.RemoteEventContextRepository
import com.happiguest.data.remote.RemoteStatisticsRepository
import com.happiguest.data.remote.RemoteTableRepository
import com.happiguest.data.remote.RemoteUserRepository
import com.happiguest.domain.repository.AuditRepository
import com.happiguest.domain.repository.AuthRepository
import com.happiguest.domain.repository.CheckInRepository
import com.happiguest.domain.repository.EventContextRepository
import com.happiguest.domain.repository.InvitationRepository
import com.happiguest.domain.repository.SettingsRepository
import com.happiguest.domain.repository.StatisticsRepository
import com.happiguest.domain.repository.TableRepository
import com.happiguest.domain.model.ConnectionState
import kotlinx.coroutines.flow.StateFlow

interface AppContainer {
    val authRepository: AuthRepository
    val invitationRepository: InvitationRepository
    val checkInRepository: CheckInRepository
    val tableRepository: TableRepository
    val auditRepository: AuditRepository
    val statisticsRepository: StatisticsRepository
    val settingsRepository: SettingsRepository
    val eventContextRepository: EventContextRepository
    val userRepository: RemoteUserRepository
    val connectionState: StateFlow<ConnectionState>
    val dataRefreshCoordinator: DataRefreshCoordinator
}

class DefaultAppContainer(context: Context) : AppContainer {
    private val sessionStore by lazy { KeystoreSessionStore(context) }
    private val httpClient by lazy { RemoteHttpClient(sessionStore) }

    override val auditRepository: AuditRepository by lazy {
        RemoteAuditRepository(httpClient)
    }

    override val authRepository: AuthRepository by lazy {
        RemoteAuthRepository(httpClient, sessionStore)
    }

    override val tableRepository: TableRepository by lazy {
        RemoteTableRepository(httpClient)
    }

    override val invitationRepository: InvitationRepository by lazy {
        RemoteInvitationRepository(httpClient)
    }

    override val checkInRepository: CheckInRepository by lazy {
        RemoteCheckInRepository(httpClient, invitationRepository)
    }

    override val statisticsRepository: StatisticsRepository by lazy {
        RemoteStatisticsRepository(httpClient)
    }

    override val settingsRepository: SettingsRepository by lazy {
        LocalSettingsRepository(context)
    }

    override val eventContextRepository: EventContextRepository by lazy {
        RemoteEventContextRepository(httpClient, settingsRepository)
    }

    override val userRepository: RemoteUserRepository by lazy {
        RemoteUserRepository(httpClient)
    }

    override val connectionState: StateFlow<ConnectionState>
        get() = httpClient.connectionState

    override val dataRefreshCoordinator: DataRefreshCoordinator by lazy {
        DataRefreshCoordinator(
            clearActions = listOf(
                { statisticsRepository.clearCachedData() },
                { invitationRepository.clearCachedData() },
                { checkInRepository.clearCachedData() },
                { tableRepository.clearCachedData() },
                { auditRepository.clearCachedData() },
            ),
            refreshActions = listOf(
                { statisticsRepository.getStatistics() },
                { checkInRepository.getCheckIns() },
            ),
            backgroundRefreshActions = listOf(
                { invitationRepository.getInvitations() },
                { tableRepository.getTables() },
                { auditRepository.getAuditLogs() },
            ),
        )
    }
}

val LocalAppContainer = staticCompositionLocalOf<AppContainer> {
    error("AppContainer must be provided by HappiGuestApplication")
}
