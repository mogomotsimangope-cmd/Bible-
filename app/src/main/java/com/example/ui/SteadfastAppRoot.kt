package com.example.ui

import android.Manifest
import android.app.Activity
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.FamilyRestroom
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.notifications.NotificationHelper
import com.example.protection.PermissionUtils
import com.example.ui.components.DnsArchitectureDialog
import com.example.ui.components.PinVerifyDialog
import com.example.ui.components.SetPinDialog
import com.example.ui.components.UrgeSosBottomSheet
import com.example.ui.screens.AppLockScreen
import com.example.ui.screens.FamilySettingsScreen
import com.example.ui.screens.InspirationScreen
import com.example.ui.screens.ScriptureScreen
import com.example.ui.screens.ShieldScreen

enum class SteadfastRoute(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    Shield("shield", "Shield", Icons.Filled.Shield, Icons.Outlined.Shield),
    AppLock("applock", "App Lock", Icons.Filled.Lock, Icons.Outlined.Lock),
    Scripture("scripture", "Scripture", Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    Inspire("inspire", "Inspire", Icons.Filled.NotificationsActive, Icons.Outlined.NotificationsActive),
    Family("family", "Family", Icons.Filled.FamilyRestroom, Icons.Outlined.FamilyRestroom)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SteadfastAppRoot(
    viewModel: SteadfastViewModel,
    initialTabExtra: String?
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val testUrlDecision by viewModel.testUrlDecision.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showSosSheet by remember { mutableStateOf(false) }
    var showDnsArchitecture by remember { mutableStateOf(false) }
    var showSetPinDialog by remember { mutableStateOf(false) }
    var pendingPinAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val vpnLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            viewModel.onVpnPermissionGranted()
        } else {
            viewModel.showMessage("VPN permission is required for device-wide adult site filtering")
        }
    }

    val notificationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.refreshSystemReadiness()
        viewModel.showMessage(
            if (granted) "Daily inspiration notifications enabled"
            else "Notification permission denied—you can enable it in Settings"
        )
    }

    val deviceAdminLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshSystemReadiness()
    }

    val startVpnFlow = {
        val prepareIntent = PermissionUtils.prepareVpnIntent(context)
        if (prepareIntent != null) {
            vpnLauncher.launch(prepareIntent)
        } else {
            viewModel.onVpnPermissionGranted()
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshSystemReadiness()
                viewModel.refreshInstalledApps()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearSnackbar()
    }

    LaunchedEffect(initialTabExtra) {
        when (initialTabExtra) {
            NotificationHelper.TAB_SCRIPTURE -> navController.navigate(SteadfastRoute.Scripture.route)
            NotificationHelper.TAB_INSPIRE -> navController.navigate(SteadfastRoute.Inspire.route)
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: SteadfastRoute.Shield.route

    val navigateToTab: (SteadfastRoute) -> Unit = { dest ->
        navController.navigate(dest.route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "Steadfast",
                            style = MaterialTheme.typography.headlineMedium
                        )
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar {
                        SteadfastRoute.entries.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("nav_${tab.route}")
                            )
                        }
                    }
                }
            },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail {
                        SteadfastRoute.entries.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("rail_${tab.route}")
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = SteadfastRoute.Shield.route,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(SteadfastRoute.Shield.route) {
                        ShieldScreen(
                            uiState = uiState,
                            testUrlDecision = testUrlDecision,
                            onToggleVpn = { enable ->
                                if (enable) startVpnFlow() else viewModel.stopVpnShield()
                            },
                            onSelectDnsMode = viewModel::setDnsFilterMode,
                            onToggleKeywordFilter = viewModel::setKeywordFilterEnabled,
                            onAddCustomDomain = viewModel::addCustomBlockedDomain,
                            onDeleteCustomDomain = viewModel::deleteCustomDomain,
                            onTestUrl = viewModel::testUrlAgainstFilter,
                            onClearLogs = viewModel::clearBlockedLogs,
                            onOpenSos = { showSosSheet = true },
                            onQuickCheckIn = { status -> viewModel.recordCheckIn(status, "", "") },
                            onShowDnsArchitecture = { showDnsArchitecture = true },
                            onRequestParentUnlock = { action -> pendingPinAction = action }
                        )
                    }

                    composable(SteadfastRoute.AppLock.route) {
                        AppLockScreen(
                            uiState = uiState,
                            onToggleAppLockService = viewModel::toggleAppLockService,
                            onToggleAppLocked = viewModel::toggleAppLocked,
                            onLockCategory = viewModel::lockCategory,
                            onUpdateCurfew = viewModel::updateCurfew,
                            onOpenUsageAccess = { PermissionUtils.openUsageAccessSettings(context) },
                            onOpenAccessibility = { PermissionUtils.openAccessibilitySettings(context) },
                            onRequestParentUnlock = { action -> pendingPinAction = action }
                        )
                    }

                    composable(SteadfastRoute.Scripture.route) {
                        ScriptureScreen(
                            uiState = uiState,
                            onToggleBookmark = viewModel::toggleBookmark
                        )
                    }

                    composable(SteadfastRoute.Inspire.route) {
                        val upcoming = remember(
                            uiState.settings.faithPreference,
                            uiState.settings.recoveryGoal
                        ) {
                            viewModel.getUpcomingInspirations(5)
                        }
                        InspirationScreen(
                            uiState = uiState,
                            upcomingQueue = upcoming,
                            onRequestNotificationPermission = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            },
                            onSelectFaithPreference = viewModel::setFaithPreference,
                            onUpdateSchedule = viewModel::updateNotificationSettings,
                            onSendTestNotification = viewModel::sendTestInspirationNotification,
                            onSubmitCheckIn = viewModel::recordCheckIn
                        )
                    }

                    composable(SteadfastRoute.Family.route) {
                        FamilySettingsScreen(
                            uiState = uiState,
                            onSelectAgeGroup = viewModel::applyAgeGroupPreset,
                            onOpenSetPinDialog = { showSetPinDialog = true },
                            onToggleParentLock = viewModel::setParentModeLocked,
                            onRequestDeviceAdmin = {
                                deviceAdminLauncher.launch(viewModel.createDeviceAdminIntent())
                            },
                            onOpenUsageAccess = { PermissionUtils.openUsageAccessSettings(context) },
                            onOpenAccessibility = { PermissionUtils.openAccessibilitySettings(context) },
                            onStartVpnShield = startVpnFlow,
                            onRequestParentUnlock = { action -> pendingPinAction = action }
                        )
                    }
                }
            }
        }
    }

    if (showSosSheet) {
        UrgeSosBottomSheet(
            faithPreference = uiState.settings.faithPreference,
            ageGroup = uiState.settings.ageGroup,
            onDismiss = { showSosSheet = false },
            onUrgeOvercome = {
                viewModel.recordCheckIn(
                    com.example.data.CheckInStatus.URGE_OVERCOME,
                    "Urge SOS",
                    "Used 60-second breathing & scripture pause"
                )
            }
        )
    }

    if (showDnsArchitecture) {
        DnsArchitectureDialog(
            activeDnsName = uiState.settings.dnsFilterMode.displayName,
            activeDnsIp = uiState.settings.dnsFilterMode.primaryDns,
            onDismiss = { showDnsArchitecture = false }
        )
    }

    if (showSetPinDialog) {
        SetPinDialog(
            hasExistingPin = uiState.settings.hasParentPin,
            onDismiss = { showSetPinDialog = false },
            onSavePin = viewModel::setParentPin
        )
    }

    pendingPinAction?.let { action ->
        PinVerifyDialog(
            onDismiss = { pendingPinAction = null },
            onVerify = viewModel::verifyParentPin,
            onSuccess = {
                pendingPinAction = null
                action()
            }
        )
    }
}
