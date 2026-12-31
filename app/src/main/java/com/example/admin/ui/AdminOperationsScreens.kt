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
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.admin.data.AdminChatEntity
import com.example.admin.data.AdminConfigEntity
import com.example.admin.data.AdminRequestEntity
import com.example.admin.data.AdminSliderEntity
import com.example.admin.data.AdminUserEntity
import com.example.firebase.FsWalletRequest
import com.example.firebase.GameImageCodec
import com.example.ui.util.CurrencyFormatter

@Composable
fun AdminUsersScreen(
    users: List<AdminUserEntity>,
    isCloudLive: Boolean,
    onRefresh: () -> Unit,
    onUserClick: (AdminUserEntity) -> Unit,
    onToggleBlocked: (AdminUserEntity) -> Unit,
    onUpdateBalance: (AdminUserEntity, Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("ALL") } // ALL, ACTIVE, BLOCKED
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
                placeholder = { Text("Search name, phone or email", color = AdminColors.TextMuted) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search users", tint = AdminColors.Blue) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = adminTextFieldColors(),
                modifier = Modifier
                    .weight(1f)
                    .testTag("users_search_input"),
            )
            OutlinedButton(
                onClick = onRefresh,
                border = BorderStroke(1.dp, AdminColors.BorderStrong),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .height(52.dp)
                    .testTag("refresh_users_button"),
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh users", tint = AdminColors.Emerald, modifier = Modifier.size(20.dp))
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
                    label = { Text(label, fontWeight = FontWeight.SemiBold) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = AdminColors.Surface,
                        selectedContainerColor = AdminColors.EmeraldSoft,
                        selectedLabelColor = AdminColors.Emerald,
                        labelColor = AdminColors.TextSecondary,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = filter == key,
                        borderColor = AdminColors.Border,
                        selectedBorderColor = AdminColors.EmeraldBorder,
                    ),
                    modifier = Modifier.testTag("user_filter_$key"),
                )
            }
        }

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = AdminColors.Surface,
                    border = BorderStroke(1.dp, AdminColors.Border),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(AdminColors.BlueSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Group, contentDescription = null, tint = AdminColors.Blue, modifier = Modifier.size(26.dp))
                        }
                        Text(
                            text = if (isCloudLive) "No Users Found" else "Waiting for Cloud Firestore",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = AdminColors.TextPrimary,
                        )
                        Text(
                            text = if (isCloudLive) {
                                "Real player accounts automatically appear here in real time when they sign up in the User app."
                            } else {
                                "Zero demo users are shown. Connect Firebase Firestore & sign in as Admin to stream live [users] records."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = AdminColors.TextSecondary,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(filtered, key = { it.id }) { user ->
                    UserCard(
                        user = user,
                        onClick = { onUserClick(user) },
                        onEditBalance = { editingUser = user },
                        onToggleBlock = { onToggleBlocked(user) },
                    )
                }
                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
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
    onClick: () -> Unit,
    onEditBalance: () -> Unit,
    onToggleBlock: () -> Unit,
) {
    val isAdmin = user.role == "ADMIN"
    val accent = when {
        user.isBlocked -> AdminColors.Danger
        isAdmin -> AdminColors.Amber
        else -> AdminColors.Emerald
    }
    val softBg = when {
        user.isBlocked -> AdminColors.DangerSoft
        isAdmin -> AdminColors.AmberSoft
        else -> AdminColors.EmeraldSoft
    }
    val border = when {
        user.isBlocked -> AdminColors.DangerBorder
        isAdmin -> AdminColors.AmberBorder
        else -> AdminColors.Border
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("user_card_${user.id}"),
        shape = RoundedCornerShape(16.dp),
        color = AdminColors.Surface,
        border = BorderStroke(1.dp, border),
        shadowElevation = 2.dp,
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
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(softBg),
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
                        color = AdminColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = user.phone.ifBlank { "No phone/email" },
                        style = MaterialTheme.typography.labelSmall,
                        color = AdminColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = CurrencyFormatter.formatRupees(user.balance),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontFeatureSettings = "tnum",
                        ),
                        color = AdminColors.Amber,
                    )
                    Text(
                        text = "VIP ${user.vipLevel}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = AdminColors.Blue,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GameTagChip(user.role, if (isAdmin) AdminColors.Amber else AdminColors.Blue, if (isAdmin) AdminColors.AmberSoft else AdminColors.BlueSoft)
                    GameTagChip(if (user.isBlocked) "BLOCKED" else "ACTIVE", if (user.isBlocked) AdminColors.Danger else AdminColors.Emerald, if (user.isBlocked) AdminColors.DangerSoft else AdminColors.EmeraldSoft)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = onEditBalance,
                        border = BorderStroke(1.dp, AdminColors.AmberBorder),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("edit_balance_${user.id}"),
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, tint = AdminColors.Amber, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Balance", color = AdminColors.Amber, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    }
                    OutlinedButton(
                        onClick = onToggleBlock,
                        border = BorderStroke(1.dp, if (user.isBlocked) AdminColors.EmeraldBorder else AdminColors.DangerBorder),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("toggle_block_${user.id}"),
                    ) {
                        Icon(
                            imageVector = if (user.isBlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Block,
                            contentDescription = null,
                            tint = if (user.isBlocked) AdminColors.Emerald else AdminColors.Danger,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text(
                            text = if (user.isBlocked) "Unblock" else "Block",
                            color = if (user.isBlocked) AdminColors.Emerald else AdminColors.Danger,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
            }
        }
    }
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
        containerColor = AdminColors.Surface,
        title = { Text("Edit ${user.name} Balance", color = AdminColors.TextPrimary, fontWeight = FontWeight.Bold) },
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
                colors = ButtonDefaults.buttonColors(containerColor = AdminColors.Emerald, contentColor = Color.White),
            ) { Text("Update", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = AdminColors.TextSecondary) }
        },
    )
}

@Composable
fun AdminMoneyRequestsScreen(
    requests: List<AdminRequestEntity>,
    type: String,
    onApprove: (AdminRequestEntity) -> Unit,
    onReject: (AdminRequestEntity) -> Unit,
    modifier: Modifier = Modifier,
    requestDetails: Map<Long, FsWalletRequest> = emptyMap(),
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
            shape = RoundedCornerShape(16.dp),
            color = AdminColors.Surface,
            border = BorderStroke(1.dp, if (type == "ADD_MONEY") AdminColors.BlueBorder else AdminColors.AmberBorder),
            shadowElevation = 1.dp,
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
                        color = AdminColors.TextPrimary,
                    )
                    Text(
                        text = "$pendingCount Pending review",
                        style = MaterialTheme.typography.labelSmall,
                        color = AdminColors.TextSecondary,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Approved Total", style = MaterialTheme.typography.labelSmall, color = AdminColors.TextMuted)
                    Text(
                        text = CurrencyFormatter.formatRupees(approvedTotal),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black, fontFeatureSettings = "tnum"),
                        color = AdminColors.Amber,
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
                        containerColor = AdminColors.Surface,
                        selectedContainerColor = AdminColors.AmberSoft,
                        selectedLabelColor = AdminColors.Amber,
                        labelColor = AdminColors.TextSecondary,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = statusFilter == tab,
                        borderColor = AdminColors.Border,
                        selectedBorderColor = AdminColors.AmberBorder,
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
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AdminColors.Surface,
                    border = BorderStroke(1.dp, AdminColors.Border),
                ) {
                    Text(
                        text = "No real-time requests in this filter.",
                        color = AdminColors.TextMuted,
                        modifier = Modifier.padding(20.dp),
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(typedRequests, key = { it.id }) { req ->
                    val statusColor = when (req.status) {
                        "APPROVED" -> AdminColors.Emerald
                        "REJECTED" -> AdminColors.Danger
                        else -> AdminColors.Amber
                    }
                    val statusSoft = when (req.status) {
                        "APPROVED" -> AdminColors.EmeraldSoft
                        "REJECTED" -> AdminColors.DangerSoft
                        else -> AdminColors.AmberSoft
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = AdminColors.Surface,
                        border = BorderStroke(1.dp, AdminColors.Border),
                        shadowElevation = 2.dp,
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
                                    Text(req.userName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AdminColors.TextPrimary)
                                    Text(
                                        text = CurrencyFormatter.formatTime(req.createdAt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AdminColors.TextMuted,
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = CurrencyFormatter.formatRupees(req.amount),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black, fontFeatureSettings = "tnum"),
                                        color = AdminColors.Amber,
                                    )
                                    GameTagChip(req.status, statusColor, statusSoft)
                                }
                            }
                            if (req.note.isNotBlank()) {
                                Text(req.note, style = MaterialTheme.typography.bodySmall, color = AdminColors.TextSecondary)
                            }
                            val proof = requestDetails[req.id]
                            if (proof != null && (proof.utrNumber.isNotBlank() || proof.proofImageData.isNotBlank())) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    color = AdminColors.BlueSoft,
                                    border = BorderStroke(1.dp, AdminColors.BlueBorder),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        if (proof.utrNumber.isNotBlank()) {
                                            Text(
                                                text = "UTR / Txn ID: ${proof.utrNumber}",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                                color = AdminColors.Blue,
                                            )
                                        }
                                        if (proof.dateTime.isNotBlank()) {
                                            Text(
                                                text = "Time: ${proof.dateTime}${if (proof.mobileVerified) "  •  Mobile Verified" else ""}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = AdminColors.TextSecondary,
                                            )
                                        }
                                        if (proof.proofImageData.startsWith("data:image/", ignoreCase = true)) {
                                            val imgBytes = remember(proof.proofImageData) {
                                                GameImageCodec.decodeDataUri(proof.proofImageData)
                                            }
                                            if (imgBytes != null) {
                                                AsyncImage(
                                                    model = imgBytes,
                                                    contentDescription = "User payment proof screenshot",
                                                    contentScale = ContentScale.Fit,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(140.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(Color.White),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            if (req.status == "PENDING") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Button(
                                        onClick = { onApprove(req) },
                                        colors = ButtonDefaults.buttonColors(containerColor = AdminColors.Emerald, contentColor = Color.White),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("approve_req_${req.id}"),
                                    ) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.size(4.dp))
                                        Text("Approve", fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = { onReject(req) },
                                        border = BorderStroke(1.dp, AdminColors.DangerBorder),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("reject_req_${req.id}"),
                                    ) {
                                        Icon(Icons.Rounded.Close, contentDescription = null, tint = AdminColors.Danger, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.size(4.dp))
                                        Text("Reject", color = AdminColors.Danger, fontWeight = FontWeight.Bold)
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
    sliderImageUrls: Map<Long, String>,
    onAddSliderClick: () -> Unit,
    onToggleSlider: (AdminSliderEntity) -> Unit,
    onDeleteSlider: (AdminSliderEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Lobby Sliders & Ticker",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = AdminColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text("${sliders.count { it.isActive }} active banners", style = MaterialTheme.typography.labelSmall, color = AdminColors.TextSecondary)
            }
            Button(
                onClick = onAddSliderClick,
                colors = ButtonDefaults.buttonColors(containerColor = AdminColors.Emerald, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("add_slider_button"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(4.dp))
                Text("Add Slider", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
        }

        if (sliders.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Surface(shape = RoundedCornerShape(16.dp), color = AdminColors.Surface, border = BorderStroke(1.dp, AdminColors.Border)) {
                    Text(
                        "No sliders in Firestore yet. Tap + Add Slider to pick a banner image & auto-slide it live in the User app.",
                        color = AdminColors.TextMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(20.dp),
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(sliders, key = { it.id }) { slider ->
                    val rawImage = sliderImageUrls[slider.id].orEmpty().trim()
                    val imageModel = remember(rawImage) {
                        when {
                            rawImage.isEmpty() -> null
                            rawImage.startsWith("data:image/", ignoreCase = true) -> GameImageCodec.decodeDataUri(rawImage)
                            else -> rawImage
                        }
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = AdminColors.Surface,
                        border = BorderStroke(1.dp, if (slider.isActive) AdminColors.EmeraldBorder else AdminColors.Border),
                        shadowElevation = 2.dp,
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (imageModel != null) {
                                AsyncImage(
                                    model = imageModel,
                                    contentDescription = slider.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(16f / 7.2f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(AdminColors.SurfaceAlt),
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                if (imageModel == null) {
                                    Icon(
                                        Icons.Rounded.ViewCarousel,
                                        contentDescription = "Slider banner",
                                        tint = if (slider.isActive) AdminColors.Emerald else AdminColors.TextMuted,
                                    )
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(slider.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AdminColors.TextPrimary)
                                    Text(slider.message, style = MaterialTheme.typography.bodySmall, color = AdminColors.TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                                Switch(checked = slider.isActive, onCheckedChange = { onToggleSlider(slider) }, colors = adminSwitchColors())
                                IconButton(onClick = { onDeleteSlider(slider) }, modifier = Modifier.testTag("delete_slider_${slider.id}")) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete slider", tint = AdminColors.Danger)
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
                color = AdminColors.Surface,
                border = BorderStroke(1.dp, AdminColors.Border),
                shadowElevation = 2.dp,
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("Support Contact Details", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AdminColors.TextPrimary)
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
                        colors = ButtonDefaults.buttonColors(containerColor = AdminColors.Emerald, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_contact_button"),
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Save Support Info", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Text(
                text = "Chat Requests (${chats.count { it.status == "OPEN" }} Open)",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = AdminColors.TextPrimary,
            )
        }

        if (chats.isEmpty()) {
            item {
                Surface(shape = RoundedCornerShape(16.dp), color = AdminColors.Surface, border = BorderStroke(1.dp, AdminColors.Border), modifier = Modifier.fillMaxWidth()) {
                    Text("No support chat requests in Firestore yet.", color = AdminColors.TextMuted, modifier = Modifier.padding(16.dp))
                }
            }
        } else {
            items(chats, key = { it.id }) { chat ->
                val open = chat.status == "OPEN"
                val accent = if (open) AdminColors.Purple else AdminColors.Emerald
                val softBg = if (open) AdminColors.PurpleSoft else AdminColors.EmeraldSoft
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = AdminColors.Surface,
                    border = BorderStroke(1.dp, AdminColors.Border),
                    shadowElevation = 1.dp,
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                                Text(chat.userName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AdminColors.TextPrimary)
                            }
                            GameTagChip(chat.status, accent, softBg)
                        }
                        Text(chat.message, style = MaterialTheme.typography.bodyMedium, color = AdminColors.TextSecondary)
                        if (chat.reply.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = AdminColors.EmeraldSoft,
                                border = BorderStroke(0.8.dp, AdminColors.EmeraldBorder),
                            ) {
                                Text(
                                    text = "Reply: ${chat.reply}",
                                    modifier = Modifier.padding(8.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AdminColors.Emerald,
                                )
                            }
                        }
                        if (open) {
                            Button(
                                onClick = { replyingChat = chat },
                                colors = ButtonDefaults.buttonColors(containerColor = AdminColors.Purple, contentColor = Color.White),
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
        }
        item { Spacer(modifier = Modifier.height(12.dp)) }
    }

    replyingChat?.let { chat ->
        var replyText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { replyingChat = null },
            containerColor = AdminColors.Surface,
            title = { Text("Reply to ${chat.userName}", color = AdminColors.TextPrimary, fontWeight = FontWeight.Bold) },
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
                    colors = ButtonDefaults.buttonColors(containerColor = AdminColors.Emerald, contentColor = Color.White),
                ) { Text("Send", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { replyingChat = null }) { Text("Cancel", color = AdminColors.TextSecondary) }
            },
        )
    }
}
