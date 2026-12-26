package com.example.admin.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.admin.data.AdminGameEntity
import com.example.ui.theme.CoralError
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MidnightBgBottom
import com.example.ui.theme.SapphireAccent
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AdminGamesListScreen(
    games: List<AdminGameEntity>,
    onToggleVisibility: (AdminGameEntity) -> Unit,
    onOpenGame: (AdminGameEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(games, query) {
        if (query.isBlank()) games
        else games.filter {
            it.title.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true)
        }
    }
    val visibleCount = games.count { it.isVisible }

    Column(
        modifier = modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Summary pill
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = SurfaceCard,
            border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.5f)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Visibility,
                        contentDescription = "Visible games",
                        tint = EmeraldAccent,
                    )
                    Column {
                        Text(
                            text = "Game Visibility Control",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                        )
                        Text(
                            text = "Use switch to Show or Hide any game instantly",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = EmeraldDeep.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.6f)),
                ) {
                    Text(
                        text = "$visibleCount / ${games.size}",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = EmeraldAccent,
                    )
                }
            }
        }

        // Search bar
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search game name or category", color = TextMuted) },
            leadingIcon = {
                Icon(Icons.Rounded.Search, contentDescription = "Search games", tint = CyanGlow)
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = adminTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("games_search_input"),
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f),
        ) {
            items(filtered, key = { it.id }) { game ->
                AdminGameRowCard(
                    game = game,
                    onToggle = { onToggleVisibility(game) },
                    onClick = { onOpenGame(game) },
                )
            }
            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun AdminGameRowCard(
    game: AdminGameEntity,
    onToggle: () -> Unit,
    onClick: () -> Unit,
) {
    val accent = if (game.isVisible) EmeraldAccent else CoralError
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("game_card_${game.id}")
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCardElevated,
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.SportsEsports,
                    contentDescription = game.title,
                    tint = accent,
                    modifier = Modifier.size(22.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = game.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GameTagChip(text = game.category, accent = SapphireAccent)
                    GameTagChip(text = "Max ${game.maxMultiplier}", accent = GoldBright)
                    GameTagChip(
                        text = if (game.isVisible) "SHOW" else "HIDE",
                        accent = accent,
                    )
                }
            }

            Switch(
                checked = game.isVisible,
                onCheckedChange = { onToggle() },
                colors = adminSwitchColors(),
                modifier = Modifier.testTag("game_switch_${game.id}"),
            )

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                contentDescription = "Open ${game.title}",
                tint = TextMuted,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
fun AdminSingleGameScreen(
    game: AdminGameEntity?,
    fallbackTitle: String,
    onToggleVisibility: (AdminGameEntity) -> Unit,
    onSaveGame: (AdminGameEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (game == null) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "$fallbackTitle record not found.",
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
            )
        }
        return
    }

    var minBetText by remember(game.id) { mutableStateOf(game.minBet.toString()) }
    var maxBetText by remember(game.id) { mutableStateOf(game.maxBet.toString()) }
    var multiplierText by remember(game.id) { mutableStateOf(game.maxMultiplier) }
    var noticeText by remember(game.id) { mutableStateOf(game.notice) }
    var isVisible by remember(game.id) { mutableStateOf(game.isVisible) }

    LaunchedEffect(game.isVisible) {
        isVisible = game.isVisible
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Visibility Switch Card
        val statusColor = if (isVisible) EmeraldAccent else CoralError
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = SurfaceCard,
            border = BorderStroke(1.3.dp, statusColor.copy(alpha = 0.55f)),
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(statusColor.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                            contentDescription = if (isVisible) "Game visible" else "Game hidden",
                            tint = statusColor,
                        )
                    }
                    Column {
                        Text(
                            text = game.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                        )
                        Text(
                            text = if (isVisible) "Status: SHOWN in Lobby" else "Status: HIDDEN from Lobby",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = statusColor,
                        )
                    }
                }
                Switch(
                    checked = isVisible,
                    onCheckedChange = {
                        isVisible = it
                        onToggleVisibility(game)
                    },
                    colors = adminSwitchColors(),
                    modifier = Modifier.testTag("single_game_switch_${game.id}"),
                )
            }
        }

        // Editable Rules Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = SurfaceCardElevated,
            border = BorderStroke(1.dp, SurfaceBorder),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Game Rules & Limits",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = GoldBright,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = minBetText,
                        onValueChange = { input -> minBetText = input.filter { it.isDigit() } },
                        label = { Text("Min Bet (₹)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = adminTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("game_min_bet_input"),
                    )
                    OutlinedTextField(
                        value = maxBetText,
                        onValueChange = { input -> maxBetText = input.filter { it.isDigit() } },
                        label = { Text("Max Bet (₹)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = adminTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("game_max_bet_input"),
                    )
                }

                OutlinedTextField(
                    value = multiplierText,
                    onValueChange = { multiplierText = it },
                    label = { Text("Max Multiplier (e.g. 9x, 1000x)") },
                    singleLine = true,
                    colors = adminTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("game_multiplier_input"),
                )

                OutlinedTextField(
                    value = noticeText,
                    onValueChange = { noticeText = it },
                    label = { Text("Status / Maintenance Notice") },
                    minLines = 2,
                    maxLines = 4,
                    colors = adminTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("game_notice_input"),
                )

                Button(
                    onClick = {
                        val minBet = minBetText.toLongOrNull()?.coerceAtLeast(1L) ?: game.minBet
                        val maxBet = maxBetText.toLongOrNull()?.coerceAtLeast(minBet) ?: game.maxBet
                        onSaveGame(
                            game.copy(
                                isVisible = isVisible,
                                minBet = minBet,
                                maxBet = maxBet,
                                maxMultiplier = multiplierText.trim().ifBlank { game.maxMultiplier },
                                notice = noticeText.trim().ifBlank { "Live & running smoothly" },
                            ),
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldPrimary,
                        contentColor = MidnightBgBottom,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("game_save_button"),
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = "Save ${game.title}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                    )
                }
            }
        }

        // Info note
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = SurfaceCard,
            border = BorderStroke(1.dp, CyanGlow.copy(alpha = 0.35f)),
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = CyanGlow, modifier = Modifier.size(18.dp))
                Text(
                    text = "Changes update Dashboard Live Games count instantly in local Room storage.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                )
            }
        }
    }
}

@Composable
internal fun GameTagChip(
    text: String,
    accent: androidx.compose.ui.graphics.Color,
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = accent.copy(alpha = 0.14f),
        border = BorderStroke(0.8.dp, accent.copy(alpha = 0.45f)),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = accent,
            maxLines = 1,
        )
    }
}

@Composable
internal fun adminTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = GoldPrimary,
    unfocusedBorderColor = SurfaceBorder,
    focusedLabelColor = GoldBright,
    unfocusedLabelColor = TextSecondary,
    cursorColor = GoldBright,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedContainerColor = SurfaceCard,
    unfocusedContainerColor = SurfaceCard,
)

@Composable
internal fun adminSwitchColors() = SwitchDefaults.colors(
    checkedThumbColor = MidnightBgBottom,
    checkedTrackColor = EmeraldAccent,
    uncheckedThumbColor = TextPrimary,
    uncheckedTrackColor = CoralError.copy(alpha = 0.45f),
    uncheckedBorderColor = CoralError.copy(alpha = 0.7f),
)
