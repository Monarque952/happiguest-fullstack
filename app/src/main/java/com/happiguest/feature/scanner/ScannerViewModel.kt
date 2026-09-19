package com.happiguest.feature.scanner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.happiguest.domain.model.CheckInResult
import com.happiguest.domain.model.Invitation
import com.happiguest.domain.model.UserRole
import com.happiguest.domain.repository.AuthRepository
import com.happiguest.domain.repository.CheckInRepository
import com.happiguest.domain.repository.InvitationRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface ScanNavigationEvent {
    data class NavigateToDecision(val qrValue: String) : ScanNavigationEvent
    data class NavigateToCreateInvitation(val qrValue: String) : ScanNavigationEvent
    data class NavigateToEditInvitation(val invitationId: String) : ScanNavigationEvent
    data class ShowToast(val message: String) : ScanNavigationEvent
}

data class ScannerUiState(
    val scannerMode: ScannerMode = ScannerMode.ACCESS_CONTROL,
    val lastHandledMode: ScannerMode? = null,
    val isScanningActive: Boolean = true,
    val torchEnabled: Boolean = false,
    val isProcessing: Boolean = false,
    val lastScannedCode: String? = null,
    val currentInvitation: Invitation? = null,
    val preparationExistingInvitation: Invitation? = null,
    val selectedCountToAdmit: Int = 1,
    val checkInResult: CheckInResult? = null,
    val refusalNotes: String = "",
    val operationError: String? = null
)

class ScannerViewModel(
    private val invitationRepository: InvitationRepository,
    private val checkInRepository: CheckInRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScannerUiState())
    val uiState: StateFlow<ScannerUiState> = _uiState.asStateFlow()

    private val _navigationEvents = MutableSharedFlow<ScanNavigationEvent>()
    val navigationEvents: SharedFlow<ScanNavigationEvent> = _navigationEvents.asSharedFlow()

    private var lastScanTimestamp = 0L
    private var currentRole: UserRole? = null
    private var currentSessionUserId: String? = null
    private var pendingCheckInIntent: PendingIntent? = null
    private var pendingRefusalIntent: PendingIntent? = null

    init {
        viewModelScope.launch {
            authRepository.observeCurrentUser().collect { user ->
                onSessionChanged(user)
            }
        }
    }

    fun onSessionChanged(user: com.happiguest.domain.model.User?) {
        val sessionChanged = currentSessionUserId != user?.id
        currentSessionUserId = user?.id
        currentRole = user?.role
        if (sessionChanged || user?.role?.canAccessPreparation != true) {
            _uiState.update { state ->
                state.copy(
                    scannerMode = if (user?.role?.canAccessPreparation == true) state.scannerMode else ScannerMode.ACCESS_CONTROL,
                    isScanningActive = true,
                    isProcessing = false,
                    lastScannedCode = null,
                    currentInvitation = null,
                    preparationExistingInvitation = null,
                    selectedCountToAdmit = 1,
                    checkInResult = null,
                    refusalNotes = "",
                    operationError = null
                )
            }
            lastScanTimestamp = 0L
        }
    }

    fun setScannerMode(mode: ScannerMode) {
        viewModelScope.launch {
            val role = authRepository.getCurrentUser()?.role ?: currentRole
            if (mode == ScannerMode.PREPARATION && role?.canAccessPreparation != true) {
                return@launch
            }
            _uiState.update { it.copy(scannerMode = mode) }
            resetForNextScan()
        }
    }

    fun toggleTorch() {
        _uiState.update { it.copy(torchEnabled = !it.torchEnabled) }
    }

    fun onQrScanned(qrValue: String) {
        val now = System.currentTimeMillis()
        if (now - lastScanTimestamp < 1500) {
            return // Throttled
        }
        lastScanTimestamp = now

        if (qrValue.isBlank()) return

        viewModelScope.launch {
            currentRole = authRepository.getCurrentUser()?.role
            _uiState.update { it.copy(isScanningActive = false, lastScannedCode = qrValue) }

            val preparationAllowed = currentRole?.canAccessPreparation == true
            if (_uiState.value.scannerMode == ScannerMode.PREPARATION && preparationAllowed) {
                _uiState.update { it.copy(lastHandledMode = ScannerMode.PREPARATION) }
                handlePreparationScan(qrValue)
            } else {
                if (_uiState.value.scannerMode == ScannerMode.PREPARATION && !preparationAllowed) {
                    _uiState.update { it.copy(scannerMode = ScannerMode.ACCESS_CONTROL) }
                }
                _uiState.update { it.copy(lastHandledMode = ScannerMode.ACCESS_CONTROL) }
                handleAccessControlScan(qrValue)
            }
        }
    }

    private suspend fun handlePreparationScan(qrValue: String) {
        if (currentRole?.canAccessPreparation != true) {
            _uiState.update { it.copy(scannerMode = ScannerMode.ACCESS_CONTROL) }
            handleAccessControlScan(qrValue)
            return
        }
        _uiState.update { it.copy(isProcessing = true) }
        val result = invitationRepository.findByQr(qrValue)
        val existing = result.getOrNull()

        if (existing != null) {
            _uiState.update {
                it.copy(
                    isProcessing = false,
                    preparationExistingInvitation = existing
                )
            }
        } else {
            _uiState.update { it.copy(isProcessing = false) }
            _navigationEvents.emit(ScanNavigationEvent.NavigateToCreateInvitation(qrValue))
        }
    }

    fun loadInvitationForDecision(qrValue: String) {
        if (qrValue.isBlank()) return
        _uiState.update { it.copy(isScanningActive = false, lastScannedCode = qrValue) }
        
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true) }
            val result = invitationRepository.findByQr(qrValue)
            val invitation = result.getOrNull()

            if (invitation != null) {
                val initialCount = if (invitation.remainingCount > 0) 1 else 0
                _uiState.update {
                    it.copy(
                        isProcessing = false,
                        currentInvitation = invitation,
                        selectedCountToAdmit = initialCount.coerceAtLeast(1),
                        checkInResult = null
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isProcessing = false,
                        currentInvitation = null,
                        checkInResult = CheckInResult.UnknownInvitation(qrValue)
                    )
                }
            }
        }
    }

    fun loadInvitationForDecision(invitation: Invitation) {
        _uiState.update {
            it.copy(
                isScanningActive = false,
                lastScannedCode = null,
                currentInvitation = invitation,
                selectedCountToAdmit = invitation.remainingCount.coerceAtLeast(1),
                checkInResult = null,
                operationError = null
            )
        }
    }

    fun setPendingQr(qrValue: String) {
        if (qrValue.isNotEmpty()) {
            _uiState.update { it.copy(lastScannedCode = qrValue) }
        }
    }

    private suspend fun handleAccessControlScan(qrValue: String) {
        _uiState.update { it.copy(isProcessing = true) }
        val result = invitationRepository.findByQr(qrValue)
        val invitation = result.getOrNull()

        if (invitation != null) {
            val initialCount = if (invitation.remainingCount > 0) 1 else 0
            _uiState.update {
                it.copy(
                    isProcessing = false,
                    currentInvitation = invitation,
                    selectedCountToAdmit = initialCount.coerceAtLeast(1),
                    checkInResult = null
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    isProcessing = false,
                    currentInvitation = null,
                    checkInResult = CheckInResult.UnknownInvitation(qrValue)
                )
            }
        }
        _navigationEvents.emit(ScanNavigationEvent.NavigateToDecision(qrValue))
    }

    fun updateCountToAdmit(newCount: Int) {
        val max = _uiState.value.currentInvitation?.remainingCount ?: 1
        val clamped = newCount.coerceIn(1, max.coerceAtLeast(1))
        _uiState.update { it.copy(selectedCountToAdmit = clamped) }
    }

    fun confirmAdmission(onCompleted: (Boolean) -> Unit) {
        val inv = _uiState.value.currentInvitation ?: return
        val count = _uiState.value.selectedCountToAdmit
        val intent = PendingIntent(
            subject = inv.id.ifBlank { inv.qrValue },
            value = count.toString(),
        )
        val idempotencyKey = idempotencyKeyFor(intent, isRefusal = false)

        viewModelScope.launch {
            if (_uiState.value.isProcessing) return@launch
            _uiState.update { it.copy(isProcessing = true) }
            val user = authRepository.getCurrentUser()
            val agentId = user?.id ?: "agent-1"
            val agentName = user?.displayName ?: "Agent d'accueil"

            val result = if (inv.qrValue.isBlank()) {
                checkInRepository.performManualCheckIn(
                    invitationId = inv.id,
                    countToAdmit = count,
                    agentId = agentId,
                    agentName = agentName,
                    idempotencyKey = idempotencyKey
                )
            } else {
                checkInRepository.performCheckIn(
                    qrValue = inv.qrValue,
                    countToAdmit = count,
                    agentId = agentId,
                    agentName = agentName,
                    idempotencyKey = idempotencyKey
                )
            }

            _uiState.update {
                it.copy(
                    isProcessing = false,
                    checkInResult = result
                )
            }

            if (result is CheckInResult.Success) {
                pendingCheckInIntent = null
                onCompleted(true)
            } else {
                onCompleted(false)
            }
        }
    }

    fun recordRefusal(
        reason: String,
        onCompleted: () -> Unit,
        onError: (String) -> Unit
    ) {
        val code = _uiState.value.lastScannedCode ?: return
        val inv = _uiState.value.currentInvitation
        val intent = PendingIntent(
            subject = inv?.id ?: code,
            value = reason.trim(),
        )
        val idempotencyKey = idempotencyKeyFor(intent, isRefusal = true)

        viewModelScope.launch {
            if (_uiState.value.isProcessing) return@launch
            _uiState.update { it.copy(isProcessing = true) }
            val user = authRepository.getCurrentUser()
            val agentId = user?.id ?: "agent-1"
            val agentName = user?.displayName ?: "Agent d'accueil"

            val result = runCatching {
                checkInRepository.recordRefusal(
                    qrValue = code,
                    reason = reason,
                    agentId = agentId,
                    agentName = agentName,
                    idempotencyKey = idempotencyKey,
                    invitationId = inv?.id,
                    invitationName = inv?.displayName
                )
            }.getOrElse { error -> Result.failure(error) }

            result.fold(
                onSuccess = {
                    pendingRefusalIntent = null
                    _uiState.update {
                        it.copy(
                            isProcessing = false,
                            operationError = null,
                            checkInResult = CheckInResult.Error("Accès refusé : $reason")
                        )
                    }
                    onCompleted()
                },
                onFailure = { error ->
                    val message = error.message ?: "Impossible d'enregistrer le refus."
                    _uiState.update {
                        it.copy(
                            isProcessing = false,
                            operationError = message,
                            checkInResult = CheckInResult.Error(message)
                        )
                    }
                    onError(message)
                }
            )
        }
    }

    fun resetForNextScan() {
        _uiState.update {
            it.copy(
                isScanningActive = true,
                isProcessing = false,
                currentInvitation = null,
                preparationExistingInvitation = null,
                checkInResult = null,
                operationError = null,
                lastScannedCode = null,
                selectedCountToAdmit = 1
            )
        }
        pendingCheckInIntent = null
        pendingRefusalIntent = null
    }

    /**
     * A network retry keeps its key only while it represents the exact same user intent.
     * A changed quantity or refusal reason is a new command and must never replay the old one.
     */
    private fun idempotencyKeyFor(intent: PendingIntent, isRefusal: Boolean): String {
        val current = if (isRefusal) pendingRefusalIntent else pendingCheckInIntent
        if (current?.subject == intent.subject && current.value == intent.value) return current.key

        val replacement = intent.copy(key = UUID.randomUUID().toString())
        if (isRefusal) pendingRefusalIntent = replacement else pendingCheckInIntent = replacement
        return replacement.key
    }

    private data class PendingIntent(
        val subject: String,
        val value: String,
        val key: String = "",
    )

    companion object {
        fun provideFactory(
            invitationRepository: InvitationRepository,
            checkInRepository: CheckInRepository,
            authRepository: AuthRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ScannerViewModel(invitationRepository, checkInRepository, authRepository) as T
            }
        }
    }
}
