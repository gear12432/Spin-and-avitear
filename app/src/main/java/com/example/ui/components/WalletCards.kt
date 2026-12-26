package com.example.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.SapphireAccent
import com.example.ui.theme.SapphireContainer
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.util.CurrencyFormatter

@Composable
fun DualWalletRow(
    currentBalance: Long,
    winBalance: Long,
    isSpinning: Boolean,
    onAddMoneyClick: () -> Unit,
    onTransferWinClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        WalletCard(
            title = stringResource(R.string.current_balance_label),
            amount = CurrencyFormatter.formatRupees(currentBalance),
            icon = Icons.Rounded.AccountBalanceWallet,
            accentColor = SapphireAccent,
            containerTint = SapphireContainer,
            actionLabel = stringResource(R.string.add_money),
            actionIcon = Icons.Rounded.Add,
            actionEnabled = !isSpinning,
            actionTestTag = "add_money_button",
            cardTestTag = "current_balance_wallet_card",
            onActionClick = onAddMoneyClick,
            modifier = Modifier.weight(1f),
        )

        WalletCard(
            title = stringResource(R.string.win_balance_label),
            amount = CurrencyFormatter.formatRupees(winBalance),
            icon = Icons.Rounded.EmojiEvents,
            accentColor = EmeraldAccent,
            containerTint = EmeraldContainer,
            actionLabel = stringResource(R.string.move_to_current),
            actionIcon = Icons.AutoMirrored.Rounded.ArrowForward,
            actionEnabled = !isSpinning && winBalance > 0L,
            actionTestTag = "transfer_win_button",
            cardTestTag = "win_balance_wallet_card",
            onActionClick = onTransferWinClick,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun WalletCard(
    title: String,
    amount: String,
    icon: ImageVector,
    accentColor: Color,
    containerTint: Color,
    actionLabel: String,
    actionIcon: ImageVector,
    actionEnabled: Boolean,
    actionTestTag: String,
    cardTestTag: String,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .testTag(cardTestTag)
            .animateContentSize(),
        shape = RoundedCornerShape(20.dp),
        color = SurfaceCard,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.verticalGradient(
                colors = listOf(
                    accentColor.copy(alpha = 0.55f),
                    accentColor.copy(alpha = 0.14f),
                ),
            ),
        ),
        tonalElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            containerTint.copy(alpha = 0.65f),
                            SurfaceCard,
                        ),
                    ),
                )
                .padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 6.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = amount,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum",
                ),
                color = if (accentColor == EmeraldAccent && amount != "₹0") GoldBright else TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            // Reserve full 48dp touch height for the wallet pill action
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag(actionTestTag)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = actionEnabled, onClick = onActionClick),
                contentAlignment = Alignment.CenterStart,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (actionEnabled) accentColor.copy(alpha = 0.16f)
                            else SurfaceCardElevated.copy(alpha = 0.45f),
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = actionIcon,
                        contentDescription = null,
                        tint = if (actionEnabled) accentColor else TextSecondary.copy(alpha = 0.45f),
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (actionEnabled) accentColor else TextSecondary.copy(alpha = 0.45f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
