package com.example.admin.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.admin.data.AdminChatEntity
import com.example.admin.data.AdminConfigEntity
import com.example.admin.data.AdminRequestEntity
import com.example.admin.data.AdminSliderEntity
import com.example.admin.data.AdminUserEntity
import com.example.ui.theme.CoralError
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MidnightBgBottom
import com.example.ui.theme.RoyalPurpleBright
import com.example.ui.theme.SapphireAccent
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.util.CurrencyFormatter

@Composable
fun AdminUsersScreen(
    users: List<AdminUserEntity>,
    onAddUser: (name: String, phone: String, balance: Long, role: String) -> Unit,
    onToggleBlocked: (AdminUserEntity) -> Unit,
    onUpdateBalance: (AdminUserEntity, Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("ALL") } // ALL, ACTIVE, BLOCKED
    var showAddDialog by remember { mutableStateOf(false) }
    var editingUser by remember { mutableStateOf<AdminUserEntity?>(null) }

    val filtered = remember(users, query, filter) {
        users.filter { user ->
            val matchesQuery = query.isBlank() ||
                user.name.contains(query, ignoreCase = true) ||
                user.phone.contains(query, ignoreCase = true)
            val matchesFilter = when (filter) {
                "ACTIVE" -> !user.isBlocked && user.isActive
                "BLOCKED" -> user.isBlocked
                else -> true
            }
            matchesQuery && matchesFilter
        }
    }

    Column(
        modifier = modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search name or phone", color = TextMuted) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search users", tint = CyanGlow) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = adminTextFieldColors(),
                modifier = Modifier
                    .weight(1f)
                    .testTag("users_search_input"),
            )
            Button(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldPrimary,
                    contentColor = MidnightBgBottom,
                ),
                modifier = Modifier
                    .height(52.dp)
                    .testTag("add_user_button"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add user", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(4.dp))
                Text("Add", fontWeight = FontWeight.Black)
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            listOf("ALL" to "All (${users.size})", "ACTIVE" to "Active", "BLOCKED" to "Blocked").forEach { (key, label) ->
                FilterChip(
                    selected = filter == key,
                    onClick = { filter = key },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmeraldAccent.copy(alpha = 0.2f),
                        selectedLabelColor = EmeraldAccent,
                        labelColor = TextSecondary,
                    ),
                    modifier = Modifier.testTag("user_filter_$key"),
                )
            }
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f),
        ) {
            items(filtered, key = { it.id }) { user ->
                UserCard(
                    user = user,
                    onEditBalance = { editingUser = user },
                    onToggleBlock = { onToggleBlocked(user) },
                )
            }
            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    if (showAddDialog) {
        AddUserDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, phone, balance, role ->
                onAddUser(name, phone, balance, role)
                showAddDialog = false
            },
        )
    }

    editingUser?.let { user ->
        EditBalanceDialog(
            user = user,
            onDismiss = { editingUser = null },
            onConfirm = { newBalance ->
                onUpdateBalance(user, newBalance)
                editingUser = null
            },
        )
    }
}

@Composable
private fun UserCard(
    user: AdminUserEntity,
    onEditBalance: () -> Unit,
    onToggleBlock: () -> Unit,
) {
    val isAdmin = user.role == "ADMIN"
    val accent = when {
        user.isBlocked -> CoralError
        isAdmin -> GoldBright
        else -> EmeraldAccent
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCardElevated,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isAdmin) Icons.Rounded.AdminPanelSettings else Icons.Rounded.Person,
                        contentDescription = user.role,
                        tint = accent,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = user.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = user.phone,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = CurrencyFormatter.formatRupees(user.balance),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontFeatureSettings = "tnum",
                        ),
                        color = GoldBright,
                    )
                    Text(
                        text = "VIP ${user.vipLevel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanGlow,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GameTagChip(user.role, if (isAdmin) GoldBright else SapphireAccent)
                    GameTagChip(if (user.isBlocked) "BLOCKED" else "ACTIVE", if (user.isBlocked) CoralError else EmeraldAccent)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = onEditBalance,
                        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("edit_balance_${user.id}"),
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, tint = GoldBright, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Balance", color = GoldBright, style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = onToggleBlock,
                        border = BorderStroke(1.dp, if (user.isBlocked) EmeraldAccent else CoralError),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("toggle_block_${user.id}"),
                    ) {
                        Icon(
                            imageVector = if (user.isBlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Block,
                            contentDescription = null,
                            tint = if (user.isBlocked) EmeraldAccent else CoralError,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text(
                            text = if (user.isBlocked) "Unblock" else "Block",
                            color = if (user.isBlocked) EmeraldAccent else CoralError,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AddUserDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, Long, String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var balance by remember { mutableStateOf("500") }
    var isAdmin by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        title = { Text("Add New Account", color = GoldBright, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true, colors = adminTextFieldColors())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") }, singleLine = true, colors = adminTextFieldColors())
                OutlinedTextField(
                    value = balance,
                    onValueChange = { balance = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Opening Balance (₹)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = adminTextFieldColors(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Make Admin Account", color = TextPrimary)
                    Switch(checked = isAdmin, onCheckedChange = { isAdmin = it }, colors = adminSwitchColors())
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onConfirm(name, phone.ifBlank { "+91 00000 00000" }, balance.toLongOrNull() ?: 0L, if (isAdmin) "ADMIN" else "USER")
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MidnightBgBottom),
            ) { Text("Create", fontWeight = FontWeight.Black) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        },
    )
}

@Composable
private fun EditBalanceDialog(
    user: AdminUserEntity,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit,
) {
    var amount by remember { mutableStateOf(user.balance.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        title = { Text("Edit ${user.name} Balance", color = GoldBright, fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it.filter { ch -> ch.isDigit() } },
                label = { Text("Wallet Balance (₹)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = adminTextFieldColors(),
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(amount.toLongOrNull() ?: user.balance) },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MidnightBgBottom),
            ) { Text("Update", fontWeight = FontWeight.Black) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        },
    )
}

@Composable
fun AdminMoneyRequestsScreen(
    requests: List<AdminRequestEntity>,
    type: String, // ADD_MONEY or WITHDRAWAL
    onApprove: (AdminRequestEntity) -> Unit,
    onReject: (AdminRequestEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    var statusFilter by remember { mutableStateOf("ALL") }
    val typedRequests = remember(requests, type, statusFilter) {
        requests.filter { it.type == type && (statusFilter == "ALL" || it.status == statusFilter) }
    }
    val pendingCount = remember(requests, type) { requests.count { it.type == type && it.status == "PENDING" } }
    val approvedTotal = remember(requests, type) {
        requests.filter { it.type == type && it.status == "APPROVED" }.sumOf { it.amount }
    }

    Column(
        modifier = modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = SurfaceCard,
            border = BorderStroke(1.dp, if (type == "ADD_MONEY") CyanGlow.copy(alpha = 0.5f) else GoldPrimary.copy(alpha = 0.5f)),
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = if (type == "ADD_MONEY") "Add Money Requests" else "Withdrawal Requests",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                    )
                    Text(
                        text = "$pendingCount Pending review",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Approved Total", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Text(
                        text = CurrencyFormatter.formatRupees(approvedTotal),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black, fontFeatureSettings = "tnum"),
                        color = GoldBright,
                    )
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            listOf("ALL", "PENDING", "APPROVED", "REJECTED").forEach { tab ->
                FilterChip(
                    selected = statusFilter == tab,
                    onClick = { statusFilter = tab },
                    label = { Text(tab.lowercase().replaceFirstChar { it.uppercase() }) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GoldPrimary.copy(alpha = 0.2f),
                        selectedLabelColor = GoldBright,
                        labelColor = TextSecondary,
                    ),
                    modifier = Modifier.testTag("req_filter_${type}_$tab"),
                )
            }
        }

        if (typedRequests.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Text("No requests in this filter.", color = TextMuted)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(typedRequests, key = { it.id }) { req ->
                    val statusColor = when (req.status) {
                        "APPROVED" -> EmeraldAccent
                        "REJECTED" -> CoralError
                        else -> GoldBright
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceCardElevated,
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f)),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text(req.userName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                                    Text(
                                        text = CurrencyFormatter.formatTime(req.createdAt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted,
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = CurrencyFormatter.formatRupees(req.amount),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black, fontFeatureSettings = "tnum"),
                                        color = GoldBright,
                                    )
                                    GameTagChip(req.status, statusColor)
                                }
                            }
                            if (req.note.isNotBlank()) {
                                Text(req.note, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            if (req.status == "PENDING") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Button(
                                        onClick = { onApprove(req) },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent, contentColor = MidnightBgBottom),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("approve_req_${req.id}"),
                                    ) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.size(4.dp))
                                        Text("Approve", fontWeight = FontWeight.Black)
                                    }
                                    OutlinedButton(
                                        onClick = { onReject(req) },
                                        border = BorderStroke(1.dp, CoralError),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("reject_req_${req.id}"),
                                    ) {
                                        Icon(Icons.Rounded.Close, contentDescription = null, tint = CoralError, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.size(4.dp))
                                        Text("Reject", color = CoralError, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
fun AdminSliderScreen(
    sliders: List<AdminSliderEntity>,
    onAddSlider: (String, String) -> Unit,
    onToggleSlider: (AdminSliderEntity) -> Unit,
    onDeleteSlider: (AdminSliderEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("Lobby Sliders & Ticker", style = MaterialTheme.typography.titleLarge, color = GoldBright)
                Text("${sliders.count { it.isActive }} active banners", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
            Button(
                onClick = { showAddDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MidnightBgBottom),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("add_slider_button"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(4.dp))
                Text("Add Slider", fontWeight = FontWeight.Black)
            }
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f),
        ) {
            items(sliders, key = { it.id }) { slider ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceCardElevated,
                    border = BorderStroke(1.dp, if (slider.isActive) EmeraldAccent.copy(alpha = 0.5f) else SurfaceBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            Icons.Rounded.ViewCarousel,
                            contentDescription = "Slider banner",
                            tint = if (slider.isActive) EmeraldAccent else TextMuted,
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(slider.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                            Text(slider.message, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Switch(checked = slider.isActive, onCheckedChange = { onToggleSlider(slider) }, colors = adminSwitchColors())
                        IconButton(onClick = { onDeleteSlider(slider) }, modifier = Modifier.testTag("delete_slider_${slider.id}")) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete slider", tint = CoralError)
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var message by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = SurfaceCard,
            title = { Text("Add Slider Banner", color = GoldBright, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, colors = adminTextFieldColors())
                    OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Scrolling Update Text") }, minLines = 2, colors = adminTextFieldColors())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank() && message.isNotBlank()) {
                            onAddSlider(title, message)
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MidnightBgBottom),
                ) { Text("Save", fontWeight = FontWeight.Black) }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel", color = TextSecondary) }
            },
        )
    }
}

@Composable
fun AdminContactUsScreen(
    config: AdminConfigEntity,
    chats: List<AdminChatEntity>,
    onSaveContact: (AdminConfigEntity) -> Unit,
    onReplyChat: (AdminChatEntity, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var phone by remember(config.supportPhone) { mutableStateOf(config.supportPhone) }
    var email by remember(config.supportEmail) { mutableStateOf(config.supportEmail) }
    var telegram by remember(config.supportTelegram) { mutableStateOf(config.supportTelegram) }
    var replyingChat by remember { mutableStateOf<AdminChatEntity?>(null) }

    LazyColumn(
        modifier = modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SurfaceCardElevated,
                border = BorderStroke(1.dp, CyanGlow.copy(alpha = 0.45f)),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("Support Contact Details", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = GoldBright)
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Support Phone") }, singleLine = true, colors = adminTextFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Support Email") }, singleLine = true, colors = adminTextFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = telegram, onValueChange = { telegram = it }, label = { Text("Telegram / Channel") }, singleLine = true, colors = adminTextFieldColors(), modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            onSaveContact(
                                config.copy(
                                    supportPhone = phone.trim(),
                                    supportEmail = email.trim(),
                                    supportTelegram = telegram.trim(),
                                ),
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MidnightBgBottom),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_contact_button"),
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Save Support Info", fontWeight = FontWeight.Black)
                    }
                }
            }
        }

        item {
            Text(
                text = "Chat Requests (${chats.count { it.status == "OPEN" }} Open)",
                style = MaterialTheme.typography.titleLarge,
                color = GoldBright,
            )
        }

        items(chats, key = { it.id }) { chat ->
            val open = chat.status == "OPEN"
            val accent = if (open) RoyalPurpleBright else EmeraldAccent
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SurfaceCard,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                            Text(chat.userName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                        }
                        GameTagChip(chat.status, accent)
                    }
                    Text(chat.message, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    if (chat.reply.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SurfaceCardElevated,
                            border = BorderStroke(0.8.dp, EmeraldAccent.copy(alpha = 0.4f)),
                        ) {
                            Text(
                                text = "Reply: ${chat.reply}",
                                modifier = Modifier.padding(8.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldAccent,
                            )
                        }
                    }
                    if (open) {
                        Button(
                            onClick = { replyingChat = chat },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalPurpleBright, contentColor = MidnightBgBottom),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("reply_chat_${chat.id}"),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Reply, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Reply & Resolve", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(12.dp)) }
    }

    replyingChat?.let { chat ->
        var replyText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { replyingChat = null },
            containerColor = SurfaceCard,
            title = { Text("Reply to ${chat.userName}", color = GoldBright, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = replyText,
                    onValueChange = { replyText = it },
                    label = { Text("Admin Reply") },
                    minLines = 2,
                    colors = adminTextFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (replyText.isNotBlank()) {
                            onReplyChat(chat, replyText)
                            replyingChat = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MidnightBgBottom),
                ) { Text("Send", fontWeight = FontWeight.Black) }
            },
            dismissButton = {
                TextButton(onClick = { replyingChat = null }) { Text("Cancel", color = TextSecondary) }
            },
        )
    }
}
