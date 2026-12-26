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
import com.example.firebase.FsAppConfig
import com.example.firebase.FsGameConfig
import com.example.firebase.Spin567FirestoreRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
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
    val isCloudLive: Boolean = false,
    val selectedSection: AdminSection = AdminSection.DASHBOARD,
    val users: List<AdminUserEntity> = emptyList(),
    val games: List<AdminGameEntity> = emptyList(),
    val requests: List<AdminRequestEntity> = emptyList(),
    val sliders: List<AdminSliderEntity> = emptyList(),
    val chats: List<AdminChatEntity> = emptyList(),
    val promos: List<AdminPromoEntity> = emptyList(),
    val vipTiers: List<AdminVipEntity> = emptyList(),
    val config: AdminConfigEntity = AdminConfigEntity(),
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

class AdminViewModel(
    private val repository: AdminRepository,
    private val firestoreRepository: Spin567FirestoreRepository? = null,
) : ViewModel() {

    private val _selectedSection = MutableStateFlow(AdminSection.DASHBOARD)
    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 6)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private val _cloudLive = MutableStateFlow(false)
    private val _cloudUsers = MutableStateFlow<List<AdminUserEntity>?>(null)
    private val _cloudGames = MutableStateFlow<List<AdminGameEntity>?>(null)
    private val _cloudRequests = MutableStateFlow<List<AdminRequestEntity>?>(null)
    private val _cloudSliders = MutableStateFlow<List<AdminSliderEntity>?>(null)
    private val _cloudChats = MutableStateFlow<List<AdminChatEntity>?>(null)
    private val _cloudPromos = MutableStateFlow<List<AdminPromoEntity>?>(null)
    private val _cloudVips = MutableStateFlow<List<AdminVipEntity>?>(null)
    private val _cloudConfig = MutableStateFlow<AdminConfigEntity?>(null)

    private val userDocIds = mutableMapOf<Long, String>()
    private val requestDocIds = mutableMapOf<Long, String>()
    private val sliderDocIds = mutableMapOf<Long, String>()
    private val chatDocIds = mutableMapOf<Long, String>()
    private val promoDocIds = mutableMapOf<Long, String>()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
        startFirestoreRealtimeSync()
        viewModelScope.launch {
            val localCoreFlow = combine(
                repository.usersFlow,
                repository.gamesFlow,
                repository.requestsFlow,
                repository.slidersFlow,
            ) { users, games, requests, sliders ->
                Quad(users, games, requests, sliders)
            }
            val localMetaFlow = combine(
                repository.chatsFlow,
                repository.promosFlow,
                repository.vipTiersFlow,
                repository.configFlow,
                _selectedSection,
            ) { chats, promos, vips, config, section ->
                Quint(chats, promos, vips, config, section)
            }
            val cloudCoreFlow = combine(
                _cloudUsers,
                _cloudGames,
                _cloudRequests,
                _cloudSliders,
            ) { users, games, requests, sliders ->
                Quad(users, games, requests, sliders)
            }
            val cloudMetaFlow = combine(
                _cloudChats,
                _cloudPromos,
                _cloudVips,
                _cloudConfig,
                _cloudLive,
            ) { chats, promos, vips, config, live ->
                Quint(chats, promos, vips, config, live)
            }
            combine(localCoreFlow, localMetaFlow, cloudCoreFlow, cloudMetaFlow) { localCore, localMeta, cloudCore, cloudMeta ->
                val isLive = cloudMeta.e
                AdminUiState(
                    isLoading = false,
                    isCloudLive = isLive,
                    selectedSection = localMeta.e,
                    users = if (isLive && cloudCore.a != null) cloudCore.a else localCore.a,
                    games = if (isLive && !cloudCore.b.isNullOrEmpty()) cloudCore.b else localCore.b,
                    requests = if (isLive && cloudCore.c != null) cloudCore.c else localCore.c,
                    sliders = if (isLive && cloudCore.d != null) cloudCore.d else localCore.d,
                    chats = if (isLive && cloudMeta.a != null) cloudMeta.a else localMeta.a,
                    promos = if (isLive && cloudMeta.b != null) cloudMeta.b else localMeta.b,
                    vipTiers = if (isLive && !cloudMeta.c.isNullOrEmpty()) cloudMeta.c else localMeta.c,
                    config = if (isLive && cloudMeta.d != null) cloudMeta.d else localMeta.d,
                )
            }.collect { combined ->
                _uiState.value = combined
            }
        }
    }

    private fun startFirestoreRealtimeSync() {
        val remote = firestoreRepository ?: return
        if (Firebase.auth.currentUser == null) return

        viewModelScope.launch {
            remote.seedCoreCatalogForAdmin()
        }

        viewModelScope.launch {
            remote.observeAllUsersForAdmin()
                .catch { e -> handleCloudStreamError(e) }
                .collect { docs ->
                    userDocIds.clear()
                    _cloudUsers.value = docs.mapIndexed { idx, fs ->
                        val localId = (idx + 1).toLong()
                        val key = fs.userId.ifBlank { localId.toString() }
                        userDocIds[localId] = key
                        AdminUserEntity(
                            id = localId,
                            name = fs.name.ifBlank { "Player 567" },
                            phone = fs.mobile.ifBlank { fs.email },
                            balance = fs.currentBalance,
                            vipLevel = fs.vipLevel,
                            role = fs.role,
                            isActive = fs.active,
                            isBlocked = fs.blocked,
                            joinedAt = fs.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
                        )
                    }
                    _cloudLive.value = true
                }
        }

        viewModelScope.launch {
            remote.observeGames()
                .catch { e -> handleCloudStreamError(e) }
                .collect { docs ->
                    _cloudGames.value = docs.map { fs ->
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
                    _cloudLive.value = true
                }
        }

        viewModelScope.launch {
            remote.observeAllRequestsForAdmin()
                .catch { e -> handleCloudStreamError(e) }
                .collect { docs ->
                    requestDocIds.clear()
                    _cloudRequests.value = docs.mapIndexed { idx, fs ->
                        val localId = (idx + 1).toLong()
                        requestDocIds[localId] = fs.id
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
                    _cloudLive.value = true
                }
        }

        viewModelScope.launch {
            remote.observeSliders()
                .catch { e -> handleCloudStreamError(e) }
                .collect { docs ->
                    sliderDocIds.clear()
                    _cloudSliders.value = docs.mapIndexed { idx, fs ->
                        val localId = (idx + 1).toLong()
                        sliderDocIds[localId] = fs.id
                        AdminSliderEntity(
                            id = localId,
                            title = fs.title,
                            message = fs.message,
                            isActive = fs.active,
                            createdAt = fs.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
                        )
                    }
                }
        }

        viewModelScope.launch {
            remote.observeAllChatsForAdmin()
                .catch { e -> handleCloudStreamError(e) }
                .collect { docs ->
                    chatDocIds.clear()
                    _cloudChats.value = docs.mapIndexed { idx, fs ->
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

        viewModelScope.launch {
            remote.observePromos()
                .catch { e -> handleCloudStreamError(e) }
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

        viewModelScope.launch {
            remote.observeVipTiers()
                .catch { e -> handleCloudStreamError(e) }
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

        viewModelScope.launch {
            remote.observeAppConfig()
                .catch { e -> handleCloudStreamError(e) }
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
    }

    private fun handleCloudStreamError(error: Throwable) {
        if (error is CancellationException && error.cause == null) throw error
        _cloudLive.value = false
    }

    fun refreshCloudSync() {
        startFirestoreRealtimeSync()
    }

    fun selectSection(section: AdminSection) {
        _selectedSection.value = section
    }

    fun toggleGameVisibility(game: AdminGameEntity) {
        val toggled = game.copy(isVisible = !game.isVisible)
        viewModelScope.launch {
            if (_cloudLive.value && firestoreRepository != null) {
                firestoreRepository.saveGameConfigForAdmin(toggled.toFsGame())
            } else {
                repository.toggleGameVisibility(game)
            }
            val status = if (toggled.isVisible) "Shown" else "Hidden"
            _messages.emit("${game.title} is now $status")
        }
    }

    fun saveGame(game: AdminGameEntity) {
        viewModelScope.launch {
            if (_cloudLive.value && firestoreRepository != null) {
                firestoreRepository.saveGameConfigForAdmin(game.toFsGame())
            } else {
                repository.saveGame(game)
            }
            _messages.emit("${game.title} settings saved")
        }
    }

    fun addUser(name: String, phone: String, balance: Long, role: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addUser(name.trim(), phone.trim(), balance.coerceAtLeast(0L), role)
            _messages.emit("Added $name")
        }
    }

    fun toggleUserBlocked(user: AdminUserEntity) {
        val updated = user.copy(isBlocked = !user.isBlocked)
        viewModelScope.launch {
            val remoteId = userDocIds[user.id]
            if (_cloudLive.value && firestoreRepository != null && remoteId != null) {
                firestoreRepository.updateUserForAdmin(
                    userId = remoteId,
                    name = updated.name,
                    mobile = updated.phone,
                    currentBalance = updated.balance,
                    vipLevel = updated.vipLevel,
                    role = updated.role,
                    active = updated.isActive,
                    blocked = updated.isBlocked,
                )
            } else {
                repository.updateUser(updated)
            }
            _messages.emit(if (updated.isBlocked) "${user.name} blocked" else "${user.name} unblocked")
        }
    }

    fun updateUserBalance(user: AdminUserEntity, newBalance: Long) {
        val updated = user.copy(balance = newBalance.coerceAtLeast(0L))
        viewModelScope.launch {
            val remoteId = userDocIds[user.id]
            if (_cloudLive.value && firestoreRepository != null && remoteId != null) {
                firestoreRepository.updateUserForAdmin(
                    userId = remoteId,
                    name = updated.name,
                    mobile = updated.phone,
                    currentBalance = updated.balance,
                    vipLevel = updated.vipLevel,
                    role = updated.role,
                    active = updated.isActive,
                    blocked = updated.isBlocked,
                )
            } else {
                repository.updateUser(updated)
            }
            _messages.emit("Updated ${user.name}'s balance")
        }
    }

    fun approveRequest(request: AdminRequestEntity) {
        viewModelScope.launch {
            val remoteId = requestDocIds[request.id]
            if (_cloudLive.value && firestoreRepository != null && !remoteId.isNullOrBlank()) {
                firestoreRepository.updateRequestStatusForAdmin(remoteId, "APPROVED", request.note)
            } else {
                repository.processRequest(request, "APPROVED")
            }
            _messages.emit("Approved ₹${request.amount} for ${request.userName}")
        }
    }

    fun rejectRequest(request: AdminRequestEntity) {
        viewModelScope.launch {
            val remoteId = requestDocIds[request.id]
            if (_cloudLive.value && firestoreRepository != null && !remoteId.isNullOrBlank()) {
                firestoreRepository.updateRequestStatusForAdmin(remoteId, "REJECTED", request.note)
            } else {
                repository.processRequest(request, "REJECTED")
            }
            _messages.emit("Rejected request from ${request.userName}")
        }
    }

    fun addSlider(title: String, message: String) {
        if (title.isBlank() || message.isBlank()) return
        viewModelScope.launch {
            if (_cloudLive.value && firestoreRepository != null) {
                firestoreRepository.addSliderForAdmin(title.trim(), message.trim())
            } else {
                repository.addSlider(title.trim(), message.trim())
            }
            _messages.emit("Slider banner added")
        }
    }

    fun toggleSlider(slider: AdminSliderEntity) {
        viewModelScope.launch {
            val remoteId = sliderDocIds[slider.id]
            if (_cloudLive.value && firestoreRepository != null && !remoteId.isNullOrBlank()) {
                firestoreRepository.toggleSliderForAdmin(remoteId, !slider.isActive)
            } else {
                repository.toggleSlider(slider)
            }
        }
    }

    fun deleteSlider(slider: AdminSliderEntity) {
        viewModelScope.launch {
            val remoteId = sliderDocIds[slider.id]
            if (_cloudLive.value && firestoreRepository != null && !remoteId.isNullOrBlank()) {
                firestoreRepository.deleteSliderForAdmin(remoteId)
            } else {
                repository.deleteSlider(slider)
            }
            _messages.emit("Slider removed")
        }
    }

    fun replyChat(chat: AdminChatEntity, replyText: String) {
        if (replyText.isBlank()) return
        viewModelScope.launch {
            val remoteId = chatDocIds[chat.id]
            if (_cloudLive.value && firestoreRepository != null && !remoteId.isNullOrBlank()) {
                firestoreRepository.replyChatForAdmin(remoteId, replyText.trim())
            } else {
                repository.replyChat(chat, replyText.trim())
            }
            _messages.emit("Reply sent & marked resolved")
        }
    }

    fun addPromo(code: String, bonusAmount: Long, limit: Int) {
        if (code.isBlank() || bonusAmount <= 0L) return
        viewModelScope.launch {
            if (_cloudLive.value && firestoreRepository != null) {
                firestoreRepository.addPromoForAdmin(code.trim(), bonusAmount, limit.coerceAtLeast(1))
            } else {
                repository.addPromo(code.trim(), bonusAmount, limit.coerceAtLeast(1))
            }
            _messages.emit("Promo ${code.uppercase()} created")
        }
    }

    fun togglePromo(promo: AdminPromoEntity) {
        viewModelScope.launch {
            val remoteId = promoDocIds[promo.id]
            if (_cloudLive.value && firestoreRepository != null && !remoteId.isNullOrBlank()) {
                firestoreRepository.togglePromoForAdmin(remoteId, !promo.isActive)
            } else {
                repository.togglePromo(promo)
            }
        }
    }

    fun deletePromo(promo: AdminPromoEntity) {
        viewModelScope.launch {
            val remoteId = promoDocIds[promo.id]
            if (_cloudLive.value && firestoreRepository != null && !remoteId.isNullOrBlank()) {
                firestoreRepository.deletePromoForAdmin(remoteId)
            } else {
                repository.deletePromo(promo)
            }
            _messages.emit("Promo ${promo.code} deleted")
        }
    }

    fun updateVipTier(tier: AdminVipEntity) {
        viewModelScope.launch {
            if (_cloudLive.value && firestoreRepository != null) {
                firestoreRepository.saveVipTierForAdmin(tier.level, tier.title, tier.minPoints, tier.dailyBonus)
            } else {
                repository.updateVipTier(tier)
            }
            _messages.emit("VIP ${tier.level} updated")
        }
    }

    fun saveConfig(config: AdminConfigEntity, message: String = "Settings saved") {
        viewModelScope.launch {
            if (_cloudLive.value && firestoreRepository != null) {
                firestoreRepository.saveAppConfigForAdmin(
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
            } else {
                repository.saveConfig(config)
            }
            _messages.emit(message)
        }
    }

    private fun AdminGameEntity.toFsGame() = FsGameConfig(
        id = id,
        title = title,
        category = category,
        visible = isVisible,
        minBet = minBet,
        maxBet = maxBet,
        maxMultiplier = maxMultiplier,
        notice = notice,
    )

    private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
    private data class Quint<A, B, C, D, E>(val a: A, val b: B, val c: C, val d: D, val e: E)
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
