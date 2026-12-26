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
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Menu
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MidnightBgBottom
import com.example.ui.theme.MidnightBgMid
import com.example.ui.theme.MidnightBgTop
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun AdminApp(
    viewModel: AdminViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    BackHandler(enabled = drawerState.isOpen || uiState.selectedSection != AdminSection.DASHBOARD) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else {
            viewModel.selectSection(AdminSection.DASHBOARD)
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MidnightBgTop,
                drawerContentColor = TextPrimary,
                modifier = Modifier
                    .width(292.dp)
                    .fillMaxHeight(),
            ) {
                AdminDrawerContent(
                    selected = uiState.selectedSection,
                    isCloudLive = uiState.isCloudLive,
                    visibleGames = uiState.visibleGames,
                    totalGames = uiState.totalGames,
                    pendingWithdraw = uiState.pendingWithdrawalRequests,
                    pendingAddMoney = uiState.pendingAddMoneyRequests,
                    openChats = uiState.openChatRequests,
                    onSelect = { section ->
                        viewModel.selectSection(section)
                        scope.launch { drawerState.close() }
                    },
                )
            }
        },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(MidnightBgTop, MidnightBgMid, MidnightBgBottom),
                    ),
                ),
        ) {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    AdminTopBar(
                        title = uiState.selectedSection.title,
                        isCloudLive = uiState.isCloudLive,
                        onOpenMenu = { scope.launch { drawerState.open() } },
                    )
                },
            ) { innerPadding ->
                Crossfade(
                    targetState = uiState.selectedSection,
                    animationSpec = tween(durationMillis = 260),
                    label = "admin_section_crossfade",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) { section ->
                    when (section) {
                        AdminSection.DASHBOARD -> AdminDashboardScreen(
                            uiState = uiState,
                            onNavigate = { viewModel.selectSection(it) },
                        )

                        AdminSection.ALL_USERS -> AdminUsersScreen(
                            users = uiState.users,
                            onAddUser = viewModel::addUser,
                            onToggleBlocked = viewModel::toggleUserBlocked,
                            onUpdateBalance = viewModel::updateUserBalance,
                        )

                        AdminSection.GAMES -> AdminGamesListScreen(
                            games = uiState.games,
                            onToggleVisibility = viewModel::toggleGameVisibility,
                            onOpenGame = { game ->
                                val target = AdminSection.entries.firstOrNull { it.gameId == game.id }
                                if (target != null) {
                                    viewModel.selectSection(target)
                                }
                            },
                        )

                        AdminSection.SPIN_GAME,
                        AdminSection.LOTTERY_GAME,
                        AdminSection.TEEN_PATTI_GAME,
                        AdminSection.SLOTS_777_GAME,
                        AdminSection.LOTUS_GAME,
                        AdminSection.AVIATOR_GAME,
                        -> {
                            val game = uiState.games.firstOrNull { it.id == section.gameId }
                            AdminSingleGameScreen(
                                game = game,
                                fallbackTitle = section.title,
                                onToggleVisibility = viewModel::toggleGameVisibility,
                                onSaveGame = viewModel::saveGame,
                            )
                        }

                        AdminSection.SLIDER -> AdminSliderScreen(
                            sliders = uiState.sliders,
                            onAddSlider = viewModel::addSlider,
                            onToggleSlider = viewModel::toggleSlider,
                            onDeleteSlider = viewModel::deleteSlider,
                        )

                        AdminSection.CONTACT_US -> AdminContactUsScreen(
                            config = uiState.config,
                            chats = uiState.chats,
                            onSaveContact = { viewModel.saveConfig(it, "Support info saved") },
                            onReplyChat = viewModel::replyChat,
                        )

                        AdminSection.APP_SETTING -> AdminAppSettingScreen(
                            config = uiState.config,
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
                        )

                        AdminSection.WITHDRAWAL -> AdminMoneyRequestsScreen(
                            requests = uiState.requests,
                            type = "WITHDRAWAL",
                            onApprove = viewModel::approveRequest,
                            onReject = viewModel::rejectRequest,
                        )

                        AdminSection.VIP -> AdminVipScreen(
                            tiers = uiState.vipTiers,
                            onUpdateTier = viewModel::updateVipTier,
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
    onOpenMenu: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SurfaceCard.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, SurfaceBorder.copy(alpha = 0.7f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            IconButton(
                onClick = onOpenMenu,
                modifier = Modifier.testTag("admin_drawer_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Menu,
                    contentDescription = "Open menu",
                    tint = GoldBright,
                    modifier = Modifier.size(26.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Admin Spin 567",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldPrimary,
                )
            }
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = EmeraldDeep.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.6f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(EmeraldAccent),
                    )
                    Text(
                        text = if (isCloudLive) "LIVE CLOUD" else "LOCAL",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                        color = EmeraldAccent,
                    )
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
        }
    }
}

@Composable
private fun AdminDrawerContent(
    selected: AdminSection,
    isCloudLive: Boolean,
    visibleGames: Int,
    totalGames: Int,
    pendingWithdraw: Int,
    pendingAddMoney: Int,
    openChats: Int,
    onSelect: (AdminSection) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Branded Drawer Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(EmeraldDeep, SurfaceCardElevated),
                    ),
                )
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
                        .background(GoldPrimary.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AdminPanelSettings,
                        contentDescription = "Admin Spin 567",
                        tint = GoldBright,
                        modifier = Modifier.size(28.dp),
                    )
                }
                Column {
                    Text(
                        text = "Admin Spin 567",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                        color = GoldBright,
                    )
                    Text(
                        text = if (isCloudLive) "Live Cloud Firestore" else "Local Live Mode",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldAccent,
                    )
                }
            }
        }

        HorizontalDivider(color = SurfaceBorder.copy(alpha = 0.6f))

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
                // Individual game screens live inside the Games dropdown
                if (section.gameId != null) return@forEach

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
                        color = if (isGamesActive) GoldPrimary.copy(alpha = 0.18f) else Color.Transparent,
                        border = if (isGamesActive) BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.55f)) else null,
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
                                tint = if (isGamesActive) GoldBright else TextSecondary,
                                modifier = Modifier.size(21.dp),
                            )
                            Text(
                                text = section.title,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (isGamesActive) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = if (isGamesActive) GoldBright else TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = EmeraldAccent.copy(alpha = 0.2f),
                            ) {
                                Text(
                                    text = "$visibleGames/$totalGames",
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                    color = EmeraldAccent,
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = if (gamesExpanded) "Collapse games" else "Expand games",
                                tint = if (isGamesActive) GoldBright else TextSecondary,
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
                            // First item: All Games Overview with Show/Hide Switches
                            DrawerNavItem(
                                section = AdminSection.GAMES,
                                label = "All Games",
                                isSelected = selected == AdminSection.GAMES,
                                badge = null,
                                onClick = { onSelect(AdminSection.GAMES) },
                                testTag = "drawer_item_all_games",
                            )
                            // Every individual game inside dropdown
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

        HorizontalDivider(color = SurfaceBorder.copy(alpha = 0.4f))
        Text(
            text = "Pkg: com.spinindiaspin.admin.gkgame",
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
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
        color = if (isSelected) GoldPrimary.copy(alpha = 0.18f) else Color.Transparent,
        border = if (isSelected) BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.55f)) else null,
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
                tint = if (isSelected) GoldBright else TextSecondary,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (isSelected) GoldBright else TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (badge != null) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = CyanGlow.copy(alpha = 0.2f),
                ) {
                    Text(
                        text = badge,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                        color = CyanGlow,
                    )
                }
            }
        }
    }
}
