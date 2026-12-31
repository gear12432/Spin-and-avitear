package com.example.admin.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.sp
import com.example.firebase.FsSpinGameSetting
import com.example.firebase.FsSpinWheelItem
import java.util.Locale

private val SpinPresetColors: List<Pair<String, String>> = listOf(
    "Red" to "#EF4444",
    "Green" to "#16A34A",
    "Blue" to "#2563EB",
    "Gold" to "#F59E0B",
    "Purple" to "#8B5CF6",
    "Pink" to "#EC4899",
    "Orange" to "#F97316",
    "Teal" to "#14B8A6",
    "Indigo" to "#4F46E5",
    "Dark" to "#1E293B",
)

internal fun resolveSpinColorHex(input: String): String {
    val clean = input.trim()
    if (clean.startsWith("#") && (clean.length == 7 || clean.length == 9)) return clean.uppercase(Locale.US)
    val hexMatch = Regex("^[0-9a-fA-F]{6}$").matchEntire(clean)
    if (hexMatch != null) return "#${clean.uppercase(Locale.US)}"
    return SpinPresetColors.firstOrNull { it.first.equals(clean, ignoreCase = true) }?.second
        ?: when {
            clean.contains("red", ignoreCase = true) -> "#EF4444"
            clean.contains("green", ignoreCase = true) -> "#16A34A"
            clean.contains("blue", ignoreCase = true) -> "#2563EB"
            clean.contains("yellow", ignoreCase = true) || clean.contains("gold", ignoreCase = true) -> "#F59E0B"
            clean.contains("purple", ignoreCase = true) || clean.contains("violet", ignoreCase = true) -> "#8B5CF6"
            clean.contains("pink", ignoreCase = true) -> "#EC4899"
            clean.contains("orange", ignoreCase = true) -> "#F97316"
            clean.contains("teal", ignoreCase = true) || clean.contains("cyan", ignoreCase = true) -> "#14B8A6"
            clean.contains("black", ignoreCase = true) || clean.contains("dark", ignoreCase = true) -> "#1E293B"
            clean.contains("white", ignoreCase = true) -> "#FFFFFF"
            else -> "#2563EB"
        }
}

internal fun parseColorSafe(hex: String, fallback: Color = Color(0xFF2563EB)): Color = runCatching {
    Color(android.graphics.Color.parseColor(hex.trim()))
}.getOrDefault(fallback)

@Composable
fun AdminSpinGameScreen(
    items: List<FsSpinWheelItem>,
    onAddItem: (number: Int, colorName: String, colorHex: String) -> Unit,
    onUpdateItem: (item: FsSpinWheelItem, number: Int, colorName: String, colorHex: String) -> Unit,
    onDeleteItem: (FsSpinWheelItem) -> Unit,
    onShowError: (String) -> Unit,
    spinGameSetting: FsSpinGameSetting = FsSpinGameSetting(),
    onSaveSpinGameSetting: (mode: String, randomMin: Int, randomMax: Int) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier,
) {
    var showGameSettingScreen by remember { mutableStateOf(false) }

    if (showGameSettingScreen) {
        AdminSpinGameSettingScreen(
            items = items,
            setting = spinGameSetting,
            onSaveSetting = onSaveSpinGameSetting,
            onShowError = onShowError,
            onBack = { showGameSettingScreen = false },
            modifier = modifier,
        )
        return
    }

    var numberInput by remember { mutableStateOf("") }
    var colorInput by remember { mutableStateOf("Red") }
    var editingItem by remember { mutableStateOf<FsSpinWheelItem?>(null) }
    var showColorMenu by remember { mutableStateOf(false) }

    val previewHex = remember(colorInput) { resolveSpinColorHex(colorInput) }
    val previewColor = remember(previewHex) { parseColorSafe(previewHex) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AdminColors.Background)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Game Setting button directly below header
        Surface(
            onClick = { showGameSettingScreen = true },
            shape = RoundedCornerShape(14.dp),
            color = AdminColors.Blue,
            shadowElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("spin_game_setting_button"),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Game Setting",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "Game Setting",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                        ),
                        color = Color.White,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White.copy(alpha = 0.22f),
                ) {
                    Text(
                        text = "${spinGameSetting.mode} • ${spinGameSetting.randomMin}-${spinGameSetting.randomMax}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
        }
        // Single-line row directly under header matching user's exact wireframe:
        // [ Number input box ] [ Color input box + swatch picker ] [ Save / Update button ]
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = AdminColors.Surface,
            border = BorderStroke(
                1.2.dp,
                if (editingItem != null) AdminColors.BlueBorder else AdminColors.EmeraldBorder,
            ),
            shadowElevation = 2.dp,
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Number input box
                    OutlinedTextField(
                        value = numberInput,
                        onValueChange = { raw -> numberInput = raw.filter { it.isDigit() }.take(4) },
                        label = { Text("Number", maxLines = 1, fontSize = 12.sp) },
                        placeholder = { Text("1-9", fontSize = 12.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = adminTextFieldColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(0.95f)
                            .testTag("spin_number_input"),
                    )

                    // Color input box with tap-to-pick swatch dot
                    Box(modifier = Modifier.weight(1.25f)) {
                        OutlinedTextField(
                            value = colorInput,
                            onValueChange = { colorInput = it.take(30) },
                            label = { Text("Color", maxLines = 1, fontSize = 12.sp) },
                            placeholder = { Text("Red / #hex", fontSize = 12.sp) },
                            singleLine = true,
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(previewColor)
                                        .border(1.5.dp, AdminColors.BorderStrong, CircleShape)
                                        .clickable { showColorMenu = true },
                                )
                            },
                            colors = adminTextFieldColors(),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("spin_color_input"),
                        )

                        DropdownMenu(
                            expanded = showColorMenu,
                            onDismissRequest = { showColorMenu = false },
                        ) {
                            SpinPresetColors.forEach { (name, hex) ->
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(18.dp)
                                                    .clip(CircleShape)
                                                    .background(parseColorSafe(hex))
                                                    .border(1.dp, AdminColors.BorderStrong, CircleShape),
                                            )
                                            Text("$name ($hex)", fontWeight = FontWeight.SemiBold)
                                        }
                                    },
                                    onClick = {
                                        colorInput = name
                                        showColorMenu = false
                                    },
                                )
                            }
                        }
                    }

                    // Save / Update button on the same single line
                    Button(
                        onClick = {
                            val num = numberInput.toIntOrNull()
                            if (num == null || num < 0 || num > 9999) {
                                onShowError("Enter a valid number (0–9999)")
                                return@Button
                            }
                            val cleanColorName = colorInput.trim().ifBlank { "Red" }
                            val hex = resolveSpinColorHex(cleanColorName)
                            val targetEdit = editingItem
                            if (targetEdit != null) {
                                onUpdateItem(targetEdit, num, cleanColorName, hex)
                                editingItem = null
                            } else {
                                onAddItem(num, cleanColorName, hex)
                            }
                            numberInput = ""
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (editingItem != null) AdminColors.Blue else AdminColors.Emerald,
                            contentColor = Color.White,
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("spin_save_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Save,
                            contentDescription = if (editingItem != null) "Update item" else "Save item",
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (editingItem != null) "Update" else "Save",
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            maxLines = 1,
                        )
                    }
                }

                if (editingItem != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Editing #${editingItem?.number} (${editingItem?.colorName})",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = AdminColors.Blue,
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable {
                                    editingItem = null
                                    numberInput = ""
                                }
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Cancel edit", tint = AdminColors.Danger, modifier = Modifier.size(14.dp))
                            Text("Cancel", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = AdminColors.Danger)
                        }
                    }
                }
            }
        }

        // Real-time ListView below the single-line input row
        if (items.isEmpty()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                shape = RoundedCornerShape(16.dp),
                color = AdminColors.Surface,
                border = BorderStroke(1.dp, AdminColors.Border),
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(AdminColors.BlueSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Casino, contentDescription = null, tint = AdminColors.Blue, modifier = Modifier.size(26.dp))
                    }
                    Text(
                        text = "No Spin Numbers Added Yet",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = AdminColors.TextPrimary,
                    )
                    Text(
                        text = "Enter a Number and Color above and tap Save. Every item syncs live to the User app Spin Wheel.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AdminColors.TextSecondary,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("spin_items_listview"),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 18.dp),
            ) {
                items(items, key = { it.id.ifBlank { "${it.sortOrder}_${it.number}_${it.colorHex}" } }) { item ->
                    val rowColor = parseColorSafe(item.colorHex)
                    val isBeingEdited = editingItem?.id == item.id && item.id.isNotBlank()
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("spin_item_row_${item.number}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (isBeingEdited) AdminColors.BlueSoft else AdminColors.Surface,
                        border = BorderStroke(
                            1.2.dp,
                            if (isBeingEdited) AdminColors.Blue else AdminColors.Border,
                        ),
                        shadowElevation = 2.dp,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            // Color swatch circle displaying the saved number
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(rowColor)
                                    .border(2.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "${item.number}",
                                    color = if (rowColor.red * 0.299f + rowColor.green * 0.587f + rowColor.blue * 0.114f > 0.65f) {
                                        Color(0xFF0F172A)
                                    } else Color.White,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp,
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = "Number: ${item.number}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                    color = AdminColors.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    GameTagChip(
                                        text = item.colorName,
                                        accent = rowColor,
                                        softBg = rowColor.copy(alpha = 0.12f),
                                    )
                                    Text(
                                        text = item.colorHex.uppercase(Locale.US),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AdminColors.TextMuted,
                                    )
                                }
                            }

                            // Edit button (loads row into top single-line input row for update)
                            IconButton(
                                onClick = {
                                    editingItem = item
                                    numberInput = item.number.toString()
                                    colorInput = item.colorName
                                },
                                modifier = Modifier.testTag("spin_edit_${item.number}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Edit ${item.number}",
                                    tint = AdminColors.Blue,
                                    modifier = Modifier.size(21.dp),
                                )
                            }

                            // Delete button
                            IconButton(
                                onClick = {
                                    if (editingItem?.id == item.id) {
                                        editingItem = null
                                        numberInput = ""
                                    }
                                    onDeleteItem(item)
                                },
                                modifier = Modifier.testTag("spin_delete_${item.number}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = "Delete ${item.number}",
                                    tint = AdminColors.Danger,
                                    modifier = Modifier.size(21.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
