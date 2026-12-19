package com.example.ui

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.util.Log
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aistudio.kapikluska.kf5f.R
import com.example.ui.components.HudReticleCornerOverlay
import com.example.ui.components.opticalSweepSheen
import com.example.ui.components.pulseLoading
import com.example.ui.components.tactilePressScale
import com.example.ui.components.uhdAmbientBackdrop
import com.example.ui.components.uhdGlassSurface
import com.example.ui.theme.*
import com.example.viewmodel.AppViewModel
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

@Composable
fun LoginScreen(
    viewModel: AppViewModel = viewModel(),
    selectedModule: String = "GATE",
    onModuleSelected: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()
    val keyboardController = androidx.compose.ui.platform.LocalSoftwareKeyboardController.current
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    val pendingAuthDiagnostic by viewModel.pendingAuthDiagnostic.collectAsState()
    val isDualApp = remember(context) { com.example.data.DeviceInstallationIdentity.isDualAppProfile(context) }
    var errorMsg by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var highlightBrowserFallback by remember { mutableStateOf(false) }
    var highlightAddAccountFallback by remember { mutableStateOf(isDualApp) }

    LaunchedEffect(pendingAuthDiagnostic) {
        val diag = pendingAuthDiagnostic
        if (!diag.isNullOrBlank()) {
            errorMsg = diag
            if (diag.contains("invalid_client", ignoreCase = true) ||
                diag.contains("klon", ignoreCase = true) ||
                diag.contains("Credential", ignoreCase = true)
            ) {
                highlightAddAccountFallback = true
            }
        }
    }

    var verifiedGoogleEmail by remember {
        mutableStateOf(com.example.data.DeviceAuthManager.currentGoogleEmail())
    }
    var isCloudSessionActive by remember {
        mutableStateOf(com.example.data.DeviceAuthManager.isDeviceSessionActive())
    }

    LaunchedEffect(Unit) {
        recoverPendingBrowserGoogleSignIn(
            context = context,
            onSuccess = { _, email ->
                viewModel.reportAuthDiagnostic(null)
                if (!email.isNullOrBlank()) {
                    viewModel.setUserEmail(email)
                }
                coroutineScope.launch {
                    val ok = viewModel.restoreVerifiedGoogleSession(
                        forceTokenRefresh = true,
                        autoEnterIfLoggedOut = false
                    )
                    if (!ok) {
                        viewModel.enterWorkspaceWithVerifiedGoogle()
                    }
                }
            },
            onError = { err ->
                if (err.isNotBlank()) {
                    errorMsg = err
                    highlightAddAccountFallback = true
                }
            }
        )
    }

    DisposableEffect(Unit) {
        val auth = runCatching { FirebaseAuth.getInstance() }.getOrNull()
        val listener = FirebaseAuth.AuthStateListener { fa ->
            val u = fa.currentUser
            val valid = com.example.data.DeviceAuthManager.isVerifiedGoogleUser(u)
            isCloudSessionActive = valid
            verifiedGoogleEmail = if (valid) u?.email else null
        }
        auth?.addAuthStateListener(listener)
        onDispose { auth?.removeAuthStateListener(listener) }
    }

    val allowedUsers by viewModel.allowedUsers.collectAsState()
    val savedWorkspaceEmail by viewModel.userEmail.collectAsState()
    val nonAdminUsers = remember(allowedUsers) {
        val list = allowedUsers.filter { !it.equals("Piotr", ignoreCase = true) }
        if (list.isEmpty()) listOf("Użytkownik", "Użytkownik2") else list
    }

    val moduleAccent by animateColorAsState(
        targetValue = ChromePlatinum,
        animationSpec = tween(260),
        label = "loginModuleAccent"
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .uhdAmbientBackdrop(
                primaryGlow = ChromePlatinum,
                secondaryGlow = ChromeSilver,
                tertiaryGlow = Color.Transparent
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 430.dp)
                .uhdGlassSurface(
                    shape = RoundedCornerShape(26.dp),
                    accentColor = ChromeSilver,
                    highlighted = true
                )
        ) {
            HudReticleCornerOverlay(
                accentColor = moduleAccent.copy(alpha = 0.72f),
                cornerLength = 16.dp,
                strokeWidth = 1.6.dp,
                modifier = Modifier.matchParentSize()
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 26.dp)
            ) {
                // App Emblem (Dual-Ring Optical Halo)
                Box(
                    modifier = Modifier.size(106.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(106.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        moduleAccent.copy(alpha = 0.28f),
                                        Color.Transparent
                                    )
                                )
                            )
                            .pulseLoading(isPulsing = true, minScale = 0.94f, maxScale = 1.06f, durationMillis = 1800)
                    )
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(CircleShape)
                            .background(DarkBackground)
                            .border(
                                width = 2.dp,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.85f),
                                        moduleAccent
                                    )
                                ),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.kapi_logo_1786182765079),
                            contentDescription = "Logo KapiKluska",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(3.dp)
                                .clip(CircleShape)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    "KapiKluska",
                    color = TextPrimary,
                    fontFamily = SpaceGroteskFontFamily,
                    fontSize = 29.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.6).sp
                )

                Box(
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(moduleAccent.copy(alpha = 0.14f), SurfaceDarkElevated)
                            )
                        )
                        .border(1.dp, moduleAccent.copy(alpha = 0.48f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 13.dp, vertical = 4.dp)
                ) {
                    Text(
                        "SYSTEM OPERACYJNY MAGAZYNU V10",
                        color = ChromePlatinum,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.7.sp
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

            Text(
                "WYBIERZ OBSZAR PRACY",
                color = TextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(9.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val gateInteraction = remember { MutableInteractionSource() }
                val paczkiInteraction = remember { MutableInteractionSource() }
                val isGateSelected = selectedModule == "GATE"
                val isPaczkiSelected = selectedModule == "PACZKI"
                val gateBtnBg by animateColorAsState(
                    targetValue = if (isGateSelected) SurfaceCardHighlight else SurfaceDark,
                    animationSpec = tween(220),
                    label = "loginGateBtnBg"
                )
                val gateBtnBorder by animateColorAsState(
                    targetValue = if (isGateSelected) ChromePlatinum else BorderDark,
                    animationSpec = tween(220),
                    label = "loginGateBtnBorder"
                )
                val gateTitleColor by animateColorAsState(
                    targetValue = if (isGateSelected) ChromePlatinum else TextSecondary,
                    animationSpec = tween(220),
                    label = "loginGateTitleColor"
                )
                val paczkiBtnBg by animateColorAsState(
                    targetValue = if (isPaczkiSelected) SurfaceCardHighlight else SurfaceDark,
                    animationSpec = tween(220),
                    label = "loginPaczkiBtnBg"
                )
                val paczkiBtnBorder by animateColorAsState(
                    targetValue = if (isPaczkiSelected) ChromePlatinum else BorderDark,
                    animationSpec = tween(220),
                    label = "loginPaczkiBtnBorder"
                )
                val paczkiTitleColor by animateColorAsState(
                    targetValue = if (isPaczkiSelected) ChromePlatinum else TextSecondary,
                    animationSpec = tween(220),
                    label = "loginPaczkiTitleColor"
                )
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.playUiTap()
                        onModuleSelected("GATE")
                    },
                    interactionSource = gateInteraction,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(62.dp)
                        .tactilePressScale(gateInteraction, pressedScale = 0.96f)
                        .testTag("login_module_gate"),
                    shape = RoundedCornerShape(13.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = gateBtnBg),
                    border = BorderStroke(1.dp, gateBtnBorder)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("KAPIKLUSKA GLOBAL", color = gateTitleColor, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, maxLines = 1)
                        Text("LIVE • CFS / GATE", color = TextSecondary, fontSize = 10.5.sp, maxLines = 1)
                    }
                }
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.playUiTap()
                        onModuleSelected("PACZKI")
                    },
                    interactionSource = paczkiInteraction,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(62.dp)
                        .tactilePressScale(paczkiInteraction, pressedScale = 0.96f)
                        .testTag("login_module_paczki"),
                    shape = RoundedCornerShape(13.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = paczkiBtnBg),
                    border = BorderStroke(1.dp, paczkiBtnBorder)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("PACZKI", color = paczkiTitleColor, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, maxLines = 1)
                        Text("SKANOWANIE • AWB", color = TextSecondary, fontSize = 10.5.sp, maxLines = 1)
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            if (isCloudSessionActive) {
                val activeGoogleMail = verifiedGoogleEmail ?: savedWorkspaceEmail ?: AppViewModel.DEFAULT_WORKSPACE_EMAIL

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceVariantDark, RoundedCornerShape(14.dp))
                        .border(1.dp, BorderLight, RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(MicroStatusLive, CircleShape)
                                )
                                Text(
                                    text = "ZWERYFIKOWANA SESJA GOOGLE",
                                    color = ChromePlatinum,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.7.sp
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .background(SurfaceCardHighlight, RoundedCornerShape(6.dp))
                                    .border(1.dp, BorderLight, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text("PEŁNY DOSTĘP", color = ChromePlatinum, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(
                            text = activeGoogleMail,
                            color = TextPrimary,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        keyboardController?.hide()
                        focusManager.clearFocus()
                        val err = viewModel.enterWorkspaceWithVerifiedGoogle()
                        if (err != null) {
                            errorMsg = err
                        }
                    },
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = ChromePlatinum),
                    shape = RoundedCornerShape(13.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("login_enter_verified_button")
                ) {
                    Text(
                        "WEJDŹ DO SYSTEMU",
                        color = OnNeonInk,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        letterSpacing = 0.8.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "PROFIL STANOWISKA (DLA SESJI GOOGLE)",
                        color = TextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    nonAdminUsers.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEachIndexed { _, opName ->
                                val opBorderColor = BorderLight
                                val opIconTint = ChromePlatinum
                                Button(
                                    onClick = {
                                        val err = viewModel.enterWorkspaceWithVerifiedGoogle(opName)
                                        if (err != null) {
                                            errorMsg = err
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = SurfaceVariantDark
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, opBorderColor),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Person,
                                            contentDescription = null,
                                            tint = opIconTint,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            opName,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                TextButton(
                    onClick = { viewModel.disconnectGoogleCloud() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("login_switch_google_account_button")
                ) {
                    Text("Zmień lub wyloguj konto Google", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceVariantDark.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                        .border(1.dp, BorderDark, RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(
                                    imageVector = Icons.Filled.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = ChromePlatinum,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    "LOGOWANIE ZESPOŁU GOOGLE LIVE",
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp
                                )
                            }
                            Text(
                                "Każde zweryfikowane konto Google ma pełny dostęp zespołu do bazy online w czasie rzeczywistym.\nNa profilu Dual App użyj przycisku przeglądarki poniżej, jeśli systemowe okno Google nie odpowiada.",
                                color = TextSecondary,
                                fontSize = 11.sp,
                                lineHeight = 15.5.sp
                            )
                        }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        isLoading = true
                        errorMsg = ""
                        viewModel.reportAuthDiagnostic(null)
                        coroutineScope.launch {
                            performGoogleSignIn(
                                context = context,
                                onSuccess = { _, email ->
                                    highlightBrowserFallback = false
                                    if (!email.isNullOrBlank()) {
                                        viewModel.setUserEmail(email)
                                    }
                                    coroutineScope.launch {
                                        val ok = viewModel.restoreVerifiedGoogleSession(
                                            forceTokenRefresh = true,
                                            autoEnterIfLoggedOut = false
                                        )
                                        isLoading = false
                                        if (ok) {
                                            Toast.makeText(context, "Zalogowano przez Google LIVE", Toast.LENGTH_SHORT).show()
                                        } else {
                                            errorMsg = viewModel.enterWorkspaceWithVerifiedGoogle() ?: ""
                                        }
                                    }
                                },
                                onError = { err ->
                                    highlightBrowserFallback = true
                                    highlightAddAccountFallback = true
                                    errorMsg = err
                                    isLoading = false
                                }
                            )
                        }
                    },
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = ChromePlatinum),
                    shape = RoundedCornerShape(13.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("login_google_cloud_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.CloudQueue,
                        contentDescription = null,
                        tint = OnNeonInk,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "ZALOGUJ PRZEZ GOOGLE",
                        color = OnNeonInk,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.7.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = {
                        isLoading = true
                        errorMsg = ""
                        viewModel.reportAuthDiagnostic(null)
                        coroutineScope.launch {
                            performBrowserGoogleSignIn(
                                context = context,
                                onSuccess = { _, email ->
                                    highlightBrowserFallback = false
                                    if (!email.isNullOrBlank()) {
                                        viewModel.setUserEmail(email)
                                    }
                                    coroutineScope.launch {
                                        val ok = viewModel.restoreVerifiedGoogleSession(
                                            forceTokenRefresh = true,
                                            autoEnterIfLoggedOut = false
                                        )
                                        isLoading = false
                                        if (ok) {
                                            Toast.makeText(context, "Zalogowano przez przeglądarkę Google LIVE", Toast.LENGTH_SHORT).show()
                                        } else {
                                            errorMsg = viewModel.enterWorkspaceWithVerifiedGoogle() ?: ""
                                        }
                                    }
                                },
                                onError = { err ->
                                    highlightAddAccountFallback = true
                                    errorMsg = err
                                    isLoading = false
                                }
                            )
                        }
                    },
                    enabled = !isLoading,
                    border = BorderStroke(
                        width = if (highlightBrowserFallback) 1.5.dp else 1.dp,
                        color = if (highlightBrowserFallback) ChromePlatinum else BorderLight
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (highlightBrowserFallback) SurfaceCardHighlight else SurfaceVariantDark
                    ),
                    shape = RoundedCornerShape(13.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("login_google_browser_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Language,
                        contentDescription = null,
                        tint = ChromePlatinum,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "ZALOGUJ PRZEZ PRZEGLĄDARKĘ (KLON / DUAL APP)",
                        color = ChromePlatinum,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }

                if (isDualApp || highlightAddAccountFallback) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            val opened = openAddGoogleAccountSettings(context)
                            if (!opened) {
                                errorMsg = "Ten system Dual App blokuje dodawanie konta Google w ustawieniach. Napraw Web client secret w Firebase Console -> Authentication -> Google -> Web SDK configuration."
                            } else {
                                Toast.makeText(
                                    context,
                                    "Po dodaniu konta Google w tym profilu wróć tutaj i kliknij ZALOGUJ PRZEZ GOOGLE.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        },
                        enabled = !isLoading,
                        border = BorderStroke(1.dp, BorderLight),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = SurfaceDark
                        ),
                        shape = RoundedCornerShape(13.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("login_add_google_account_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ManageAccounts,
                            contentDescription = "Dodaj konto Google w profilu Dual App",
                            tint = ChromeSilver,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "DODAJ KONTO GOOGLE W PROFILU (DUAL APP)",
                            color = TextPrimary,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = errorMsg.isNotEmpty(),
                enter = expandVertically(tween(200)) + fadeIn(tween(180)),
                exit = shrinkVertically(tween(160)) + fadeOut(tween(140))
            ) {
                Column {
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MicroStatusError.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
                            .border(1.dp, MicroStatusError.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = errorMsg,
                            color = MicroStatusError,
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = isLoading,
                enter = expandVertically(tween(180)) + fadeIn(tween(160)),
                exit = shrinkVertically(tween(140)) + fadeOut(tween(120))
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(modifier = Modifier.height(12.dp))
                    CircularProgressIndicator(color = moduleAccent, modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                }
            }
            }
        }
    }
}

private val googleCredentialMutex = kotlinx.coroutines.sync.Mutex()

private tailrec fun Context?.findActivity(): android.app.Activity? = when (this) {
    is android.app.Activity -> this
    is android.content.ContextWrapper -> baseContext.findActivity()
    else -> null
}

internal data class BrowserGoogleErrorDiagnostic(
    val userMessage: String,
    val isInvalidClientSecret: Boolean = false
)

internal fun diagnoseBrowserGoogleSignInError(
    error: Throwable,
    webClientId: String = "",
    projectId: String = ""
): BrowserGoogleErrorDiagnostic {
    val raw = listOfNotNull(error.localizedMessage, error.message, error.cause?.message)
        .joinToString(" | ")
    val lower = raw.lowercase(java.util.Locale.ROOT)

    if (lower.contains("invalid_client") || lower.contains("client secret is invalid")) {
        val projectLabel = projectId.trim().ifBlank { "kapi-kluska" }
        val clientSuffix = webClientId.trim().takeIf { it.isNotBlank() }?.let { " (klient Web: ...${it.takeLast(18)})" }.orEmpty()
        return BrowserGoogleErrorDiagnostic(
            isInvalidClientSecret = true,
            userMessage = "Błąd konfiguracji serwera Firebase (HTTP 401 invalid_client): " +
                "projekt $projectLabel ma nieprawidłowy Web client secret$clientSuffix.\n\n" +
                "Naprawa stała (bez zmiany APK): Google Cloud Console -> APIs & Services -> Credentials -> skopiuj Client Secret klienta Web i wklej go w Firebase Console -> Authentication -> Sign-in method -> Google -> Web SDK configuration.\n\n" +
                "Obejście w klonie Dual App teraz: kliknij „DODAJ KONTO GOOGLE W PROFILU (DUAL APP)” poniżej, zaloguj konto w tym profilu i użyj przycisku „ZALOGUJ PRZEZ GOOGLE” (nie wymaga client_secret)."
        )
    }

    if (lower.contains("redirect_uri_mismatch") || lower.contains("unauthorized_domain")) {
        val projectLabel = projectId.trim().ifBlank { "kapi-kluska" }
        return BrowserGoogleErrorDiagnostic(
            userMessage = "Błąd domeny OAuth (redirect_uri_mismatch): upewnij się, że w Google Cloud Console -> Credentials jest wpisany adres https://$projectLabel.firebaseapp.com/__/auth/handler."
        )
    }

    if (lower.contains("canceled") || lower.contains("cancelled") || lower.contains("12501") || lower.contains("operation_canceled")) {
        return BrowserGoogleErrorDiagnostic(
            userMessage = "Anulowano logowanie Google w przeglądarce."
        )
    }

    if (lower.contains("network") || lower.contains("unable to resolve host") || lower.contains("timeout")) {
        return BrowserGoogleErrorDiagnostic(
            userMessage = "Brak połączenia sieciowego podczas logowania Google w przeglądarce."
        )
    }

    val concise = raw
        .substringBefore("httpMetadata:")
        .substringBefore(", httpMetadata")
        .trim()
        .take(220)
        .ifBlank { "sprawdź połączenie i konfigurację OAuth w przeglądarce" }
    return BrowserGoogleErrorDiagnostic(
        userMessage = "Błąd logowania Google w przeglądarce: $concise"
    )
}

fun openAddGoogleAccountSettings(context: Context): Boolean {
    val hostContext = context.findActivity() ?: context
    val candidates = listOf(
        Intent(Settings.ACTION_ADD_ACCOUNT).apply {
            putExtra(Settings.EXTRA_ACCOUNT_TYPES, arrayOf("com.google"))
        },
        Intent(Settings.ACTION_SYNC_SETTINGS),
        Intent(Settings.ACTION_SETTINGS)
    )
    for (intent in candidates) {
        if (hostContext !is android.app.Activity) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val launched = runCatching {
            hostContext.startActivity(intent)
            true
        }.getOrDefault(false)
        if (launched) return true
    }
    return false
}

private sealed interface CredentialSignInOutcome {
    data class Success(val displayName: String?, val email: String?) : CredentialSignInOutcome
    data class Failure(val message: String) : CredentialSignInOutcome
}

private suspend fun signInWithCredentialManagerInternal(
    context: Context
): CredentialSignInOutcome {
    return try {
        val activityContext = context.findActivity() ?: context
        val credentialManager = CredentialManager.create(activityContext)
        val webClientId = context.getString(R.string.default_web_client_id).trim()
        if (webClientId.isBlank()) {
            return CredentialSignInOutcome.Failure("Brak konfiguracji Google OAuth Web Client ID.")
        }

        // One credential option per GetCredentialRequest for Android API 36 bottom-sheet responsiveness
        val googleOption = GetSignInWithGoogleOption.Builder(serverClientId = webClientId).build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleOption)
            .build()

        val result = credentialManager.getCredential(context = activityContext, request = request)
        val credential = result.credential

        if (credential is androidx.credentials.CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            val idToken = googleIdTokenCredential.idToken
            val authCredential = GoogleAuthProvider.getCredential(idToken, null)
            val authResult = FirebaseAuth.getInstance().signInWithCredential(authCredential).await()
            val user = authResult.user
            if (user == null || user.isAnonymous) {
                CredentialSignInOutcome.Failure("Logowanie Google nie utworzyło prawidłowej sesji.")
            } else {
                CredentialSignInOutcome.Success(
                    user.displayName ?: googleIdTokenCredential.displayName,
                    user.email ?: googleIdTokenCredential.id
                )
            }
        } else {
            CredentialSignInOutcome.Failure("Nieobsługiwany typ poświadczeń Google.")
        }
    } catch (e: GetCredentialCancellationException) {
        Log.w("Auth", "Google Sign-In cancelled or rejected by Play Services: ${e.message}", e)
        CredentialSignInOutcome.Failure(
            "Logowanie systemowe Google przerwane. Jeśli to klon Xiaomi Dual App bez zalogowanego konta Google w tym profilu, kliknij DODAJ KONTO GOOGLE W PROFILU lub ZALOGUJ PRZEZ PRZEGLĄDARKĘ."
        )
    } catch (_: NoCredentialException) {
        Log.w("Auth", "No Google credentials configured on device/profile")
        CredentialSignInOutcome.Failure(
            "Brak konta Google widocznego w tym profilu (Dual App). Kliknij DODAJ KONTO GOOGLE W PROFILU (DUAL APP) poniżej i wróć tutaj."
        )
    } catch (e: GetCredentialProviderConfigurationException) {
        Log.e("Auth", "Credential Manager provider configuration error", e)
        CredentialSignInOutcome.Failure(
            "Usługi Google Play blokują wybór konta w tym profilu — użyj DODAJ KONTO GOOGLE W PROFILU lub ZALOGUJ PRZEZ PRZEGLĄDARKĘ."
        )
    } catch (e: GetCredentialUnsupportedException) {
        Log.e("Auth", "Credential Manager unsupported on device", e)
        CredentialSignInOutcome.Failure(
            "Brak obsługi Credential Manager w tym profilu — użyj ZALOGUJ PRZEZ PRZEGLĄDARKĘ poniżej."
        )
    } catch (ce: CancellationException) {
        throw ce
    } catch (e: Throwable) {
        Log.e("Auth", "Google sign-in failed", e)
        CredentialSignInOutcome.Failure(
            "Nie udało się zalogować przez Google: ${e.localizedMessage ?: "spróbuj dodać konto w profilu lub zalogować przez przeglądarkę"}"
        )
    }
}

suspend fun performGoogleSignIn(
    context: Context,
    onSuccess: (displayName: String?, email: String?) -> Unit,
    onError: (String) -> Unit
) {
    googleCredentialMutex.withLock {
        when (val outcome = signInWithCredentialManagerInternal(context)) {
            is CredentialSignInOutcome.Success -> onSuccess(outcome.displayName, outcome.email)
            is CredentialSignInOutcome.Failure -> onError(outcome.message)
        }
    }
}

suspend fun recoverPendingBrowserGoogleSignIn(
    context: Context? = null,
    onSuccess: (displayName: String?, email: String?) -> Unit,
    onError: (String) -> Unit = {}
) {
    try {
        val auth = runCatching { FirebaseAuth.getInstance() }.getOrNull() ?: return
        val pendingTask = auth.pendingAuthResult ?: return
        val authResult = pendingTask.await()
        val user = authResult?.user ?: return
        if (!com.example.data.DeviceAuthManager.isVerifiedGoogleUser(user)) {
            onError("Sesja Google wymaga zweryfikowanego adresu e-mail.")
            return
        }
        onSuccess(user.displayName, user.email)
    } catch (ce: CancellationException) {
        throw ce
    } catch (e: Throwable) {
        Log.w("Auth", "Pending browser OAuth recovery failed: ${e.message}", e)
        val webClientId = context?.let { runCatching { it.getString(R.string.default_web_client_id) }.getOrDefault("") }.orEmpty()
        val projectId = context?.let { runCatching { it.getString(R.string.firebase_project_id) }.getOrDefault("") }.orEmpty()
        onError(diagnoseBrowserGoogleSignInError(e, webClientId = webClientId, projectId = projectId).userMessage)
    }
}

suspend fun performBrowserGoogleSignIn(
    context: Context,
    onSuccess: (displayName: String?, email: String?) -> Unit,
    onError: (String) -> Unit
) {
    googleCredentialMutex.withLock {
        try {
            val activity = context.findActivity()
            if (activity == null) {
                onError("Nie udało się otworzyć przeglądarki — uruchom ponownie aplikację.")
                return@withLock
            }
            val auth = FirebaseAuth.getInstance()
            val pendingTask = auth.pendingAuthResult
            if (pendingTask != null) {
                val pendingResult = try {
                    pendingTask.await()
                } catch (ce: CancellationException) {
                    throw ce
                } catch (stale: Throwable) {
                    Log.w("Auth", "Clearing stale pending browser OAuth result before fresh attempt: ${stale.message}")
                    null
                }
                val pendingUser = pendingResult?.user
                if (pendingUser != null && com.example.data.DeviceAuthManager.isVerifiedGoogleUser(pendingUser)) {
                    onSuccess(pendingUser.displayName, pendingUser.email)
                    return@withLock
                }
            }

            val provider = OAuthProvider.newBuilder("google.com")
                .setScopes(listOf("email", "profile"))
                .addCustomParameter("prompt", "select_account")
                .build()

            val authResult = auth.startActivityForSignInWithProvider(activity, provider).await()
            val user = authResult.user
            if (user == null || !com.example.data.DeviceAuthManager.isVerifiedGoogleUser(user)) {
                onError("Logowanie Google w przeglądarce nie utworzyło zweryfikowanej sesji.")
                return@withLock
            }
            onSuccess(user.displayName, user.email)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Throwable) {
            Log.e("Auth", "Browser Google OAuth failed", e)
            val webClientId = runCatching { context.getString(R.string.default_web_client_id) }.getOrDefault("")
            val projectId = runCatching { context.getString(R.string.firebase_project_id) }.getOrDefault("")
            val diag = diagnoseBrowserGoogleSignInError(e, webClientId = webClientId, projectId = projectId)
            if (diag.isInvalidClientSecret) {
                Log.w("Auth", "Browser OAuth hit invalid_client; attempting Credential Manager Google Sign-In fallback")
                when (val fallbackOutcome = signInWithCredentialManagerInternal(context)) {
                    is CredentialSignInOutcome.Success -> {
                        onSuccess(fallbackOutcome.displayName, fallbackOutcome.email)
                        return@withLock
                    }
                    is CredentialSignInOutcome.Failure -> {
                        Log.w("Auth", "Credential Manager fallback after invalid_client did not complete: ${fallbackOutcome.message}")
                    }
                }
            }
            onError(diag.userMessage)
        }
    }
}

suspend fun attemptSilentGoogleSignIn(
    context: Context,
    onSuccess: (displayName: String?, email: String?) -> Unit,
    onUnauthenticated: () -> Unit
) {
    val existingUser = runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull()
    if (com.example.data.DeviceAuthManager.isVerifiedGoogleUser(existingUser) && existingUser != null) {
        onSuccess(existingUser.displayName, existingUser.email)
        return
    }

    googleCredentialMutex.withLock {
        try {
            val recheckedUser = runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull()
            if (com.example.data.DeviceAuthManager.isVerifiedGoogleUser(recheckedUser) && recheckedUser != null) {
                onSuccess(recheckedUser.displayName, recheckedUser.email)
                return@withLock
            }

            val webClientId = context.getString(R.string.default_web_client_id).trim()
            if (webClientId.isBlank()) {
                onUnauthenticated()
                return@withLock
            }

            val activityContext = context.findActivity() ?: context
            val credentialManager = CredentialManager.create(activityContext)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(true)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(true)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = credentialManager.getCredential(context = activityContext, request = request)
            val credential = result.credential

            if (credential is androidx.credentials.CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val authCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
                val authResult = FirebaseAuth.getInstance().signInWithCredential(authCredential).await()
                val user = authResult.user
                if (com.example.data.DeviceAuthManager.isVerifiedGoogleUser(user) && user != null) {
                    onSuccess(
                        user.displayName ?: googleIdTokenCredential.displayName,
                        user.email ?: googleIdTokenCredential.id
                    )
                    return@withLock
                }
            }
            onUnauthenticated()
        } catch (_: NoCredentialException) {
            Log.d("Auth", "No previously authorized Google account for silent sign-in")
            onUnauthenticated()
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Silent sign-in cancelled: ${e.message}")
            onUnauthenticated()
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Throwable) {
            Log.w("Auth", "Silent Google sign-in skipped: ${e.localizedMessage}")
            onUnauthenticated()
        }
    }
}

suspend fun performGoogleSignOut(context: Context) {
    withContext(NonCancellable) {
        runCatching {
            CredentialManager.create(context)
                .clearCredentialState(ClearCredentialStateRequest())
        }
        runCatching {
            FirebaseAuth.getInstance().signOut()
        }
    }
}
