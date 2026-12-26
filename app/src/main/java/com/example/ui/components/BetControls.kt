package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private val QUICK_BET_ROW_1 = listOf(10L, 20L, 50L)
private val QUICK_BET_ROW_2 = listOf(100L, 200L, 1000L)

@Composable
fun BetControlPanel(
    betAmountText: String,
    parsedBetAmount: Long?,
    totalAvailableBalance: Long,
    usingWinBalance: Boolean,
    betError: String?,
    isSpinning: Boolean,
    canSpin: Boolean,
    onBetAmountChanged: (String) -> Unit,
    onPresetBetSelected: (Long) -> Unit,
    onAddMoneyClick: () -> Unit,
    onSpinClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, SurfaceBorder.copy(alpha = 0.75f)),
        tonalElevation = 6.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Left small-width Amount input box + Right 6 quick-amount buttons (2x3)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Compact left-side Bet Amount input box
                OutlinedTextField(
                    value = betAmountText,
                    onValueChange = onBetAmountChanged,
                    enabled = !isSpinning,
                    singleLine = true,
                    label = {
                        Text(
                            text = "Amount",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelSmall,
                        )
                    },
                    prefix = {
                        Text(
                            text = "₹",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = GoldPrimary,
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = betError != null,
                    textStyle = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontFeatureSettings = "tnum",
                        color = TextPrimary,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = SurfaceBorder,
                        errorBorderColor = CoralError,
                        focusedLabelColor = GoldPrimary,
                        unfocusedLabelColor = TextSecondary,
                        focusedContainerColor = SurfaceCardElevated,
                        unfocusedContainerColor = SurfaceCardElevated,
                        disabledContainerColor = SurfaceCardElevated.copy(alpha = 0.5f),
                        errorContainerColor = SurfaceCardElevated,
                        cursorColor = GoldPrimary,
                    ),
                    modifier = Modifier
                        .width(114.dp)
                        .testTag("bet_amount_input"),
                )

                // Right-side 6 quick amount buttons: 10, 20, 50 / 100, 200, 1000
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        QUICK_BET_ROW_1.forEach { preset ->
                            QuickAmountChip(
                                amount = preset,
                                isSelected = parsedBetAmount == preset,
                                isAffordable = preset <= totalAvailableBalance,
                                enabled = !isSpinning,
                                onClick = { onPresetBetSelected(preset) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        QUICK_BET_ROW_2.forEach { preset ->
                            QuickAmountChip(
                                amount = preset,
                                isSelected = parsedBetAmount == preset,
                                isAffordable = preset <= totalAvailableBalance,
                                enabled = !isSpinning,
                                onClick = { onPresetBetSelected(preset) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            // Inline error + quick Add Money trigger, OR subtle Win Balance indicator
            if (betError != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = CoralError,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = betError,
                            style = MaterialTheme.typography.labelMedium,
                            color = CoralError,
                        )
                    }
                    if (totalAvailableBalance < (parsedBetAmount ?: 1L)) {
                        TextButton(
                            onClick = onAddMoneyClick,
                            modifier = Modifier.testTag("inline_add_money_button"),
                        ) {
                            Text(
                                text = "+ Add",
                                color = GoldBright,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                    }
                }
            } else if (usingWinBalance && !isSpinning) {
                Text(
                    text = "Betting from Win Balance",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = EmeraldAccent,
                    modifier = Modifier.testTag("using_win_balance_label"),
                )
            }

            // Big Gold "SPIN NOW" CTA Button (no icon, extra bold text)
            val buttonBorderColor by animateColorAsState(
                targetValue = if (canSpin) GoldBright.copy(alpha = 0.9f) else SurfaceBorder,
                label = "spin_btn_border",
            )
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .testTag("spin_now_button")
                    .shadow(
                        elevation = if (canSpin) 12.dp else 0.dp,
                        shape = RoundedCornerShape(18.dp),
                        ambientColor = GoldPrimary,
                        spotColor = GoldPrimary,
                    )
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(enabled = canSpin, onClick = onSpinClick),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.5.dp, buttonBorderColor),
                color = Color.Transparent,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (canSpin || isSpinning) {
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        GoldDeep,
                                        GoldPrimary,
                                        GoldBright,
                                        GoldPrimary,
                                        GoldDeep,
                                    ),
                                )
                            } else {
                                Brush.horizontalGradient(
                                    colors = listOf(SurfaceCardElevated, SurfaceCardElevated),
                                )
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isSpinning) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color(0xFF1F1600),
                                strokeWidth = 3.dp,
                            )
                            Text(
                                text = stringResource(R.string.spinning),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontSize = 20.sp,
                                    letterSpacing = 1.6.sp,
                                    fontWeight = FontWeight.Black,
                                ),
                                color = Color(0xFF1F1600),
                            )
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.spin_now),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 22.sp,
                                letterSpacing = 1.8.sp,
                                fontWeight = FontWeight.Black,
                            ),
                            color = if (canSpin) Color(0xFF1F1600) else TextSecondary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickAmountChip(
    amount: Long,
    isSelected: Boolean,
    isAffordable: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor = when {
        isSelected -> GoldPrimary.copy(alpha = 0.24f)
        isAffordable -> SurfaceCardElevated
        else -> SurfaceCardElevated.copy(alpha = 0.45f)
    }
    val borderColor = when {
        isSelected -> GoldPrimary
        isAffordable -> SurfaceBorder
        else -> SurfaceBorder.copy(alpha = 0.4f)
    }
    val textColor = when {
        isSelected -> GoldBright
        isAffordable -> TextPrimary
        else -> TextSecondary.copy(alpha = 0.45f)
    }

    Surface(
        modifier = modifier
            .height(48.dp)
            .testTag("bet_preset_$amount")
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = amount.toString(),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 14.sp,
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
                color = textColor,
                maxLines = 1,
            )
        }
    }
}
