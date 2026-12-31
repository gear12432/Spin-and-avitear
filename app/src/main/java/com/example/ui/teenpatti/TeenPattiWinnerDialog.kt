package com.example.ui.teenpatti

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

internal data class WinnerDialogInfo(
    val winner: TeenPattiPlayer,
    val wonAmount: Long,
    val handLabel: String,
    val reason: String,
)

/**
 * Royal Queen Congratulations dialog shown at the end of every Teen Patti round with the
 * Queen portrait, winner's profile photo/avatar, name, winning amount with custom star coin,
 * 3 winning cards face-up, and next round trigger.
 */
@Composable
internal fun QueenWinnerDialog(
    info: WinnerDialogInfo,
    onNextRound: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "winner_glow")
    val pulse by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_scale",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .clickable(enabled = false, onClick = {})
            .testTag("teen_patti_winner_dialog"),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .widthIn(max = 360.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            // Main royal gold-trimmed dialog card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 44.dp)
                    .shadow(20.dp, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                color = Color.Transparent,
                border = BorderStroke(2.2.dp, TpGold),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFF0B3D28),
                                    Color(0xFF052417),
                                    Color(0xFF03150D),
                                ),
                            ),
                        )
                        .padding(start = 18.dp, end = 18.dp, top = 54.dp, bottom = 18.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        // Congratulations headline
                        Text(
                            text = "CONGRATULATIONS!",
                            color = TpGold,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.8.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.scale(pulse),
                        )

                        Text(
                            text = info.reason,
                            color = Color(0xFFA7F3D0),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                        )

                        // Winner Profile Photo / Avatar + Name + Hand Badge
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0x8802120B),
                            border = BorderStroke(1.2.dp, TpGold.copy(alpha = 0.55f)),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(58.dp)
                                        .shadow(8.dp, CircleShape)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.radialGradient(
                                                listOf(
                                                    info.winner.avatarColor,
                                                    info.winner.avatarColor.copy(alpha = 0.7f),
                                                    Color(0xFF0F172A),
                                                ),
                                            ),
                                        )
                                        .border(2.5.dp, TpGold, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = info.winner.name.take(1).uppercase(),
                                        color = Color.White,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Black,
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Text(
                                        text = if (info.winner.isUser) "${info.winner.name} (YOU)" else info.winner.name,
                                        color = Color.White,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Black,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = Color(0xFF7C3AED),
                                        border = BorderStroke(0.8.dp, TpGold.copy(alpha = 0.7f)),
                                    ) {
                                        Text(
                                            text = "WINNER • ${info.handLabel.ifBlank { "BEST HAND" }}",
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                            }
                        }

                        // Winning Amount with custom Golden Star Coin image
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color(0xFF1A1402),
                            border = BorderStroke(1.8.dp, TpGold),
                            modifier = Modifier.shadow(8.dp, RoundedCornerShape(999.dp)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.ic_teen_patti_coin),
                                    contentDescription = "Winning coin",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(28.dp),
                                )
                                Text(
                                    text = "+ ₹${info.wonAmount}",
                                    color = TpGold,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Black,
                                )
                            }
                        }

                        // Winner's 3 winning cards face-up
                        if (info.winner.cards.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .height(68.dp)
                                    .padding(top = 2.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                info.winner.cards.forEachIndexed { idx, card ->
                                    TeenPattiCardView(
                                        card = card,
                                        faceUp = true,
                                        width = 42.dp,
                                        height = 58.dp,
                                        modifier = Modifier
                                            .offset(x = ((idx - 1) * 30).dp, y = if (idx == 1) (-4).dp else 2.dp)
                                            .rotate((idx - 1) * 10f),
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        Button(
                            onClick = onNextRound,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TpGold,
                                contentColor = Color(0xFF1F1600),
                            ),
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 0.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("teen_patti_next_round_button"),
                        ) {
                            Text(
                                text = "NEXT ROUND",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                            )
                        }
                    }
                }
            }

            // Crowned Queen Portrait pinned at top center overlapping the card border
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .shadow(14.dp, CircleShape)
                        .clip(CircleShape)
                        .border(3.dp, TpGold, CircleShape),
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_teen_patti_queen_1798379386381),
                        contentDescription = "Queen announcing winner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFF4A148C),
                    border = BorderStroke(1.2.dp, TpGold),
                    modifier = Modifier.offset(y = (-8).dp),
                ) {
                    Text(
                        text = "QUEEN",
                        color = TpGold,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                    )
                }
            }
        }
    }
}
