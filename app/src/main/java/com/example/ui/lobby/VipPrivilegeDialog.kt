package com.example.ui.lobby

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.firebase.FsVipTier
import com.example.ui.theme.OutfitFontFamily
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.Locale

private const val VIP_FRAME_ASPECT = 950f / 1656f
private const val DEMO_VIP_DEPOSIT_INR = 2380.0

data class VipTierSpec(
    val level: Int,
    val targetDeposit: Double,
    val levelUpBonus: Long,
    val weeklyBonus: Long,
    val monthlyBonus: Long,
)

private val defaultVipSpecs = listOf(
    VipTierSpec(level = 1, targetDeposit = 500.0, levelUpBonus = 20L, weeklyBonus = 25L, monthlyBonus = 60L),
    VipTierSpec(level = 2, targetDeposit = 1500.0, levelUpBonus = 35L, weeklyBonus = 40L, monthlyBonus = 100L),
    VipTierSpec(level = 3, targetDeposit = 5000.0, levelUpBonus = 50L, weeklyBonus = 60L, monthlyBonus = 160L),
    VipTierSpec(level = 4, targetDeposit = 10000.0, levelUpBonus = 100L, weeklyBonus = 110L, monthlyBonus = 280L),
    VipTierSpec(level = 5, targetDeposit = 25000.0, levelUpBonus = 180L, weeklyBonus = 200L, monthlyBonus = 500L),
    VipTierSpec(level = 6, targetDeposit = 50000.0, levelUpBonus = 300L, weeklyBonus = 350L, monthlyBonus = 900L),
    VipTierSpec(level = 7, targetDeposit = 100000.0, levelUpBonus = 550L, weeklyBonus = 600L, monthlyBonus = 1600L),
    VipTierSpec(level = 8, targetDeposit = 200000.0, levelUpBonus = 1000L, weeklyBonus = 1100L, monthlyBonus = 2800L),
    VipTierSpec(level = 9, targetDeposit = 350000.0, levelUpBonus = 1600L, weeklyBonus = 1800L, monthlyBonus = 4500L),
    VipTierSpec(level = 10, targetDeposit = 500000.0, levelUpBonus = 2500L, weeklyBonus = 3000L, monthlyBonus = 7500L),
)

private fun resolveVipTierSpec(level: Int, adminTiers: List<FsVipTier>): VipTierSpec {
    val clamped = level.coerceIn(1, 10)
    val base = defaultVipSpecs.firstOrNull { it.level == clamped } ?: defaultVipSpecs[2]
    val adminMatch = adminTiers.firstOrNull { it.level == clamped }
    if (adminMatch == null) return base
    val resolvedTarget = if (adminMatch.minPoints > 0L) adminMatch.minPoints.toDouble() else base.targetDeposit
    val resolvedLevelUp = if (adminMatch.dailyBonus > 0L) adminMatch.dailyBonus else base.levelUpBonus
    val resolvedWeekly = if (adminMatch.dailyBonus > 0L) (adminMatch.dailyBonus * 1.2).toLong().coerceAtLeast(1L) else base.weeklyBonus
    val resolvedMonthly = if (adminMatch.dailyBonus > 0L) (adminMatch.dailyBonus * 3.2).toLong().coerceAtLeast(1L) else base.monthlyBonus
    return VipTierSpec(
        level = clamped,
        targetDeposit = resolvedTarget,
        levelUpBonus = resolvedLevelUp,
        weeklyBonus = resolvedWeekly,
        monthlyBonus = resolvedMonthly,
    )
}

@Composable
fun VipPrivilegeDialog(
    currentDepositAmount: Double,
    adminVipTiers: List<FsVipTier> = emptyList(),
    claimedLevelUp: Boolean = false,
    claimedWeekly: Boolean = false,
    claimedMonthly: Boolean = false,
    initialLevel: Int = 3,
    onUpgradeClick: () -> Unit,
    onClaimBonus: (bonusType: String, amount: Long) -> Unit,
    onHelpClick: () -> Unit,
    onSupportClick: () -> Unit,
    onDismiss: () -> Unit,
) {
    // Use real user deposits when available; fall back to demo ₹2,380.00 so the VIP bar looks populated
    val displayDeposit = if (currentDepositAmount > 0.0) currentDepositAmount else DEMO_VIP_DEPOSIT_INR
    var selectedLevel by remember { mutableIntStateOf(initialLevel.coerceIn(1, 10)) }
    val activeSpec = remember(selectedLevel, adminVipTiers) {
        resolveVipTierSpec(selectedLevel, adminVipTiers)
    }
    val nextLevel = (selectedLevel + 1).coerceAtMost(11)

    // Live ticking Weekly Bonus countdown (starts at 06:05:22 matching reference look)
    var weeklySecondsLeft by remember { mutableLongStateOf((6 * 3600L) + (5 * 60L) + 22L) }
    LaunchedEffect(Unit) {
        while (weeklySecondsLeft > 0L) {
            delay(1000L)
            weeklySecondsLeft = (weeklySecondsLeft - 1L).coerceAtLeast(0L)
        }
    }
    val weeklyCountdownText = remember(weeklySecondsLeft) {
        val h = weeklySecondsLeft / 3600L
        val m = (weeklySecondsLeft % 3600L) / 60L
        val s = weeklySecondsLeft % 60L
        String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
    }
    val monthlyDateText = remember {
        val cal = Calendar.getInstance()
        val year = if (cal.get(Calendar.MONTH) == Calendar.DECEMBER) cal.get(Calendar.YEAR) + 1 else cal.get(Calendar.YEAR)
        val month = if (cal.get(Calendar.DAY_OF_MONTH) >= 10) ((cal.get(Calendar.MONTH) + 1) % 12) + 1 else cal.get(Calendar.MONTH) + 1
        String.format(Locale.US, "10/%d/%d 00:10:00", month, year)
    }

    val rawProgress = (displayDeposit / activeSpec.targetDeposit.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 550),
        label = "vip_deposit_progress",
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
        ),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.72f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                )
                .systemBarsPadding()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            val density = LocalDensity.current
            val availW = maxWidth
            val availH = maxHeight
            val tapToCloseReserve = 42.dp
            val maxCardH = (availH - tapToCloseReserve).coerceAtLeast(240.dp)
            val maxCardW = availW.coerceAtMost(430.dp)

            val (cardW, cardH) = if (maxCardW / maxCardH > VIP_FRAME_ASPECT) {
                (maxCardH * VIP_FRAME_ASPECT) to maxCardH
            } else {
                maxCardW to (maxCardW / VIP_FRAME_ASPECT)
            }

            // Proportional scaling factor relative to a baseline 360.dp wide frame
            val uiScale = (cardW / 360.dp).coerceIn(0.75f, 1.18f)

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier = Modifier
                        .width(cardW)
                        .height(cardH)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        ),
                ) {
                    // Blank emerald-gold VIP background artwork provided by user
                    Image(
                        painter = painterResource(id = R.drawable.bg_vip_dialog),
                        contentDescription = "VIP privileges frame",
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize(),
                    )

                    // Left shield badge label (updates dynamically when level != 3; always shows "VIP")
                    VipShieldOverlay(
                        level = selectedLevel,
                        showNumberOverride = selectedLevel != 3,
                        scale = uiScale,
                        modifier = Modifier
                            .offset(x = cardW * 0.125f, y = cardH * 0.148f)
                            .size(width = cardW * 0.118f, height = cardH * 0.075f),
                    )

                    // Right shield badge label (updates dynamically when level != 3; always shows "VIP")
                    VipShieldOverlay(
                        level = nextLevel,
                        showNumberOverride = selectedLevel != 3,
                        scale = uiScale,
                        modifier = Modifier
                            .offset(x = cardW * 0.766f, y = cardH * 0.148f)
                            .size(width = cardW * 0.118f, height = cardH * 0.075f),
                    )

                    // Progress bar slot (exact measured bounds: x=0.284..0.741, y=0.176..0.201)
                    Box(
                        modifier = Modifier
                            .offset(x = cardW * 0.284f, y = cardH * 0.176f)
                            .width(cardW * 0.457f)
                            .height(cardH * 0.025f)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF032312))
                            .border(1.dp, Color(0xFF8C7B32).copy(alpha = 0.65f), RoundedCornerShape(50)),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(fraction = animatedProgress.coerceAtLeast(0.06f))
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color(0xFFFFF3B0),
                                            Color(0xFFF3C655),
                                            Color(0xFFC58A1E),
                                        ),
                                    ),
                                ),
                        )
                        Text(
                            text = "Current deposit:${String.format(Locale.US, "%,.2f", displayDeposit)}",
                            color = Color.White,
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = with(density) { (10.2f * uiScale).sp },
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Clip,
                            style = TextStyle(
                                shadow = Shadow(
                                    color = Color(0xEE000000),
                                    offset = Offset(0f, 1.5f),
                                    blurRadius = 3f,
                                ),
                            ),
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(horizontal = 4.dp),
                        )
                    }

                    // Subtitle above the target deposit pill
                    Box(
                        modifier = Modifier
                            .offset(x = cardW * 0.08f, y = cardH * 0.228f)
                            .width(cardW * 0.84f)
                            .height(cardH * 0.042f),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "You can enjoy VIP privileges with total deposit",
                            color = Color.White,
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = (11.5f * uiScale).sp,
                            maxLines = 1,
                            textAlign = TextAlign.Center,
                            style = TextStyle(
                                shadow = Shadow(
                                    color = Color(0xCC001A0E),
                                    offset = Offset(0f, 2f),
                                    blurRadius = 4f,
                                ),
                            ),
                        )
                    }

                    // Target deposit dark pill slot (x=0.224..0.776, y=0.273..0.316)
                    Box(
                        modifier = Modifier
                            .offset(x = cardW * 0.224f, y = cardH * 0.273f)
                            .width(cardW * 0.552f)
                            .height(cardH * 0.043f),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "₹${String.format(Locale.US, "%,.2f", activeSpec.targetDeposit)}",
                            color = Color(0xFFFFD84D),
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = (20.5f * uiScale).sp,
                            maxLines = 1,
                            letterSpacing = 0.5.sp,
                            style = TextStyle(
                                shadow = Shadow(
                                    color = Color(0xDD000000),
                                    offset = Offset(0f, 2f),
                                    blurRadius = 4f,
                                ),
                            ),
                        )
                    }

                    // Large inner emerald gold-bordered box content (x=0.094..0.902, y=0.335..0.778)
                    Column(
                        modifier = Modifier
                            .offset(x = cardW * 0.098f, y = cardH * 0.340f)
                            .width(cardW * 0.800f)
                            .height(cardH * 0.432f)
                            .padding(horizontal = (8.dp * uiScale), vertical = (4.dp * uiScale)),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "VIP  Privileges",
                            color = Color(0xFFFFDF4D),
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = (18.5f * uiScale).sp,
                            style = TextStyle(
                                shadow = Shadow(
                                    color = Color(0xAA001C10),
                                    offset = Offset(0f, 2f),
                                    blurRadius = 3f,
                                ),
                            ),
                        )

                        Spacer(modifier = Modifier.height(5.dp * uiScale))

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp * uiScale),
                            verticalArrangement = Arrangement.spacedBy(2.5.dp * uiScale),
                        ) {
                            VipBulletLine(
                                scale = uiScale,
                                text = buildAnnotatedString {
                                    append("Weekly Bonus:Login every ")
                                    withStyle(SpanStyle(color = Color(0xFFFFE53B), fontWeight = FontWeight.ExtraBold)) {
                                        append("Wednesday")
                                    }
                                    append(" to claim Weekly Bonus.")
                                },
                            )
                            VipBulletLine(
                                scale = uiScale,
                                text = buildAnnotatedString {
                                    append("Monthly Bonus:Login every ")
                                    withStyle(SpanStyle(color = Color(0xFFFFE53B), fontWeight = FontWeight.ExtraBold)) {
                                        append("10th")
                                    }
                                    append(" to claim Monthly bonus.")
                                },
                            )
                            VipBulletLine(
                                scale = uiScale,
                                text = buildAnnotatedString {
                                    append("Level Up Bonus: upgrade to next level to claim Level up bonus.")
                                },
                            )
                        }

                        Spacer(modifier = Modifier.height(7.dp * uiScale))

                        // 3 glossy stacked VIP bonus cards
                        val cardSpacing = 6.dp * uiScale
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            verticalArrangement = Arrangement.spacedBy(cardSpacing),
                        ) {
                            VipBonusRewardCard(
                                title = "Level Up Bonus",
                                subtitle = if (claimedLevelUp) "Claimed" else null,
                                amount = activeSpec.levelUpBonus,
                                isClaimed = claimedLevelUp,
                                gradientColors = listOf(Color(0xFFEA6E40), Color(0xFFD24D2D)),
                                borderColor = Color(0xFFFFC19A),
                                boxColor = Color(0xFF3A1812),
                                scale = uiScale,
                                iconContent = { VipLevelUpEmblem(modifier = Modifier.size(40.dp * uiScale)) },
                                onClick = { onClaimBonus("Level Up Bonus", activeSpec.levelUpBonus) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("vip_bonus_levelup"),
                            )
                            VipBonusRewardCard(
                                title = "Weekly Bonus",
                                subtitle = if (claimedWeekly) "Claimed" else weeklyCountdownText,
                                amount = activeSpec.weeklyBonus,
                                isClaimed = claimedWeekly,
                                gradientColors = listOf(Color(0xFF2875C1), Color(0xFF144B86)),
                                borderColor = Color(0xFF83C5FF),
                                boxColor = Color(0xFF0A2444),
                                scale = uiScale,
                                iconContent = { VipSilverChestEmblem(modifier = Modifier.size(42.dp * uiScale)) },
                                onClick = { onClaimBonus("Weekly Bonus", activeSpec.weeklyBonus) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("vip_bonus_weekly"),
                            )
                            VipBonusRewardCard(
                                title = "Monthly Bonus",
                                subtitle = if (claimedMonthly) "Claimed" else monthlyDateText,
                                amount = activeSpec.monthlyBonus,
                                isClaimed = claimedMonthly,
                                gradientColors = listOf(Color(0xFF1D699E), Color(0xFF0E3D66)),
                                borderColor = Color(0xFF7BC0F0),
                                boxColor = Color(0xFF0A2444),
                                scale = uiScale,
                                iconContent = { VipSilverChestEmblem(modifier = Modifier.size(42.dp * uiScale)) },
                                onClick = { onClaimBonus("Monthly Bonus", activeSpec.monthlyBonus) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("vip_bonus_monthly"),
                            )
                        }
                    }

                    // Invisible aligned hitboxes over built-in frame buttons (all >= 48.dp touch target)
                    Box(
                        modifier = Modifier
                            .offset(x = (cardW * 0.053f) - 24.dp, y = (cardH * 0.530f) - 24.dp)
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(role = Role.Button) {
                                if (selectedLevel > 1) selectedLevel -= 1 else selectedLevel = 10
                            }
                            .semantics { contentDescription = "Previous VIP level" }
                            .testTag("vip_dialog_prev"),
                    )
                    Box(
                        modifier = Modifier
                            .offset(x = (cardW * 0.947f) - 24.dp, y = (cardH * 0.525f) - 24.dp)
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(role = Role.Button) {
                                if (selectedLevel < 10) selectedLevel += 1 else selectedLevel = 1
                            }
                            .semantics { contentDescription = "Next VIP level" }
                            .testTag("vip_dialog_next"),
                    )

                    // Bottom-left Help (?) button hitbox
                    Box(
                        modifier = Modifier
                            .offset(x = (cardW * 0.133f) - 24.dp, y = (cardH * 0.838f) - 24.dp)
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(role = Role.Button, onClick = onHelpClick)
                            .semantics { contentDescription = "VIP rules and help" }
                            .testTag("vip_dialog_help"),
                    )

                    // Bottom-center glossy gold Upgrade button hitbox
                    Box(
                        modifier = Modifier
                            .offset(x = cardW * 0.308f, y = cardH * 0.802f)
                            .width(cardW * 0.393f)
                            .height((cardH * 0.092f).coerceAtLeast(48.dp))
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(role = Role.Button, onClick = onUpgradeClick)
                            .semantics { contentDescription = "Upgrade VIP level" }
                            .testTag("vip_dialog_upgrade"),
                    )

                    // Bottom-right green headset customer service hitbox
                    Box(
                        modifier = Modifier
                            .offset(x = (cardW * 0.877f) - 24.dp, y = (cardH * 0.854f) - 24.dp)
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(role = Role.Button, onClick = onSupportClick)
                            .semantics { contentDescription = "Customer support" }
                            .testTag("vip_dialog_support"),
                    )
                }

                // Underlined "TAP TO CLOSE" right beneath the ornate frame
                Box(
                    modifier = Modifier
                        .height(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(role = Role.Button, onClick = onDismiss)
                        .padding(horizontal = 24.dp)
                        .testTag("vip_dialog_close"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "TAP TO CLOSE",
                        color = Color.White,
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        letterSpacing = 1.sp,
                        textDecoration = TextDecoration.Underline,
                        style = TextStyle(
                            shadow = Shadow(
                                color = Color(0xCC000000),
                                offset = Offset(0f, 2f),
                                blurRadius = 5f,
                            ),
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun VipShieldOverlay(
    level: Int,
    showNumberOverride: Boolean,
    scale: Float,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        if (showNumberOverride) {
            Box(
                modifier = Modifier
                    .padding(bottom = 10.dp * scale)
                    .size(width = 24.dp * scale, height = 24.dp * scale)
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF1A4B9C), Color(0xFF0A2A66)),
                        ),
                    )
                    .border(1.dp, Color(0xFFB3DCFF), RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = level.toString(),
                    color = Color.White,
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = (if (level >= 10) 13f else 16f).times(scale).sp,
                    style = TextStyle(
                        shadow = Shadow(color = Color.Black, offset = Offset(0f, 1.5f), blurRadius = 3f),
                    ),
                )
            }
        }
        // Crisp "VIP" ribbon across the bottom of the shield matching reference screenshot
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 2.dp * scale)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xCC0D2859))
                .padding(horizontal = 4.dp * scale),
        ) {
            Text(
                text = "VIP",
                color = Color(0xFFEAF6FF),
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = (8.5f * scale).sp,
                letterSpacing = 0.8.sp,
            )
        }
    }
}

@Composable
private fun VipBulletLine(
    text: androidx.compose.ui.text.AnnotatedString,
    scale: Float,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(5.dp * scale),
    ) {
        Canvas(
            modifier = Modifier
                .padding(top = 3.5.dp * scale)
                .size(8.dp * scale),
        ) {
            val w = size.width
            val h = size.height
            val diamond = Path().apply {
                moveTo(w / 2f, 0f)
                lineTo(w, h / 2f)
                lineTo(w / 2f, h)
                lineTo(0f, h / 2f)
                close()
            }
            drawPath(
                path = diamond,
                brush = Brush.linearGradient(listOf(Color(0xFF8CFFCE), Color(0xFF1CB878))),
            )
            drawPath(
                path = diamond,
                color = Color(0xFF0A4D34),
                style = Stroke(width = 1f),
            )
        }
        Text(
            text = text,
            color = Color(0xFFECFFF5),
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (9.8f * scale).sp,
            lineHeight = (12.2f * scale).sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun VipBonusRewardCard(
    title: String,
    subtitle: String?,
    amount: Long,
    isClaimed: Boolean,
    gradientColors: List<Color>,
    borderColor: Color,
    boxColor: Color,
    scale: Float,
    iconContent: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .shadow(3.dp, RoundedCornerShape(8.dp * scale)),
        shape = RoundedCornerShape(8.dp * scale),
        color = Color.Transparent,
        border = BorderStroke(1.2.dp, borderColor.copy(alpha = 0.85f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.horizontalGradient(gradientColors)),
        ) {
            // Subtle diamond pattern overlay matching reference cards
            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = 18.dp.toPx() * scale
                val half = step / 2f
                val patternColor = Color.White.copy(alpha = 0.06f)
                var x = -half
                while (x < size.width + step) {
                    var y = -half
                    while (y < size.height + step) {
                        val path = Path().apply {
                            moveTo(x + half, y)
                            lineTo(x + step, y + half)
                            lineTo(x + half, y + step)
                            lineTo(x, y + half)
                            close()
                        }
                        drawPath(path, color = patternColor)
                        y += step
                    }
                    x += step
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 7.dp * scale, vertical = 4.dp * scale),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Left emblem icon
                Box(
                    modifier = Modifier.width(46.dp * scale),
                    contentAlignment = Alignment.Center,
                ) {
                    iconContent()
                }

                // Title & countdown/date
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 6.dp * scale),
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = title,
                        color = Color(0xFFFFF0C2),
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = (13.2f * scale).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            shadow = Shadow(
                                color = Color(0xAA000000),
                                offset = Offset(0f, 1.5f),
                                blurRadius = 2.5f,
                            ),
                        ),
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(2.dp * scale))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp * scale),
                        ) {
                            Icon(
                                imageVector = if (isClaimed) Icons.Rounded.Check else Icons.Rounded.AccessTime,
                                contentDescription = null,
                                tint = if (isClaimed) Color(0xFF7CFFB2) else Color.White,
                                modifier = Modifier.size(11.dp * scale),
                            )
                            Text(
                                text = subtitle,
                                color = if (isClaimed) Color(0xFF7CFFB2) else Color.White,
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = (9.8f * scale).sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                            )
                        }
                    }
                }

                // Right dark reward box with gold coins + green check + amount
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(50.dp * scale)
                        .clip(RoundedCornerShape(6.dp * scale))
                        .background(boxColor)
                        .border(1.dp, Color(0xFF6B5324).copy(alpha = 0.65f), RoundedCornerShape(6.dp * scale)),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            VipGoldCoinStack(modifier = Modifier.size(width = 30.dp * scale, height = 22.dp * scale))
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = if (isClaimed) "Claimed" else "Bonus ready",
                                tint = if (isClaimed) Color(0xFF73FF61) else Color(0xFF76E82B),
                                modifier = Modifier
                                    .size(22.dp * scale)
                                    .offset(y = (-2).dp * scale),
                            )
                        }
                        Text(
                            text = amount.toString(),
                            color = Color(0xFFFFD84D),
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = (9.8f * scale).sp,
                            maxLines = 1,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VipLevelUpEmblem(modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Upward silver-white arrow
            val arrow = Path().apply {
                moveTo(w * 0.50f, h * 0.04f)
                lineTo(w * 0.88f, h * 0.44f)
                lineTo(w * 0.70f, h * 0.44f)
                lineTo(w * 0.70f, h * 0.84f)
                lineTo(w * 0.30f, h * 0.84f)
                lineTo(w * 0.30f, h * 0.44f)
                lineTo(w * 0.12f, h * 0.44f)
                close()
            }
            drawPath(
                path = arrow,
                color = Color(0xFF5D2114),
                style = Stroke(width = w * 0.09f, join = StrokeJoin.Round),
            )
            drawPath(
                path = arrow,
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFFFFFFF), Color(0xFFDDE3EC), Color(0xFF9AA7B8)),
                ),
            )
        }
        Text(
            text = "VIP",
            color = Color.White,
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 11.sp,
            style = TextStyle(
                shadow = Shadow(color = Color(0xFF3E1810), offset = Offset(0f, 1.5f), blurRadius = 2.5f),
            ),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 3.dp),
        )
    }
}

@Composable
private fun VipSilverChestEmblem(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Chest body
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFE7EEF6), Color(0xFF9AA8B8))),
            topLeft = Offset(w * 0.08f, h * 0.44f),
            size = Size(w * 0.84f, h * 0.48f),
            cornerRadius = CornerRadius(4f, 4f),
        )
        drawRoundRect(
            color = Color(0xFF3A495A),
            topLeft = Offset(w * 0.08f, h * 0.44f),
            size = Size(w * 0.84f, h * 0.48f),
            cornerRadius = CornerRadius(4f, 4f),
            style = Stroke(width = w * 0.04f),
        )
        // Dark horizontal chest slit
        drawRect(
            color = Color(0xFF425163),
            topLeft = Offset(w * 0.14f, h * 0.62f),
            size = Size(w * 0.72f, h * 0.08f),
        )
        // Piled silver coins on top
        val coins = listOf(
            Offset(w * 0.30f, h * 0.38f),
            Offset(w * 0.50f, h * 0.34f),
            Offset(w * 0.70f, h * 0.38f),
            Offset(w * 0.40f, h * 0.25f),
            Offset(w * 0.60f, h * 0.27f),
            Offset(w * 0.52f, h * 0.18f),
        )
        coins.forEach { c ->
            drawOval(
                color = Color(0xFF56687A),
                topLeft = Offset(c.x - w * 0.14f, c.y - h * 0.06f),
                size = Size(w * 0.28f, h * 0.14f),
            )
            drawOval(
                brush = Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFBCC8D6))),
                topLeft = Offset(c.x - w * 0.13f, c.y - h * 0.08f),
                size = Size(w * 0.26f, h * 0.12f),
            )
        }
    }
}

@Composable
private fun VipGoldCoinStack(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val coinW = w * 0.46f
        val coinH = h * 0.26f
        fun drawStack(cx: Float, layers: Int) {
            for (i in 0 until layers) {
                val y = h * 0.80f - i * (h * 0.18f)
                drawOval(
                    color = Color(0xFF8C5A08),
                    topLeft = Offset(cx - coinW / 2f, y - coinH / 2f + 1.5f),
                    size = Size(coinW, coinH),
                )
                drawOval(
                    brush = Brush.verticalGradient(listOf(Color(0xFFFFF08A), Color(0xFFD69419))),
                    topLeft = Offset(cx - coinW / 2f, y - coinH / 2f),
                    size = Size(coinW, coinH),
                )
            }
        }
        drawStack(w * 0.34f, 3)
        drawStack(w * 0.66f, 4)
    }
}
