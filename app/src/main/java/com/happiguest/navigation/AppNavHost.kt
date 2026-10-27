package com.happiguest.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.toArgb
import androidx.activity.ComponentActivity
import androidx.core.view.WindowCompat
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.happiguest.HappiGuestApplication
import com.happiguest.core.designsystem.theme.IvoryBackground
import com.happiguest.core.designsystem.component.LoadingState
import com.happiguest.core.designsystem.component.NoActiveEventState
import com.happiguest.core.di.AppViewModelFactory
import com.happiguest.domain.model.UserRole
import com.happiguest.domain.model.EventMembership
import com.happiguest.domain.model.MembershipStatus
import com.happiguest.feature.audit.AuditLogScreen
import com.happiguest.feature.audit.AuditViewModel
import com.happiguest.feature.auth.AuthViewModel
import com.happiguest.feature.auth.ChangePasswordScreen
import com.happiguest.feature.auth.LoginScreen
import com.happiguest.feature.checkin.CheckInDetailScreen
import com.happiguest.feature.checkin.CheckInListScreen
import com.happiguest.feature.checkin.CheckInViewModel
import com.happiguest.feature.checkin.CheckInReverseScreen
import com.happiguest.feature.dashboard.DashboardScreen
import com.happiguest.feature.dashboard.DashboardViewModel
import com.happiguest.feature.dashboard.StatisticsScreen
import com.happiguest.feature.invitations.InvitationBlockScreen
import com.happiguest.feature.invitations.InvitationCancelScreen
import com.happiguest.feature.invitations.InvitationDetailScreen
import com.happiguest.feature.invitations.InvitationFormScreen
import com.happiguest.feature.invitations.InvitationListScreen
import com.happiguest.feature.invitations.InvitationViewModel
import com.happiguest.feature.profile.ProfileScreen
import com.happiguest.feature.scanner.ManualQrScreen
import com.happiguest.feature.scanner.ManualSearchViewModel
import com.happiguest.feature.scanner.ScanDecisionScreen
import com.happiguest.feature.scanner.ScannerScreen
import com.happiguest.feature.scanner.ScannerViewModel
import com.happiguest.feature.settings.SettingsScreen
import com.happiguest.feature.settings.SettingsViewModel
import com.happiguest.feature.users.UserManagementScreen
import com.happiguest.feature.users.UserManagementViewModel
import com.happiguest.feature.tables.TableDeleteScreen
import com.happiguest.feature.tables.TableDetailScreen
import com.happiguest.feature.tables.TableFormScreen
import com.happiguest.feature.tables.TableListScreen
import com.happiguest.feature.tables.TableViewModel

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val app = context.applicationContext as HappiGuestApplication
    val container = app.container
    val factory = AppViewModelFactory(container)
    val authViewModel: AuthViewModel = viewModel(factory = factory)
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()

    if (authState.sessionState is com.happiguest.feature.auth.SessionState.Loading) {
        LoadingState(modifier = Modifier.fillMaxSize(), message = "Restauration de la session...")
        return
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val immersiveBrandSurface = currentRoute == Screen.Login.route || currentRoute == Screen.Scanner.route
    SideEffect {
        val activity = context as? ComponentActivity
        activity?.window?.let { window ->
            val systemBarColor = if (immersiveBrandSurface) com.happiguest.core.designsystem.theme.HappiGuestInk else IvoryBackground
            window.statusBarColor = systemBarColor.toArgb()
            WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = !immersiveBrandSurface
        }
    }

    val dashboardViewModel: DashboardViewModel = viewModel(factory = factory)
    val scannerViewModel: ScannerViewModel = viewModel(factory = factory)
    val manualSearchViewModel: ManualSearchViewModel = viewModel(factory = factory)
    val invitationViewModel: InvitationViewModel = viewModel(factory = factory)
    val tableViewModel: TableViewModel = viewModel(factory = factory)
    val checkInViewModel: CheckInViewModel = viewModel(factory = factory)
    val auditViewModel: AuditViewModel = viewModel(factory = factory)
    val settingsViewModel: SettingsViewModel = viewModel(factory = factory)
    val userManagementViewModel: UserManagementViewModel = viewModel(factory = factory)

    val scannerState by scannerViewModel.uiState.collectAsStateWithLifecycle()
    val currentUser = authState.currentUser
    val userRole = currentUser?.role
    val memberships by container.eventContextRepository.observeMemberships().collectAsStateWithLifecycle(initialValue = emptyList())
    val selectedEventId by container.eventContextRepository.observeSelectedEventId().collectAsStateWithLifecycle(initialValue = null)
    val activeEvent = memberships.firstOrNull {
        it.eventId == selectedEventId &&
            it.status == MembershipStatus.ACTIVE &&
            it.eventStatus == com.happiguest.domain.model.EventStatus.ACTIVE &&
            it.operational
    }

    val mustChangePassword = currentUser?.mustChangePassword == true
    val routeAllowed = isRouteAllowed(currentRoute, userRole, mustChangePassword)

    LaunchedEffect(currentUser) {
        scannerViewModel.onSessionChanged(currentUser)
    }

    LaunchedEffect(currentRoute, currentUser) {
        if (!routeAllowed) {
            navController.navigate(
                when {
                    currentUser == null -> Screen.Login.route
                    mustChangePassword -> Screen.ChangePassword.route
                    else -> Screen.Dashboard.route
                },
            ) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    // Determine if bottom bar should be visible
    val isBottomBarVisible = currentRoute in listOf(
        Screen.Dashboard.route,
        Screen.Scanner.route,
        Screen.Invitations.route,
        Screen.Tables.route,
        Screen.Audit.route
    )

    Scaffold(
        bottomBar = {
            if (isBottomBarVisible) {
                AppBottomNavigationBar(
                    currentRoute = currentRoute,
                    currentUserRole = userRole,
                    onNavigateToRoute = { route ->
                        if (currentRoute != route) {
                            navController.navigate(route) {
                                popUpTo(Screen.Dashboard.route) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        },
        containerColor = IvoryBackground,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        modifier = modifier
            .background(if (immersiveBrandSurface) com.happiguest.core.designsystem.theme.HappiGuestInk else IvoryBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
        ) { innerPadding ->
        val needsEventContext = currentUser != null && currentRoute.isOperationalRoute()
        if (needsEventContext && activeEvent == null) {
            NoActiveEventState(
                onOpenSettings = { navController.navigate(Screen.Settings.route) },
                modifier = Modifier.padding(innerPadding),
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                NavHost(
                    navController = navController,
                    startDestination = if (authState.sessionState is com.happiguest.feature.auth.SessionState.Authenticated) {
                        Screen.Dashboard.route
                    } else {
                        Screen.Login.route
                    },
                    modifier = Modifier.weight(1f),
                ) {
            // AUTH / LOGIN
            composable(Screen.Login.route) {
                LoginScreen(
                    viewModel = authViewModel,
                    onLoginSuccess = {
                        navController.navigate(
                            if (authViewModel.uiState.value.currentUser?.mustChangePassword == true) {
                                Screen.ChangePassword.route
                            } else {
                                Screen.Dashboard.route
                            },
                        ) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                )
            }

            // FORCED PASSWORD CHANGE
            composable(Screen.ChangePassword.route) {
                ChangePasswordScreen(
                    authViewModel = authViewModel,
                    onChanged = { navController.navigate(Screen.Dashboard.route) { popUpTo(Screen.ChangePassword.route) { inclusive = true } } },
                    mandatory = mustChangePassword,
                    onLogout = {
                        authViewModel.logout {
                            navController.navigate(Screen.Login.route) { popUpTo(0) { inclusive = true } }
                        }
                    },
                )
            }

            // PROFILE
            composable(Screen.Profile.route) {
                ProfileScreen(
                    authViewModel = authViewModel,
                    onLogout = {
                        authViewModel.logout {
                            navController.navigate(Screen.Login.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    },
                    onBackClick = { navController.popBackStack() },
                    onManageUsers = if (userRole == UserRole.ADMIN) {
                        { navController.navigate(Screen.UserManagement.route) }
                    } else {
                        null
                    },
                    onChangePassword = { navController.navigate(Screen.ChangePassword.route) },
                )
            }

            // ADMIN USER MANAGEMENT
            composable(Screen.UserManagement.route) {
                ProtectedRoute(allowed = userRole == UserRole.ADMIN, onBackClick = { navController.popBackStack() }) {
                    UserManagementScreen(
                        viewModel = userManagementViewModel,
                        onBackClick = { navController.popBackStack() },
                    )
                }
            }

            // SETTINGS
            composable(Screen.Settings.route) {
                    SettingsScreen(
                        viewModel = settingsViewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }

            // DASHBOARD ROOT
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    viewModel = dashboardViewModel,
                    activeEventName = activeEvent?.eventName,
                    onNavigateToScanner = {
                        scannerViewModel.resetForNextScan()
                        navController.navigate(Screen.Scanner.route)
                    },
                    onNavigateToInvitations = { navController.navigate(Screen.Invitations.route) },
                    onNavigateToTables = {
                        if (userRole?.canManageTables == true) {
                            navController.navigate(Screen.Tables.route)
                        }
                    },
                    onNavigateToStatistics = { navController.navigate(Screen.Statistics.route) },
                    onNavigateToAudit = {
                        if (userRole?.canViewAudit == true) {
                            navController.navigate(Screen.Audit.route)
                        }
                    },
                    onNavigateToCheckIns = { navController.navigate(Screen.CheckInList.route) },
                    onCheckInClick = { id -> navController.navigate(Screen.CheckInDetail.createRoute(id)) },
                    onNavigateToProfile = { navController.navigate(Screen.Profile.route) },
                    onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
                )
            }

            // SCANNER SCREEN
            composable(Screen.Scanner.route) {
                ScannerScreen(
                    viewModel = scannerViewModel,
                    canAccessPreparation = userRole?.canAccessPreparation == true,
                    onNavigateToDecision = { qr ->
                        scannerViewModel.setPendingQr(qr)
                        navController.navigate(Screen.ScanDecision.route)
                    },
                    onNavigateToCreateInvitation = { qr ->
                        if (userRole?.canManageInvitations == true) {
                            scannerViewModel.setPendingQr(qr)
                            navController.navigate(Screen.InvitationForm.createRoute())
                        }
                    },
                    onNavigateToEditInvitation = { id ->
                        if (userRole?.canManageInvitations == true) {
                            navController.navigate(Screen.InvitationForm.createRoute(invitationId = id))
                        }
                    },
                    onNavigateToManualInput = {
                        navController.navigate(Screen.ManualQr.route)
                    }
                )
            }

            // MANUAL QR ENTRY
            composable(Screen.ManualQr.route) {
                ManualQrScreen(
                    viewModel = manualSearchViewModel,
                    onQrSubmitted = { qr ->
                        scannerViewModel.loadInvitationForDecision(qr)
                        navController.navigate(Screen.ScanDecision.route)
                    },
                    onInvitationSelected = { invitation ->
                        scannerViewModel.loadInvitationForDecision(invitation)
                        navController.navigate(Screen.ScanDecision.route)
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            // SCAN DECISION
            composable(
                route = Screen.ScanDecision.route
            ) { backStackEntry ->
                val qrValue = scannerState.lastScannedCode.orEmpty()

                ScanDecisionScreen(
                    qrValue = qrValue,
                    viewModel = scannerViewModel,
                    currentUser = currentUser,
                    onNextScan = {
                        scannerViewModel.resetForNextScan()
                        navController.popBackStack(Screen.Scanner.route, false)
                    },
                    onCreateInvitation = { qr ->
                        if (userRole?.canManageInvitations == true) {
                            scannerViewModel.setPendingQr(qr)
                            navController.navigate(Screen.InvitationForm.createRoute())
                        }
                    },
                    onManualSearch = {
                        navController.navigate(Screen.ManualQr.route)
                    },
                    onBackClick = {
                        scannerViewModel.resetForNextScan()
                        navController.popBackStack()
                    }
                )
            }

            // INVITATIONS ROOT
            composable(Screen.Invitations.route) {
                ProtectedRoute(allowed = routeAllowed, onBackClick = { navController.popBackStack() }) {
                    InvitationListScreen(
                        viewModel = invitationViewModel,
                        onInvitationClick = { id -> navController.navigate(Screen.InvitationDetail.createRoute(id)) },
                        onCreateInvitationClick = {
                            if (userRole?.canManageInvitations == true) navController.navigate(Screen.InvitationForm.createRoute(null))
                        }
                    )
                }
            }

            // INVITATION DETAIL
            composable(
                route = Screen.InvitationDetail.route,
                arguments = listOf(navArgument("invitationId") { type = NavType.StringType })
            ) { backStackEntry ->
                val invitationId = backStackEntry.arguments?.getString("invitationId") ?: ""
                ProtectedRoute(allowed = routeAllowed, onBackClick = { navController.popBackStack() }) {
                    InvitationDetailScreen(
                        invitationId = invitationId,
                        viewModel = invitationViewModel,
                        currentUser = currentUser,
                        onEditClick = { id -> if (userRole?.canManageInvitations == true) navController.navigate(Screen.InvitationForm.createRoute(id)) },
                        onManualCheckInClick = { qr ->
                            scannerViewModel.loadInvitationForDecision(qr)
                            navController.navigate(Screen.ScanDecision.route)
                        },
                        onBlockClick = { id -> if (userRole?.canBlockInvitation == true) navController.navigate(Screen.InvitationBlock.createRoute(id)) },
                        onCancelClick = { id -> if (userRole?.canCancelInvitation == true) navController.navigate(Screen.InvitationCancel.createRoute(id)) },
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }

            // INVITATION FORM (Create / Edit)
            composable(
                route = Screen.InvitationForm.route,
                arguments = listOf(
                    navArgument("invitationId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val invitationId = backStackEntry.arguments?.getString("invitationId")
                val initialQrValue = if (invitationId.isNullOrBlank()) scannerState.lastScannedCode else null

                ProtectedRoute(allowed = routeAllowed, onBackClick = { navController.popBackStack() }) {
                    InvitationFormScreen(
                        invitationId = invitationId,
                        initialQrValue = initialQrValue,
                        viewModel = invitationViewModel,
                        onSaved = { navController.popBackStack() },
                        onSaveAndScanNext = {
                            scannerViewModel.resetForNextScan()
                            navController.popBackStack(Screen.Scanner.route, false)
                        },
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }

            // INVITATION BLOCK
            composable(
                route = Screen.InvitationBlock.route,
                arguments = listOf(navArgument("invitationId") { type = NavType.StringType })
            ) { backStackEntry ->
                val invitationId = backStackEntry.arguments?.getString("invitationId") ?: ""
                ProtectedRoute(allowed = routeAllowed, onBackClick = { navController.popBackStack() }) {
                    InvitationBlockScreen(
                        invitationId = invitationId,
                        viewModel = invitationViewModel,
                        onCompleted = { navController.popBackStack() },
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }

            // INVITATION CANCEL
            composable(
                route = Screen.InvitationCancel.route,
                arguments = listOf(navArgument("invitationId") { type = NavType.StringType })
            ) { backStackEntry ->
                val invitationId = backStackEntry.arguments?.getString("invitationId") ?: ""
                ProtectedRoute(allowed = routeAllowed, onBackClick = { navController.popBackStack() }) {
                    InvitationCancelScreen(
                        invitationId = invitationId,
                        viewModel = invitationViewModel,
                        onCompleted = { navController.popBackStack(Screen.Invitations.route, false) },
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }

            // TABLES ROOT
            composable(Screen.Tables.route) {
                ProtectedRoute(allowed = routeAllowed, onBackClick = { navController.popBackStack() }) {
                    TableListScreen(
                        viewModel = tableViewModel,
                        onTableClick = { id -> navController.navigate(Screen.TableDetail.createRoute(id)) },
                        onCreateTableClick = {
                            if (userRole?.canManageTables == true) navController.navigate(Screen.TableForm.createRoute(null))
                        }
                    )
                }
            }

            // TABLE DETAIL
            composable(
                route = Screen.TableDetail.route,
                arguments = listOf(navArgument("tableId") { type = NavType.StringType })
            ) { backStackEntry ->
                val tableId = backStackEntry.arguments?.getString("tableId") ?: ""
                ProtectedRoute(allowed = routeAllowed, onBackClick = { navController.popBackStack() }) {
                    TableDetailScreen(
                        tableId = tableId,
                        viewModel = tableViewModel,
                        onEditClick = { id -> if (userRole?.canManageTables == true) navController.navigate(Screen.TableForm.createRoute(id)) },
                        onDeleteClick = { id -> if (userRole?.canManageTables == true) navController.navigate(Screen.TableDelete.createRoute(id)) },
                        onInvitationClick = { id -> navController.navigate(Screen.InvitationDetail.createRoute(id)) },
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }

            // TABLE FORM (Create / Edit)
            composable(
                route = Screen.TableForm.route,
                arguments = listOf(
                    navArgument("tableId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val tableId = backStackEntry.arguments?.getString("tableId")
                ProtectedRoute(allowed = routeAllowed, onBackClick = { navController.popBackStack() }) {
                    TableFormScreen(
                        tableId = tableId,
                        viewModel = tableViewModel,
                        onSaved = { navController.popBackStack() },
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }

            // TABLE DELETE
            composable(
                route = Screen.TableDelete.route,
                arguments = listOf(navArgument("tableId") { type = NavType.StringType })
            ) { backStackEntry ->
                val tableId = backStackEntry.arguments?.getString("tableId") ?: ""
                ProtectedRoute(allowed = routeAllowed, onBackClick = { navController.popBackStack() }) {
                    TableDeleteScreen(
                        tableId = tableId,
                        viewModel = tableViewModel,
                        onDeleted = { navController.popBackStack(Screen.Tables.route, false) },
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }

            // AUDIT & LOGS ROOT
            composable(Screen.Audit.route) {
                ProtectedRoute(allowed = routeAllowed, onBackClick = { navController.popBackStack() }) {
                    AuditLogScreen(viewModel = auditViewModel)
                }
            }

            // CHECK-IN LIST
            composable(Screen.CheckInList.route) {
                ProtectedRoute(allowed = routeAllowed, onBackClick = { navController.popBackStack() }) {
                    CheckInListScreen(
                        viewModel = checkInViewModel,
                        onCheckInClick = { id -> navController.navigate(Screen.CheckInDetail.createRoute(id)) },
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }

            // CHECK-IN DETAIL
            composable(
                route = Screen.CheckInDetail.route,
                arguments = listOf(navArgument("checkInId") { type = NavType.StringType })
            ) { backStackEntry ->
                val checkInId = backStackEntry.arguments?.getString("checkInId") ?: ""
                ProtectedRoute(allowed = routeAllowed, onBackClick = { navController.popBackStack() }) {
                    CheckInDetailScreen(
                        checkInId = checkInId,
                        viewModel = checkInViewModel,
                        onViewInvitationClick = { id -> navController.navigate(Screen.InvitationDetail.createRoute(id)) },
                        onReverseClick = if (userRole?.canReverseCheckIn == true) {
                            { id -> navController.navigate(Screen.CheckInReverse.createRoute(id)) }
                        } else null,
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }

            // STATISTICS
            composable(
                route = Screen.CheckInReverse.route,
                arguments = listOf(navArgument("checkInId") { type = NavType.StringType })
            ) { backStackEntry ->
                val checkInId = backStackEntry.arguments?.getString("checkInId") ?: ""
                ProtectedRoute(allowed = routeAllowed, onBackClick = { navController.popBackStack() }) {
                    CheckInReverseScreen(
                        checkInId = checkInId,
                        viewModel = checkInViewModel,
                        currentUser = currentUser,
                        onCompleted = {
                            // Reverse is opened from CheckInDetail. Returning by stack depth
                            // works for both Dashboard and Check-in history entry points.
                            dashboardViewModel.retry()
                            navController.popBackStack()
                            navController.popBackStack()
                        },
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }

            // STATISTICS
            composable(Screen.Statistics.route) {
                ProtectedRoute(allowed = routeAllowed, onBackClick = { navController.popBackStack() }) {
                    StatisticsScreen(viewModel = dashboardViewModel, onBackClick = { navController.popBackStack() })
                }
            }
                }
            }
        }
    }
}

private fun String?.isOperationalRoute(): Boolean {
    val route = this ?: return false
    return route == Screen.Dashboard.route ||
        route == Screen.Scanner.route ||
        route.startsWith("scanner/") ||
        route == Screen.Invitations.route ||
        route.startsWith("invitation/") ||
        route == Screen.Tables.route ||
        route.startsWith("table/") ||
        route == Screen.Audit.route ||
        route == Screen.CheckInList.route ||
        route.startsWith("checkin/") ||
        route == Screen.Statistics.route
}
