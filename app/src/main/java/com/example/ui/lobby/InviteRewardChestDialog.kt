package com.example.ui.lobby

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.firebase.InviteChestRule
import com.example.firebase.InviteRewardConfig
import com.example.ui.theme.OutfitFontFamily

data class InviteChestMilestone(
    val id: String,
    val playersRequired: Int,
    val rewardAmount: Long,
)

fun List<InviteChestRule>.toUiMilestones(): List<InviteChestMilestone> =
    map { InviteChestMilestone(it.id, it.playersRequired, it.rewardAmount) }

val DEFAULT_INVITE_CHEST_MILESTONES: List<InviteChestMilestone> =
    InviteRewardConfig.DEFAULT_16_INVITE_CHESTS.toUiMilestones()

/**
 * Full-screen Invite Reward Chest modal matching the uploaded reference frame pixel-for-pixel.
 * - Shows 16 live Admin-configured chest milestones (4 x 4 grid).
 * - Unclaimed chests show vibrant Green & Gold icon with a golden round progress ring centered around the chest.
 * - Ready-to-claim chests pulse with a bright golden halo + full 360° golden ring.
 * - Claimed chests swap smoothly to the blurred/grey dull chest icon.
 */
@Composable
fun InviteRewardChestDialog(
    referralCode: String,
    inviteUrlBase: String = InviteRewardConfig.DEFAULT_INVITE_BASE_URL,
    totalInvites: Int,
    validInvites: Int,
    claimedMilestoneIds: Set<String>,
    milestones: List<InviteChestMilestone> = DEFAULT_INVITE_CHEST_MILESTONES,
    onClaimChest: (InviteChestMilestone) -> Unit,
    onShowDetails: () -> Unit,
    onShowHelp: () -> Unit,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val safeCode = referralCode.ifBlank { "SPIN567VIP" }
    val inviteUrl = remember(inviteUrlBase, safeCode) {
        InviteRewardConfig(inviteUrl = inviteUrlBase).buildShareUrl(safeCode)
    }
    val displayMilestones = remember(milestones) {
        milestones.take(16).ifEmpty { DEFAULT_INVITE_CHEST_MILESTONES }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.72f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                )
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center,
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                val aspect = 560f / 840f
                val cardWidth: Dp
                val cardHeight: Dp
                if (maxWidth / maxHeight > aspect) {
                    cardHeight = maxHeight.coerceAtMost(760.dp)
                    cardWidth = cardHeight * aspect
                } else {
                    cardWidth = maxWidth.coerceAtMost(450.dp)
                    cardHeight = cardWidth / aspect
                }

                val rows = remember(displayMilestones) { displayMilestones.chunked(4) }
                val fontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)

                Box(
                    modifier = Modifier
                        .width(cardWidth)
                        .height(cardHeight)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        )
                        .testTag("invite_reward_dialog_card"),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.bg_invite_reward_dialog),
                        contentDescription = "Invite Reward Chest",
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize(),
                    )

                    // Top-right "?" help button hotspot
                    Box(
                        modifier = Modifier
                            .offset(x = cardWidth * 0.870f, y = cardHeight * 0.048f)
                            .width(cardWidth * 0.115f)
                            .height(cardHeight * 0.075f)
                            .clip(CircleShape)
                            .clickable(onClick = onShowHelp)
                            .semantics {
                                role = Role.Button
                                contentDescription = "Invite Reward Rules"
                            }
                            .testTag("invite_help_btn"),
                    )

                    // Invite URL text (live from Admin) inside dark emerald top box
                    Box(
                        modifier = Modifier
                            .offset(x = cardWidth * 0.085f, y = cardHeight * 0.156f)
                            .width(cardWidth * 0.740f)
                            .height(cardHeight * 0.060f)
                            .clickable {
                                copyInviteLink(context, inviteUrl)
                                onShowMessage("Invite link copied!")
                            }
                            .testTag("invite_url_text"),
                        contentAlignment = Alignment.Center,
                    ) {
                        val urlSize = ((cardWidth.value * 0.034f).coerceIn(10.5f, 14f) / fontScale).sp
                        Text(
                            text = inviteUrl,
                            color = Color(0xFF4BFFAE),
                            fontFamily = OutfitFontFamily,
                            fontSize = urlSize,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = (urlSize.value * 1.18f).sp,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    // Copy icon hotspot
                    Box(
                        modifier = Modifier
                            .offset(x = cardWidth * 0.825f, y = cardHeight * 0.152f)
                            .width(cardWidth * 0.110f)
                            .height(cardHeight * 0.066f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                copyInviteLink(context, inviteUrl)
                                onShowMessage("Invite link copied!")
                            }
                            .semantics {
                                role = Role.Button
                                contentDescription = "Copy invite link"
                            }
                            .testTag("invite_copy_btn"),
                    )

                    // "Share to friends" orange button hotspot
                    Box(
                        modifier = Modifier
                            .offset(x = cardWidth * 0.108f, y = cardHeight * 0.228f)
                            .width(cardWidth * 0.370f)
                            .height(cardHeight * 0.060f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { shareInviteLink(context, inviteUrl, whatsappOnly = false) }
                            .semantics {
                                role = Role.Button
                                contentDescription = "Share to friends"
                            }
                            .testTag("invite_share_friends_btn"),
                    )

                    // "Share to players" green WhatsApp button hotspot
                    Box(
                        modifier = Modifier
                            .offset(x = cardWidth * 0.518f, y = cardHeight * 0.228f)
                            .width(cardWidth * 0.370f)
                            .height(cardHeight * 0.060f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { shareInviteLink(context, inviteUrl, whatsappOnly = true) }
                            .semantics {
                                role = Role.Button
                                contentDescription = "Share to players"
                            }
                            .testTag("invite_share_players_btn"),
                    )

                    // Dynamic "Invite:X(Valid Invite:Y)" text
                    Box(
                        modifier = Modifier
                            .offset(x = cardWidth * 0.088f, y = cardHeight * 0.351f)
                            .width(cardWidth * 0.620f)
                            .height(cardHeight * 0.030f)
                            .testTag("invite_counts_label"),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        val countSize = ((cardWidth.value * 0.035f).coerceIn(10.5f, 14.5f) / fontScale).sp
                        Text(
                            text = "Invite:$totalInvites(Valid Invite:$validInvites)",
                            color = Color(0xFFFFE548),
                            fontFamily = OutfitFontFamily,
                            fontSize = countSize,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            style = TextStyle(
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                                shadow = Shadow(
                                    color = Color.Black.copy(alpha = 0.7f),
                                    offset = Offset(0f, 1f),
                                    blurRadius = 3f,
                                ),
                            ),
                        )
                    }

                    // "Details>" yellow link hotspot
                    Box(
                        modifier = Modifier
                            .offset(x = cardWidth * 0.768f, y = cardHeight * 0.340f)
                            .width(cardWidth * 0.165f)
                            .height(cardHeight * 0.048f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onShowDetails)
                            .semantics {
                                role = Role.Button
                                contentDescription = "View invite reward details"
                            }
                            .testTag("invite_details_btn"),
                    )

                    // 16-Chest Grid Box (4 x 4)
                    val gridLeft = cardWidth * 0.070f
                    val gridTop = cardHeight * 0.408f
                    val gridWidth = cardWidth * 0.860f
                    val gridHeight = cardHeight * 0.458f

                    Column(
                        modifier = Modifier
                            .offset(x = gridLeft, y = gridTop)
                            .width(gridWidth)
                            .height(gridHeight)
                            .padding(horizontal = 3.dp, vertical = 4.dp)
                            .testTag("invite_chests_grid"),
                        verticalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        val rowHeight = (gridHeight - 8.dp) / rows.size.coerceAtLeast(1).toFloat()
                        val tileWidth = gridWidth * 0.215f

                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(rowHeight),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Start,
                            ) {
                                for (col in 0 until 4) {
                                    val milestone = rowItems.getOrNull(col)
                                    if (milestone != null) {
                                        val isClaimed = claimedMilestoneIds.contains(milestone.id)
                                        val progress = (validInvites.toFloat() / milestone.playersRequired.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                                        val isUnlocked = validInvites >= milestone.playersRequired
                                        InviteChestTile(
                                            milestone = milestone,
                                            isClaimed = isClaimed,
                                            isReadyToClaim = isUnlocked && !isClaimed,
                                            progress = progress,
                                            tileWidth = tileWidth,
                                            maxTileHeight = rowHeight,
                                            fontScale = fontScale,
                                            onClick = { onClaimChest(milestone) },
                                            modifier = Modifier.weight(1f),
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }

                                    if (col < 3) {
                                        val showArrow = milestone != null && rowItems.getOrNull(col + 1) != null
                                        Box(
                                            modifier = Modifier
                                                .width(cardWidth * 0.026f)
                                                .padding(bottom = rowHeight * 0.26f),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            if (showArrow) {
                                                Text(
                                                    text = "»",
                                                    color = Color(0xFFD6EADF).copy(alpha = 0.85f),
                                                    fontSize = ((cardWidth.value * 0.044f).coerceIn(12f, 18f) / fontScale).sp,
                                                    fontWeight = FontWeight.Black,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Bottom "TAP TO CLOSE" pill hotspot
                    Box(
                        modifier = Modifier
                            .offset(x = cardWidth * 0.270f, y = cardHeight * 0.888f)
                            .width(cardWidth * 0.460f)
                            .height(cardHeight * 0.062f)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(onClick = onDismiss)
                            .semantics {
                                role = Role.Button
                                contentDescription = "Tap to close"
                            }
                            .testTag("invite_tap_to_close_btn"),
                    )
                }
            }
        }
    }
}

@Composable
private fun InviteChestTile(
    milestone: InviteChestMilestone,
    isClaimed: Boolean,
    isReadyToClaim: Boolean,
    progress: Float,
    tileWidth: Dp,
    maxTileHeight: Dp,
    fontScale: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val iconSize = minOf(tileWidth * 0.78f, maxTileHeight * 0.62f).coerceIn(38.dp, 62.dp)
    val labelSize = ((tileWidth.value * 0.118f).coerceIn(7.5f, 10.2f) / fontScale).sp
    val amountSize = ((tileWidth.value * 0.130f).coerceIn(8.5f, 11.2f) / fontScale).sp
    val noPad = PlatformTextStyle(includeFontPadding = false)

    val pulseAlpha = if (isReadyToClaim) {
        val infinite = rememberInfiniteTransition(label = "chest_glow_${milestone.id}")
        val a by infinite.animateFloat(
            initialValue = 0.50f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
            label = "chest_glow_alpha_${milestone.id}",
        )
        a
    } else {
        0f
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .semantics {
                role = Role.Button
                contentDescription = if (isClaimed) {
                    "₹${milestone.rewardAmount} chest claimed"
                } else {
                    "₹${milestone.rewardAmount} chest for ${milestone.playersRequired} players"
                }
            }
            .testTag(
                if (isClaimed) {
                    "invite_chest_claimed_${milestone.id}"
                } else {
                    "invite_chest_green_${milestone.id}"
                },
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier.size(iconSize),
            contentAlignment = Alignment.Center,
        ) {
            // Golden radial glow behind unclaimed chest when ready to claim
            if (isReadyToClaim) {
                Box(
                    modifier = Modifier
                        .size(iconSize * 1.18f)
                        .alpha(pulseAlpha)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFFFEE58).copy(alpha = 0.78f),
                                    Color(0xFFFFB300).copy(alpha = 0.30f),
                                    Color.Transparent,
                                ),
                            ),
                            shape = CircleShape,
                        ),
                )
            }

            // Highlighted golden round progress ring centered around the chest box
            if (!isClaimed && progress > 0f) {
                Canvas(modifier = Modifier.size(iconSize * 1.02f)) {
                    val strokePx = 2.6.dp.toPx()
                    val diameter = size.minDimension - strokePx
                    val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                    // Track circle
                    drawArc(
                        color = Color(0xFFFFD54F).copy(alpha = 0.28f),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(diameter, diameter),
                        style = Stroke(width = strokePx, cap = StrokeCap.Round),
                    )
                    // Active glowing golden progress arc
                    drawArc(
                        color = if (isReadyToClaim) Color(0xFFFFF176) else Color(0xFFFFC400),
                        startAngle = -90f,
                        sweepAngle = 360f * progress.coerceIn(0f, 1f),
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(diameter, diameter),
                        style = Stroke(width = strokePx, cap = StrokeCap.Round),
                    )
                }
            }

            // Smooth crossfade: green/gold chest -> grey/blurred chest on claim
            AnimatedContent(
                targetState = isClaimed,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(220)) },
                label = "chest_swap_${milestone.id}",
            ) { claimed ->
                Image(
                    painter = painterResource(
                        id = if (claimed) R.drawable.ic_chest_claimed else R.drawable.ic_chest_green,
                    ),
                    contentDescription = if (claimed) "Claimed reward chest" else "Reward chest",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(iconSize * 0.88f)
                        .alpha(if (claimed) 0.88f else 1f),
                )
            }

            // Dark pill with gold amount overlaid across bottom front of chest
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .background(
                        color = Color(0xFF0A1F18).copy(alpha = 0.86f),
                        shape = RoundedCornerShape(999.dp),
                    )
                    .padding(horizontal = 5.dp, vertical = 1.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "₹${milestone.rewardAmount}",
                    color = if (isClaimed) Color(0xFFD1C69A) else Color(0xFFFFD84D),
                    fontFamily = OutfitFontFamily,
                    fontSize = amountSize,
                    lineHeight = amountSize,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    style = TextStyle(platformStyle = noPad),
                )
            }
        }

        Spacer(modifier = Modifier.height(1.dp))

        Text(
            text = "Promotion",
            color = Color.White.copy(alpha = if (isClaimed) 0.72f else 0.96f),
            fontFamily = OutfitFontFamily,
            fontSize = labelSize,
            lineHeight = labelSize,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            style = TextStyle(platformStyle = noPad),
        )
        Text(
            text = "${milestone.playersRequired} ${if (milestone.playersRequired == 1) "Player" else "Players"}",
            color = if (isClaimed) Color(0xFFD9C97E) else Color(0xFFFFE14A),
            fontFamily = OutfitFontFamily,
            fontSize = labelSize,
            lineHeight = labelSize,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            style = TextStyle(platformStyle = noPad),
        )
    }
}

private fun copyInviteLink(context: Context, link: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    cm?.setPrimaryClip(ClipData.newPlainText("Spin 567 Invite Link", link))
}

private fun shareInviteLink(context: Context, link: String, whatsappOnly: Boolean) {
    val text = "Join me on Spin 567 and earn invite reward chests! $link"
    if (whatsappOnly) {
        val waIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            `package` = "com.whatsapp"
            putExtra(Intent.EXTRA_TEXT, text)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val launched = runCatching { context.startActivity(waIntent) }.isSuccess
        if (launched) return
    }
    val fallback = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    val chooser = Intent.createChooser(fallback, "Share Invite Link").apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(chooser) }
}
