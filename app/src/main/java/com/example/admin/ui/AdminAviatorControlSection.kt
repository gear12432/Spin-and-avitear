package com.example.admin.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firebase.AviatorSequenceParser
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.LaunchedEffect
import com.example.firebase.FsAviatorActiveBet
import com.example.firebase.FsAviatorControl
import com.example.firebase.FsAviatorLiveState
import com.example.firebase.ParsedAviatorSequence
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

private val StatusGreen = Color(0xFF16A34A)
private val StatusYellow = Color(0xFFEAB308)
private val StatusRed = Color(0xFFDC2626)

@Composable
internal fun AdminAviatorControlPanel(
    control: FsAviatorControl,
    liveState: FsAviatorLiveState?,
    activeBets: List<FsAviatorActiveBet>,
    onToggleAutoSmall: (Boolean) -> Unit,
    onAddManualCrash: (Double) -> Unit,
    onTriggerInstantCrash: () -> Unit,
    onClearManualCrash: () -> Unit,
    onSaveSequence: (csv: String, count: Int, fileName: String) -> Unit,
    onShowError: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var manualInput by remember { mutableStateOf("") }
    var isManuallyEditing by remember { mutableStateOf(false) }
    var pasteInput by remember { mutableStateOf("") }
    var showPasteEditor by remember { mutableStateOf(false) }
    var showValuesViewScreen by remember { mutableStateOf(false) }
    var pendingSequence by remember { mutableStateOf<ParsedAviatorSequence?>(null) }
    var isParsingFile by remember { mutableStateOf(false) }

    val activeOnlyBets = remember(activeBets) {
        activeBets.filter { (it.status == "ACTIVE" || it.status == "QUEUED") && it.betAmount > 0L }
            .sortedByDescending { it.betAmount }
    }
    val totalCustomerBet = remember(activeOnlyBets) {
        activeOnlyBets.sumOf { it.betAmount }
    }

    val liveStatus = liveState?.status?.uppercase() ?: "WAITING"
    val liveMult = liveState?.multiplier ?: 1.00
    val liveRound = liveState?.roundNumber ?: 0

    val fullSavedSequence = remember(control.sequenceCsv) {
        AviatorSequenceParser.parseCsv(control.sequenceCsv)
    }
    val savedPreviewValues = remember(fullSavedSequence) {
        fullSavedSequence.take(16)
    }

    // Real-time currently selected crash target (Manual override takes priority over Auto Small sequence)
    val realtimeSelectedNumber: Double? = remember(
        control.manualCrashOverride,
        control.autoSmallEnabled,
        fullSavedSequence,
        liveRound,
    ) {
        when {
            control.manualCrashOverride > 0.0 -> control.manualCrashOverride
            control.autoSmallEnabled && fullSavedSequence.isNotEmpty() -> {
                val idx = (liveRound - 1).coerceAtLeast(0) % fullSavedSequence.size
                fullSavedSequence[idx]
            }
            else -> null
        }
    }

    // Keep the input box auto-highlighted with the real-time selected number whenever Admin isn't typing manually
    LaunchedEffect(realtimeSelectedNumber, isManuallyEditing) {
        if (!isManuallyEditing) {
            manualInput = realtimeSelectedNumber?.let { String.format(Locale.US, "%.2f", it) }.orEmpty()
        }
    }

    // Zero-permission SAF document picker (.xlsx, .xls, .csv, .txt)
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            isParsingFile = true
            scope.launch {
                val res = withContext(Dispatchers.IO) {
                    AviatorSequenceParser.parseFromUri(context, uri)
                }
                isParsingFile = false
                if (res.isSuccess) {
                    pendingSequence = res.getOrThrow()
                } else {
                    onShowError(res.exceptionOrNull()?.localizedMessage ?: "Could not parse selected file.")
                }
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // 1. Header Sub-Row: Left = Live Control badge, Right = Total Customer Bet Amount
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                color = AdminColors.Surface,
                border = BorderStroke(1.dp, AdminColors.Border),
                shadowElevation = 1.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(AdminColors.BlueSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FlightTakeoff,
                            contentDescription = "Aviator live control",
                            tint = AdminColors.Blue,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "Aviator Live",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                            color = AdminColors.TextPrimary,
                            maxLines = 1,
                        )
                        Text(
                            text = "Round #$liveRound • ${String.format(Locale.US, "%.2fx", liveMult)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = AdminColors.Blue,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Right-side Total Customer Bet Amount box directly under header
            Surface(
                modifier = Modifier
                    .weight(1.15f)
                    .testTag("aviator_total_customer_bet_card"),
                shape = RoundedCornerShape(14.dp),
                color = AdminColors.EmeraldSoft,
                border = BorderStroke(1.5.dp, AdminColors.EmeraldBorder),
                shadowElevation = 2.dp,
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.People,
                            contentDescription = "Active customers",
                            tint = AdminColors.Emerald,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "Total Customer Bet (${activeOnlyBets.size})",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = AdminColors.Emerald,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = "₹${String.format(Locale.US, "%,d", totalCustomerBet)}",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = AdminColors.TextPrimary,
                        maxLines = 1,
                    )
                }
            }
        }

        // 2. Real-Time Game Running Status Card (Green / Yellow / Red Lights)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("aviator_running_status_lights_card"),
            shape = RoundedCornerShape(16.dp),
            color = AdminColors.Surface,
            border = BorderStroke(1.dp, AdminColors.Border),
            shadowElevation = 2.dp,
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Game Running Status",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        color = AdminColors.TextPrimary,
                    )
                    val badgeColor = when (liveStatus) {
                        "FLYING" -> StatusGreen
                        "CRASHED" -> StatusRed
                        else -> StatusYellow
                    }
                    val badgeLabel = when (liveStatus) {
                        "FLYING" -> "STARTED"
                        "CRASHED" -> "CRASHED"
                        else -> "PRESSING"
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = badgeColor.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.55f)),
                    ) {
                        Text(
                            text = badgeLabel,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                            color = badgeColor,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatusTrafficLight(
                        label = "START",
                        subLabel = "Flying",
                        activeColor = StatusGreen,
                        isActive = liveStatus == "FLYING",
                        modifier = Modifier.weight(1f),
                    )
                    StatusTrafficLight(
                        label = "PRESSING",
                        subLabel = "Waiting",
                        activeColor = StatusYellow,
                        isActive = liveStatus == "WAITING",
                        modifier = Modifier.weight(1f),
                    )
                    StatusTrafficLight(
                        label = "CRASH",
                        subLabel = "Flew Away",
                        activeColor = StatusRed,
                        isActive = liveStatus == "CRASHED",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // 3. Manual Crash Number Input + "Add" Button (Instant Real-Time Override)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = AdminColors.Surface,
            border = BorderStroke(1.2.dp, AdminColors.DangerBorder),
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
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(AdminColors.DangerSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = "Manual crash override",
                            tint = AdminColors.Danger,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Manual Crash Control",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            color = AdminColors.TextPrimary,
                        )
                        Text(
                            text = "Enter crash multiplier & tap Add to override live game",
                            style = MaterialTheme.typography.labelSmall,
                            color = AdminColors.TextSecondary,
                        )
                    }
                }

                if (control.manualCrashOverride > 0.0) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = AdminColors.DangerSoft,
                        border = BorderStroke(1.dp, AdminColors.DangerBorder),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Queued Crash: ${String.format(Locale.US, "%.2fx", control.manualCrashOverride)}  (#${control.manualCrashToken})",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                color = AdminColors.Danger,
                            )
                            TextButton(
                                onClick = onClearManualCrash,
                                modifier = Modifier.testTag("aviator_clear_manual_crash_button"),
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = AdminColors.Danger, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.size(4.dp))
                                Text("Clear", color = AdminColors.Danger, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val isHighlighted = realtimeSelectedNumber != null && !isManuallyEditing
                    OutlinedTextField(
                        value = manualInput,
                        onValueChange = {
                            isManuallyEditing = true
                            manualInput = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ':' }
                        },
                        label = {
                            Text(
                                when {
                                    control.manualCrashOverride > 0.0 && !isManuallyEditing -> "LIVE Override (Editable)"
                                    control.autoSmallEnabled && isHighlighted -> "Auto Selected (Editable)"
                                    else -> "Crash Multiplier (e.g. 1.50)"
                                },
                                fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Normal,
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        textStyle = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            color = if (isHighlighted) AdminColors.Danger else AdminColors.TextPrimary,
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = if (isHighlighted) StatusYellow else AdminColors.Danger,
                            unfocusedBorderColor = if (isHighlighted) StatusYellow else AdminColors.BorderStrong,
                            focusedContainerColor = if (isHighlighted) AdminColors.AmberSoft else AdminColors.Surface,
                            unfocusedContainerColor = if (isHighlighted) AdminColors.AmberSoft else AdminColors.Surface,
                            focusedLabelColor = if (isHighlighted) AdminColors.Amber else AdminColors.Danger,
                            unfocusedLabelColor = if (isHighlighted) AdminColors.Amber else AdminColors.TextSecondary,
                            cursorColor = AdminColors.Danger,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("aviator_manual_crash_input"),
                    )
                    Button(
                        onClick = {
                            val parsed = AviatorSequenceParser.parseSingleMultiplier(manualInput)
                            if (parsed == null) {
                                onShowError("Enter a valid crash number between 1.01 and 1000.00")
                            } else {
                                onAddManualCrash(parsed)
                                isManuallyEditing = false
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AdminColors.Blue,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .height(56.dp)
                            .testTag("aviator_manual_crash_add_button"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add crash multiplier", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Add", fontWeight = FontWeight.Black)
                    }
                }

                // Prominent Real-Time Instant CRASH Button
                Button(
                    onClick = {
                        onTriggerInstantCrash()
                        isManuallyEditing = false
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StatusRed,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("aviator_instant_crash_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = "Instant crash now",
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = if (liveStatus == "FLYING") {
                            "CRASH NOW  (${String.format(Locale.US, "%.2fx", liveMult)})"
                        } else {
                            "CRASH"
                        },
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                    )
                }
            }
        }

        // 4. Auto Small Mode Switch & Firestore Sequence Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = AdminColors.Surface,
            border = BorderStroke(
                1.2.dp,
                if (control.autoSmallEnabled) AdminColors.EmeraldBorder else AdminColors.Border,
            ),
            shadowElevation = 2.dp,
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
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
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (control.autoSmallEnabled) AdminColors.EmeraldSoft else AdminColors.SurfaceAlt),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "Auto Small mode",
                                tint = if (control.autoSmallEnabled) AdminColors.Emerald else AdminColors.TextMuted,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column {
                            Text(
                                text = "Auto Small Mode",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                color = AdminColors.TextPrimary,
                            )
                            Text(
                                text = if (control.autoSmallEnabled) {
                                    "ON • Cycling ${control.sequenceCount} saved multipliers"
                                } else {
                                    "OFF • Using standard crash curve"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (control.autoSmallEnabled) AdminColors.Emerald else AdminColors.TextSecondary,
                            )
                        }
                    }
                    Switch(
                        checked = control.autoSmallEnabled,
                        onCheckedChange = onToggleAutoSmall,
                        colors = adminSwitchColors(),
                        modifier = Modifier.testTag("aviator_auto_small_switch"),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (savedPreviewValues.isNotEmpty()) {
                            "Active Firestore Sequence (${control.sequenceCount}${if (control.fileName.isNotBlank()) " • ${control.fileName}" else ""}):"
                        } else {
                            "Active Firestore Sequence (0)"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = AdminColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = { showValuesViewScreen = true },
                        modifier = Modifier.testTag("aviator_view_values_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Visibility,
                            contentDescription = "View Aviator values",
                            tint = AdminColors.Blue,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                if (savedPreviewValues.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        savedPreviewValues.forEach { num ->
                            val chipColor = when {
                                num >= 4.0 -> AdminColors.Purple
                                num >= 2.0 -> AdminColors.Blue
                                else -> AdminColors.Emerald
                            }
                            GameTagChip(
                                text = String.format(Locale.US, "%.2fx", num),
                                accent = chipColor,
                                softBg = chipColor.copy(alpha = 0.12f),
                            )
                        }
                        if (control.sequenceCount > savedPreviewValues.size) {
                            GameTagChip(
                                text = "+${control.sequenceCount - savedPreviewValues.size} more",
                                accent = AdminColors.TextMuted,
                                softBg = AdminColors.SurfaceAlt,
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        onSaveSequence(
                            AviatorSequenceParser.DEFAULT_AUTO_SMALL_SEQUENCE_CSV,
                            AviatorSequenceParser.DEFAULT_AUTO_SMALL_SEQUENCE.size,
                            "Small Preset (${AviatorSequenceParser.DEFAULT_AUTO_SMALL_SEQUENCE.size})",
                        )
                    },
                    border = BorderStroke(1.dp, AdminColors.EmeraldBorder),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("aviator_load_preset_button"),
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = AdminColors.Emerald, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = "Load Default Small Sequence (${AviatorSequenceParser.DEFAULT_AUTO_SMALL_SEQUENCE.size})",
                        color = AdminColors.Emerald,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        // 5. Upload Excel File + Save Button Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = AdminColors.Surface,
            border = BorderStroke(1.dp, AdminColors.BlueBorder),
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
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(AdminColors.BlueSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.UploadFile,
                            contentDescription = "Upload Excel file",
                            tint = AdminColors.Blue,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Upload Excel / CSV Sequence",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            color = AdminColors.TextPrimary,
                        )
                        Text(
                            text = "Supports .xlsx, .xls, .csv, .txt (e.g. 1:01 or 1.01)",
                            style = MaterialTheme.typography.labelSmall,
                            color = AdminColors.TextSecondary,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            filePickerLauncher.launch(
                                arrayOf(
                                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                                    "application/vnd.ms-excel",
                                    "text/csv",
                                    "text/plain",
                                    "*/*",
                                ),
                            )
                        },
                        enabled = !isParsingFile,
                        border = BorderStroke(1.2.dp, AdminColors.BlueBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("aviator_upload_excel_button"),
                    ) {
                        Icon(Icons.Rounded.UploadFile, contentDescription = null, tint = AdminColors.Blue, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = if (isParsingFile) "Reading..." else "Upload Excel",
                            color = AdminColors.Blue,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                    }

                    Button(
                        onClick = {
                            val pending = pendingSequence
                            if (pending == null) {
                                onShowError("First upload an Excel/CSV file or paste numbers below.")
                            } else {
                                onSaveSequence(pending.csv, pending.values.size, pending.fileName)
                                pendingSequence = null
                            }
                        },
                        enabled = pendingSequence != null,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AdminColors.Emerald,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .weight(0.85f)
                            .height(48.dp)
                            .testTag("aviator_save_excel_sequence_button"),
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = "Save sequence", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Save", fontWeight = FontWeight.Black)
                    }
                }

                pendingSequence?.let { seq ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = AdminColors.BlueSoft,
                        border = BorderStroke(1.dp, AdminColors.BlueBorder),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "Ready to Save: ${seq.fileName} (${seq.values.size} numbers)",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = AdminColors.Blue,
                            )
                            Text(
                                text = seq.values.take(12).joinToString(", ") {
                                    String.format(Locale.US, "%.2f", it)
                                } + if (seq.values.size > 12) ", ..." else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = AdminColors.TextSecondary,
                            )
                        }
                    }
                }

                TextButton(
                    onClick = { showPasteEditor = !showPasteEditor },
                    modifier = Modifier.testTag("aviator_toggle_paste_editor_button"),
                ) {
                    Text(
                        text = if (showPasteEditor) "Hide Paste Box" else "Or Paste Sequence Manually",
                        color = AdminColors.Blue,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                if (showPasteEditor) {
                    OutlinedTextField(
                        value = pasteInput,
                        onValueChange = { pasteInput = it },
                        label = { Text("Paste numbers (e.g. 1:01, 2:02, 1:01, 3:02)") },
                        minLines = 3,
                        maxLines = 5,
                        colors = adminTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("aviator_paste_sequence_input"),
                    )
                    Button(
                        onClick = {
                            val parsed = AviatorSequenceParser.parseTextSequence(pasteInput, "Pasted sequence")
                            if (parsed.values.isEmpty()) {
                                onShowError("No valid crash numbers found in pasted text.")
                            } else {
                                pendingSequence = parsed
                                pasteInput = ""
                                showPasteEditor = false
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AdminColors.Blue, contentColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("aviator_parse_pasted_button"),
                    ) {
                        Text("Load Pasted Numbers", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (showValuesViewScreen) {
            AviatorValuesViewDialog(
                values = fullSavedSequence,
                fileName = control.fileName,
                onDeleteAll = {
                    onSaveSequence("", 0, "")
                },
                onDismiss = { showValuesViewScreen = false },
            )
        }

        // 6. Active Customer Bets Breakdown Card
        if (activeOnlyBets.isNotEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = AdminColors.Surface,
                border = BorderStroke(1.dp, AdminColors.Border),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Live Customer Bets",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                        color = AdminColors.TextPrimary,
                    )
                    HorizontalDivider(color = AdminColors.Border)
                    activeOnlyBets.take(10).forEach { bet ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = bet.userName.ifBlank { "Player" },
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = AdminColors.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            GameTagChip(
                                text = bet.status,
                                accent = if (bet.status == "ACTIVE") StatusGreen else AdminColors.Amber,
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = "₹${bet.betAmount}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Black),
                                color = AdminColors.Emerald,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusTrafficLight(
    label: String,
    subLabel: String,
    activeColor: Color,
    isActive: Boolean,
    modifier: Modifier = Modifier,
) {
    val dotColor by animateColorAsState(
        targetValue = if (isActive) activeColor else activeColor.copy(alpha = 0.22f),
        animationSpec = tween(260),
        label = "aviator_light_$label",
    )
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .then(
                    if (isActive) Modifier.shadow(10.dp, CircleShape, ambientColor = activeColor, spotColor = activeColor)
                    else Modifier,
                )
                .clip(CircleShape)
                .background(dotColor.copy(alpha = if (isActive) 0.26f else 0.10f)),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
            color = if (isActive) activeColor else AdminColors.TextMuted,
        )
        Text(
            text = subLabel,
            style = MaterialTheme.typography.labelSmall,
            color = AdminColors.TextMuted,
            fontSize = 10.sp,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AviatorValuesViewDialog(
    values: List<Double>,
    fileName: String,
    onDeleteAll: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
        ),
    ) {
        BackHandler(onBack = onDismiss)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AdminColors.Background)
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header with Back Arrow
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
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("aviator_values_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = AdminColors.TextPrimary,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Aviator Values View",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                            ),
                            color = AdminColors.TextPrimary,
                        )
                        Text(
                            text = if (values.isNotEmpty()) {
                                "${values.size} values${if (fileName.isNotBlank()) " • $fileName" else ""}"
                            } else {
                                "No saved values"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = AdminColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Main Values Box with Delete All Icon at top-right corner
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("aviator_values_box"),
                shape = RoundedCornerShape(16.dp),
                color = AdminColors.Surface,
                border = BorderStroke(1.2.dp, AdminColors.Border),
                shadowElevation = 2.dp,
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Saved Value Numbers (${values.size})",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                                color = AdminColors.TextPrimary,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(
                                onClick = onDeleteAll,
                                enabled = values.isNotEmpty(),
                                modifier = Modifier.testTag("aviator_values_delete_all_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = "Delete all values",
                                    tint = if (values.isNotEmpty()) AdminColors.Danger else AdminColors.TextMuted,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }

                        HorizontalDivider(color = AdminColors.Border)

                        if (values.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "All data deleted / No values saved.",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = AdminColors.TextSecondary,
                                )
                            }
                        } else {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                values.forEachIndexed { idx, num ->
                                    val chipColor = when {
                                        num >= 4.0 -> AdminColors.Purple
                                        num >= 2.0 -> AdminColors.Blue
                                        else -> AdminColors.Emerald
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = chipColor.copy(alpha = 0.12f),
                                        border = BorderStroke(1.dp, chipColor.copy(alpha = 0.45f)),
                                    ) {
                                        Text(
                                            text = "${idx + 1}. ${String.format(Locale.US, "%.2fx", num)}",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = FontWeight.Black,
                                                fontFeatureSettings = "tnum",
                                            ),
                                            color = chipColor,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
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

