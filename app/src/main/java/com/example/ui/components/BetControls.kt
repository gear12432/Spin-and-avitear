package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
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
        shape = RoundedCornerShape(22.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, SurfaceBorder.copy(alpha = 0.78f)),
        tonalElevation = 6.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // Reference-style compact horizontal layout:
            // LEFT: [ ( - ) ₹ 200 ( + ) ] capsule + 2 rows of dark pill presets
            // RIGHT: Full-height bold Gold "SPIN NOW" action button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1.18f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    // Dark pill stepper box matching reference screenshot
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xFF0A141C),
                        border = BorderStroke(
                            width = 1.2.dp,
                            color = if (betError != null) CoralError else SurfaceBorder,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(38.dp)
                                    .testTag("bet_minus_button")
                                    .clip(CircleShape)
                                    .background(Color(0xFF23303B))
                                    .clickable(
                                        enabled = !isSpinning,
                                        onClick = {
                                            val current = parsedBetAmount ?: 10L
                                            val step = if (current <= 10L) 1L else 10L
                                            val next = (current - step).coerceAtLeast(1L)
                                            onBetAmountChanged(next.toString())
                                        },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = "Decrease bet amount",
                                    tint = if (!isSpinning) Color.White else TextSecondary.copy(alpha = 0.45f),
                                    modifier = Modifier.size(20.dp),
                                )
                            }

                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Text(
                                    text = "₹",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        fontSize = 16.sp,
                                    ),
                                    color = GoldBright,
                                    modifier = Modifier.padding(end = 2.dp),
                                )
                                BasicTextField(
                                    value = betAmountText,
                                    onValueChange = onBetAmountChanged,
                                    enabled = !isSpinning,
                                    singleLine = true,
                                    cursorBrush = SolidColor(GoldBright),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    textStyle = MaterialTheme.typography.titleLarge.copy(
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFeatureSettings = "tnum",
                                        textAlign = TextAlign.Center,
                                        color = TextPrimary,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth(0.75f)
                                        .testTag("bet_amount_input"),
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(38.dp)
                                    .testTag("bet_plus_button")
                                    .clip(CircleShape)
                                    .background(Color(0xFF23303B))
                                    .clickable(
                                        enabled = !isSpinning,
                                        onClick = {
                                            val current = parsedBetAmount ?: 0L
                                            val maxAllowed = if (totalAvailableBalance > 0L) {
                                                totalAvailableBalance.coerceAtMost(9_999_999L)
                                            } else {
                                                9_999_999L
                                            }
                                            val next = (current + 10L).coerceAtMost(maxAllowed)
                                            onBetAmountChanged(next.toString())
                                        },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Increase bet amount",
                                    tint = if (!isSpinning) Color.White else TextSecondary.copy(alpha = 0.45f),
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }

                    // 2x3 compact pill quick-amount buttons directly below the stepper
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            QUICK_BET_ROW_1.forEach { preset ->
                                QuickAmountPill(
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
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            QUICK_BET_ROW_2.forEach { preset ->
                                QuickAmountPill(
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

                // RIGHT: Full-height Gold "SPIN NOW" CTA button matching reference card proportion
                val buttonBorderColor by animateColorAsState(
                    targetValue = if (canSpin) GoldBright.copy(alpha = 0.95f) else SurfaceBorder,
                    label = "spin_btn_border",
                )
                Surface(
                    modifier = Modifier
                        .weight(0.88f)
                        .fillMaxHeight()
                        .heightIn(min = 114.dp)
                        .testTag("spin_now_button")
                        .shadow(
                            elevation = if (canSpin) 10.dp else 0.dp,
                            shape = RoundedCornerShape(18.dp),
                            ambientColor = GoldPrimary,
                            spotColor = GoldPrimary,
                        )
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(enabled = canSpin, onClick = onSpinClick),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.6.dp, buttonBorderColor),
                    color = Color.Transparent,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                if (canSpin || isSpinning) {
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            GoldBright,
                                            GoldPrimary,
                                            GoldDeep,
                                        ),
                                    )
                                } else {
                                    Brush.verticalGradient(
                                        colors = listOf(SurfaceCardElevated, SurfaceCardElevated),
                                    )
                                },
                            )
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isSpinning) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(26.dp),
                                    color = Color(0xFF1A1200),
                                    strokeWidth = 3.dp,
                                )
                                Text(
                                    text = stringResource(R.string.spinning),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontSize = 15.sp,
                                        letterSpacing = 0.8.sp,
                                        fontWeight = FontWeight.Black,
                                    ),
                                    color = Color(0xFF1A1200),
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                )
                            }
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.spin_now),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontSize = 21.sp,
                                        letterSpacing = 1.0.sp,
                                        fontWeight = FontWeight.Black,
                                    ),
                                    color = if (canSpin) Color(0xFF1A1200) else TextSecondary,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = if (parsedBetAmount != null && parsedBetAmount > 0L) {
                                        "Bet ₹$parsedBetAmount"
                                    } else {
                                        "Enter Bet"
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = if (canSpin) Color(0xFF332300) else TextSecondary.copy(alpha = 0.7f),
                                    maxLines = 1,
                                )
                            }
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
                            style = MaterialTheme.typography.labelSmall,
                            color = CoralError,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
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
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = EmeraldAccent,
                    modifier = Modifier.testTag("using_win_balance_label"),
                )
            }
        }
    }
}

@Composable
private fun QuickAmountPill(
    amount: Long,
    isSelected: Boolean,
    isAffordable: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor = when {
        isSelected -> GoldPrimary.copy(alpha = 0.28f)
        isAffordable -> Color(0xFF1F2B34)
        else -> Color(0xFF161E26)
    }
    val borderColor = when {
        isSelected -> GoldBright
        isAffordable -> SurfaceBorder.copy(alpha = 0.85f)
        else -> SurfaceBorder.copy(alpha = 0.35f)
    }
    val textColor = when {
        isSelected -> GoldBright
        isAffordable -> Color.White
        else -> TextSecondary.copy(alpha = 0.45f)
    }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(30.dp)
            .testTag("bet_preset_$amount")
            .clip(RoundedCornerShape(999.dp))
            .background(bgColor)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = Color.Transparent,
            border = BorderStroke(if (isSelected) 1.3.dp else 1.dp, borderColor),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = amount.toString(),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 11.5.sp,
                        fontWeight = if (isSelected) FontWeight.Black else FontWeight.ExtraBold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = textColor,
                    maxLines = 1,
                )
            }
        }
    }
}
