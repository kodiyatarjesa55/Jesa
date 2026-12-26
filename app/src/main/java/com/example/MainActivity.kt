package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.AppLanguage
import com.example.data.model.UserRole
import com.example.ui.components.GlassCard
import com.example.ui.components.GymLogoBadge
import com.example.ui.components.LuxuryBackdrop
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.navigation.AppRoutes
import com.example.ui.navigation.destinationsForRole
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.JesaViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: JesaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val strings = remember(state.language) { stringsFor(state.language) }
            val activeGym = remember(state.gyms, state.activeTenantId, state.currentSession) {
                viewModel.currentGym()
            }
            var showWelcome by rememberSaveable { mutableStateOf(true) }
            var showVerifiedLogin by rememberSaveable { mutableStateOf(false) }

            val view = LocalView.current
            if (!view.isInEditMode) {
                SideEffect {
                    val controller = WindowCompat.getInsetsController(window, view)
                    controller.isAppearanceLightStatusBars = false
                    controller.isAppearanceLightNavigationBars = false
                }
            }

            CompositionLocalProvider(LocalAppStrings provides strings) {
                JesaGymTheme(
                    darkTheme = state.darkTheme,
                    brandPrimary = Color(activeGym.brandPrimaryHex),
                    brandSecondary = Color(activeGym.brandSecondaryHex)
                ) {
                    val session = state.currentSession
                    LaunchedEffect(session) {
                        if (session != null) {
                            showVerifiedLogin = false
                        }
                    }
                    when {
                        session == null && showWelcome -> {
                            WelcomeScreen(
                                selectedLanguage = state.language,
                                onSelectLanguage = viewModel::setLanguage,
                                onGetStarted = { showWelcome = false }
                            )
                        }
                        session == null && showVerifiedLogin -> {
                            SuperAdminLoginScreen(
                                authVerifyState = state.authVerifyState,
                                isBackendConfigured = viewModel.isAuthBackendConfigured,
                                ambientGlowEnabled = state.darkTheme,
                                onBack = {
                                    viewModel.clearAuthVerifyState()
                                    showVerifiedLogin = false
                                },
                                onVerifyIdentity = viewModel::verifyAccountIdentity,
                                onEnterAuthorizedDashboard = {
                                    if (viewModel.enterVerifiedSuperAdminWorkspace()) {
                                        showVerifiedLogin = false
                                    }
                                }
                            )
                        }
                        session == null -> {
                            LoginScreen(
                                gyms = state.gyms,
                                selectedLanguage = state.language,
                                onSelectLanguage = viewModel::setLanguage,
                                darkTheme = state.darkTheme,
                                onToggleDarkTheme = viewModel::toggleDarkTheme,
                                isBackendConfigured = viewModel.isAuthBackendConfigured,
                                onBackToWelcome = { showWelcome = true },
                                onEnterGymOwner = { gymId ->
                                    showVerifiedLogin = false
                                    viewModel.loginAsGymOwner(gymId)
                                },
                                onEnterGymMember = { gymId ->
                                    showVerifiedLogin = false
                                    viewModel.loginAsGymMember(gymId)
                                },
                                onOpenVerifiedLogin = {
                                    viewModel.clearAuthVerifyState()
                                    showVerifiedLogin = true
                                }
                            )
                        }
                        else -> {
                            JesaWorkspaceScaffold(
                                viewModel = viewModel,
                                state = state,
                                session = session,
                                activeGym = activeGym
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JesaWorkspaceScaffold(
    viewModel: JesaViewModel,
    state: com.example.ui.viewmodel.JesaUiState,
    session: com.example.data.model.SessionUser,
    activeGym: com.example.data.model.GymTenant
) {
    val strings = LocalAppStrings.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val isVerifiedSuperAdmin = remember(state.currentSession, state.activeRoleToken) {
        viewModel.isCurrentSessionSuperAdmin(state)
    }
    val isProductionSuperAdmin = remember(state.currentSession, state.activeRoleToken) {
        viewModel.isProductionSuperAdminActive(state)
    }
    val isPreviewMode = viewModel.isPreviewMode
    val effectiveNavRole = if (session.role == UserRole.SUPER_ADMIN && !isVerifiedSuperAdmin) {
        UserRole.GYM_MEMBER
    } else {
        session.role
    }
    val destinations = remember(effectiveNavRole, strings) { destinationsForRole(effectiveNavRole, strings) }
    val startRoute = when {
        effectiveNavRole == UserRole.GYM_MEMBER -> AppRoutes.MEMBER_PROFILE
        isVerifiedSuperAdmin -> AppRoutes.SUPER_ADMIN_DASHBOARD
        else -> AppRoutes.DASHBOARD
    }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: startRoute
    var showLangMenu by remember { mutableStateOf(false) }

    LaunchedEffect(state.snackMessage) {
        state.snackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
            viewModel.clearSnackMessage()
        }
    }

    val navigateTo: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val roleLabel = when {
        effectiveNavRole == UserRole.SUPER_ADMIN && !isProductionSuperAdmin -> "PREVIEW · ${strings.roleSuperAdmin}"
        effectiveNavRole == UserRole.SUPER_ADMIN -> strings.roleSuperAdmin
        effectiveNavRole == UserRole.GYM_OWNER && isPreviewMode -> "PREVIEW · ${strings.roleGymOwner}"
        effectiveNavRole == UserRole.GYM_OWNER -> strings.roleGymOwner
        isPreviewMode -> "PREVIEW · ${strings.roleGymMember}"
        else -> strings.roleGymMember
    }

    val visibleMembers = remember(state) { viewModel.visibleMembers(state) }
    val visiblePlans = remember(state) { viewModel.visiblePlans(state) }
    val visibleAttendance = remember(state) { viewModel.visibleAttendance(state) }
    val visiblePayments = remember(state) { viewModel.visiblePayments(state) }
    val visibleExpenses = remember(state) { viewModel.visibleExpenses(state) }
    val visibleOutbox = remember(state) { viewModel.visibleWhatsAppOutbox(state) }

    val chromeColor = MatteBlack
    val activeAccent = Color(activeGym.brandPrimaryHex)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            containerColor = MatteBlack,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = Navy850,
                        contentColor = PureWhite,
                        actionColor = ElectricBlue400,
                        shape = MaterialTheme.shapes.medium
                    )
                }
            },
            topBar = {
                Surface(
                    color = chromeColor.copy(alpha = 0.94f),
                    border = BorderStroke(0.75.dp, ElectricBlue500.copy(alpha = 0.24f))
                ) {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                            titleContentColor = PureWhite,
                            actionIconContentColor = Slate300
                        ),
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                GymLogoBadge(
                                    initials = activeGym.logoInitials,
                                    primaryColor = activeAccent,
                                    secondaryColor = Color(activeGym.brandSecondaryHex),
                                    size = 36.dp
                                )
                                Column {
                                    Text(
                                        text = if (isVerifiedSuperAdmin) strings.appTitle else activeGym.gymName,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = roleLabel.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = activeAccent
                                    )
                                }
                            }
                        },
                        actions = {
                            Box {
                                IconButton(
                                    onClick = { showLangMenu = true },
                                    modifier = Modifier.testTag("topbar_lang_btn")
                                ) {
                                    Icon(Icons.Rounded.Translate, contentDescription = strings.languageLabel)
                                }
                                DropdownMenu(
                                    expanded = showLangMenu,
                                    onDismissRequest = { showLangMenu = false },
                                    containerColor = Navy900
                                ) {
                                    AppLanguage.entries.forEach { lang ->
                                        DropdownMenuItem(
                                            text = { Text(lang.nativeName, color = CrispInk) },
                                            leadingIcon = {
                                                if (lang == state.language) {
                                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = ElectricBlue400)
                                                }
                                            },
                                            onClick = {
                                                viewModel.setLanguage(lang)
                                                showLangMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                            if (effectiveNavRole != UserRole.GYM_MEMBER) {
                                IconButton(
                                    onClick = { navigateTo(AppRoutes.BRANDING) },
                                    modifier = Modifier.testTag("topbar_branding_btn")
                                ) {
                                    Icon(Icons.Rounded.Palette, contentDescription = strings.navBranding)
                                }
                            }
                            IconButton(
                                onClick = { viewModel.logoutToRolePicker() },
                                modifier = Modifier.testTag("topbar_switch_role_btn")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = strings.switchRole)
                            }
                        }
                    )
                }
            },
            bottomBar = {
                if (!useRail) {
                    Surface(
                        color = chromeColor.copy(alpha = 0.95f),
                        border = BorderStroke(0.75.dp, ElectricBlue500.copy(alpha = 0.24f))
                    ) {
                        NavigationBar(
                            containerColor = Color.Transparent,
                            tonalElevation = 0.dp
                        ) {
                            destinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTo(dest.route) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = PureWhite,
                                        selectedTextColor = ElectricBlue400,
                                        indicatorColor = activeAccent,
                                        unselectedIconColor = Slate400,
                                        unselectedTextColor = Slate400
                                    ),
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = { Text(dest.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    modifier = Modifier.testTag("nav_${dest.route}")
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(containerColor = Navy900.copy(alpha = 0.94f)) {
                        destinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = PureWhite,
                                    selectedTextColor = ElectricBlue400,
                                    indicatorColor = activeAccent,
                                    unselectedIconColor = Slate400,
                                    unselectedTextColor = Slate400
                                ),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) }
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    if (isPreviewMode) {
                        Surface(
                            color = Navy900.copy(alpha = 0.96f),
                            border = BorderStroke(0.5.dp, ElectricBlue500.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Science,
                                    contentDescription = null,
                                    tint = ElectricBlue400,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (effectiveNavRole == UserRole.SUPER_ADMIN) {
                                        "PREVIEW MODE · Local sample data · Prod Super Admin disabled"
                                    } else {
                                        "PREVIEW MODE · Local sample data · Backend not connected"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Slate300,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    NavHost(
                        navController = navController,
                        startDestination = startRoute,
                        modifier = Modifier.weight(1f)
                    ) {
                    composable(AppRoutes.SUPER_ADMIN_DASHBOARD) {
                        if (isVerifiedSuperAdmin) {
                            SuperAdminDashboardScreen(
                                gyms = state.gyms,
                                allMembers = state.members,
                                allPayments = state.payments,
                                subscriptions = state.subscriptions,
                                isPreviewMode = !isProductionSuperAdmin,
                                ambientGlowEnabled = state.darkTheme,
                                onSelectTenantScope = { gymId ->
                                    viewModel.selectActiveTenantForSuperAdmin(gymId)
                                    navigateTo(AppRoutes.DASHBOARD)
                                },
                                onToggleGymActive = viewModel::toggleGymTenantActive,
                                onUpdateSubscription = viewModel::updateGymSubscription,
                                onNavigate = navigateTo
                            )
                        } else {
                            AccessRestrictedScreen()
                        }
                    }
                    composable(AppRoutes.DASHBOARD) {
                        DashboardScreen(
                            session = session,
                            isVerifiedSuperAdmin = isVerifiedSuperAdmin,
                            ambientGlowEnabled = state.darkTheme,
                            activeGym = activeGym,
                            allGyms = state.gyms,
                            members = visibleMembers,
                            allPlatformMembers = if (isVerifiedSuperAdmin) state.members else emptyList(),
                            payments = visiblePayments,
                            expenses = visibleExpenses,
                            attendance = visibleAttendance,
                            onSelectTenant = viewModel::selectActiveTenantForSuperAdmin,
                            onNavigate = navigateTo,
                            onStageWhatsApp = viewModel::stageWhatsAppReminder
                        )
                    }
                    composable(AppRoutes.MEMBERS) {
                        MembersScreen(
                            activeGym = activeGym,
                            members = visibleMembers,
                            plans = visiblePlans,
                            onAddMember = viewModel::addMember,
                            onRenewMember = viewModel::renewMember,
                            onRecordPayment = viewModel::recordPayment,
                            onStageWhatsApp = viewModel::stageWhatsAppReminder
                        )
                    }
                    composable(AppRoutes.GYMS) {
                        if (isVerifiedSuperAdmin) {
                            GymsManagementScreen(
                                gyms = state.gyms,
                                activeTenantId = state.activeTenantId,
                                allMembers = state.members,
                                allPayments = state.payments,
                                isPreviewMode = !isProductionSuperAdmin,
                                onSelectTenantScope = { gymId ->
                                    viewModel.selectActiveTenantForSuperAdmin(gymId)
                                    navigateTo(AppRoutes.DASHBOARD)
                                },
                                onToggleGymActive = viewModel::toggleGymTenantActive,
                                onRegisterGym = viewModel::registerNewGymTenant
                            )
                        } else {
                            AccessRestrictedScreen()
                        }
                    }
                    composable(AppRoutes.QR) {
                        QrAttendanceScreen(
                            session = session,
                            activeGym = activeGym,
                            members = visibleMembers,
                            attendance = visibleAttendance,
                            onCheckInByCode = viewModel::checkInByMemberCode
                        )
                    }
                    composable(AppRoutes.FINANCE) {
                        if (effectiveNavRole != UserRole.GYM_MEMBER) {
                            FinanceScreen(
                                activeGym = activeGym,
                                members = visibleMembers,
                                payments = visiblePayments,
                                expenses = visibleExpenses,
                                whatsappOutbox = visibleOutbox,
                                onRecordPayment = viewModel::recordPayment,
                                onAddExpense = viewModel::addExpense
                            )
                        } else {
                            AccessRestrictedScreen()
                        }
                    }
                    composable(AppRoutes.AI_ADMIN) {
                        AiAdminScreen(
                            language = state.language,
                            messages = state.aiMessages,
                            isThinking = state.isAiThinking,
                            onSendMessage = viewModel::sendAiAdminMessage
                        )
                    }
                    composable(AppRoutes.BRANDING) {
                        if (effectiveNavRole != UserRole.GYM_MEMBER) {
                            BrandingScreen(
                                gym = activeGym,
                                selectedLanguage = state.language,
                                onSelectLanguage = viewModel::setLanguage,
                                darkTheme = state.darkTheme,
                                onToggleDarkTheme = viewModel::toggleDarkTheme,
                                onSaveBranding = viewModel::updateGymBranding,
                                onSwitchRole = viewModel::logoutToRolePicker
                            )
                        } else {
                            AccessRestrictedScreen()
                        }
                    }
                    composable(AppRoutes.MEMBER_PROFILE) {
                        MemberProfileScreen(
                            gym = activeGym,
                            member = visibleMembers.firstOrNull(),
                            selectedLanguage = state.language,
                            onSelectLanguage = viewModel::setLanguage,
                            darkTheme = state.darkTheme,
                            onToggleDarkTheme = viewModel::toggleDarkTheme,
                            onSwitchRole = viewModel::logoutToRolePicker
                        )
                    }
                    composable(AppRoutes.MEMBER_PAYMENTS) {
                        MemberPaymentsScreen(payments = visiblePayments)
                    }
                    }
                }
            }
        }
    }
}

@Composable
private fun AccessRestrictedScreen() {
    LuxuryBackdrop {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            GlassCard(
                contentPadding = PaddingValues(24.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = ElectricBlue400,
                        modifier = Modifier.size(34.dp)
                    )
                    Text("Access Restricted", style = MaterialTheme.typography.titleLarge, color = PureWhite)
                    Text(
                        "You do not have authorization to view this section.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate400
                    )
                }
            }
        }
    }
}
