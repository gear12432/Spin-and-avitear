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
import com.example.firebase.Spin567FirestoreRepository
import com.example.firebase.firebaseSignOut
import com.example.ui.auth.AuthResult
import com.example.ui.auth.AuthStore
import com.example.ui.auth.LoginDialog
import com.example.ui.auth.SignUpFrameDialog
import com.example.ui.auth.Spin567SplashScreen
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
    var isCloudSynced by remember { mutableStateOf(false) }
    var cloudSyncLabel by remember { mutableStateOf("Tap to sign in with Google & save data to Cloud Firestore") }
    var liveMarqueeText by remember {
        mutableStateOf("Latest Update: Welcome to Spin 567  •  New artwork live for Spin Game, Lottery, Teen Patti, 777 Game, Lotus Game & Aviator  •  Play with virtual demo coins for fun!")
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
            if (auth.currentUser == null) {
                isCloudSynced = false
                cloudSyncLabel = "Tap to sign in with Google & save data to Cloud Firestore"
            }
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    // Sync signed-in Firebase user profile, live game visibility, and live sliders from Cloud Firestore
    LaunchedEffect(firebaseUser?.uid) {
        val user = firebaseUser ?: return@LaunchedEffect
        val displayName = user.displayName?.takeIf { it.isNotBlank() }
            ?: authStore.currentUser?.name
            ?: "Player 567"
        lobbyViewModel.updateDisplayName(displayName)
        cloudSyncLabel = "Syncing to Cloud Firestore..."
        val profileResult = firestoreRepository.upsertCurrentUserProfile(
            name = displayName,
            email = user.email.orEmpty(),
            mobile = authStore.currentUser?.mobile.orEmpty(),
            currentBalance = spinState.currentBalance,
            winBalance = spinState.winBalance,
        )
        if (profileResult.isSuccess) {
            isCloudSynced = true
            cloudSyncLabel = "Cloud Synced • $displayName"
        } else {
            isCloudSynced = false
            val reason = profileResult.exceptionOrNull()?.localizedMessage ?: "Check Firestore rules"
            cloudSyncLabel = "Cloud sync error: $reason"
            snackbarHostState.showSnackbar("Firestore save failed: $reason")
        }

        launch {
            firestoreRepository.observeGames()
                .catch { error ->
                    if (error is CancellationException && error.cause == null) throw error
                }
                .collect { remoteGames ->
                    if (remoteGames.isNotEmpty()) {
                        val visibilityMap = remoteGames.associate { it.id to it.visible }
                        lobbyViewModel.applyRemoteGameVisibility(visibilityMap)
                    }
                }
        }

        launch {
            firestoreRepository.observeSliders()
                .catch { error ->
                    if (error is CancellationException && error.cause == null) throw error
                }
                .collect { sliders ->
                    val active = sliders.filter { it.active }
                    if (active.isNotEmpty()) {
                        liveMarqueeText = active.joinToString("  •  ") { "${it.title}: ${it.message}" }
                    }
                }
        }
    }

    // Sync wallet balance updates to Firestore whenever signed in with Firebase Auth
    LaunchedEffect(firebaseUser?.uid, spinState.currentBalance, spinState.winBalance) {
        if (firebaseUser != null) {
            val result = firestoreRepository.syncWalletBalances(
                currentBalance = spinState.currentBalance,
                winBalance = spinState.winBalance,
            )
            if (result.isSuccess && isCloudSynced.not()) {
                isCloudSynced = true
                cloudSyncLabel = "Cloud Synced • ${lobbyState.displayName}"
            }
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

    Crossfade(
        targetState = showSplash,
        animationSpec = tween(350),
        label = "splash_to_lobby",
    ) { splashVisible ->
        if (splashVisible) {
            Spin567SplashScreen(
                onFinished = {
                    showSplash = false
                    val isAuthenticated = firebaseUser != null || authStore.isLoggedIn
                    if (!isAuthenticated) {
                        authDialogMode = AuthDialogMode.SIGN_UP
                    } else {
                        val name = firebaseUser?.displayName?.takeIf { it.isNotBlank() }
                            ?: authStore.currentUser?.name
                        if (!name.isNullOrBlank()) {
                            lobbyViewModel.updateDisplayName(name)
                        }
                    }
                },
            )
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
                                        if (game.launchesLuckyWheel) {
                                            lobbyViewModel.navigateTo(AppDestination.LuckyWheel)
                                        } else {
                                            lobbyViewModel.navigateTo(AppDestination.GameDetail(game.id))
                                        }
                                    },
                                    onFavoriteToggle = lobbyViewModel::toggleFavorite,
                                    onDownloadClick = lobbyViewModel::startDownloadGame,
                                    marqueeText = liveMarqueeText,
                                    isCloudSynced = isCloudSynced,
                                    cloudSyncLabel = cloudSyncLabel,
                                    onCloudSyncClick = {
                                        if (firebaseUser == null) {
                                            authDialogMode = AuthDialogMode.LOGIN
                                        } else {
                                            scope.launch {
                                                val res = firestoreRepository.upsertCurrentUserProfile(
                                                    name = lobbyState.displayName,
                                                    email = firebaseUser?.email.orEmpty(),
                                                    mobile = authStore.currentUser?.mobile.orEmpty(),
                                                    currentBalance = spinState.currentBalance,
                                                    winBalance = spinState.winBalance,
                                                )
                                                if (res.isSuccess) {
                                                    isCloudSynced = true
                                                    cloudSyncLabel = "Cloud Synced • ${lobbyState.displayName}"
                                                    lobbyViewModel.emitMessage("Saved to Cloud Firestore!")
                                                } else {
                                                    val msg = res.exceptionOrNull()?.localizedMessage ?: "Permission denied"
                                                    lobbyViewModel.emitMessage("Cloud sync failed: $msg")
                                                }
                                            }
                                        }
                                    },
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
                                        if (game.launchesLuckyWheel) {
                                            lobbyViewModel.navigateTo(AppDestination.LuckyWheel)
                                        } else {
                                            lobbyViewModel.navigateTo(AppDestination.GameDetail(game.id))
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
                                    val game = lobbyState.games.firstOrNull { it.id == current.gameId }
                                        ?: lobbyState.games.first()
                                    GameDetailScreen(
                                        game = game,
                                        onFavoriteToggle = lobbyViewModel::toggleFavorite,
                                        onDownloadClick = lobbyViewModel::startDownloadGame,
                                        onOpenLuckyWheel = { lobbyViewModel.navigateTo(AppDestination.LuckyWheel) },
                                        onBack = { lobbyViewModel.navigateBack() },
                                    )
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

    when (authDialogMode) {
        AuthDialogMode.SIGN_UP -> SignUpFrameDialog(
            onSignUp = { name, mobile, email, password, confirmPassword ->
                when (val result = authStore.register(name, mobile, email, password, confirmPassword)) {
                    is AuthResult.Success -> {
                        lobbyViewModel.updateDisplayName(result.user.name)
                        authDialogMode = AuthDialogMode.NONE
                        lobbyViewModel.emitMessage("Welcome ${result.user.name}!")
                        null
                    }
                    is AuthResult.Error -> result.message
                }
            },
            onGoogleSignInSuccess = {
                authDialogMode = AuthDialogMode.NONE
                lobbyViewModel.emitMessage("Signed in with Google • Cloud sync active!")
            },
            onSwitchToLogin = { authDialogMode = AuthDialogMode.LOGIN },
        )

        AuthDialogMode.LOGIN -> LoginDialog(
            onLogin = { identifier, password ->
                when (val result = authStore.login(identifier, password)) {
                    is AuthResult.Success -> {
                        lobbyViewModel.updateDisplayName(result.user.name)
                        authDialogMode = AuthDialogMode.NONE
                        lobbyViewModel.emitMessage("Welcome back, ${result.user.name}!")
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

    if (!showSplash && spinState.showAddMoneyDialog && destination != AppDestination.LuckyWheel) {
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

    if (!showSplash && spinState.showResetDialog && destination != AppDestination.LuckyWheel) {
        ResetWalletsDialog(
            onDismiss = spinWinViewModel::dismissResetDialog,
            onConfirmReset = spinWinViewModel::resetWallets,
        )
    }
}
