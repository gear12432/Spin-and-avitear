package com.example.ui.lobby

import androidx.annotation.DrawableRes
import com.example.R

enum class LobbyCategory(val label: String) {
    FAVORITES("Favorites"),
    SLOTS("777 Slots"),
    FISH("Fish Hunt"),
    ROCKET("Crash"),
    CASINO("Cards"),
}

enum class BottomNavTab(val label: String) {
    BANK("Bank"),
    GAME("Game"),
    LUCKY_WHEEL("Lucky Wheel"),
    REFER("Refer & Earn"),
    EVENTS("Events"),
}

sealed interface AppDestination {
    data object Lobby : AppDestination
    data object Profile : AppDestination
    data object VipInfo : AppDestination
    data object AddCoins : AppDestination
    data object Notifications : AppDestination
    data object Settings : AppDestination
    data class Category(val category: LobbyCategory) : AppDestination
    data object JackpotDetail : AppDestination
    data object JalsaEvent : AppDestination
    data class GameDetail(val gameId: String) : AppDestination
    data object Bank : AppDestination
    data object LuckyWheel : AppDestination
    data object ReferEarn : AppDestination
    data object Events : AppDestination
}

data class LobbyGame(
    val id: String,
    val title: String,
    val category: LobbyCategory,
    val maxMultiplier: String,
    val subtitle: String,
    @DrawableRes val imageRes: Int,
    val isHot: Boolean = false,
    val isFavorite: Boolean = false,
    val isDownloaded: Boolean = false,
    val downloadProgress: Float = 0f,
    val isDownloading: Boolean = false,
    val launchesLuckyWheel: Boolean = false,
)

data class LobbyNotification(
    val id: String,
    val title: String,
    val message: String,
    val timeAgo: String,
    val isUnread: Boolean = true,
)

data class LobbyEvent(
    val id: String,
    val title: String,
    val subtitle: String,
    val rewardLabel: String,
    val isJoined: Boolean = false,
    val targetDestination: AppDestination,
)

data class LobbyUiState(
    val displayName: String = "Player 567",
    val playerId: String = "ID: 56784210",
    val vipLevel: Int = 5,
    val vipProgress: Float = 0.68f,
    val vipDailyClaimed: Boolean = false,
    val profileBadgeCount: Int = 1,
    val selectedCategory: LobbyCategory = LobbyCategory.ROCKET,
    val jackpotPoolAmount: Long = 1_121_609L,
    val countdownSecondsLeft: Long = (4 * 3600L) + (38 * 60L) + 10L,
    val myLottoTickets: Int = 0,
    val maxLottoTickets: Int = 100,
    val jalsaJoined: Boolean = false,
    val referralCode: String = "SPIN567VIP",
    val referralFriendsCount: Int = 3,
    val referralBonusGoal: Long = 50_000L,
    val games: List<LobbyGame> = defaultLobbyGames(),
    val notifications: List<LobbyNotification> = defaultNotifications(),
    val events: List<LobbyEvent> = defaultEvents(),
    val soundEffectsEnabled: Boolean = true,
) {
    val unreadNotificationCount: Int
        get() = notifications.count { it.isUnread }

    val formattedCountdown: String
        get() {
            val total = countdownSecondsLeft.coerceAtLeast(0L)
            val h = total / 3600L
            val m = (total % 3600L) / 60L
            val s = total % 60L
            return String.format("%02d:%02d:%02d", h, m, s)
        }
}

private fun defaultLobbyGames(): List<LobbyGame> = listOf(
    // Row 1 — Requested Featured Trio
    LobbyGame(
        id = "spin_game",
        title = "Spin Game",
        category = LobbyCategory.CASINO,
        maxMultiplier = "9x",
        subtitle = "Interactive 1× to 9× Spin & Win wheel game",
        imageRes = R.drawable.img_game_spin,
        isHot = true,
        isFavorite = true,
        isDownloaded = true,
        launchesLuckyWheel = true,
    ),
    LobbyGame(
        id = "lottery_game",
        title = "Lottery",
        category = LobbyCategory.SLOTS,
        maxMultiplier = "1000x",
        subtitle = "Golden jackpot lotto globe draw preview",
        imageRes = R.drawable.img_game_lottery,
        isHot = true,
        isFavorite = false,
        isDownloaded = true,
    ),
    LobbyGame(
        id = "teen_patti",
        title = "Teen Patti",
        category = LobbyCategory.CASINO,
        maxMultiplier = "50x",
        subtitle = "Royal Indian three-card table classic",
        imageRes = R.drawable.img_game_teen_patti,
        isHot = true,
        isFavorite = false,
        isDownloaded = true,
    ),
    // Row 2 — Requested Trio Continued
    LobbyGame(
        id = "slots_777",
        title = "777 Game",
        category = LobbyCategory.SLOTS,
        maxMultiplier = "777x",
        subtitle = "Classic triple-seven blazing golden reels",
        imageRes = R.drawable.img_game_777,
        isHot = true,
        isFavorite = false,
        isDownloaded = true,
    ),
    LobbyGame(
        id = "lotus_game",
        title = "Lotus Game",
        category = LobbyCategory.FISH,
        maxMultiplier = "500x",
        subtitle = "Royal golden lotus pond fortune challenge",
        imageRes = R.drawable.img_game_lotus,
        isHot = false,
        isFavorite = false,
        isDownloaded = true,
    ),
    LobbyGame(
        id = "aviator",
        title = "Aviator",
        category = LobbyCategory.ROCKET,
        maxMultiplier = "1000x",
        subtitle = "High-flying crash preview with soaring multipliers",
        imageRes = R.drawable.img_aviator_banner,
        isHot = true,
        isFavorite = true,
        isDownloaded = true,
    ),
    // Row 3 — Bonus Lobby Cards
    LobbyGame(
        id = "jono_jammer",
        title = "Jono Jammer",
        category = LobbyCategory.SLOTS,
        maxMultiplier = "500x",
        subtitle = "Rhythm-packed jungle DJ reel adventure",
        imageRes = R.drawable.img_jono_jammer,
        isHot = false,
        isFavorite = false,
        isDownloaded = false,
    ),
    LobbyGame(
        id = "cappadocia",
        title = "Cappadocia",
        category = LobbyCategory.FISH,
        maxMultiplier = "250x",
        subtitle = "Soaring hot-air balloon sky challenge",
        imageRes = R.drawable.img_cappadocia_balloons,
        isHot = false,
        isFavorite = false,
        isDownloaded = false,
    ),
    LobbyGame(
        id = "jackpot_lotto",
        title = "Jackpot",
        category = LobbyCategory.SLOTS,
        maxMultiplier = "1000x",
        subtitle = "Classic red & gold lotto prize machine preview",
        imageRes = R.drawable.img_jackpot_machine,
        isHot = false,
        isFavorite = false,
        isDownloaded = true,
    ),
)

private fun defaultNotifications(): List<LobbyNotification> = listOf(
    LobbyNotification(
        id = "n1",
        title = "Jalsa Festival Live",
        message = "Join the virtual Jalsa celebration before the countdown ends for bonus demo coins.",
        timeAgo = "5m ago",
        isUnread = true,
    ),
    LobbyNotification(
        id = "n2",
        title = "VIP 5 Daily Bonus Ready",
        message = "Open VIP Info to claim your daily virtual coin reward.",
        timeAgo = "1h ago",
        isUnread = true,
    ),
    LobbyNotification(
        id = "n3",
        title = "Welcome to Spin 567",
        message = "Try Lucky Wheel from the bottom menu to spin 1× to 9× multipliers with virtual currency.",
        timeAgo = "Today",
        isUnread = false,
    ),
)

private fun defaultEvents(): List<LobbyEvent> = listOf(
    LobbyEvent(
        id = "jalsa",
        title = "Jalsa Festival",
        subtitle = "Time-limited festival lobby celebration",
        rewardLabel = "Bonus Pack",
        targetDestination = AppDestination.JalsaEvent,
    ),
    LobbyEvent(
        id = "jackpot",
        title = "Jackpot Lotto",
        subtitle = "Demo lotto draw with provably fair RNG note",
        rewardLabel = "Demo Pool",
        targetDestination = AppDestination.JackpotDetail,
    ),
    LobbyEvent(
        id = "wheel",
        title = "Lucky Wheel 1×–9×",
        subtitle = "Spin the jewel wheel with dual virtual wallets",
        rewardLabel = "Play Now",
        targetDestination = AppDestination.LuckyWheel,
    ),
    LobbyEvent(
        id = "vip",
        title = "VIP 5 Rewards",
        subtitle = "Claim daily virtual bonus coins",
        rewardLabel = "Daily Gift",
        targetDestination = AppDestination.VipInfo,
    ),
)
