package com.example.admin.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.admin.data.AdminConfigEntity
import com.example.admin.data.AdminRequestEntity
import com.example.admin.data.AdminUserEntity
import com.example.admin.data.AdminVipEntity
import com.example.firebase.InviteRewardConfig
import com.example.firebase.RewardTodayCategory
import com.example.firebase.RewardTodayRule
import com.example.firebase.RewardsTodayConfig
import com.example.ui.util.CurrencyFormatter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class AdminVipHubItem(
    val label: String,
    val tag: String,
    val icon: ImageVector,
    val accent: Color,
    val softBg: Color,
    val border: Color,
) {
    FREE_CASH("Free Cash", "vip_btn_free_cash", Icons.Rounded.Payments, AdminColors.Emerald, AdminColors.EmeraldSoft, AdminColors.EmeraldBorder),
    INVITE_REWARD("Invite Reward", "vip_btn_invite_reward", Icons.Rounded.GroupAdd, AdminColors.Blue, AdminColors.BlueSoft, AdminColors.BlueBorder),
    CARDS("Cards", "vip_btn_cards", Icons.Rounded.CreditCard, AdminColors.Purple, AdminColors.PurpleSoft, AdminColors.PurpleBorder),
    LEADERBOARD("Leaderboard", "vip_btn_leaderboard", Icons.Rounded.EmojiEvents, AdminColors.Amber, AdminColors.AmberSoft, AdminColors.AmberBorder),
    CONTACT_US("Contact Us", "vip_btn_contact_us", Icons.Rounded.SupportAgent, AdminColors.Emerald, AdminColors.EmeraldSoft, AdminColors.EmeraldBorder),
    VIP("VIP", "vip_btn_vip", Icons.Rounded.WorkspacePremium, AdminColors.Amber, AdminColors.AmberSoft, AdminColors.AmberBorder),
    REWARD_TODAY("Reward Today", "vip_btn_reward_today", Icons.Rounded.CardGiftcard, AdminColors.Purple, AdminColors.PurpleSoft, AdminColors.PurpleBorder),
    NOTICE("Notice", "vip_btn_notice", Icons.Rounded.Campaign, AdminColors.Blue, AdminColors.BlueSoft, AdminColors.BlueBorder),
    PROMO_CODE("Promo Code", "vip_btn_promo_code", Icons.Rounded.LocalOffer, AdminColors.Danger, AdminColors.DangerSoft, AdminColors.DangerBorder),
    RECORDS("Records", "vip_btn_records", Icons.Rounded.ReceiptLong, AdminColors.Emerald, AdminColors.EmeraldSoft, AdminColors.EmeraldBorder),
}

@Composable
fun AdminVipHubScreen(
    uiState: AdminUiState,
    onUpdateTier: (AdminVipEntity) -> Unit,
    onSaveConfig: (AdminConfigEntity, String) -> Unit,
    onSaveRewardRule: (RewardTodayRule) -> Unit,
    onSaveInviteUrl: (String) -> Unit,
    onSaveInviteChestRule: (playersRequired: Int, amount: Long) -> Unit,
    onDeleteInviteChestRule: (playersRequired: Int) -> Unit,
    onOpenSection: (AdminSection) -> Unit,
    onOpenUserDetails: (AdminUserEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeSubScreen by remember { mutableStateOf<AdminVipHubItem?>(null) }

    BackHandler(enabled = activeSubScreen != null) {
        activeSubScreen = null
    }

    val current = activeSubScreen
    if (current == null) {
        val rows = remember { AdminVipHubItem.entries.chunked(4) }
        LazyColumn(
            modifier = modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            rows.forEach { rowItems ->
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowItems.forEach { item ->
                            AdminHubButtonCard(
                                item = item,
                                onClick = {
                                    when (item) {
                                        AdminVipHubItem.CONTACT_US -> onOpenSection(AdminSection.CONTACT_US)
                                        AdminVipHubItem.NOTICE -> onOpenSection(AdminSection.SLIDER)
                                        AdminVipHubItem.PROMO_CODE -> onOpenSection(AdminSection.ADD_PROMO_CODE)
                                        else -> activeSubScreen = item
                                    }
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(4 - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    } else {
        Column(modifier = modifier) {
            Surface(
                color = AdminColors.Surface,
                border = BorderStroke(1.dp, AdminColors.Border),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    IconButton(
                        onClick = { activeSubScreen = null },
                        modifier = Modifier.testTag("vip_hub_sub_back"),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to VIP menu", tint = AdminColors.TextPrimary)
                    }
                    Icon(current.icon, contentDescription = null, tint = current.accent, modifier = Modifier.size(22.dp))
                    Text(
                        text = current.label,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        color = AdminColors.TextPrimary,
                        modifier = Modifier.padding(start = 6.dp),
                    )
                }
            }

            when (current) {
                AdminVipHubItem.FREE_CASH -> AdminFreeCashSubScreen(
                    config = uiState.config,
                    requests = uiState.requests,
                    onSaveConfig = onSaveConfig,
                )
                AdminVipHubItem.INVITE_REWARD -> AdminInviteRewardSubScreen(
                    config = uiState.config,
                    totalUsers = uiState.totalUsers,
                    inviteRewardConfig = uiState.inviteRewardConfig,
                    onSaveInviteUrl = onSaveInviteUrl,
                    onSaveInviteChestRule = onSaveInviteChestRule,
                    onDeleteInviteChestRule = onDeleteInviteChestRule,
                    onSaveConfig = onSaveConfig,
                )
                AdminVipHubItem.CARDS -> AdminCardsSubScreen(
                    tiers = uiState.vipTiers,
                    onUpdateTier = onUpdateTier,
                )
                AdminVipHubItem.LEADERBOARD -> AdminLeaderboardSubScreen(
                    users = uiState.users,
                    onUserClick = onOpenUserDetails,
                )
                AdminVipHubItem.VIP -> AdminVipTiersManagerSubScreen(
                    tiers = uiState.vipTiers,
                    onUpdateTier = onUpdateTier,
                )
                AdminVipHubItem.REWARD_TODAY -> AdminRewardTodaySubScreen(
                    config = uiState.rewardsTodayConfig,
                    onSaveRule = onSaveRewardRule,
                )
                AdminVipHubItem.RECORDS -> AdminRecordsSubScreen(
                    requests = uiState.requests,
                )
                else -> Unit
            }
        }
    }
}

@Composable
private fun AdminHubButtonCard(
    item: AdminVipHubItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .height(92.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(item.tag),
        shape = RoundedCornerShape(14.dp),
        color = AdminColors.Surface,
        border = BorderStroke(1.dp, item.border),
        shadowElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(item.softBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.label,
                    tint = item.accent,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = item.label,
                color = AdminColors.TextPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                lineHeight = 13.sp,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun AdminFreeCashSubScreen(
    config: AdminConfigEntity,
    requests: List<AdminRequestEntity>,
    onSaveConfig: (AdminConfigEntity, String) -> Unit,
) {
    var bonusText by remember(config.signupBonus) { mutableStateOf(config.signupBonus.toString()) }
    val bonusClaims = remember(requests) {
        requests.filter {
            it.note.contains("bonus", ignoreCase = true) ||
                it.note.contains("reward", ignoreCase = true) ||
                it.note.contains("promo", ignoreCase = true)
        }
    }
    LazyColumn(
        modifier = Modifier.padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = AdminColors.Surface,
                border = BorderStroke(1.dp, AdminColors.EmeraldBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Free Cash & Signup Bonus", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AdminColors.TextPrimary)
                    Text("Total Bonus Claims: ${bonusClaims.size}  •  Amount: ${CurrencyFormatter.formatRupees(bonusClaims.sumOf { it.amount })}", color = AdminColors.Emerald, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = bonusText,
                        onValueChange = { bonusText = it.filter(Char::isDigit) },
                        label = { Text("Free Cash / Signup Bonus (₹)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = adminTextFieldColors(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = {
                            onSaveConfig(
                                config.copy(signupBonus = bonusText.toLongOrNull() ?: config.signupBonus),
                                "Free Cash bonus updated in Firestore",
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AdminColors.Emerald, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text("Save Free Cash Bonus", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        items(bonusClaims.take(25), key = { it.id }) { req ->
            RecordSummaryCard(req)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminInviteRewardSubScreen(
    config: AdminConfigEntity,
    totalUsers: Int,
    inviteRewardConfig: InviteRewardConfig,
    onSaveInviteUrl: (String) -> Unit,
    onSaveInviteChestRule: (playersRequired: Int, amount: Long) -> Unit,
    onDeleteInviteChestRule: (playersRequired: Int) -> Unit,
    onSaveConfig: (AdminConfigEntity, String) -> Unit,
) {
    var urlExpanded by remember { mutableStateOf(true) }
    var chestExpanded by remember { mutableStateOf(true) }
    var inviteUrlText by remember(inviteRewardConfig.inviteUrl) {
        mutableStateOf(inviteRewardConfig.effectiveInviteUrl())
    }
    var playersInput by remember { mutableStateOf("") }
    var amountInput by remember { mutableStateOf("") }
    var minDepositText by remember(config.minDeposit) { mutableStateOf(config.minDeposit.toString()) }
    var bonusText by remember(config.signupBonus) { mutableStateOf(config.signupBonus.toString()) }
    val savedChests = remember(inviteRewardConfig) { inviteRewardConfig.effectiveMilestones16() }

    val urlChevron by animateFloatAsState(if (urlExpanded) 180f else 0f, tween(220), label = "invite_url_chevron")
    val chestChevron by animateFloatAsState(if (chestExpanded) 180f else 0f, tween(220), label = "invite_chest_chevron")

    LazyColumn(
        modifier = Modifier.padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Dropdown 1: Invite Reward (Invite URL input box + Save button)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("invite_reward_dropdown"),
                shape = RoundedCornerShape(14.dp),
                color = AdminColors.Surface,
                border = BorderStroke(1.dp, if (urlExpanded) AdminColors.BlueBorder else AdminColors.Border),
                shadowElevation = if (urlExpanded) 2.dp else 0.dp,
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { urlExpanded = !urlExpanded }
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier.size(38.dp).clip(CircleShape).background(AdminColors.BlueSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Link, contentDescription = "Invite Reward URL", tint = AdminColors.Blue, modifier = Modifier.size(20.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Invite Reward", color = AdminColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("Invite URL for Share & WhatsApp", color = AdminColors.Blue, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Toggle Invite Reward",
                            tint = AdminColors.TextSecondary,
                            modifier = Modifier.size(22.dp).rotate(urlChevron),
                        )
                    }

                    AnimatedVisibility(
                        visible = urlExpanded,
                        enter = expandVertically(tween(220)) + fadeIn(tween(180)),
                        exit = shrinkVertically(tween(200)) + fadeOut(tween(140)),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            HorizontalDivider(color = AdminColors.Border)
                            OutlinedTextField(
                                value = inviteUrlText,
                                onValueChange = { inviteUrlText = it },
                                label = { Text("Invite URL") },
                                placeholder = { Text("https://spin567.app/?code=") },
                                singleLine = true,
                                colors = adminTextFieldColors(),
                                modifier = Modifier.fillMaxWidth().testTag("invite_url_input"),
                            )
                            Button(
                                onClick = { onSaveInviteUrl(inviteUrlText) },
                                colors = ButtonDefaults.buttonColors(containerColor = AdminColors.Blue, contentColor = Color.White),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("invite_url_save_btn"),
                            ) {
                                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(6.dp))
                                Text("Save Invite URL", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Dropdown 2: Invite Reward Chest (single-line Players + Amount + Save button)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("invite_reward_chest_dropdown"),
                shape = RoundedCornerShape(14.dp),
                color = AdminColors.Surface,
                border = BorderStroke(1.dp, if (chestExpanded) AdminColors.EmeraldBorder else AdminColors.Border),
                shadowElevation = if (chestExpanded) 2.dp else 0.dp,
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { chestExpanded = !chestExpanded }
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier.size(38.dp).clip(CircleShape).background(AdminColors.EmeraldSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.CardGiftcard, contentDescription = "Invite Reward Chest", tint = AdminColors.Emerald, modifier = Modifier.size(20.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Invite Reward Chest", color = AdminColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("${savedChests.size}/16 chest milestones live", color = AdminColors.Emerald, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = AdminColors.EmeraldSoft,
                            border = BorderStroke(1.dp, AdminColors.EmeraldBorder),
                        ) {
                            Text(
                                text = "${savedChests.size}/16",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Black,
                                color = AdminColors.Emerald,
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Toggle Invite Reward Chest",
                            tint = AdminColors.TextSecondary,
                            modifier = Modifier.size(22.dp).rotate(chestChevron),
                        )
                    }

                    AnimatedVisibility(
                        visible = chestExpanded,
                        enter = expandVertically(tween(220)) + fadeIn(tween(180)),
                        exit = shrinkVertically(tween(200)) + fadeOut(tween(140)),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            HorizontalDivider(color = AdminColors.Border)
                            // Single-line row: Invite Users | Amount (₹) | Save
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedTextField(
                                    value = playersInput,
                                    onValueChange = { playersInput = it.filter(Char::isDigit).take(4) },
                                    label = { Text("Users", fontSize = 11.sp) },
                                    placeholder = { Text("1") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = adminTextFieldColors(),
                                    modifier = Modifier.weight(0.95f).testTag("invite_chest_players_input"),
                                )
                                OutlinedTextField(
                                    value = amountInput,
                                    onValueChange = { amountInput = it.filter(Char::isDigit).take(6) },
                                    label = { Text("Amount (₹)", fontSize = 11.sp) },
                                    placeholder = { Text("60") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = adminTextFieldColors(),
                                    modifier = Modifier.weight(1.1f).testTag("invite_chest_amount_input"),
                                )
                                Button(
                                    onClick = {
                                        val p = playersInput.toIntOrNull() ?: 0
                                        val a = amountInput.toLongOrNull() ?: 0L
                                        onSaveInviteChestRule(p, a)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = AdminColors.Emerald, contentColor = Color.White),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.height(52.dp).testTag("invite_chest_save_btn"),
                                ) {
                                    Text("Save", fontWeight = FontWeight.Black, fontSize = 13.sp)
                                }
                            }

                            if (savedChests.isNotEmpty()) {
                                Text(
                                    text = "Saved 16 Chest Rules (tap to edit, × to remove):",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AdminColors.TextSecondary,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    savedChests.forEach { chest ->
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = AdminColors.EmeraldSoft,
                                            border = BorderStroke(1.dp, AdminColors.EmeraldBorder),
                                            modifier = Modifier.clickable {
                                                playersInput = chest.playersRequired.toString()
                                                amountInput = chest.rewardAmount.toString()
                                            },
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(start = 10.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                Text(
                                                    text = "${chest.playersRequired}P • ₹${chest.rewardAmount}",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = AdminColors.Emerald,
                                                )
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = "Remove ${chest.playersRequired} player chest",
                                                    tint = AdminColors.Danger,
                                                    modifier = Modifier
                                                        .size(16.dp)
                                                        .clickable { onDeleteInviteChestRule(chest.playersRequired) },
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Registered Players & General Invite Rules card
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = AdminColors.BlueSoft,
                border = BorderStroke(1.dp, AdminColors.BlueBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Registered Players", color = AdminColors.TextSecondary, fontSize = 12.sp)
                        Text("$totalUsers", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black), color = AdminColors.Blue)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Invite / Signup Reward", color = AdminColors.TextSecondary, fontSize = 12.sp)
                        Text(CurrencyFormatter.formatRupees(config.signupBonus), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black), color = AdminColors.Emerald)
                    }
                }
            }
        }
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = AdminColors.Surface,
                border = BorderStroke(1.dp, AdminColors.Border),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Invite Bonus Rules", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AdminColors.TextPrimary)
                    OutlinedTextField(
                        value = bonusText,
                        onValueChange = { bonusText = it.filter(Char::isDigit) },
                        label = { Text("Per Invite / Signup Bonus (₹)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = adminTextFieldColors(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = minDepositText,
                        onValueChange = { minDepositText = it.filter(Char::isDigit) },
                        label = { Text("Qualified Deposit Minimum (₹)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = adminTextFieldColors(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = {
                            onSaveConfig(
                                config.copy(
                                    signupBonus = bonusText.toLongOrNull() ?: config.signupBonus,
                                    minDeposit = minDepositText.toLongOrNull() ?: config.minDeposit,
                                ),
                                "Invite reward rules saved to Firestore",
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AdminColors.Blue, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) {
                        Text("Save Invite Rules", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminCardsSubScreen(
    tiers: List<AdminVipEntity>,
    onUpdateTier: (AdminVipEntity) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text("Weekly & Monthly Cards (Synced from VIP Tiers)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AdminColors.TextPrimary)
        }
        val activeTiers = tiers.ifEmpty {
            listOf(
                AdminVipEntity(level = 1, title = "Starter Card", minPoints = 0, dailyBonus = 10),
                AdminVipEntity(level = 3, title = "Gold Card", minPoints = 2620, dailyBonus = 15),
            )
        }
        items(activeTiers, key = { it.level }) { tier ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = AdminColors.Surface,
                border = BorderStroke(1.dp, AdminColors.PurpleBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("VIP ${tier.level} • ${tier.title}", fontWeight = FontWeight.Bold, color = AdminColors.TextPrimary)
                        Text("Weekly: ₹${tier.dailyBonus * 7}  |  Monthly: ₹${tier.dailyBonus * 30}", fontSize = 12.sp, color = AdminColors.Purple, fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = { onUpdateTier(tier) },
                        border = BorderStroke(1.dp, AdminColors.PurpleBorder),
                        modifier = Modifier.height(44.dp),
                    ) {
                        Text("Sync", color = AdminColors.Purple, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminLeaderboardSubScreen(
    users: List<AdminUserEntity>,
    onUserClick: (AdminUserEntity) -> Unit,
) {
    val ranked = remember(users) {
        users.filter { it.role == "USER" }.sortedByDescending { it.balance }.take(30)
    }
    LazyColumn(
        modifier = Modifier.padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Text("Top Players Leaderboard", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AdminColors.TextPrimary)
        }
        if (ranked.isEmpty()) {
            item {
                Surface(shape = RoundedCornerShape(14.dp), color = AdminColors.Surface, border = BorderStroke(1.dp, AdminColors.Border), modifier = Modifier.fillMaxWidth()) {
                    Text("No player balances available yet.", color = AdminColors.TextMuted, modifier = Modifier.padding(18.dp))
                }
            }
        } else {
            itemsIndexed(ranked, key = { _, u -> u.id }) { idx, user ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AdminColors.Surface,
                    border = BorderStroke(1.dp, if (idx < 3) AdminColors.AmberBorder else AdminColors.Border),
                    modifier = Modifier.fillMaxWidth().clickable { onUserClick(user) },
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier.size(34.dp).clip(CircleShape).background(if (idx < 3) AdminColors.AmberSoft else AdminColors.SurfaceAlt),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("#${idx + 1}", fontWeight = FontWeight.Black, fontSize = 12.sp, color = if (idx < 3) AdminColors.Amber else AdminColors.TextSecondary)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(user.name, fontWeight = FontWeight.Bold, color = AdminColors.TextPrimary)
                            Text("VIP ${user.vipLevel}", fontSize = 11.sp, color = AdminColors.TextMuted)
                        }
                        Text(CurrencyFormatter.formatRupees(user.balance), fontWeight = FontWeight.Black, color = AdminColors.Emerald)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminVipTiersManagerSubScreen(
    tiers: List<AdminVipEntity>,
    onUpdateTier: (AdminVipEntity) -> Unit,
) {
    var editingTier by remember { mutableStateOf<AdminVipEntity?>(null) }
    var showCreate by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("VIP Tiers Manager", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AdminColors.TextPrimary)
                Button(
                    onClick = { showCreate = true },
                    colors = ButtonDefaults.buttonColors(containerColor = AdminColors.Emerald, contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(44.dp),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(4.dp))
                    Text("Add Tier", fontWeight = FontWeight.Bold)
                }
            }
        }
        items(tiers, key = { it.level }) { tier ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = AdminColors.Surface,
                border = BorderStroke(1.dp, AdminColors.Border),
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = tier.title, tint = AdminColors.Amber, modifier = Modifier.size(28.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("VIP ${tier.level} • ${tier.title}", fontWeight = FontWeight.Bold, color = AdminColors.TextPrimary)
                        Text("Min Points: ${tier.minPoints}  |  Daily: ${CurrencyFormatter.formatRupees(tier.dailyBonus)}", fontSize = 12.sp, color = AdminColors.TextSecondary)
                    }
                    IconButton(onClick = { editingTier = tier }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit tier", tint = AdminColors.Blue)
                    }
                }
            }
        }
    }

    if (showCreate || editingTier != null) {
        val base = editingTier ?: AdminVipEntity(level = (tiers.maxOfOrNull { it.level } ?: 0) + 1, title = "VIP ${(tiers.maxOfOrNull { it.level } ?: 0) + 1}", minPoints = 1000, dailyBonus = 10)
        var levelText by remember(base) { mutableStateOf(base.level.toString()) }
        var titleText by remember(base) { mutableStateOf(base.title) }
        var minPointsText by remember(base) { mutableStateOf(base.minPoints.toString()) }
        var dailyText by remember(base) { mutableStateOf(base.dailyBonus.toString()) }
        AlertDialog(
            onDismissRequest = { showCreate = false; editingTier = null },
            containerColor = AdminColors.Surface,
            title = { Text(if (showCreate) "Add VIP Tier" else "Edit VIP ${base.level}", fontWeight = FontWeight.Bold, color = AdminColors.TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (showCreate) {
                        OutlinedTextField(value = levelText, onValueChange = { levelText = it.filter(Char::isDigit) }, label = { Text("VIP Level") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = adminTextFieldColors())
                    }
                    OutlinedTextField(value = titleText, onValueChange = { titleText = it }, label = { Text("Title") }, singleLine = true, colors = adminTextFieldColors())
                    OutlinedTextField(value = minPointsText, onValueChange = { minPointsText = it.filter(Char::isDigit) }, label = { Text("Min Deposit/Points") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = adminTextFieldColors())
                    OutlinedTextField(value = dailyText, onValueChange = { dailyText = it.filter(Char::isDigit) }, label = { Text("Daily Bonus (₹)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = adminTextFieldColors())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateTier(
                            AdminVipEntity(
                                level = levelText.toIntOrNull()?.coerceAtLeast(1) ?: base.level,
                                title = titleText.trim().ifBlank { base.title },
                                minPoints = minPointsText.toLongOrNull() ?: base.minPoints,
                                dailyBonus = dailyText.toLongOrNull() ?: base.dailyBonus,
                            ),
                        )
                        showCreate = false
                        editingTier = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AdminColors.Emerald, contentColor = Color.White),
                ) { Text("Save", fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showCreate = false; editingTier = null }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun AdminRewardTodaySubScreen(
    config: RewardsTodayConfig,
    onSaveRule: (RewardTodayRule) -> Unit,
) {
    var expandedKey by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(RewardTodayCategory.entries, key = { it.key }) { category ->
            val savedRules = remember(config, category) { config.rulesFor(category) }
            val isExpanded = expandedKey == category.key
            RewardTodayCategoryDropdownCard(
                category = category,
                savedRules = savedRules,
                expanded = isExpanded,
                onToggle = {
                    expandedKey = if (isExpanded) null else category.key
                },
                onSaveRule = onSaveRule,
            )
        }
        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RewardTodayCategoryDropdownCard(
    category: RewardTodayCategory,
    savedRules: List<RewardTodayRule>,
    expanded: Boolean,
    onToggle: () -> Unit,
    onSaveRule: (RewardTodayRule) -> Unit,
) {
    val (accent, softBg, border, icon) = remember(category) {
        when (category) {
            RewardTodayCategory.WEEKLY -> Quad(AdminColors.Emerald, AdminColors.EmeraldSoft, AdminColors.EmeraldBorder, Icons.Rounded.EventAvailable)
            RewardTodayCategory.PROMO -> Quad(AdminColors.Danger, AdminColors.DangerSoft, AdminColors.DangerBorder, Icons.Rounded.LocalOffer)
            RewardTodayCategory.LUCKY_WHEEL -> Quad(AdminColors.Amber, AdminColors.AmberSoft, AdminColors.AmberBorder, Icons.Rounded.Casino)
            RewardTodayCategory.EMAIL -> Quad(AdminColors.Blue, AdminColors.BlueSoft, AdminColors.BlueBorder, Icons.Rounded.Email)
            RewardTodayCategory.LEVEL_UP -> Quad(AdminColors.Purple, AdminColors.PurpleSoft, AdminColors.PurpleBorder, Icons.Rounded.TrendingUp)
            RewardTodayCategory.MONTHLY -> Quad(AdminColors.Emerald, AdminColors.EmeraldSoft, AdminColors.EmeraldBorder, Icons.Rounded.CalendarMonth)
            RewardTodayCategory.SPECIAL -> Quad(AdminColors.Amber, AdminColors.AmberSoft, AdminColors.AmberBorder, Icons.Rounded.Star)
        }
    }

    var selectedLevel by remember(category.key) { mutableStateOf(1) }
    var levelMenuOpen by remember(category.key) { mutableStateOf(false) }

    val existingForLevel = remember(savedRules, selectedLevel) {
        savedRules.firstOrNull { it.level == selectedLevel }
    }

    var dayField by remember(category.key, selectedLevel, existingForLevel?.dayName) {
        val initial = existingForLevel?.dayName?.ifBlank { "Wednesday" } ?: "Wednesday"
        mutableStateOf(TextFieldValue(text = initial, selection = TextRange(0, initial.length)))
    }
    var promoCodeText by remember(category.key, selectedLevel, existingForLevel?.promoCode) {
        mutableStateOf(existingForLevel?.promoCode.orEmpty())
    }
    var amountText by remember(category.key, selectedLevel, existingForLevel?.amount) {
        mutableStateOf(existingForLevel?.amount?.toString().orEmpty())
    }
    var requiredDepositText by remember(category.key, selectedLevel, existingForLevel?.requiredDeposit) {
        mutableStateOf((existingForLevel?.requiredDeposit ?: 2620L).toString())
    }
    var limitText by remember(category.key, selectedLevel, existingForLevel?.limit) {
        mutableStateOf((existingForLevel?.limit ?: 1).toString())
    }

    val chevronAngle by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(220),
        label = "reward_chevron_${category.key}",
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("reward_dropdown_${category.key}"),
        shape = RoundedCornerShape(14.dp),
        color = AdminColors.Surface,
        border = BorderStroke(1.dp, if (expanded) border else AdminColors.Border),
        shadowElevation = if (expanded) 2.dp else 0.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Accordion Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(softBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = category.title,
                        tint = accent,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = category.title,
                        color = AdminColors.TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (savedRules.isEmpty()) {
                            "No levels saved yet"
                        } else {
                            "${savedRules.size} level rule${if (savedRules.size == 1) "" else "s"} configured"
                        },
                        color = if (savedRules.isEmpty()) AdminColors.TextMuted else accent,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = softBg,
                    border = BorderStroke(1.dp, border),
                ) {
                    Text(
                        text = "${savedRules.size}/50",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Black,
                        color = accent,
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse ${category.title}" else "Expand ${category.title}",
                    tint = AdminColors.TextSecondary,
                    modifier = Modifier
                        .size(22.dp)
                        .rotate(chevronAngle),
                )
            }

            // Expandable Body
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(tween(220)) + fadeIn(tween(180)),
                exit = shrinkVertically(tween(200)) + fadeOut(tween(140)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    HorizontalDivider(color = AdminColors.Border)

                    // Level Dropdown (1..50)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = "Level $selectedLevel",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Select Level (1–50)") },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Choose level",
                                    tint = accent,
                                )
                            },
                            singleLine = true,
                            colors = adminTextFieldColors(),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { levelMenuOpen = true }
                                .testTag("reward_level_dropdown_${category.key}"),
                        )
                        DropdownMenu(
                            expanded = levelMenuOpen,
                            onDismissRequest = { levelMenuOpen = false },
                            modifier = Modifier
                                .fillMaxWidth(0.72f)
                                .heightIn(max = 260.dp)
                                .background(AdminColors.Surface),
                        ) {
                            (1..50).forEach { lvl ->
                                val hasRule = savedRules.any { it.level == lvl }
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = "Level $lvl",
                                                fontWeight = if (lvl == selectedLevel) FontWeight.Black else FontWeight.Medium,
                                                color = if (lvl == selectedLevel) accent else AdminColors.TextPrimary,
                                            )
                                            if (hasRule) {
                                                val ruleAmt = savedRules.first { it.level == lvl }.amount
                                                Text(
                                                    text = "₹$ruleAmt",
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = accent,
                                                )
                                            }
                                        }
                                    },
                                    onClick = {
                                        selectedLevel = lvl
                                        levelMenuOpen = false
                                    },
                                )
                            }
                        }
                    }

                    // Category-specific input field
                    if (category.hasDayField) {
                        OutlinedTextField(
                            value = dayField,
                            onValueChange = { dayField = it },
                            label = { Text("Day") },
                            singleLine = true,
                            colors = adminTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reward_day_input_${category.key}"),
                        )
                    }

                    if (category.hasPromoCodeField) {
                        OutlinedTextField(
                            value = promoCodeText,
                            onValueChange = { promoCodeText = it.uppercase() },
                            label = { Text("Promo Code") },
                            placeholder = { Text("e.g. SPIN500") },
                            singleLine = true,
                            colors = adminTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reward_code_input_${category.key}"),
                        )
                    }

                    if (category.hasRequiredDepositField) {
                        OutlinedTextField(
                            value = requiredDepositText,
                            onValueChange = { requiredDepositText = it.filter(Char::isDigit) },
                            label = { Text("Required Deposit (₹)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = adminTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reward_deposit_input_${category.key}"),
                        )
                    }

                    // Amount + Limit row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = amountText,
                            onValueChange = { amountText = it.filter(Char::isDigit) },
                            label = { Text("Amount (₹)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = adminTextFieldColors(),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("reward_amount_input_${category.key}"),
                        )
                        if (!category.hasDayField) {
                            OutlinedTextField(
                                value = limitText,
                                onValueChange = { limitText = it.filter(Char::isDigit) },
                                label = { Text("Limit") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = adminTextFieldColors(),
                                modifier = Modifier
                                    .weight(0.75f)
                                    .testTag("reward_limit_input_${category.key}"),
                            )
                        }
                    }

                    // Save Button
                    Button(
                        onClick = {
                            val parsedAmt = amountText.toLongOrNull() ?: 0L
                            val parsedLimit = (limitText.toIntOrNull() ?: 1).coerceAtLeast(1)
                            val parsedDeposit = (requiredDepositText.toLongOrNull() ?: 2620L).coerceAtLeast(0L)
                            val cleanDay = dayField.text.trim().ifBlank { "Wednesday" }
                            onSaveRule(
                                RewardTodayRule(
                                    categoryKey = category.key,
                                    level = selectedLevel,
                                    amount = parsedAmt,
                                    limit = if (category.hasDayField) 1 else parsedLimit,
                                    dayName = if (category.hasDayField) cleanDay else "Wednesday",
                                    promoCode = if (category.hasPromoCodeField) promoCodeText.trim().uppercase() else "",
                                    requiredDeposit = if (category.hasRequiredDepositField) parsedDeposit else 0L,
                                ),
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("reward_save_${category.key}"),
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Save Level $selectedLevel Rule", fontWeight = FontWeight.Bold)
                    }

                    // Saved level chips (tap to edit)
                    if (savedRules.isNotEmpty()) {
                        Text(
                            text = "Saved Levels (tap to edit):",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = AdminColors.TextSecondary,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            savedRules.forEach { rule ->
                                val isActive = rule.level == selectedLevel
                                val chipLabel = buildString {
                                    append("Lv ${rule.level} • ₹${rule.amount}")
                                    if (category.hasDayField) append(" (${rule.dayName.take(3)})")
                                    else append(" (Lim ${rule.limit})")
                                    if (category.hasPromoCodeField && rule.promoCode.isNotBlank()) {
                                        append(" • ${rule.promoCode}")
                                    }
                                    if (category.hasRequiredDepositField && rule.requiredDeposit > 0L) {
                                        append(" • Dep ₹${rule.requiredDeposit}")
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (isActive) accent else softBg,
                                    border = BorderStroke(1.dp, border),
                                    modifier = Modifier.clickable { selectedLevel = rule.level },
                                ) {
                                    Text(
                                        text = chipLabel,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isActive) Color.White else accent,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
private fun AdminRecordsSubScreen(requests: List<AdminRequestEntity>) {
    var filter by remember { mutableStateOf("ALL") }
    val filtered = remember(requests, filter) {
        when (filter) {
            "DEPOSIT" -> requests.filter { it.type == "ADD_MONEY" }
            "WITHDRAW" -> requests.filter { it.type == "WITHDRAWAL" }
            "PENDING" -> requests.filter { it.status == "PENDING" }
            else -> requests
        }
    }
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("ALL" to "All", "DEPOSIT" to "Deposits", "WITHDRAW" to "Withdraw", "PENDING" to "Pending").forEach { (key, label) ->
                FilterChip(
                    selected = filter == key,
                    onClick = { filter = key },
                    label = { Text(label, fontSize = 11.5.sp, fontWeight = FontWeight.Bold) },
                )
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered, key = { it.id }) { RecordSummaryCard(it) }
        }
    }
}

@Composable
private fun RecordSummaryCard(req: AdminRequestEntity) {
    val time = remember(req.createdAt) {
        SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(Date(req.createdAt))
    }
    val statusColor = when (req.status.uppercase()) {
        "APPROVED" -> AdminColors.Emerald
        "REJECTED" -> AdminColors.Danger
        else -> AdminColors.Amber
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = AdminColors.Surface,
        border = BorderStroke(1.dp, AdminColors.Border),
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column(modifier = Modifier.weight(1f)) {
                Text("${req.userName.ifBlank { "Player" }} • ${req.type.replace('_', ' ')}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AdminColors.TextPrimary)
                Text("${req.note.ifBlank { "-" }} • $time", fontSize = 11.sp, color = AdminColors.TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(CurrencyFormatter.formatRupees(req.amount), fontWeight = FontWeight.Black, color = AdminColors.TextPrimary)
                Text(req.status, fontSize = 10.sp, fontWeight = FontWeight.Black, color = statusColor)
            }
        }
    }
}
