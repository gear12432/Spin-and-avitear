package com.example.ui.lobby

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.DualWalletRow
import com.example.ui.components.HistoryRowItem
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleDeep
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.util.CurrencyFormatter
import com.example.ui.viewmodel.SpinWinUiState

@Composable
fun CategoryGamesScreen(
    category: LobbyCategory,
    games: List<LobbyGame>,
    onGameClick: (LobbyGame) -> Unit,
    onFavoriteToggle: (String) -> Unit,
    onDownloadClick: (String) -> Unit,
    onBack: () -> Unit,
) {
    val filtered = rememberFilteredGames(category, games)
    LobbySubScreenScaffold(title = category.label, onBack = onBack) {
        if (filtered.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = SurfaceCard.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, SurfaceBorder),
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Heart3DIcon(modifier = Modifier.size(44.dp))
                    Text("No favorites yet", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text("Tap the heart icon on any game card to save it here.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary, textAlign = TextAlign.Center)
                }
            }
        } else {
            filtered.forEach { game ->
                val preview = if (LocalInspectionMode.current) painterResource(game.imageRes) else null
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onGameClick(game) },
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceCard.copy(alpha = 0.95f),
                    border = BorderStroke(1.5.dp, GoldPrimary.copy(alpha = 0.8f)),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AsyncImage(
                            model = game.imageRes,
                            contentDescription = game.title,
                            placeholder = preview,
                            error = preview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(82.dp)
                                .clip(RoundedCornerShape(12.dp)),
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(game.title, style = MaterialTheme.typography.titleLarge, color = GoldBright)
                            Text(game.subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Text("Up to ${game.maxMultiplier}", style = MaterialTheme.typography.labelMedium, color = EmeraldAccent)
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = if (game.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (game.isFavorite) Color(0xFFFF4D6D) else TextMuted,
                                modifier = Modifier
                                    .size(26.dp)
                                    .clickable { onFavoriteToggle(game.id) },
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = EmeraldAccent,
                                modifier = Modifier.clickable {
                                    if (game.isDownloaded) onGameClick(game) else onDownloadClick(game.id)
                                },
                            ) {
                                Icon(
                                    imageVector = if (game.isDownloaded) Icons.Rounded.PlayArrow else Icons.Rounded.Download,
                                    contentDescription = "Open or download",
                                    tint = Color(0xFF032314),
                                    modifier = Modifier.padding(6.dp).size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun rememberFilteredGames(category: LobbyCategory, games: List<LobbyGame>): List<LobbyGame> =
    when (category) {
        LobbyCategory.FAVORITES -> games.filter { it.isFavorite }
        else -> games.filter { it.category == category }.ifEmpty { games }
    }

@Composable
fun JackpotDetailScreen(
    lobbyState: LobbyUiState,
    onBuyTicket: () -> Unit,
    onBack: () -> Unit,
) {
    val preview = if (LocalInspectionMode.current) painterResource(R.drawable.img_jackpot_machine) else null
    LobbySubScreenScaffold(title = "Jackpot Lotto", onBack = onBack) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = SurfaceCard.copy(alpha = 0.95f),
            border = BorderStroke(2.dp, GoldPrimary),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AsyncImage(
                    model = R.drawable.img_jackpot_machine,
                    contentDescription = "Jackpot Lotto Machine",
                    placeholder = preview,
                    error = preview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(164.dp)
                        .clip(RoundedCornerShape(18.dp)),
                )
                Text("Demo Jackpot Pool", style = MaterialTheme.typography.labelLarge, color = EmeraldAccent)
                Text(
                    text = CurrencyFormatter.formatRupees(lobbyState.jackpotPoolAmount),
                    style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Black, fontFeatureSettings = "tnum"),
                    color = GoldBright,
                )
                Text("Next Draw In: ${lobbyState.formattedCountdown}", style = MaterialTheme.typography.titleMedium, color = CyanGlow)
                Text("My Lotto Tickets: ${lobbyState.myLottoTickets}/${lobbyState.maxLottoTickets}", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(16.dp))
                    Text("Random & Provably Fair (Simulated Demo)", style = MaterialTheme.typography.labelSmall, color = EmeraldAccent)
                }
                Button(
                    onClick = onBuyTicket,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color(0xFF231500)),
                ) {
                    Icon(Icons.Rounded.ConfirmationNumber, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Get Free Demo Ticket", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun JalsaEventScreen(
    lobbyState: LobbyUiState,
    onJoinJalsa: () -> Unit,
    onOpenLuckyWheel: () -> Unit,
    onBack: () -> Unit,
) {
    LobbySubScreenScaffold(title = "Jalsa Festival", onBack = onBack) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = Color.Transparent,
            border = BorderStroke(2.dp, GoldBright),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(RoyalPurple, RoyalPurpleDeep)))
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                GiftBox3DIcon(modifier = Modifier.size(68.dp))
                Text("JALSA CELEBRATION", style = MaterialTheme.typography.headlineMedium, color = GoldBright)
                Text("Time Left: ${lobbyState.formattedCountdown}", style = MaterialTheme.typography.titleMedium, color = CyanGlow)
                Text(
                    text = "Join the virtual Jalsa event to unlock festive badges and play Lucky Wheel 1×–9× with your demo wallet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                )
                Button(
                    onClick = onJoinJalsa,
                    enabled = !lobbyState.jalsaJoined,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color(0xFF231500)),
                ) {
                    Text(if (lobbyState.jalsaJoined) "Already Joined Jalsa" else "Join Jalsa Now", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onOpenLuckyWheel,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, GoldBright),
                ) {
                    Text("Open Lucky Wheel", color = GoldBright)
                }
            }
        }
    }
}

@Composable
fun GameDetailScreen(
    game: LobbyGame,
    onFavoriteToggle: (String) -> Unit,
    onDownloadClick: (String) -> Unit,
    onOpenLuckyWheel: () -> Unit,
    onOpenLottery: () -> Unit = onOpenLuckyWheel,
    onBack: () -> Unit,
) {
    val preview = if (LocalInspectionMode.current) painterResource(game.imageRes) else null
    LobbySubScreenScaffold(title = game.title, onBack = onBack) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = SurfaceCard.copy(alpha = 0.95f),
            border = BorderStroke(2.dp, GoldPrimary),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                val fallbackPainter = painterResource(game.imageRes)
                val imageModel = remember(game.imageUrl, game.imageRes) {
                    com.example.firebase.GameImageCodec.resolveModel(game.imageUrl, game.imageRes)
                }
                AsyncImage(
                    model = imageModel,
                    contentDescription = game.title,
                    placeholder = fallbackPainter,
                    error = fallbackPainter,
                    fallback = fallbackPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10f)
                        .clip(RoundedCornerShape(16.dp)),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(game.title, style = MaterialTheme.typography.headlineMedium, color = GoldBright)
                        Text("Max Multiplier: ${game.maxMultiplier}", style = MaterialTheme.typography.labelLarge, color = EmeraldAccent)
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceCardElevated,
                        border = BorderStroke(1.dp, SurfaceBorder),
                        modifier = Modifier.clickable { onFavoriteToggle(game.id) },
                    ) {
                        Icon(
                            imageVector = if (game.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (game.isFavorite) Color(0xFFFF4D6D) else TextPrimary,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
                Text(game.subtitle, style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
                if (game.isDownloading) {
                    LinearProgressIndicator(
                        progress = { game.downloadProgress },
                        color = EmeraldAccent,
                        trackColor = SurfaceCardElevated,
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                    )
                }
                val isLottery = com.example.firebase.GameImageCodec.isLotteryGame(game.id, game.title, game.rawCategory)
                Button(
                    onClick = {
                        when {
                            isLottery -> onOpenLottery()
                            game.launchesLuckyWheel -> onOpenLuckyWheel()
                            game.isDownloaded -> onOpenLuckyWheel()
                            else -> onDownloadClick(game.id)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent, contentColor = Color(0xFF032314)),
                ) {
                    Icon(
                        imageVector = if (game.isDownloaded || game.launchesLuckyWheel || isLottery) Icons.Rounded.PlayArrow else Icons.Rounded.Download,
                        contentDescription = null,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            isLottery -> "Play Lottery"
                            game.launchesLuckyWheel -> "Play Lucky Wheel"
                            game.isDownloading -> "Preparing… ${(game.downloadProgress * 100).toInt()}%"
                            game.isDownloaded -> "Try Live Lucky Wheel"
                            else -> "Download Preview Pack"
                        },
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
fun BankScreen(
    spinState: SpinWinUiState,
    onAddMoneyClick: () -> Unit,
    onTransferWinClick: () -> Unit,
    onBack: () -> Unit,
) {
    LobbySubScreenScaffold(title = "Bank & Wallets", onBack = onBack) {
        DualWalletRow(
            currentBalance = spinState.currentBalance,
            winBalance = spinState.winBalance,
            isSpinning = spinState.isSpinning,
            onAddMoneyClick = onAddMoneyClick,
            onTransferWinClick = onTransferWinClick,
        )
        Text("Recent Transactions", style = MaterialTheme.typography.titleLarge, color = GoldBright)
        if (spinState.history.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SurfaceCard.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, SurfaceBorder),
            ) {
                Text(
                    text = "No transactions yet. Play Lucky Wheel or add virtual coins to see history here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    modifier = Modifier.padding(20.dp),
                )
            }
        } else {
            spinState.history.take(20).forEach { record ->
                HistoryRowItem(record = record)
            }
        }
    }
}

@Composable
fun ReferEarnScreen(
    lobbyState: LobbyUiState,
    onCopyMessage: (String) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    LobbySubScreenScaffold(title = "Refer & Earn", onBack = onBack) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = SurfaceCard.copy(alpha = 0.95f),
            border = BorderStroke(2.dp, GoldPrimary),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Referral3DIcon(modifier = Modifier.size(64.dp))
                Text("Earn up to ${CurrencyFormatter.formatRupees(lobbyState.referralBonusGoal)} Demo Coins", style = MaterialTheme.typography.titleLarge, color = GoldBright, textAlign = TextAlign.Center)
                Text("Invited Friends: ${lobbyState.referralFriendsCount} • Share your invite code below", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceCardElevated,
                    border = BorderStroke(1.5.dp, CyanGlow),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(lobbyState.referralCode, style = MaterialTheme.typography.headlineMedium, color = GoldBright)
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy Code",
                            tint = CyanGlow,
                            modifier = Modifier.clickable {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("Referral Code", lobbyState.referralCode))
                                onCopyMessage("Referral code copied!")
                            },
                        )
                    }
                }
                Button(
                    onClick = {
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, "Join me on Spin 567 using code ${lobbyState.referralCode}!")
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share Spin 567"))
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color(0xFF231500)),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Share Invite Link", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun EventsScreen(
    lobbyState: LobbyUiState,
    onEventClick: (LobbyEvent) -> Unit,
    onBack: () -> Unit,
) {
    LobbySubScreenScaffold(title = "Events", onBack = onBack) {
        lobbyState.events.forEach { event ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onEventClick(event) },
                shape = RoundedCornerShape(18.dp),
                color = SurfaceCard.copy(alpha = 0.94f),
                border = BorderStroke(1.5.dp, GoldPrimary.copy(alpha = 0.7f)),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    GiftBox3DIcon(modifier = Modifier.size(44.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(event.title, style = MaterialTheme.typography.titleLarge, color = GoldBright)
                        Text(event.subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (event.isJoined) EmeraldAccent else GoldPrimary,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(0xFF1F1600), modifier = Modifier.size(14.dp))
                            Text(event.rewardLabel, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), color = Color(0xFF1F1600))
                        }
                    }
                }
            }
        }
    }
}
