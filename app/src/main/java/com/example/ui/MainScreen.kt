package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.PrinterStatusKind
import com.example.data.SnapshotHealthState
import com.example.ui.components.AuditLogDialog
import com.example.ui.components.DetailedNetworkAndSnapshotCard
import com.example.ui.components.LabelPrintEditorDialog
import com.example.ui.components.MultiUserPresenceListCard
import com.example.ui.components.SectorRingGauge
import com.example.ui.components.ZebraPrinterConfigDialog
import com.example.ui.components.pulseLoading
import com.example.ui.components.shimmerLoading
import com.example.ui.components.tactilePressScale
import com.example.ui.components.uhdAmbientBackdrop
import com.example.ui.components.uhdGlassSurface
import com.example.ui.theme.*
import com.example.viewmodel.AppViewModel
import kotlinx.coroutines.launch

sealed class Screen(
    val route: String,
    val title: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val accentColor: Color,
    val barObsidianColor: Color,
    val barGraphiteColor: Color,
    val barGleamColor: Color
) {
    data object Scan : Screen(
        route = "scan",
        title = "SKANUJ",
        icon = Icons.Filled.QrCodeScanner,
        accentColor = SegmentEmerald,
        barObsidianColor = BarScanObsidian,
        barGraphiteColor = BarScanGraphite,
        barGleamColor = BarScanGleam
    )
    data object Import : Screen(
        route = "import",
        title = "BUFOR",
        icon = Icons.Filled.PhotoCamera,
        accentColor = SegmentCyan,
        barObsidianColor = BarImportObsidian,
        barGraphiteColor = BarImportGraphite,
        barGleamColor = BarImportGleam
    )
    data object Atypical : Screen(
        route = "t1",
        title = "T1",
        icon = Icons.Filled.Description,
        accentColor = SegmentAmber,
        barObsidianColor = BarT1Obsidian,
        barGraphiteColor = BarT1Graphite,
        barGleamColor = BarT1Gleam
    )
    data object Database : Screen(
        route = "db",
        title = "BAZA",
        icon = Icons.AutoMirrored.Filled.List,
        accentColor = SegmentViolet,
        barObsidianColor = BarDbObsidian,
        barGraphiteColor = BarDbGraphite,
        barGleamColor = BarDbGleam
    )
    data object Summary : Screen(
        route = "summary",
        title = "RAPORT",
        icon = Icons.Filled.Summarize,
        accentColor = SegmentCoral,
        barObsidianColor = BarReportObsidian,
        barGraphiteColor = BarReportGraphite,
        barGleamColor = BarReportGleam
    )
    data object WebAdmin : Screen(
        route = "web",
        title = "WEB",
        icon = Icons.Filled.Language,
        accentColor = SegmentOrchid,
        barObsidianColor = BarWebObsidian,
        barGraphiteColor = BarWebGraphite,
        barGleamColor = BarWebGleam
    )
}

private val SECTOR_WIDGET_KEYS = listOf("PATON", "B25", "B10", "WC")

@Composable
fun SectorWidgetPanel(viewModel: AppViewModel, onClose: (() -> Unit)? = null) {
    val inbound by viewModel.inboundPackages.collectAsState()
    val history by viewModel.historyPackages.collectAsState()

    val (totals, done) = remember(inbound, history) {
        val nextTotals = mutableMapOf("PATON" to 0, "B25" to 0, "B10" to 0, "WC" to 0)
        inbound.forEach { pkg ->
            if (nextTotals.containsKey(pkg.dest)) {
                nextTotals[pkg.dest] = nextTotals[pkg.dest]!! + 1
            }
        }

        val nextDone = mutableMapOf("PATON" to 0, "B25" to 0, "B10" to 0, "WC" to 0)
        history.forEach { h ->
            if (nextDone.containsKey(h.dest)) {
                nextDone[h.dest] = nextDone[h.dest]!! + 1
            }
        }
        nextTotals to nextDone
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .uhdGlassSurface(shape = RoundedCornerShape(0.dp), accentColor = ChromeSilver)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(ChromePlatinum, CircleShape)
                        .pulseLoading(isPulsing = true, minScale = 0.8f, maxScale = 1.25f, durationMillis = 1000)
                )
                Text(
                    text = "STATUS SEKTORÓW DZIŚ",
                    color = ChromePlatinum,
                    fontFamily = SpaceGroteskFontFamily,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp
                )
            }

            if (onClose != null) {
                IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = "Zamknij panel", tint = TextSecondary, modifier = Modifier.size(18.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val sectorCols = if (maxWidth < 360.dp) 2 else 4
            val rows = remember(sectorCols) { SECTOR_WIDGET_KEYS.chunked(sectorCols) }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                rows.forEach { rowSectors ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowSectors.forEach { sector ->
                            val t = totals[sector] ?: 0
                            val d = done[sector] ?: 0
                            val totalAll = t + d
                            val isComplete = totalAll > 0 && d >= totalAll
                            val progress = if (totalAll > 0) (d.toFloat() / totalAll.toFloat()).coerceIn(0f, 1f) else 0f

                            val sectorColor = when (sector) {
                                "PATON" -> NeonPaton
                                "B25" -> NeonB25
                                "B10" -> NeonB10
                                "WC" -> NeonWc
                                else -> ChromeSilver
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .uhdGlassSurface(
                                        shape = RoundedCornerShape(13.dp),
                                        accentColor = if (isComplete) SegmentEmerald else sectorColor.copy(alpha = 0.65f),
                                        highlighted = isComplete
                                    )
                                    .padding(horizontal = 7.dp, vertical = 9.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = sector,
                                        color = if (isComplete) SegmentEmerald else sectorColor,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        letterSpacing = 0.4.sp
                                    )
                                    if (isComplete) {
                                        Icon(Icons.Filled.Check, contentDescription = null, tint = SegmentEmerald, modifier = Modifier.size(11.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                SectorRingGauge(
                                    progress = progress,
                                    accentColor = sectorColor,
                                    centerLabel = "${(progress * 100).toInt()}%",
                                    size = 40.dp,
                                    strokeWidth = 3.5.dp,
                                    isComplete = isComplete
                                )
                                Spacer(modifier = Modifier.height(5.dp))
                                Text(
                                    text = "$d/$totalAll",
                                    color = TextPrimary,
                                    style = MetricMonoStyle,
                                    fontSize = 10.5.sp
                                )
                            }
                        }
                        repeat(sectorCols - rowSectors.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: AppViewModel = viewModel(),
    onLogout: () -> Unit = { viewModel.logout() }
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var showSectorWidget by remember { mutableStateOf(false) }
    var showAuditLogDialog by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showOnlineUsersDialog by remember { mutableStateOf(false) }
    var isFullScreen by remember { mutableStateOf(false) }

    fun toggleFullScreen() {
        val window = (context as? android.app.Activity)?.window ?: return
        isFullScreen = !isFullScreen
        val insetsController = androidx.core.view.WindowCompat.getInsetsController(window, window.decorView)
        if (isFullScreen) {
            insetsController.hide(androidx.core.view.WindowInsetsCompat.Type.systemBars())
            insetsController.systemBarsBehavior = androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        } else {
            insetsController.show(androidx.core.view.WindowInsetsCompat.Type.systemBars())
        }
    }

    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.onAppForegroundResume()
    }

    val items = remember {
        listOf(
            Screen.Scan,
            Screen.Import,
            Screen.Atypical,
            Screen.Database,
            Screen.Summary,
            Screen.WebAdmin
        )
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Scan.route

    // Scroll-collapsible top header state (resets on route changes & sector drawer open)
    var isHeaderExpanded by remember { mutableStateOf(true) }
    val density = LocalDensity.current
    val collapseTriggerPx = remember(density) { with(density) { 44.dp.toPx() } }
    val expandTriggerPx = remember(density) { with(density) { 22.dp.toPx() } }
    val scrollAccumulator = remember { FloatArray(1) }

    val headerNestedScroll = remember(collapseTriggerPx, expandTriggerPx) {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                val dy = consumed.y
                if (kotlin.math.abs(dy) < 0.5f) return Offset.Zero
                if (dy < 0f) {
                    // User scrolled content downward -> accumulate negative delta & collapse header
                    val next = if (scrollAccumulator[0] > 0f) dy else scrollAccumulator[0] + dy
                    scrollAccumulator[0] = next
                    if (next <= -collapseTriggerPx && isHeaderExpanded) {
                        isHeaderExpanded = false
                        showSectorWidget = false
                        scrollAccumulator[0] = 0f
                    }
                } else {
                    // User scrolled content upward -> reveal header smoothly
                    val next = if (scrollAccumulator[0] < 0f) dy else scrollAccumulator[0] + dy
                    scrollAccumulator[0] = next
                    if (next >= expandTriggerPx && !isHeaderExpanded) {
                        isHeaderExpanded = true
                        scrollAccumulator[0] = 0f
                    }
                }
                return Offset.Zero
            }
        }
    }

    LaunchedEffect(currentRoute) {
        isHeaderExpanded = true
        showSectorWidget = false
        scrollAccumulator[0] = 0f
    }

    LaunchedEffect(showSectorWidget) {
        if (showSectorWidget) {
            isHeaderExpanded = true
        }
    }

    BackHandler(enabled = showSectorWidget || isFullScreen) {
        when {
            showSectorWidget -> showSectorWidget = false
            isFullScreen -> toggleFullScreen()
        }
    }

    val activeScreenAccent = remember(currentRoute) {
        items.firstOrNull { it.route == currentRoute }?.accentColor ?: SegmentEmerald
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .uhdAmbientBackdrop(
                primaryGlow = activeScreenAccent,
                secondaryGlow = ChromeSilver
            )
    ) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp
        val isExpandedTablet = maxWidth >= 840.dp

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .background(HeaderGradient)
                ) {
                    PaczkiCollapsibleHeaderChrome(
                        viewModel = viewModel,
                        isHeaderExpanded = isHeaderExpanded,
                        showAuditLogDialog = showAuditLogDialog,
                        isFullScreen = isFullScreen,
                        showSectorWidget = showSectorWidget,
                        onOpenAuditLog = { showAuditLogDialog = true },
                        onToggleFullScreen = { toggleFullScreen() },
                        onToggleSectorWidget = { showSectorWidget = !showSectorWidget },
                        onOpenProfile = { showProfileDialog = true },
                        onOpenOnlineUsers = { showOnlineUsersDialog = true },
                        onLogout = onLogout
                    )

                    // TOP NAVIGATION TABS (Docked under status bar on phones; tablet uses NavigationRail on side)
                    if (!isExpandedTablet) {
                        PaczkiPhoneTabDock(
                            items = items,
                            currentRoute = currentRoute,
                            isHeaderExpanded = isHeaderExpanded,
                            isWideScreen = isWideScreen,
                            stagingFlow = viewModel.stagingList,
                            inboundFlow = viewModel.inboundPackages,
                            onExpandHeader = {
                                isHeaderExpanded = true
                                scrollAccumulator[0] = 0f
                            },
                            onSelectTab = { screen ->
                                if (currentRoute != screen.route) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewModel.playUiTap()
                                }
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    } else if (!isHeaderExpanded) {
                        // Tablet slim restore strip when header collapsed via downward list scroll
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(DarkBackground)
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.End
                        ) {
                            OutlinedButton(
                                onClick = {
                                    isHeaderExpanded = true
                                    scrollAccumulator[0] = 0f
                                },
                                border = BorderStroke(1.dp, BorderLight),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("paczki_expand_header_button")
                            ) {
                                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = ChromePlatinum, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("POKAŻ NAGŁÓWEK", color = ChromePlatinum, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Expandable Top Sector Status Panel
                    AnimatedVisibility(
                        visible = showSectorWidget,
                        enter = expandVertically(tween(220, easing = FastOutSlowInEasing)) +
                            fadeIn(tween(200, easing = FastOutSlowInEasing)),
                        exit = shrinkVertically(tween(180, easing = FastOutSlowInEasing)) +
                            fadeOut(tween(140, easing = FastOutLinearInEasing))
                    ) {
                        SectorWidgetPanel(viewModel = viewModel, onClose = { showSectorWidget = false })
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .padding(innerPadding)
                    .navigationBarsPadding()
                    .fillMaxSize()
            ) {
                if (isExpandedTablet) {
                    NavigationRail(
                        containerColor = SurfaceDark,
                        contentColor = TextPrimary,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(Modifier.height(8.dp))
                        items.forEach { screen ->
                            val isSelected = currentRoute == screen.route
                            NavigationRailItem(
                                selected = isSelected,
                                modifier = Modifier.testTag("paczki_tab_${screen.route}"),
                                onClick = {
                                    if (currentRoute != screen.route) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        viewModel.playUiTap()
                                    }
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = screen.icon,
                                        contentDescription = screen.title,
                                        tint = if (isSelected) screen.accentColor else TextMuted
                                    )
                                },
                                label = {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = screen.title,
                                            fontSize = 10.5.sp,
                                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                            color = if (isSelected) TextPrimary else TextMuted
                                        )
                                        TabUnderlineBar(
                                            screen = screen,
                                            isSelected = isSelected,
                                            maxWidth = 26.dp,
                                            maxHeight = 3.5.dp,
                                            inactiveWidthRatio = 14f / 26f,
                                            inactiveHeightRatio = 2.5f / 3.5f
                                        )
                                    }
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    indicatorColor = screen.barObsidianColor.copy(alpha = 0.90f)
                                )
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .nestedScroll(headerNestedScroll),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val tabEnterEasing = remember { CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f) }
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Scan.route,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(if (isWideScreen) Modifier.widthIn(max = 900.dp) else Modifier),
                        enterTransition = {
                            val fromIdx = items.indexOfFirst { it.route == initialState.destination.route }
                            val toIdx = items.indexOfFirst { it.route == targetState.destination.route }
                            val forward = fromIdx == -1 || toIdx == -1 || toIdx >= fromIdx
                            fadeIn(tween(115, easing = tabEnterEasing)) +
                                slideInHorizontally(tween(135, easing = tabEnterEasing)) { w ->
                                    val offset = (w / 24).coerceAtLeast(10)
                                    if (forward) offset else -offset
                                }
                        },
                        exitTransition = {
                            fadeOut(tween(80, easing = FastOutLinearInEasing))
                        },
                        popEnterTransition = {
                            fadeIn(tween(115, easing = tabEnterEasing)) +
                                slideInHorizontally(tween(135, easing = tabEnterEasing)) { w -> -(w / 24).coerceAtLeast(10) }
                        },
                        popExitTransition = {
                            fadeOut(tween(80, easing = FastOutLinearInEasing))
                        }
                    ) {
                        composable(Screen.Scan.route) { ScanTab(viewModel) }
                        composable(Screen.Import.route) { ImportTab(viewModel) }
                        composable(Screen.Atypical.route) { AtypicalTab(viewModel) }
                        composable(Screen.Database.route) { DatabaseTab(viewModel) }
                        composable(Screen.Summary.route) { SummaryTab(viewModel) }
                        composable(Screen.WebAdmin.route) { WebAdminTab(viewModel) }
                    }
                }
            }
        }
    }
    }

    if (showOnlineUsersDialog) {
        val isNetworkOnline by viewModel.isNetworkOnline.collectAsState()
        val cloudConnectionStatus by viewModel.cloudConnectionStatus.collectAsState()
        val cloudDiagnosticError by viewModel.cloudDiagnosticError.collectAsState()
        val activeUsersCount by viewModel.activeUsersCount.collectAsState()
        val onlineUsersList by viewModel.onlineUsersList.collectAsState()
        val networkTransportInfo by viewModel.networkTransportInfo.collectAsState()
        val realtimeStreamsHealth by viewModel.realtimeStreamsHealth.collectAsState()
        val pendingLocalPackageSyncCount by viewModel.pendingLocalPackageSyncCount.collectAsState()
        val pendingAtypicalCount by viewModel.atypicalViewModel.pendingCount.collectAsState()
        val isLive = cloudConnectionStatus == "LIVE"
        val authDiagnostic = remember(cloudConnectionStatus, cloudDiagnosticError) { com.example.data.DeviceAuthManager.currentDiagnosticLabel() }
        val activeDbName = remember(context) { runCatching { viewModel.getActiveFirestoreDatabaseName() }.getOrDefault("—") }
        val needsAuthRecovery = com.example.ui.components.hasAuthOrPermissionDiagnostic(
            cloudConnectionStatus = cloudConnectionStatus,
            hasActiveDeviceSession = com.example.data.DeviceAuthManager.isDeviceSessionActive(),
            diagnostic = cloudDiagnosticError
        )
        AlertDialog(
            onDismissRequest = { showOnlineUsersDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        Icons.Filled.Group,
                        contentDescription = null,
                        tint = if (isLive) ChromePlatinum else MicroStatusError,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        "SIEĆ, ON-SNAPSHOT I ONLINE",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = TextPrimary
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DetailedNetworkAndSnapshotCard(
                        transportInfo = networkTransportInfo,
                        cloudConnectionStatus = cloudConnectionStatus,
                        streams = realtimeStreamsHealth,
                        activeDbName = activeDbName,
                        authDiagnostic = authDiagnostic,
                        pendingPackagesCount = pendingLocalPackageSyncCount,
                        pendingAtypicalCount = pendingAtypicalCount,
                        activeUsersCount = activeUsersCount,
                        cloudDiagnosticError = cloudDiagnosticError,
                        onGoogleSignIn = if (needsAuthRecovery) {
                            {
                                showOnlineUsersDialog = false
                                coroutineScope.launch {
                                    performGoogleSignIn(
                                        context = context,
                                        onSuccess = { _, email ->
                                            viewModel.reportAuthDiagnostic(null)
                                            if (!email.isNullOrBlank()) viewModel.setUserEmail(email)
                                            coroutineScope.launch {
                                                viewModel.restoreVerifiedGoogleSession(
                                                    forceTokenRefresh = true,
                                                    autoEnterIfLoggedOut = false
                                                )
                                                viewModel.retryCloudSync()
                                            }
                                            android.widget.Toast.makeText(context, "Połączono konto Google LIVE", android.widget.Toast.LENGTH_SHORT).show()
                                        },
                                        onError = { err ->
                                            viewModel.reportAuthDiagnostic(err)
                                            android.widget.Toast.makeText(context, err, android.widget.Toast.LENGTH_LONG).show()
                                        }
                                    )
                                }
                            }
                        } else null,
                        onBrowserGoogleSignIn = if (needsAuthRecovery) {
                            {
                                showOnlineUsersDialog = false
                                coroutineScope.launch {
                                    performBrowserGoogleSignIn(
                                        context = context,
                                        onSuccess = { _, email ->
                                            viewModel.reportAuthDiagnostic(null)
                                            if (!email.isNullOrBlank()) viewModel.setUserEmail(email)
                                            coroutineScope.launch {
                                                viewModel.restoreVerifiedGoogleSession(
                                                    forceTokenRefresh = true,
                                                    autoEnterIfLoggedOut = false
                                                )
                                                viewModel.retryCloudSync()
                                            }
                                            android.widget.Toast.makeText(context, "Połączono konto Google LIVE", android.widget.Toast.LENGTH_SHORT).show()
                                        },
                                        onError = { err ->
                                            viewModel.reportAuthDiagnostic(err)
                                            android.widget.Toast.makeText(context, err, android.widget.Toast.LENGTH_LONG).show()
                                        }
                                    )
                                }
                            }
                        } else null,
                        compactMode = false
                    )

                    MultiUserPresenceListCard(
                        users = onlineUsersList,
                        isNetworkOnline = isNetworkOnline,
                        isCloudLive = isLive,
                        emptyMessage = if (!isNetworkOnline) {
                            "Brak internetu — licznik użytkowników online wynosi 0."
                        } else if (!isLive) {
                            "Połącz chmurę Google LIVE (lub użyj logowania w przeglądarce dla klona Dual App), aby widzieć aktywnych użytkowników w czasie rzeczywistym."
                        } else {
                            "Oczekiwanie na pierwszy sygnał obecności z chmury..."
                        }
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showOnlineUsersDialog = false
                        viewModel.retryCloudSync()
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("ODŚWIEŻ SYNC", color = ChromePlatinum, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showOnlineUsersDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("ZAMKNIJ", color = ChromePlatinum, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = SurfaceVariantDark,
            shape = RoundedCornerShape(18.dp)
        )
    }

    if (showAuditLogDialog) {
        AuditLogDialog(
            viewModel = viewModel,
            onDismissRequest = { showAuditLogDialog = false }
        )
    }

    if (showProfileDialog) {
        val activeUser by viewModel.activeUser.collectAsState()
        val userEmail by viewModel.userEmail.collectAsState()
        val isAdmin by viewModel.isAdminState.collectAsState()
        var editEmailText by remember { mutableStateOf(userEmail ?: "") }
        var isEditingEmail by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Person, contentDescription = null, tint = ChromePlatinum, modifier = Modifier.size(20.dp))
                    Text("PROFIL I KONTO GOOGLE", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextPrimary)
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(DarkBackground, RoundedCornerShape(10.dp))
                            .border(1.dp, BorderDark, RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("ZALOGOWANY OPERATOR", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = TextMuted)
                            Text(activeUser, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = ChromePlatinum)
                            Text(
                                text = if (isAdmin) "Rola: Operator Zespołu (Pełny dostęp)" else "Rola: Operator Zespołu",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ChromeSilver
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(DarkBackground, RoundedCornerShape(10.dp))
                            .border(1.dp, BorderDark, RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("ADRES E-MAIL / KONTO GOOGLE", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = TextMuted)

                            if (isEditingEmail) {
                                OutlinedTextField(
                                    value = editEmailText,
                                    onValueChange = { editEmailText = it },
                                    label = { Text("E-mail powiadomień / Google", fontSize = 11.sp) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = ChromePlatinum,
                                        unfocusedBorderColor = BorderDark,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    )
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(onClick = { isEditingEmail = false }) {
                                        Text("Anuluj", fontSize = 11.sp, color = TextSecondary)
                                    }
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Button(
                                        onClick = {
                                            viewModel.setUserEmail(editEmailText.trim().ifBlank { null })
                                            isEditingEmail = false
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = ChromePlatinum),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("ZAPISZ", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = OnNeonInk)
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = userEmail ?: "Brak przypisanego adresu e-mail",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (userEmail != null) TextPrimary else TextSecondary
                                    )
                                    IconButton(
                                        onClick = {
                                            editEmailText = userEmail ?: ""
                                            isEditingEmail = true
                                        },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Edytuj e-mail", tint = ChromePlatinum, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Button(
                        onClick = {
                            showProfileDialog = false
                            onLogout()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SurfaceVariantDark),
                        border = BorderStroke(1.dp, BorderLight),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = ChromePlatinum, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("PRZEŁĄCZ OPERATORA (CHMURA LIVE)", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            showProfileDialog = false
                            viewModel.disconnectGoogleCloud()
                            onLogout()
                        },
                        border = BorderStroke(1.dp, MicroStatusError.copy(alpha = 0.65f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("ROZŁĄCZ / ZMIEŃ KONTO GOOGLE", color = MicroStatusError, fontWeight = FontWeight.Bold, fontSize = 10.5.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showProfileDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("ZAMKNIJ", color = ChromePlatinum, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = SurfaceVariantDark,
            shape = RoundedCornerShape(18.dp)
        )
    }

    val activePrintDraft by viewModel.activePrintDraft.collectAsState()
    val showPrinterConfigDialog by viewModel.showPrinterConfigDialog.collectAsState()
    val zebraConfigDialogState by viewModel.zebraConfig.collectAsState()
    val zebraTemplatesDialogState by viewModel.labelTemplates.collectAsState()
    val printerStatusDialogState by viewModel.printerStatus.collectAsState()

    activePrintDraft?.let { draft ->
        LabelPrintEditorDialog(
            draft = draft,
            templates = zebraTemplatesDialogState,
            printerConfig = zebraConfigDialogState,
            connectionState = printerStatusDialogState,
            onUpdateDraft = { viewModel.updatePrintDraft(it) },
            onApplyTemplate = { viewModel.applyTemplateToDraft(it) },
            onSaveTemplate = { name -> viewModel.saveCurrentDraftAsTemplate(name) },
            onDeleteTemplate = { id -> viewModel.deleteLabelTemplate(id) },
            onOpenPrinterConfig = { viewModel.openPrinterConfigDialog() },
            onPrint = { viewModel.printCurrentLabelDraft() },
            onDismiss = { viewModel.closePrintEditor() }
        )
    }

    if (showPrinterConfigDialog) {
        ZebraPrinterConfigDialog(
            config = zebraConfigDialogState,
            connectionState = printerStatusDialogState,
            onDismiss = { viewModel.closePrinterConfigDialog() },
            onSaveConfig = { viewModel.saveZebraConfig(it) },
            onAddProfile = { name, ip, port -> viewModel.addZebraProfile(name, ip, port) },
            onSelectProfile = { viewModel.selectZebraProfile(it) },
            onDeleteProfile = { viewModel.deleteZebraProfile(it) },
            onTestConnection = { ip, port -> viewModel.testZebraConnection(ip, port) },
            onPrintTestLabel = { cfg -> viewModel.printTestZebraLabel(cfg) }
        )
    }
}

@Composable
private fun PaczkiCollapsibleHeaderChrome(
    viewModel: AppViewModel,
    isHeaderExpanded: Boolean,
    showAuditLogDialog: Boolean,
    isFullScreen: Boolean,
    showSectorWidget: Boolean,
    onOpenAuditLog: () -> Unit,
    onToggleFullScreen: () -> Unit,
    onToggleSectorWidget: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenOnlineUsers: () -> Unit,
    onLogout: () -> Unit
) {
    AnimatedVisibility(
        visible = isHeaderExpanded,
        enter = expandVertically(tween(150, easing = FastOutSlowInEasing)) +
            fadeIn(tween(140, easing = FastOutSlowInEasing)),
        exit = shrinkVertically(tween(140, easing = FastOutSlowInEasing)) +
            fadeOut(tween(100, easing = FastOutLinearInEasing))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            PaczkiBrandActionRow(
                viewModel = viewModel,
                showAuditLogDialog = showAuditLogDialog,
                isFullScreen = isFullScreen,
                showSectorWidget = showSectorWidget,
                onOpenAuditLog = onOpenAuditLog,
                onToggleFullScreen = onToggleFullScreen,
                onToggleSectorWidget = onToggleSectorWidget,
                onLogout = onLogout
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                PaczkiStatusCockpitRow(
                    viewModel = viewModel,
                    onOpenProfile = onOpenProfile,
                    onOpenOnlineUsers = onOpenOnlineUsers
                )
                PaczkiZebraToolbarRow(viewModel = viewModel)
            }
            PaczkiInlineSyncBanner(
                viewModel = viewModel,
                onOpenOnlineUsers = onOpenOnlineUsers
            )
            Spacer(modifier = Modifier.height(2.dp))
            PaczkiTelemetryBeam(viewModel = viewModel)
        }
    }
}

@Composable
private fun PaczkiBrandActionRow(
    viewModel: AppViewModel,
    showAuditLogDialog: Boolean,
    isFullScreen: Boolean,
    showSectorWidget: Boolean,
    onOpenAuditLog: () -> Unit,
    onToggleFullScreen: () -> Unit,
    onToggleSectorWidget: () -> Unit,
    onLogout: () -> Unit
) {
    val audioEnabled by viewModel.audioEnabled.collectAsState()
    val easterEggActive by viewModel.easterEggActive.collectAsState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 4.dp, top = 2.dp, bottom = 0.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = "KapiKluska",
                color = TextPrimary,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                letterSpacing = (-0.3).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { viewModel.registerEasterEggClick() },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (easterEggActive) SurfaceCardHighlight else SurfaceVariantDark)
                        .border(1.dp, if (easterEggActive) ChromePlatinum else BorderLight, RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.5.dp)
                ) {
                    Text(
                        text = if (easterEggActive) "DTA!" else "v10",
                        color = ChromePlatinum,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            HeaderActionButton(
                icon = Icons.Filled.History,
                contentDescription = "Dziennik zdarzeń",
                active = showAuditLogDialog,
                activeColor = ChromePlatinum,
                onClick = onOpenAuditLog
            )
            HeaderActionButton(
                icon = if (isFullScreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                contentDescription = "Pełny ekran",
                active = isFullScreen,
                activeColor = ChromePlatinum,
                onClick = onToggleFullScreen
            )
            HeaderActionButton(
                icon = Icons.Filled.BarChart,
                contentDescription = "Statystyki sektorów",
                active = showSectorWidget,
                activeColor = SegmentViolet,
                onClick = onToggleSectorWidget
            )
            HeaderActionButton(
                icon = if (audioEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                contentDescription = "Dźwięk",
                active = audioEnabled,
                activeColor = SegmentEmerald,
                onClick = { viewModel.toggleAudio() }
            )
            HeaderActionButton(
                icon = Icons.AutoMirrored.Filled.Logout,
                contentDescription = "Wyloguj",
                active = true,
                activeColor = MicroStatusError,
                buttonTag = "paczki_logout_button",
                fillAlpha = 0.08f,
                borderAlpha = 0.45f,
                onClick = onLogout
            )
        }
    }
}

@Composable
private fun PaczkiStatusCockpitRow(
    viewModel: AppViewModel,
    onOpenProfile: () -> Unit,
    onOpenOnlineUsers: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val activeUser by viewModel.activeUser.collectAsState()
    val isNetworkOnline by viewModel.isNetworkOnline.collectAsState()
    val cloudConnectionStatus by viewModel.cloudConnectionStatus.collectAsState()
    val cloudDiagnosticError by viewModel.cloudDiagnosticError.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()
    val activeUsersCount by viewModel.activeUsersCount.collectAsState()
    val networkTransportInfo by viewModel.networkTransportInfo.collectAsState()

    val isCloudAuthRequired = cloudConnectionStatus == "AUTH_REQUIRED"
    val isCloudReconnecting = cloudConnectionStatus == "RECONNECTING"
    val isNoNetwork = cloudConnectionStatus == "NO_NETWORK"
    val isCloudLive = cloudConnectionStatus == "LIVE"
    val displayOnlineCount = if (isCloudLive && isNetworkOnline) activeUsersCount else 0
    val presenceColor by animateColorAsState(
        targetValue = if (isCloudLive && isNetworkOnline && displayOnlineCount > 0) ChromePlatinum else TextSecondary,
        animationSpec = tween(220),
        label = "paczkiPresenceColor"
    )
    val cloudDotColor by animateColorAsState(
        targetValue = when {
            isSyncing -> MicroStatusWarning
            isCloudLive -> MicroStatusLive
            isCloudAuthRequired || isCloudReconnecting -> MicroStatusWarning
            else -> MicroStatusError
        },
        animationSpec = tween(220),
        label = "paczkiCloudDotColor"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable {
                    val needsAuthRecovery = com.example.ui.components.hasAuthOrPermissionDiagnostic(
                        cloudConnectionStatus = cloudConnectionStatus,
                        hasActiveDeviceSession = com.example.data.DeviceAuthManager.isDeviceSessionActive(),
                        diagnostic = cloudDiagnosticError
                    )
                    if (needsAuthRecovery && isNetworkOnline) {
                        coroutineScope.launch {
                            performGoogleSignIn(
                                context = context,
                                onSuccess = { _, email ->
                                    viewModel.reportAuthDiagnostic(null)
                                    if (!email.isNullOrBlank()) {
                                        viewModel.setUserEmail(email)
                                    }
                                    coroutineScope.launch {
                                        viewModel.restoreVerifiedGoogleSession(
                                            forceTokenRefresh = true,
                                            autoEnterIfLoggedOut = false
                                        )
                                        viewModel.retryCloudSync()
                                    }
                                    android.widget.Toast.makeText(context, "Chmura Google ONLINE LIVE aktywna", android.widget.Toast.LENGTH_SHORT).show()
                                },
                                onError = { err ->
                                    viewModel.reportAuthDiagnostic(err)
                                    onOpenOnlineUsers()
                                    android.widget.Toast.makeText(context, err, android.widget.Toast.LENGTH_LONG).show()
                                }
                            )
                        }
                    } else if (isCloudReconnecting && isNetworkOnline) {
                        viewModel.retryCloudSync()
                        android.widget.Toast.makeText(context, "Ponowiono synchronizację z Firebase", android.widget.Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.toggleCloudOnlineMode()
                    }
                }
                .testTag("header_cloud_status_pill"),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .height(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(SurfaceDark)
                    .border(
                        1.dp,
                        if (isCloudLive) BorderLight else cloudDotColor.copy(alpha = 0.55f),
                        RoundedCornerShape(10.dp)
                    )
                    .shimmerLoading(isLoading = isSyncing)
                    .padding(horizontal = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (isSyncing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(10.dp),
                        color = ChromePlatinum,
                        strokeWidth = 1.6.dp
                    )
                    Text("SYNC", color = ChromePlatinum, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                } else {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(cloudDotColor, CircleShape)
                            .pulseLoading(
                                isPulsing = isCloudLive,
                                minScale = 0.8f,
                                maxScale = 1.25f,
                                durationMillis = 900
                            )
                    )
                    Text(
                        text = when {
                            isCloudLive -> "ONLINE"
                            isNoNetwork -> "OFFLINE"
                            isCloudAuthRequired -> "POŁĄCZ"
                            isCloudReconnecting -> "ŁĄCZENIE"
                            else -> "OFFLINE"
                        },
                        color = TextPrimary,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onOpenOnlineUsers)
                .testTag("header_online_users_pill"),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .height(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(SurfaceDark)
                    .border(1.dp, BorderDark, RoundedCornerShape(10.dp))
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Group,
                    contentDescription = "Użytkownicy online",
                    tint = if (!isCloudLive) MicroStatusError else presenceColor,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = if (isNetworkOnline) {
                        "${networkTransportInfo.transportKind.shortBadge} • $displayOnlineCount"
                    } else {
                        "OFF • $displayOnlineCount"
                    },
                    color = presenceColor,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onOpenProfile),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(SurfaceDark)
                    .border(1.dp, BorderDark, RoundedCornerShape(10.dp))
                    .padding(horizontal = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = "Operator",
                    tint = ChromeSilver,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = activeUser,
                    color = TextPrimary,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        PaczkiHeaderCountersPill(
            inboundFlow = viewModel.inboundPackages,
            historyFlow = viewModel.historyPackages,
            pendingQueueFlow = viewModel.pendingLocalPackageSyncCount,
            pendingAtypicalFlow = viewModel.atypicalViewModel.pendingCount
        )
    }
}

@Composable
private fun PaczkiHeaderCountersPill(
    inboundFlow: kotlinx.coroutines.flow.StateFlow<List<com.example.data.PackageModel>>,
    historyFlow: kotlinx.coroutines.flow.StateFlow<List<com.example.data.PackageModel>>,
    pendingQueueFlow: kotlinx.coroutines.flow.StateFlow<Int>,
    pendingAtypicalFlow: kotlinx.coroutines.flow.StateFlow<Int>
) {
    val inboundPackages by inboundFlow.collectAsState()
    val historyPackages by historyFlow.collectAsState()
    val pendingPackages by pendingQueueFlow.collectAsState()
    val pendingAtypical by pendingAtypicalFlow.collectAsState()
    val pendingTotal = pendingPackages + pendingAtypical
    Row(
        modifier = Modifier
            .height(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(SurfaceDark)
            .border(
                1.dp,
                if (pendingTotal > 0) MicroStatusWarning.copy(alpha = 0.55f) else BorderDark,
                RoundedCornerShape(10.dp)
            )
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .background(SegmentCyan, CircleShape)
            )
            Text(
                text = "B:${inboundPackages.size}",
                color = SegmentCyan,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .background(SegmentEmerald, CircleShape)
            )
            Text(
                text = "W:${historyPackages.size}",
                color = SegmentEmerald,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false
            )
        }
        if (pendingTotal > 0) {
            Text(
                text = "Q:$pendingTotal",
                color = MicroStatusWarning,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier
                    .clip(RoundedCornerShape(5.dp))
                    .background(MicroStatusWarning.copy(alpha = 0.16f))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
                    .testTag("header_counters_queue_chip")
            )
        }
    }
}

@Composable
private fun PaczkiZebraToolbarRow(viewModel: AppViewModel) {
    val zebraConfig by viewModel.zebraConfig.collectAsState()
    val printerStatus by viewModel.printerStatus.collectAsState()
    val zebraDotColor by animateColorAsState(
        targetValue = when {
            printerStatus.status == PrinterStatusKind.ONLINE -> MicroStatusLive
            printerStatus.status == PrinterStatusKind.ERROR -> MicroStatusError
            printerStatus.status == PrinterStatusKind.CHECKING || printerStatus.status == PrinterStatusKind.PRINTING -> MicroStatusWarning
            zebraConfig.ipAddress.isNotBlank() -> ChromeMuted
            else -> ChromeMuted
        },
        animationSpec = tween(220),
        label = "paczkiZebraDotColor"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable { viewModel.openPrinterConfigDialog() }
                .testTag("header_zebra_config_chip"),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(SurfaceDark)
                    .border(1.dp, BorderDark, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(zebraDotColor, CircleShape)
                )
                Text(
                    text = if (zebraConfig.ipAddress.isNotBlank()) "ZEBRA ${zebraConfig.ipAddress}" else "KONFIGURACJA ZEBRA IP",
                    color = TextPrimary,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Box(
            modifier = Modifier
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable { viewModel.openManualPrintEditor() }
                .testTag("header_manual_label_button"),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .height(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(SurfaceVariantDark)
                    .border(1.dp, BorderLight, RoundedCornerShape(10.dp))
                    .padding(horizontal = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(Icons.Filled.Print, contentDescription = "Edytor etykiety", tint = ChromePlatinum, modifier = Modifier.size(14.dp))
                Text(
                    text = "KODY / ETYK",
                    color = ChromePlatinum,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
private fun PaczkiInlineSyncBanner(
    viewModel: AppViewModel,
    onOpenOnlineUsers: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val isNetworkOnline by viewModel.isNetworkOnline.collectAsState()
    val cloudConnectionStatus by viewModel.cloudConnectionStatus.collectAsState()
    val cloudDiagnosticError by viewModel.cloudDiagnosticError.collectAsState()
    val realtimeStreamsHealth by viewModel.realtimeStreamsHealth.collectAsState()
    val pendingPackagesCount by viewModel.pendingLocalPackageSyncCount.collectAsState()
    val pendingAtypicalCount by viewModel.atypicalViewModel.pendingCount.collectAsState()
    val totalPendingSyncCount = pendingPackagesCount + pendingAtypicalCount

    val isCloudAuthRequired = cloudConnectionStatus == "AUTH_REQUIRED"
    val isCloudReconnecting = cloudConnectionStatus == "RECONNECTING"
    val hasStreamError = realtimeStreamsHealth.any { it.state == SnapshotHealthState.ERROR }
    val inlineSyncDiag = remember(
        cloudConnectionStatus,
        cloudDiagnosticError,
        realtimeStreamsHealth,
        isNetworkOnline,
        totalPendingSyncCount
    ) {
        when {
            !isNetworkOnline && totalPendingSyncCount > 0 ->
                "Offline • W kolejce: $totalPendingSyncCount (auto-sync po powrocie sieci)"
            isNetworkOnline && totalPendingSyncCount > 0 && cloudConnectionStatus != "OFFLINE" && !isCloudAuthRequired ->
                "Kolejka chmury: $totalPendingSyncCount — trwa auto-ponawianie"
            else -> com.example.viewmodel.buildCompactSyncDiagnosticSummary(
                cloudConnectionStatus = cloudConnectionStatus,
                cloudDiagnosticError = cloudDiagnosticError,
                streams = realtimeStreamsHealth
            )
        }
    }

    // Automatic background retry loop when device is back online with queued Room operations
    LaunchedEffect(isNetworkOnline, totalPendingSyncCount, cloudConnectionStatus) {
        if (!isNetworkOnline || totalPendingSyncCount <= 0 || cloudConnectionStatus == "OFFLINE" || isCloudAuthRequired) {
            return@LaunchedEffect
        }
        var backoffMs = 15_000L
        while (isNetworkOnline && totalPendingSyncCount > 0 && cloudConnectionStatus != "OFFLINE" && !isCloudAuthRequired) {
            kotlinx.coroutines.delay(backoffMs)
            viewModel.retryCloudSync()
            backoffMs = (backoffMs * 2L).coerceAtMost(60_000L)
        }
    }

    val showOfflineQueueBanner = !isNetworkOnline && totalPendingSyncCount > 0
    val showOnlinePendingBanner = isNetworkOnline && totalPendingSyncCount > 0 && cloudConnectionStatus != "OFFLINE"
    val showInlineSyncBanner = showOfflineQueueBanner || showOnlinePendingBanner || (
        isNetworkOnline &&
            cloudConnectionStatus != "OFFLINE" &&
            (isCloudReconnecting || isCloudAuthRequired || hasStreamError || !cloudDiagnosticError.isNullOrBlank()) &&
            !inlineSyncDiag.isNullOrBlank()
        )

    AnimatedVisibility(
        visible = showInlineSyncBanner,
        enter = expandVertically(tween(160)) + fadeIn(tween(160)),
        exit = shrinkVertically(tween(140)) + fadeOut(tween(140))
    ) {
        val hasActiveDeviceSession = com.example.data.DeviceAuthManager.isDeviceSessionActive()
        val requiresSignInAction = isNetworkOnline && (isCloudAuthRequired || !hasActiveDeviceSession)
        val isPermissionOrAuthDiag = com.example.ui.components.hasAuthOrPermissionDiagnostic(
            cloudConnectionStatus = cloudConnectionStatus,
            hasActiveDeviceSession = hasActiveDeviceSession,
            diagnostic = cloudDiagnosticError ?: inlineSyncDiag
        )
        val bannerAccent = when {
            showOfflineQueueBanner -> MicroStatusWarning
            hasStreamError || isPermissionOrAuthDiag || !cloudDiagnosticError.isNullOrBlank() -> MicroStatusError
            else -> MicroStatusWarning
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 2.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(SurfaceVariantDark)
                .border(1.dp, bannerAccent.copy(alpha = 0.55f), RoundedCornerShape(9.dp))
                .clickable(onClick = onOpenOnlineUsers)
                .padding(horizontal = 8.dp, vertical = 4.dp)
                .testTag(if (totalPendingSyncCount > 0) "offline_queue_banner" else "inline_cloud_diagnostic_banner"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (bannerAccent == MicroStatusError) Icons.Filled.Warning else Icons.Filled.Sync,
                contentDescription = "Diagnostyka chmury",
                tint = bannerAccent,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = inlineSyncDiag.orEmpty(),
                color = TextPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (totalPendingSyncCount > 0) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(bannerAccent.copy(alpha = 0.2f))
                        .border(1.dp, bannerAccent.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                        .testTag("offline_queue_count_badge")
                ) {
                    Text(
                        text = "$totalPendingSyncCount",
                        color = bannerAccent,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .clickable {
                        if (requiresSignInAction) {
                            coroutineScope.launch {
                                performGoogleSignIn(
                                    context = context,
                                    onSuccess = { _, email ->
                                        viewModel.reportAuthDiagnostic(null)
                                        if (!email.isNullOrBlank()) {
                                            viewModel.setUserEmail(email)
                                        }
                                        coroutineScope.launch {
                                            viewModel.restoreVerifiedGoogleSession(
                                                forceTokenRefresh = true,
                                                autoEnterIfLoggedOut = false
                                            )
                                            viewModel.retryCloudSync()
                                        }
                                    },
                                    onError = { err ->
                                        viewModel.reportAuthDiagnostic(err)
                                        onOpenOnlineUsers()
                                    }
                                )
                            }
                        } else {
                            viewModel.retryCloudSync()
                        }
                    }
                    .testTag("inline_cloud_diagnostic_action"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (requiresSignInAction) "POŁĄCZ" else "PONÓW",
                    color = ChromePlatinum,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(SurfaceDarkElevated)
                        .border(1.dp, BorderLight, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun PaczkiTelemetryBeam(viewModel: AppViewModel) {
    val isSyncing by viewModel.isSyncing.collectAsState()
    val cloudConnectionStatus by viewModel.cloudConnectionStatus.collectAsState()
    val telemetryLineColor by animateColorAsState(
        targetValue = when {
            isSyncing -> ChromePlatinum
            cloudConnectionStatus == "LIVE" -> BorderLight
            cloudConnectionStatus == "RECONNECTING" || cloudConnectionStatus == "AUTH_REQUIRED" -> ChromeMuted
            else -> MicroStatusError
        },
        animationSpec = tween(220),
        label = "paczkiTelemetryBeam"
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.5.dp)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        telemetryLineColor.copy(alpha = 0.65f),
                        ChromePlatinum.copy(alpha = 0.45f),
                        telemetryLineColor.copy(alpha = 0.65f),
                        Color.Transparent
                    )
                )
            )
    )
}

@Composable
private fun HeaderActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    active: Boolean,
    activeColor: Color,
    buttonTag: String? = null,
    fillAlpha: Float = 0.16f,
    borderAlpha: Float = 0.68f,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val haptic = LocalHapticFeedback.current
    val pillBg by animateColorAsState(
        targetValue = if (active) activeColor.copy(alpha = fillAlpha) else SurfaceDark,
        animationSpec = tween(180),
        label = "headerActionBg"
    )
    val pillBorder by animateColorAsState(
        targetValue = if (active) activeColor.copy(alpha = borderAlpha) else BorderDark,
        animationSpec = tween(180),
        label = "headerActionBorder"
    )
    val iconTint by animateColorAsState(
        targetValue = if (active) activeColor else TextSecondary,
        animationSpec = tween(180),
        label = "headerActionTint"
    )
    Box(
        modifier = Modifier
            .size(48.dp)
            .tactilePressScale(interactionSource, pressedScale = 0.90f)
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.foundation.LocalIndication.current,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
            .then(if (buttonTag != null) Modifier.testTag(buttonTag) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(pillBg)
                .border(1.dp, pillBorder, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun PaczkiPhoneTabDock(
    items: List<Screen>,
    currentRoute: String,
    isHeaderExpanded: Boolean,
    isWideScreen: Boolean,
    stagingFlow: kotlinx.coroutines.flow.StateFlow<List<com.example.data.StagedItem>>,
    inboundFlow: kotlinx.coroutines.flow.StateFlow<List<com.example.data.PackageModel>>,
    onExpandHeader: () -> Unit,
    onSelectTab: (Screen) -> Unit
) {
    val stagingList by stagingFlow.collectAsState()
    val inboundPackages by inboundFlow.collectAsState()
    val stagingCount = stagingList.size
    val inboundCount = inboundPackages.size

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(HeaderGradient)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AnimatedVisibility(
            visible = !isHeaderExpanded,
            enter = expandHorizontally(tween(160, easing = FastOutSlowInEasing)) +
                fadeIn(tween(130, easing = FastOutSlowInEasing)),
            exit = shrinkHorizontally(tween(130, easing = FastOutSlowInEasing)) +
                fadeOut(tween(100, easing = FastOutLinearInEasing))
        ) {
            IconButton(
                onClick = onExpandHeader,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceDark)
                    .border(1.dp, BorderLight, RoundedCornerShape(12.dp))
                    .testTag("paczki_expand_header_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = "Pokaż nagłówek",
                    tint = ChromePlatinum,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        val tabScrollState = rememberScrollState()
        val activeTabIdx = items.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)

        BoxWithConstraints(
            modifier = Modifier
                .then(
                    if (isWideScreen) Modifier.weight(1f, fill = false).widthIn(max = 780.dp)
                    else Modifier.weight(1f)
                )
        ) {
            val horizontalPad = 8.dp
            val itemGap = 4.dp
            val totalGapWidth = itemGap * (items.size - 1)
            val perTabWidth = ((maxWidth - horizontalPad - totalGapWidth) / items.size).coerceAtLeast(58.dp)
            val useCompactLabel = perTabWidth < 64.dp
            val density = LocalDensity.current
            val canScrollLeft by remember { derivedStateOf { tabScrollState.value > 2 } }
            val canScrollRight by remember { derivedStateOf { tabScrollState.value < tabScrollState.maxValue - 2 } }

            LaunchedEffect(activeTabIdx, maxWidth, perTabWidth) {
                if (!isWideScreen && tabScrollState.maxValue > 0) {
                    val stepPx = with(density) { (perTabWidth + itemGap).toPx() }
                    val viewportPx = with(density) { maxWidth.toPx() }
                    val targetCenterPx = with(density) { (horizontalPad / 2f).toPx() } + activeTabIdx * stepPx + stepPx / 2f
                    val targetScroll = (targetCenterPx - viewportPx / 2f).toInt().coerceIn(0, tabScrollState.maxValue)
                    tabScrollState.animateScrollTo(
                        value = targetScroll,
                        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
                    )
                }
            }

            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp)
                        .uhdGlassSurface(
                            shape = RoundedCornerShape(18.dp),
                            accentColor = AccentCyan.copy(alpha = 0.55f),
                            borderWidth = 1.dp
                        )
                        .then(if (!isWideScreen) Modifier.horizontalScroll(tabScrollState) else Modifier)
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(itemGap),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.forEach { screen ->
                        val isSelected = currentRoute == screen.route
                        val count = when (screen) {
                            Screen.Import -> stagingCount
                            Screen.Database -> inboundCount
                            else -> 0
                        }
                        val bgColor by animateColorAsState(
                            targetValue = if (isSelected) screen.barObsidianColor.copy(alpha = 0.96f) else Color.Transparent,
                            animationSpec = tween(160),
                            label = "tabBg_${screen.route}"
                        )
                        val borderColor by animateColorAsState(
                            targetValue = if (isSelected) screen.accentColor.copy(alpha = 0.88f) else BorderDark.copy(alpha = 0.42f),
                            animationSpec = tween(160),
                            label = "tabBorder_${screen.route}"
                        )
                        val iconTint by animateColorAsState(
                            targetValue = if (isSelected) screen.accentColor else TextMuted,
                            animationSpec = tween(160),
                            label = "tabTint_${screen.route}"
                        )

                        val tabInteraction = remember(screen.route) { MutableInteractionSource() }
                        Box(
                            modifier = Modifier
                                .then(
                                    if (isWideScreen) Modifier.weight(1f)
                                    else Modifier.width(perTabWidth)
                                )
                                .fillMaxHeight()
                                .tactilePressScale(tabInteraction, pressedScale = 0.96f)
                                .clip(RoundedCornerShape(13.dp))
                                .background(bgColor)
                                .border(BorderStroke(if (isSelected) 1.25.dp else 0.75.dp, borderColor), RoundedCornerShape(13.dp))
                                .clickable(
                                    interactionSource = tabInteraction,
                                    indication = androidx.compose.foundation.LocalIndication.current
                                ) { onSelectTab(screen) }
                                .padding(horizontal = 3.dp)
                                .testTag("paczki_tab_${screen.route}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(46.dp)
                                        .height(22.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = screen.icon,
                                        contentDescription = screen.title,
                                        tint = iconTint,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    if (count > 0) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .background(
                                                    if (isSelected) screen.accentColor else SurfaceCardHighlight,
                                                    RoundedCornerShape(5.dp)
                                                )
                                                .border(
                                                    0.75.dp,
                                                    if (isSelected) screen.accentColor else BorderLight,
                                                    RoundedCornerShape(5.dp)
                                                )
                                                .padding(horizontal = 3.5.dp, vertical = 0.5.dp)
                                        ) {
                                            Text(
                                                text = if (count > 99) "99+" else "$count",
                                                color = if (isSelected) OnNeonInk else TextPrimary,
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 8.5.sp,
                                                lineHeight = 9.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = screen.title,
                                    color = if (isSelected) TextPrimary else TextSecondary,
                                    fontSize = if (useCompactLabel) 10.sp else 11.sp,
                                    lineHeight = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    letterSpacing = 0.1.sp,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                TabUnderlineBar(
                                    screen = screen,
                                    isSelected = isSelected,
                                    maxWidth = 34.dp,
                                    maxHeight = 3.5.dp,
                                    inactiveWidthRatio = 20f / 34f,
                                    inactiveHeightRatio = 2.5f / 3.5f
                                )
                            }
                        }
                    }
                }
                if (!isWideScreen && canScrollLeft) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .width(18.dp)
                            .height(62.dp)
                            .clip(RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(DarkBackground.copy(alpha = 0.85f), Color.Transparent)
                                )
                            )
                    )
                }
                if (!isWideScreen && canScrollRight) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .width(18.dp)
                            .height(62.dp)
                            .clip(RoundedCornerShape(topEnd = 14.dp, bottomEnd = 14.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color.Transparent, DarkBackground.copy(alpha = 0.85f))
                                )
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun TabUnderlineBar(
    screen: Screen,
    isSelected: Boolean,
    maxWidth: androidx.compose.ui.unit.Dp,
    maxHeight: androidx.compose.ui.unit.Dp,
    inactiveWidthRatio: Float,
    inactiveHeightRatio: Float
) {
    val barEasing = remember { CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f) }
    val widthScale by animateFloatAsState(
        targetValue = if (isSelected) 1f else inactiveWidthRatio,
        animationSpec = tween(150, easing = barEasing),
        label = "barW_${screen.route}"
    )
    val heightScale by animateFloatAsState(
        targetValue = if (isSelected) 1f else inactiveHeightRatio,
        animationSpec = tween(150, easing = barEasing),
        label = "barH_${screen.route}"
    )
    val barColors = remember(screen, isSelected) {
        if (isSelected) {
            listOf(
                screen.barObsidianColor,
                screen.barGraphiteColor,
                screen.accentColor,
                screen.barGleamColor,
                screen.accentColor,
                screen.barGraphiteColor,
                screen.barObsidianColor
            )
        } else {
            listOf(
                screen.barObsidianColor,
                screen.barGraphiteColor,
                screen.accentColor.copy(alpha = 0.65f),
                screen.barGraphiteColor,
                screen.barObsidianColor
            )
        }
    }
    Box(
        modifier = Modifier
            .width(maxWidth)
            .height(maxHeight)
            .drawWithCache {
                val glowAlpha = if (isSelected) 0.38f else 0.14f
                val edgeAlpha = if (isSelected) 0.12f else 0.04f
                val haloBrush = Brush.radialGradient(
                    colors = listOf(
                        screen.accentColor.copy(alpha = glowAlpha),
                        screen.barGraphiteColor.copy(alpha = edgeAlpha),
                        Color.Transparent
                    ),
                    center = Offset(size.width / 2f, size.height / 2f),
                    radius = (size.width * 0.85f).coerceAtLeast(1f)
                )
                val barBrush = Brush.horizontalGradient(colors = barColors)
                val haloPadX = 7.dp.toPx()
                val haloPadY = 4.dp.toPx()
                val haloRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx())
                val barRadius = CornerRadius(size.height / 2f, size.height / 2f)
                val rimColor = if (isSelected) screen.barGraphiteColor else screen.barObsidianColor
                val rimStroke = androidx.compose.ui.graphics.drawscope.Stroke(width = 0.5.dp.toPx())

                onDrawBehind {
                    scale(scaleX = widthScale, scaleY = heightScale, pivot = center) {
                        drawRoundRect(
                            brush = haloBrush,
                            topLeft = Offset(-haloPadX, -haloPadY),
                            size = Size(size.width + haloPadX * 2f, size.height + haloPadY * 2f),
                            cornerRadius = haloRadius
                        )
                        drawRoundRect(
                            brush = barBrush,
                            cornerRadius = barRadius
                        )
                        drawRoundRect(
                            color = rimColor,
                            cornerRadius = barRadius,
                            style = rimStroke
                        )
                    }
                }
            }
    )
}
