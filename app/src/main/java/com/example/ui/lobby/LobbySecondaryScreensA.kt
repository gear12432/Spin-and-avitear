package com.example.ui.lobby

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.util.CurrencyFormatter
import com.example.ui.viewmodel.MAX_ADD_MONEY_AMOUNT
import com.example.ui.viewmodel.PRESET_ADD_MONEY_AMOUNTS
import com.example.ui.viewmodel.SpinWinUiState

@Composable
fun LobbySubScreenScaffold(
    title: String,
    onBack: () -> Unit,
    trailingAction: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 14.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("subscreen_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = GoldBright,
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = GoldBright,
                )
            }
            trailingAction?.invoke()
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
    }
}

@Composable
fun ProfileScreen(
    lobbyState: LobbyUiState,
    spinState: SpinWinUiState,
    onBack: () -> Unit,
    onOpenVip: () -> Unit,
    onOpenBank: () -> Unit,
) {
    LobbySubScreenScaffold(title = "Profile", onBack = onBack) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = SurfaceCard.copy(alpha = 0.94f),
            border = BorderStroke(1.8.dp, GoldPrimary),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                ProfileFlowerAvatar3D(modifier = Modifier.size(68.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(lobbyState.displayName, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Text(lobbyState.playerId, style = MaterialTheme.typography.labelMedium, color = CyanGlow)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF4A2C00),
                        border = BorderStroke(1.dp, GoldBright),
                        modifier = Modifier.clickable(onClick = onOpenVip),
                    ) {
                        Text(
                            text = "VIP ${lobbyState.vipLevel} • View Perks",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = GoldBright,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            StatTile("Total Balance", CurrencyFormatter.formatRupees(spinState.totalAvailableBalance), GoldBright, Modifier.weight(1f))
            StatTile("Total Spins", spinState.totalSpins.toString(), CyanGlow, Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            StatTile("Highest Win", CurrencyFormatter.formatRupees(spinState.highestWin), EmeraldAccent, Modifier.weight(1f))
            StatTile("Favorites", lobbyState.games.count { it.isFavorite }.toString(), Color(0xFFFF75A0), Modifier.weight(1f))
        }

        Button(
            onClick = onOpenBank,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color(0xFF231500)),
        ) {
            Text("Manage Virtual Wallets", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCard.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Black,
                    fontFeatureSettings = "tnum",
                ),
                color = accent,
            )
        }
    }
}

@Composable
fun VipInfoScreen(
    lobbyState: LobbyUiState,
    onClaimDailyBonus: () -> Unit,
    onBack: () -> Unit,
) {
    LobbySubScreenScaffold(title = "VIP ${lobbyState.vipLevel} Club", onBack = onBack) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = SurfaceCard.copy(alpha = 0.95f),
            border = BorderStroke(2.dp, GoldPrimary),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = GoldBright, modifier = Modifier.size(34.dp))
                    Column {
                        Text("Level VIP ${lobbyState.vipLevel}", style = MaterialTheme.typography.headlineMedium, color = GoldBright)
                        Text("Progress to VIP ${lobbyState.vipLevel + 1}: ${(lobbyState.vipProgress * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    }
                }
                LinearProgressIndicator(
                    progress = { lobbyState.vipProgress },
                    color = GoldPrimary,
                    trackColor = SurfaceCardElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp)),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onClaimDailyBonus,
                    enabled = !lobbyState.vipDailyClaimed,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("vip_claim_bonus_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent, contentColor = Color(0xFF032314)),
                ) {
                    Icon(
                        imageVector = if (lobbyState.vipDailyClaimed) Icons.Rounded.CheckCircle else Icons.Rounded.Star,
                        contentDescription = null,
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = if (lobbyState.vipDailyClaimed) "Daily Bonus Claimed" else "Claim +₹500 Virtual Bonus",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }

        listOf(
            "Daily Virtual Gift" to "+₹500 demo coins once per session",
            "Faster Event Access" to "Instant entry to Jalsa & Jackpot previews",
            "Lucky Wheel Multiplier" to "Up to 9× multiplier on every spin",
            "Exclusive Badge" to "Golden VIP 5 crest displayed in lobby header",
        ).forEach { (title, desc) ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SurfaceCard.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, SurfaceBorder),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = GoldBright)
                    Text(desc, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddCoinsScreen(
    currentBalance: Long,
    onAddCoins: (Long) -> Unit,
    onBack: () -> Unit,
) {
    var amountText by remember { mutableStateOf("500") }
    val parsed = amountText.toLongOrNull()
    val isValid = parsed != null && parsed in 1L..MAX_ADD_MONEY_AMOUNT

    LobbySubScreenScaffold(title = "Add Coins", onBack = onBack) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = SurfaceCard.copy(alpha = 0.95f),
            border = BorderStroke(1.8.dp, GoldPrimary),
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    GoldCoin3DIcon(modifier = Modifier.size(36.dp))
                    Column {
                        Text("Current Virtual Balance", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        Text(
                            text = CurrencyFormatter.formatRupees(currentBalance),
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black, fontFeatureSettings = "tnum"),
                            color = GoldBright,
                        )
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { raw -> amountText = raw.filter { it.isDigit() }.take(6) },
                    singleLine = true,
                    label = { Text("Enter Virtual Coin Amount") },
                    prefix = { Text("₹ ", color = GoldPrimary, style = MaterialTheme.typography.titleLarge) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = SurfaceBorder,
                        focusedContainerColor = SurfaceCardElevated,
                        unfocusedContainerColor = SurfaceCardElevated,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PRESET_ADD_MONEY_AMOUNTS.forEach { preset ->
                        Surface(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { amountText = preset.toString() },
                            shape = RoundedCornerShape(12.dp),
                            color = if (parsed == preset) GoldPrimary.copy(alpha = 0.25f) else SurfaceCardElevated,
                            border = BorderStroke(1.dp, if (parsed == preset) GoldPrimary else SurfaceBorder),
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    text = "+${CurrencyFormatter.formatRupees(preset)}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (parsed == preset) GoldBright else TextPrimary,
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        parsed?.let {
                            onAddCoins(it)
                            onBack()
                        }
                    },
                    enabled = isValid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("add_coins_confirm_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent, contentColor = Color(0xFF032314)),
                ) {
                    Text(
                        text = if (isValid) "Add ${CurrencyFormatter.formatRupees(parsed)} Virtual Coins" else "Enter valid amount",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                Text(
                    text = "Virtual play currency for entertainment only. No real money transactions.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                )
            }
        }
    }
}

@Composable
fun NotificationsScreen(
    lobbyState: LobbyUiState,
    onMarkAllRead: () -> Unit,
    onItemClick: (String) -> Unit,
    onBack: () -> Unit,
) {
    LobbySubScreenScaffold(
        title = "Notifications",
        onBack = onBack,
        trailingAction = {
            if (lobbyState.unreadNotificationCount > 0) {
                TextButton(onClick = onMarkAllRead) {
                    Icon(Icons.Rounded.DoneAll, contentDescription = null, tint = CyanGlow, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("Read All", color = CyanGlow)
                }
            }
        },
    ) {
        lobbyState.notifications.forEach { item ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onItemClick(item.id) },
                shape = RoundedCornerShape(16.dp),
                color = if (item.isUnread) SurfaceCardElevated.copy(alpha = 0.96f) else SurfaceCard.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, if (item.isUnread) GoldPrimary.copy(alpha = 0.65f) else SurfaceBorder),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (item.isUnread) GoldPrimary.copy(alpha = 0.2f) else SurfaceCard),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = if (item.isUnread) GoldBright else TextMuted,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(item.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(item.timeAgo, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                        Text(item.message, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    hapticsEnabled: Boolean,
    soundEnabled: Boolean,
    onToggleHaptics: () -> Unit,
    onToggleSound: () -> Unit,
    onResetWallets: () -> Unit,
    onLogout: () -> Unit,
    onBack: () -> Unit,
) {
    LobbySubScreenScaffold(title = "Settings", onBack = onBack) {
        SettingToggleCard(
            title = "Vibration Feedback",
            subtitle = "Haptic wheel tick pulses during Lucky Wheel spins",
            checked = hapticsEnabled,
            onCheckedChange = { onToggleHaptics() },
        )
        SettingToggleCard(
            title = "Lobby Visual Effects",
            subtitle = "Animated particles and glowing lobby accents",
            checked = soundEnabled,
            onCheckedChange = { onToggleSound() },
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onResetWallets),
            shape = RoundedCornerShape(16.dp),
            color = SurfaceCard.copy(alpha = 0.94f),
            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.5f)),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = GoldBright)
                Column(modifier = Modifier.weight(1f)) {
                    Text("Reset Virtual Wallets", style = MaterialTheme.typography.titleMedium, color = GoldBright)
                    Text("Restore Current Balance to ₹1,000 and Win Balance to ₹0", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("settings_logout_button")
                .clickable(onClick = onLogout),
            shape = RoundedCornerShape(16.dp),
            color = SurfaceCard.copy(alpha = 0.94f),
            border = BorderStroke(1.dp, Color(0xFFFF6B6B).copy(alpha = 0.55f)),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Logout", tint = Color(0xFFFF6B6B))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Logout Account", style = MaterialTheme.typography.titleMedium, color = Color(0xFFFF6B6B))
                    Text("Sign out and return to Sign Up / Login dialog", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = SurfaceCard.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, SurfaceBorder),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Spin 567 • Game Lobby", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(
                    text = "All balances, jackpot figures, events, and rewards are virtual demo data for entertainment only.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                )
            }
        }
    }
}

@Composable
private fun SettingToggleCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCard.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, SurfaceBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color(0xFF032314),
                    checkedTrackColor = EmeraldAccent,
                    uncheckedTrackColor = SurfaceCardElevated,
                ),
            )
        }
    }
}
