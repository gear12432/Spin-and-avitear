package com.example.ui.lobby

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LobbyViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LobbyUiState())
    val uiState: StateFlow<LobbyUiState> = _uiState.asStateFlow()

    private val _backStack = MutableStateFlow<List<AppDestination>>(listOf(AppDestination.Lobby))
    val backStack: StateFlow<List<AppDestination>> = _backStack.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    val currentDestination: AppDestination
        get() = _backStack.value.lastOrNull() ?: AppDestination.Lobby

    init {
        // Live ticking countdown timer & gentle simulated demo jackpot increment
        viewModelScope.launch {
            var tick = 0
            while (true) {
                delay(1000L)
                tick += 1
                _uiState.update { state ->
                    val nextSeconds = if (state.countdownSecondsLeft > 0L) {
                        state.countdownSecondsLeft - 1L
                    } else {
                        (4 * 3600L) + (38 * 60L) + 10L
                    }
                    val nextPool = if (tick % 4 == 0) {
                        state.jackpotPoolAmount + ((tick % 3) + 1) * 7L
                    } else {
                        state.jackpotPoolAmount
                    }
                    state.copy(
                        countdownSecondsLeft = nextSeconds,
                        jackpotPoolAmount = nextPool,
                    )
                }
            }
        }
    }

    fun navigateTo(destination: AppDestination) {
        _backStack.update { stack ->
            if (destination == AppDestination.Lobby) {
                listOf(AppDestination.Lobby)
            } else if (stack.lastOrNull() == destination) {
                stack
            } else {
                // Keep bottom-bar top-level destinations crisp without huge duplicate stacks
                val isTabRoot = destination in setOf(
                    AppDestination.Bank,
                    AppDestination.LuckyWheel,
                    AppDestination.ReferEarn,
                    AppDestination.Events,
                )
                if (isTabRoot) {
                    listOf(AppDestination.Lobby, destination)
                } else {
                    stack + destination
                }
            }
        }
    }

    fun navigateBack(): Boolean {
        val current = _backStack.value
        return if (current.size > 1) {
            _backStack.value = current.dropLast(1)
            true
        } else {
            false
        }
    }

    fun selectCategoryAndOpen(category: LobbyCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
        navigateTo(AppDestination.Category(category))
    }

    fun clearProfileBadge() {
        _uiState.update { it.copy(profileBadgeCount = 0) }
    }

    fun toggleFavorite(gameId: String) {
        _uiState.update { state ->
            state.copy(
                games = state.games.map { game ->
                    if (game.id == gameId) game.copy(isFavorite = !game.isFavorite) else game
                },
            )
        }
    }

    fun startDownloadGame(gameId: String) {
        val existing = _uiState.value.games.firstOrNull { it.id == gameId } ?: return
        if (existing.isDownloaded || existing.isDownloading) return

        viewModelScope.launch {
            for (step in 1..10) {
                _uiState.update { state ->
                    state.copy(
                        games = state.games.map { game ->
                            if (game.id == gameId) {
                                game.copy(
                                    isDownloading = true,
                                    downloadProgress = step / 10f,
                                )
                            } else game
                        },
                    )
                }
                delay(140L)
            }
            _uiState.update { state ->
                state.copy(
                    games = state.games.map { game ->
                        if (game.id == gameId) {
                            game.copy(
                                isDownloading = false,
                                isDownloaded = true,
                                downloadProgress = 1f,
                            )
                        } else game
                    },
                )
            }
            _messages.emit("${existing.title} ready to open!")
        }
    }

    fun buyVirtualLottoTicket() {
        val current = _uiState.value.myLottoTickets
        val max = _uiState.value.maxLottoTickets
        if (current >= max) {
            viewModelScope.launch { _messages.emit("Max demo tickets ($max/$max) reached") }
            return
        }
        _uiState.update { it.copy(myLottoTickets = it.myLottoTickets + 1) }
        viewModelScope.launch { _messages.emit("Demo Lotto Ticket #${current + 1} added") }
    }

    fun joinJalsaEvent() {
        if (_uiState.value.jalsaJoined) return
        _uiState.update { state ->
            state.copy(
                jalsaJoined = true,
                events = state.events.map { e ->
                    if (e.id == "jalsa") e.copy(isJoined = true, rewardLabel = "Joined") else e
                },
            )
        }
        viewModelScope.launch { _messages.emit("Joined Jalsa Festival event!") }
    }

    fun markVipDailyClaimed() {
        _uiState.update { it.copy(vipDailyClaimed = true) }
    }

    fun markAllNotificationsRead() {
        _uiState.update { state ->
            state.copy(
                notifications = state.notifications.map { it.copy(isUnread = false) },
            )
        }
    }

    fun markNotificationRead(id: String) {
        _uiState.update { state ->
            state.copy(
                notifications = state.notifications.map {
                    if (it.id == id) it.copy(isUnread = false) else it
                },
            )
        }
    }

    fun toggleSoundEffects() {
        _uiState.update { it.copy(soundEffectsEnabled = !it.soundEffectsEnabled) }
    }

    fun updateDisplayName(name: String) {
        if (name.isNotBlank()) {
            _uiState.update { it.copy(displayName = name.trim()) }
        }
    }

    fun setGamesLoading() {
        _uiState.update { it.copy(gamesLoading = true, gamesError = "") }
    }

    fun setGamesError(message: String) {
        _uiState.update {
            it.copy(
                gamesLoading = false,
                gamesError = message,
            )
        }
    }

    fun applyRemoteGameConfigs(remoteGames: List<com.example.firebase.FsGameConfig>) {
        val currentFavorites = _uiState.value.games
            .filter { it.isFavorite }
            .map { it.id }
            .toSet()

        val liveGames = remoteGames
            .mapNotNull { fs ->
                val canonical = com.example.firebase.GameImageCodec.canonicalGameId(fs.id.trim())
                if (canonical.isBlank() || !fs.visible) return@mapNotNull null
                LobbyGame(
                    id = canonical,
                    title = fs.title.trim().ifBlank { "Game" },
                    category = mapCategory(fs.category),
                    maxMultiplier = fs.maxMultiplier.trim().ifBlank { "100x" },
                    subtitle = fs.notice.trim().ifBlank { "Live game managed by Admin" },
                    imageRes = com.example.firebase.GameImageCodec.defaultDrawableForGame(canonical, fs.title),
                    imageUrl = fs.imageUrl.trim(),
                    isHot = true,
                    isFavorite = canonical in currentFavorites,
                    isDownloaded = true,
                    launchesLuckyWheel = (canonical == "spin_game"),
                )
            }
            .sortedBy { it.title.lowercase() }

        _uiState.update { state ->
            state.copy(
                games = liveGames,
                gamesLoading = false,
                gamesError = "",
            )
        }
    }

    private fun mapCategory(rawCategory: String): LobbyCategory = when (rawCategory.trim().lowercase()) {
        "slots", "777 slots" -> LobbyCategory.SLOTS
        "fish", "fish hunt", "lotus" -> LobbyCategory.FISH
        "crash", "rocket", "sky" -> LobbyCategory.ROCKET
        "favorites" -> LobbyCategory.FAVORITES
        else -> LobbyCategory.CASINO
    }

    fun emitMessage(text: String) {
        viewModelScope.launch { _messages.emit(text) }
    }
}
