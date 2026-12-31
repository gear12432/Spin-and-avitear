package com.example.ui.lobby

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.OutfitFontFamily

data class RewardTodayRowState(
    val id: String,
    val label: String,
    val valueText: String,
    val canClaim: Boolean,
    val isClaimed: Boolean,
    val claimAmount: Long = 0L,
    val pillCenterYFrac: Float,
    val pillHeightFrac: Float,
)

/**
 * Full-screen transparent modal matching the exact spiral-notepad REWARDS TODAY layout.
 * Green Claim button hides immediately after claiming and swaps to the Grey Claim button.
 */
@Composable
fun RewardsTodayDialog(
    weeklyBonusAmount: Long = 60L,
    weeklyCanClaim: Boolean = true,
    weeklyClaimed: Boolean,
    promoCount: Int = 0,
    promoAmount: Long = 0L,
    promoCanClaim: Boolean? = null,
    promoClaimed: Boolean = false,
    luckyWheelDisplayText: String = "win up to 5000+",
    luckyWheelAmount: Long = 0L,
    luckyWheelCanClaim: Boolean = false,
    luckyWheelClaimed: Boolean = false,
    emailBonusAmount: Long = 0L,
    emailCanClaim: Boolean? = null,
    emailClaimed: Boolean = false,
    levelUpBonusAmount: Long = 50L,
    levelUpUnlocked: Boolean = false,
    levelUpCanClaim: Boolean? = null,
    levelUpClaimed: Boolean = false,
    monthlyBonusAmount: Long = 140L,
    monthlyUnlocked: Boolean = false,
    monthlyCanClaim: Boolean? = null,
    monthlyClaimed: Boolean = false,
    specialBonusAmount: Long = 25L,
    specialCanClaim: Boolean? = null,
    specialClaimed: Boolean = false,
    onClaimRow: (RewardTodayRowState) -> Unit,
    onDismiss: () -> Unit,
) {
    // Exact normalized vertical centers measured from bg_rewards_today_dialog.webp (540 x 889)
    val rows = remember(
        weeklyBonusAmount,
        weeklyCanClaim,
        weeklyClaimed,
        promoCount,
        promoAmount,
        promoCanClaim,
        promoClaimed,
        luckyWheelDisplayText,
        luckyWheelAmount,
        luckyWheelCanClaim,
        luckyWheelClaimed,
        emailBonusAmount,
        emailCanClaim,
        emailClaimed,
        levelUpBonusAmount,
        levelUpUnlocked,
        levelUpCanClaim,
        levelUpClaimed,
        monthlyBonusAmount,
        monthlyUnlocked,
        monthlyCanClaim,
        monthlyClaimed,
        specialBonusAmount,
        specialCanClaim,
        specialClaimed,
    ) {
        val resolvedPromoCanClaim = promoCanClaim ?: (promoAmount > 0L || promoCount > 0) && !promoClaimed
        val resolvedEmailCanClaim = emailCanClaim ?: (emailBonusAmount > 0L && !emailClaimed)
        val resolvedLevelUpCanClaim = levelUpCanClaim ?: (levelUpUnlocked && !levelUpClaimed && levelUpBonusAmount > 0L)
        val resolvedMonthlyCanClaim = monthlyCanClaim ?: (monthlyUnlocked && !monthlyClaimed && monthlyBonusAmount > 0L)
        val resolvedSpecialCanClaim = specialCanClaim ?: (!specialClaimed && specialBonusAmount > 0L)

        listOf(
            RewardTodayRowState(
                id = "weekly",
                label = "Weekly Bonus",
                valueText = "%.2f".format(weeklyBonusAmount.toDouble()),
                canClaim = weeklyCanClaim && !weeklyClaimed && weeklyBonusAmount > 0L,
                isClaimed = weeklyClaimed,
                claimAmount = weeklyBonusAmount,
                pillCenterYFrac = 0.1080f,
                pillHeightFrac = 0.0484f,
            ),
            RewardTodayRowState(
                id = "promo",
                label = "Promo Code & Voucher",
                valueText = if (promoAmount > 0L) "%.2f".format(promoAmount.toDouble()) else "x$promoCount",
                canClaim = resolvedPromoCanClaim && !promoClaimed,
                isClaimed = promoClaimed,
                claimAmount = promoAmount,
                pillCenterYFrac = 0.2621f,
                pillHeightFrac = 0.0439f,
            ),
            RewardTodayRowState(
                id = "lucky_wheel",
                label = "Lucky Wheel",
                valueText = luckyWheelDisplayText,
                canClaim = luckyWheelCanClaim && !luckyWheelClaimed && luckyWheelAmount > 0L,
                isClaimed = luckyWheelClaimed,
                claimAmount = luckyWheelAmount,
                pillCenterYFrac = 0.3915f,
                pillHeightFrac = 0.0461f,
            ),
            RewardTodayRowState(
                id = "email",
                label = "Email Bonus",
                valueText = if (emailBonusAmount > 0L) "%.2f".format(emailBonusAmount.toDouble()) else "$emailBonusAmount",
                canClaim = resolvedEmailCanClaim && !emailClaimed && emailBonusAmount > 0L,
                isClaimed = emailClaimed,
                claimAmount = emailBonusAmount,
                pillCenterYFrac = 0.5186f,
                pillHeightFrac = 0.0405f,
            ),
            RewardTodayRowState(
                id = "level_up",
                label = "Level Up Bonus",
                valueText = "%.2f".format(levelUpBonusAmount.toDouble()),
                canClaim = resolvedLevelUpCanClaim && !levelUpClaimed && levelUpBonusAmount > 0L,
                isClaimed = levelUpClaimed,
                claimAmount = levelUpBonusAmount,
                pillCenterYFrac = 0.6524f,
                pillHeightFrac = 0.0394f,
            ),
            RewardTodayRowState(
                id = "monthly",
                label = "Monthly Bonus",
                valueText = "%.2f".format(monthlyBonusAmount.toDouble()),
                canClaim = resolvedMonthlyCanClaim && !monthlyClaimed && monthlyBonusAmount > 0L,
                isClaimed = monthlyClaimed,
                claimAmount = monthlyBonusAmount,
                pillCenterYFrac = 0.7863f,
                pillHeightFrac = 0.0405f,
            ),
            RewardTodayRowState(
                id = "special",
                label = "Special Bonus",
                valueText = "%.2f".format(specialBonusAmount.toDouble()),
                canClaim = resolvedSpecialCanClaim && !specialClaimed && specialBonusAmount > 0L,
                isClaimed = specialClaimed,
                claimAmount = specialBonusAmount,
                pillCenterYFrac = 0.9201f,
                pillHeightFrac = 0.0427f,
            ),
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
        ),
    ) {
        RewardsTodayDialogContent(
            rows = rows,
            onClaimRow = onClaimRow,
            onDismiss = onDismiss,
        )
    }
}

@Composable
internal fun RewardsTodayDialogContent(
    rows: List<RewardTodayRowState>,
    onClaimRow: (RewardTodayRowState) -> Unit,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.68f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // Golden 3D Title directly above the spiral rings
            RewardsTodayGoldenTitle(
                text = "REWARDS TODAY",
                modifier = Modifier.testTag("rewards_today_title"),
            )

            Spacer(modifier = Modifier.height(2.dp))

            // Spiral-notepad reward card (exact uploaded background image 540 : 889)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}, // consume taps inside card so only outside/footer closes
                    )
                    .testTag("rewards_today_dialog_card"),
                contentAlignment = Alignment.Center,
            ) {
                val aspect = 540f / 889f
                val maxAvailableH: Dp = (maxHeight - 8.dp).coerceAtLeast(320.dp)
                val cardWidth: Dp
                val cardHeight: Dp
                if (maxWidth / maxAvailableH > aspect) {
                    cardHeight = maxAvailableH
                    cardWidth = cardHeight * aspect
                } else {
                    cardWidth = maxWidth
                    cardHeight = cardWidth / aspect
                }

                // Exact button geometry matching 260 x 96 normalized assets
                val btnWidth: Dp = cardWidth * 0.228f
                val btnHeight: Dp = btnWidth * (96f / 260f)
                val btnX: Dp = cardWidth * 0.692f

                // Exact dark pill geometry (x = 0.320..0.680 -> width 0.360)
                val pillX: Dp = cardWidth * 0.320f
                val pillWidth: Dp = cardWidth * 0.360f

                Box(
                    modifier = Modifier
                        .width(cardWidth)
                        .height(cardHeight),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.bg_rewards_today_dialog),
                        contentDescription = "Rewards Today",
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize(),
                    )

                    rows.forEach { row ->
                        val pillH = cardHeight * row.pillHeightFrac
                        val pillTop = cardHeight * row.pillCenterYFrac - (pillH / 2f)
                        val btnTop = cardHeight * row.pillCenterYFrac - (btnHeight / 2f)

                        // Amount / value text centered cleanly inside the dark pill
                        Box(
                            modifier = Modifier
                                .offset(x = pillX, y = pillTop)
                                .width(pillWidth)
                                .height(pillH)
                                .testTag("reward_value_${row.id}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            val fontSizeSp = when {
                                row.valueText.length > 10 -> (cardWidth.value * 0.031f).coerceIn(9.5f, 12.5f).sp
                                else -> (cardWidth.value * 0.044f).coerceIn(13f, 18f).sp
                            }
                            Text(
                                text = row.valueText,
                                color = Color.White,
                                fontFamily = OutfitFontFamily,
                                fontSize = fontSizeSp,
                                fontWeight = FontWeight.Black,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                style = TextStyle(
                                    shadow = Shadow(
                                        color = Color.Black.copy(alpha = 0.85f),
                                        offset = Offset(0f, 1.5f),
                                        blurRadius = 3f,
                                    ),
                                ),
                            )
                        }

                        // Claim button slot: shows GREEN when claimable, hides GREEN and shows GREY after claiming
                        val showGreenButton = row.canClaim && !row.isClaimed
                        Box(
                            modifier = Modifier
                                .offset(x = btnX, y = btnTop)
                                .width(btnWidth)
                                .height(btnHeight)
                                .clip(RoundedCornerShape(999.dp))
                                .clickable(
                                    enabled = true,
                                    onClick = { onClaimRow(row) },
                                )
                                .semantics {
                                    role = Role.Button
                                    contentDescription = if (showGreenButton) {
                                        "Claim ${row.label}"
                                    } else {
                                        "${row.label} claimed or unavailable"
                                    }
                                }
                                .testTag(
                                    if (showGreenButton) {
                                        "reward_claim_green_${row.id}"
                                    } else {
                                        "reward_claim_grey_${row.id}"
                                    },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            AnimatedContent(
                                targetState = showGreenButton,
                                transitionSpec = {
                                    fadeIn(tween(180)) togetherWith fadeOut(tween(180))
                                },
                                label = "claim_btn_swap_${row.id}",
                            ) { isGreen ->
                                Image(
                                    painter = painterResource(
                                        id = if (isGreen) {
                                            R.drawable.btn_reward_claim_green
                                        } else {
                                            R.drawable.btn_reward_claim_grey
                                        },
                                    ),
                                    contentDescription = if (isGreen) "Claim" else "Claimed",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Exact underlined footer text from reference screenshot
            Box(
                modifier = Modifier
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss,
                    )
                    .padding(horizontal = 24.dp, vertical = 10.dp)
                    .testTag("rewards_today_tap_to_close"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "TAP TO CLOSE",
                    color = Color.White,
                    fontFamily = OutfitFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp,
                    textDecoration = TextDecoration.Underline,
                    style = TextStyle(
                        shadow = Shadow(
                            color = Color.Black.copy(alpha = 0.9f),
                            offset = Offset(0f, 2f),
                            blurRadius = 6f,
                        ),
                    ),
                )
            }
        }
    }
}

@Composable
private fun RewardsTodayGoldenTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        // Dark outer outline for bold 3D pop over dimmed lobby background
        Text(
            text = text,
            color = Color(0xFF421C00),
            fontFamily = OutfitFontFamily,
            fontSize = 31.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.2.sp,
            maxLines = 1,
            style = TextStyle(
                drawStyle = Stroke(
                    width = 7f,
                    join = StrokeJoin.Round,
                ),
            ),
        )
        // Golden metallic gradient fill
        Text(
            text = text,
            fontFamily = OutfitFontFamily,
            fontSize = 31.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.2.sp,
            maxLines = 1,
            style = TextStyle(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFF8B0),
                        Color(0xFFFFD338),
                        Color(0xFFE68A00),
                    ),
                ),
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.65f),
                    offset = Offset(0f, 3f),
                    blurRadius = 6f,
                ),
            ),
        )
    }
}
