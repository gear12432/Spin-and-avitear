package com.example.ui.auth

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MidnightBgBottom
import com.example.ui.theme.TextPrimary

@Composable
fun Spin567SplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val progress = remember { Animatable(0f) }
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.bg_splash_spin567)
    } else {
        null
    }
    val inf = rememberInfiniteTransition(label = "splash_shimmer")
    val shimmerShift by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmer_shift",
    )

    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 3000, easing = LinearEasing),
        )
        onFinished()
    }

    val percent = (progress.value * 100f).toInt().coerceIn(0, 100)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightBgBottom)
            .testTag("splash_screen"),
    ) {
        // User-supplied full-bleed Spin 567 splash background artwork
        AsyncImage(
            model = R.drawable.bg_splash_spin567,
            contentDescription = "Spin 567 Splash Screen",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // Subtle dark bottom scrim so progress bar pops sharply
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Transparent,
                            MidnightBgBottom.copy(alpha = 0.72f),
                            MidnightBgBottom.copy(alpha = 0.94f),
                        ),
                    ),
                ),
        )

        // Bottom glossy gold-emerald progress bar (3 seconds)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 26.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "LOADING GAMES...",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.4.sp,
                        shadow = Shadow(MidnightBgBottom, Offset(0f, 2f), 4f),
                    ),
                    color = GoldBright,
                )
                Text(
                    text = "$percent%",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        fontFeatureSettings = "tnum",
                        shadow = Shadow(MidnightBgBottom, Offset(0f, 2f), 4f),
                    ),
                    color = TextPrimary,
                )
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .testTag("splash_progress_bar"),
                shape = RoundedCornerShape(999.dp),
                color = MidnightBgBottom.copy(alpha = 0.92f),
                border = BorderStroke(
                    width = 2.dp,
                    brush = Brush.verticalGradient(listOf(GoldBright, GoldPrimary, GoldDeep)),
                ),
                shadowElevation = 8.dp,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(3.dp),
                ) {
                    val fillFraction = progress.value.coerceIn(0.03f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fillFraction)
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        EmeraldDeep,
                                        EmeraldAccent,
                                        GoldBright,
                                        EmeraldAccent,
                                    ),
                                ),
                            )
                            .border(
                                width = 0.8.dp,
                                color = Color.White.copy(alpha = 0.45f + 0.25f * shimmerShift),
                                shape = RoundedCornerShape(999.dp),
                            ),
                    ) {
                        // Top glossy highlight stripe
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(0.42f)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.White.copy(alpha = 0.45f), Color.Transparent),
                                    ),
                                ),
                        )
                    }
                }
            }
        }
    }
}
