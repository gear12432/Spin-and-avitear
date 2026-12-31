package com.example.ui.colorgame

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.teenpatti.TpGold

internal data class ColorWinDialogInfo(
    val winningOption: ColorBetOption,
    val userName: String,
    val betAmount: Long,
    val winAmount: Long,
)

/**
 * Celebratory Color Game Winner Dialog using the user's uploaded royal crown + red WINNER ribbon
 * + blank emerald felt + gold bottom button capsule image (bg_color_winner_dialog.png).
 */
@Composable
internal fun ColorGameWinnerDialog(
    info: ColorWinDialogInfo,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "color_win_dialog_pulse")
    val scalePulse by infinite.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(680, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "dialog_scale_pulse",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .clickable(enabled = false, onClick = {})
            .testTag("color_game_winner_dialog"),
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .widthIn(max = 380.dp)
                .aspectRatio(920f / 608f)
                .scale(scalePulse),
        ) {
            val frameW = maxWidth
            val frameH = maxHeight

            // Uploaded Winner Dialog Frame Artwork
            Image(
                painter = painterResource(R.drawable.bg_color_winner_dialog),
                contentDescription = "Winner Congratulations",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize(),
            )

            // Dynamic win details aligned cleanly inside the blank emerald felt center
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = frameH * 0.495f)
                    .width(frameW * 0.68f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "Congratulations!",
                    style = TextStyle(
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        shadow = Shadow(color = Color.Black, offset = Offset(0f, 2f), blurRadius = 4f),
                    ),
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "${info.userName.ifBlank { "You" }} • ${info.winningOption.label} (${info.winningOption.multiplier}*)",
                    style = TextStyle(
                        color = Color(0xFFFEF08A),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        shadow = Shadow(color = Color.Black, offset = Offset(0f, 1.5f), blurRadius = 3f),
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_teen_patti_coin),
                        contentDescription = "Winning coin",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = "+ ₹${info.winAmount}",
                        style = TextStyle(
                            color = TpGold,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Black,
                            shadow = Shadow(color = Color.Black, offset = Offset(0f, 2f), blurRadius = 4f),
                        ),
                        maxLines = 1,
                    )
                }
            }

            // Clickable OK button aligned dead-center inside the uploaded gold button capsule
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = frameH * 0.785f)
                    .width(frameW * 0.39f)
                    .height((frameH * 0.145f).coerceAtLeast(36.dp))
                    .clip(RoundedCornerShape(999.dp))
                    .clickable(onClick = onDismiss)
                    .testTag("color_game_winner_ok_button"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "OK",
                    style = TextStyle(
                        color = Color(0xFF3E1C07),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        shadow = Shadow(color = Color(0xAAFFF59D), offset = Offset(0f, 1f), blurRadius = 2f),
                    ),
                )
            }
        }
    }
}
