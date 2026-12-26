package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.SpinRecordEntity
import com.example.data.TransactionType
import com.example.data.WalletEntity
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.SapphireAccent
import com.example.ui.theme.SapphireContainer
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.util.CurrencyFormatter
import com.example.ui.viewmodel.MAX_ADD_MONEY_AMOUNT
import com.example.ui.viewmodel.PRESET_ADD_MONEY_AMOUNTS
import com.example.ui.viewmodel.SpinResult

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddMoneyDialog(
    currentBalance: Long,
    onDismiss: () -> Unit,
    onAddMoney: (Long) -> Unit,
) {
    var amountText by remember { mutableStateOf("500") }
    val parsedAmount = amountText.toLongOrNull()
    val isValid = parsedAmount != null && parsedAmount in 1L..MAX_ADD_MONEY_AMOUNT

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("add_money_dialog"),
            shape = RoundedCornerShape(26.dp),
            color = SurfaceCard,
            border = BorderStroke(1.dp, SapphireAccent.copy(alpha = 0.45f)),
            tonalElevation = 10.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(SapphireContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalanceWallet,
                            contentDescription = null,
                            tint = SapphireAccent,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "Add Money to Wallet",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                        )
                        Text(
                            text = "Current: ${CurrencyFormatter.formatRupees(currentBalance)} • Virtual coins",
                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                            color = TextSecondary,
                        )
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { raw -> amountText = raw.filter { it.isDigit() }.take(6) },
                    singleLine = true,
                    label = { Text("Enter amount") },
                    prefix = {
                        Text(
                            text = "₹ ",
                            style = MaterialTheme.typography.titleLarge,
                            color = GoldPrimary,
                        )
                    },
                    supportingText = {
                        Text(
                            text = "Max ${CurrencyFormatter.formatRupees(MAX_ADD_MONEY_AMOUNT)} per top-up",
                            color = if (!isValid && amountText.isNotEmpty()) CoralError else TextMuted,
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                        color = TextPrimary,
                    ),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SapphireAccent,
                        unfocusedBorderColor = SurfaceBorder,
                        focusedContainerColor = SurfaceCardElevated,
                        unfocusedContainerColor = SurfaceCardElevated,
                        cursorColor = SapphireAccent,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_money_input"),
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PRESET_ADD_MONEY_AMOUNTS.forEach { preset ->
                        val selected = parsedAmount == preset
                        Surface(
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("add_preset_$preset")
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { amountText = preset.toString() },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) SapphireAccent.copy(alpha = 0.22f) else SurfaceCardElevated,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (selected) SapphireAccent else SurfaceBorder,
                            ),
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "+${CurrencyFormatter.formatRupees(preset)}",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = if (selected) SapphireAccent else TextPrimary,
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SurfaceBorder),
                    ) {
                        Text("Cancel", color = TextSecondary)
                    }
                    Button(
                        onClick = { parsedAmount?.let(onAddMoney) },
                        enabled = isValid,
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                            .testTag("confirm_add_money_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldPrimary,
                            contentColor = Color(0xFF1F1600),
                        ),
                    ) {
                        Text(
                            text = if (isValid) "Add ${CurrencyFormatter.formatRupees(parsedAmount)}" else "Add",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Custom 3D Win Result Dialog using the exact blank frame asset (bg_win_dialog.png)
 * with every dynamic detail precisely aligned inside its measured slot.
 */
@Composable
fun WinResultDialog(
    result: SpinResult,
    onDismiss: () -> Unit,
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.bg_win_dialog) else null
    val formattedAmount = CurrencyFormatter.formatRupees(result.winAmount)
    val dateTimeText = remember(result.timestamp) { CurrencyFormatter.formatFullDateTime(result.timestamp) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("win_result_dialog"),
            contentAlignment = Alignment.Center,
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1208f / 1302f),
            ) {
                val w = maxWidth
                val h = maxHeight

                // Full glossy 3D blank YOU WON! frame image
                AsyncImage(
                    model = R.drawable.bg_win_dialog,
                    contentDescription = "You Won dialog background",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize(),
                )

                // Top-right Red X Close button hotspot (centered at x=0.87, y=0.25)
                Box(
                    modifier = Modifier
                        .offset(x = w * 0.80f, y = h * 0.19f)
                        .size(48.dp)
                        .testTag("result_close_x_button")
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onDismiss,
                        ),
                )

                // SLOT 1: Giant golden winning amount (right of gold coin stack)
                val amountFontSize = when {
                    formattedAmount.length <= 5 -> 38.sp
                    formattedAmount.length <= 7 -> 31.sp
                    else -> 25.sp
                }
                Box(
                    modifier = Modifier
                        .offset(x = w * 0.34f, y = h * 0.315f)
                        .width(w * 0.52f)
                        .height(h * 0.125f),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = formattedAmount,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = amountFontSize,
                            fontWeight = FontWeight.Black,
                            fontFeatureSettings = "tnum",
                            shadow = Shadow(
                                color = Color(0xFF4A2500),
                                offset = Offset(0f, 3f),
                                blurRadius = 6f,
                            ),
                        ),
                        color = GoldBright,
                        maxLines = 1,
                    )
                }

                // SLOT 2: Green Check + Added to Win Balance Wallet pill
                Row(
                    modifier = Modifier
                        .offset(x = w * 0.14f, y = h * 0.468f)
                        .width(w * 0.72f)
                        .height(h * 0.068f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF22C55E)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Added to Win Balance Wallet",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                // SLOT 3: Date & Time + Transaction ID inside middle dark green box
                Column(
                    modifier = Modifier
                        .offset(x = w * 0.13f, y = h * 0.556f)
                        .width(w * 0.76f)
                        .height(h * 0.128f),
                    verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = Color(0xFF60A5FA),
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Date & Time",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                            color = Color(0xFFD7F3E3),
                            modifier = Modifier.width(w * 0.24f),
                        )
                        Text(
                            text = ":",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                            color = Color(0xFFD7F3E3),
                        )
                        Text(
                            text = dateTimeText,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalanceWallet,
                            contentDescription = null,
                            tint = Color(0xFF60A5FA),
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Transaction ID",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                            color = Color(0xFFD7F3E3),
                            modifier = Modifier.width(w * 0.24f),
                        )
                        Text(
                            text = ":",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                            color = Color(0xFFD7F3E3),
                        )
                        Text(
                            text = result.transactionId,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = GoldBright,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                // SLOT 4: Motivational banner right of the yellow gift box
                Row(
                    modifier = Modifier
                        .offset(x = w * 0.29f, y = h * 0.715f)
                        .width(w * 0.59f)
                        .height(h * 0.10f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = "Keep Playing & Win More!",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                            ),
                            color = GoldBright,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                        )
                        Text(
                            text = "Your Lucky Spin Continues…",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = GoldBright,
                        modifier = Modifier.size(18.dp),
                    )
                }

                // Bottom Golden Glossy Pill Button: Done >
                Box(
                    modifier = Modifier
                        .offset(x = w * 0.26f, y = h * 0.855f)
                        .width(w * 0.48f)
                        .height(h * 0.095f)
                        .testTag("result_done_button")
                        .clip(RoundedCornerShape(32.dp))
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "Done",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                            ),
                            color = Color(0xFF281700),
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Color(0xFF281700),
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryBottomSheet(
    history: List<SpinRecordEntity>,
    totalSpins: Int,
    highestWin: Long,
    onClearHistory: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceCard,
        contentColor = TextPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = GoldPrimary,
                    )
                    Text(
                        text = stringResource(R.string.spin_history),
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                    )
                }
                if (history.isNotEmpty()) {
                    TextButton(
                        onClick = onClearHistory,
                        modifier = Modifier.testTag("clear_history_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = CoralError,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.clear_history),
                            color = CoralError,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Quick Summary Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SummaryStatChip(
                    label = "Total Spins",
                    value = totalSpins.toString(),
                    accent = SapphireAccent,
                    modifier = Modifier.weight(1f),
                )
                SummaryStatChip(
                    label = "Highest Win",
                    value = CurrencyFormatter.formatRupees(highestWin),
                    accent = EmeraldAccent,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = SurfaceBorder.copy(alpha = 0.55f))
            Spacer(modifier = Modifier.height(8.dp))

            if (history.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Casino,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(44.dp),
                    )
                    Text(
                        text = "No spins yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextSecondary,
                    )
                    Text(
                        text = "Enter a bet amount and tap Spin Now to play!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                        textAlign = TextAlign.Center,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(history, key = { it.id }) { record ->
                        HistoryRowItem(record = record)
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryStatChip(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = SurfaceCardElevated,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                color = accent,
            )
        }
    }
}

@Composable
fun HistoryRowItem(record: SpinRecordEntity) {
    val type = runCatching { TransactionType.valueOf(record.type) }.getOrDefault(TransactionType.SPIN)
    val (icon, tint, bg, title, trailingText) = when (type) {
        TransactionType.SPIN -> Quintuple(
            Icons.Rounded.EmojiEvents,
            GoldBright,
            GoldContainer,
            "${CurrencyFormatter.formatRupees(record.betAmount)} × ${record.multiplier}",
            "+${CurrencyFormatter.formatRupees(record.resultAmount)}",
        )
        TransactionType.ADD_MONEY -> Quintuple(
            Icons.Rounded.AddCircle,
            SapphireAccent,
            SapphireContainer,
            "Added to Current Balance",
            "+${CurrencyFormatter.formatRupees(record.resultAmount)}",
        )
        TransactionType.TRANSFER_WIN_TO_CURRENT -> Quintuple(
            Icons.AutoMirrored.Rounded.ArrowForward,
            EmeraldAccent,
            EmeraldContainer,
            "Win → Current Transfer",
            CurrencyFormatter.formatRupees(record.resultAmount),
        )
        TransactionType.RESET -> Quintuple(
            Icons.Rounded.Refresh,
            TextSecondary,
            SurfaceCardElevated,
            "Wallets Reset",
            CurrencyFormatter.formatRupees(record.resultAmount),
        )
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = SurfaceCardElevated.copy(alpha = 0.72f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(bg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                    color = TextPrimary,
                )
                Text(
                    text = CurrencyFormatter.formatTime(record.timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                )
            }
            Text(
                text = trailingText,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
                color = if (type == TransactionType.SPIN) EmeraldAccent else tint,
            )
        }
    }
}

private data class Quintuple<A, B, C, D, E>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
    val fifth: E,
)

@Composable
fun ResetWalletsDialog(
    onDismiss: () -> Unit,
    onConfirmReset: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        title = {
            Text(
                text = "Reset Virtual Wallets?",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
            )
        },
        text = {
            Text(
                text = "Current Balance will reset to ${CurrencyFormatter.formatRupees(WalletEntity.DEFAULT_STARTING_BALANCE)} and Win Balance will reset to ₹0.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmReset,
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldPrimary,
                    contentColor = Color(0xFF1F1600),
                ),
                modifier = Modifier.testTag("confirm_reset_button"),
            ) {
                Text("Reset")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        },
    )
}
