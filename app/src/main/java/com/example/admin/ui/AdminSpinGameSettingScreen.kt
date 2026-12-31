package com.example.admin.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firebase.FsSpinGameSetting
import com.example.firebase.FsSpinWheelItem

private val DefaultFallbackSpinItems = listOf(
    FsSpinWheelItem(id = "d1", number = 1, colorName = "Red", colorHex = "#EF4444"),
    FsSpinWheelItem(id = "d2", number = 2, colorName = "Orange", colorHex = "#F97316"),
    FsSpinWheelItem(id = "d3", number = 3, colorName = "Gold", colorHex = "#F59E0B"),
    FsSpinWheelItem(id = "d4", number = 4, colorName = "Green", colorHex = "#16A34A"),
    FsSpinWheelItem(id = "d5", number = 5, colorName = "Teal", colorHex = "#14B8A6"),
    FsSpinWheelItem(id = "d6", number = 6, colorName = "Blue", colorHex = "#2563EB"),
    FsSpinWheelItem(id = "d7", number = 7, colorName = "Indigo", colorHex = "#4F46E5"),
    FsSpinWheelItem(id = "d8", number = 8, colorName = "Purple", colorHex = "#8B5CF6"),
    FsSpinWheelItem(id = "d9", number = 9, colorName = "Pink", colorHex = "#EC4899"),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminSpinGameSettingScreen(
    items: List<FsSpinWheelItem>,
    setting: FsSpinGameSetting,
    onSaveSetting: (mode: String, randomMin: Int, randomMax: Int) -> Unit,
    onShowError: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    var isAutoMode by remember { mutableStateOf(setting.isAuto) }
    var randomMinInput by remember { mutableStateOf(setting.randomMin.toString()) }
    var randomMaxInput by remember { mutableStateOf(setting.randomMax.toString()) }

    // Keep fields synced whenever a fresh remote setting update arrives from Firestore
    LaunchedEffect(setting.mode, setting.randomMin, setting.randomMax, setting.updatedAtMillis) {
        isAutoMode = setting.isAuto
        randomMinInput = setting.randomMin.toString()
        randomMaxInput = setting.randomMax.toString()
    }

    val displayItems = remember(items) {
        if (items.isNotEmpty()) items else DefaultFallbackSpinItems
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AdminColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Sub-screen Header with Back Arrow
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = AdminColors.Surface,
            border = BorderStroke(1.dp, AdminColors.Border),
            shadowElevation = 2.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("spin_setting_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = AdminColors.TextPrimary,
                        )
                    }
                    Column {
                        Text(
                            text = "Spin Game Setting",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                            ),
                            color = AdminColors.TextPrimary,
                        )
                        Text(
                            text = "Live Cloud Firestore Sync",
                            style = MaterialTheme.typography.labelSmall,
                            color = AdminColors.TextSecondary,
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (isAutoMode) AdminColors.EmeraldSoft else AdminColors.BlueSoft,
                    border = BorderStroke(1.dp, if (isAutoMode) AdminColors.EmeraldBorder else AdminColors.BlueBorder),
                    modifier = Modifier.padding(end = 8.dp),
                ) {
                    Text(
                        text = if (isAutoMode) "AUTO" else "MANUAL",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.6.sp,
                        ),
                        color = if (isAutoMode) AdminColors.Emerald else AdminColors.Blue,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }
            }
        }

        // Manual / Auto Mode Switch Card (Default: MANUAL)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = AdminColors.Surface,
            border = BorderStroke(
                1.2.dp,
                if (isAutoMode) AdminColors.EmeraldBorder else AdminColors.BlueBorder,
            ),
            shadowElevation = 2.dp,
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (isAutoMode) AdminColors.EmeraldSoft else AdminColors.BlueSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (isAutoMode) Icons.Rounded.AutoMode else Icons.Rounded.Tune,
                                contentDescription = null,
                                tint = if (isAutoMode) AdminColors.Emerald else AdminColors.Blue,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Column {
                            Text(
                                text = "Game Mode",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                color = AdminColors.TextPrimary,
                            )
                            Text(
                                text = if (isAutoMode) "Auto: 80% Loss / 20% Win" else "Manual: Target Random Values",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (isAutoMode) AdminColors.Emerald else AdminColors.Blue,
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = if (isAutoMode) "AUTO" else "MANUAL",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                            color = AdminColors.TextPrimary,
                        )
                        Switch(
                            checked = isAutoMode,
                            onCheckedChange = { isAutoMode = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = AdminColors.Emerald,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = AdminColors.Blue,
                            ),
                            modifier = Modifier.testTag("spin_setting_mode_switch"),
                        )
                    }
                }

                // Quick mode selection chips for clarity
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ModeSelectChip(
                        label = "MANUAL",
                        selected = !isAutoMode,
                        accent = AdminColors.Blue,
                        softBg = AdminColors.BlueSoft,
                        onClick = { isAutoMode = false },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("spin_setting_manual_chip"),
                    )
                    ModeSelectChip(
                        label = "AUTO",
                        selected = isAutoMode,
                        accent = AdminColors.Emerald,
                        softBg = AdminColors.EmeraldSoft,
                        onClick = { isAutoMode = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("spin_setting_auto_chip"),
                    )
                }
            }
        }

        // All Spin Wheel Values displayed in colored boxes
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Casino,
                        contentDescription = null,
                        tint = AdminColors.Blue,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "Spin Wheel Values (${displayItems.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        color = AdminColors.TextPrimary,
                    )
                }
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    displayItems.forEach { item ->
                        val bg = parseColorSafe(item.colorHex)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = bg,
                            border = BorderStroke(1.2.dp, Color.Black.copy(alpha = 0.14f)),
                            shadowElevation = 2.dp,
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "${item.number}×",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        fontSize = 18.sp,
                                    ),
                                    color = Color.White,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Two Random Value Input Boxes (default 0 and 3) + Save Button
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = AdminColors.Surface,
            border = BorderStroke(1.dp, AdminColors.Border),
            shadowElevation = 2.dp,
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Random Value Range",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                    color = AdminColors.TextPrimary,
                )
                Text(
                    text = "Enter two numbers (default 0 and 3). Manual mode targets these values; Auto mode allows wins within this range under the 80/20 economy.",
                    style = MaterialTheme.typography.bodySmall,
                    color = AdminColors.TextSecondary,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = randomMinInput,
                        onValueChange = { raw -> randomMinInput = raw.filter { it.isDigit() }.take(4) },
                        label = { Text("Random Value 1", maxLines = 1) },
                        placeholder = { Text("0") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = adminTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("spin_setting_min_input"),
                    )

                    OutlinedTextField(
                        value = randomMaxInput,
                        onValueChange = { raw -> randomMaxInput = raw.filter { it.isDigit() }.take(4) },
                        label = { Text("Random Value 2", maxLines = 1) },
                        placeholder = { Text("3") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = adminTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("spin_setting_max_input"),
                    )
                }

                Button(
                    onClick = {
                        val minVal = randomMinInput.toIntOrNull()
                        val maxVal = randomMaxInput.toIntOrNull()
                        if (minVal == null || maxVal == null) {
                            onShowError("Enter both Random Value numbers (0–9999)")
                            return@Button
                        }
                        if (minVal !in 0..9999 || maxVal !in 0..9999) {
                            onShowError("Values must be between 0 and 9999")
                            return@Button
                        }
                        val safeMin = minOf(minVal, maxVal)
                        val safeMax = maxOf(minVal, maxVal)
                        randomMinInput = safeMin.toString()
                        randomMaxInput = safeMax.toString()
                        onSaveSetting(
                            if (isAutoMode) "AUTO" else "MANUAL",
                            safeMin,
                            safeMax,
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AdminColors.Emerald,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("spin_setting_save_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Save,
                        contentDescription = "Save Settings",
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Save Game Setting",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                        ),
                    )
                }
            }
        }

        // Economy Explanation Banner
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = AdminColors.EmeraldSoft,
            border = BorderStroke(1.dp, AdminColors.EmeraldBorder),
        ) {
            Text(
                text = "AUTO Mode Logic: Uses SecureRandom with 80% loss (0× or lowest slice) and 20% win within the saved Random range, capped at 20% cumulative user payout (80% Admin profit) so sustained play trends balances naturally toward ₹0.",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 16.sp,
                ),
                color = AdminColors.TextPrimary,
                textAlign = TextAlign.Start,
                modifier = Modifier.padding(12.dp),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun ModeSelectChip(
    label: String,
    selected: Boolean,
    accent: Color,
    softBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accent else softBg,
        border = BorderStroke(1.2.dp, accent),
        modifier = modifier.height(48.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.8.sp,
                ),
                color = if (selected) Color.White else accent,
            )
        }
    }
}
