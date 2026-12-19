package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.kapikluska.kf5f.R
import com.example.ui.components.AuditVisualSection
import com.example.ui.components.DetailedNetworkAndSnapshotCard
import com.example.ui.components.HudReticleCornerOverlay
import com.example.ui.components.MultiUserPresenceListCard
import com.example.ui.components.ProcessingHUDIndicator
import com.example.ui.components.ShiftSectorDonutChart
import com.example.ui.components.pulseGlowBorder
import com.example.ui.components.pulseLoading
import com.example.ui.components.shimmerLoading
import com.example.ui.components.tactilePressScale
import com.example.ui.components.uhdGlassSurface
import com.example.ui.theme.*
import com.example.viewmodel.AppViewModel
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SummaryTab(viewModel: AppViewModel) {
    val inboundPackages by viewModel.inboundPackages.collectAsState()
    val historyPackages by viewModel.historyPackages.collectAsState()
    val isGeneratingAuditPdf by viewModel.isGeneratingAuditPdf.collectAsState()
    val isSendingReportEmail by viewModel.isSendingReportEmail.collectAsState()

    val activeUser by viewModel.activeUser.collectAsState()
    val isNetworkOnline by viewModel.isNetworkOnline.collectAsState()
    val cloudConnectionStatus by viewModel.cloudConnectionStatus.collectAsState()
    val cloudDiagnosticError by viewModel.cloudDiagnosticError.collectAsState()
    val cloudAuthScope = rememberCoroutineScope()

    val totalPackages = remember(inboundPackages, historyPackages) { inboundPackages.size + historyPackages.size }
    val totalInboundWeight = remember(inboundPackages) { inboundPackages.sumOf { it.weight ?: 0.0 } }
    val totalHistoryWeight = remember(historyPackages) { historyPackages.sumOf { it.weight ?: 0.0 } }
    val totalInboundColli = remember(inboundPackages) { inboundPackages.sumOf { it.colli ?: 1 } }
    val totalHistoryColli = remember(historyPackages) { historyPackages.sumOf { it.colli ?: 1 } }
    val totalAllColli = remember(totalInboundColli, totalHistoryColli) { totalInboundColli + totalHistoryColli }
    val dispatchRate = remember(totalPackages, historyPackages) {
        if (totalPackages > 0) (historyPackages.size.toFloat() / totalPackages.toFloat()) * 100f else 0f
    }
    val sectorGroups = remember(historyPackages) { historyPackages.groupBy { it.dest } }

    val isAdmin by viewModel.isAdminState.collectAsState()
    val userEmail by viewModel.userEmail.collectAsState()
    val imapUserVal by viewModel.imapUser.collectAsState()

    val context = LocalContext.current
    var jsonImportText by remember { mutableStateOf("") }
    var showImportModal by remember { mutableStateOf(false) }
    var showDecryptedCodeModal by remember { mutableStateOf(false) }
    var showOptionsPanel by remember { mutableStateOf(false) }
    var showAuditLogModal by remember { mutableStateOf(false) }
    var showSummaryUsersDialog by remember { mutableStateOf(false) }
    var showWipeAllConfirm by remember { mutableStateOf(false) }
    var newAllowedUserName by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("summary_list"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item(key = "summary_hero") {
            // Command Center Hero Banner (Ultra-HD Optical Framing)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(142.dp)
                    .uhdGlassSurface(
                        shape = RoundedCornerShape(18.dp),
                        accentColor = ChromePlatinum,
                        highlighted = true
                    )
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_wms_hero_banner_1790634552699),
                    contentDescription = "WMS Command Center",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    DarkBackground.copy(alpha = 0.12f),
                                    DarkBackground.copy(alpha = 0.62f),
                                    DarkBackground.copy(alpha = 0.95f)
                                )
                            )
                        )
                )
                HudReticleCornerOverlay(
                    accentColor = SegmentCoral,
                    cornerLength = 14.dp,
                    strokeWidth = 1.6.dp,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                "KAPITAN KLUSKA WMS",
                                color = TextPrimary,
                                fontFamily = SpaceGroteskFontFamily,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                "Centrala Danych & Analityka Magazynowa",
                                color = ChromeSilver,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .background(SegmentCoral.copy(alpha = 0.16f), RoundedCornerShape(6.dp))
                                .border(1.dp, SegmentCoral.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                "ENGINE V10",
                                color = SegmentCoral,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        item(key = "summary_network") {
            val networkTransportInfo by viewModel.networkTransportInfo.collectAsState()
            val realtimeStreamsHealth by viewModel.realtimeStreamsHealth.collectAsState()
            val pendingLocalPackageSyncCount by viewModel.pendingLocalPackageSyncCount.collectAsState()
            val pendingAtypicalCount by viewModel.atypicalViewModel.pendingCount.collectAsState()
            val activeUsersCount by viewModel.activeUsersCount.collectAsState()

            Text(
                "Analityka i Diagnostyka Engine",
                color = TextPrimary,
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))

            val summaryNeedsAuthRecovery = com.example.ui.components.hasAuthOrPermissionDiagnostic(
                cloudConnectionStatus = cloudConnectionStatus,
                hasActiveDeviceSession = com.example.data.DeviceAuthManager.isDeviceSessionActive(),
                diagnostic = cloudDiagnosticError
            )
            DetailedNetworkAndSnapshotCard(
                transportInfo = networkTransportInfo,
                cloudConnectionStatus = cloudConnectionStatus,
                streams = realtimeStreamsHealth,
                activeDbName = viewModel.getActiveFirestoreDatabaseName(),
                authDiagnostic = com.example.data.DeviceAuthManager.currentDiagnosticLabel(),
                pendingPackagesCount = pendingLocalPackageSyncCount,
                pendingAtypicalCount = pendingAtypicalCount,
                activeUsersCount = if (cloudConnectionStatus == "LIVE" && isNetworkOnline) activeUsersCount else 0,
                cloudDiagnosticError = cloudDiagnosticError,
                onRefreshSync = {
                    viewModel.retryCloudSync()
                    Toast.makeText(context, "Ponowiono synchronizację z Firebase", Toast.LENGTH_SHORT).show()
                },
                onOpenMultiUserDialog = { showSummaryUsersDialog = true },
                onGoogleSignIn = if (summaryNeedsAuthRecovery) {
                    {
                        cloudAuthScope.launch {
                            performGoogleSignIn(
                                context = context,
                                onSuccess = { _, email ->
                                    viewModel.reportAuthDiagnostic(null)
                                    if (!email.isNullOrBlank()) viewModel.setUserEmail(email)
                                    viewModel.enterWorkspaceWithVerifiedGoogle()
                                },
                                onError = { msg ->
                                    viewModel.reportAuthDiagnostic(msg)
                                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                }
                            )
                        }
                    }
                } else null,
                onBrowserGoogleSignIn = if (summaryNeedsAuthRecovery) {
                    {
                        cloudAuthScope.launch {
                            performBrowserGoogleSignIn(
                                context = context,
                                onSuccess = { _, email ->
                                    viewModel.reportAuthDiagnostic(null)
                                    if (!email.isNullOrBlank()) viewModel.setUserEmail(email)
                                    viewModel.enterWorkspaceWithVerifiedGoogle()
                                },
                                onError = { msg ->
                                    viewModel.reportAuthDiagnostic(msg)
                                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                }
                            )
                        }
                    }
                } else null,
                compactMode = false,
                modifier = Modifier.testTag("network_detail_card")
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        item(key = "summary_options") {
            // PANEL OPCJI I USTAWIEŃ
            val isTestingGeminiKey by viewModel.isTestingGeminiKey.collectAsState()
            val geminiTestResult by viewModel.geminiTestResult.collectAsState()
            val openAiKey by viewModel.openAiKey.collectAsState()
            val isTestingOpenAiKey by viewModel.isTestingOpenAiKey.collectAsState()
            val openAiTestResult by viewModel.openAiTestResult.collectAsState()
            val voiceMode by viewModel.voiceMode.collectAsState()
            val ttsMode by viewModel.ttsMode.collectAsState()
            val audioEnabled by viewModel.audioEnabled.collectAsState()
            val multiColliStepByStep by viewModel.multiColliStepByStep.collectAsState()
            val allowOpenAiVision by viewModel.allowOpenAiVisionFallback.collectAsState()
            val pendingLocalPackageSyncCount by viewModel.pendingLocalPackageSyncCount.collectAsState()
            val packageSyncStatus by viewModel.packageSyncStatus.collectAsState()
            val activeUsersCount by viewModel.activeUsersCount.collectAsState()
            var showOptionalOpenAi by remember { mutableStateOf(false) }

            val optionsBtnBg = if (showOptionsPanel) ChromePlatinum else SurfaceInput
            val optionsBtnText = if (showOptionsPanel) OnNeonInk else ChromePlatinum
            val optionsHeaderInteraction = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .uhdGlassSurface(
                        shape = RoundedCornerShape(16.dp),
                        accentColor = ChromeSilver,
                        highlighted = showOptionsPanel
                    )
                    .padding(14.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .tactilePressScale(optionsHeaderInteraction, pressedScale = 0.985f)
                            .clickable(
                                interactionSource = optionsHeaderInteraction,
                                indication = LocalIndication.current
                            ) { showOptionsPanel = !showOptionsPanel },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Settings, "Opcje", tint = ChromePlatinum, modifier = Modifier.size(20.dp))
                            Text(
                                "PANEL OPCJI I USTAWIEŃ",
                                color = TextPrimary,
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                letterSpacing = 0.4.sp
                            )
                        }

                        Button(
                            onClick = { showOptionsPanel = !showOptionsPanel },
                            colors = ButtonDefaults.buttonColors(containerColor = optionsBtnBg),
                            border = if (showOptionsPanel) null else BorderStroke(1.dp, BorderLight),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(
                                if (showOptionsPanel) "UKRYJ OPCJE" else "POKAŻ OPCJE",
                                color = optionsBtnText,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = if (showOptionsPanel) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = null,
                                tint = optionsBtnText,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    AnimatedVisibility(visible = showOptionsPanel) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            HorizontalDivider(color = BorderDark, thickness = 1.dp)

                            val hasWorkspaceAccess = isAdmin || cloudConnectionStatus == "LIVE" || !userEmail.isNullOrBlank()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(SurfaceInput, RoundedCornerShape(10.dp))
                                    .border(
                                        1.dp,
                                        if (hasWorkspaceAccess) BorderLight else MicroStatusWarning.copy(alpha = 0.55f),
                                        RoundedCornerShape(10.dp)
                                    )
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        if (hasWorkspaceAccess) Icons.Filled.Security else Icons.Filled.Warning,
                                        contentDescription = "Status",
                                        tint = if (hasWorkspaceAccess) ChromePlatinum else MicroStatusWarning,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column {
                                        Text(
                                            if (hasWorkspaceAccess) "PEŁNY DOSTĘP WIELOURZĄDZENIOWY (GOOGLE)" else "SESJA LOKALNA / POŁĄCZ CHMURĘ",
                                            color = if (hasWorkspaceAccess) ChromePlatinum else MicroStatusWarning,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            if (hasWorkspaceAccess) "Autoryzacja konta Google aktywna dla wszystkich modułów" else "Połącz konto Google, aby zsynchronizować dane w czasie rzeczywistym",
                                            color = TextSecondary,
                                            fontSize = 9.5.sp
                                        )
                                    }
                                }

                                if (!hasWorkspaceAccess) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                        horizontalAlignment = Alignment.End
                                    ) {
                                        Button(
                                            onClick = {
                                                cloudAuthScope.launch {
                                                    performGoogleSignIn(
                                                        context = context,
                                                        onSuccess = { _, email ->
                                                            if (!email.isNullOrBlank()) {
                                                                viewModel.setUserEmail(email)
                                                            }
                                                            viewModel.enterWorkspaceWithVerifiedGoogle()
                                                        },
                                                        onError = { msg ->
                                                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                                        }
                                                    )
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = ChromePlatinum),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.height(48.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                        ) {
                                            Text("POŁĄCZ GOOGLE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = OnNeonInk)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                cloudAuthScope.launch {
                                                    performBrowserGoogleSignIn(
                                                        context = context,
                                                        onSuccess = { _, email ->
                                                            if (!email.isNullOrBlank()) {
                                                                viewModel.setUserEmail(email)
                                                            }
                                                            viewModel.enterWorkspaceWithVerifiedGoogle()
                                                        },
                                                        onError = { msg ->
                                                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                                        }
                                                    )
                                                }
                                            },
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, BorderLight),
                                            colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceVariantDark),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("summary_admin_browser_google_button"),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text("PRZEGLĄDARKA", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = ChromePlatinum)
                                        }
                                    }
                                }
                            }

                            val imapPassVal by viewModel.imapPassword.collectAsState()
                            val imapHostVal by viewModel.imapHost.collectAsState()
                            val imapPortVal by viewModel.imapPort.collectAsState()
                            val imapFilterVal by viewModel.imapSubjectFilter.collectAsState()
                            val isTestingImap by viewModel.isTestingImap.collectAsState()
                            val imapTestResult by viewModel.imapTestResult.collectAsState()

                            var emailInputState by remember { mutableStateOf(userEmail ?: imapUserVal) }
                            var imapPassState by remember { mutableStateOf(imapPassVal) }
                            var imapHostState by remember { mutableStateOf(imapHostVal) }
                            var imapPortState by remember { mutableStateOf(imapPortVal.toString()) }
                            var imapFilterState by remember { mutableStateOf(imapFilterVal) }
                            var showImapPassword by remember { mutableStateOf(false) }

                            var lastSyncedEmail by remember { mutableStateOf(userEmail ?: imapUserVal) }
                            var lastSyncedPass by remember { mutableStateOf(imapPassVal) }
                            var lastSyncedHost by remember { mutableStateOf(imapHostVal) }
                            var lastSyncedPort by remember { mutableStateOf(imapPortVal.toString()) }
                            var lastSyncedFilter by remember { mutableStateOf(imapFilterVal) }

                            LaunchedEffect(userEmail, imapUserVal) {
                                val next = userEmail ?: imapUserVal
                                if (emailInputState.isBlank() || emailInputState == lastSyncedEmail) {
                                    emailInputState = next
                                }
                                lastSyncedEmail = next
                            }
                            LaunchedEffect(imapPassVal) {
                                if (imapPassState.isBlank() || imapPassState == lastSyncedPass) {
                                    imapPassState = imapPassVal
                                }
                                lastSyncedPass = imapPassVal
                            }
                            LaunchedEffect(imapHostVal) {
                                if (imapHostState.isBlank() || imapHostState == lastSyncedHost) {
                                    imapHostState = imapHostVal
                                }
                                lastSyncedHost = imapHostVal
                            }
                            LaunchedEffect(imapPortVal) {
                                val nextPort = imapPortVal.toString()
                                if (imapPortState.isBlank() || imapPortState == lastSyncedPort) {
                                    imapPortState = nextPort
                                }
                                lastSyncedPort = nextPort
                            }
                            LaunchedEffect(imapFilterVal) {
                                if (imapFilterState.isBlank() || imapFilterState == lastSyncedFilter) {
                                    imapFilterState = imapFilterVal
                                }
                                lastSyncedFilter = imapFilterVal
                            }

                            Text("PROFIL OPERATORA I CHMURA", color = ChromeSilver, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(SurfaceInput, RoundedCornerShape(12.dp))
                                    .border(1.dp, BorderDark, RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    var operatorInputDraft by remember { mutableStateOf(activeUser) }
                                    LaunchedEffect(activeUser) {
                                        if (operatorInputDraft.trim() != activeUser) {
                                            operatorInputDraft = activeUser
                                        }
                                    }
                                    OutlinedTextField(
                                        value = operatorInputDraft,
                                        onValueChange = { next ->
                                            operatorInputDraft = next
                                            if (next.trim().isNotBlank()) {
                                                viewModel.setActiveUser(next)
                                            }
                                        },
                                        label = { Text("ID Operatora / Magazyniera", color = ChromeSilver, fontSize = 11.sp) },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f).height(58.dp),
                                        textStyle = LocalTextStyle.current.copy(color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = TextPrimary,
                                            unfocusedTextColor = TextPrimary,
                                            focusedBorderColor = ChromePlatinum,
                                            unfocusedBorderColor = BorderDark,
                                            focusedContainerColor = SurfaceDark,
                                            unfocusedContainerColor = SurfaceDark
                                        )
                                    )

                                    val statusDotColor = when (cloudConnectionStatus) {
                                        "LIVE" -> MicroStatusLive
                                        "RECONNECTING", "AUTH_REQUIRED" -> MicroStatusWarning
                                        else -> MicroStatusError
                                    }
                                    val statusLabel = when (cloudConnectionStatus) {
                                        "LIVE" -> "ONLINE • LIVE"
                                        "NO_NETWORK" -> "OFFLINE (BRAK SIECI)"
                                        "RECONNECTING" -> "ŁĄCZENIE..."
                                        "AUTH_REQUIRED" -> "AKTYWUJ CHMURĘ"
                                        else -> "OFFLINE (LOKALNIE)"
                                    }
                                    val displayOnline = if (cloudConnectionStatus == "LIVE" && isNetworkOnline) activeUsersCount else 0
                                    Button(
                                        onClick = {
                                            if (cloudConnectionStatus == "AUTH_REQUIRED" && isNetworkOnline) {
                                                cloudAuthScope.launch {
                                                    performGoogleSignIn(
                                                        context = context,
                                                        onSuccess = { _, email ->
                                                            if (!email.isNullOrBlank()) {
                                                                viewModel.setUserEmail(email)
                                                            }
                                                            viewModel.enterWorkspaceWithVerifiedGoogle()
                                                        },
                                                        onError = { msg ->
                                                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                                        }
                                                    )
                                                }
                                            } else if (cloudConnectionStatus == "RECONNECTING" && isNetworkOnline) {
                                                viewModel.retryCloudSync()
                                                Toast.makeText(context, "Ponowiono synchronizację z Firebase", Toast.LENGTH_SHORT).show()
                                            } else {
                                                viewModel.toggleCloudOnlineMode()
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = SurfaceDark
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .border(1.dp, BorderLight, RoundedCornerShape(10.dp))
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(6.dp)
                                                        .background(statusDotColor, CircleShape)
                                                )
                                                Text(
                                                    statusLabel,
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = TextPrimary,
                                                    maxLines = 1
                                                )
                                            }
                                            Text("Online: $displayOnline", fontSize = 9.5.sp, color = TextSecondary, maxLines = 1)
                                        }
                                    }
                                }

                                if (pendingLocalPackageSyncCount > 0 || packageSyncStatus != "Gotowe") {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(SurfaceInput)
                                            .border(1.dp, BorderDark, RoundedCornerShape(8.dp))
                                            .padding(horizontal = 10.dp, vertical = 7.dp)
                                    ) {
                                        Text(
                                            text = "PACZKI • OCZEKUJĄCE LOKALNIE: $pendingLocalPackageSyncCount",
                                            color = if (pendingLocalPackageSyncCount > 0) MicroStatusWarning else ChromePlatinum,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = packageSyncStatus,
                                            color = TextSecondary,
                                            fontSize = 9.sp
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Instancja bazy: ${viewModel.getActiveFirestoreDatabaseName()}",
                                                color = TextSecondary,
                                                fontSize = 9.sp
                                            )
                                            TextButton(
                                                onClick = {
                                                    viewModel.retryCloudSync()
                                                    Toast.makeText(context, "Ponowiono synchronizację z Firebase", Toast.LENGTH_SHORT).show()
                                                },
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            ) {
                                                Text("PONÓW SYNCHRONIZACJĘ", color = ChromePlatinum, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = emailInputState,
                                        onValueChange = { emailInputState = it },
                                        label = { Text("Adres E-mail / Raporty", color = TextSecondary, fontSize = 11.sp) },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = TextPrimary,
                                            unfocusedTextColor = TextPrimary,
                                            focusedBorderColor = BorderSpecular,
                                            unfocusedBorderColor = BorderDark,
                                            focusedContainerColor = SurfaceDark,
                                            unfocusedContainerColor = SurfaceDark
                                        )
                                    )

                                    Button(
                                        onClick = {
                                            val mail = emailInputState.trim().ifBlank { null }
                                            viewModel.setUserEmail(mail)
                                            if (mail != null) {
                                                viewModel.saveImapConfig(
                                                    host = imapHostState.trim().ifBlank { "imap.gmail.com" },
                                                    port = imapPortState.toIntOrNull() ?: 993,
                                                    user = mail,
                                                    pass = imapPassState.trim(),
                                                    filter = imapFilterState.trim()
                                                )
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = ChromePlatinum),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text("ZAPISZ", color = OnNeonInk, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Button(
                                    onClick = { viewModel.logout() },
                                    colors = ButtonDefaults.buttonColors(containerColor = MicroStatusError.copy(alpha = 0.14f)),
                                    border = BorderStroke(1.dp, MicroStatusError.copy(alpha = 0.65f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Icon(Icons.Filled.Sync, contentDescription = null, tint = MicroStatusError, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("WYLOGUJ / PRZEŁĄCZ OPERATORA", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                }
                            }

                            Text("KONFIGURACJA POCZTY E-MAIL (IMAP / GMAIL / RAPORTY)", color = ChromeSilver, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(SurfaceInput, RoundedCornerShape(12.dp))
                                    .border(1.dp, BorderDark, RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = imapPassState,
                                    onValueChange = { imapPassState = it },
                                    label = { Text("Hasło aplikacji Gmail / Hasło Poczty", color = TextSecondary, fontSize = 11.sp) },
                                    singleLine = true,
                                    visualTransformation = if (showImapPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                    trailingIcon = {
                                        IconButton(onClick = { showImapPassword = !showImapPassword }) {
                                            Icon(
                                                imageVector = if (showImapPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                                contentDescription = "Pokaż hasło",
                                                tint = TextSecondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary,
                                        focusedBorderColor = ChromePlatinum,
                                        unfocusedBorderColor = BorderDark,
                                        focusedContainerColor = SurfaceDark,
                                        unfocusedContainerColor = SurfaceDark
                                    )
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = imapHostState,
                                        onValueChange = { imapHostState = it },
                                        label = { Text("Serwer IMAP", color = TextSecondary, fontSize = 10.5.sp) },
                                        singleLine = true,
                                        modifier = Modifier.weight(2f),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = TextPrimary,
                                            unfocusedTextColor = TextPrimary,
                                            focusedBorderColor = BorderSpecular,
                                            unfocusedBorderColor = BorderDark,
                                            focusedContainerColor = SurfaceDark,
                                            unfocusedContainerColor = SurfaceDark
                                        )
                                    )

                                    OutlinedTextField(
                                        value = imapPortState,
                                        onValueChange = { imapPortState = it },
                                        label = { Text("Port", color = TextSecondary, fontSize = 10.5.sp) },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = TextPrimary,
                                            unfocusedTextColor = TextPrimary,
                                            focusedBorderColor = BorderSpecular,
                                            unfocusedBorderColor = BorderDark,
                                            focusedContainerColor = SurfaceDark,
                                            unfocusedContainerColor = SurfaceDark
                                        )
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            viewModel.saveImapConfig(
                                                host = imapHostState.trim().ifBlank { "imap.gmail.com" },
                                                port = imapPortState.toIntOrNull() ?: 993,
                                                user = emailInputState.trim(),
                                                pass = imapPassState.trim(),
                                                filter = imapFilterState.trim()
                                            )
                                            viewModel.testImapConnection()
                                        },
                                        enabled = !isTestingImap,
                                        colors = ButtonDefaults.buttonColors(containerColor = SurfaceVariantDark),
                                        border = BorderStroke(1.dp, BorderLight),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        if (isTestingImap) {
                                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = ChromePlatinum, strokeWidth = 2.dp)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("ŁĄCZENIE...", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ChromePlatinum)
                                        } else {
                                            Icon(Icons.Filled.Bolt, contentDescription = null, tint = ChromePlatinum, modifier = Modifier.size(15.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("TESTUJ POCZTĘ", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = ChromePlatinum)
                                        }
                                    }

                                    Button(
                                        onClick = {
                                            viewModel.saveImapConfig(
                                                host = imapHostState.trim().ifBlank { "imap.gmail.com" },
                                                port = imapPortState.toIntOrNull() ?: 993,
                                                user = emailInputState.trim(),
                                                pass = imapPassState.trim(),
                                                filter = imapFilterState.trim()
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = ChromePlatinum),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Icon(Icons.Filled.Save, contentDescription = null, tint = OnNeonInk, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("ZAPISZ POCZTĘ", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = OnNeonInk)
                                    }
                                }

                                if (imapTestResult != null) {
                                    Text(
                                        text = imapTestResult!!,
                                        color = if (imapTestResult!!.contains("🟢")) MicroStatusLive else MicroStatusError,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("SILNIK AI & OCR ZE ZDJĘĆ", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(SegmentEmerald.copy(alpha = 0.14f))
                                        .border(1.dp, SegmentEmerald.copy(alpha = 0.58f), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "DARMOWE • BEZ KLUCZA",
                                        color = SegmentEmerald,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(SurfaceInput, RoundedCornerShape(12.dp))
                                    .border(1.dp, BorderDark, RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Wbudowany Gemini (gemini-helium + szybki fallback gemini-3.5-flash-lite) działa automatycznie w chmurze Firebase z App Check — bez wpisywania i kopiowania kluczy między telefonami. Przy nieczytelnym zdjęciu uruchamia się dokładny odczyt w tle, a bez zasięgu działa lokalny OCR i skaner ML Kit.",
                                    color = TextSecondary,
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp
                                )

                                Button(
                                    onClick = { viewModel.testGeminiKey() },
                                    enabled = !isTestingGeminiKey,
                                    colors = ButtonDefaults.buttonColors(containerColor = ChromePlatinum),
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    if (isTestingGeminiKey) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = OnNeonInk, strokeWidth = 2.dp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("TESTOWANIE FIREBASE AI...", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = OnNeonInk)
                                    } else {
                                        Icon(Icons.Filled.Bolt, contentDescription = null, tint = OnNeonInk, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text("TESTUJ POŁĄCZENIE GEMINI (FIREBASE AI)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = OnNeonInk)
                                    }
                                }

                                if (geminiTestResult != null) {
                                    Text(
                                        text = geminiTestResult!!,
                                        color = if (geminiTestResult!!.contains("🟢")) MicroStatusLive else MicroStatusError,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                            }

                            // Active Free Engine Summary + Voice Test
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SurfaceInput)
                                    .border(BorderStroke(1.dp, BorderDark), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = SegmentEmerald, modifier = Modifier.size(16.dp))
                                Text(
                                    text = if (allowOpenAiVision && openAiKey.isNotBlank())
                                        "Aktywne: Firebase AI Logic (Gemini) + ML Kit + System TTS + opcj. OpenAI"
                                    else
                                        "Aktywne (darmowe): Firebase AI Logic (Gemini) + ML Kit + Systemowy TTS PL",
                                    color = ChromePlatinum,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Button(
                                onClick = {
                                    val testPhrase = if (ttsMode.equals("ONLINE", ignoreCase = true) && openAiKey.isNotBlank()) {
                                        "Test głosu online zakończony pomyślnie"
                                    } else {
                                        "Systemowy głos Android TTS działa prawidłowo"
                                    }
                                    viewModel.speak(testPhrase)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SurfaceVariantDark),
                                border = BorderStroke(1.dp, BorderLight),
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = SegmentEmerald, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("TEST GŁOSU TTS (PL)", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            // Optional External Key Section (collapsed by default — not required)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SurfaceInput)
                                    .border(1.dp, BorderDark, RoundedCornerShape(12.dp))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .clickable { showOptionalOpenAi = !showOptionalOpenAi }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "OPCJONALNE ROZSZERZENIA (WŁASNY KLUCZ OPENAI)",
                                            color = TextSecondary,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (openAiKey.isNotBlank()) "Skonfigurowano własny klucz opcjonalny" else "Niewymagane — aplikacja działa w pełni na darmowych usługach",
                                            color = TextMuted,
                                            fontSize = 9.5.sp
                                        )
                                    }
                                    Text(
                                        text = if (showOptionalOpenAi) "UKRYJ" else "OPCJONALNE",
                                        color = ChromeSilver,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                AnimatedVisibility(visible = showOptionalOpenAi) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = openAiKey,
                                            onValueChange = { viewModel.setOpenAiKey(it) },
                                            label = { Text("Opcjonalny klucz OpenAI API (płatny, własne konto)", color = TextSecondary, fontSize = 11.sp) },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedTextColor = TextPrimary,
                                                unfocusedTextColor = TextPrimary,
                                                disabledTextColor = TextSecondary,
                                                focusedBorderColor = BorderSpecular,
                                                unfocusedBorderColor = BorderDark,
                                                disabledBorderColor = BorderDark
                                            )
                                        )

                                        Button(
                                            onClick = { viewModel.testOpenAiKey() },
                                            enabled = !isTestingOpenAiKey,
                                            colors = ButtonDefaults.buttonColors(containerColor = SurfaceVariantDark),
                                            border = BorderStroke(1.dp, BorderSpecular),
                                            modifier = Modifier.fillMaxWidth().height(48.dp),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            if (isTestingOpenAiKey) {
                                                CircularProgressIndicator(modifier = Modifier.size(16.dp), color = TextPrimary, strokeWidth = 2.dp)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("TESTOWANIE...", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                            } else {
                                                Icon(Icons.Filled.Bolt, contentDescription = null, tint = ChromeSilver, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(5.dp))
                                                Text("TESTUJ OPCJONALNE OPENAI API", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                            }
                                        }

                                        if (openAiTestResult != null) {
                                            Text(
                                                text = openAiTestResult!!,
                                                color = if (openAiTestResult!!.contains("🟢")) MicroStatusLive else MicroStatusError,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(SurfaceDark)
                                                .border(
                                                    1.dp,
                                                    if (allowOpenAiVision) ChromePlatinum else BorderDark,
                                                    RoundedCornerShape(10.dp)
                                                )
                                                .clickable { viewModel.setAllowOpenAiVisionFallback(!allowOpenAiVision) }
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                                Text(
                                                    text = "ZAPASOWY OCR OPENAI VISION",
                                                    color = if (allowOpenAiVision) ChromePlatinum else TextPrimary,
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = if (allowOpenAiVision)
                                                        "WŁĄCZONY: przy braku wyniku Gemini zdjęcia etykiet mogą być wysłane do OpenAI."
                                                    else
                                                        "WYŁĄCZONY (domyślnie): tylko darmowy Gemini + lokalny ML Kit.",
                                                    color = TextSecondary,
                                                    fontSize = 9.5.sp,
                                                    lineHeight = 13.sp
                                                )
                                            }
                                            Switch(
                                                checked = allowOpenAiVision,
                                                onCheckedChange = { viewModel.setAllowOpenAiVisionFallback(it) },
                                                colors = kapiSwitchColors()
                                            )
                                        }
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    viewModel.saveSettings()
                                    Toast.makeText(context, "Zapisano ustawienia (Gemini + ML Kit + TTS działają bez klucza)", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ChromePlatinum),
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Filled.Save, contentDescription = null, tint = OnNeonInk, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("ZAPISZ USTAWIENIA", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = OnNeonInk)
                            }

                            Text("DŹWIĘKI, SYGNAŁY BEEP I POWIADOMIENIA GŁOSOWE", color = TextPrimary, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.toggleAudio() },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (audioEnabled) ChromePlatinum else SurfaceInput
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .border(1.dp, if (audioEnabled) ChromePlatinum else BorderDark, RoundedCornerShape(10.dp)),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(
                                        imageVector = if (audioEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                        contentDescription = null,
                                        tint = if (audioEnabled) OnNeonInk else TextSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        if (audioEnabled) "WŁ" else "WYŁ",
                                        fontSize = 11.sp,
                                        color = if (audioEnabled) OnNeonInk else TextSecondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Button(
                                    onClick = { viewModel.toggleVoiceMode() },
                                    colors = ButtonDefaults.buttonColors(containerColor = SurfaceInput),
                                    modifier = Modifier
                                        .weight(1.1f)
                                        .height(48.dp)
                                        .border(1.dp, BorderDark, RoundedCornerShape(10.dp)),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Głos: ${if (voiceMode == "long") "PEŁNY" else "KRÓTKI"}", fontSize = 10.5.sp, color = TextPrimary, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = {
                                        val nextMode = when (ttsMode) {
                                            "AUTO" -> "ONLINE"
                                            "ONLINE" -> "OFFLINE"
                                            else -> "AUTO"
                                        }
                                        viewModel.setTtsMode(nextMode)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SurfaceInput),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .border(1.dp, BorderDark, RoundedCornerShape(10.dp)),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("TTS: $ttsMode", fontSize = 10.5.sp, color = TextPrimary, fontWeight = FontWeight.Bold)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.testBeepSuccess() },
                                    colors = ButtonDefaults.buttonColors(containerColor = SurfaceInput),
                                    border = BorderStroke(1.dp, BorderLight),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Filled.Notifications, contentDescription = null, tint = MicroStatusLive, modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("OK", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                }

                                Button(
                                    onClick = { viewModel.testBeepDuplicate() },
                                    colors = ButtonDefaults.buttonColors(containerColor = SurfaceInput),
                                    border = BorderStroke(1.dp, BorderDark),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Filled.Warning, contentDescription = null, tint = MicroStatusWarning, modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("DUPLIKAT", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                }

                                Button(
                                    onClick = { viewModel.testBeepError() },
                                    colors = ButtonDefaults.buttonColors(containerColor = SurfaceInput),
                                    border = BorderStroke(1.dp, MicroStatusError.copy(alpha = 0.55f)),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = MicroStatusError, modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("BŁĄD", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MicroStatusError)
                                }

                                Button(
                                    onClick = {
                                        viewModel.speak("Lektor KapiKluska działa prawidłowo. Skaner i brama gotowe do pracy.")
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SurfaceVariantDark),
                                    border = BorderStroke(1.dp, BorderLight),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1.1f).heightIn(min = 48.dp),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = ChromePlatinum, modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("LEKTOR", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = ChromePlatinum)
                                }
                            }

                            Button(
                                onClick = { viewModel.toggleMultiColliMode() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (multiColliStepByStep) SurfaceVariantDark else SurfaceInput
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .border(1.dp, if (multiColliStepByStep) ChromePlatinum else BorderDark, RoundedCornerShape(10.dp)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (multiColliStepByStep) Icons.Filled.Inventory2 else Icons.Filled.Bolt,
                                        contentDescription = null,
                                        tint = if (multiColliStepByStep) ChromePlatinum else TextSecondary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = if (multiColliStepByStep)
                                            "WIELOPACZKI: KROK PO KROKU (1/N + CAŁOŚĆ OK)"
                                        else
                                            "WIELOPACZKI: 1 SKAN = OD RAZU CAŁOŚĆ",
                                        fontSize = 10.5.sp,
                                        color = if (multiColliStepByStep) ChromePlatinum else TextSecondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Text("WERSJA APLIKACJI", color = ChromeSilver, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(SurfaceInput, RoundedCornerShape(12.dp))
                                    .border(1.dp, BorderDark, RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Zainstalowana: v${com.aistudio.kapikluska.kf5f.BuildConfig.VERSION_NAME} (build ${com.aistudio.kapikluska.kf5f.BuildConfig.VERSION_CODE})",
                                    color = TextPrimary,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Odbieranie aktualizacji z GitHub jest wyłączone. Nowe wersje instaluje się wyłącznie ręcznie.",
                                    color = TextSecondary,
                                    fontSize = 9.5.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text("KONSERWACJA DANYCH I PAMIĘCI PODRĘCZNEJ", color = MicroStatusError, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)

                            OutlinedButton(
                                onClick = { viewModel.refreshAppAndTempCache() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("refresh_temp_cache_button"),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Filled.Sync, contentDescription = "Odśwież cache", tint = ChromeSilver, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("ODŚWIEŻ CACHE TYMCZASOWY (BEZPIECZNE)", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = ChromeSilver)
                            }

                            Button(
                                onClick = { showWipeAllConfirm = true },
                                colors = ButtonDefaults.buttonColors(containerColor = MicroStatusError.copy(alpha = 0.14f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .border(1.dp, MicroStatusError.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                                    .testTag("wipe_all_session_button"),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Filled.Delete, null, tint = MicroStatusError, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("WYCZYŚĆ BAZĘ I BUFOR PRZESYŁEK", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MicroStatusError)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        item(key = "summary_kpi") {
            // KPI Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiCard(
                    title = "W BUFORZE",
                    value = "${inboundPackages.size} ($totalInboundColli)",
                    subtext = "${String.format(Locale.US, "%.1f", totalInboundWeight)} kg",
                    color = ChromePlatinum,
                    modifier = Modifier.weight(1f)
                )

                KpiCard(
                    title = "WYDANE DZIŚ",
                    value = "${historyPackages.size} ($totalHistoryColli)",
                    subtext = "${String.format(Locale.US, "%.1f", totalHistoryWeight)} kg",
                    color = ChromeSilver,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiCard(
                    title = "SUMA PRZESYŁEK",
                    value = "$totalPackages ($totalAllColli)",
                    subtext = "AWB (Paczki)",
                    color = ChromeSilver,
                    modifier = Modifier.weight(1f)
                )

                KpiCard(
                    title = "WSKAŹNIK WYDAŃ",
                    value = "${String.format(Locale.US, "%.0f", dispatchRate)}%",
                    subtext = "Kompletacja shiftu",
                    color = ChromePlatinum,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))
        }

        item(key = "summary_diag") {
            // Diagnostics Panel
            val testResults by viewModel.testResults.collectAsState()
            val isDiagRunning = remember(testResults) { testResults.any { it.status == "RUNNING" } }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .uhdGlassSurface(
                        shape = RoundedCornerShape(16.dp),
                        accentColor = ChromeSilver,
                        highlighted = isDiagRunning
                    )
                    .then(
                        if (isDiagRunning) {
                            Modifier.pulseGlowBorder(
                                isPulsing = true,
                                glowColor = ChromePlatinum,
                                minWidth = 1.dp,
                                maxWidth = 2.4.dp,
                                shape = RoundedCornerShape(16.dp)
                            )
                        } else {
                            Modifier
                        }
                    )
                    .shimmerLoading(isLoading = isDiagRunning)
                    .padding(16.dp)
            ) {
                Column {
                    AnimatedVisibility(visible = isDiagRunning) {
                        Column {
                            ProcessingHUDIndicator(
                                text = "DIAGNOSTYKA MODUŁÓW W TOKU...",
                                detail = "Weryfikacja Room, Firestore, TTS, OCR i parsera",
                                accentColor = ChromePlatinum
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "DIAGNOSTYKA KAPIKLUSKA ENGINE",
                            color = SegmentCoral,
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            letterSpacing = 0.5.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { showAuditLogModal = true },
                                colors = ButtonDefaults.buttonColors(containerColor = SurfaceVariantDark),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .border(1.dp, SegmentCoral.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Filled.History, null, tint = SegmentCoral, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("REJESTR AUDYTU", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            }

                            Button(
                                onClick = { viewModel.runSystemTests() },
                                enabled = !isDiagRunning,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ChromePlatinum,
                                    disabledContainerColor = ChromePlatinum.copy(alpha = 0.6f)
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.Filled.PlayArrow, null, tint = OnNeonInk, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    if (isDiagRunning) "TESTOWANIE..." else "TESTY",
                                    color = OnNeonInk,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (testResults.isEmpty()) {
                        Text(
                            "Kliknij TESTY, aby uruchomić pełną diagnostykę modułów.",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            testResults.forEach { test ->
                                val isRunning = test.status == "RUNNING"
                                val isFail = test.status != "PASS" && !isRunning
                                val badgeColor = when (test.status) {
                                    "PASS" -> SegmentEmerald
                                    "RUNNING" -> SegmentAmber
                                    else -> MicroStatusError
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(SurfaceInput)
                                        .border(
                                            1.dp,
                                            if (isRunning) ChromePlatinum.copy(alpha = 0.55f) else BorderDark,
                                            RoundedCornerShape(10.dp)
                                        )
                                        .shimmerLoading(isLoading = isRunning)
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(test.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        Text(test.detail, color = TextSecondary, fontSize = 10.sp)
                                    }

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (isFail) MicroStatusError.copy(alpha = 0.16f) else SurfaceDarkElevated)
                                            .border(1.dp, if (isFail) MicroStatusError.copy(alpha = 0.5f) else BorderLight, RoundedCornerShape(6.dp))
                                            .pulseLoading(isPulsing = isRunning, minScale = 0.94f, maxScale = 1.06f, durationMillis = 650)
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            test.status,
                                            color = badgeColor,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
        }

        item(key = "summary_donut") {
            // Sector Progress Breakdown Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceDark)
                    .border(1.dp, BorderDark, RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Column {
                    Text(
                        "PODZIAŁ WYDAŃ NA SEKTORY",
                        color = TextPrimary,
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    ShiftSectorDonutChart(
                        sectorCounts = sectorGroups.mapValues { it.value.size },
                        totalIssued = historyPackages.size
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    listOf("PATON", "B25", "B10", "WC").forEach { s ->
                        val count = sectorGroups[s]?.size ?: 0
                        val targetPercent = if (historyPackages.isNotEmpty()) (count.toFloat() / historyPackages.size.toFloat()) else 0f
                        val percent by animateFloatAsState(
                            targetValue = targetPercent,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "sectorProgress_$s"
                        )
                        val sColor = when (s) {
                            "PATON" -> NeonPaton
                            "B25" -> NeonB25
                            "B10" -> NeonB10
                            "WC" -> NeonWc
                            else -> ChromeSilver
                        }

                        Column(modifier = Modifier.padding(vertical = 5.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(s, color = sColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text(
                                    "$count paczek",
                                    color = TextPrimary,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            LinearProgressIndicator(
                                progress = { percent },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape),
                                color = sColor,
                                trackColor = SurfaceInput,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
        }

        item(key = "summary_access") {
            // User Management Panel
            val allowedUsers by viewModel.allowedUsers.collectAsState()
            val canManageWorkspace = isAdmin || cloudConnectionStatus == "LIVE" || !userEmail.isNullOrBlank()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceDark)
                    .border(1.dp, BorderLight, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = "User Mgmt",
                            tint = ChromePlatinum,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                "KONTROLA DOSTĘPU OPERATORÓW",
                                color = ChromePlatinum,
                                fontFamily = SpaceGroteskFontFamily,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Lista pracowników z prawem do logowania",
                                color = TextSecondary,
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                Text(
                    "UPRAWNIENI OPERATORZY SYSTEMU:",
                    color = TextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    allowedUsers.forEach { user ->
                        Box(
                            modifier = Modifier
                                .background(SurfaceInput, RoundedCornerShape(8.dp))
                                .border(1.dp, BorderDark, RoundedCornerShape(8.dp))
                                .padding(start = 10.dp, end = if (canManageWorkspace && user != "Użytkownik" && user != "Użytkownik2") 2.dp else 10.dp, top = 2.dp, bottom = 2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.Person, contentDescription = null, tint = ChromeSilver, modifier = Modifier.size(14.dp))
                                Text(user, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                if (canManageWorkspace && user != "Użytkownik" && user != "Użytkownik2") {
                                    IconButton(
                                        onClick = { viewModel.removeAllowedUser(user) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Delete,
                                            contentDescription = "Usuń użytkownika $user",
                                            tint = MicroStatusError,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newAllowedUserName,
                        onValueChange = { newAllowedUserName = it },
                        placeholder = { Text("Dodaj nazwisko/ID (np. Marek)", color = TextMuted, fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChromePlatinum,
                            unfocusedBorderColor = BorderDark,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                    Button(
                        onClick = {
                            if (newAllowedUserName.isNotBlank()) {
                                viewModel.addAllowedUser(newAllowedUserName)
                                newAllowedUserName = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ChromePlatinum),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("+ DODAJ", color = OnNeonInk, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
        }

        item(key = "summary_code") {
            // Code & Database Manifest Card
            val canManageWorkspace = isAdmin || cloudConnectionStatus == "LIVE" || !userEmail.isNullOrBlank()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .uhdGlassSurface(
                        shape = RoundedCornerShape(16.dp),
                        accentColor = BorderLight,
                        highlighted = canManageWorkspace
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Code,
                            contentDescription = "Code Decrypt",
                            tint = ChromePlatinum,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                "ODSZYFROWANIE KODU APKI I BAZY",
                                color = ChromePlatinum,
                                fontFamily = SpaceGroteskFontFamily,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Pełny dostęp do zdekodowanego manifestu i bazy",
                                color = TextSecondary,
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { viewModel.copyFullAppCodeAndDataToClipboard(context) },
                        enabled = canManageWorkspace,
                        colors = ButtonDefaults.buttonColors(containerColor = ChromePlatinum),
                        modifier = Modifier.weight(1.3f).height(48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Filled.ContentCopy, null, tint = OnNeonInk, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("KOPIUJ KOD I BAZĘ", fontSize = 10.5.sp, color = OnNeonInk, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { showDecryptedCodeModal = true },
                        enabled = canManageWorkspace,
                        colors = ButtonDefaults.buttonColors(containerColor = SurfaceVariantDark),
                        border = BorderStroke(1.dp, BorderLight),
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Filled.Visibility, null, tint = ChromePlatinum, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("PODGLĄD", fontSize = 10.5.sp, color = ChromePlatinum, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }

        item(key = "summary_reports") {
            // Centrum Raportów (Unified Dark Slate Card with Shimmer/Pulse Processing)
            val isReportProcessing by viewModel.isReportProcessing.collectAsState()
            val isReportBusy = isReportProcessing || isSendingReportEmail
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(SurfaceVariantDark.copy(alpha = 0.45f), SurfaceDark)
                        )
                    )
                    .then(
                        if (isReportBusy) {
                            Modifier.pulseGlowBorder(
                                isPulsing = true,
                                glowColor = ChromePlatinum,
                                minWidth = 1.dp,
                                maxWidth = 2.4.dp,
                                shape = RoundedCornerShape(16.dp)
                            )
                        } else {
                            Modifier.border(1.dp, BorderDark, RoundedCornerShape(16.dp))
                        }
                    )
                    .shimmerLoading(isLoading = isReportBusy)
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AnimatedVisibility(visible = isReportBusy) {
                        ProcessingHUDIndicator(
                            text = if (isGeneratingAuditPdf) "GENEROWANIE DOKUMENTU PDF..." else "PRZYGOTOWANIE RAPORTU / E-MAIL...",
                            detail = "Kompilacja stanów magazynowych i załączników CSV",
                            accentColor = ChromePlatinum
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "CENTRUM RAPORTÓW, EKSPORTU I WYSYŁKI E-MAIL",
                            color = ChromeSilver,
                            fontFamily = SpaceGroteskFontFamily,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val recipient = userEmail?.trim()?.ifBlank { null } ?: imapUserVal.trim().ifBlank { null }
                                viewModel.sendWarehouseReportViaEmail(context, recipient)
                            },
                            enabled = !isReportBusy,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ChromePlatinum,
                                disabledContainerColor = ChromePlatinum.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Icon(Icons.Filled.Email, null, tint = OnNeonInk, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (isSendingReportEmail) "PRZYGOTOWANIE..." else "WYŚLIJ RAPORT E-MAIL",
                                fontSize = 10.sp,
                                color = OnNeonInk,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Button(
                            onClick = {
                                val recipient = userEmail?.trim()?.ifBlank { null } ?: imapUserVal.trim().ifBlank { null }
                                viewModel.sendCsvExportViaEmail(context, recipient)
                            },
                            enabled = !isReportBusy,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SurfaceVariantDark,
                                disabledContainerColor = SurfaceVariantDark.copy(alpha = 0.6f)
                            ),
                            border = BorderStroke(1.dp, BorderLight),
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Icon(Icons.Filled.Download, null, tint = ChromePlatinum, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (isSendingReportEmail) "GENEROWANIE..." else "WYŚLIJ CSV E-MAIL",
                                fontSize = 10.sp,
                                color = ChromePlatinum,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.copyReportToClipboard(context) },
                            colors = ButtonDefaults.buttonColors(containerColor = SurfaceInput),
                            modifier = Modifier.weight(1f).height(48.dp).border(1.dp, BorderDark, RoundedCornerShape(10.dp)),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Icon(Icons.Filled.ContentCopy, null, tint = ChromeSilver, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("KOPIUJ TEKST", fontSize = 9.5.sp, color = TextPrimary, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                val json = viewModel.exportBackupJSON()
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("Kopia JSON KapiKluska", json)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "Kopia JSON bazy skopiowana do schowka!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SurfaceInput),
                            modifier = Modifier.weight(1.1f).height(48.dp).border(1.dp, BorderDark, RoundedCornerShape(10.dp)),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Icon(Icons.Filled.Download, null, tint = ChromePlatinum, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("KOPIA JSON", fontSize = 9.5.sp, color = TextPrimary, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { showImportModal = true },
                            colors = ButtonDefaults.buttonColors(containerColor = SurfaceInput),
                            modifier = Modifier.weight(1f).height(48.dp).border(1.dp, BorderDark, RoundedCornerShape(10.dp)),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Icon(Icons.Filled.Upload, null, tint = ChromeSilver, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("PRZYWRÓĆ", fontSize = 9.5.sp, color = TextPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        item(key = "summary_master_audit") {
            // Card: AUDYT BASELINE VS CURRENT (PDF - 18 STRON)
            val isMasterAuditBusy = isGeneratingAuditPdf || isSendingReportEmail
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(SurfaceVariantDark.copy(alpha = 0.65f), SurfaceDark)
                        )
                    )
                    .then(
                        if (isMasterAuditBusy) {
                            Modifier.pulseGlowBorder(
                                isPulsing = true,
                                glowColor = ChromePlatinum,
                                minWidth = 1.dp,
                                maxWidth = 2.4.dp,
                                shape = RoundedCornerShape(16.dp)
                            )
                        } else {
                            Modifier.border(1.dp, BorderLight, RoundedCornerShape(16.dp))
                        }
                    )
                    .shimmerLoading(isLoading = isMasterAuditBusy)
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (isGeneratingAuditPdf || isSendingReportEmail) {
                        ProcessingHUDIndicator(
                            text = if (isGeneratingAuditPdf) "GENEROWANIE AUDYTU PDF (18 STRON)..." else "WYSYŁANIE RAPORTU E-MAIL...",
                            detail = "Kompresja graficzna Canvas i szyfrowanie SMTPS",
                            accentColor = ChromePlatinum
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = ChromePlatinum, modifier = Modifier.size(20.dp))
                            Text(
                                "AUDYT: BASELINE vs OBECNA WERSJA (18 STRON)",
                                color = TextPrimary,
                                fontFamily = SpaceGroteskFontFamily,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .background(SurfaceDarkElevated, RoundedCornerShape(6.dp))
                                .border(1.dp, BorderLight, RoundedCornerShape(6.dp))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text("v1.4 • 12.2026", color = ChromeSilver, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    AuditVisualSection(modifier = Modifier.fillMaxWidth())

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.generateAndOpenAuditPdf(context) },
                            enabled = !isGeneratingAuditPdf,
                            colors = ButtonDefaults.buttonColors(containerColor = ChromePlatinum),
                            modifier = Modifier
                                .weight(1.1f)
                                .heightIn(min = 48.dp)
                                .testTag("download_audit_pdf_button"),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Filled.Download, null, tint = OnNeonInk, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(if (isGeneratingAuditPdf) "TWORZENIE..." else "POBIERZ MASTER PDF", fontSize = 10.5.sp, color = OnNeonInk, fontWeight = FontWeight.Bold, maxLines = 1)
                        }

                        Button(
                            onClick = { viewModel.sendAuditPdfViaEmail(context) },
                            enabled = !isSendingReportEmail,
                            colors = ButtonDefaults.buttonColors(containerColor = SurfaceInput),
                            border = BorderStroke(1.dp, BorderSpecular),
                            modifier = Modifier
                                .weight(1.2f)
                                .heightIn(min = 48.dp)
                                .testTag("email_audit_pdf_button"),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Filled.Email, null, tint = TextPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(if (isSendingReportEmail) "WYSYŁANIE..." else "WYŚLIJ NA E-MAIL", fontSize = 10.sp, color = TextPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))
        }

        item(key = "summary_history_header") {
            Text(
                "OSTATNIE ZREALIZOWANE WYDANIA",
                color = TextPrimary,
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        if (historyPackages.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(
                        "Brak wydanych przesyłek dzisiaj",
                        color = TextMuted,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        } else {
            itemsIndexed(
                items = historyPackages.take(15),
                key = { _, h -> "${h.id}_${h.awb}" },
                contentType = { _, _ -> "history_row" }
            ) { _, h ->
                val sColor = when (h.dest) {
                    "PATON" -> MonochromeTier1
                    "B25" -> MonochromeTier2
                    "B10" -> MonochromeTier3
                    "WC" -> MonochromeTier4
                    else -> MonochromeTier3
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.5.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceDark)
                        .border(1.dp, BorderDark, RoundedCornerShape(12.dp)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(5.dp)
                            .height(52.dp)
                            .background(sColor)
                    )
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                h.awb,
                                color = TextPrimary,
                                style = AwbMonoStyle,
                                fontSize = 13.sp
                            )
                            Text("Czas wydania: ${h.historyTime ?: "--:--"}", color = TextSecondary, fontSize = 10.sp)
                        }

                        Box(
                            modifier = Modifier
                                .background(SurfaceInput, RoundedCornerShape(8.dp))
                                .border(1.dp, BorderLight, RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(h.dest, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 10.5.sp, letterSpacing = 0.4.sp)
                        }
                    }
                }
            }
        }
    }

    if (showImportModal) {
        AlertDialog(
            onDismissRequest = { showImportModal = false },
            title = { Text("Wczytaj Kopię Zapasową (JSON)", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = jsonImportText,
                    onValueChange = { jsonImportText = it },
                    placeholder = { Text("Wklej zawartość pliku JSON...") },
                    modifier = Modifier.fillMaxWidth().height(140.dp)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (jsonImportText.isNotBlank()) {
                            viewModel.importBackupJSON(jsonImportText)
                            jsonImportText = ""
                            showImportModal = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChromePlatinum)
                ) {
                    Text("PRZYWRÓĆ", color = OnNeonInk, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportModal = false }) {
                    Text("ANULUJ", color = TextSecondary, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = SurfaceVariantDark,
            shape = RoundedCornerShape(18.dp)
        )
    }

    if (showAuditLogModal) {
        com.example.ui.components.AuditLogDialog(
            viewModel = viewModel,
            onDismissRequest = { showAuditLogModal = false }
        )
    }

    if (showDecryptedCodeModal) {
        val decryptedText = remember(inboundPackages, historyPackages, activeUser, userEmail, cloudConnectionStatus) {
            viewModel.generateFullDecryptedAppCodeAndDataReport()
        }
        AlertDialog(
            onDismissRequest = { showDecryptedCodeModal = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Code, null, tint = ChromePlatinum)
                    Text("ODSZYFROWANY KOD I MANIFEST APKI", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Odszyfrowana struktura kodu, opis modułów oraz baza danych dla Admina Piotr:", fontSize = 11.sp, color = TextSecondary)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = decryptedText,
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp),
                        textStyle = LocalTextStyle.current.copy(fontSize = 10.sp, fontFamily = JetBrainsMonoFontFamily),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = ChromePlatinum,
                            unfocusedBorderColor = BorderDark
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.copyFullAppCodeAndDataToClipboard(context)
                        showDecryptedCodeModal = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChromePlatinum)
                ) {
                    Text("KOPIUJ DO SCHOWKA", fontWeight = FontWeight.Bold, color = OnNeonInk)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDecryptedCodeModal = false }) {
                    Text("ZAMKNIJ", color = TextSecondary, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = SurfaceVariantDark,
            shape = RoundedCornerShape(18.dp)
        )
    }

    if (showSummaryUsersDialog) {
        val activeUsersCount by viewModel.activeUsersCount.collectAsState()
        val onlineUsersList by viewModel.onlineUsersList.collectAsState()
        val isLive = cloudConnectionStatus == "LIVE"
        val summaryNeedsAuthRecovery = com.example.ui.components.hasAuthOrPermissionDiagnostic(
            cloudConnectionStatus = cloudConnectionStatus,
            hasActiveDeviceSession = com.example.data.DeviceAuthManager.isDeviceSessionActive(),
            diagnostic = cloudDiagnosticError
        )
        AlertDialog(
            onDismissRequest = { showSummaryUsersDialog = false },
            title = {
                Text("UŻYTKOWNICY ONLINE I SESJE", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimary)
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MultiUserPresenceListCard(
                        users = onlineUsersList,
                        isNetworkOnline = isNetworkOnline,
                        isCloudLive = isLive,
                        emptyMessage = if (!isNetworkOnline) {
                            "Brak internetu — licznik użytkowników online wynosi 0."
                        } else if (!isLive) {
                            "Połącz chmurę Google LIVE (lub przez przeglądarkę w klonie Dual App), aby widzieć aktywnych użytkowników w czasie rzeczywistym."
                        } else {
                            "Oczekiwanie na pierwszy sygnał obecności z chmury..."
                        }
                    )
                    if (summaryNeedsAuthRecovery) {
                        OutlinedButton(
                            onClick = {
                                showSummaryUsersDialog = false
                                cloudAuthScope.launch {
                                    performBrowserGoogleSignIn(
                                        context = context,
                                        onSuccess = { _, email ->
                                            viewModel.reportAuthDiagnostic(null)
                                            if (!email.isNullOrBlank()) viewModel.setUserEmail(email)
                                            viewModel.enterWorkspaceWithVerifiedGoogle()
                                        },
                                        onError = { msg ->
                                            viewModel.reportAuthDiagnostic(msg)
                                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                        }
                                    )
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, BorderLight),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceVariantDark),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("summary_users_browser_google_button")
                        ) {
                            Text(
                                text = "ZALOGUJ PRZEZ PRZEGLĄDARKĘ (KLON)",
                                color = ChromePlatinum,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showSummaryUsersDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("ZAMKNIJ", color = ChromePlatinum, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = SurfaceVariantDark,
            shape = RoundedCornerShape(18.dp)
        )
    }

    if (showWipeAllConfirm) {
        AlertDialog(
            onDismissRequest = { showWipeAllConfirm = false },
            modifier = Modifier.testTag("confirm_wipe_all_dialog"),
            title = {
                Text("WYCZYŚCIĆ CAŁĄ BAZĘ I BUFOR?", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MicroStatusError)
            },
            text = {
                Text(
                    "Ta operacja usunie wszystkie paczki (w buforze, aktywne oraz wydane) z urządzenia i zsynchronizuje czyszczenie z chmurą zespołu. Czy kontynuować?",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showWipeAllConfirm = false
                        viewModel.wipeAllSessionAndCache()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MicroStatusError, contentColor = OnNeonInk),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("confirm_wipe_all_button")
                ) {
                    Text("TAK, WYCZYŚĆ", fontWeight = FontWeight.ExtraBold, color = OnNeonInk)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showWipeAllConfirm = false },
                    border = BorderStroke(1.dp, BorderLight),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("cancel_wipe_all_button")
                ) {
                    Text("ANULUJ", color = TextSecondary, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = SurfaceVariantDark,
            shape = RoundedCornerShape(18.dp)
        )
    }
}

@Composable
fun KpiCard(
    title: String,
    value: String,
    subtext: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .uhdGlassSurface(
                shape = RoundedCornerShape(16.dp),
                accentColor = color,
                highlighted = true
            )
            .padding(16.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .background(color, CircleShape)
                )
                Text(
                    text = title,
                    color = color,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                color = TextPrimary,
                fontSize = 22.sp,
                style = MetricMonoStyle
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtext,
                color = TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
