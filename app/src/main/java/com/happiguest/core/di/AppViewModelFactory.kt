package com.happiguest.core.di

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import com.happiguest.feature.audit.AuditViewModel
import com.happiguest.feature.auth.AuthViewModel
import com.happiguest.feature.checkin.CheckInViewModel
import com.happiguest.feature.dashboard.DashboardViewModel
import com.happiguest.feature.invitations.InvitationViewModel
import com.happiguest.feature.scanner.ScannerViewModel
import com.happiguest.feature.scanner.ManualSearchViewModel
import com.happiguest.feature.settings.SettingsViewModel
import com.happiguest.feature.tables.TableViewModel
import com.happiguest.feature.users.UserManagementViewModel

class AppViewModelFactory(
    private val container: AppContainer
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return create(modelClass, null)
    }

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        val scannerSavedStateHandle =
            if (modelClass.isAssignableFrom(ScannerViewModel::class.java)) {
                extras.createSavedStateHandle()
            } else {
                null
            }
        return create(modelClass, scannerSavedStateHandle)
    }

    @Suppress("UNCHECKED_CAST")
    private fun <T : ViewModel> create(
        modelClass: Class<T>,
        scannerSavedStateHandle: SavedStateHandle?,
    ): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> {
                AuthViewModel(
                    authRepository = container.authRepository
                ) as T
            }
            modelClass.isAssignableFrom(DashboardViewModel::class.java) -> {
                DashboardViewModel(
                    statisticsRepository = container.statisticsRepository,
                    checkInRepository = container.checkInRepository,
                    authRepository = container.authRepository,
                    connectionState = container.connectionState
                ) as T
            }
            modelClass.isAssignableFrom(ScannerViewModel::class.java) -> {
                ScannerViewModel(
                    invitationRepository = container.invitationRepository,
                    checkInRepository = container.checkInRepository,
                    authRepository = container.authRepository,
                    savedStateHandle = scannerSavedStateHandle ?: SavedStateHandle()
                ) as T
            }
            modelClass.isAssignableFrom(ManualSearchViewModel::class.java) -> {
                ManualSearchViewModel(container.invitationRepository) as T
            }
            modelClass.isAssignableFrom(InvitationViewModel::class.java) -> {
                InvitationViewModel(
                    invitationRepository = container.invitationRepository,
                    tableRepository = container.tableRepository,
                    checkInRepository = container.checkInRepository,
                    auditRepository = container.auditRepository,
                    authRepository = container.authRepository
                ) as T
            }
            modelClass.isAssignableFrom(TableViewModel::class.java) -> {
                TableViewModel(
                    tableRepository = container.tableRepository,
                    invitationRepository = container.invitationRepository,
                    auditRepository = container.auditRepository,
                    authRepository = container.authRepository
                ) as T
            }
            modelClass.isAssignableFrom(CheckInViewModel::class.java) -> {
                CheckInViewModel(
                    checkInRepository = container.checkInRepository,
                    invitationRepository = container.invitationRepository,
                    auditRepository = container.auditRepository,
                    authRepository = container.authRepository
                ) as T
            }
            modelClass.isAssignableFrom(AuditViewModel::class.java) -> {
                AuditViewModel(
                    auditRepository = container.auditRepository
                ) as T
            }
            modelClass.isAssignableFrom(SettingsViewModel::class.java) -> {
                SettingsViewModel(
                    settingsRepository = container.settingsRepository,
                    authRepository = container.authRepository,
                    connectionState = container.connectionState,
                    eventContextRepository = container.eventContextRepository,
                ) as T
            }
            modelClass.isAssignableFrom(UserManagementViewModel::class.java) -> {
                UserManagementViewModel(container.userRepository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
