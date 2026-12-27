package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.firebase.FsGameHistory
import com.example.firebase.FsLobbySlider
import com.example.firebase.GameImageCodec
import com.example.firebase.Spin567FirestoreRepository
import com.example.firebase.firebaseSignOut
import com.example.ui.auth.AuthResult
import com.example.ui.auth.AuthStore
import com.example.ui.auth.LoginDialog
import com.example.ui.auth.SignUpFrameDialog
import com.example.ui.auth.Spin567SplashScreen
import com.example.ui.aviator.AviatorGameScreen
import com.example.ui.diamond777.Diamond777GameScreen
import com.example.ui.components.AddMoneyDialog
import com.example.ui.components.ResetWalletsDialog
import com.example.ui.lobby.AddCoinsScreen
import com.example.ui.lobby.AppDestination
import com.example.ui.lobby.BankScreen
import com.example.ui.lobby.CategoryGamesScreen
import com.example.ui.lobby.EventsScreen
import com.example.ui.lobby.GameDetailScreen
import com.example.ui.lobby.JackpotDetailScreen
import com.example.ui.lobby.JalsaEventScreen
import com.example.ui.lobby.JungleLobbyBackground
import com.example.ui.lobby.LobbyHomeScreen
import com.example.ui.lobby.LobbyViewModel
import com.example.ui.lobby.NotificationsScreen
import com.example.ui.lobby.ProfileScreen
import com.example.ui.lobby.ReferEarnScreen
import com.example.ui.lobby.SettingsScreen
import com.example.ui.lobby.VipInfoScreen
import com.example.ui.viewmodel.SpinWinEvent
import com.example.ui.viewmodel.SpinWinViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

private enum class AuthDialogMode {
    NONE,
    SIGN_UP,
    LOGIN,
}

@Composable
fun Spin567App(
    lobbyViewModel: LobbyViewModel,
    spinWinViewModel: SpinWinViewModel,
    authStore: AuthStore,
    firestoreRepository: Spin567FirestoreRepository,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var showSplash by remember { mutableStateOf(true) }
    var authDialogMode by remember { mutableStateOf(AuthDialogMode.NONE) }
    var firebaseUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var cloudProfileSyncedForUid by remember { mutableStateOf<String?>(null) }
    var gamesRetryTick by remember { mutableStateOf(0) }
    var liveSliders by remember { mutableStateOf<List<FsLobbySlider>>(emptyList()) }
    var myGameHistory by remember { mutableStateOf<List<FsGameHistory>>(emptyList()) }
    var aviatorControl by remember { mutableStateOf<com.example.firebase.FsAviatorControl?>(null) }
    var liveMarqueeText by remember {
        mutableStateOf("Welcome to Spin 567  •  Live updates from Admin")
    }

    val lobbyState by lobbyViewModel.uiState.collectAsStateWithLifecycle()
    val backStack by lobbyViewModel.backStack.collectAsStateWithLifecycle()
    val spinState by spinWinViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val destination = backStack.lastOrNull() ?: AppDestination.Lobby

    // Real-time Firebase Auth session listener
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            firebaseUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    // Real-time public game catalog & sliders stream immediately (zero hardcoded demo games)
    LaunchedEffect(gamesRetryTick) {
        lobbyViewModel.setGamesLoading()
        launch {
            firestoreRepository.observePublicGames()
                .catch { error ->
                    if (error is CancellationException && error.cause == null) throw error
                    lobbyViewModel.setGamesError(
                        error.localizedMessage ?: "Check Firestore rules for public read access on /games.",
                    )
                }
                .collect { remoteGames ->
                    lobbyViewModel.applyRemoteGameConfigs(remoteGames)
                }
        }

        launch {
            firestoreRepository.observePublicSliders()
                .catch { error ->
                    if (error is CancellationException && error.cause == null) throw error
                }
                .collect { sliders ->
                    val active = sliders
                        .filter { it.active }
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                    liveSliders = active
                    liveMarqueeText = if (active.isNotEmpty()) {
                        active.joinToString("  •  ") { "${it.title}: ${it.message}" }
                    } else {
                        "Welcome to Spin 567  •  Live updates from Admin"
                    }
                }
        }
    }

    // Sync signed-in Firebase user profile (creates new user at ₹0, preserves existing user's cloud balance)
    LaunchedEffect(firebaseUser?.uid) {
        val user = firebaseUser
        if (user == null) {
            cloudProfileSyncedForUid = null
            if (!showSplash && authDialogMode == AuthDialogMode.NONE) {
                authDialogMode = AuthDialogMode.SIGN_UP
            }
            return@LaunchedEffect
        }
        cloudProfileSyncedForUid = null
        authDialogMode = AuthDialogMode.NONE
        val savedLocal = authStore.currentUser
        val displayName = savedLocal?.name?.takeIf { it.isNotBlank() }
            ?: user.displayName?.takeIf { it.isNotBlank() }
            ?: "Player 567"
        val emailToSave = savedLocal?.email?.takeIf { it.isNotBlank() } ?: user.email.orEmpty()
        val mobileToSave = savedLocal?.mobile.orEmpty()
        lobbyViewModel.updateDisplayName(displayName)
        val profileResult = firestoreRepository.upsertCurrentUserProfile(
            name = displayName,
            email = emailToSave,
            mobile = mobileToSave,
        )
        if (profileResult.isSuccess) {
            val syncedProfile = profileResult.getOrThrow()
            spinWinViewModel.applyCloudBalances(
                currentBalance = syncedProfile.currentBalance,
                winBalance = syncedProfile.winBalance,
            )
            lobbyViewModel.updateDisplayName(syncedProfile.name.ifBlank { displayName })
            cloudProfileSyncedForUid = user.uid
        } else {
            val reason = profileResult.exceptionOrNull()?.localizedMessage ?: "Check Firestore rules"
            snackbarHostState.showSnackbar("Firestore save failed: $reason")
        }
    }

    // Sync wallet balance updates to Firestore only after initial profile load for this UID completes
    LaunchedEffect(firebaseUser?.uid, cloudProfileSyncedForUid, spinState.currentBalance, spinState.winBalance) {
        val uid = firebaseUser?.uid ?: return@LaunchedEffect
        if (cloudProfileSyncedForUid == uid) {
            firestoreRepository.syncWalletBalances(
                currentBalance = spinState.currentBalance,
                winBalance = spinState.winBalance,
            )
        }
    }

    // Stream signed-in user's real-time game history for Aviator Details / My Bets tab
    LaunchedEffect(firebaseUser?.uid, cloudProfileSyncedForUid) {
        val uid = firebaseUser?.uid
        if (uid == null || cloudProfileSyncedForUid != uid) {
            myGameHistory = emptyList()
            return@LaunchedEffect
        }
        firestoreRepository.observeMyGameHistory()
            .catch { error ->
                if (error is CancellationException && error.cause == null) throw error
            }
            .collect { rows ->
                myGameHistory = rows.sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            }
    }

    // Stream real-time Admin Aviator control (Auto Small switch, sequence, manual crash override)
    LaunchedEffect(firebaseUser?.uid, cloudProfileSyncedForUid) {
        val uid = firebaseUser?.uid
        if (uid == null || cloudProfileSyncedForUid != uid) {
            aviatorControl = null
            return@LaunchedEffect
        }
        firestoreRepository.observeAviatorControl()
            .catch { error ->
                if (error is CancellationException && error.cause == null) throw error
            }
            .collect { ctrl ->
                aviatorControl = ctrl
            }
    }

    // Handle system back cleanly on every secondary screen
    BackHandler(enabled = !showSplash && authDialogMode == AuthDialogMode.NONE && backStack.size > 1) {
        lobbyViewModel.navigateBack()
    }

    LaunchedEffect(lobbyViewModel) {
        lobbyViewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }
    LaunchedEffect(spinWinViewModel) {
        spinWinViewModel.events.collect { event ->
            if (event is SpinWinEvent.ShowMessage) {
                snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    // Record real Spin Wheel results to Cloud Firestore game_history for Admin visibility
    LaunchedEffect(spinState.lastResult?.transactionId, firebaseUser?.uid) {
        val result = spinState.lastResult ?: return@LaunchedEffect
        if (firebaseUser != null && result.timestamp > 0L && result.winAmount >= 0L) {
            firestoreRepository.recordGameHistory(
                userName = lobbyState.displayName,
                gameName = "Spin Game",
                betAmount = result.betAmount,
                multiplier = "${result.multiplier}x",
                resultAmount = result.winAmount,
                status = if (result.winAmount >= result.betAmount) "WIN" else "LOSS",
            )
        }
    }

    Crossfade(
        targetState = showSplash,
        animationSpec = tween(350),
        label = "splash_to_lobby",
    ) { splashVisible ->
        if (splashVisible) {
            Spin567SplashScreen(
                onFinished = {
                    showSplash = false
                    val signedInUser = Firebase.auth.currentUser
                    firebaseUser = signedInUser
                    if (signedInUser == null) {
                        authDialogMode = AuthDialogMode.SIGN_UP
                    } else {
                        authDialogMode = AuthDialogMode.NONE
                        val name = signedInUser.displayName?.takeIf { it.isNotBlank() }
                            ?: authStore.currentUser?.name
                        if (!name.isNullOrBlank()) {
                            lobbyViewModel.updateDisplayName(name)
                        }
                    }
                },
            )
        } else if (firebaseUser == null) {
            // Strict auth gate: never render Home Screen for unauthenticated users
            Box(modifier = Modifier.fillMaxSize()) {
                JungleLobbyBackground()
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Color.Transparent,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                ) { _ -> }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                JungleLobbyBackground()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Color.Transparent,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = innerPadding.calculateBottomPadding()),
                    ) {
                        Crossfade(
                            targetState = destination,
                            animationSpec = tween(220),
                            label = "screen_crossfade",
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                        ) { current ->
                            when (current) {
                                AppDestination.Lobby -> LobbyHomeScreen(
                                    lobbyState = lobbyState,
                                    totalBalance = spinState.totalAvailableBalance,
                                    onProfileClick = {
                                        lobbyViewModel.clearProfileBadge()
                                        lobbyViewModel.navigateTo(AppDestination.Profile)
                                    },
                                    onVipClick = { lobbyViewModel.navigateTo(AppDestination.VipInfo) },
                                    onAddCoinsClick = { lobbyViewModel.navigateTo(AppDestination.AddCoins) },
                                    onNotificationsClick = { lobbyViewModel.navigateTo(AppDestination.Notifications) },
                                    onSettingsClick = { lobbyViewModel.navigateTo(AppDestination.Settings) },
                                    onAviatorBannerClick = { lobbyViewModel.navigateTo(AppDestination.GameDetail("aviator")) },
                                    onGameCardClick = { game ->
                                        when {
                                            game.launchesLuckyWheel -> lobbyViewModel.navigateTo(AppDestination.LuckyWheel)
                                            GameImageCodec.isAviatorGame(game.id, game.title) ->
                                                lobbyViewModel.navigateTo(AppDestination.GameDetail("aviator"))
                                            GameImageCodec.isPukarOrDiamond777Game(game.id, game.title) ->
                                                lobbyViewModel.navigateTo(AppDestination.GameDetail("slots_777"))
                                            else -> lobbyViewModel.navigateTo(AppDestination.GameDetail(game.id))
                                        }
                                    },
                                    onFavoriteToggle = lobbyViewModel::toggleFavorite,
                                    onDownloadClick = lobbyViewModel::startDownloadGame,
                                    onRetryGames = { gamesRetryTick += 1 },
                                    sliders = liveSliders,
                                    onSliderClick = { slider ->
                                        val lower = slider.title.lowercase()
                                        when {
                                            GameImageCodec.isAviatorGame("", slider.title) ->
                                                lobbyViewModel.navigateTo(AppDestination.GameDetail("aviator"))
                                            GameImageCodec.isPukarOrDiamond777Game("", slider.title) ->
                                                lobbyViewModel.navigateTo(AppDestination.GameDetail("slots_777"))
                                            "spin" in lower -> lobbyViewModel.navigateTo(AppDestination.LuckyWheel)
                                            "lottery" in lower -> lobbyViewModel.navigateTo(AppDestination.GameDetail("lottery_game"))
                                            "teen patti" in lower -> lobbyViewModel.navigateTo(AppDestination.GameDetail("teen_patti"))
                                            "lotus" in lower -> lobbyViewModel.navigateTo(AppDestination.GameDetail("lotus_game"))
                                            else -> lobbyViewModel.emitMessage("${slider.title}: ${slider.message}")
                                        }
                                    },
                                    marqueeText = liveMarqueeText,
                                )

                                AppDestination.Profile -> ProfileScreen(
                                    lobbyState = lobbyState,
                                    spinState = spinState,
                                    onBack = { lobbyViewModel.navigateBack() },
                                    onOpenVip = { lobbyViewModel.navigateTo(AppDestination.VipInfo) },
                                    onOpenBank = { lobbyViewModel.navigateTo(AppDestination.Bank) },
                                )

                                AppDestination.VipInfo -> VipInfoScreen(
                                    lobbyState = lobbyState,
                                    onClaimDailyBonus = {
                                        lobbyViewModel.markVipDailyClaimed()
                                        spinWinViewModel.addMoney(500L)
                                        if (firebaseUser != null) {
                                            scope.launch {
                                                firestoreRepository.submitWalletRequest(
                                                    type = "ADD_MONEY",
                                                    amount = 500L,
                                                    userName = lobbyState.displayName,
                                                    note = "VIP Daily Bonus Claim",
                                                )
                                            }
                                        }
                                    },
                                    onBack = { lobbyViewModel.navigateBack() },
                                )

                                AppDestination.AddCoins -> AddCoinsScreen(
                                    currentBalance = spinState.currentBalance,
                                    onAddCoins = { amount ->
                                        spinWinViewModel.addMoney(amount)
                                        if (firebaseUser != null) {
                                            scope.launch {
                                                firestoreRepository.submitWalletRequest(
                                                    type = "ADD_MONEY",
                                                    amount = amount,
                                                    userName = lobbyState.displayName,
                                                    note = "In-app coin top-up",
                                                )
                                            }
                                        }
                                    },
                                    onBack = { lobbyViewModel.navigateBack() },
                                )

                                AppDestination.Notifications -> NotificationsScreen(
                                    lobbyState = lobbyState,
                                    onMarkAllRead = lobbyViewModel::markAllNotificationsRead,
                                    onItemClick = lobbyViewModel::markNotificationRead,
                                    onBack = { lobbyViewModel.navigateBack() },
                                )

                                AppDestination.Settings -> SettingsScreen(
                                    hapticsEnabled = spinState.hapticsEnabled,
                                    soundEnabled = lobbyState.soundEffectsEnabled,
                                    onToggleHaptics = spinWinViewModel::toggleHaptics,
                                    onToggleSound = lobbyViewModel::toggleSoundEffects,
                                    onResetWallets = spinWinViewModel::openResetDialog,
                                    onLogout = {
                                        authStore.logout()
                                        cloudProfileSyncedForUid = null
                                        spinWinViewModel.applyCloudBalances(currentBalance = 0L, winBalance = 0L)
                                        firebaseSignOut(
                                            credentialManager = credentialManager,
                                            scope = scope,
                                            onSignOutComplete = {
                                                lobbyViewModel.navigateTo(AppDestination.Lobby)
                                                authDialogMode = AuthDialogMode.LOGIN
                                            },
                                        )
                                    },
                                    onBack = { lobbyViewModel.navigateBack() },
                                )

                                is AppDestination.Category -> CategoryGamesScreen(
                                    category = current.category,
                                    games = lobbyState.games,
                                    onGameClick = { game ->
                                        when {
                                            game.launchesLuckyWheel -> lobbyViewModel.navigateTo(AppDestination.LuckyWheel)
                                            GameImageCodec.isAviatorGame(game.id, game.title) ->
                                                lobbyViewModel.navigateTo(AppDestination.GameDetail("aviator"))
                                            GameImageCodec.isPukarOrDiamond777Game(game.id, game.title) ->
                                                lobbyViewModel.navigateTo(AppDestination.GameDetail("slots_777"))
                                            else -> lobbyViewModel.navigateTo(AppDestination.GameDetail(game.id))
                                        }
                                    },
                                    onFavoriteToggle = lobbyViewModel::toggleFavorite,
                                    onDownloadClick = lobbyViewModel::startDownloadGame,
                                    onBack = { lobbyViewModel.navigateBack() },
                                )

                                AppDestination.JackpotDetail -> JackpotDetailScreen(
                                    lobbyState = lobbyState,
                                    onBuyTicket = lobbyViewModel::buyVirtualLottoTicket,
                                    onBack = { lobbyViewModel.navigateBack() },
                                )

                                AppDestination.JalsaEvent -> JalsaEventScreen(
                                    lobbyState = lobbyState,
                                    onJoinJalsa = lobbyViewModel::joinJalsaEvent,
                                    onOpenLuckyWheel = { lobbyViewModel.navigateTo(AppDestination.LuckyWheel) },
                                    onBack = { lobbyViewModel.navigateBack() },
                                )

                                is AppDestination.GameDetail -> {
                                    val matchedGame = lobbyState.games.firstOrNull { it.id == current.gameId }
                                    if (GameImageCodec.isAviatorGame(current.gameId, matchedGame?.title.orEmpty())) {
                                        AviatorGameScreen(
                                            totalBalance = spinState.totalAvailableBalance,
                                            soundEnabled = lobbyState.soundEffectsEnabled,
                                            unreadInboxCount = lobbyState.unreadNotificationCount,
                                            myGameHistory = myGameHistory,
                                            aviatorControl = aviatorControl,
                                            onPublishLiveState = { status, mult, round ->
                                                if (firebaseUser != null) {
                                                    scope.launch {
                                                        firestoreRepository.publishAviatorLiveState(status, mult, round)
                                                    }
                                                }
                                            },
                                            onSyncActiveBet = { betAmount, status, round ->
                                                if (firebaseUser != null) {
                                                    scope.launch {
                                                        firestoreRepository.upsertMyAviatorBet(
                                                            userName = lobbyState.displayName,
                                                            betAmount = betAmount,
                                                            status = status,
                                                            roundNumber = round,
                                                        )
                                                    }
                                                }
                                            },
                                            onClearActiveBet = {
                                                if (firebaseUser != null) {
                                                    scope.launch {
                                                        firestoreRepository.clearMyAviatorBet()
                                                    }
                                                }
                                            },
                                            onBackToLobby = { lobbyViewModel.navigateBack() },
                                            onAddMoneyClick = spinWinViewModel::openAddMoneyDialog,
                                            onOpenNotifications = { lobbyViewModel.navigateTo(AppDestination.Notifications) },
                                            onToggleSound = lobbyViewModel::toggleSoundEffects,
                                            onSendSupportMessage = { message ->
                                                if (firebaseUser == null) {
                                                    false
                                                } else {
                                                    firestoreRepository.submitSupportChat(
                                                        userName = lobbyState.displayName,
                                                        message = message,
                                                    ).isSuccess
                                                }
                                            },
                                            onPlaceBet = { amount -> spinWinViewModel.placeGameBet(amount) },
                                            onRefundBet = { amount -> spinWinViewModel.refundGameBet(amount) },
                                            onCreditWin = { bet, win, multInt ->
                                                spinWinViewModel.creditGameWin(bet, win, multInt)
                                            },
                                            onRecordRoundHistory = { gameName, bet, multStr, resultAmt, status ->
                                                if (firebaseUser != null) {
                                                    scope.launch {
                                                        firestoreRepository.recordGameHistory(
                                                            userName = lobbyState.displayName,
                                                            gameName = gameName,
                                                            betAmount = bet,
                                                            multiplier = multStr,
                                                            resultAmount = resultAmt,
                                                            status = status,
                                                        )
                                                    }
                                                }
                                            },
                                            onShowMessage = lobbyViewModel::emitMessage,
                                        )
                                    } else if (GameImageCodec.isPukarOrDiamond777Game(current.gameId, matchedGame?.title.orEmpty())) {
                                        Diamond777GameScreen(
                                            totalBalance = spinState.totalAvailableBalance,
                                            soundEnabled = lobbyState.soundEffectsEnabled,
                                            unreadInboxCount = lobbyState.unreadNotificationCount,
                                            myGameHistory = myGameHistory,
                                            onBackToLobby = { lobbyViewModel.navigateBack() },
                                            onAddMoneyClick = spinWinViewModel::openAddMoneyDialog,
                                            onOpenNotifications = { lobbyViewModel.navigateTo(AppDestination.Notifications) },
                                            onToggleSound = lobbyViewModel::toggleSoundEffects,
                                            onSendSupportMessage = { message ->
                                                if (firebaseUser == null) {
                                                    false
                                                } else {
                                                    firestoreRepository.submitSupportChat(
                                                        userName = lobbyState.displayName,
                                                        message = message,
                                                    ).isSuccess
                                                }
                                            },
                                            onPlaceBet = { amount -> spinWinViewModel.placeGameBet(amount) },
                                            onCreditWin = { bet, win, multInt ->
                                                spinWinViewModel.creditGameWin(bet, win, multInt)
                                            },
                                            onRecordRoundHistory = { gameName, bet, multStr, resultAmt, status ->
                                                if (firebaseUser != null) {
                                                    scope.launch {
                                                        firestoreRepository.recordGameHistory(
                                                            userName = lobbyState.displayName,
                                                            gameName = gameName,
                                                            betAmount = bet,
                                                            multiplier = multStr,
                                                            resultAmount = resultAmt,
                                                            status = status,
                                                        )
                                                    }
                                                }
                                            },
                                            onShowMessage = lobbyViewModel::emitMessage,
                                        )
                                    } else {
                                        val game = lobbyState.games.firstOrNull { it.id == current.gameId }
                                            ?: lobbyState.games.firstOrNull()
                                        if (game != null) {
                                            GameDetailScreen(
                                                game = game,
                                                onFavoriteToggle = lobbyViewModel::toggleFavorite,
                                                onDownloadClick = lobbyViewModel::startDownloadGame,
                                                onOpenLuckyWheel = { lobbyViewModel.navigateTo(AppDestination.LuckyWheel) },
                                                onBack = { lobbyViewModel.navigateBack() },
                                            )
                                        } else {
                                            LaunchedEffect(Unit) { lobbyViewModel.navigateBack() }
                                        }
                                    }
                                }

                                AppDestination.Bank -> BankScreen(
                                    spinState = spinState,
                                    onAddMoneyClick = spinWinViewModel::openAddMoneyDialog,
                                    onTransferWinClick = spinWinViewModel::transferWinToCurrent,
                                    onBack = { lobbyViewModel.navigateBack() },
                                )

                                AppDestination.LuckyWheel -> SpinWinRoute(viewModel = spinWinViewModel)

                                AppDestination.ReferEarn -> ReferEarnScreen(
                                    lobbyState = lobbyState,
                                    onCopyMessage = lobbyViewModel::emitMessage,
                                    onBack = { lobbyViewModel.navigateBack() },
                                )

                                AppDestination.Events -> EventsScreen(
                                    lobbyState = lobbyState,
                                    onEventClick = { event -> lobbyViewModel.navigateTo(event.targetDestination) },
                                    onBack = { lobbyViewModel.navigateBack() },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val activeAuthDialog = when {
        showSplash -> AuthDialogMode.NONE
        firebaseUser == null && authDialogMode == AuthDialogMode.NONE -> AuthDialogMode.SIGN_UP
        firebaseUser == null -> authDialogMode
        else -> AuthDialogMode.NONE
    }

    when (activeAuthDialog) {
        AuthDialogMode.SIGN_UP -> SignUpFrameDialog(
            onSignUp = { name, mobile, email, password ->
                when (val result = authStore.register(name, mobile, email, password)) {
                    is AuthResult.Success -> {
                        val user = result.user
                        lobbyViewModel.updateDisplayName(user.name)
                        if (firebaseUser != null) {
                            scope.launch {
                                val res = firestoreRepository.upsertCurrentUserProfile(
                                    name = user.name,
                                    email = user.email,
                                    mobile = user.mobile,
                                )
                                if (res.isSuccess) {
                                    val synced = res.getOrThrow()
                                    spinWinViewModel.applyCloudBalances(
                                        currentBalance = synced.currentBalance,
                                        winBalance = synced.winBalance,
                                    )
                                    authDialogMode = AuthDialogMode.NONE
                                    lobbyViewModel.emitMessage("Welcome ${user.name}! Saved to Cloud Firestore [users] with ₹0 balance.")
                                } else {
                                    val msg = res.exceptionOrNull()?.localizedMessage ?: "Permission denied"
                                    lobbyViewModel.emitMessage("Firestore error: $msg")
                                }
                            }
                        }
                        null
                    }
                    is AuthResult.Error -> result.message
                }
            },
            onGoogleSignInSuccess = {
                authDialogMode = AuthDialogMode.NONE
                lobbyViewModel.emitMessage("Sign up complete • Syncing with Cloud Firestore [users]!")
            },
            onSwitchToLogin = { authDialogMode = AuthDialogMode.LOGIN },
        )

        AuthDialogMode.LOGIN -> LoginDialog(
            onLogin = { identifier, password ->
                when (val result = authStore.login(identifier, password)) {
                    is AuthResult.Success -> {
                        lobbyViewModel.updateDisplayName(result.user.name)
                        if (firebaseUser != null) {
                            authDialogMode = AuthDialogMode.NONE
                            lobbyViewModel.emitMessage("Welcome back, ${result.user.name}!")
                        }
                        null
                    }
                    is AuthResult.Error -> result.message
                }
            },
            onGoogleSignInSuccess = {
                authDialogMode = AuthDialogMode.NONE
                lobbyViewModel.emitMessage("Signed in with Google • Cloud sync active!")
            },
            onSwitchToSignUp = { authDialogMode = AuthDialogMode.SIGN_UP },
        )

        AuthDialogMode.NONE -> Unit
    }

    if (!showSplash && firebaseUser != null && spinState.showAddMoneyDialog && destination != AppDestination.LuckyWheel) {
        AddMoneyDialog(
            currentBalance = spinState.currentBalance,
            onDismiss = spinWinViewModel::dismissAddMoneyDialog,
            onAddMoney = { amount ->
                spinWinViewModel.addMoney(amount)
                if (firebaseUser != null) {
                    scope.launch {
                        firestoreRepository.submitWalletRequest(
                            type = "ADD_MONEY",
                            amount = amount,
                            userName = lobbyState.displayName,
                            note = "Quick wallet top-up",
                        )
                    }
                }
            },
        )
    }

    if (!showSplash && firebaseUser != null && spinState.showResetDialog && destination != AppDestination.LuckyWheel) {
        ResetWalletsDialog(
            onDismiss = spinWinViewModel::dismissResetDialog,
            onConfirmReset = spinWinViewModel::resetWallets,
        )
    }
}
