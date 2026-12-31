package com.example.admin.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.firebase.firebaseSignOut
import com.example.firebase.onGoogleSignInClicked
import kotlinx.coroutines.launch

@Composable
fun AdminApp(
    viewModel: AdminViewModel,
) {
    val context = LocalContext.current
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val triggerGoogleSignIn: () -> Unit = {
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                viewModel.emitMessage("Signed in! Connecting to Cloud Firestore...")
                viewModel.refreshCloudSync()
            },
            onAuthError = { err ->
                viewModel.emitMessage("Sign-in failed: $err")
            },
            scope = scope,
        )
    }

    val triggerSignOut: () -> Unit = {
        firebaseSignOut(
            credentialManager = credentialManager,
            scope = scope,
            onSignOutComplete = {
                viewModel.emitMessage("Signed out of Admin panel")
            },
        )
    }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    BackHandler(enabled = drawerState.isOpen || uiState.selectedSection != AdminSection.DASHBOARD) {
        when {
            drawerState.isOpen -> scope.launch { drawerState.close() }
            uiState.selectedSection == AdminSection.ADD_GAME -> viewModel.selectSection(AdminSection.GAMES)
            uiState.selectedSection == AdminSection.ADD_SLIDER -> viewModel.selectSection(AdminSection.SLIDER)
            uiState.selectedSection == AdminSection.USER_DETAILS -> viewModel.selectSection(AdminSection.ALL_USERS)
            else -> viewModel.selectSection(AdminSection.DASHBOARD)
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = AdminColors.Surface,
                drawerContentColor = AdminColors.TextPrimary,
                modifier = Modifier
                    .width(292.dp)
                    .fillMaxHeight(),
            ) {
                AdminDrawerContent(
                    selected = uiState.selectedSection,
                    isCloudLive = uiState.isCloudLive,
                    isAdminSignedIn = uiState.isAdminSignedIn,
                    adminEmail = uiState.adminEmail,
                    visibleGames = uiState.visibleGames,
                    totalGames = uiState.totalGames,
                    pendingWithdraw = uiState.pendingWithdrawalRequests,
                    pendingAddMoney = uiState.pendingAddMoneyRequests,
                    openChats = uiState.openChatRequests,
                    onSelect = { section ->
                        viewModel.selectSection(section)
                        scope.launch { drawerState.close() }
                    },
                    onSignOut = {
                        scope.launch { drawerState.close() }
                        triggerSignOut()
                    },
                )
            }
        },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AdminColors.Background),
        ) {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    AdminTopBar(
                        title = uiState.selectedSection.title,
                        isCloudLive = uiState.isCloudLive,
                        isFirebaseConfigured = uiState.isFirebaseConfigured,
                        isAdminSignedIn = uiState.isAdminSignedIn,
                        showBackArrow = uiState.selectedSection == AdminSection.ADD_GAME ||
                            uiState.selectedSection == AdminSection.ADD_SLIDER ||
                            uiState.selectedSection == AdminSection.USER_DETAILS,
                        onOpenMenu = { scope.launch { drawerState.open() } },
                        onBack = {
                            when (uiState.selectedSection) {
                                AdminSection.ADD_SLIDER -> viewModel.selectSection(AdminSection.SLIDER)
                                AdminSection.USER_DETAILS -> viewModel.selectSection(AdminSection.ALL_USERS)
                                else -> viewModel.selectSection(AdminSection.GAMES)
                            }
                        },
                        onStatusPillClick = {
                            if (!uiState.isAdminSignedIn) {
                                triggerGoogleSignIn()
                            } else {
                                viewModel.refreshCloudSync()
                            }
                        },
                        onRefresh = { viewModel.refreshCloudSync() },
                    )
                },
            ) { innerPadding ->
                Crossfade(
                    targetState = uiState.selectedSection,
                    animationSpec = tween(durationMillis = 220),
                    label = "admin_section_crossfade",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) { section ->
                    when (section) {
                        AdminSection.DASHBOARD -> AdminDashboardScreen(
                            uiState = uiState,
                            onNavigate = { viewModel.selectSection(it) },
                            onSignInClick = triggerGoogleSignIn,
                            onRefreshClick = { viewModel.refreshCloudSync() },
                            onSavePukaarRtp = viewModel::savePukaarRtpConfig,
                            onShowError = viewModel::emitMessage,
                        )

                        AdminSection.ALL_USERS -> AdminUsersScreen(
                            users = uiState.users,
                            isCloudLive = uiState.isCloudLive,
                            onRefresh = { viewModel.refreshCloudSync() },
                            onUserClick = viewModel::openUserDetails,
                            onToggleBlocked = viewModel::toggleUserBlocked,
                            onUpdateBalance = viewModel::updateUserBalance,
                        )

                        AdminSection.USER_DETAILS -> {
                            val selected = uiState.selectedUserDetail
                            if (selected != null) {
                                AdminUserDetailsScreen(
                                    user = selected,
                                    userDocId = uiState.selectedUserDocId,
                                    winBalance = uiState.selectedUserWinBalance,
                                    gameHistory = uiState.selectedUserGameHistory,
                                    chats = uiState.selectedUserChats,
                                    onCreditDebitBalance = { amount, isCredit ->
                                        viewModel.creditOrDebitUserBalance(selected, amount, isCredit)
                                    },
                                    onToggleBlocked = { viewModel.toggleUserBlocked(selected) },
                                    onSendChatReply = { msg -> viewModel.sendDirectChatToUser(selected, msg) },
                                )
                            } else {
                                LaunchedEffect(Unit) {
                                    viewModel.selectSection(AdminSection.ALL_USERS)
                                }
                            }
                        }

                        AdminSection.GAMES -> AdminGamesListScreen(
                            games = uiState.games,
                            gameImageUrls = uiState.gameImageUrls,
                            isCloudLive = uiState.isCloudLive,
                            isAdminSignedIn = uiState.isAdminSignedIn,
                            onAddGameClick = { viewModel.selectSection(AdminSection.ADD_GAME) },
                            onSignInClick = triggerGoogleSignIn,
                            onInitCoreGames = viewModel::initCoreGamesInFirestore,
                            onToggleVisibility = viewModel::toggleGameVisibility,
                            onUpdateGameDetails = viewModel::updateGameDetails,
                            onDeleteGameImage = viewModel::deleteGameImage,
                            onDeleteGame = viewModel::deleteGame,
                            onOpenGame = { game ->
                                val target = AdminSection.entries.firstOrNull { it.gameId == game.id }
                                if (target != null) {
                                    viewModel.selectSection(target)
                                }
                            },
                            onShowError = viewModel::emitMessage,
                        )

                        AdminSection.ADD_GAME -> AdminAddGameScreen(
                            isAdminSignedIn = uiState.isAdminSignedIn,
                            onSignInClick = triggerGoogleSignIn,
                            onSaveGame = { title, imageUrl, category, maxMult, minBet, maxBet, visible ->
                                viewModel.createNewGame(
                                    title = title,
                                    imageUrl = imageUrl,
                                    category = category,
                                    maxMultiplier = maxMult,
                                    minBet = minBet,
                                    maxBet = maxBet,
                                    visible = visible,
                                    onSuccess = { viewModel.selectSection(AdminSection.GAMES) },
                                )
                            },
                            onShowError = viewModel::emitMessage,
                        )

                        AdminSection.SPIN_GAME -> AdminSpinGameScreen(
                            items = uiState.spinWheelItems,
                            onAddItem = viewModel::addSpinWheelItem,
                            onUpdateItem = viewModel::updateSpinWheelItem,
                            onDeleteItem = viewModel::deleteSpinWheelItem,
                            onShowError = viewModel::emitMessage,
                            spinGameSetting = uiState.spinGameSetting,
                            onSaveSpinGameSetting = viewModel::saveSpinGameSetting,
                        )

                        AdminSection.LOTTERY_GAME,
                        AdminSection.TEEN_PATTI_GAME,
                        AdminSection.SLOTS_777_GAME,
                        AdminSection.LOTUS_GAME,
                        AdminSection.AVIATOR_GAME,
                        -> {
                            val game = uiState.games.firstOrNull { it.id == section.gameId }
                            val imageUrl = section.gameId?.let { uiState.gameImageUrls[it] }.orEmpty()
                            AdminSingleGameScreen(
                                game = game,
                                imageUrl = imageUrl,
                                fallbackTitle = section.title,
                                onToggleVisibility = viewModel::toggleGameVisibility,
                                onSaveGame = viewModel::saveGame,
                                onUpdateGameDetails = viewModel::updateGameDetails,
                                onDeleteGameImage = viewModel::deleteGameImage,
                                onDeleteGame = viewModel::deleteGame,
                                onShowError = viewModel::emitMessage,
                                aviatorControlPanel = when (section) {
                                    AdminSection.AVIATOR_GAME -> {
                                        {
                                            AdminAviatorControlPanel(
                                                control = uiState.aviatorControl,
                                                liveState = uiState.aviatorLiveState,
                                                activeBets = uiState.aviatorActiveBets,
                                                onToggleAutoSmall = viewModel::toggleAviatorAutoSmall,
                                                onAddManualCrash = viewModel::addAviatorManualCrash,
                                                onTriggerInstantCrash = viewModel::triggerAviatorInstantCrash,
                                                onClearManualCrash = viewModel::clearAviatorManualCrash,
                                                onSaveSequence = viewModel::saveAviatorSequence,
                                                onShowError = viewModel::emitMessage,
                                            )
                                        }
                                    }

                                    AdminSection.SLOTS_777_GAME -> {
                                        {
                                            AdminPukaarReportsPanel(
                                                totalUsers = uiState.totalUsers,
                                                config = uiState.pukaarConfig,
                                                spins = uiState.pukaarSpins,
                                                auditLogs = uiState.adminAuditLogs,
                                                onSaveRtpConfig = viewModel::savePukaarRtpConfig,
                                                onShowError = viewModel::emitMessage,
                                            )
                                        }
                                    }

                                    else -> null
                                },
                            )
                        }

                        AdminSection.SLIDER -> AdminSliderScreen(
                            sliders = uiState.sliders,
                            sliderImageUrls = uiState.sliderImageUrls,
                            onAddSliderClick = { viewModel.selectSection(AdminSection.ADD_SLIDER) },
                            onToggleSlider = viewModel::toggleSlider,
                            onDeleteSlider = viewModel::deleteSlider,
                        )

                        AdminSection.ADD_SLIDER -> AdminAddSliderScreen(
                            isAdminSignedIn = uiState.isAdminSignedIn,
                            onSignInClick = triggerGoogleSignIn,
                            onSaveSlider = { title, message, imageUrl ->
                                viewModel.addSlider(
                                    title = title,
                                    message = message,
                                    imageUrl = imageUrl,
                                    onSuccess = { viewModel.selectSection(AdminSection.SLIDER) },
                                )
                            },
                            onShowError = viewModel::emitMessage,
                        )

                        AdminSection.CONTACT_US -> AdminContactUsScreen(
                            config = uiState.config,
                            chats = uiState.chats,
                            onSaveContact = { viewModel.saveConfig(it, "Support info saved") },
                            onReplyChat = viewModel::replyChat,
                        )

                        AdminSection.APP_SETTING -> AdminAppSettingScreen(
                            config = uiState.config,
                            isCloudLive = uiState.isCloudLive,
                            isFirebaseConfigured = uiState.isFirebaseConfigured,
                            onSaveConfig = viewModel::saveConfig,
                        )

                        AdminSection.APP_UPDATE -> AdminAppUpdateScreen(
                            config = uiState.config,
                            onSaveConfig = viewModel::saveConfig,
                        )

                        AdminSection.ADD_MONEY -> AdminMoneyRequestsScreen(
                            requests = uiState.requests,
                            type = "ADD_MONEY",
                            onApprove = viewModel::approveRequest,
                            onReject = viewModel::rejectRequest,
                            requestDetails = uiState.requestDetails,
                        )

                        AdminSection.ADD_UPI -> AdminAddUpiScreen(
                            upiConfig = uiState.upiConfig,
                            isAdminSignedIn = uiState.isAdminSignedIn,
                            isCloudLive = uiState.isCloudLive,
                            onSignInClick = triggerGoogleSignIn,
                            onSaveUpiConfig = viewModel::saveUpiConfig,
                            onSaveQuickAmounts = viewModel::saveQuickDepositAmounts,
                            onShowError = viewModel::emitMessage,
                        )

                        AdminSection.WITHDRAWAL -> AdminMoneyRequestsScreen(
                            requests = uiState.requests,
                            type = "WITHDRAWAL",
                            onApprove = viewModel::approveRequest,
                            onReject = viewModel::rejectRequest,
                            requestDetails = uiState.requestDetails,
                        )

                        AdminSection.VIP -> AdminVipHubScreen(
                            uiState = uiState,
                            onUpdateTier = viewModel::updateVipTier,
                            onSaveConfig = viewModel::saveConfig,
                            onSaveRewardRule = viewModel::saveRewardsTodayRule,
                            onSaveInviteUrl = viewModel::saveInviteUrl,
                            onSaveInviteChestRule = viewModel::saveInviteChestRule,
                            onDeleteInviteChestRule = viewModel::deleteInviteChestRule,
                            onOpenSection = viewModel::selectSection,
                            onOpenUserDetails = viewModel::openUserDetails,
                        )

                        AdminSection.ADD_PROMO_CODE -> AdminPromoCodeScreen(
                            promos = uiState.promos,
                            onAddPromo = viewModel::addPromo,
                            onTogglePromo = viewModel::togglePromo,
                            onDeletePromo = viewModel::deletePromo,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminTopBar(
    title: String,
    isCloudLive: Boolean,
    isFirebaseConfigured: Boolean,
    isAdminSignedIn: Boolean,
    showBackArrow: Boolean,
    onOpenMenu: () -> Unit,
    onBack: () -> Unit,
    onStatusPillClick: () -> Unit,
    onRefresh: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = AdminColors.Surface,
        border = BorderStroke(1.dp, AdminColors.Border),
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            IconButton(
                onClick = if (showBackArrow) onBack else onOpenMenu,
                modifier = Modifier.testTag(if (showBackArrow) "admin_back_button" else "admin_drawer_button"),
            ) {
                Icon(
                    imageVector = if (showBackArrow) androidx.compose.material.icons.Icons.AutoMirrored.Rounded.ArrowBack else Icons.Rounded.Menu,
                    contentDescription = if (showBackArrow) "Back" else "Open menu",
                    tint = AdminColors.TextPrimary,
                    modifier = Modifier.size(26.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                    color = AdminColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Admin Spin 567",
                    style = MaterialTheme.typography.labelSmall,
                    color = AdminColors.TextMuted,
                )
            }
            val pillBg = if (isCloudLive) AdminColors.EmeraldSoft else AdminColors.AmberSoft
            val pillBorder = if (isCloudLive) AdminColors.EmeraldBorder else AdminColors.AmberBorder
            val pillText = if (isCloudLive) AdminColors.Emerald else AdminColors.Amber
            Surface(
                onClick = onStatusPillClick,
                shape = RoundedCornerShape(999.dp),
                color = pillBg,
                border = BorderStroke(1.dp, pillBorder),
                modifier = Modifier.testTag("admin_status_pill_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(pillText),
                    )
                    Text(
                        text = when {
                            isCloudLive -> "LIVE"
                            !isAdminSignedIn && isFirebaseConfigured -> "SIGN IN"
                            isFirebaseConfigured -> "AUTH"
                            else -> "OFFLINE"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                        color = pillText,
                    )
                }
            }
            IconButton(
                onClick = onRefresh,
                modifier = Modifier.testTag("admin_refresh_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Refresh live Firestore",
                    tint = AdminColors.TextSecondary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
private fun AdminDrawerContent(
    selected: AdminSection,
    isCloudLive: Boolean,
    isAdminSignedIn: Boolean,
    adminEmail: String,
    visibleGames: Int,
    totalGames: Int,
    pendingWithdraw: Int,
    pendingAddMoney: Int,
    openChats: Int,
    onSelect: (AdminSection) -> Unit,
    onSignOut: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminColors.Surface)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Crisp Light Branded Drawer Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(AdminColors.EmeraldSoft)
                .padding(horizontal = 16.dp, vertical = 18.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(AdminColors.Emerald),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AdminPanelSettings,
                        contentDescription = "Admin Spin 567",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Admin Spin 567",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                        color = AdminColors.TextPrimary,
                    )
                    Text(
                        text = when {
                            isCloudLive -> "Live Cloud Firestore"
                            isAdminSignedIn -> "Signed in • Connecting..."
                            else -> "Firestore Not Connected"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (isCloudLive) AdminColors.Emerald else AdminColors.Amber,
                    )
                    if (adminEmail.isNotBlank()) {
                        Text(
                            text = adminEmail,
                            style = MaterialTheme.typography.labelSmall,
                            color = AdminColors.TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = AdminColors.Border)

        var gamesExpanded by remember {
            mutableStateOf(selected == AdminSection.GAMES || selected.gameId != null)
        }
        val arrowRotation by animateFloatAsState(
            targetValue = if (gamesExpanded) 180f else 0f,
            animationSpec = tween(durationMillis = 220),
            label = "games_dropdown_arrow",
        )
        val gameDropdownItems = remember { AdminSection.entries.filter { it.gameId != null } }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            AdminSection.entries.forEach { section ->
                if (section.gameId != null ||
                    section == AdminSection.ADD_GAME ||
                    section == AdminSection.ADD_SLIDER ||
                    section == AdminSection.USER_DETAILS
                ) return@forEach

                if (section == AdminSection.GAMES) {
                    val isGamesActive = selected == AdminSection.GAMES || selected.gameId != null
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("drawer_item_games_dropdown")
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { gamesExpanded = !gamesExpanded },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isGamesActive) AdminColors.EmeraldSoft else Color.Transparent,
                        border = if (isGamesActive) BorderStroke(1.dp, AdminColors.EmeraldBorder) else null,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = section.icon,
                                contentDescription = section.title,
                                tint = if (isGamesActive) AdminColors.Emerald else AdminColors.TextSecondary,
                                modifier = Modifier.size(21.dp),
                            )
                            Text(
                                text = section.title,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (isGamesActive) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = if (isGamesActive) AdminColors.Emerald else AdminColors.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = AdminColors.EmeraldSoft,
                                border = BorderStroke(1.dp, AdminColors.EmeraldBorder),
                            ) {
                                Text(
                                    text = "$visibleGames/$totalGames",
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                    color = AdminColors.Emerald,
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = if (gamesExpanded) "Collapse games" else "Expand games",
                                tint = if (isGamesActive) AdminColors.Emerald else AdminColors.TextSecondary,
                                modifier = Modifier
                                    .size(20.dp)
                                    .rotate(arrowRotation),
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = gamesExpanded,
                        enter = expandVertically(tween(220)) + fadeIn(tween(180)),
                        exit = shrinkVertically(tween(200)) + fadeOut(tween(150)),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 18.dp, top = 2.dp, bottom = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            DrawerNavItem(
                                section = AdminSection.GAMES,
                                label = "All Games",
                                isSelected = selected == AdminSection.GAMES,
                                badge = null,
                                onClick = { onSelect(AdminSection.GAMES) },
                                testTag = "drawer_item_all_games",
                            )
                            gameDropdownItems.forEach { gameSection ->
                                DrawerNavItem(
                                    section = gameSection,
                                    label = gameSection.title,
                                    isSelected = selected == gameSection,
                                    badge = null,
                                    onClick = { onSelect(gameSection) },
                                    testTag = "drawer_item_${gameSection.name.lowercase()}",
                                )
                            }
                        }
                    }
                } else {
                    val isSelected = section == selected
                    val badge = when (section) {
                        AdminSection.WITHDRAWAL -> if (pendingWithdraw > 0) "$pendingWithdraw" else null
                        AdminSection.ADD_MONEY -> if (pendingAddMoney > 0) "$pendingAddMoney" else null
                        AdminSection.CONTACT_US -> if (openChats > 0) "$openChats" else null
                        else -> null
                    }
                    DrawerNavItem(
                        section = section,
                        label = section.title,
                        isSelected = isSelected,
                        badge = badge,
                        onClick = { onSelect(section) },
                        testTag = "drawer_item_${section.name.lowercase()}",
                    )
                }
            }
        }

        HorizontalDivider(color = AdminColors.Border)
        if (isAdminSignedIn) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onSignOut),
                shape = RoundedCornerShape(12.dp),
                color = AdminColors.DangerSoft,
                border = BorderStroke(1.dp, AdminColors.DangerBorder),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Sign out", tint = AdminColors.Danger, modifier = Modifier.size(18.dp))
                    Text("Sign Out", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = AdminColors.Danger)
                }
            }
        }
        Text(
            text = "Pkg: com.spinindiaspin.admin.gkgame",
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelSmall,
            color = AdminColors.TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun DrawerNavItem(
    section: AdminSection,
    label: String,
    isSelected: Boolean,
    badge: String?,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag(testTag)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) AdminColors.EmeraldSoft else Color.Transparent,
        border = if (isSelected) BorderStroke(1.dp, AdminColors.EmeraldBorder) else null,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = section.icon,
                contentDescription = label,
                tint = if (isSelected) AdminColors.Emerald else AdminColors.TextSecondary,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (isSelected) AdminColors.Emerald else AdminColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (badge != null) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = AdminColors.BlueSoft,
                    border = BorderStroke(1.dp, AdminColors.BlueBorder),
                ) {
                    Text(
                        text = badge,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                        color = AdminColors.Blue,
                    )
                }
            }
        }
    }
}
