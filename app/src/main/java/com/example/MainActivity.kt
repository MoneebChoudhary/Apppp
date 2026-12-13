package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.ui.components.BwpTopBar
import com.example.ui.components.DemoBoundaryDialog
import com.example.ui.components.QuickRoleSwitcherSheet
import com.example.ui.navigation.BwpRoute
import com.example.ui.screens.AccountProfileScreen
import com.example.ui.screens.AlertsHubScreen
import com.example.ui.screens.AqiDashboardScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BahawalpurMapScreen
import com.example.ui.screens.CivicListScreen
import com.example.ui.screens.ComplaintDetailScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OperationsConsoleScreen
import com.example.ui.screens.ReportTheftScreen
import com.example.ui.screens.SubmitComplaintScreen
import com.example.ui.screens.TheftDetailScreen
import com.example.ui.screens.TransparencyStatsScreen
import com.example.ui.theme.BwpSaafSheharTheme
import com.example.viewmodel.BwpViewModel
import com.example.viewmodel.BwpViewModelFactory

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = (application as BwpApplication).container
        setContent {
            val windowSizeClass = calculateWindowSizeClass(this)
            val useNavRail = windowSizeClass.widthSizeClass != WindowWidthSizeClass.Compact
            val vm: BwpViewModel = viewModel(factory = BwpViewModelFactory(appContainer))

            BwpSaafSheharTheme {
                BwpSaafSheharApp(
                    viewModel = vm,
                    useNavRail = useNavRail
                )
            }
        }
    }
}

private data class TopNavItem(
    val route: BwpRoute,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

@Composable
fun BwpSaafSheharApp(
    viewModel: BwpViewModel,
    useNavRail: Boolean
) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val demoUsers by viewModel.allDemoUsers.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val complaints by viewModel.complaints.collectAsStateWithLifecycle()
    val theftReports by viewModel.theftReports.collectAsStateWithLifecycle()
    val publicAlerts by viewModel.publicAlerts.collectAsStateWithLifecycle()
    val sightings by viewModel.sightings.collectAsStateWithLifecycle()
    val notifications by viewModel.visibleNotifications.collectAsStateWithLifecycle()
    val unreadCount by viewModel.unreadNotificationCount.collectAsStateWithLifecycle()
    val auditLogs by viewModel.auditLogs.collectAsStateWithLifecycle()
    val metrics by viewModel.dashboardMetrics.collectAsStateWithLifecycle()
    val aqiState by viewModel.aqiState.collectAsStateWithLifecycle()
    val jurisdictionResult by viewModel.jurisdictionResult.collectAsStateWithLifecycle()
    val resolvingStation by viewModel.resolvingStation.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var showRoleSwitcher by remember { mutableStateOf(false) }
    var showBoundaryDialog by remember { mutableStateOf(false) }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val user = currentUser
    if (user == null) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { _ ->
            AuthScreen(
                demoUsers = demoUsers,
                authError = authError,
                onLogin = viewModel::loginWithCredentials,
                onRegisterCitizen = viewModel::registerCitizen,
                onQuickLogin = viewModel::quickLoginUser,
                onClearError = viewModel::clearAuthError
            )
        }
        return
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val isOfficial = user.role.isMunicipalStaff || user.role.isPoliceStaff || user.role.isSuperAdmin

    val navItems = remember(isOfficial) {
        listOf(
            TopNavItem(BwpRoute.Home, "Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
            TopNavItem(BwpRoute.Map(), "Map", Icons.Filled.Map, Icons.Outlined.Map, "nav_map"),
            TopNavItem(BwpRoute.CivicList, "Civic", Icons.Filled.Assignment, Icons.Outlined.Assignment, "nav_civic"),
            TopNavItem(BwpRoute.AlertsHub, "Safety", Icons.Filled.Security, Icons.Outlined.Security, "nav_safety"),
            if (isOfficial) {
                TopNavItem(BwpRoute.OperationsConsole, "Console", Icons.Filled.AdminPanelSettings, Icons.Outlined.AdminPanelSettings, "nav_console")
            } else {
                TopNavItem(BwpRoute.AccountProfile, "Profile", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
            }
        )
    }

    val topLevelRoutes = remember(navItems) {
        setOf(
            BwpRoute.Home::class,
            BwpRoute.Map::class,
            BwpRoute.CivicList::class,
            BwpRoute.AlertsHub::class,
            BwpRoute.OperationsConsole::class,
            BwpRoute.AccountProfile::class
        )
    }
    val isTopLevel = topLevelRoutes.any { cls -> currentDestination?.hasRoute(cls) == true }

    val (topTitle, topSubtitle) = when {
        currentDestination?.hasRoute(BwpRoute.Home::class) == true -> "BWP Saaf Shehar" to "Bahawalpur Civic & Safety"
        currentDestination?.hasRoute(BwpRoute.Map::class) == true -> "Bahawalpur Map" to "OpenStreetMap • Approx. Coverage"
        currentDestination?.hasRoute(BwpRoute.CivicList::class) == true -> "Civic Complaints" to "Municipal Services"
        currentDestination?.hasRoute(BwpRoute.SubmitComplaint::class) == true -> "Submit Complaint" to "14 Municipal Categories"
        currentDestination?.hasRoute(BwpRoute.ComplaintDetail::class) == true -> "Complaint Tracking" to "9-Stage Accountability"
        currentDestination?.hasRoute(BwpRoute.AlertsHub::class) == true -> "Public Safety Alerts" to "Stolen Property & Sightings"
        currentDestination?.hasRoute(BwpRoute.ReportTheft::class) == true -> "Report Stolen Property" to "Protected Victim Filing"
        currentDestination?.hasRoute(BwpRoute.TheftDetail::class) == true -> "Stolen Property Case" to "8-Stage Police Timeline"
        currentDestination?.hasRoute(BwpRoute.AqiDashboard::class) == true -> "Bahawalpur Air Quality" to "Open-Meteo + Fallback"
        currentDestination?.hasRoute(BwpRoute.TransparencyStats::class) == true -> "Public Transparency" to "Demonstration Statistics"
        currentDestination?.hasRoute(BwpRoute.OperationsConsole::class) == true -> "Operations Console" to user.role.displayName
        currentDestination?.hasRoute(BwpRoute.Notifications::class) == true -> "Notification Center" to "In-App Alerts & Updates"
        currentDestination?.hasRoute(BwpRoute.AccountProfile::class) == true -> "Account & Role" to user.role.displayName
        else -> "BWP Saaf Shehar" to "Bahawalpur"
    }

    Scaffold(
        topBar = {
            BwpTopBar(
                title = topTitle,
                subtitle = topSubtitle,
                currentUser = user,
                unreadCount = unreadCount,
                canNavigateBack = !isTopLevel,
                onBack = { navController.popBackStack() },
                onOpenRoleSwitcher = { showRoleSwitcher = true },
                onOpenNotifications = { navController.navigate(BwpRoute.Notifications) { launchSingleTop = true } },
                onOpenBoundaryInfo = { showBoundaryDialog = true }
            )
        },
        bottomBar = {
            if (!useNavRail) {
                NavigationBar(windowInsets = WindowInsets.navigationBars) {
                    navItems.forEach { item ->
                        val selected = currentDestination?.hasRoute(item.route::class) == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(BwpRoute.Home) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label
                                )
                            },
                            label = { Text(item.label) },
                            modifier = Modifier.testTag(item.tag)
                        )
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (useNavRail) {
                NavigationRail {
                    navItems.forEach { item ->
                        val selected = currentDestination?.hasRoute(item.route::class) == true
                        NavigationRailItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(BwpRoute.Home) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label
                                )
                            },
                            label = { Text(item.label) },
                            modifier = Modifier.testTag(item.tag)
                        )
                    }
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                NavHost(
                    navController = navController,
                    startDestination = BwpRoute.Home
                ) {
                    composable<BwpRoute.Home> {
                        HomeDashboardScreen(
                            currentUser = user,
                            metrics = metrics,
                            recentComplaints = complaints,
                            recentAlerts = publicAlerts,
                            recentNotifications = notifications,
                            aqiState = aqiState,
                            onOpenSubmitComplaint = { navController.navigate(BwpRoute.SubmitComplaint) },
                            onOpenCivicList = { navController.navigate(BwpRoute.CivicList) },
                            onOpenReportTheft = { navController.navigate(BwpRoute.ReportTheft) },
                            onOpenAlertsHub = { navController.navigate(BwpRoute.AlertsHub) },
                            onOpenMap = { mode -> navController.navigate(BwpRoute.Map(mode)) },
                            onOpenAqi = { navController.navigate(BwpRoute.AqiDashboard) },
                            onOpenStats = { navController.navigate(BwpRoute.TransparencyStats) },
                            onOpenOperationsConsole = { navController.navigate(BwpRoute.OperationsConsole) },
                            onOpenComplaintDetail = { id -> navController.navigate(BwpRoute.ComplaintDetail(id)) },
                            onOpenTheftDetail = { id -> navController.navigate(BwpRoute.TheftDetail(id)) },
                            onOpenNotifications = { navController.navigate(BwpRoute.Notifications) }
                        )
                    }

                    composable<BwpRoute.Map> { entry ->
                        val route = entry.toRoute<BwpRoute.Map>()
                        BahawalpurMapScreen(
                            initialMode = route.initialMode,
                            complaints = complaints,
                            alerts = publicAlerts,
                            onOpenComplaintDetail = { id -> navController.navigate(BwpRoute.ComplaintDetail(id)) },
                            onOpenTheftDetail = { id -> navController.navigate(BwpRoute.TheftDetail(id)) }
                        )
                    }

                    composable<BwpRoute.CivicList> {
                        CivicListScreen(
                            currentUser = user,
                            complaints = complaints,
                            onOpenDetail = { id -> navController.navigate(BwpRoute.ComplaintDetail(id)) },
                            onOpenSubmit = { navController.navigate(BwpRoute.SubmitComplaint) }
                        )
                    }

                    composable<BwpRoute.SubmitComplaint> {
                        SubmitComplaintScreen(
                            onSubmit = { title, cat, desc, area, lat, lon, photo ->
                                viewModel.submitComplaint(title, cat, desc, area, lat, lon, photo) { trackingId ->
                                    navController.navigate(BwpRoute.ComplaintDetail(trackingId)) {
                                        popUpTo(BwpRoute.SubmitComplaint) { inclusive = true }
                                    }
                                }
                            }
                        )
                    }

                    composable<BwpRoute.ComplaintDetail> { entry ->
                        val route = entry.toRoute<BwpRoute.ComplaintDetail>()
                        val cmp by viewModel.observeComplaint(route.trackingId).collectAsStateWithLifecycle(initialValue = null)
                        val timeline by viewModel.observeComplaintTimeline(route.trackingId).collectAsStateWithLifecycle(initialValue = emptyList())
                        ComplaintDetailScreen(complaint = cmp, timeline = timeline)
                    }

                    composable<BwpRoute.AlertsHub> {
                        AlertsHubScreen(
                            alerts = publicAlerts,
                            onOpenReportTheft = { navController.navigate(BwpRoute.ReportTheft) },
                            onOpenTheftDetail = { id -> navController.navigate(BwpRoute.TheftDetail(id)) },
                            onSubmitSighting = viewModel::submitSighting
                        )
                    }

                    composable<BwpRoute.ReportTheft> {
                        ReportTheftScreen(
                            currentUser = user,
                            jurisdictionResult = jurisdictionResult,
                            resolvingStation = resolvingStation,
                            onResolvePoliceStation = viewModel::resolvePoliceStationForPin,
                            onSubmitTheft = { borrowed, cat, title, dt, area, landmark, lat, lon, desc, photo, ev, witness, station, fir, alt, brand, model, color, i1, i2, sim, serial, marks, vType, vMake, reg, year, ch, eng ->
                                viewModel.submitTheftReport(
                                    borrowed, cat, title, dt, area, landmark, lat, lon, desc, photo, ev, witness,
                                    station, fir, alt, brand, model, color, i1, i2, sim, serial, marks, vType,
                                    vMake, reg, year, ch, eng
                                ) { caseId ->
                                    navController.navigate(BwpRoute.TheftDetail(caseId)) {
                                        popUpTo(BwpRoute.ReportTheft) { inclusive = true }
                                    }
                                }
                            }
                        )
                    }

                    composable<BwpRoute.TheftDetail> { entry ->
                        val route = entry.toRoute<BwpRoute.TheftDetail>()
                        val report by viewModel.observeTheftReport(route.caseId).collectAsStateWithLifecycle(initialValue = null)
                        val timeline by viewModel.observeTheftTimeline(route.caseId).collectAsStateWithLifecycle(initialValue = emptyList())
                        val caseSightings by viewModel.observeSightingsForCase(route.caseId).collectAsStateWithLifecycle(initialValue = emptyList())
                        TheftDetailScreen(
                            currentUser = user,
                            report = report,
                            timeline = timeline,
                            sightings = caseSightings,
                            onSubmitSighting = viewModel::submitSighting
                        )
                    }

                    composable<BwpRoute.AqiDashboard> {
                        AqiDashboardScreen(
                            aqiState = aqiState,
                            onRefresh = viewModel::refreshAqi
                        )
                    }

                    composable<BwpRoute.TransparencyStats> {
                        TransparencyStatsScreen(
                            theftReports = theftReports,
                            complaints = complaints,
                            publicAlerts = publicAlerts
                        )
                    }

                    composable<BwpRoute.OperationsConsole> {
                        OperationsConsoleScreen(
                            currentUser = user,
                            allUsers = demoUsers,
                            complaints = complaints,
                            theftReports = theftReports,
                            sightings = sightings,
                            auditLogs = auditLogs,
                            onUpdateComplaint = viewModel::updateComplaintStatus,
                            onUpdateTheft = viewModel::updateTheftByPolice,
                            onReviewSighting = viewModel::reviewSighting,
                            onOpenComplaintDetail = { id -> navController.navigate(BwpRoute.ComplaintDetail(id)) },
                            onOpenTheftDetail = { id -> navController.navigate(BwpRoute.TheftDetail(id)) },
                            onOpenRoleSwitcher = { showRoleSwitcher = true }
                        )
                    }

                    composable<BwpRoute.Notifications> {
                        NotificationsScreen(
                            notifications = notifications,
                            onMarkRead = viewModel::markNotificationRead,
                            onMarkAllRead = viewModel::markAllNotificationsRead,
                            onOpenComplaint = { id -> navController.navigate(BwpRoute.ComplaintDetail(id)) },
                            onOpenTheft = { id -> navController.navigate(BwpRoute.TheftDetail(id)) }
                        )
                    }

                    composable<BwpRoute.AccountProfile> {
                        AccountProfileScreen(
                            currentUser = user,
                            onOpenRoleSwitcher = { showRoleSwitcher = true },
                            onOpenStats = { navController.navigate(BwpRoute.TransparencyStats) },
                            onOpenAqi = { navController.navigate(BwpRoute.AqiDashboard) },
                            onLogout = viewModel::logout
                        )
                    }
                }
            }
        }
    }

    if (showRoleSwitcher) {
        QuickRoleSwitcherSheet(
            currentUser = user,
            demoUsers = demoUsers,
            onSelectUser = { selected -> viewModel.quickLoginUser(selected) },
            onOpenProfile = { navController.navigate(BwpRoute.AccountProfile) { launchSingleTop = true } },
            onLogout = viewModel::logout,
            onDismiss = { showRoleSwitcher = false }
        )
    }

    if (showBoundaryDialog) {
        DemoBoundaryDialog(onDismiss = { showBoundaryDialog = false })
    }
}
