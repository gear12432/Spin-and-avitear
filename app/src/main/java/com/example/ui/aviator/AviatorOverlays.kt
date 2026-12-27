package com.example.ui.aviator

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firebase.FsGameHistory
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val HistoryPink = Color(0xFFE03BB6)
private val HistoryPurple = Color(0xFFB86BFF)
private val HistoryCyan = Color(0xFF38B6FF)
private val PopupEmeraldTop = Color(0xFF149469)
private val PopupEmeraldMid = Color(0xFF0A6648)
private val PopupEmeraldBottom = Color(0xFF064833)
private val PopupMintBorder = Color(0xFF42F2B3)

internal fun historyPillColor(value: Double): Color = when {
    value >= 10.0 -> HistoryPink
    value >= 2.0 -> HistoryPurple
    else -> HistoryCyan
}

private fun formatHistoryMult(value: Double): String = String.format(Locale.US, "%.2fx", value)

/**
 * Exact drop-down "History of the round" 6-column grid panel matching the reference screenshot.
 */
@Composable
internal fun AviatorRoundHistoryOverlay(
    visible: Boolean,
    multipliers: List<Double>,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
        exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top),
        modifier = modifier,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("aviator_history_dropdown_panel"),
            shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp),
            color = Color(0xFF0A0C0F).copy(alpha = 0.97f),
            border = BorderStroke(1.dp, Color(0xFF232831)),
            shadowElevation = 12.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "History of the round",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    )

                    Surface(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xFF260F12),
                        border = BorderStroke(1.dp, Color(0xFF9F2330)),
                        modifier = Modifier
                            .height(28.dp)
                            .testTag("aviator_history_dropdown_close"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = "Close history",
                                tint = Color(0xFFFF3A49),
                                modifier = Modifier.size(16.dp),
                            )
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowUp,
                                contentDescription = null,
                                tint = Color(0xFFFF3A49),
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }

                // 6-column grid of rounded dark multiplier chips
                val displayItems = multipliers.take(48)
                val rows = displayItems.chunked(6)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 264.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    rows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            rowItems.forEach { value ->
                                val c = historyPillColor(value)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(26.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(Color(0xFF13161B))
                                        .border(0.8.dp, Color(0xFF232731), RoundedCornerShape(999.dp)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = formatHistoryMult(value),
                                        color = c,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                    )
                                }
                            }
                            repeat(6 - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Exact emerald glossy top-right dropdown menu matching the reference screenshot:
 * Exit button, Rules / Music / Sounds tiles, and 24h Support / Messages inbox tiles.
 */
@Composable
internal fun AviatorEmeraldMenuPopup(
    musicEnabled: Boolean,
    soundEnabled: Boolean,
    unreadInboxCount: Int,
    onExitClick: () -> Unit,
    onRulesClick: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleSound: () -> Unit,
    onSupportClick: () -> Unit,
    onInboxClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .width(226.dp)
            .testTag("aviator_menu_popup"),
        shape = RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp),
        color = Color.Transparent,
        border = BorderStroke(1.3.dp, PopupMintBorder),
        shadowElevation = 18.dp,
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF10855E), PopupEmeraldMid, PopupEmeraldBottom),
                    ),
                )
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Row 1: Full-width Exit button
            Surface(
                onClick = onExitClick,
                shape = RoundedCornerShape(12.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, Color(0xFF56F6BD).copy(alpha = 0.72f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF20AC7C), Color(0xFF0A6A4B)),
                        ),
                    )
                    .testTag("aviator_menu_exit"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ExitToApp,
                        contentDescription = "Exit Aviator",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Exit",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                    )
                }
            }

            // Row 2: Rules | Music | Sounds
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                MenuTileButton(
                    label = "Rules",
                    icon = Icons.AutoMirrored.Rounded.HelpOutline,
                    iconTint = Color(0xFFFFE53B),
                    active = true,
                    testTag = "aviator_menu_rules",
                    modifier = Modifier.weight(1f),
                    onClick = onRulesClick,
                )
                MenuTileButton(
                    label = "Music",
                    icon = if (musicEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                    iconTint = if (musicEnabled) Color.White else Color(0xFFB5C7C0),
                    active = musicEnabled,
                    testTag = "aviator_menu_music",
                    modifier = Modifier.weight(1f),
                    onClick = onToggleMusic,
                )
                MenuTileButton(
                    label = "Sounds",
                    icon = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                    iconTint = if (soundEnabled) Color.White else Color(0xFFB5C7C0),
                    active = soundEnabled,
                    testTag = "aviator_menu_sounds",
                    modifier = Modifier.weight(1f),
                    onClick = onToggleSound,
                )
            }

            // Row 3: 24h Support | Inbox / Messages
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Surface(
                    onClick = onSupportClick,
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, Color(0xFF4BE6AE).copy(alpha = 0.65f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFF19956C), Color(0xFF0A6044)),
                            ),
                        )
                        .testTag("aviator_menu_support"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SupportAgent,
                            contentDescription = "24h Support",
                            tint = Color(0xFFFFCF33),
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "24h",
                            color = Color(0xFFFFD84D),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp),
                ) {
                    Surface(
                        onClick = onInboxClick,
                        shape = RoundedCornerShape(12.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, Color(0xFF4BE6AE).copy(alpha = 0.65f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0xFF19956C), Color(0xFF0A6044)),
                                ),
                            )
                            .testTag("aviator_menu_inbox"),
                    ) {
                        Column(
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Mail,
                                contentDescription = "Inbox Messages",
                                tint = Color(0xFFFFF2DF),
                                modifier = Modifier.size(24.dp),
                            )
                            Text(
                                text = "Inbox",
                                color = Color.White,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    if (unreadInboxCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 2.dp, end = 2.dp)
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEF233C))
                                .border(1.2.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = unreadInboxCount.coerceAtMost(99).toString(),
                                color = Color.White,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Black,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuTileButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    active: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = Color.Transparent,
        border = BorderStroke(
            1.dp,
            if (active) Color(0xFF4BE6AE).copy(alpha = 0.65f) else Color.White.copy(alpha = 0.25f),
        ),
        modifier = modifier
            .height(62.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.verticalGradient(
                    colors = if (active) {
                        listOf(Color(0xFF19956C), Color(0xFF0A6044))
                    } else {
                        listOf(Color(0xFF285546), Color(0xFF133329))
                    },
                ),
            )
            .testTag(testTag),
    ) {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(26.dp),
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = label,
                color = if (active) Color.White else Color(0xFFD1DDD8),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
        }
    }
}

@Composable
internal fun AviatorRulesDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF14181C),
        title = {
            Text(
                text = "Aviator Game Rules",
                color = Color.White,
                fontWeight = FontWeight.Black,
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RuleRow("1.", "Enter your bet amount on Panel 1 or Panel 2 (or both) before takeoff.")
                RuleRow("2.", "Watch the red plane fly up as the live multiplier increases from 1.00x.")
                RuleRow("3.", "Tap Cash Out before the plane flies away to win Bet × Multiplier.")
                RuleRow("4.", "Switch to Auto tab to enable Auto Bet or Auto Cash Out at your target multiplier.")
                RuleRow("5.", "If you cancel a queued bet or exit before takeoff, your bet is refunded.")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Got It", color = PopupMintBorder, fontWeight = FontWeight.Bold)
            }
        },
    )
}

@Composable
private fun RuleRow(index: String, text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(index, color = Color(0xFFFFD84D), fontWeight = FontWeight.Black, fontSize = 13.sp)
        Text(text, color = Color(0xFFE2E8F0), fontSize = 13.sp, lineHeight = 18.sp)
    }
}

@Composable
internal fun AviatorSupportDialog(
    onDismiss: () -> Unit,
    onSendMessage: suspend (String) -> Boolean,
    onShowMessage: (String) -> Unit,
) {
    var messageText by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF14181C),
        title = {
            Text(
                text = "24×7 Live Support",
                color = Color(0xFFFFD84D),
                fontWeight = FontWeight.Black,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Need help with Aviator bets or balance? Send a message directly to Admin support.",
                    color = Color(0xFFCBD5E1),
                    fontSize = 13.sp,
                )
                OutlinedTextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    placeholder = { Text("Type your message...", color = Color(0xFF6B7280)) },
                    minLines = 2,
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = PopupMintBorder,
                        unfocusedBorderColor = Color(0xFF334155),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = Color(0xFF94A3B8))
            }
        },
        confirmButton = {
            Button(
                enabled = !sending && messageText.isNotBlank(),
                onClick = {
                    val clean = messageText.trim()
                    sending = true
                    scope.launch {
                        val ok = onSendMessage(clean)
                        sending = false
                        if (ok) {
                            onShowMessage("Support message sent to Admin!")
                            onDismiss()
                        } else {
                            onShowMessage("Could not send message. Check connection.")
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PopupEmeraldTop),
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (sending) "Sending..." else "Send", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
    )
}

/**
 * Exact emerald scrollable Records table overlay matching Screenshot 4:
 * Gold top rim, teal column header (OrderId | Result | GameTime | Option | Amount | Prize),
 * rounded emerald ListView rows, floating gold-rimmed pill switch (Betting Records | Historical Results),
 * and underlined "TAP TO CLOSE" footer.
 */
@Composable
internal fun AviatorRecordsTableOverlay(
    visible: Boolean,
    recentMultipliers: List<Double>,
    myGameHistory: List<FsGameHistory>,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTab by remember { mutableStateOf(0) } // 0 = Betting Records, 1 = Historical Results

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
        exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("aviator_records_overlay"),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFF043026), Color(0xFF03231C), Color(0xFF042D24)),
                            ),
                        ),
                ) {
                    // Thin gold top accent strip matching Screenshot 4
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF8A7231), Color(0xFFF3DB84), Color(0xFF8A7231)),
                                ),
                            ),
                    )

                    // Table column header row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF08654F))
                            .padding(horizontal = 6.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (selectedTab == 0) {
                            RecordsHeaderCell("OrderId", Modifier.weight(1.25f))
                            HeaderDivider()
                            RecordsHeaderCell("Result", Modifier.weight(0.9f))
                            HeaderDivider()
                            RecordsHeaderCell("GameTime", Modifier.weight(1.25f))
                            HeaderDivider()
                            RecordsHeaderCell("Option", Modifier.weight(0.75f))
                            HeaderDivider()
                            RecordsHeaderCell("Amount", Modifier.weight(0.9f))
                            HeaderDivider()
                            RecordsHeaderCell("Prize", Modifier.weight(0.75f))
                        } else {
                            RecordsHeaderCell("RoundId", Modifier.weight(1.4f))
                            HeaderDivider()
                            RecordsHeaderCell("Result", Modifier.weight(1.2f))
                            HeaderDivider()
                            RecordsHeaderCell("Zone", Modifier.weight(1.1f))
                            HeaderDivider()
                            RecordsHeaderCell("Status", Modifier.weight(1.0f))
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Scrollable ListView inside the emerald panel
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 240.dp, max = 460.dp)
                            .padding(horizontal = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        if (selectedTab == 0) {
                            if (myGameHistory.isEmpty()) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 48.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "No betting records yet.\nPlace a bet to view live records here.",
                                            color = Color(0xFFB3DDD1),
                                            fontSize = 13.5.sp,
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                }
                            } else {
                                items(myGameHistory) { row ->
                                    val multValue = row.multiplier
                                        .replace("x", "", ignoreCase = true)
                                        .trim()
                                        .toDoubleOrNull() ?: 1.0
                                    val isWin = row.status.equals("CASHOUT", true) || row.status.equals("WIN", true)
                                    val orderText = formatCompactOrderId(row.id)
                                    val dateTimeText = formatRecordTime(row.createdAt?.toDate())
                                    val amountText = String.format(Locale.US, "%.2f", row.betAmount.toDouble())
                                    val prizeText = if (isWin) row.resultAmount.toString() else "0"

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                Brush.horizontalGradient(
                                                    colors = listOf(Color(0xFF0A493A), Color(0xFF0B5846), Color(0xFF0A493A)),
                                                ),
                                            )
                                            .border(0.9.dp, Color(0xFF1F7F66), RoundedCornerShape(8.dp))
                                            .padding(horizontal = 6.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = orderText,
                                            color = Color(0xFFE6F4F0),
                                            fontSize = 10.sp,
                                            lineHeight = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1.25f),
                                        )
                                        Text(
                                            text = row.multiplier.ifBlank { formatHistoryMult(multValue) },
                                            color = historyPillColor(multValue),
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            modifier = Modifier.weight(0.9f),
                                        )
                                        Text(
                                            text = dateTimeText,
                                            color = Color(0xFFE6F4F0),
                                            fontSize = 9.5.sp,
                                            lineHeight = 12.sp,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            modifier = Modifier.weight(1.25f),
                                        )
                                        Text(
                                            text = "--",
                                            color = Color(0xFFB3DDD1),
                                            fontSize = 12.sp,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.weight(0.75f),
                                        )
                                        Text(
                                            text = amountText,
                                            color = Color(0xFFE6F4F0),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            modifier = Modifier.weight(0.9f),
                                        )
                                        Text(
                                            text = prizeText,
                                            color = if (isWin && row.resultAmount > 0L) Color(0xFF28FF5C) else Color(0xFF2CE65C),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            modifier = Modifier.weight(0.75f),
                                        )
                                    }
                                }
                            }
                        } else {
                            items(recentMultipliers.withIndex().toList()) { (idx, mult) ->
                                val roundNum = recentMultipliers.size - idx
                                val zoneLabel = when {
                                    mult >= 10.0 -> "MEGA"
                                    mult >= 2.0 -> "HIGH"
                                    else -> "LOW"
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(Color(0xFF0A493A), Color(0xFF0B5846), Color(0xFF0A493A)),
                                            ),
                                        )
                                        .border(0.9.dp, Color(0xFF1F7F66), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "R#$roundNum",
                                        color = Color(0xFFE6F4F0),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.weight(1.4f),
                                    )
                                    Text(
                                        text = formatHistoryMult(mult),
                                        color = historyPillColor(mult),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.weight(1.2f),
                                    )
                                    Text(
                                        text = zoneLabel,
                                        color = historyPillColor(mult),
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.weight(1.1f),
                                    )
                                    Text(
                                        text = "FLEW",
                                        color = Color(0xFFB3DDD1),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.weight(1.0f),
                                    )
                                }
                            }
                        }
                        item { Spacer(modifier = Modifier.height(8.dp)) }
                    }

                    // Bottom bright teal border strip matching Screenshot 4
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(Color(0xFF28C39A)),
                    )
                }

                // Centered small diamond pointer on bottom edge
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .size(10.dp)
                        .rotate(45f)
                        .background(Color(0xFF7FFFD4)),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Floating gold-rimmed dual pill switch matching Screenshot 4
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(0xFF0A241E),
                border = BorderStroke(1.3.dp, Color(0xFFD8C276)),
                modifier = Modifier
                    .width(288.dp)
                    .height(38.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(2.dp),
                ) {
                    listOf("Betting Records", "Historical Results").forEachIndexed { idx, label ->
                        val active = selectedTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    if (active) {
                                        Brush.verticalGradient(
                                            colors = listOf(Color(0xFF1CB383), Color(0xFF0C684C)),
                                        )
                                    } else {
                                        Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                                    },
                                )
                                .clickable { selectedTab = idx }
                                .testTag("aviator_records_tab_$idx"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                color = if (active) Color.White else Color(0xFF7AAFA0),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Centered underlined "TAP TO CLOSE"
            Text(
                text = "TAP TO CLOSE",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onDismiss)
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .testTag("aviator_records_tap_close"),
            )
        }
    }
}

@Composable
private fun RecordsHeaderCell(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = Color(0xFF9DF7DE),
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        maxLines = 1,
        modifier = modifier,
    )
}

@Composable
private fun HeaderDivider() {
    Box(
        modifier = Modifier
            .width(0.8.dp)
            .height(16.dp)
            .background(Color(0xFF1F9A7A)),
    )
}

private fun formatCompactOrderId(docId: String): String {
    val clean = docId.uppercase(Locale.US).replace(Regex("[^A-Z0-9]"), "").ifBlank { "5670001" }
    val prefixed = "AS${clean.take(12).padEnd(10, '0')}"
    return if (prefixed.length > 8) {
        "${prefixed.substring(0, 8)}\n${prefixed.substring(8)}"
    } else {
        prefixed
    }
}

private fun formatRecordTime(date: Date?): String {
    if (date == null) return "--/--/----\n--:--:--"
    return try {
        val d = SimpleDateFormat("dd/MM/yyyy\nHH:mm:ss", Locale.US)
        d.format(date)
    } catch (_: Exception) {
        "--/--/----\n--:--:--"
    }
}
