package com.example.admin.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.admin.data.AdminConfigEntity
import com.example.admin.data.AdminPromoEntity
import com.example.admin.data.AdminVipEntity
import com.example.ui.theme.CoralError
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MidnightBgBottom
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.util.CurrencyFormatter

@Composable
fun AdminAppSettingScreen(
    config: AdminConfigEntity,
    onSaveConfig: (AdminConfigEntity, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var maintenance by remember(config.maintenanceMode) { mutableStateOf(config.maintenanceMode) }
    var signupBonus by remember(config.signupBonus) { mutableStateOf(config.signupBonus.toString()) }
    var minDeposit by remember(config.minDeposit) { mutableStateOf(config.minDeposit.toString()) }
    var minWithdrawal by remember(config.minWithdrawal) { mutableStateOf(config.minWithdrawal.toString()) }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = SurfaceCardElevated,
            border = BorderStroke(1.dp, if (maintenance) CoralError.copy(alpha = 0.6f) else EmeraldAccent.copy(alpha = 0.45f)),
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Maintenance Mode", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                    Text(
                        text = if (maintenance) "Users see maintenance notice" else "App is open for all players",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (maintenance) CoralError else EmeraldAccent,
                    )
                }
                Switch(
                    checked = maintenance,
                    onCheckedChange = { maintenance = it },
                    colors = adminSwitchColors(),
                    modifier = Modifier.testTag("maintenance_switch"),
                )
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = SurfaceCardElevated,
            border = BorderStroke(1.dp, SurfaceBorder),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("Wallet & Bonus Rules", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = GoldBright)
                OutlinedTextField(
                    value = signupBonus,
                    onValueChange = { signupBonus = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Signup Bonus (₹)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = adminTextFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = minDeposit,
                    onValueChange = { minDeposit = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Minimum Deposit (₹)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = adminTextFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = minWithdrawal,
                    onValueChange = { minWithdrawal = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Minimum Withdrawal (₹)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = adminTextFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )

                Button(
                    onClick = {
                        onSaveConfig(
                            config.copy(
                                maintenanceMode = maintenance,
                                signupBonus = signupBonus.toLongOrNull() ?: config.signupBonus,
                                minDeposit = minDeposit.toLongOrNull() ?: config.minDeposit,
                                minWithdrawal = minWithdrawal.toLongOrNull() ?: config.minWithdrawal,
                            ),
                            "App settings saved",
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MidnightBgBottom),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("save_app_settings_button"),
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Save App Settings", fontWeight = FontWeight.Black)
                }
            }
        }

        // Honest Firebase / local DB status card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = SurfaceCard,
            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f)),
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Icon(Icons.Rounded.CloudOff, contentDescription = "Local mode", tint = GoldBright)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Database Mode: Local Room DB", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = GoldBright)
                    Text(
                        text = "User app (com.spinindiaspin.gkgame) is connected to Firebase project spin-e81bc. This Admin module currently uses local Room DB; add com.spinindiaspin.admin.gkgame in Firebase Console (spin-e81bc) to enable cloud Firestore sync for the standalone Admin APK.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }
        }
    }
}

@Composable
fun AdminAppUpdateScreen(
    config: AdminConfigEntity,
    onSaveConfig: (AdminConfigEntity, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var versionCode by remember(config.latestVersionCode) { mutableStateOf(config.latestVersionCode.toString()) }
    var versionName by remember(config.latestVersionName) { mutableStateOf(config.latestVersionName) }
    var forceUpdate by remember(config.forceUpdate) { mutableStateOf(config.forceUpdate) }
    var updateUrl by remember(config.updateUrl) { mutableStateOf(config.updateUrl) }
    var updateNotes by remember(config.updateNotes) { mutableStateOf(config.updateNotes) }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = SurfaceCardElevated,
            border = BorderStroke(1.dp, SurfaceBorder),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("Release Configuration", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = GoldBright)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = versionCode,
                        onValueChange = { versionCode = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Version Code") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = adminTextFieldColors(),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = versionName,
                        onValueChange = { versionName = it },
                        label = { Text("Version Name") },
                        singleLine = true,
                        colors = adminTextFieldColors(),
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Force Update", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text("Block older versions until updated", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    Switch(checked = forceUpdate, onCheckedChange = { forceUpdate = it }, colors = adminSwitchColors())
                }

                OutlinedTextField(
                    value = updateUrl,
                    onValueChange = { updateUrl = it },
                    label = { Text("Update Download URL") },
                    singleLine = true,
                    colors = adminTextFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = updateNotes,
                    onValueChange = { updateNotes = it },
                    label = { Text("Changelog / Release Notes") },
                    minLines = 3,
                    colors = adminTextFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )

                Button(
                    onClick = {
                        onSaveConfig(
                            config.copy(
                                latestVersionCode = versionCode.toIntOrNull() ?: config.latestVersionCode,
                                latestVersionName = versionName.trim().ifBlank { config.latestVersionName },
                                forceUpdate = forceUpdate,
                                updateUrl = updateUrl.trim(),
                                updateNotes = updateNotes.trim(),
                            ),
                            "App update config saved",
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MidnightBgBottom),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("save_app_update_button"),
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Save Update Config", fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@Composable
fun AdminVipScreen(
    tiers: List<AdminVipEntity>,
    onUpdateTier: (AdminVipEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    var editingTier by remember { mutableStateOf<AdminVipEntity?>(null) }

    LazyColumn(
        modifier = modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text("VIP Tiers & Daily Bonus", style = MaterialTheme.typography.titleLarge, color = GoldBright)
        }
        items(tiers, key = { it.level }) { tier ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SurfaceCardElevated,
                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f)),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = tier.title, tint = GoldBright, modifier = Modifier.size(28.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("VIP ${tier.level} • ${tier.title}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                        Text(
                            text = "Min Points: ${tier.minPoints}  |  Daily Bonus: ${CurrencyFormatter.formatRupees(tier.dailyBonus)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                    }
                    OutlinedButton(
                        onClick = { editingTier = tier },
                        border = BorderStroke(1.dp, CyanGlow.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("edit_vip_${tier.level}"),
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, tint = CyanGlow, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Edit", color = CyanGlow)
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(12.dp)) }
    }

    editingTier?.let { tier ->
        var minPoints by remember { mutableStateOf(tier.minPoints.toString()) }
        var dailyBonus by remember { mutableStateOf(tier.dailyBonus.toString()) }
        AlertDialog(
            onDismissRequest = { editingTier = null },
            containerColor = SurfaceCard,
            title = { Text("Edit VIP ${tier.level}", color = GoldBright, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = minPoints,
                        onValueChange = { minPoints = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Min Points Required") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = adminTextFieldColors(),
                    )
                    OutlinedTextField(
                        value = dailyBonus,
                        onValueChange = { dailyBonus = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Daily Bonus (₹)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = adminTextFieldColors(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateTier(
                            tier.copy(
                                minPoints = minPoints.toLongOrNull() ?: tier.minPoints,
                                dailyBonus = dailyBonus.toLongOrNull() ?: tier.dailyBonus,
                            ),
                        )
                        editingTier = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MidnightBgBottom),
                ) { Text("Save", fontWeight = FontWeight.Black) }
            },
            dismissButton = {
                TextButton(onClick = { editingTier = null }) { Text("Cancel", color = TextSecondary) }
            },
        )
    }
}

@Composable
fun AdminPromoCodeScreen(
    promos: List<AdminPromoEntity>,
    onAddPromo: (String, Long, Int) -> Unit,
    onTogglePromo: (AdminPromoEntity) -> Unit,
    onDeletePromo: (AdminPromoEntity) -> Unit,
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
                Text("Promo Codes", style = MaterialTheme.typography.titleLarge, color = GoldBright)
                Text("${promos.count { it.isActive }} active codes", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
            Button(
                onClick = { showAddDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MidnightBgBottom),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("add_promo_button"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(4.dp))
                Text("New Code", fontWeight = FontWeight.Black)
            }
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f),
        ) {
            items(promos, key = { it.id }) { promo ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceCardElevated,
                    border = BorderStroke(1.dp, if (promo.isActive) EmeraldAccent.copy(alpha = 0.5f) else SurfaceBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Rounded.LocalOffer, contentDescription = promo.code, tint = if (promo.isActive) GoldBright else TextMuted)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(promo.code, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black), color = TextPrimary)
                            Text(
                                text = "Bonus: ${CurrencyFormatter.formatRupees(promo.bonusAmount)}  •  Used ${promo.usedCount}/${promo.usageLimit}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                            )
                        }
                        Switch(checked = promo.isActive, onCheckedChange = { onTogglePromo(promo) }, colors = adminSwitchColors())
                        IconButton(onClick = { onDeletePromo(promo) }, modifier = Modifier.testTag("delete_promo_${promo.id}")) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete promo", tint = CoralError)
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    if (showAddDialog) {
        var code by remember { mutableStateOf("") }
        var bonus by remember { mutableStateOf("100") }
        var limit by remember { mutableStateOf("100") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = SurfaceCard,
            title = { Text("Create Promo Code", color = GoldBright, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = code, onValueChange = { code = it.uppercase() }, label = { Text("Code (e.g. SPIN500)") }, singleLine = true, colors = adminTextFieldColors())
                    OutlinedTextField(
                        value = bonus,
                        onValueChange = { bonus = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Bonus Amount (₹)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = adminTextFieldColors(),
                    )
                    OutlinedTextField(
                        value = limit,
                        onValueChange = { limit = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Usage Limit") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = adminTextFieldColors(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (code.isNotBlank()) {
                            onAddPromo(code, bonus.toLongOrNull() ?: 50L, limit.toIntOrNull() ?: 50)
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = MidnightBgBottom),
                ) { Text("Create", fontWeight = FontWeight.Black) }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel", color = TextSecondary) }
            },
        )
    }
}
