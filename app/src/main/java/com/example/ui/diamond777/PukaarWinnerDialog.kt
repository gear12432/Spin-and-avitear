package com.example.ui.diamond777

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R

data class PukaarWinDialogData(
    val combinationLabel: String,
    val paylineName: String,
    val multiplierApplied: Int,
    val winAmount: Long,
    val betAmount: Long,
    val finalBalance: Long,
    val txId: String,
    val isFreeRespin: Boolean,
)

@Composable
fun PukaarWinnerDialog(
    data: PukaarWinDialogData?,
    onDismiss: () -> Unit,
) {
    if (data == null) return
    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "pukaar_win_scale",
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .scale(scale)
                .testTag("pukaar_winner_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = Color.Transparent,
            border = BorderStroke(
                width = 2.6.dp,
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFFFF099), Color(0xFFFFB526), Color(0xFFE040FB)),
                ),
            ),
            shadowElevation = 18.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF3E0A78), Color(0xFF1A053D), Color(0xFF0E0224)),
                        ),
                    )
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_pukaar_777),
                    contentDescription = "Pukaar 777 Winner",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth(0.72f)
                        .height(82.dp),
                )

                Text(
                    text = if (data.isFreeRespin) "FREE RESPIN WIN!" else "CONGRATULATIONS!",
                    color = Color(0xFFFFE56D),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                )

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFF280652),
                    border = BorderStroke(1.2.dp, Color(0xFF33E8FF)),
                ) {
                    Text(
                        text = "${data.combinationLabel} • ${data.paylineName} • ${data.multiplierApplied}X",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(listOf(Color(0xFF0B5C33), Color(0xFF148A49), Color(0xFF0B5C33))),
                            RoundedCornerShape(14.dp),
                        )
                        .border(1.5.dp, Color(0xFFFFE56D), RoundedCornerShape(14.dp))
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_teen_patti_coin),
                        contentDescription = "Winning coin",
                        modifier = Modifier.size(30.dp),
                    )
                    Text(
                        text = "+ ₹${data.winAmount}",
                        color = Color(0xFFFFF59D),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                    )
                }

                Text(
                    text = "Bet: ₹${data.betAmount}   |   Balance: ₹${data.finalBalance}",
                    color = Color(0xFFD6E4FF),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )

                Text(
                    text = "TX: ${data.txId}",
                    color = Color(0xFF9EA8C7),
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF28E04A),
                        contentColor = Color(0xFF032314),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("pukaar_winner_ok_button"),
                ) {
                    Text(
                        text = "AWESOME • OK",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                    )
                }
            }
        }
    }
}
