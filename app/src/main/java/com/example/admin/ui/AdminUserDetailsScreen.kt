package com.example.admin.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.admin.data.AdminUserEntity
import com.example.firebase.FsGameHistory
import com.example.firebase.FsSupportChat
import com.example.ui.util.CurrencyFormatter

private enum class UserDetailTab {
    GAME_HISTORY,
    CHAT,
}

/**
 * Full-screen white Admin User Details Screen.
 * Shows avatar/profile picture, username, contact info, live wallet balances,
 * and a single-line action row: Balance (Credit/Debit), Game History, Block/Unblock, Chat.
 */
@Composable
fun AdminUserDetailsScreen(
    user: AdminUserEntity,
    userDocId: String,
    winBalance: Long,
    gameHistory: List<FsGameHistory>,
    chats: List<FsSupportChat>,
    onCreditDebitBalance: (amount: Long, isCredit: Boolean) -> Unit,
    onToggleBlocked: () -> Unit,
    onSendChatReply: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeTab by remember { mutableStateOf(UserDetailTab.GAME_HISTORY) }
    var showBalanceDialog by remember { mutableStateOf(false) }
    var chatDraft by remember { mutableStateOf("") }

    val initials = remember(user.name) {
        user.name
            .trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "U" }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // 1. User Profile Header Card (Profile Picture, Name, Phone/Email, ID, Status, Balances)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = AdminColors.Surface,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (user.isBlocked) AdminColors.DangerBorder else AdminColors.Border,
                ),
                shadowElevation = 2.dp,
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        // Crisp Avatar / Profile Picture
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(
                                    if (user.isBlocked) AdminColors.DangerSoft
                                    else if (user.role == "ADMIN") AdminColors.AmberSoft
                                    else AdminColors.EmeraldSoft,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (user.role == "ADMIN") {
                                Icon(
                                    imageVector = Icons.Rounded.AdminPanelSettings,
                                    contentDescription = "Admin avatar",
                                    tint = AdminColors.Amber,
                                    modifier = Modifier.size(34.dp),
                                )
                            } else {
                                Text(
                                    text = initials,
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                                    color = if (user.isBlocked) AdminColors.Danger else AdminColors.Emerald,
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = user.name,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                                color = AdminColors.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = user.phone.ifBlank { "No phone or email" },
                                style = MaterialTheme.typography.bodySmall,
                                color = AdminColors.TextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (userDocId.isNotBlank()) {
                                Text(
                                    text = "UID: ${userDocId.take(18)}${if (userDocId.length > 18) "…" else ""}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AdminColors.TextMuted,
                                )
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                GameTagChip(
                                    text = if (user.isBlocked) "BLOCKED" else "ACTIVE",
                                    accent = if (user.isBlocked) AdminColors.Danger else AdminColors.Emerald,
                                    softBg = if (user.isBlocked) AdminColors.DangerSoft else AdminColors.EmeraldSoft,
                                )
                                GameTagChip(
                                    text = "VIP ${user.vipLevel}",
                                    accent = AdminColors.Blue,
                                    softBg = AdminColors.BlueSoft,
                                )
                                GameTagChip(
                                    text = user.role,
                                    accent = AdminColors.Amber,
                                    softBg = AdminColors.AmberSoft,
                                )
                            }
                        }
                    }

                    // Dual Balance Summary Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = AdminColors.EmeraldSoft,
                            border = BorderStroke(1.dp, AdminColors.EmeraldBorder),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = "Current Balance",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = AdminColors.TextSecondary,
                                )
                                Text(
                                    text = CurrencyFormatter.formatRupees(user.balance),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Black,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = AdminColors.Emerald,
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = AdminColors.AmberSoft,
                            border = BorderStroke(1.dp, AdminColors.AmberBorder),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = "Win Balance",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = AdminColors.TextSecondary,
                                )
                                Text(
                                    text = CurrencyFormatter.formatRupees(winBalance),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Black,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = AdminColors.Amber,
                                )
                            }
                        }
                    }

                    Text(
                        text = "Joined: ${CurrencyFormatter.formatTime(user.joinedAt)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = AdminColors.TextMuted,
                    )
                }
            }
        }

        // 2. Single-Line Action Button Row: Balance | History | Block/Unblock | Chat
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                UserActionCompactButton(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    label = "Balance",
                    accent = AdminColors.Emerald,
                    softBg = AdminColors.EmeraldSoft,
                    borderColor = AdminColors.EmeraldBorder,
                    isSelected = showBalanceDialog,
                    testTag = "user_detail_balance_button",
                    modifier = Modifier.weight(1f),
                    onClick = { showBalanceDialog = true },
                )
                UserActionCompactButton(
                    icon = Icons.Rounded.History,
                    label = "History",
                    accent = AdminColors.Blue,
                    softBg = AdminColors.BlueSoft,
                    borderColor = AdminColors.BlueBorder,
                    isSelected = activeTab == UserDetailTab.GAME_HISTORY,
                    testTag = "user_detail_history_button",
                    modifier = Modifier.weight(1f),
                    onClick = { activeTab = UserDetailTab.GAME_HISTORY },
                )
                UserActionCompactButton(
                    icon = if (user.isBlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Block,
                    label = if (user.isBlocked) "Unblock" else "Block",
                    accent = if (user.isBlocked) AdminColors.Emerald else AdminColors.Danger,
                    softBg = if (user.isBlocked) AdminColors.EmeraldSoft else AdminColors.DangerSoft,
                    borderColor = if (user.isBlocked) AdminColors.EmeraldBorder else AdminColors.DangerBorder,
                    isSelected = false,
                    testTag = "user_detail_block_button",
                    modifier = Modifier.weight(1f),
                    onClick = onToggleBlocked,
                )
                UserActionCompactButton(
                    icon = Icons.Rounded.ChatBubbleOutline,
                    label = "Chat",
                    accent = AdminColors.Purple,
                    softBg = AdminColors.PurpleSoft,
                    borderColor = AdminColors.PurpleBorder,
                    isSelected = activeTab == UserDetailTab.CHAT,
                    testTag = "user_detail_chat_button",
                    modifier = Modifier.weight(1f),
                    onClick = { activeTab = UserDetailTab.CHAT },
                )
            }
        }

        // 3. Dynamic Section Content: Game History ListView OR Direct Chat
        if (activeTab == UserDetailTab.GAME_HISTORY) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "All Game History (${gameHistory.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = AdminColors.TextPrimary,
                    )
                    Text(
                        text = "Real-time Firestore",
                        style = MaterialTheme.typography.labelSmall,
                        color = AdminColors.Emerald,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            if (gameHistory.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = AdminColors.Surface,
                        border = BorderStroke(1.dp, AdminColors.Border),
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SportsEsports,
                                contentDescription = null,
                                tint = AdminColors.Blue,
                                modifier = Modifier.size(34.dp),
                            )
                            Text(
                                text = "No Game History Yet",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = AdminColors.TextPrimary,
                            )
                            Text(
                                text = "Rounds played by ${user.name} in Aviator or Spin Game appear here automatically in real time.",
                                style = MaterialTheme.typography.bodySmall,
                                color = AdminColors.TextMuted,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            } else {
                items(gameHistory, key = { it.id.ifBlank { "${it.gameName}_${it.createdAt?.seconds}_${it.betAmount}" } }) { record ->
                    val isPositive = record.status == "WIN" || record.status == "CASHOUT"
                    val accent = if (isPositive) AdminColors.Emerald else AdminColors.Danger
                    val soft = if (isPositive) AdminColors.EmeraldSoft else AdminColors.DangerSoft

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = AdminColors.Surface,
                        border = BorderStroke(1.dp, AdminColors.Border),
                        shadowElevation = 1.dp,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = record.gameName,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = AdminColors.TextPrimary,
                                )
                                Text(
                                    text = "Bet ₹${record.betAmount} • ${record.multiplier}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AdminColors.TextSecondary,
                                )
                                record.createdAt?.toDate()?.time?.let { millis ->
                                    Text(
                                        text = CurrencyFormatter.formatTime(millis),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AdminColors.TextMuted,
                                    )
                                }
                            }
                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = if (isPositive) "+${CurrencyFormatter.formatRupees(record.resultAmount)}" else "-${CurrencyFormatter.formatRupees(record.betAmount)}",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Black,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = accent,
                                )
                                GameTagChip(record.status, accent, soft)
                            }
                        }
                    }
                }
            }
        } else {
            item {
                Text(
                    text = "Chat with ${user.name} (${chats.size})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = AdminColors.TextPrimary,
                )
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = AdminColors.Surface,
                    border = BorderStroke(1.dp, AdminColors.Border),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = chatDraft,
                            onValueChange = { chatDraft = it },
                            placeholder = { Text("Type message to ${user.name}...") },
                            singleLine = true,
                            colors = adminTextFieldColors(),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("user_detail_chat_input"),
                        )
                        Button(
                            onClick = {
                                if (chatDraft.isNotBlank()) {
                                    onSendChatReply(chatDraft.trim())
                                    chatDraft = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AdminColors.Purple,
                                contentColor = Color.White,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("user_detail_send_chat_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Send message",
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            if (chats.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = AdminColors.Surface,
                        border = BorderStroke(1.dp, AdminColors.Border),
                    ) {
                        Text(
                            text = "No chat messages yet for ${user.name}.",
                            color = AdminColors.TextMuted,
                            modifier = Modifier.padding(18.dp),
                        )
                    }
                }
            } else {
                items(chats, key = { it.id.ifBlank { "${it.createdAt?.seconds}_${it.message}" } }) { chat ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = AdminColors.Surface,
                        border = BorderStroke(1.dp, AdminColors.Border),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = chat.userName,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = AdminColors.TextPrimary,
                                )
                                GameTagChip(
                                    text = chat.status,
                                    accent = if (chat.status == "OPEN") AdminColors.Purple else AdminColors.Emerald,
                                    softBg = if (chat.status == "OPEN") AdminColors.PurpleSoft else AdminColors.EmeraldSoft,
                                )
                            }
                            Text(
                                text = chat.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = AdminColors.TextSecondary,
                            )
                            if (chat.reply.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = AdminColors.EmeraldSoft,
                                    border = BorderStroke(1.dp, AdminColors.EmeraldBorder),
                                ) {
                                    Text(
                                        text = "Admin: ${chat.reply}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = AdminColors.Emerald,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(18.dp)) }
    }

    if (showBalanceDialog) {
        CreditDebitBalanceDialog(
            userName = user.name,
            currentBalance = user.balance,
            onDismiss = { showBalanceDialog = false },
            onConfirm = { amount, isCredit ->
                onCreditDebitBalance(amount, isCredit)
                showBalanceDialog = false
            },
        )
    }
}

@Composable
private fun UserActionCompactButton(
    icon: ImageVector,
    label: String,
    accent: Color,
    softBg: Color,
    borderColor: Color,
    isSelected: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        modifier = modifier
            .height(64.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) accent else softBg,
        border = BorderStroke(1.2.dp, if (isSelected) accent else borderColor),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) Color.White else accent,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                ),
                color = if (isSelected) Color.White else accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CreditDebitBalanceDialog(
    userName: String,
    currentBalance: Long,
    onDismiss: () -> Unit,
    onConfirm: (amount: Long, isCredit: Boolean) -> Unit,
) {
    var isCredit by remember { mutableStateOf(true) }
    var amountText by remember { mutableStateOf("") }

    val amount = amountText.toLongOrNull() ?: 0L
    val projectedBalance = if (isCredit) {
        currentBalance + amount
    } else {
        (currentBalance - amount).coerceAtLeast(0L)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AdminColors.Surface,
        title = {
            Text(
                text = "Credit / Debit Balance",
                color = AdminColors.TextPrimary,
                fontWeight = FontWeight.Black,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "$userName • Current: ${CurrencyFormatter.formatRupees(currentBalance)}",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = AdminColors.TextSecondary,
                )

                // Segmented Credit (+) / Debit (-) Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        onClick = { isCredit = true },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isCredit) AdminColors.Emerald else AdminColors.EmeraldSoft,
                        border = BorderStroke(1.2.dp, AdminColors.Emerald),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("balance_mode_credit"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Credit (+)",
                                fontWeight = FontWeight.Black,
                                color = if (isCredit) Color.White else AdminColors.Emerald,
                            )
                        }
                    }
                    Surface(
                        onClick = { isCredit = false },
                        shape = RoundedCornerShape(12.dp),
                        color = if (!isCredit) AdminColors.Danger else AdminColors.DangerSoft,
                        border = BorderStroke(1.2.dp, AdminColors.Danger),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("balance_mode_debit"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Debit (-)",
                                fontWeight = FontWeight.Black,
                                color = if (!isCredit) Color.White else AdminColors.Danger,
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() }.take(8) },
                    label = { Text("Enter Amount (₹)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = adminTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("balance_amount_input"),
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = AdminColors.SurfaceAlt,
                    border = BorderStroke(1.dp, AdminColors.Border),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("New Balance:", style = MaterialTheme.typography.labelLarge, color = AdminColors.TextSecondary)
                        Text(
                            text = CurrencyFormatter.formatRupees(projectedBalance),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Black,
                                fontFeatureSettings = "tnum",
                            ),
                            color = if (isCredit) AdminColors.Emerald else AdminColors.Danger,
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (amount > 0L) {
                        onConfirm(amount, isCredit)
                    }
                },
                enabled = amount > 0L,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isCredit) AdminColors.Emerald else AdminColors.Danger,
                    contentColor = Color.White,
                ),
                modifier = Modifier.testTag("balance_confirm_button"),
            ) {
                Text(if (isCredit) "Add Balance" else "Deduct Balance", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = AdminColors.TextSecondary)
            }
        },
    )
}
