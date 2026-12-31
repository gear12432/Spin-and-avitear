package com.example.admin.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.admin.data.AdminChatEntity
import com.example.admin.data.AdminConfigEntity
import com.example.admin.data.AdminGameEntity
import com.example.admin.data.AdminPromoEntity
import com.example.admin.data.AdminRepository
import com.example.admin.data.AdminRequestEntity
import com.example.admin.data.AdminSliderEntity
import com.example.admin.data.AdminUserEntity
import com.example.admin.data.AdminVipEntity
import com.example.firebase.FsAdminAuditLog
import com.example.firebase.FsAppConfig
import com.example.firebase.FsAviatorActiveBet
import com.example.firebase.FsAviatorControl
import com.example.firebase.FsAviatorLiveState
import com.example.firebase.FsGameConfig
import com.example.firebase.FsGameHistory
import com.example.firebase.FsPukaarConfig
import com.example.firebase.FsPukaarSpinRecord
import com.example.firebase.FsSpinGameSetting
import com.example.firebase.FsSpinWheelItem
import com.example.firebase.FsSupportChat
import com.example.firebase.FsUpiConfig
import com.example.firebase.FsWalletRequest
import com.example.firebase.InviteRewardConfig
import com.example.firebase.RewardTodayRule
import com.example.firebase.RewardsTodayConfig
import com.example.firebase.Spin567FirestoreRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class AdminUiState(
    val isLoading: Boolean = true,
    val isFirebaseConfigured: Boolean = false,
    val isAdminSignedIn: Boolean = false,
    val adminEmail: String = "",
    val isCloudLive: Boolean = false,
    val cloudError: String = "",
    val selectedSection: AdminSection = AdminSection.DASHBOARD,
    val users: List<AdminUserEntity> = emptyList(),
    val games: List<AdminGameEntity> = emptyList(),
    val gameImageUrls: Map<String, String> = emptyMap(),
    val requests: List<AdminRequestEntity> = emptyList(),
    val sliders: List<AdminSliderEntity> = emptyList(),
    val sliderImageUrls: Map<Long, String> = emptyMap(),
    val chats: List<AdminChatEntity> = emptyList(),
    val promos: List<AdminPromoEntity> = emptyList(),
    val vipTiers: List<AdminVipEntity> = emptyList(),
    val config: AdminConfigEntity = AdminConfigEntity(
        supportPhone = "",
        supportEmail = "",
        supportTelegram = "",
        updateUrl = "",
        updateNotes = "",
    ),
    val selectedUserDetail: AdminUserEntity? = null,
    val selectedUserDocId: String = "",
    val selectedUserWinBalance: Long = 0L,
    val selectedUserGameHistory: List<FsGameHistory> = emptyList(),
    val selectedUserChats: List<FsSupportChat> = emptyList(),
    val aviatorControl: FsAviatorControl = FsAviatorControl(),
    val aviatorLiveState: FsAviatorLiveState? = null,
    val aviatorActiveBets: List<FsAviatorActiveBet> = emptyList(),
    val spinWheelItems: List<FsSpinWheelItem> = emptyList(),
    val spinGameSetting: FsSpinGameSetting = FsSpinGameSetting(),
    val pukaarConfig: FsPukaarConfig = FsPukaarConfig(),
    val pukaarSpins: List<FsPukaarSpinRecord> = emptyList(),
    val adminAuditLogs: List<FsAdminAuditLog> = emptyList(),
    val upiConfig: FsUpiConfig = FsUpiConfig(),
    val rewardsTodayConfig: RewardsTodayConfig = RewardsTodayConfig(),
    val inviteRewardConfig: InviteRewardConfig = InviteRewardConfig(),
    val requestDetails: Map<Long, FsWalletRequest> = emptyMap(),
) {
    val totalUsers: Int get() = users.count { it.role == "USER" }
    val totalAdmins: Int get() = users.count { it.role == "ADMIN" }
    val activeUsers: Int get() = users.count { it.role == "USER" && it.isActive && !it.isBlocked }
    val totalWithdrawalAmount: Long
        get() = requests.filter { it.type == "WITHDRAWAL" && it.status == "APPROVED" }.sumOf { it.amount }
    val pendingWithdrawalRequests: Int
        get() = requests.count { it.type == "WITHDRAWAL" && it.status == "PENDING" }
    val pendingAddMoneyRequests: Int
        get() = requests.count { it.type == "ADD_MONEY" && it.status == "PENDING" }
    val openChatRequests: Int get() = chats.count { it.status == "OPEN" }
    val totalGames: Int get() = games.size
    val visibleGames: Int get() = games.count { it.isVisible }
}

/**
 * Pure real-time Cloud Firestore Admin ViewModel.
 * Zero demo data — every collection (users, games, requests, sliders, chats, promos, vip_tiers, app_config)
 * streams live from Firebase Firestore when connected and authenticated as an admin.
 */
class AdminViewModel(
    private val repository: AdminRepository,
    private val firestoreRepository: Spin567FirestoreRepository? = null,
) : ViewModel() {

    private val _selectedSection = MutableStateFlow(AdminSection.DASHBOARD)
    private val _uiState = MutableStateFlow(
        AdminUiState(isFirebaseConfigured = firestoreRepository != null),
    )
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private val _cloudLive = MutableStateFlow(false)
    private val _cloudError = MutableStateFlow("")
    private val _isAdminSignedIn = MutableStateFlow(false)
    private val _adminEmail = MutableStateFlow("")

    private val _cloudUsers = MutableStateFlow<List<AdminUserEntity>>(emptyList())
    private val _cloudGames = MutableStateFlow<List<AdminGameEntity>>(emptyList())
    private val _cloudGameImages = MutableStateFlow<Map<String, String>>(emptyMap())
    private val _cloudRequests = MutableStateFlow<List<AdminRequestEntity>>(emptyList())
    private val _cloudSliders = MutableStateFlow<List<AdminSliderEntity>>(emptyList())
    private val _cloudSliderImages = MutableStateFlow<Map<Long, String>>(emptyMap())
    private val _cloudChats = MutableStateFlow<List<AdminChatEntity>>(emptyList())
    private val _cloudPromos = MutableStateFlow<List<AdminPromoEntity>>(emptyList())
    private val _cloudVips = MutableStateFlow<List<AdminVipEntity>>(emptyList())
    private val _cloudConfig = MutableStateFlow(
        AdminConfigEntity(
            supportPhone = "",
            supportEmail = "",
            supportTelegram = "",
            updateUrl = "",
            updateNotes = "",
        ),
    )

    @Volatile
    private var userDocIds: Map<Long, String> = emptyMap()
    @Volatile
    private var userWinBalancesByDocId: Map<String, Long> = emptyMap()
    private val requestDocIds = mutableMapOf<Long, String>()
    private val sliderDocIds = mutableMapOf<Long, String>()
    private val chatDocIds = mutableMapOf<Long, String>()
    private val promoDocIds = mutableMapOf<Long, String>()

    private val _selectedUserDocId = MutableStateFlow("")
    private val _selectedUserGameHistory = MutableStateFlow<List<FsGameHistory>>(emptyList())
    private val _selectedUserChats = MutableStateFlow<List<FsSupportChat>>(emptyList())
    private val _aviatorControl = MutableStateFlow(FsAviatorControl())
    private val _aviatorLiveState = MutableStateFlow<FsAviatorLiveState?>(null)
    private val _aviatorActiveBets = MutableStateFlow<List<FsAviatorActiveBet>>(emptyList())
    private val _spinWheelItems = MutableStateFlow<List<FsSpinWheelItem>>(emptyList())
    private val _spinGameSetting = MutableStateFlow(FsSpinGameSetting())
    private val _pukaarConfig = MutableStateFlow(FsPukaarConfig())
    private val _pukaarSpins = MutableStateFlow<List<FsPukaarSpinRecord>>(emptyList())
    private val _adminAuditLogs = MutableStateFlow<List<FsAdminAuditLog>>(emptyList())
    private val _upiConfig = MutableStateFlow(FsUpiConfig())
    private val _rewardsTodayConfig = MutableStateFlow(RewardsTodayConfig())
    private val _inviteRewardConfig = MutableStateFlow(InviteRewardConfig())
    private val _requestDetails = MutableStateFlow<Map<Long, FsWalletRequest>>(emptyMap())

    private var syncJob: Job? = null
    private var userDetailJob: Job? = null
    private var authListener: FirebaseAuth.AuthStateListener? = null

    init {
        // Purge any leftover Room demo rows from earlier installs immediately
        viewModelScope.launch {
            runCatching { repository.clearAllLegacyDemoData() }
        }

        // Stream live UPI config immediately (public read) so Add UPI input boxes always stay synced in real time
        if (firestoreRepository != null) {
            viewModelScope.launch {
                firestoreRepository.observeUpiConfig()
                    .catch { e ->
                        if (e is CancellationException && e.cause == null) throw e
                    }
                    .collect { upi ->
                        _upiConfig.value = upi
                    }
            }
            viewModelScope.launch {
                firestoreRepository.observeRewardsTodayConfig()
                    .catch { e ->
                        if (e is CancellationException && e.cause == null) throw e
                    }
                    .collect { cfg ->
                        _rewardsTodayConfig.value = cfg
                    }
            }
            viewModelScope.launch {
                firestoreRepository.observeInviteRewardConfig()
                    .catch { e ->
                        if (e is CancellationException && e.cause == null) throw e
                    }
                    .collect { cfg ->
                        _inviteRewardConfig.value = cfg
                    }
            }
        }

        // Listen to Firebase Auth state dynamically if Firebase is configured
        if (firestoreRepository != null) {
            runCatching {
                val auth = Firebase.auth
                val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                    val user = firebaseAuth.currentUser
                    _isAdminSignedIn.value = user != null
                    _adminEmail.value = user?.email.orEmpty()
                    if (user != null) {
                        startFirestoreRealtimeSync()
                    } else {
                        stopFirestoreRealtimeSyncAndClear()
                        _cloudError.value = "Sign in with Google using an authorized /admins/{uid} account to load real-time Firestore data."
                    }
                }
                authListener = listener
                auth.addAuthStateListener(listener)
            }.onFailure { err ->
                _cloudError.value = err.localizedMessage ?: "Firebase Auth unavailable in this build."
            }
        } else {
            _cloudError.value = "Firebase config missing for this Admin package. Register com.spinindiaspin.admin.gkgame in Firebase project spin-e81bc to stream real-time data."
        }

        viewModelScope.launch {
            val coreFlow = combine(
                _cloudUsers,
                _cloudGames,
                _cloudGameImages,
                _cloudRequests,
                _cloudSliders,
            ) { users, games, images, requests, sliders ->
                CoreData(users, games, images, requests, sliders)
            }
            val metaFlow = combine(
                _cloudChats,
                _cloudPromos,
                _cloudVips,
                _cloudConfig,
                _selectedSection,
            ) { chats, promos, vips, config, section ->
                MetaData(chats, promos, vips, config, section)
            }
            val statusFlow = combine(
                _cloudLive,
                _cloudError,
                _isAdminSignedIn,
                _adminEmail,
                _cloudSliderImages,
            ) { live, error, signedIn, email, sliderImages ->
                StatusData(live, error, signedIn, email, sliderImages)
            }

            val userDetailFlow = combine(
                _selectedUserDocId,
                _selectedUserGameHistory,
                _selectedUserChats,
            ) { docId, history, chats ->
                UserDetailData(docId, history, chats)
            }

            val aviatorInnerFlow = combine(
                _aviatorControl,
                _aviatorLiveState,
                _aviatorActiveBets,
                _spinWheelItems,
                _spinGameSetting,
            ) { control, live, bets, spinItems, spinSetting ->
                AviatorRealtimeData(control, live, bets, spinItems, spinSetting)
            }
            val pukaarFlow = combine(
                _pukaarConfig,
                _pukaarSpins,
                _adminAuditLogs,
                combine(_upiConfig, _rewardsTodayConfig, _inviteRewardConfig) { u, r, inv -> Triple(u, r, inv) },
                _requestDetails,
            ) { cfg, spins, logs, (upiCfg, rtCfg, invCfg), reqDetails ->
                ExtraCloudData(cfg, spins, logs, upiCfg, rtCfg, invCfg, reqDetails)
            }
            val aviatorFlow = combine(aviatorInnerFlow, pukaarFlow) { av, extra -> av to extra }

            combine(coreFlow, metaFlow, statusFlow, userDetailFlow, aviatorFlow) { core, meta, status, detail, (aviator, extra) ->
                val resolvedUser = if (detail.docId.isNotBlank()) {
                    val localId = userDocIds.entries.firstOrNull { it.value == detail.docId }?.key
                    core.users.firstOrNull { it.id == localId }
                } else null
                AdminUiState(
                    isLoading = false,
                    isFirebaseConfigured = firestoreRepository != null,
                    isAdminSignedIn = status.signedIn,
                    adminEmail = status.email,
                    isCloudLive = status.live,
                    cloudError = status.error,
                    selectedSection = meta.section,
                    users = core.users,
                    games = core.games,
                    gameImageUrls = core.gameImages,
                    requests = core.requests,
                    sliders = core.sliders,
                    sliderImageUrls = status.sliderImages,
                    chats = meta.chats,
                    promos = meta.promos,
                    vipTiers = meta.vips,
                    config = meta.config,
                    selectedUserDetail = resolvedUser,
                    selectedUserDocId = detail.docId,
                    selectedUserWinBalance = userWinBalancesByDocId[detail.docId] ?: 0L,
                    selectedUserGameHistory = detail.history,
                    selectedUserChats = detail.chats,
                    aviatorControl = aviator.control,
                    aviatorLiveState = aviator.liveState,
                    aviatorActiveBets = aviator.activeBets,
                    spinWheelItems = aviator.spinWheelItems,
                    spinGameSetting = aviator.spinGameSetting,
                    pukaarConfig = extra.pukaarConfig,
                    pukaarSpins = extra.pukaarSpins,
                    adminAuditLogs = extra.auditLogs,
                    upiConfig = extra.upiConfig,
                    rewardsTodayConfig = extra.rewardsTodayConfig,
                    inviteRewardConfig = extra.inviteRewardConfig,
                    requestDetails = extra.requestDetails,
                )
            }.collect { combined ->
                _uiState.value = combined
            }
        }
    }

    override fun onCleared() {
        authListener?.let { listener ->
            runCatching { Firebase.auth.removeAuthStateListener(listener) }
        }
        super.onCleared()
    }

    private fun stopFirestoreRealtimeSyncAndClear() {
        syncJob?.cancel()
        syncJob = null
        userDetailJob?.cancel()
        userDetailJob = null
        _cloudLive.value = false
        userDocIds = emptyMap()
        userWinBalancesByDocId = emptyMap()
        _selectedUserDocId.value = ""
        _selectedUserGameHistory.value = emptyList()
        _selectedUserChats.value = emptyList()
        requestDocIds.clear()
        sliderDocIds.clear()
        chatDocIds.clear()
        promoDocIds.clear()
        _cloudUsers.value = emptyList()
        _cloudGames.value = emptyList()
        _cloudGameImages.value = emptyMap()
        _cloudRequests.value = emptyList()
        _cloudSliders.value = emptyList()
        _cloudSliderImages.value = emptyMap()
        _cloudChats.value = emptyList()
        _cloudPromos.value = emptyList()
        _cloudVips.value = emptyList()
        _aviatorControl.value = FsAviatorControl()
        _aviatorLiveState.value = null
        _aviatorActiveBets.value = emptyList()
        _spinWheelItems.value = emptyList()
        _pukaarConfig.value = FsPukaarConfig()
        _pukaarSpins.value = emptyList()
        _adminAuditLogs.value = emptyList()
    }

    private fun startFirestoreRealtimeSync() {
        val remote = firestoreRepository ?: return
        val currentUser = runCatching { Firebase.auth.currentUser }.getOrNull() ?: return

        syncJob?.cancel()
        _cloudError.value = ""
        _isAdminSignedIn.value = true
        _adminEmail.value = currentUser.email.orEmpty()

        syncJob = viewModelScope.launch {
            launch {
                remote.observeAllUsersForAdmin()
                    .catch { e -> handleCloudStreamError(e, "users") }
                    .collect { docs ->
                        val nextDocIds = LinkedHashMap<Long, String>()
                        val nextWinBalances = LinkedHashMap<String, Long>()
                        val mappedUsers = docs.sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                            .mapIndexed { idx, fs ->
                                val localId = (idx + 1).toLong()
                                val key = fs.userId.ifBlank { localId.toString() }
                                nextDocIds[localId] = key
                                nextWinBalances[key] = fs.winBalance
                                AdminUserEntity(
                                    id = localId,
                                    name = fs.name.ifBlank { "Player 567" },
                                    phone = listOf(fs.mobile, fs.email).filter { it.isNotBlank() }.joinToString(" • "),
                                    balance = fs.currentBalance,
                                    vipLevel = fs.vipLevel,
                                    role = fs.role,
                                    isActive = fs.active,
                                    isBlocked = fs.blocked,
                                    joinedAt = fs.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
                                )
                            }
                        userDocIds = nextDocIds
                        userWinBalancesByDocId = nextWinBalances
                        _cloudUsers.value = mappedUsers
                        _cloudLive.value = true
                        _cloudError.value = ""
                    }
            }

            launch {
                remote.observeGames()
                    .catch { e -> handleCloudStreamError(e, "games") }
                    .collect { docs ->
                        val imageMap = LinkedHashMap<String, String>()
                        _cloudGames.value = docs.sortedBy { it.title.lowercase() }.map { fs ->
                            imageMap[fs.id] = fs.imageUrl
                            AdminGameEntity(
                                id = fs.id,
                                title = fs.title,
                                category = fs.category,
                                isVisible = fs.visible,
                                minBet = fs.minBet,
                                maxBet = fs.maxBet,
                                maxMultiplier = fs.maxMultiplier,
                                notice = fs.notice,
                            )
                        }
                        _cloudGameImages.value = imageMap
                        _cloudLive.value = true
                    }
            }

            launch {
                remote.observeAllRequestsForAdmin()
                    .catch { e -> handleCloudStreamError(e, "requests") }
                    .collect { docs ->
                        requestDocIds.clear()
                        val detailsMap = LinkedHashMap<Long, FsWalletRequest>()
                        _cloudRequests.value = docs.sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                            .mapIndexed { idx, fs ->
                                val localId = (idx + 1).toLong()
                                requestDocIds[localId] = fs.id
                                detailsMap[localId] = fs
                                AdminRequestEntity(
                                    id = localId,
                                    userId = 0L,
                                    userName = fs.userName,
                                    type = fs.type,
                                    amount = fs.amount,
                                    status = fs.status,
                                    note = fs.note,
                                    createdAt = fs.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
                                )
                            }
                        _requestDetails.value = detailsMap
                        _cloudLive.value = true
                    }
            }

            launch {
                remote.observeSliders()
                    .catch { e -> handleCloudStreamError(e, "sliders") }
                    .collect { docs ->
                        sliderDocIds.clear()
                        val imageMap = LinkedHashMap<Long, String>()
                        _cloudSliders.value = docs.sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                            .mapIndexed { idx, fs ->
                                val localId = (idx + 1).toLong()
                                sliderDocIds[localId] = fs.id
                                imageMap[localId] = fs.imageUrl
                                AdminSliderEntity(
                                    id = localId,
                                    title = fs.title,
                                    message = fs.message,
                                    isActive = fs.active,
                                    createdAt = fs.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
                                )
                            }
                        _cloudSliderImages.value = imageMap
                    }
            }

            launch {
                remote.observeAllChatsForAdmin()
                    .catch { e -> handleCloudStreamError(e, "chats") }
                    .collect { docs ->
                        chatDocIds.clear()
                        _cloudChats.value = docs.sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                            .mapIndexed { idx, fs ->
                                val localId = (idx + 1).toLong()
                                chatDocIds[localId] = fs.id
                                AdminChatEntity(
                                    id = localId,
                                    userName = fs.userName,
                                    message = fs.message,
                                    reply = fs.reply,
                                    status = fs.status,
                                    createdAt = fs.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
                                )
                            }
                    }
            }

            launch {
                remote.observePromos()
                    .catch { e -> handleCloudStreamError(e, "promos") }
                    .collect { docs ->
                        promoDocIds.clear()
                        _cloudPromos.value = docs.mapIndexed { idx, fs ->
                            val localId = (idx + 1).toLong()
                            promoDocIds[localId] = fs.id
                            AdminPromoEntity(
                                id = localId,
                                code = fs.code,
                                bonusAmount = fs.bonusAmount,
                                usageLimit = fs.usageLimit,
                                usedCount = fs.usedCount,
                                isActive = fs.active,
                            )
                        }
                    }
            }

            launch {
                remote.observeVipTiers()
                    .catch { e -> handleCloudStreamError(e, "vip_tiers") }
                    .collect { docs ->
                        _cloudVips.value = docs.sortedBy { it.level }.map { fs ->
                            AdminVipEntity(
                                level = fs.level,
                                title = fs.title,
                                minPoints = fs.minPoints,
                                dailyBonus = fs.dailyBonus,
                            )
                        }
                    }
            }

            launch {
                remote.observeAppConfig()
                    .catch { e -> handleCloudStreamError(e, "app_config") }
                    .collect { fs ->
                        if (fs != null) {
                            _cloudConfig.value = AdminConfigEntity(
                                maintenanceMode = fs.maintenanceMode,
                                signupBonus = fs.signupBonus,
                                minDeposit = fs.minDeposit,
                                minWithdrawal = fs.minWithdrawal,
                                supportPhone = fs.supportPhone,
                                supportEmail = fs.supportEmail,
                                supportTelegram = fs.supportTelegram,
                                latestVersionCode = fs.latestVersionCode,
                                latestVersionName = fs.latestVersionName,
                                forceUpdate = fs.forceUpdate,
                                updateUrl = fs.updateUrl,
                                updateNotes = fs.updateNotes,
                            )
                        }
                    }
            }

            launch {
                remote.observeUpiConfig()
                    .catch { e ->
                        if (e is CancellationException && e.cause == null) throw e
                    }
                    .collect { upi ->
                        _upiConfig.value = upi
                    }
            }

            launch {
                remote.observeAviatorControl()
                    .catch { e ->
                        if (e is CancellationException && e.cause == null) throw e
                    }
                    .collect { fs ->
                        if (fs != null) _aviatorControl.value = fs
                    }
            }

            launch {
                remote.observeAviatorLiveState()
                    .catch { e ->
                        if (e is CancellationException && e.cause == null) throw e
                    }
                    .collect { fs ->
                        _aviatorLiveState.value = fs
                    }
            }

            launch {
                remote.observeAllAviatorBetsForAdmin()
                    .catch { e ->
                        if (e is CancellationException && e.cause == null) throw e
                    }
                    .collect { list ->
                        _aviatorActiveBets.value = list
                    }
            }

            launch {
                remote.observePukaarConfig()
                    .catch { e ->
                        if (e is CancellationException && e.cause == null) throw e
                    }
                    .collect { cfg -> _pukaarConfig.value = cfg }
            }

            launch {
                remote.observeAllPukaarSpinsForAdmin()
                    .catch { e ->
                        if (e is CancellationException && e.cause == null) throw e
                    }
                    .collect { spins -> _pukaarSpins.value = spins }
            }

            launch {
                remote.observeAdminAuditLogsForAdmin()
                    .catch { e ->
                        if (e is CancellationException && e.cause == null) throw e
                    }
                    .collect { logs -> _adminAuditLogs.value = logs }
            }

            launch {
                remote.observeSpinWheelItems()
                    .catch { e ->
                        if (e is CancellationException && e.cause == null) throw e
                    }
                    .collect { list ->
                        _spinWheelItems.value = list
                    }
            }

            launch {
                remote.observeSpinGameSetting()
                    .catch { e ->
                        if (e is CancellationException && e.cause == null) throw e
                    }
                    .collect { setting ->
                        _spinGameSetting.value = setting
                    }
            }
        }
    }

    private fun handleCloudStreamError(error: Throwable, collectionName: String) {
        if (error is CancellationException && error.cause == null) throw error
        _cloudLive.value = false
        val detail = error.localizedMessage ?: "Permission denied"
        _cloudError.value = "Firestore [$collectionName]: $detail"
    }

    private fun requireCloudReady(): Spin567FirestoreRepository? {
        val remote = firestoreRepository
        if (remote == null) {
            viewModelScope.launch {
                _messages.emit("Firebase not configured for this Admin APK yet.")
            }
            return null
        }
        val user = runCatching { Firebase.auth.currentUser }.getOrNull()
        if (user == null) {
            viewModelScope.launch {
                _messages.emit("Tap 'Sign in with Google' at the top to save changes live to Firestore.")
            }
            return null
        }
        return remote
    }

    fun emitMessage(text: String) {
        viewModelScope.launch { _messages.emit(text) }
    }

    fun refreshCloudSync() {
        if (firestoreRepository == null) {
            emitMessage("Add com.spinindiaspin.admin.gkgame in Firebase spin-e81bc to connect live.")
            return
        }
        startFirestoreRealtimeSync()
        emitMessage("Refreshing Cloud Firestore streams...")
    }

    fun initCoreGamesInFirestore() {
        val remote = requireCloudReady() ?: return
        viewModelScope.launch {
            val result = remote.seedCoreCatalogForAdmin()
            if (result.isSuccess) {
                _messages.emit("All 9 User games synced to Firestore [games].")
            } else {
                _messages.emit("Failed: ${result.exceptionOrNull()?.localizedMessage ?: "Permission denied"}")
            }
        }
    }

    fun selectSection(section: AdminSection) {
        _selectedSection.value = section
    }

    fun toggleGameVisibility(game: AdminGameEntity) {
        val remote = requireCloudReady() ?: return
        val toggled = game.copy(isVisible = !game.isVisible)
        val currentImage = _cloudGameImages.value[game.id].orEmpty()
        viewModelScope.launch {
            val res = remote.saveGameConfigForAdmin(toggled.toFsGame(currentImage))
            if (res.isSuccess) {
                _messages.emit("${game.title} is now ${if (toggled.isVisible) "Shown" else "Hidden"} in User app")
            } else {
                _messages.emit("Update failed: ${res.exceptionOrNull()?.localizedMessage ?: "Check admin rules"}")
            }
        }
    }

    fun saveGame(game: AdminGameEntity) {
        val remote = requireCloudReady() ?: return
        val currentImage = _cloudGameImages.value[game.id].orEmpty()
        viewModelScope.launch {
            val res = remote.saveGameConfigForAdmin(game.toFsGame(currentImage))
            if (res.isSuccess) {
                _messages.emit("${game.title} saved to Cloud Firestore")
            } else {
                _messages.emit("Save failed: ${res.exceptionOrNull()?.localizedMessage ?: "Check admin rules"}")
            }
        }
    }

    fun updateGameImage(gameId: String, gameTitle: String, imageUrl: String) {
        val remote = requireCloudReady() ?: return
        val clean = imageUrl.trim()
        if (clean.isEmpty()) {
            deleteGameImage(gameId, gameTitle)
            return
        }
        viewModelScope.launch {
            val res = remote.updateGameImageForAdmin(gameId, clean)
            if (res.isSuccess) {
                _messages.emit("$gameTitle image updated live in User app!")
            } else {
                _messages.emit("Image update failed: ${res.exceptionOrNull()?.localizedMessage ?: "Check rules & size"}")
            }
        }
    }

    fun deleteGameImage(gameId: String, gameTitle: String) {
        val remote = requireCloudReady() ?: return
        viewModelScope.launch {
            val res = remote.deleteGameImageForAdmin(gameId)
            if (res.isSuccess) {
                _messages.emit("$gameTitle custom image deleted (reverted to default).")
            } else {
                _messages.emit("Delete failed: ${res.exceptionOrNull()?.localizedMessage ?: "Check admin rules"}")
            }
        }
    }

    fun createNewGame(
        title: String,
        imageUrl: String,
        category: String = "Slots",
        maxMultiplier: String = "100x",
        minBet: Long = 10L,
        maxBet: Long = 5000L,
        visible: Boolean = true,
        onSuccess: () -> Unit = {},
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) {
            emitMessage("Please enter a game name.")
            return
        }
        val remote = requireCloudReady() ?: return
        val slug = cleanTitle.lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .take(40)
            .ifBlank { "game" }
        val gameId = "${slug}_${(System.currentTimeMillis() % 10_000L)}"
        val safeMin = minBet.coerceAtLeast(1L)
        val safeMax = maxBet.coerceAtLeast(safeMin)
        val fsGame = FsGameConfig(
            id = gameId,
            title = cleanTitle.take(60),
            category = category.trim().ifBlank { "Slots" }.take(40),
            visible = visible,
            minBet = safeMin,
            maxBet = safeMax,
            maxMultiplier = maxMultiplier.trim().ifBlank { "100x" }.take(20),
            notice = "Live & running smoothly",
            imageUrl = imageUrl.trim(),
        )
        viewModelScope.launch {
            val res = remote.saveGameConfigForAdmin(fsGame)
            if (res.isSuccess) {
                _messages.emit("$cleanTitle added! Live in User app now.")
                onSuccess()
            } else {
                _messages.emit("Save failed: ${res.exceptionOrNull()?.localizedMessage ?: "Check admin rules"}")
            }
        }
    }

    fun updateGameDetails(
        game: AdminGameEntity,
        newTitle: String,
        newImageUrl: String,
    ) {
        val remote = requireCloudReady() ?: return
        val cleanTitle = newTitle.trim().ifBlank { game.title }
        val updated = game.copy(title = cleanTitle)
        viewModelScope.launch {
            val res = remote.saveGameConfigForAdmin(updated.toFsGame(newImageUrl.trim()))
            if (res.isSuccess) {
                _messages.emit("$cleanTitle updated live in User app!")
            } else {
                _messages.emit("Update failed: ${res.exceptionOrNull()?.localizedMessage ?: "Check admin rules"}")
            }
        }
    }

    fun deleteGame(gameId: String, gameTitle: String) {
        val remote = requireCloudReady() ?: return
        viewModelScope.launch {
            val res = remote.deleteGameForAdmin(gameId)
            if (res.isSuccess) {
                _messages.emit("$gameTitle deleted from Firestore.")
            } else {
                _messages.emit("Delete failed: ${res.exceptionOrNull()?.localizedMessage ?: "Check admin rules"}")
            }
        }
    }

    fun toggleUserBlocked(user: AdminUserEntity) {
        val remote = requireCloudReady() ?: return
        val remoteId = userDocIds[user.id] ?: return
        val updated = user.copy(isBlocked = !user.isBlocked)
        viewModelScope.launch {
            val res = remote.updateUserForAdmin(
                userId = remoteId,
                name = updated.name,
                mobile = updated.phone.substringBefore(" • "),
                currentBalance = updated.balance,
                vipLevel = updated.vipLevel,
                role = updated.role,
                active = updated.isActive,
                blocked = updated.isBlocked,
            )
            if (res.isSuccess) {
                _messages.emit(if (updated.isBlocked) "${user.name} blocked" else "${user.name} unblocked")
            } else {
                _messages.emit("Action failed: ${res.exceptionOrNull()?.localizedMessage ?: "Permission denied"}")
            }
        }
    }

    fun openUserDetails(user: AdminUserEntity) {
        val docId = userDocIds[user.id] ?: return
        _selectedUserDocId.value = docId
        _selectedUserGameHistory.value = emptyList()
        _selectedUserChats.value = emptyList()
        _selectedSection.value = AdminSection.USER_DETAILS

        val remote = firestoreRepository ?: return
        userDetailJob?.cancel()
        userDetailJob = viewModelScope.launch {
            launch {
                remote.observeGameHistoryForUserForAdmin(docId)
                    .catch { e ->
                        if (e is CancellationException && e.cause == null) throw e
                    }
                    .collect { list ->
                        _selectedUserGameHistory.value = list.sortedByDescending {
                            it.createdAt?.toDate()?.time ?: 0L
                        }
                    }
            }
            launch {
                remote.observeChatsForUserForAdmin(docId)
                    .catch { e ->
                        if (e is CancellationException && e.cause == null) throw e
                    }
                    .collect { list ->
                        _selectedUserChats.value = list.sortedByDescending {
                            it.createdAt?.toDate()?.time ?: 0L
                        }
                    }
            }
        }
    }

    fun creditOrDebitUserBalance(user: AdminUserEntity, amount: Long, isCredit: Boolean) {
        if (amount <= 0L) return
        val remote = requireCloudReady() ?: return
        val remoteId = userDocIds[user.id] ?: return
        viewModelScope.launch {
            val res = remote.adjustUserBalanceForAdmin(
                userId = remoteId,
                amount = amount,
                isCredit = isCredit,
            )
            if (res.isSuccess) {
                val serverNextBalance = res.getOrThrow()
                _cloudUsers.value = _cloudUsers.value.map { existing ->
                    if (userDocIds[existing.id] == remoteId) existing.copy(balance = serverNextBalance) else existing
                }
                val verb = if (isCredit) "Credited ₹$amount to" else "Debited ₹$amount from"
                _messages.emit("$verb ${user.name}'s wallet (Now ₹$serverNextBalance)")
            } else {
                _messages.emit("Update failed: ${res.exceptionOrNull()?.localizedMessage ?: "Permission denied"}")
            }
        }
    }

    fun sendDirectChatToUser(user: AdminUserEntity, message: String) {
        if (message.isBlank()) return
        val remote = requireCloudReady() ?: return
        val remoteId = userDocIds[user.id] ?: return
        viewModelScope.launch {
            val res = remote.sendAdminReplyChat(
                targetUserId = remoteId,
                targetUserName = user.name,
                replyMessage = message.trim(),
            )
            if (res.isSuccess) {
                _messages.emit("Message sent to ${user.name}")
            } else {
                _messages.emit("Send failed: ${res.exceptionOrNull()?.localizedMessage ?: "Permission denied"}")
            }
        }
    }

    fun updateUserBalance(user: AdminUserEntity, newBalance: Long) {
        val remote = requireCloudReady() ?: return
        val remoteId = userDocIds[user.id] ?: return
        val updated = user.copy(balance = newBalance.coerceAtLeast(0L))
        viewModelScope.launch {
            val res = remote.updateUserForAdmin(
                userId = remoteId,
                name = updated.name,
                mobile = updated.phone.substringBefore(" • "),
                currentBalance = updated.balance,
                vipLevel = updated.vipLevel,
                role = updated.role,
                active = updated.isActive,
                blocked = updated.isBlocked,
            )
            if (res.isSuccess) {
                _messages.emit("Updated ${user.name}'s balance in Firestore")
            } else {
                _messages.emit("Update failed: ${res.exceptionOrNull()?.localizedMessage ?: "Permission denied"}")
            }
        }
    }

    fun approveRequest(request: AdminRequestEntity) {
        val remote = requireCloudReady() ?: return
        val remoteId = requestDocIds[request.id] ?: return
        viewModelScope.launch {
            val res = remote.updateRequestStatusForAdmin(remoteId, "APPROVED", request.note)
            if (res.isSuccess) {
                _messages.emit("Approved ₹${request.amount} for ${request.userName}")
            } else {
                _messages.emit("Approve failed: ${res.exceptionOrNull()?.localizedMessage ?: "Permission denied"}")
            }
        }
    }

    fun rejectRequest(request: AdminRequestEntity) {
        val remote = requireCloudReady() ?: return
        val remoteId = requestDocIds[request.id] ?: return
        viewModelScope.launch {
            val res = remote.updateRequestStatusForAdmin(remoteId, "REJECTED", request.note)
            if (res.isSuccess) {
                _messages.emit("Rejected request from ${request.userName}")
            } else {
                _messages.emit("Reject failed: ${res.exceptionOrNull()?.localizedMessage ?: "Permission denied"}")
            }
        }
    }

    fun addSlider(
        title: String,
        message: String,
        imageUrl: String = "",
        onSuccess: () -> Unit = {},
    ) {
        if (title.isBlank() && message.isBlank() && imageUrl.isBlank()) return
        val remote = requireCloudReady() ?: return
        viewModelScope.launch {
            val res = remote.addSliderForAdmin(
                title = title.trim(),
                message = message.trim(),
                imageUrl = imageUrl.trim(),
            )
            if (res.isSuccess) {
                _messages.emit("Slider banner published live to User app!")
                onSuccess()
            } else {
                _messages.emit("Add failed: ${res.exceptionOrNull()?.localizedMessage ?: "Permission denied"}")
            }
        }
    }

    fun toggleSlider(slider: AdminSliderEntity) {
        val remote = requireCloudReady() ?: return
        val remoteId = sliderDocIds[slider.id] ?: return
        viewModelScope.launch {
            val res = remote.toggleSliderForAdmin(remoteId, !slider.isActive)
            if (res.isFailure) {
                _messages.emit("Toggle failed: ${res.exceptionOrNull()?.localizedMessage ?: "Permission denied"}")
            }
        }
    }

    fun deleteSlider(slider: AdminSliderEntity) {
        val remote = requireCloudReady() ?: return
        val remoteId = sliderDocIds[slider.id] ?: return
        viewModelScope.launch {
            val res = remote.deleteSliderForAdmin(remoteId)
            if (res.isSuccess) {
                _messages.emit("Slider removed from Firestore")
            } else {
                _messages.emit("Delete failed: ${res.exceptionOrNull()?.localizedMessage ?: "Permission denied"}")
            }
        }
    }

    fun replyChat(chat: AdminChatEntity, replyText: String) {
        if (replyText.isBlank()) return
        val remote = requireCloudReady() ?: return
        val remoteId = chatDocIds[chat.id] ?: return
        viewModelScope.launch {
            val res = remote.replyChatForAdmin(remoteId, replyText.trim())
            if (res.isSuccess) {
                _messages.emit("Reply sent & marked resolved")
            } else {
                _messages.emit("Reply failed: ${res.exceptionOrNull()?.localizedMessage ?: "Permission denied"}")
            }
        }
    }

    fun addPromo(code: String, bonusAmount: Long, limit: Int) {
        if (code.isBlank() || bonusAmount <= 0L) return
        val remote = requireCloudReady() ?: return
        viewModelScope.launch {
            val res = remote.addPromoForAdmin(code.trim(), bonusAmount, limit.coerceAtLeast(1))
            if (res.isSuccess) {
                _messages.emit("Promo ${code.uppercase()} created in Firestore")
            } else {
                _messages.emit("Create failed: ${res.exceptionOrNull()?.localizedMessage ?: "Permission denied"}")
            }
        }
    }

    fun togglePromo(promo: AdminPromoEntity) {
        val remote = requireCloudReady() ?: return
        val remoteId = promoDocIds[promo.id] ?: return
        viewModelScope.launch {
            val res = remote.togglePromoForAdmin(remoteId, !promo.isActive)
            if (res.isFailure) {
                _messages.emit("Toggle failed: ${res.exceptionOrNull()?.localizedMessage ?: "Permission denied"}")
            }
        }
    }

    fun deletePromo(promo: AdminPromoEntity) {
        val remote = requireCloudReady() ?: return
        val remoteId = promoDocIds[promo.id] ?: return
        viewModelScope.launch {
            val res = remote.deletePromoForAdmin(remoteId)
            if (res.isSuccess) {
                _messages.emit("Promo ${promo.code} deleted")
            } else {
                _messages.emit("Delete failed: ${res.exceptionOrNull()?.localizedMessage ?: "Permission denied"}")
            }
        }
    }

    fun updateVipTier(tier: AdminVipEntity) {
        val remote = requireCloudReady() ?: return
        viewModelScope.launch {
            val res = remote.saveVipTierForAdmin(tier.level, tier.title, tier.minPoints, tier.dailyBonus)
            if (res.isSuccess) {
                _messages.emit("VIP ${tier.level} updated in Firestore")
            } else {
                _messages.emit("Update failed: ${res.exceptionOrNull()?.localizedMessage ?: "Permission denied"}")
            }
        }
    }

    fun saveConfig(config: AdminConfigEntity, message: String = "Settings saved to Firestore") {
        val remote = requireCloudReady() ?: return
        viewModelScope.launch {
            val res = remote.saveAppConfigForAdmin(
                FsAppConfig(
                    id = "singleton",
                    maintenanceMode = config.maintenanceMode,
                    signupBonus = config.signupBonus,
                    minDeposit = config.minDeposit,
                    minWithdrawal = config.minWithdrawal,
                    supportPhone = config.supportPhone,
                    supportEmail = config.supportEmail,
                    supportTelegram = config.supportTelegram,
                    latestVersionCode = config.latestVersionCode,
                    latestVersionName = config.latestVersionName,
                    forceUpdate = config.forceUpdate,
                    updateUrl = config.updateUrl,
                    updateNotes = config.updateNotes,
                ),
            )
            if (res.isSuccess) {
                _messages.emit(message)
            } else {
                _messages.emit("Save failed: ${res.exceptionOrNull()?.localizedMessage ?: "Permission denied"}")
            }
        }
    }

    private fun AdminGameEntity.toFsGame(imageUrl: String) = FsGameConfig(
        id = id,
        title = title,
        category = category,
        visible = isVisible,
        minBet = minBet,
        maxBet = maxBet,
        maxMultiplier = maxMultiplier,
        notice = notice,
        imageUrl = imageUrl,
    )

    private data class CoreData(
        val users: List<AdminUserEntity>,
        val games: List<AdminGameEntity>,
        val gameImages: Map<String, String>,
        val requests: List<AdminRequestEntity>,
        val sliders: List<AdminSliderEntity>,
    )

    private data class MetaData(
        val chats: List<AdminChatEntity>,
        val promos: List<AdminPromoEntity>,
        val vips: List<AdminVipEntity>,
        val config: AdminConfigEntity,
        val section: AdminSection,
    )

    private data class StatusData(
        val live: Boolean,
        val error: String,
        val signedIn: Boolean,
        val email: String,
        val sliderImages: Map<Long, String>,
    )

    fun toggleAviatorAutoSmall(enabled: Boolean) {
        val remote = requireCloudReady() ?: return
        val current = _aviatorControl.value
        val nextCsv = if (enabled && current.sequenceCsv.isBlank()) {
            com.example.firebase.AviatorSequenceParser.DEFAULT_AUTO_SMALL_SEQUENCE_CSV
        } else current.sequenceCsv
        val nextCount = if (enabled && current.sequenceCsv.isBlank()) {
            com.example.firebase.AviatorSequenceParser.DEFAULT_AUTO_SMALL_SEQUENCE.size
        } else current.sequenceCount
        val nextFile = if (enabled && current.sequenceCsv.isBlank()) {
            "Small Preset ($nextCount)"
        } else current.fileName
        viewModelScope.launch {
            val res = remote.saveAviatorControlForAdmin(
                autoSmallEnabled = enabled,
                sequenceCsv = nextCsv,
                sequenceCount = nextCount,
                manualCrashOverride = current.manualCrashOverride,
                manualCrashToken = current.manualCrashToken,
                instantCrashToken = current.instantCrashToken,
                fileName = nextFile,
            )
            if (res.isSuccess) {
                _messages.emit(if (enabled) "Auto Small ON ($nextCount numbers synced)" else "Auto Small turned OFF")
            } else {
                _messages.emit("Failed: ${res.exceptionOrNull()?.localizedMessage ?: "Check Firestore rules"}")
            }
        }
    }

    fun addAviatorManualCrash(multiplier: Double) {
        val remote = requireCloudReady() ?: return
        val current = _aviatorControl.value
        val safeMult = multiplier.coerceIn(1.01, 10_000.0)
        val nextToken = current.manualCrashToken + 1L
        viewModelScope.launch {
            val res = remote.saveAviatorControlForAdmin(
                autoSmallEnabled = current.autoSmallEnabled,
                sequenceCsv = current.sequenceCsv,
                sequenceCount = current.sequenceCount,
                manualCrashOverride = safeMult,
                manualCrashToken = nextToken,
                instantCrashToken = current.instantCrashToken,
                fileName = current.fileName,
            )
            if (res.isSuccess) {
                _messages.emit("Crash override ${String.format(java.util.Locale.US, "%.2fx", safeMult)} sent live!")
            } else {
                _messages.emit("Failed: ${res.exceptionOrNull()?.localizedMessage ?: "Check Firestore rules"}")
            }
        }
    }

    fun triggerAviatorInstantCrash() {
        val remote = requireCloudReady() ?: return
        val current = _aviatorControl.value
        val nextInstantToken = current.instantCrashToken + 1L
        viewModelScope.launch {
            val res = remote.saveAviatorControlForAdmin(
                autoSmallEnabled = current.autoSmallEnabled,
                sequenceCsv = current.sequenceCsv,
                sequenceCount = current.sequenceCount,
                manualCrashOverride = current.manualCrashOverride,
                manualCrashToken = current.manualCrashToken,
                instantCrashToken = nextInstantToken,
                fileName = current.fileName,
            )
            if (res.isSuccess) {
                _messages.emit("Instant CRASH signal sent to live Aviator game!")
            } else {
                _messages.emit("Crash failed: ${res.exceptionOrNull()?.localizedMessage ?: "Check Firestore rules"}")
            }
        }
    }

    fun clearAviatorManualCrash() {
        val remote = requireCloudReady() ?: return
        val current = _aviatorControl.value
        viewModelScope.launch {
            val res = remote.saveAviatorControlForAdmin(
                autoSmallEnabled = current.autoSmallEnabled,
                sequenceCsv = current.sequenceCsv,
                sequenceCount = current.sequenceCount,
                manualCrashOverride = 0.0,
                manualCrashToken = current.manualCrashToken,
                instantCrashToken = current.instantCrashToken,
                fileName = current.fileName,
            )
            if (res.isSuccess) {
                _messages.emit("Manual crash override cleared")
            } else {
                _messages.emit("Failed: ${res.exceptionOrNull()?.localizedMessage ?: "Check Firestore rules"}")
            }
        }
    }

    fun saveAviatorSequence(csv: String, count: Int, fileName: String) {
        val remote = requireCloudReady() ?: return
        val current = _aviatorControl.value
        viewModelScope.launch {
            val res = remote.saveAviatorControlForAdmin(
                autoSmallEnabled = current.autoSmallEnabled,
                sequenceCsv = csv,
                sequenceCount = count,
                manualCrashOverride = current.manualCrashOverride,
                manualCrashToken = current.manualCrashToken,
                instantCrashToken = current.instantCrashToken,
                fileName = fileName,
            )
            if (res.isSuccess) {
                _messages.emit("Saved $count crash numbers ($fileName) to Firestore!")
            } else {
                _messages.emit("Save failed: ${res.exceptionOrNull()?.localizedMessage ?: "Check Firestore rules"}")
            }
        }
    }

    fun addSpinWheelItem(number: Int, colorName: String, colorHex: String) {
        val remote = requireCloudReady() ?: return
        val nextOrder = (_spinWheelItems.value.maxOfOrNull { it.sortOrder } ?: -1) + 1
        viewModelScope.launch {
            val res = remote.addSpinWheelItemForAdmin(number, colorName, colorHex, nextOrder)
            if (res.isSuccess) {
                _messages.emit("Saved #$number ($colorName) live to User Spin Game!")
            } else {
                _messages.emit("Save failed: ${res.exceptionOrNull()?.localizedMessage ?: "Check Firestore rules"}")
            }
        }
    }

    fun updateSpinWheelItem(item: FsSpinWheelItem, number: Int, colorName: String, colorHex: String) {
        val remote = requireCloudReady() ?: return
        viewModelScope.launch {
            val res = remote.updateSpinWheelItemForAdmin(item.id, number, colorName, colorHex, item.sortOrder)
            if (res.isSuccess) {
                _messages.emit("Updated #$number ($colorName) live!")
            } else {
                _messages.emit("Update failed: ${res.exceptionOrNull()?.localizedMessage ?: "Check Firestore rules"}")
            }
        }
    }

    fun deleteSpinWheelItem(item: FsSpinWheelItem) {
        val remote = requireCloudReady() ?: return
        viewModelScope.launch {
            val res = remote.deleteSpinWheelItemForAdmin(item.id)
            if (res.isSuccess) {
                _messages.emit("Deleted #${item.number} (${item.colorName})")
            } else {
                _messages.emit("Delete failed: ${res.exceptionOrNull()?.localizedMessage ?: "Check Firestore rules"}")
            }
        }
    }

    fun savePukaarRtpConfig(targetRtpPercent: Double) {
        val remote = requireCloudReady() ?: return
        viewModelScope.launch {
            val res = remote.savePukaarConfigForAdmin(
                targetRtpPercent = targetRtpPercent,
                adminEmail = _adminEmail.value.ifBlank { "admin" },
            )
            if (res.isSuccess) {
                val edge = 100.0 - targetRtpPercent.coerceIn(70.0, 98.0)
                _messages.emit("Pukaar global RTP updated to ${String.format(java.util.Locale.US, "%.1f", targetRtpPercent)}% (House Edge ${String.format(java.util.Locale.US, "%.1f", edge)}%) & logged!")
            } else {
                _messages.emit("RTP update failed: ${res.exceptionOrNull()?.localizedMessage ?: "Check Firestore rules"}")
            }
        }
    }

    fun saveSpinGameSetting(mode: String, randomMin: Int, randomMax: Int) {
        val remote = requireCloudReady() ?: return
        viewModelScope.launch {
            val res = remote.saveSpinGameSettingForAdmin(mode, randomMin, randomMax)
            if (res.isSuccess) {
                val safeMode = if (mode.equals("AUTO", ignoreCase = true)) "AUTO" else "MANUAL"
                _messages.emit("Spin Game Setting saved: $safeMode ($randomMin–$randomMax)")
            } else {
                _messages.emit("Setting save failed: ${res.exceptionOrNull()?.localizedMessage ?: "Check Firestore rules"}")
            }
        }
    }

    fun saveUpiConfig(
        upiId: String,
        mobileNumber: String,
        qrImageData: String,
        payeeName: String = "Spin 567",
    ) {
        val remote = requireCloudReady() ?: return
        viewModelScope.launch {
            val res = remote.saveUpiConfigForAdmin(
                upiId = upiId,
                mobileNumber = mobileNumber,
                qrImageData = qrImageData,
                payeeName = payeeName,
            )
            if (res.isSuccess) {
                _messages.emit("UPI details updated live in User app!")
            } else {
                _messages.emit("UPI update failed: ${res.exceptionOrNull()?.localizedMessage ?: "Check Firestore rules"}")
            }
        }
    }

    fun saveQuickDepositAmounts(amounts: List<Long>) {
        val remote = requireCloudReady() ?: return
        viewModelScope.launch {
            val res = remote.saveQuickDepositAmountsForAdmin(amounts)
            if (res.isSuccess) {
                _messages.emit("Deposit amount buttons updated live in User app!")
            } else {
                _messages.emit("Save failed: ${res.exceptionOrNull()?.localizedMessage ?: "Check Firestore rules"}")
            }
        }
    }

    fun saveRewardsTodayRule(rule: RewardTodayRule) {
        val remote = requireCloudReady() ?: return
        val next = _rewardsTodayConfig.value.withRule(rule)
        viewModelScope.launch {
            val res = remote.saveRewardsTodayConfigForAdmin(next)
            if (res.isSuccess) {
                _rewardsTodayConfig.value = next
                _messages.emit("Saved Level ${rule.level} • ₹${rule.amount} live to User app!")
            } else {
                _messages.emit("Save failed: ${res.exceptionOrNull()?.localizedMessage ?: "Check Firestore rules"}")
            }
        }
    }

    fun saveInviteUrl(url: String) {
        val remote = requireCloudReady() ?: return
        val cleanUrl = url.trim().ifBlank { InviteRewardConfig.DEFAULT_INVITE_BASE_URL }
        val next = _inviteRewardConfig.value.copy(inviteUrl = cleanUrl)
        viewModelScope.launch {
            val res = remote.saveInviteRewardConfigForAdmin(next)
            if (res.isSuccess) {
                _inviteRewardConfig.value = next
                _messages.emit("Invite URL saved live to User app!")
            } else {
                _messages.emit("Save failed: ${res.exceptionOrNull()?.localizedMessage ?: "Check Firestore rules"}")
            }
        }
    }

    fun saveInviteChestRule(playersRequired: Int, amount: Long) {
        val remote = requireCloudReady() ?: return
        if (playersRequired <= 0) {
            emitMessage("Enter a valid player count (1 or more)")
            return
        }
        val next = _inviteRewardConfig.value.withRule(playersRequired, amount)
        viewModelScope.launch {
            val res = remote.saveInviteRewardConfigForAdmin(next)
            if (res.isSuccess) {
                _inviteRewardConfig.value = next
                _messages.emit("Saved $playersRequired Player(s) → ₹$amount chest live!")
            } else {
                _messages.emit("Save failed: ${res.exceptionOrNull()?.localizedMessage ?: "Check Firestore rules"}")
            }
        }
    }

    fun deleteInviteChestRule(playersRequired: Int) {
        val remote = requireCloudReady() ?: return
        val next = _inviteRewardConfig.value.withoutRule(playersRequired)
        viewModelScope.launch {
            val res = remote.saveInviteRewardConfigForAdmin(next)
            if (res.isSuccess) {
                _inviteRewardConfig.value = next
                _messages.emit("Removed $playersRequired Player(s) chest rule")
            } else {
                _messages.emit("Delete failed: ${res.exceptionOrNull()?.localizedMessage ?: "Check Firestore rules"}")
            }
        }
    }

    private data class ExtraCloudData(
        val pukaarConfig: FsPukaarConfig,
        val pukaarSpins: List<FsPukaarSpinRecord>,
        val auditLogs: List<FsAdminAuditLog>,
        val upiConfig: FsUpiConfig,
        val rewardsTodayConfig: RewardsTodayConfig,
        val inviteRewardConfig: InviteRewardConfig,
        val requestDetails: Map<Long, FsWalletRequest>,
    )

    private data class UserDetailData(
        val docId: String,
        val history: List<FsGameHistory>,
        val chats: List<FsSupportChat>,
    )

    private data class AviatorRealtimeData(
        val control: FsAviatorControl,
        val liveState: FsAviatorLiveState?,
        val activeBets: List<FsAviatorActiveBet>,
        val spinWheelItems: List<FsSpinWheelItem>,
        val spinGameSetting: FsSpinGameSetting,
    )
}

class AdminViewModelFactory(
    private val repository: AdminRepository,
    private val firestoreRepository: Spin567FirestoreRepository? = null,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AdminViewModel::class.java)) {
            return AdminViewModel(repository, firestoreRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
