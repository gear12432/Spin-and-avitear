package com.example.ui.lobby

import android.content.Context
import android.content.Intent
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.firebase.InviteRewardConfig
import com.example.ui.theme.OutfitFontFamily
import java.util.Locale

private val FreeCashRuleLines = listOf(
    "1.Invite 10 users (apply your code) to withdraw ₹200.00 (every 10 invites)",
    "2.After your friends play games,you will randomly get ₹0.01~₹20.00",
    "3.After players play games,you will randomly get 2X ₹0.01~₹20.00",
    "4.When your friends deposited,you will randomly get ₹0.1~₹20.00.(every time)",
    "5.When players deposited,you will randomly get 2X ₹0.1~₹20.00.",
)

/**
 * Full-screen Free Cash modal matching the uploaded reference frame pixel-for-pixel.
 * Every 10 valid invites (promo/invite code applied) unlocks ₹200.00 withdrawable cash.
 */
@Composable
fun FreeCashDialog(
    referralCode: String,
    inviteUrlBase: String = InviteRewardConfig.DEFAULT_INVITE_BASE_URL,
    activatedCash: Double = 0.0,
    targetWithdrawAmount: Double = 200.00,
    invitesInCurrentBatch: Int = 0,
    onWithdrawClick: () -> Unit,
    onInvitationListClick: () -> Unit,
    onShareResult: (whatsappOnly: Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val remaining = (targetWithdrawAmount - activatedCash).coerceAtLeast(0.0)
    val safeCode = referralCode.ifBlank { "SPIN567VIP" }
    val inviteUrl = remember(inviteUrlBase, safeCode) {
        InviteRewardConfig(inviteUrl = inviteUrlBase).buildShareUrl(safeCode)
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
                .background(Color.Black.copy(alpha = 0.74f))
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
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                val aspect = 480f / 720f
                val cardWidth: Dp
                val cardHeight: Dp
                if (maxWidth / maxHeight > aspect) {
                    cardHeight = maxHeight.coerceAtMost(780.dp)
                    cardWidth = cardHeight * aspect
                } else {
                    cardWidth = maxWidth.coerceAtMost(450.dp)
                    cardHeight = cardWidth / aspect
                }

                val cashValueText = remember(activatedCash) {
                    String.format(Locale.US, "%.2f", activatedCash)
                }
                val remainingText = remember(remaining) {
                    String.format(Locale.US, "%.2f", remaining)
                }
                val targetText = remember(targetWithdrawAmount) {
                    String.format(Locale.US, "%.0f", targetWithdrawAmount)
                }

                Box(
                    modifier = Modifier
                        .width(cardWidth)
                        .height(cardHeight)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}, // consume inside taps
                        )
                        .testTag("free_cash_dialog_card"),
                ) {
                    // Exact uploaded Free Cash dialog frame background
                    Image(
                        painter = painterResource(id = R.drawable.bg_free_cash_dialog),
                        contentDescription = "Free Cash",
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize(),
                    )

                    // Big bold 3D gold cash amount centered cleanly inside the purple pill
                    Box(
                        modifier = Modifier
                            .offset(x = cardWidth * 0.175f, y = cardHeight * 0.386f)
                            .width(cardWidth * 0.650f)
                            .height(cardHeight * 0.056f)
                            .testTag("free_cash_amount_value"),
                        contentAlignment = Alignment.Center,
                    ) {
                        val fontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
                        val amtSize = ((cardWidth.value * 0.058f).coerceIn(18f, 23f) / fontScale).sp
                        val noPad = PlatformTextStyle(includeFontPadding = false)
                        // Outer stroke for bold 3D contrast
                        Text(
                            text = cashValueText,
                            color = Color(0xFF4F1D00),
                            fontFamily = OutfitFontFamily,
                            fontSize = amtSize,
                            lineHeight = amtSize,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.6.sp,
                            maxLines = 1,
                            style = TextStyle(
                                platformStyle = noPad,
                                drawStyle = Stroke(
                                    width = 5f,
                                    join = StrokeJoin.Round,
                                ),
                            ),
                        )
                        // Golden metallic gradient fill
                        Text(
                            text = cashValueText,
                            fontFamily = OutfitFontFamily,
                            fontSize = amtSize,
                            lineHeight = amtSize,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.6.sp,
                            maxLines = 1,
                            style = TextStyle(
                                platformStyle = noPad,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFFFFFA9C),
                                        Color(0xFFFFD829),
                                        Color(0xFFFFA000),
                                    ),
                                ),
                                shadow = Shadow(
                                    color = Color.Black.copy(alpha = 0.72f),
                                    offset = Offset(0f, 1.5f),
                                    blurRadius = 3f,
                                ),
                            ),
                        )
                    }

                    // Dynamic "Only need ₹X.XX to withdraw ₹300" centered inside black pill
                    Box(
                        modifier = Modifier
                            .offset(x = cardWidth * 0.165f, y = cardHeight * 0.456f)
                            .width(cardWidth * 0.670f)
                            .height(cardHeight * 0.032f)
                            .testTag("free_cash_need_label"),
                        contentAlignment = Alignment.Center,
                    ) {
                        val needSize = (cardWidth.value * 0.035f).coerceIn(10.5f, 14.5f).sp
                        Text(
                            text = buildAnnotatedString {
                                if (remaining <= 0.0) {
                                    withStyle(SpanStyle(color = Color(0xFF4CFF9E), fontWeight = FontWeight.ExtraBold)) {
                                        append("Ready! Tap Withdraw ")
                                    }
                                    withStyle(SpanStyle(color = Color(0xFFFFDF38), fontWeight = FontWeight.ExtraBold)) {
                                        append("₹$targetText")
                                    }
                                } else {
                                    withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) {
                                        append("Need ")
                                    }
                                    withStyle(SpanStyle(color = Color(0xFFFFDF38), fontWeight = FontWeight.ExtraBold)) {
                                        append("₹$remainingText")
                                    }
                                    withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) {
                                        append(" ($invitesInCurrentBatch/10) • ")
                                    }
                                    withStyle(SpanStyle(color = Color(0xFFFFDF38), fontWeight = FontWeight.ExtraBold)) {
                                        append("₹$targetText")
                                    }
                                }
                            },
                            fontFamily = OutfitFontFamily,
                            fontSize = needSize,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                        )
                    }

                    // Blue "Withdraw" button hotspot
                    Box(
                        modifier = Modifier
                            .offset(x = cardWidth * 0.156f, y = cardHeight * 0.487f)
                            .width(cardWidth * 0.336f)
                            .height(cardHeight * 0.066f)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(onClick = onWithdrawClick)
                            .semantics {
                                role = Role.Button
                                contentDescription = "Withdraw Free Cash"
                            }
                            .testTag("free_cash_withdraw_btn"),
                    )

                    // Orange "Invitation List" button hotspot
                    Box(
                        modifier = Modifier
                            .offset(x = cardWidth * 0.503f, y = cardHeight * 0.487f)
                            .width(cardWidth * 0.336f)
                            .height(cardHeight * 0.070f)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(onClick = onInvitationListClick)
                            .semantics {
                                role = Role.Button
                                contentDescription = "Open Invitation List"
                            }
                            .testTag("free_cash_invitation_list_btn"),
                    )

                    // Green "Share to friends" button hotspot
                    Box(
                        modifier = Modifier
                            .offset(x = cardWidth * 0.068f, y = cardHeight * 0.568f)
                            .width(cardWidth * 0.428f)
                            .height(cardHeight * 0.080f)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable {
                                shareFreeCashLink(context, inviteUrl, whatsappOnly = false)
                                onShareResult(false)
                            }
                            .semantics {
                                role = Role.Button
                                contentDescription = "Share to friends"
                            }
                            .testTag("free_cash_share_friends_btn"),
                    )

                    // Green "Share to players" (2X extra) button hotspot
                    Box(
                        modifier = Modifier
                            .offset(x = cardWidth * 0.502f, y = cardHeight * 0.552f)
                            .width(cardWidth * 0.430f)
                            .height(cardHeight * 0.096f)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable {
                                shareFreeCashLink(context, inviteUrl, whatsappOnly = true)
                                onShareResult(true)
                            }
                            .semantics {
                                role = Role.Button
                                contentDescription = "Share to players for 2X extra"
                            }
                            .testTag("free_cash_share_players_btn"),
                    )

                    // Glowing blue rules box: exact 5 diamond-bullet green rules + bottom Notice
                    val rulesFontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
                    val ruleFontSize = ((cardWidth.value * 0.0265f).coerceIn(8.5f, 10.5f) / rulesFontScale).sp
                    val ruleLineHeight = (ruleFontSize.value * 1.18f).sp
                    val ruleTextPad = PlatformTextStyle(includeFontPadding = false)

                    Column(
                        modifier = Modifier
                            .offset(x = cardWidth * 0.088f, y = cardHeight * 0.663f)
                            .width(cardWidth * 0.824f)
                            .height(cardHeight * 0.246f)
                            .padding(horizontal = 4.dp, vertical = 3.dp)
                            .testTag("free_cash_rules_box"),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            FreeCashRuleLines.forEach { line ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    // Crisp emerald diamond bullet matching reference screenshot
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 2.5.dp)
                                            .size(6.dp)
                                            .rotate(45f)
                                            .background(
                                                brush = Brush.linearGradient(
                                                    colors = listOf(Color(0xFFB7FFD8), Color(0xFF1CE87C)),
                                                ),
                                            ),
                                    )
                                    Text(
                                        text = line,
                                        color = Color(0xFF56F6A1),
                                        fontFamily = OutfitFontFamily,
                                        fontSize = ruleFontSize,
                                        fontWeight = FontWeight.SemiBold,
                                        lineHeight = ruleLineHeight,
                                        style = TextStyle(
                                            platformStyle = ruleTextPad,
                                            shadow = Shadow(
                                                color = Color.Black.copy(alpha = 0.65f),
                                                offset = Offset(0f, 1f),
                                                blurRadius = 2f,
                                            ),
                                        ),
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }

                        Text(
                            text = "Notice:Only inviting new device user is valid.",
                            color = Color(0xFF3DF590),
                            fontFamily = OutfitFontFamily,
                            fontSize = (ruleFontSize.value * 0.96f).sp,
                            lineHeight = (ruleFontSize.value * 1.1f).sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            style = TextStyle(
                                platformStyle = ruleTextPad,
                                shadow = Shadow(
                                    color = Color.Black.copy(alpha = 0.7f),
                                    offset = Offset(0f, 1f),
                                    blurRadius = 2f,
                                ),
                            ),
                        )
                    }

                    // Bottom red "TAP TO CLOSE" button hotspot
                    Box(
                        modifier = Modifier
                            .offset(x = cardWidth * 0.230f, y = cardHeight * 0.922f)
                            .width(cardWidth * 0.540f)
                            .height(cardHeight * 0.064f)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(onClick = onDismiss)
                            .semantics {
                                role = Role.Button
                                contentDescription = "Tap to close"
                            }
                            .testTag("free_cash_tap_to_close_btn"),
                    )
                }
            }
        }
    }
}

private fun shareFreeCashLink(context: Context, link: String, whatsappOnly: Boolean) {
    val text = "Get ₹200 Free Cash on Spin 567! Invite 10 friends with my link: $link"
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
    val chooser = Intent.createChooser(fallback, "Share Free Cash Link").apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(chooser) }
}
