package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.Spin567AudioManager
import com.example.firebase.FsGameHistory
import com.example.firebase.FsLobbySlider
import com.example.firebase.FsPromoCode
import com.example.firebase.FsSupportChat
import com.example.firebase.FsUpiConfig
import com.example.firebase.FsVipTier
import com.example.firebase.FsWalletRequest
import android.content.Context
import com.example.firebase.GameImageCodec
import com.example.firebase.InviteRewardConfig
import com.example.firebase.RewardTodayCategory
import com.example.firebase.RewardsTodayConfig
import com.example.firebase.Spin567FirestoreRepository
import com.example.firebase.firebaseSignOut
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.ui.auth.AuthResult
import com.example.ui.auth.AuthStore
import com.example.ui.auth.LoginDialog
import com.example.ui.auth.SignUpFrameDialog
import com.example.ui.auth.Spin567SplashScreen
import com.example.ui.andarbahar.AndarBaharGameScreen
import com.example.ui.aviator.AviatorGameScreen
import com.example.ui.colorgame.ColorGameScreen
import com.example.ui.diamond777.Diamond777GameScreen
import com.example.ui.lottery.LotteryGameScreen
import com.example.ui.teenpatti.TeenPattiGameScreen
import com.example.ui.components.AddMoneyDialog
import com.example.ui.components.ResetWalletsDialog
import com.example.ui.lobby.AddCoinsScreen
import com.example.ui.lobby.AppDestination
import com.example.ui.lobby.BankScreen
import com.example.ui.lobby.CategoryGamesScreen
import com.example.ui.lobby.DepositAddMoneyScreen
import com.example.ui.lobby.EventsScreen
import com.example.ui.lobby.GameDetailScreen
import com.example.ui.lobby.JackpotDetailScreen
import com.example.ui.lobby.JalsaEventScreen
import com.example.ui.lobby.JungleLobbyBackground
import com.example.ui.lobby.LobbyHomeScreen
import com.example.ui.lobby.LobbyViewModel
import com.example.ui.lobby.ContactUsDialog
import com.example.ui.lobby.FreeCashDialog
import com.example.ui.lobby.DEFAULT_INVITE_CHEST_MILESTONES
import com.example.ui.lobby.HomeSideMenuItem
import com.example.ui.lobby.InviteRewardChestDialog
import com.example.ui.lobby.toUiMilestones
import com.example.ui.lobby.LeaderboardScreen
import com.example.ui.lobby.MailGiftGlassDialog
import com.example.ui.lobby.MonthlyCardsScreen
import com.example.ui.lobby.MyTransactionsScreen
import com.example.ui.lobby.NoticeScreen
import com.example.ui.lobby.NotificationsScreen
import com.example.ui.lobby.PaymentQrScreen
import com.example.ui.lobby.ProfileScreen
import com.example.ui.lobby.PromoCodeScreen
import com.example.ui.lobby.ReferEarnScreen
import com.example.ui.lobby.RewardTodayRowState
import com.example.ui.lobby.RewardsTodayDialog
import com.example.ui.lobby.SettingsGlassDialog
import com.example.ui.lobby.SettingsScreen
import com.example.ui.lobby.VipPrivilegeDialog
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
    var myWalletRequests by remember { mutableStateOf<List<FsWalletRequest>>(emptyList()) }
    var mySupportChats by remember { mutableStateOf<List<FsSupportChat>>(emptyList()) }
    var livePromos by remember { mutableStateOf<List<FsPromoCode>>(emptyList()) }
    var aviatorControl by remember { mutableStateOf<com.example.firebase.FsAviatorControl?>(null) }
    var pukaarConfig by remember { mutableStateOf(com.example.firebase.FsPukaarConfig()) }
    var myPukaarStats by remember { mutableStateOf(com.example.firebase.FsPukaarUserStats()) }
    var liveMarqueeText by remember {
        mutableStateOf("Welcome to Spin 567  •  Live updates from Admin")
    }
    var showSettingsGlassDialog by remember { mutableStateOf(false) }
    var showMailGlassDialog by remember { mutableStateOf(false) }
    var showVipDialog by remember { mutableStateOf(false) }
    var showRewardsTodayDialog by remember { mutableStateOf(false) }
    var showContactUsDialog by remember { mutableStateOf(false) }
    var showInviteRewardDialog by remember { mutableStateOf(false) }
    var showFreeCashDialog by remember { mutableStateOf(false) }
    var liveVipTiers by remember { mutableStateOf<List<FsVipTier>>(emptyList()) }
    var liveUpiConfig by remember { mutableStateOf(FsUpiConfig()) }
    var liveRewardsTodayConfig by remember { mutableStateOf(RewardsTodayConfig()) }
    var liveInviteRewardConfig by remember { mutableStateOf(InviteRewardConfig()) }
    val rewardsPrefs = remember(context) {
        context.getSharedPreferences("spin567_rewards_today", Context.MODE_PRIVATE)
    }
    var rewardsClaimsRevision by remember { mutableStateOf(0) }
    val inviteChestPrefs = remember(context) {
        context.getSharedPreferences("spin567_invite_chests", Context.MODE_PRIVATE)
    }
    var inviteClaimsRevision by remember { mutableStateOf(0) }
    val freeCashPrefs = remember(context) {
        context.getSharedPreferences("spin567_free_cash", Context.MODE_PRIVATE)
    }
    var freeCashRevision by remember { mutableStateOf(0) }
    var sessionTotalDeposits by remember { mutableStateOf(0.0) }
    var vipClaimedLevelUp by remember { mutableStateOf(false) }
    var vipClaimedWeekly by remember { mutableStateOf(false) }
    var vipClaimedMonthly by remember { mutableStateOf(false) }
    var infoPopup by remember { mutableStateOf<Pair<String, String>?>(null) }

    val lobbyState by lobbyViewModel.uiState.collectAsStateWithLifecycle()
    val backStack by lobbyViewModel.backStack.collectAsStateWithLifecycle()
    val spinState by spinWinViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val destination = backStack.lastOrNull() ?: AppDestination.Lobby
    val lifecycleOwner = LocalLifecycleOwner.current
    val homeAudioManager = remember(context) { Spin567AudioManager(context.applicationContext) }
    var isAppInForeground by remember { mutableStateOf(true) }

    DisposableEffect(lifecycleOwner, homeAudioManager) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> isAppInForeground = true
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> isAppInForeground = false
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            homeAudioManager.releaseAll()
        }
    }

    LaunchedEffect(homeAudioManager) {
        homeAudioManager.warmupUiSounds()
    }

    // Auto-play home.mp3 across all screens after splash screen finishes (respecting Settings Music switch)
    LaunchedEffect(showSplash, isAppInForeground, lobbyState.musicEnabled) {
        val shouldPlayHomeMusic = !showSplash && isAppInForeground && lobbyState.musicEnabled
        if (shouldPlayHomeMusic) {
            homeAudioManager.startOrResumeHomeMusic()
        } else {
            homeAudioManager.pauseHomeMusic()
        }
    }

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

        launch {
            firestoreRepository.observeSpinWheelItems()
                .catch { error ->
                    if (error is CancellationException && error.cause == null) throw error
                }
                .collect { items ->
                    spinWinViewModel.applyRemoteSpinWheelItems(items)
                }
        }

        launch {
            firestoreRepository.observeSpinGameSetting()
                .catch { error ->
                    if (error is CancellationException && error.cause == null) throw error
                }
                .collect { setting ->
                    spinWinViewModel.applyRemoteSpinGameSetting(setting)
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

    // Real-time cloud profile & wallet listener (Admin credits/debits load instantly in User app!)
    LaunchedEffect(firebaseUser?.uid, cloudProfileSyncedForUid) {
        val uid = firebaseUser?.uid ?: return@LaunchedEffect
        if (cloudProfileSyncedForUid != uid) return@LaunchedEffect
        var lastCloudCurrent: Long? = null
        var lastCloudWin: Long? = null
        firestoreRepository.observeCurrentUserProfile()
            .catch { error ->
                if (error is CancellationException && error.cause == null) throw error
            }
            .collect { profile ->
                if (profile != null) {
                    val prevCur = lastCloudCurrent
                    val prevWin = lastCloudWin
                    if (prevCur != profile.currentBalance || prevWin != profile.winBalance) {
                        spinWinViewModel.applyCloudBalances(
                            currentBalance = profile.currentBalance,
                            winBalance = profile.winBalance,
                        )
                        if (prevCur != null && profile.currentBalance != prevCur) {
                            val diff = profile.currentBalance - prevCur
                            if (diff > 0L) {
                                scope.launch {
                                    snackbarHostState.showSnackbar("₹$diff credited to your wallet!")
                                }
                            }
                        }
                        lastCloudCurrent = profile.currentBalance
                        lastCloudWin = profile.winBalance
                    }
                    if (profile.name.isNotBlank()) {
                        lobbyViewModel.updateDisplayName(profile.name)
                    }
                }
            }
    }

    // Push local game bets/wins/refunds atomically via Firestore transaction (never overwrites Admin credits!)
    LaunchedEffect(firebaseUser?.uid, cloudProfileSyncedForUid) {
        val uid = firebaseUser?.uid ?: return@LaunchedEffect
        if (cloudProfileSyncedForUid != uid) return@LaunchedEffect
        spinWinViewModel.localWalletDeltas.collect { (deltaCurrent, deltaWin) ->
            firestoreRepository.adjustMyWalletBalancesAtomic(
                deltaCurrent = deltaCurrent,
                deltaWin = deltaWin,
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

    // Stream signed-in user's real-time Deposit & Withdrawal requests for My Transactions screen
    LaunchedEffect(firebaseUser?.uid, cloudProfileSyncedForUid) {
        val uid = firebaseUser?.uid
        if (uid == null || cloudProfileSyncedForUid != uid) {
            myWalletRequests = emptyList()
            return@LaunchedEffect
        }
        firestoreRepository.observeMyRequests()
            .catch { error ->
                if (error is CancellationException && error.cause == null) throw error
            }
            .collect { rows ->
                myWalletRequests = rows.sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            }
    }

    // Stream signed-in user's real-time support chats for 24h Contact Us screen
    LaunchedEffect(firebaseUser?.uid, cloudProfileSyncedForUid) {
        val uid = firebaseUser?.uid
        if (uid == null || cloudProfileSyncedForUid != uid) {
            mySupportChats = emptyList()
            return@LaunchedEffect
        }
        firestoreRepository.observeMyChats()
            .catch { error ->
                if (error is CancellationException && error.cause == null) throw error
            }
            .collect { rows ->
                mySupportChats = rows
            }
    }

    // Stream active promo codes for Promo Code screen when signed in
    LaunchedEffect(firebaseUser?.uid) {
        if (firebaseUser == null) {
            livePromos = emptyList()
            return@LaunchedEffect
        }
        firestoreRepository.observePromos()
            .catch { error ->
                if (error is CancellationException && error.cause == null) throw error
            }
            .collect { rows ->
                livePromos = rows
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

    // Stream real-time disclosed global Pukaar RTP configuration
    LaunchedEffect(Unit) {
        firestoreRepository.observePukaarConfig()
            .catch { error ->
                if (error is CancellationException && error.cause == null) throw error
            }
            .collect { cfg ->
                pukaarConfig = cfg
            }
    }

    // Stream Admin-configured VIP tiers for live VIP Privilege Dialog bonus amounts
    LaunchedEffect(Unit) {
        firestoreRepository.observeVipTiers()
            .catch { error ->
                if (error is CancellationException && error.cause == null) throw error
            }
            .collect { tiers ->
                liveVipTiers = tiers
            }
    }

    // Stream Admin-configured UPI ID, mobile number, and QR image in real time
    LaunchedEffect(Unit) {
        firestoreRepository.observeUpiConfig()
            .catch { error ->
                if (error is CancellationException && error.cause == null) throw error
            }
            .collect { cfg ->
                liveUpiConfig = cfg
            }
    }

    // Stream Admin-configured Rewards Today rules (Levels 1..50) in real time
    LaunchedEffect(Unit) {
        firestoreRepository.observeRewardsTodayConfig()
            .catch { error ->
                if (error is CancellationException && error.cause == null) throw error
            }
            .collect { cfg ->
                liveRewardsTodayConfig = cfg
            }
    }

    // Stream Admin-configured Invite Reward URL & 16 Chest rules in real time
    LaunchedEffect(Unit) {
        firestoreRepository.observeInviteRewardConfig()
            .catch { error ->
                if (error is CancellationException && error.cause == null) throw error
            }
            .collect { cfg ->
                liveInviteRewardConfig = cfg
            }
    }

    // Stream signed-in user's real-time Pukaar stats from Cloud Firestore for 80% Admin Profit / 20% User Payout calculation
    LaunchedEffect(firebaseUser?.uid, cloudProfileSyncedForUid) {
        val uid = firebaseUser?.uid
        if (uid == null || cloudProfileSyncedForUid != uid) {
            myPukaarStats = com.example.firebase.FsPukaarUserStats()
            return@LaunchedEffect
        }
        firestoreRepository.observeMyPukaarStats()
            .catch { error ->
                if (error is CancellationException && error.cause == null) throw error
            }
            .collect { stats ->
                myPukaarStats = stats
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
                        AnimatedContent(
                            targetState = destination,
                            transitionSpec = {
                                val goingHome = targetState == AppDestination.Lobby
                                val slideSpec = tween<androidx.compose.ui.unit.IntOffset>(
                                    durationMillis = 300,
                                    easing = FastOutSlowInEasing,
                                )
                                if (goingHome) {
                                    (slideInHorizontally(slideSpec) { -it / 3 } + fadeIn(tween(240))) togetherWith
                                        (slideOutHorizontally(slideSpec) { it } + fadeOut(tween(240)))
                                } else {
                                    (slideInHorizontally(slideSpec) { it } + fadeIn(tween(240))) togetherWith
                                        (slideOutHorizontally(slideSpec) { -it / 3 } + fadeOut(tween(240)))
                                }
                            },
                            label = "screen_rtl_slide",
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
                                    onVipClick = { showVipDialog = true },
                                    onAddCoinsClick = { lobbyViewModel.navigateTo(AppDestination.AddCoins) },
                                    onNotificationsClick = { showMailGlassDialog = true },
                                    onSettingsClick = { showSettingsGlassDialog = true },
                                    onAviatorBannerClick = { lobbyViewModel.navigateTo(AppDestination.GameDetail("aviator")) },
                                    onGameCardClick = { game ->
                                        when {
                                            GameImageCodec.isAndarBaharGame(game.id, game.title) ->
                                                lobbyViewModel.navigateTo(AppDestination.GameDetail("andar_bahar"))
                                            GameImageCodec.isLotteryGame(game.id, game.title, game.rawCategory) ->
                                                lobbyViewModel.navigateTo(AppDestination.GameDetail("lottery_game"))
                                            GameImageCodec.isAviatorGame(game.id, game.title) ->
                                                lobbyViewModel.navigateTo(AppDestination.GameDetail("aviator"))
                                            GameImageCodec.isTeenPattiGame(game.id, game.title) ->
                                                lobbyViewModel.navigateTo(AppDestination.GameDetail("teen_patti"))
                                            GameImageCodec.isColorGame(game.id, game.title) ->
                                                lobbyViewModel.navigateTo(AppDestination.GameDetail("color_game"))
                                            GameImageCodec.isPukarOrDiamond777Game(game.id, game.title) ->
                                                lobbyViewModel.navigateTo(AppDestination.GameDetail("slots_777"))
                                            game.launchesLuckyWheel ->
                                                lobbyViewModel.navigateTo(AppDestination.LuckyWheel)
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
                                            GameImageCodec.isAndarBaharGame("", slider.title) ->
                                                lobbyViewModel.navigateTo(AppDestination.GameDetail("andar_bahar"))
                                            GameImageCodec.isLotteryGame("", slider.title) ->
                                                lobbyViewModel.navigateTo(AppDestination.GameDetail("lottery_game"))
                                            GameImageCodec.isAviatorGame("", slider.title) ->
                                                lobbyViewModel.navigateTo(AppDestination.GameDetail("aviator"))
                                            GameImageCodec.isTeenPattiGame("", slider.title) ->
                                                lobbyViewModel.navigateTo(AppDestination.GameDetail("teen_patti"))
                                            GameImageCodec.isColorGame("", slider.title) ->
                                                lobbyViewModel.navigateTo(AppDestination.GameDetail("color_game"))
                                            GameImageCodec.isPukarOrDiamond777Game("", slider.title) ->
                                                lobbyViewModel.navigateTo(AppDestination.GameDetail("slots_777"))
                                            "spin" in lower -> lobbyViewModel.navigateTo(AppDestination.LuckyWheel)
                                            "lotus" in lower -> lobbyViewModel.navigateTo(AppDestination.GameDetail("lotus_game"))
                                            else -> lobbyViewModel.emitMessage("${slider.title}: ${slider.message}")
                                        }
                                    },
                                    marqueeText = liveMarqueeText,
                                    onSideMenuItemClick = { menuItem ->
                                        when (menuItem) {
                                            HomeSideMenuItem.FREE_CASH -> showFreeCashDialog = true
                                            HomeSideMenuItem.NOTICE -> lobbyViewModel.navigateTo(AppDestination.Notice)
                                            HomeSideMenuItem.INVITE_REWARD_CHEST -> showInviteRewardDialog = true
                                            HomeSideMenuItem.PROMO_CODE -> lobbyViewModel.navigateTo(AppDestination.PromoCode)
                                            HomeSideMenuItem.CARDS -> lobbyViewModel.navigateTo(AppDestination.MonthlyCards)
                                            HomeSideMenuItem.RECORDS -> lobbyViewModel.navigateTo(AppDestination.Transactions)
                                            HomeSideMenuItem.LEADERBOARD -> lobbyViewModel.navigateTo(AppDestination.Leaderboard)
                                            HomeSideMenuItem.CONTACT_US -> showContactUsDialog = true
                                            HomeSideMenuItem.VIP -> showVipDialog = true
                                            HomeSideMenuItem.REWARDS_TODAY -> showRewardsTodayDialog = true
                                        }
                                    },
                                    onSideMenuOpenSound = {
                                        if (lobbyState.soundEffectsEnabled) homeAudioManager.playOpenSound()
                                    },
                                    onSideMenuCloseSound = {
                                        if (lobbyState.soundEffectsEnabled) homeAudioManager.playCloseSound()
                                    },
                                )

                                AppDestination.Profile -> ProfileScreen(
                                    lobbyState = lobbyState,
                                    spinState = spinState,
                                    onBack = { lobbyViewModel.navigateBack() },
                                    onOpenVip = { showVipDialog = true },
                                    onOpenBank = { lobbyViewModel.navigateTo(AppDestination.Bank) },
                                )

                                AppDestination.VipInfo -> {
                                    LaunchedEffect(Unit) {
                                        showVipDialog = true
                                        lobbyViewModel.navigateBack()
                                    }
                                    Box(modifier = Modifier.fillMaxSize())
                                }

                                AppDestination.AddCoins -> DepositAddMoneyScreen(
                                    currentBalance = spinState.totalAvailableBalance,
                                    onAddCoins = { amount ->
                                        sessionTotalDeposits += amount.toDouble()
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
                                        lobbyViewModel.emitMessage("Added ₹%,d virtual coins!".format(amount))
                                    },
                                    onOpenSupport = { lobbyViewModel.navigateTo(AppDestination.CustomerSupport) },
                                    onBack = { lobbyViewModel.navigateBack() },
                                    onProceedToPayment = { amount ->
                                        lobbyViewModel.navigateTo(AppDestination.PaymentQr(amount))
                                    },
                                    onOpenTransactions = {
                                        lobbyViewModel.navigateTo(AppDestination.Transactions)
                                    },
                                    adminQuickAmounts = liveUpiConfig.quickAmounts,
                                )

                                is AppDestination.PaymentQr -> PaymentQrScreen(
                                    initialAmount = current.amount,
                                    upiConfig = liveUpiConfig,
                                    isSignedIn = firebaseUser != null,
                                    onSubmitDeposit = { amount, utr, proofData, upiIdUsed, mobileVerified, dateTime ->
                                        val res = firestoreRepository.submitWalletRequest(
                                            type = "ADD_MONEY",
                                            amount = amount,
                                            userName = lobbyState.displayName,
                                            note = "UPI Deposit | UTR: $utr | $dateTime",
                                            utrNumber = utr,
                                            proofImageData = proofData,
                                            upiId = upiIdUsed,
                                            mobileVerified = mobileVerified,
                                            dateTime = dateTime,
                                        )
                                        if (res.isSuccess) {
                                            sessionTotalDeposits += amount.toDouble()
                                        }
                                        res
                                    },
                                    onShowMessage = { msg -> lobbyViewModel.emitMessage(msg) },
                                    onRequireSignIn = { authDialogMode = AuthDialogMode.LOGIN },
                                    onBack = { lobbyViewModel.navigateBack() },
                                )

                                AppDestination.Transactions -> MyTransactionsScreen(
                                    requests = myWalletRequests,
                                    gameHistory = myGameHistory,
                                    initialTabIndex = 0,
                                    onContactSupport = { msg ->
                                        if (firebaseUser != null) {
                                            scope.launch {
                                                firestoreRepository.submitSupportChat(
                                                    userName = lobbyState.displayName,
                                                    message = msg,
                                                )
                                            }
                                            lobbyViewModel.navigateTo(AppDestination.CustomerSupport)
                                        } else {
                                            lobbyViewModel.emitMessage(msg)
                                        }
                                    },
                                    onShowMessage = { msg -> lobbyViewModel.emitMessage(msg) },
                                    onBack = { lobbyViewModel.navigateBack() },
                                )

                                AppDestination.FreeCash -> {
                                    LaunchedEffect(Unit) {
                                        showFreeCashDialog = true
                                        lobbyViewModel.navigateBack()
                                    }
                                    Box(modifier = Modifier.fillMaxSize())
                                }

                                AppDestination.Notice -> NoticeScreen(
                                    sliders = liveSliders,
                                    notifications = lobbyState.notifications,
                                    onMarkAllRead = lobbyViewModel::markAllNotificationsRead,
                                    onBack = { lobbyViewModel.navigateBack() },
                                )

                                AppDestination.InviteRewardChest -> {
                                    LaunchedEffect(Unit) {
                                        showInviteRewardDialog = true
                                        lobbyViewModel.navigateBack()
                                    }
                                    Box(modifier = Modifier.fillMaxSize())
                                }

                                AppDestination.PromoCode -> PromoCodeScreen(
                                    livePromos = livePromos,
                                    ownReferralCode = lobbyState.referralCode,
                                    onRedeemPromo = { code, bonus ->
                                        spinWinViewModel.addMoney(bonus)
                                        lobbyViewModel.emitMessage("Promo $code applied! +₹$bonus")
                                    },
                                    onApplyReferralCode = { code ->
                                        val uidKey = firebaseUser?.uid ?: "guest"
                                        val nextCount = inviteChestPrefs.getInt("valid_invites_$uidKey", 0) + 1
                                        inviteChestPrefs.edit().putInt("valid_invites_$uidKey", nextCount).apply()
                                        inviteClaimsRevision += 1
                                        freeCashRevision += 1
                                        lobbyViewModel.emitMessage("Invite counted! Total valid invites: $nextCount")
                                    },
                                    onBack = { lobbyViewModel.navigateBack() },
                                )

                                AppDestination.MonthlyCards -> MonthlyCardsScreen(
                                    vipLevel = lobbyState.vipLevel,
                                    vipTiers = liveVipTiers,
                                    totalDeposits = sessionTotalDeposits,
                                    onOpenVip = { showVipDialog = true },
                                    onOpenDeposit = { lobbyViewModel.navigateTo(AppDestination.AddCoins) },
                                    onBack = { lobbyViewModel.navigateBack() },
                                )

                                AppDestination.Leaderboard -> LeaderboardScreen(
                                    displayName = lobbyState.displayName,
                                    vipLevel = lobbyState.vipLevel,
                                    myGameHistory = myGameHistory,
                                    onBack = { lobbyViewModel.navigateBack() },
                                )

                                AppDestination.CustomerSupport -> {
                                    LaunchedEffect(Unit) {
                                        showContactUsDialog = true
                                        lobbyViewModel.navigateBack()
                                    }
                                    Box(modifier = Modifier.fillMaxSize())
                                }

                                AppDestination.RewardsToday -> {
                                    LaunchedEffect(Unit) {
                                        showRewardsTodayDialog = true
                                        lobbyViewModel.navigateBack()
                                    }
                                    Box(modifier = Modifier.fillMaxSize())
                                }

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
                                            GameImageCodec.isAndarBaharGame(game.id, game.title) ->
                                                lobbyViewModel.navigateTo(AppDestination.GameDetail("andar_bahar"))
                                            GameImageCodec.isLotteryGame(game.id, game.title, game.rawCategory) ->
                                                lobbyViewModel.navigateTo(AppDestination.GameDetail("lottery_game"))
                                            GameImageCodec.isAviatorGame(game.id, game.title) ->
                                                lobbyViewModel.navigateTo(AppDestination.GameDetail("aviator"))
                                            GameImageCodec.isTeenPattiGame(game.id, game.title) ->
                                                lobbyViewModel.navigateTo(AppDestination.GameDetail("teen_patti"))
                                            GameImageCodec.isColorGame(game.id, game.title) ->
                                                lobbyViewModel.navigateTo(AppDestination.GameDetail("color_game"))
                                            GameImageCodec.isPukarOrDiamond777Game(game.id, game.title) ->
                                                lobbyViewModel.navigateTo(AppDestination.GameDetail("slots_777"))
                                            game.launchesLuckyWheel ->
                                                lobbyViewModel.navigateTo(AppDestination.LuckyWheel)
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
                                            onAddMoneyClick = { lobbyViewModel.navigateTo(AppDestination.AddCoins) },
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
                                    } else if (GameImageCodec.isLotteryGame(current.gameId, matchedGame?.title.orEmpty(), matchedGame?.rawCategory.orEmpty())) {
                                        LotteryGameScreen(
                                            userName = lobbyState.displayName,
                                            totalBalance = spinState.totalAvailableBalance,
                                            soundEnabled = lobbyState.soundEffectsEnabled,
                                            myGameHistory = myGameHistory,
                                            onBackToLobby = { lobbyViewModel.navigateBack() },
                                            onAddMoneyClick = { lobbyViewModel.navigateTo(AppDestination.AddCoins) },
                                            onPlaceBet = { amount -> spinWinViewModel.placeGameBet(amount) },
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
                                            configuredRtpPercent = pukaarConfig.targetRtpPercent,
                                            myPukaarStats = myPukaarStats,
                                            soundEnabled = lobbyState.soundEffectsEnabled,
                                            unreadInboxCount = lobbyState.unreadNotificationCount,
                                            myGameHistory = myGameHistory,
                                            onBackToLobby = { lobbyViewModel.navigateBack() },
                                            onAddMoneyClick = { lobbyViewModel.navigateTo(AppDestination.AddCoins) },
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
                                            onPlacePukaarBet = { txId, betAmount ->
                                                if (firebaseUser == null) {
                                                    Result.failure(IllegalStateException("Please sign in to play Pukaar."))
                                                } else {
                                                    firestoreRepository.placePukaarBetAtomic(
                                                        txId = txId,
                                                        betAmount = betAmount,
                                                    ).onSuccess { (newCur, newWin) ->
                                                        spinWinViewModel.applyCloudBalances(
                                                            currentBalance = newCur,
                                                            winBalance = newWin,
                                                        )
                                                    }
                                                }
                                            },
                                            onSettlePukaarSpin = { txId, betAmt, gridStr, payline, label, mult, winAmt, isFree, rtp ->
                                                if (firebaseUser == null) {
                                                    Result.failure(IllegalStateException("Please sign in to settle spin."))
                                                } else {
                                                    firestoreRepository.settlePukaarSpinAtomic(
                                                        txId = txId,
                                                        userName = lobbyState.displayName,
                                                        betAmount = betAmt,
                                                        reelGrid = gridStr,
                                                        winningPayline = payline,
                                                        winningLabel = label,
                                                        multiplier = mult,
                                                        winAmount = winAmt,
                                                        isFreeRespin = isFree,
                                                        configuredRtp = rtp,
                                                    ).onSuccess { (newCur, newWin) ->
                                                        spinWinViewModel.applyCloudBalances(
                                                            currentBalance = newCur,
                                                            winBalance = newWin,
                                                        )
                                                    }
                                                }
                                            },
                                            onShowMessage = lobbyViewModel::emitMessage,
                                        )
                                    } else if (GameImageCodec.isTeenPattiGame(current.gameId, matchedGame?.title.orEmpty())) {
                                        TeenPattiGameScreen(
                                            userName = lobbyState.displayName,
                                            totalBalance = spinState.totalAvailableBalance,
                                            soundEnabled = lobbyState.soundEffectsEnabled,
                                            myGameHistory = myGameHistory,
                                            onBackToLobby = { lobbyViewModel.navigateBack() },
                                            onAddMoneyClick = { lobbyViewModel.navigateTo(AppDestination.AddCoins) },
                                            onToggleSound = lobbyViewModel::toggleSoundEffects,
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
                                    } else if (GameImageCodec.isColorGame(current.gameId, matchedGame?.title.orEmpty())) {
                                        ColorGameScreen(
                                            userName = lobbyState.displayName,
                                            totalBalance = spinState.totalAvailableBalance,
                                            soundEnabled = lobbyState.soundEffectsEnabled,
                                            myGameHistory = myGameHistory,
                                            onBackToLobby = { lobbyViewModel.navigateBack() },
                                            onAddMoneyClick = { lobbyViewModel.navigateTo(AppDestination.AddCoins) },
                                            onToggleSound = lobbyViewModel::toggleSoundEffects,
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
                                    } else if (GameImageCodec.isAndarBaharGame(current.gameId, matchedGame?.title.orEmpty())) {
                                        AndarBaharGameScreen(
                                            totalBalance = spinState.totalAvailableBalance,
                                            soundEnabled = lobbyState.soundEffectsEnabled,
                                            myGameHistory = myGameHistory,
                                            onBackToLobby = { lobbyViewModel.navigateBack() },
                                            onAddMoneyClick = { lobbyViewModel.navigateTo(AppDestination.AddCoins) },
                                            onToggleSound = lobbyViewModel::toggleSoundEffects,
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
                                                onOpenLottery = { lobbyViewModel.navigateTo(AppDestination.GameDetail("lottery_game")) },
                                                onBack = { lobbyViewModel.navigateBack() },
                                            )
                                        } else {
                                            LaunchedEffect(Unit) { lobbyViewModel.navigateBack() }
                                        }
                                    }
                                }

                                AppDestination.Bank -> BankScreen(
                                    spinState = spinState,
                                    onAddMoneyClick = { lobbyViewModel.navigateTo(AppDestination.AddCoins) },
                                    onTransferWinClick = spinWinViewModel::transferWinToCurrent,
                                    onBack = { lobbyViewModel.navigateBack() },
                                )

                                AppDestination.LuckyWheel -> SpinWinRoute(
                                    viewModel = spinWinViewModel,
                                    onBack = { lobbyViewModel.navigateBack() },
                                    onAddMoneyClick = { lobbyViewModel.navigateTo(AppDestination.AddCoins) },
                                )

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

    if (!showSplash && firebaseUser != null && spinState.showAddMoneyDialog) {
        LaunchedEffect(spinState.showAddMoneyDialog) {
            spinWinViewModel.dismissAddMoneyDialog()
            lobbyViewModel.navigateTo(AppDestination.AddCoins)
        }
    }

    if (!showSplash && firebaseUser != null && spinState.showResetDialog && destination != AppDestination.LuckyWheel) {
        ResetWalletsDialog(
            onDismiss = spinWinViewModel::dismissResetDialog,
            onConfirmReset = spinWinViewModel::resetWallets,
        )
    }

    if (showSettingsGlassDialog) {
        SettingsGlassDialog(
            selectedLanguage = lobbyState.selectedLanguage,
            musicEnabled = lobbyState.musicEnabled,
            soundEnabled = lobbyState.soundEffectsEnabled,
            onSelectLanguage = { lang ->
                lobbyViewModel.setLanguage(lang)
                lobbyViewModel.emitMessage("Language set to $lang")
            },
            onToggleMusic = lobbyViewModel::toggleMusic,
            onToggleSound = lobbyViewModel::toggleSoundEffects,
            onSafeCenterClick = {
                infoPopup = "Safe Center" to "Your account is protected with Google Sign-In and Cloud Firestore security rules."
            },
            onCleanInactiveClick = {
                lobbyViewModel.emitMessage("Inactive game cache cleaned!")
            },
            onOpenInfo = { title, body ->
                infoPopup = title to body
            },
            onDismiss = {
                if (lobbyState.soundEffectsEnabled) homeAudioManager.playCloseSound()
                showSettingsGlassDialog = false
            },
        )
    }

    if (showMailGlassDialog) {
        MailGiftGlassDialog(
            lobbyState = lobbyState,
            initialTab = 1,
            onClaimGift = { gift ->
                val reward = lobbyViewModel.claimGift(gift.id)
                if (reward > 0L) {
                    spinWinViewModel.addMoney(reward)
                    lobbyViewModel.emitMessage("Claimed +₹%,d bonus gift!".format(reward))
                }
            },
            onClaimAll = {
                lobbyViewModel.markAllNotificationsRead()
                val totalGiftReward = lobbyViewModel.claimAllGifts()
                if (totalGiftReward > 0L) {
                    spinWinViewModel.addMoney(totalGiftReward)
                    lobbyViewModel.emitMessage("Claimed all gifts (+₹%,d)!".format(totalGiftReward))
                } else {
                    lobbyViewModel.emitMessage("All notifications marked as read.")
                }
            },
            onDeleteAllInTab = { tab ->
                when (tab) {
                    0 -> lobbyViewModel.deleteAllNotifications()
                    1 -> lobbyViewModel.deleteAllGifts()
                    else -> lobbyViewModel.clearAllEvents()
                }
                lobbyViewModel.emitMessage("Cleared all items.")
            },
            onMarkNotificationRead = lobbyViewModel::markNotificationRead,
            onDismiss = {
                if (lobbyState.soundEffectsEnabled) homeAudioManager.playCloseSound()
                showMailGlassDialog = false
            },
        )
    }

    if (showVipDialog) {
        VipPrivilegeDialog(
            currentDepositAmount = sessionTotalDeposits,
            adminVipTiers = liveVipTiers,
            claimedLevelUp = vipClaimedLevelUp,
            claimedWeekly = vipClaimedWeekly,
            claimedMonthly = vipClaimedMonthly,
            initialLevel = 3,
            onUpgradeClick = {
                showVipDialog = false
                lobbyViewModel.navigateTo(AppDestination.AddCoins)
            },
            onClaimBonus = { bonusType, amount ->
                val alreadyClaimed = when (bonusType) {
                    "Level Up Bonus" -> vipClaimedLevelUp
                    "Weekly Bonus" -> vipClaimedWeekly
                    else -> vipClaimedMonthly
                }
                if (alreadyClaimed) {
                    lobbyViewModel.emitMessage("$bonusType already claimed.")
                } else {
                    when (bonusType) {
                        "Level Up Bonus" -> vipClaimedLevelUp = true
                        "Weekly Bonus" -> vipClaimedWeekly = true
                        else -> vipClaimedMonthly = true
                    }
                    lobbyViewModel.markVipDailyClaimed()
                    spinWinViewModel.addMoney(amount)
                    if (firebaseUser != null) {
                        scope.launch {
                            firestoreRepository.submitWalletRequest(
                                type = "ADD_MONEY",
                                amount = amount,
                                userName = lobbyState.displayName,
                                note = "VIP $bonusType Claim",
                            )
                        }
                    }
                    lobbyViewModel.emitMessage("Claimed $bonusType (+₹%,d)!".format(amount))
                }
            },
            onHelpClick = {
                infoPopup = "VIP Privileges Guide" to
                    "Deposit coins to unlock higher VIP tiers.\n\n• Level Up Bonus: Claim when upgrading to the next tier.\n• Weekly Bonus: Available every Wednesday.\n• Monthly Bonus: Available on the 10th of every month."
            },
            onSupportClick = {
                infoPopup = "24/7 VIP Support" to
                    "Need help with VIP levels or bonuses? Contact Spin 567 Online Customer Service anytime."
            },
            onDismiss = {
                if (lobbyState.soundEffectsEnabled) homeAudioManager.playCloseSound()
                showVipDialog = false
            },
        )
    }

    if (showRewardsTodayDialog) {
        val uidKey = firebaseUser?.uid ?: "guest"
        val userLevel = lobbyState.vipLevel.coerceIn(1, 50)
        val activeTier = liveVipTiers.firstOrNull { it.level == userLevel }
        val unclaimedGift = lobbyState.giftItems.firstOrNull { !it.isClaimed }
        val activePromoCount = livePromos.count { it.active }

        val now = remember(showRewardsTodayDialog) { Date() }
        val todayDayName = remember(now) {
            SimpleDateFormat("EEEE", Locale.US).format(now)
        }
        val todayDateKey = remember(now) {
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(now)
        }

        fun getClaimsUsed(catKey: String): Int =
            rewardsPrefs.getInt("claims_${uidKey}_$catKey", 0)

        fun incrementClaimsUsed(catKey: String) {
            val next = getClaimsUsed(catKey) + 1
            rewardsPrefs.edit().putInt("claims_${uidKey}_$catKey", next).apply()
            rewardsClaimsRevision += 1
        }

        // Read revision to recompose immediately when a claim completes
        @Suppress("UNUSED_EXPRESSION")
        rewardsClaimsRevision

        val weeklyRule = liveRewardsTodayConfig.ruleFor(RewardTodayCategory.WEEKLY, userLevel)
        val weeklyAmt = weeklyRule?.amount ?: (activeTier?.dailyBonus?.times(7)?.takeIf { it > 0L } ?: 60L)
        val weeklyTargetDay = weeklyRule?.dayName?.ifBlank { "Wednesday" } ?: "Wednesday"
        val weeklyClaimedToday = rewardsPrefs.getString("weekly_date_$uidKey", "") == todayDateKey || vipClaimedWeekly
        val weeklyIsDayMatch = todayDayName.equals(weeklyTargetDay, ignoreCase = true)
        val weeklyCanClaim = weeklyIsDayMatch && !weeklyClaimedToday && weeklyAmt > 0L

        val promoRule = liveRewardsTodayConfig.ruleFor(RewardTodayCategory.PROMO, userLevel)
        val promoAmt = promoRule?.amount ?: 0L
        val promoLimit = (promoRule?.limit ?: 1).coerceAtLeast(1)
        val promoUsed = getClaimsUsed(RewardTodayCategory.PROMO.key)
        val promoClaimed = promoAmt > 0L && promoUsed >= promoLimit
        val promoCanClaim = if (promoAmt > 0L) promoUsed < promoLimit else activePromoCount > 0

        val luckyRule = liveRewardsTodayConfig.ruleFor(RewardTodayCategory.LUCKY_WHEEL, userLevel)
        val luckyAmt = luckyRule?.amount ?: 0L
        val luckyLimit = (luckyRule?.limit ?: 1).coerceAtLeast(1)
        val luckyUsed = getClaimsUsed(RewardTodayCategory.LUCKY_WHEEL.key)
        val luckyClaimed = luckyAmt > 0L && luckyUsed >= luckyLimit
        val luckyCanClaim = luckyAmt > 0L && luckyUsed < luckyLimit
        val luckyDisplay = if (luckyAmt > 0L) "%.2f".format(luckyAmt.toDouble()) else "win up to 5000+"

        val emailRule = liveRewardsTodayConfig.ruleFor(RewardTodayCategory.EMAIL, userLevel)
        val emailAmt = emailRule?.amount ?: 0L
        val emailLimit = (emailRule?.limit ?: 1).coerceAtLeast(1)
        val emailUsed = getClaimsUsed(RewardTodayCategory.EMAIL.key)
        val emailClaimed = emailAmt > 0L && emailUsed >= emailLimit
        val emailCanClaim = emailAmt > 0L && emailUsed < emailLimit

        val levelUpRule = liveRewardsTodayConfig.ruleFor(RewardTodayCategory.LEVEL_UP, userLevel)
        val levelUpAmt = levelUpRule?.amount ?: (activeTier?.dailyBonus?.times(5)?.takeIf { it > 0L } ?: 50L)
        val levelUpReqDeposit = (levelUpRule?.requiredDeposit ?: 2620L).coerceAtLeast(0L)
        val levelUpLimit = (levelUpRule?.limit ?: 1).coerceAtLeast(1)
        val levelUpUsed = getClaimsUsed(RewardTodayCategory.LEVEL_UP.key)
        val levelUpUnlocked = sessionTotalDeposits >= levelUpReqDeposit.toDouble()
        val levelUpClaimed = (levelUpUsed >= levelUpLimit) || vipClaimedLevelUp
        val levelUpCanClaim = levelUpUnlocked && levelUpAmt > 0L && !levelUpClaimed

        val monthlyRule = liveRewardsTodayConfig.ruleFor(RewardTodayCategory.MONTHLY, userLevel)
        val monthlyAmt = monthlyRule?.amount ?: (activeTier?.dailyBonus?.times(14)?.takeIf { it > 0L } ?: 140L)
        val monthlyLimit = (monthlyRule?.limit ?: 1).coerceAtLeast(1)
        val monthlyUsed = getClaimsUsed(RewardTodayCategory.MONTHLY.key)
        val monthlyUnlocked = if (monthlyRule != null) monthlyAmt > 0L else sessionTotalDeposits >= 5000.0
        val monthlyClaimed = (monthlyUsed >= monthlyLimit) || vipClaimedMonthly
        val monthlyCanClaim = monthlyUnlocked && monthlyAmt > 0L && !monthlyClaimed

        val specialRule = liveRewardsTodayConfig.ruleFor(RewardTodayCategory.SPECIAL, userLevel)
        val specialAmt = specialRule?.amount ?: (unclaimedGift?.rewardCoins ?: 25L)
        val specialLimit = (specialRule?.limit ?: 1).coerceAtLeast(1)
        val specialUsed = getClaimsUsed(RewardTodayCategory.SPECIAL.key)
        val specialClaimed = specialUsed >= specialLimit
        val specialCanClaim = specialAmt > 0L && !specialClaimed

        RewardsTodayDialog(
            weeklyBonusAmount = weeklyAmt,
            weeklyCanClaim = weeklyCanClaim,
            weeklyClaimed = weeklyClaimedToday,
            promoCount = activePromoCount,
            promoAmount = promoAmt,
            promoCanClaim = promoCanClaim,
            promoClaimed = promoClaimed,
            luckyWheelDisplayText = luckyDisplay,
            luckyWheelAmount = luckyAmt,
            luckyWheelCanClaim = luckyCanClaim,
            luckyWheelClaimed = luckyClaimed,
            emailBonusAmount = emailAmt,
            emailCanClaim = emailCanClaim,
            emailClaimed = emailClaimed,
            levelUpBonusAmount = levelUpAmt,
            levelUpUnlocked = levelUpUnlocked,
            levelUpCanClaim = levelUpCanClaim,
            levelUpClaimed = levelUpClaimed,
            monthlyBonusAmount = monthlyAmt,
            monthlyUnlocked = monthlyUnlocked,
            monthlyCanClaim = monthlyCanClaim,
            monthlyClaimed = monthlyClaimed,
            specialBonusAmount = specialAmt,
            specialCanClaim = specialCanClaim,
            specialClaimed = specialClaimed,
            onClaimRow = { row: RewardTodayRowState ->
                if (row.canClaim && !row.isClaimed) {
                    when (row.id) {
                        "weekly" -> {
                            rewardsPrefs.edit().putString("weekly_date_$uidKey", todayDateKey).apply()
                            rewardsClaimsRevision += 1
                            vipClaimedWeekly = true
                            lobbyViewModel.markVipDailyClaimed()
                        }
                        "promo" -> {
                            if (promoAmt > 0L) {
                                incrementClaimsUsed(RewardTodayCategory.PROMO.key)
                            } else {
                                showRewardsTodayDialog = false
                                lobbyViewModel.navigateTo(AppDestination.PromoCode)
                            }
                        }
                        "lucky_wheel" -> incrementClaimsUsed(RewardTodayCategory.LUCKY_WHEEL.key)
                        "email" -> incrementClaimsUsed(RewardTodayCategory.EMAIL.key)
                        "level_up" -> {
                            incrementClaimsUsed(RewardTodayCategory.LEVEL_UP.key)
                            if (getClaimsUsed(RewardTodayCategory.LEVEL_UP.key) >= levelUpLimit) {
                                vipClaimedLevelUp = true
                            }
                        }
                        "monthly" -> {
                            incrementClaimsUsed(RewardTodayCategory.MONTHLY.key)
                            if (getClaimsUsed(RewardTodayCategory.MONTHLY.key) >= monthlyLimit) {
                                vipClaimedMonthly = true
                            }
                        }
                        "special" -> {
                            incrementClaimsUsed(RewardTodayCategory.SPECIAL.key)
                            if (unclaimedGift != null) {
                                lobbyViewModel.claimGift(unclaimedGift.id)
                            }
                        }
                    }
                    if (row.claimAmount > 0L) {
                        spinWinViewModel.addMoney(row.claimAmount)
                        if (firebaseUser != null) {
                            scope.launch {
                                firestoreRepository.submitWalletRequest(
                                    type = "ADD_MONEY",
                                    amount = row.claimAmount,
                                    userName = lobbyState.displayName,
                                    note = "Rewards Today: ${row.label} (Lv $userLevel)",
                                )
                            }
                        }
                        lobbyViewModel.emitMessage("Claimed ${row.label} (+₹%,d)!".format(row.claimAmount))
                    }
                } else {
                    when {
                        row.isClaimed -> lobbyViewModel.emitMessage("${row.label} claim limit reached.")
                        row.id == "weekly" && !weeklyIsDayMatch ->
                            lobbyViewModel.emitMessage("Available every $weeklyTargetDay.")
                        row.id == "lucky_wheel" -> {
                            showRewardsTodayDialog = false
                            lobbyViewModel.navigateTo(AppDestination.LuckyWheel)
                        }
                        row.id == "promo" -> {
                            showRewardsTodayDialog = false
                            lobbyViewModel.navigateTo(AppDestination.PromoCode)
                        }
                        row.id == "level_up" -> lobbyViewModel.emitMessage("Deposit ₹$levelUpReqDeposit to collect Level Up Bonus.")
                        row.id == "monthly" -> lobbyViewModel.emitMessage("Monthly Bonus is not available yet.")
                        else -> lobbyViewModel.emitMessage("${row.label} is not available yet.")
                    }
                }
            },
            onDismiss = {
                if (lobbyState.soundEffectsEnabled) homeAudioManager.playCloseSound()
                showRewardsTodayDialog = false
            },
        )
    }

    if (showContactUsDialog) {
        ContactUsDialog(
            rawUid = firebaseUser?.uid.orEmpty(),
            chats = mySupportChats,
            onSendMessage = { msg ->
                if (firebaseUser != null) {
                    scope.launch {
                        val res = firestoreRepository.submitSupportChat(
                            userName = lobbyState.displayName,
                            message = msg,
                        )
                        if (res.isFailure) {
                            lobbyViewModel.emitMessage("Failed to send message.")
                        } else {
                            lobbyViewModel.emitMessage("Message sent to Support!")
                        }
                    }
                } else {
                    lobbyViewModel.emitMessage("Please sign in to contact support.")
                }
            },
            onShowMessage = lobbyViewModel::emitMessage,
            onCloseSound = {
                if (lobbyState.soundEffectsEnabled) homeAudioManager.playCloseSound()
            },
            onDismiss = {
                if (lobbyState.soundEffectsEnabled) homeAudioManager.playCloseSound()
                showContactUsDialog = false
            },
        )
    }

    if (showInviteRewardDialog) {
        val uidKey = firebaseUser?.uid ?: "guest"
        @Suppress("UNUSED_EXPRESSION")
        inviteClaimsRevision
        val claimedIds = remember(uidKey, inviteClaimsRevision) {
            inviteChestPrefs.getStringSet("claimed_$uidKey", emptySet())?.toSet().orEmpty()
        }
        val promoInvites = inviteChestPrefs.getInt("valid_invites_$uidKey", 0)
        val cloudRefInvites = myWalletRequests.count {
            it.note.startsWith("REF_INVITE_CREDIT:", ignoreCase = true)
        }
        val validInvites = maxOf(promoInvites, cloudRefInvites)
        val totalInvites = validInvites
        val liveMilestones = remember(liveInviteRewardConfig) {
            liveInviteRewardConfig.effectiveMilestones16().toUiMilestones().ifEmpty { DEFAULT_INVITE_CHEST_MILESTONES }
        }

        InviteRewardChestDialog(
            referralCode = lobbyState.referralCode,
            inviteUrlBase = liveInviteRewardConfig.effectiveInviteUrl(),
            totalInvites = totalInvites,
            validInvites = validInvites,
            claimedMilestoneIds = claimedIds,
            milestones = liveMilestones,
            onClaimChest = { milestone ->
                when {
                    claimedIds.contains(milestone.id) -> {
                        lobbyViewModel.emitMessage("₹${milestone.rewardAmount} chest already claimed.")
                    }
                    validInvites < milestone.playersRequired -> {
                        val remaining = milestone.playersRequired - validInvites
                        lobbyViewModel.emitMessage("Invite $remaining more valid player${if (remaining == 1) "" else "s"} (apply code) to unlock ₹${milestone.rewardAmount}.")
                    }
                    else -> {
                        val updated = claimedIds + milestone.id
                        inviteChestPrefs.edit().putStringSet("claimed_$uidKey", updated).apply()
                        inviteClaimsRevision += 1
                        spinWinViewModel.addMoney(milestone.rewardAmount)
                        if (firebaseUser != null) {
                            scope.launch {
                                firestoreRepository.submitWalletRequest(
                                    type = "ADD_MONEY",
                                    amount = milestone.rewardAmount,
                                    userName = lobbyState.displayName,
                                    note = "Invite Reward Chest: ${milestone.playersRequired} Players",
                                )
                            }
                        }
                        lobbyViewModel.emitMessage("Claimed ₹${milestone.rewardAmount} Invite Reward!")
                    }
                }
            },
            onShowDetails = {
                val summary = liveMilestones.joinToString("\n") { m ->
                    val status = when {
                        claimedIds.contains(m.id) -> "Claimed"
                        validInvites >= m.playersRequired -> "Ready"
                        else -> "Locked ($validInvites/${m.playersRequired})"
                    }
                    "• ${m.playersRequired} ${if (m.playersRequired == 1) "Player" else "Players"} → ₹${m.rewardAmount} ($status)"
                }
                infoPopup = "Invite Reward Chest Details" to summary
            },
            onShowHelp = {
                infoPopup = "Invite Reward Rules" to
                    "Share your invite link with friends and players.\n\n• When an invited user applies your code, your valid invite count increases.\n• The glowing golden round ring tracks progress around each chest.\n• Claim unlocked green chests — claimed chests turn grey.\n• 16 milestones synced live from Admin!"
            },
            onShowMessage = lobbyViewModel::emitMessage,
            onDismiss = {
                if (lobbyState.soundEffectsEnabled) homeAudioManager.playCloseSound()
                showInviteRewardDialog = false
            },
        )
    }

    if (showFreeCashDialog) {
        val uidKey = firebaseUser?.uid ?: "guest"
        @Suppress("UNUSED_EXPRESSION")
        freeCashRevision
        @Suppress("UNUSED_EXPRESSION")
        inviteClaimsRevision

        val promoInvites = inviteChestPrefs.getInt("valid_invites_$uidKey", 0)
        val cloudRefInvites = myWalletRequests.count {
            it.note.startsWith("REF_INVITE_CREDIT:", ignoreCase = true)
        }
        val validInvites = maxOf(promoInvites, cloudRefInvites)
        val withdrawnBatches = freeCashPrefs.getInt("batches_$uidKey", 0)
        val batchSize = 10
        val targetWithdraw = 200.00
        val totalEarnedBatches = validInvites / batchSize
        val claimableBatches = (totalEarnedBatches - withdrawnBatches).coerceAtLeast(0)
        val invitesInCurrentBatch = if (claimableBatches > 0) {
            batchSize
        } else {
            (validInvites - (withdrawnBatches * batchSize)).coerceIn(0, batchSize)
        }
        val activatedCash = (invitesInCurrentBatch.toDouble() / batchSize.toDouble()) * targetWithdraw

        FreeCashDialog(
            referralCode = lobbyState.referralCode,
            inviteUrlBase = liveInviteRewardConfig.effectiveInviteUrl(),
            activatedCash = activatedCash,
            targetWithdrawAmount = targetWithdraw,
            invitesInCurrentBatch = invitesInCurrentBatch,
            onWithdrawClick = {
                if (claimableBatches > 0) {
                    val nextBatch = withdrawnBatches + 1
                    freeCashPrefs.edit().putInt("batches_$uidKey", nextBatch).apply()
                    freeCashRevision += 1
                    spinWinViewModel.addMoney(targetWithdraw.toLong())
                    if (firebaseUser != null) {
                        scope.launch {
                            firestoreRepository.submitWalletRequest(
                                type = "ADD_MONEY",
                                amount = targetWithdraw.toLong(),
                                userName = lobbyState.displayName,
                                note = "Free Cash Withdraw (10 Invites Batch #$nextBatch)",
                            )
                        }
                    }
                    lobbyViewModel.emitMessage("Withdrew ₹200 Free Cash! Invite 10 more for next ₹200.")
                } else {
                    val left = (batchSize - invitesInCurrentBatch).coerceAtLeast(1)
                    lobbyViewModel.emitMessage("Invite $left more user${if (left == 1) "" else "s"} (apply code) to withdraw ₹200!")
                }
            },
            onInvitationListClick = {
                if (lobbyState.soundEffectsEnabled) homeAudioManager.playOpenSound()
                showFreeCashDialog = false
                showInviteRewardDialog = true
            },
            onShareResult = { whatsappOnly ->
                lobbyViewModel.emitMessage(
                    if (whatsappOnly) "Sharing for 2X extra Free Cash!" else "Sharing Free Cash link to friends!",
                )
            },
            onDismiss = {
                if (lobbyState.soundEffectsEnabled) homeAudioManager.playCloseSound()
                showFreeCashDialog = false
            },
        )
    }

    infoPopup?.let { (title, body) ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = {
                if (lobbyState.soundEffectsEnabled) homeAudioManager.playCloseSound()
                infoPopup = null
            },
            containerColor = Color(0xFF043B2E),
            titleContentColor = Color(0xFFFFD54F),
            textContentColor = Color.White,
            title = { androidx.compose.material3.Text(title, fontWeight = androidx.compose.ui.text.font.FontWeight.Black) },
            text = { androidx.compose.material3.Text(body) },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    if (lobbyState.soundEffectsEnabled) homeAudioManager.playCloseSound()
                    infoPopup = null
                }) {
                    androidx.compose.material3.Text("OK", color = Color(0xFF39E8A5), fontWeight = androidx.compose.ui.text.font.FontWeight.Black)
                }
            },
        )
    }
}
