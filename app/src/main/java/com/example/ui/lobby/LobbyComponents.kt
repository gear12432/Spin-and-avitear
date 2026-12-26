package com.example.ui.lobby

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.AviatorBlueBottom
import com.example.ui.theme.AviatorBlueTop
import com.example.ui.theme.AviatorDarkBg
import com.example.ui.theme.AviatorRedGlow
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.CyanLabel
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPanelBottom
import com.example.ui.theme.EmeraldPanelTop
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.JalsaMagenta
import com.example.ui.theme.NavBrownBottom
import com.example.ui.theme.NavBrownTop
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleBright
import com.example.ui.theme.RoyalPurpleDeep
import com.example.ui.theme.TealGlass
import com.example.ui.theme.TextPrimary
import com.example.ui.util.CurrencyFormatter
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun JungleLobbyBackground(modifier: Modifier = Modifier) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_jungle_bg) else null
    val inf = rememberInfiniteTransition(label = "fireflies")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "firefly_phase",
    )
    val particles = remember {
        val rng = Random(77)
        List(24) {
            Triple(rng.nextFloat(), rng.nextFloat(), 2.2f + rng.nextFloat() * 3.8f)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AsyncImage(
            model = R.drawable.img_jungle_bg,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        // Subtle dark atmospheric veil so gold borders & text stay razor-sharp
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x55041118),
                            Color(0x33051923),
                            Color(0x66041219),
                        ),
                    ),
                ),
        )
        // Floating glowing firefly particles
        Canvas(modifier = Modifier.fillMaxSize()) {
            particles.forEachIndexed { idx, (fx, fy, rad) ->
                val driftY = (fy + (phase * 0.015f) + (idx * 0.07f)) % 1f
                val driftX = fx + sin(phase + idx) * 0.018f
                val pulse = 0.35f + 0.45f * ((sin(phase * 1.6f + idx * 0.9f) + 1f) / 2f)
                val col = if (idx % 2 == 0) CyanGlow else GoldBright
                drawCircle(
                    color = col.copy(alpha = pulse * 0.38f),
                    radius = rad * 2.6f,
                    center = Offset(size.width * driftX, size.height * driftY),
                )
                drawCircle(
                    color = Color.White.copy(alpha = pulse * 0.72f),
                    radius = rad * 0.75f,
                    center = Offset(size.width * driftX, size.height * driftY),
                )
            }
        }
    }
}

@Composable
fun LobbyTopHeader(
    balanceAmount: Long,
    vipLevel: Int,
    profileBadgeCount: Int,
    notificationBadgeCount: Int,
    onProfileClick: () -> Unit,
    onVipClick: () -> Unit,
    onAddCoinsClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // LEFT: Profile flower frame + badge + VIP pill
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("header_profile_button")
                .clickable(onClick = onProfileClick),
            contentAlignment = Alignment.Center,
        ) {
            ProfileFlowerAvatar3D(modifier = Modifier.size(46.dp))
            if (profileBadgeCount > 0) {
                NotificationCountBadge(
                    count = profileBadgeCount,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 2.dp, y = (-2).dp),
                )
            }
        }

        Surface(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("header_vip_badge")
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onVipClick),
            shape = RoundedCornerShape(10.dp),
            color = Color.Transparent,
            border = BorderStroke(1.2.dp, GoldBright),
        ) {
            Box(
                modifier = Modifier
                    .background(Brush.verticalGradient(listOf(Color(0xFF6B4200), Color(0xFF2B1800))))
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "VIP $vipLevel",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        letterSpacing = 0.4.sp,
                    ),
                    color = GoldBright,
                    maxLines = 1,
                )
            }
        }

        // CENTER: Dark glossy horizontal wallet panel with gold border + coin + green Plus button
        Surface(
            modifier = Modifier
                .weight(1f)
                .height(44.dp)
                .testTag("header_wallet_pill")
                .clickable(onClick = onAddCoinsClick),
            shape = RoundedCornerShape(22.dp),
            color = Color(0xE6081D26),
            border = BorderStroke(
                width = 1.6.dp,
                brush = Brush.verticalGradient(listOf(GoldBright, GoldPrimary, GoldDeep)),
            ),
            shadowElevation = 6.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 5.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    GoldCoin3DIcon(modifier = Modifier.size(28.dp))
                    Text(
                        text = CurrencyFormatter.formatRupees(balanceAmount),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = GoldBright,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("header_add_coins_button")
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(listOf(Color(0xFF5BFF95), EmeraldAccent, EmeraldDeep)),
                        )
                        .border(1.2.dp, Color(0xFFB9FBC0), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add Coins",
                        tint = Color(0xFF042615),
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }

        // RIGHT: Gift / Notification icon + badge + Green Settings Gear
        Box(
            modifier = Modifier
                .size(48.dp)
                .testTag("header_notifications_button")
                .clip(CircleShape)
                .clickable(onClick = onNotificationsClick),
            contentAlignment = Alignment.Center,
        ) {
            GiftBox3DIcon(modifier = Modifier.size(30.dp))
            if (notificationBadgeCount > 0) {
                NotificationCountBadge(
                    count = notificationBadgeCount,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-4).dp, y = 4.dp),
                )
            }
        }

        Box(
            modifier = Modifier
                .size(48.dp)
                .testTag("header_settings_button")
                .clip(CircleShape)
                .clickable(onClick = onSettingsClick),
            contentAlignment = Alignment.Center,
        ) {
            SettingsGear3DIcon(modifier = Modifier.size(29.dp))
        }
    }
}

@Composable
private fun NotificationCountBadge(count: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(18.dp)
            .clip(CircleShape)
            .background(BadgeRed)
            .border(1.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = count.coerceAtMost(99).toString(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = Color.White,
        )
    }
}

@Composable
fun CategoryNavigationBar(
    selectedCategory: LobbyCategory,
    onCategoryClick: (LobbyCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        shape = RoundedCornerShape(18.dp),
        color = TealGlass,
        border = BorderStroke(
            width = 1.6.dp,
            brush = Brush.horizontalGradient(listOf(CyanGlow, GoldPrimary, CyanGlow)),
        ),
        shadowElevation = 8.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LobbyCategory.entries.forEach { category ->
                val isSelected = category == selectedCategory
                val showBadge = category == LobbyCategory.SLOTS || category == LobbyCategory.ROCKET
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("category_${category.name.lowercase()}")
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (isSelected) {
                                Brush.verticalGradient(listOf(EmeraldAccent.copy(alpha = 0.85f), EmeraldDeep))
                            } else {
                                Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                            },
                        )
                        .then(
                            if (isSelected) {
                                Modifier.border(1.2.dp, GoldBright, RoundedCornerShape(14.dp))
                            } else Modifier,
                        )
                        .clickable { onCategoryClick(category) },
                    contentAlignment = Alignment.Center,
                ) {
                    when (category) {
                        LobbyCategory.FAVORITES -> Heart3DIcon(modifier = Modifier.size(30.dp))
                        LobbyCategory.SLOTS -> Slots777Icon3D(modifier = Modifier.size(34.dp))
                        LobbyCategory.FISH -> SharkFishIcon3D(modifier = Modifier.size(34.dp))
                        LobbyCategory.ROCKET -> RocketIcon3D(modifier = Modifier.size(32.dp))
                        LobbyCategory.CASINO -> CasinoCardsIcon3D(modifier = Modifier.size(32.dp))
                    }
                    if (showBadge) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-6).dp, y = 4.dp)
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(BadgeRed)
                                .border(1.dp, Color.White, CircleShape),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun JackpotLottoPanel(
    jackpotAmount: Long,
    countdown: String,
    myTickets: Int,
    maxTickets: Int,
    onViewJackpotClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_jackpot_machine) else null
    val inf = rememberInfiniteTransition(label = "live_dot")
    val liveAlpha by inf.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "live_pulse",
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .testTag("jackpot_lotto_panel"),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(
            width = 2.5.dp,
            brush = Brush.verticalGradient(listOf(GoldBright, GoldPrimary, GoldDeep, GoldBright)),
        ),
        shadowElevation = 10.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(EmeraldPanelTop, Color(0xFF0A3224), EmeraldPanelBottom),
                    ),
                )
                .padding(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // LEFT SIDE: Jackpot Details
                Column(
                    modifier = Modifier.weight(1.22f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "JACKPOT LOTTO",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                letterSpacing = 0.6.sp,
                                shadow = Shadow(Color.Black, Offset(0f, 2f), 4f),
                            ),
                            color = EmeraldAccent,
                            maxLines = 1,
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(BadgeRed.copy(alpha = 0.85f))
                                .padding(horizontal = 5.dp, vertical = 1.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = liveAlpha)),
                            )
                            Text(
                                text = "LIVE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                                color = Color.White,
                            )
                        }
                    }

                    Text(
                        text = "Current Jackpot (Demo)",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFC8F7DC),
                    )

                    Text(
                        text = CurrencyFormatter.formatRupees(jackpotAmount),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            fontFeatureSettings = "tnum",
                            shadow = Shadow(Color(0xFF4A2E00), Offset(0f, 2f), 4f),
                        ),
                        color = GoldBright,
                        maxLines = 1,
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = CyanLabel,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = "Draw In: $countdown",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFeatureSettings = "tnum",
                                fontWeight = FontWeight.Bold,
                            ),
                            color = TextPrimary,
                        )
                    }

                    Text(
                        text = "My Lotto Tickets: $myTickets/$maxTickets",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = Color(0xFFD9E6DF),
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = EmeraldAccent,
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = "Random & Provably Fair",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = EmeraldAccent,
                        )
                    }
                }

                // RIGHT SIDE: 3D Jackpot Machine + Yellow View Jackpot button
                Column(
                    modifier = Modifier.weight(0.78f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, GoldPrimary.copy(alpha = 0.7f)),
                        color = Color(0xFF07231A),
                        modifier = Modifier.size(92.dp),
                    ) {
                        AsyncImage(
                            model = R.drawable.img_jackpot_machine,
                            contentDescription = "Jackpot Lotto Machine",
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("view_jackpot_button")
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onViewJackpotClick),
                        shape = RoundedCornerShape(12.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.2.dp, Color(0xFFFFF59D)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.verticalGradient(listOf(GoldBright, GoldPrimary, GoldDeep))),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "View Jackpot",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.5.sp,
                                ),
                                color = Color(0xFF281700),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun JalsaPromotionalBanner(
    countdown: String,
    isJoined: Boolean,
    onJoinNowClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .testTag("jalsa_promo_banner"),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(
            width = 2.2.dp,
            brush = Brush.horizontalGradient(listOf(GoldDeep, GoldBright, JalsaMagenta, GoldBright, GoldDeep)),
        ),
        shadowElevation = 10.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(RoyalPurpleDeep, RoyalPurple, Color(0xFF4A1074), RoyalPurpleDeep),
                    ),
                ),
        ) {
            // Decorative colorful 3D balloons framing left & right edges
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                drawBalloon(Offset(w * 0.06f, h * 0.30f), 19f, Color(0xFFFF4081))
                drawBalloon(Offset(w * 0.13f, h * 0.62f), 16f, GoldBright)
                drawBalloon(Offset(w * 0.94f, h * 0.30f), 19f, CyanGlow)
                drawBalloon(Offset(w * 0.87f, h * 0.64f), 16f, Color(0xFFFF6D00))
                // Confetti dots
                drawCircle(GoldBright.copy(alpha = 0.55f), 4f, Offset(w * 0.22f, h * 0.20f))
                drawCircle(CyanGlow.copy(alpha = 0.5f), 3.5f, Offset(w * 0.78f, h * 0.18f))
                drawCircle(Color.White.copy(alpha = 0.4f), 3f, Offset(w * 0.52f, h * 0.14f))
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    GiftBox3DIcon(modifier = Modifier.size(34.dp))
                    Column {
                        Text(
                            text = "JALSA",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.6.sp,
                                shadow = Shadow(Color(0xFF1A0033), Offset(0f, 3f), 6f),
                            ),
                            color = GoldBright,
                        )
                        // Dark purple countdown panel
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xCC1E0636))
                                .border(1.dp, RoyalPurpleBright.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = "Time Left: $countdown",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = Color.White,
                                maxLines = 1,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Bright yellow Join Now button with arrow icon
                Surface(
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("jalsa_join_now_button")
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onJoinNowClick),
                    shape = RoundedCornerShape(14.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.2.dp, Color(0xFFFFF9C4)),
                ) {
                    Row(
                        modifier = Modifier
                            .background(Brush.verticalGradient(listOf(GoldBright, GoldPrimary, GoldDeep)))
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = if (isJoined) "Joined" else "Join Now",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                            ),
                            color = Color(0xFF281500),
                            maxLines = 1,
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = Color(0xFF281500),
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawBalloon(
    center: Offset,
    radius: Float,
    color: Color,
) {
    drawLine(
        color = Color.White.copy(alpha = 0.45f),
        start = Offset(center.x, center.y + radius),
        end = Offset(center.x, center.y + radius * 2.2f),
        strokeWidth = 1.5f,
    )
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.7f), color, color.copy(alpha = 0.7f)),
            center = Offset(center.x - radius * 0.3f, center.y - radius * 0.35f),
            radius = radius * 1.4f,
        ),
        topLeft = Offset(center.x - radius * 0.85f, center.y - radius),
        size = Size(radius * 1.7f, radius * 2.0f),
    )
}

@Composable
fun AviatorMainGameBanner(
    onBannerClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_aviator_banner) else null

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        horizontalAlignment = Alignment.Start,
    ) {
        // Blue gradient AVIATOR title tab seated directly above the golden frame
        Surface(
            modifier = Modifier
                .padding(start = 12.dp)
                .offset(y = 3.dp),
            shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
            color = Color.Transparent,
            border = BorderStroke(1.5.dp, GoldBright),
        ) {
            Box(
                modifier = Modifier
                    .background(Brush.verticalGradient(listOf(AviatorBlueTop, AviatorBlueBottom)))
                    .padding(horizontal = 18.dp, vertical = 4.dp),
            ) {
                Text(
                    text = "AVIATOR",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.8.sp,
                        shadow = Shadow(Color.Black, Offset(0f, 2f), 4f),
                    ),
                    color = Color.White,
                )
            }
        }

        // Large golden-framed Aviator promo card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 7.2f)
                .testTag("aviator_main_banner")
                .clip(RoundedCornerShape(20.dp))
                .clickable(onClick = onBannerClick),
            shape = RoundedCornerShape(20.dp),
            color = AviatorDarkBg,
            border = BorderStroke(
                width = 2.8.dp,
                brush = Brush.verticalGradient(listOf(GoldBright, GoldPrimary, GoldDeep, GoldBright)),
            ),
            shadowElevation = 12.dp,
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                AsyncImage(
                    model = R.drawable.img_aviator_banner,
                    contentDescription = "Aviator 1000x Game Banner",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                // Dramatic crimson radial glow on left side for giant 1000x readability
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xDD1A0204),
                                    Color(0x66220506),
                                    Color.Transparent,
                                ),
                            ),
                        ),
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 18.dp),
                ) {
                    Text(
                        text = "1000x",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 42.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-0.5).sp,
                            shadow = Shadow(AviatorRedGlow, Offset(0f, 0f), 22f),
                        ),
                        color = Color(0xFFFF4B4B),
                    )
                    Text(
                        text = "SOAR HIGH • TAP TO PREVIEW",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp,
                        ),
                        color = GoldBright,
                    )
                }
            }
        }
    }
}

/** Compact frosted glass-morphism bar with continuous right-to-left running marquee text. */
@Composable
fun LatestUpdatesMarqueeBar(
    tickerText: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .height(34.dp)
            .testTag("latest_updates_marquee"),
        shape = RoundedCornerShape(12.dp),
        color = Color(0x9906242C),
        border = BorderStroke(
            width = 1.1.dp,
            brush = Brush.horizontalGradient(
                colors = listOf(CyanGlow.copy(alpha = 0.75f), GoldBright.copy(alpha = 0.85f), CyanGlow.copy(alpha = 0.75f)),
            ),
        ),
        shadowElevation = 4.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0x550E3A42),
                            Color(0x3308242C),
                            Color(0x550E3A42),
                        ),
                    ),
                )
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(GoldPrimary.copy(alpha = 0.24f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Campaign,
                    contentDescription = "Latest updates",
                    tint = GoldBright,
                    modifier = Modifier.size(14.dp),
                )
            }
            Text(
                text = tickerText,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.3.sp,
                ),
                color = Color(0xFFE6FFF7),
                maxLines = 1,
                softWrap = false,
                modifier = Modifier
                    .weight(1f)
                    .basicMarquee(
                        iterations = Int.MAX_VALUE,
                        velocity = 48.dp,
                    ),
            )
        }
    }
}

/**
 * Glossy emerald-and-gold Games dropdown box button containing the 6 core game buttons:
 * Spin Game, Lottery Game, Teen Patti Game, 777 Game, Lotus Game, and Aviator Game.
 */
@Composable
fun LobbyGamesDropdownBox(
    games: List<LobbyGame>,
    onGameClick: (LobbyGame) -> Unit,
    modifier: Modifier = Modifier,
) {
    val orderedIds = remember {
        listOf("spin_game", "lottery_game", "teen_patti", "slots_777", "lotus_game", "aviator")
    }
    val dropdownGames = remember(games) {
        val byId = games.associateBy { it.id }
        orderedIds.mapNotNull { id -> byId[id] }
    }
    var expanded by remember { mutableStateOf(false) }
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 220),
        label = "lobby_games_dropdown_arrow",
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .testTag("lobby_games_dropdown_container"),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xD906242C),
        border = BorderStroke(
            width = 1.5.dp,
            brush = Brush.horizontalGradient(listOf(GoldBright, GoldPrimary, CyanGlow)),
        ),
        shadowElevation = 6.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("lobby_games_dropdown_button")
                    .clickable { expanded = !expanded }
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                EmeraldDeep.copy(alpha = 0.85f),
                                Color(0xCC0A2E38),
                                EmeraldDeep.copy(alpha = 0.85f),
                            ),
                        ),
                    )
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(GoldPrimary.copy(alpha = 0.22f))
                        .border(1.dp, GoldBright.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SportsEsports,
                        contentDescription = "Games menu",
                        tint = GoldBright,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Text(
                    text = "Games",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.4.sp,
                    ),
                    color = GoldBright,
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = EmeraldAccent.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.6f)),
                ) {
                    Text(
                        text = "${dropdownGames.size} Live",
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = EmeraldAccent,
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse games list" else "Expand games list",
                    tint = GoldBright,
                    modifier = Modifier
                        .size(24.dp)
                        .rotate(arrowRotation),
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(tween(240)) + fadeIn(tween(180)),
                exit = shrinkVertically(tween(200)) + fadeOut(tween(150)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    dropdownGames.forEach { game ->
                        val (icon, displayTitle) = when (game.id) {
                            "spin_game" -> Icons.Rounded.Casino to "Spin Game"
                            "lottery_game" -> Icons.Rounded.ConfirmationNumber to "Lottery Game"
                            "teen_patti" -> Icons.Rounded.Style to "Teen Patti Game"
                            "slots_777" -> Icons.AutoMirrored.Rounded.TrendingUp to "777 Game"
                            "lotus_game" -> Icons.Rounded.Spa to "Lotus Game"
                            "aviator" -> Icons.Rounded.FlightTakeoff to "Aviator Game"
                            else -> Icons.Rounded.SportsEsports to game.title
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("dropdown_game_${game.id}")
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    expanded = false
                                    onGameClick(game)
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xCC0D3440),
                            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f)),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldAccent.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = displayTitle,
                                        tint = GoldBright,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                Text(
                                    text = displayTitle,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = GoldPrimary.copy(alpha = 0.2f),
                                ) {
                                    Text(
                                        text = game.maxMultiplier,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                        color = GoldBright,
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "Open $displayTitle",
                                    tint = EmeraldAccent,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Compact real-time Cloud Firestore sync badge shown in the lobby so players know sync status. */
@Composable
fun CloudSyncStatusPill(
    isSynced: Boolean,
    statusLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .minimumInteractiveComponentSize()
            .testTag("cloud_sync_status_pill")
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (isSynced) Color(0x99062E24) else Color(0x99322104),
        border = BorderStroke(
            width = 1.dp,
            color = if (isSynced) EmeraldAccent.copy(alpha = 0.7f) else GoldPrimary.copy(alpha = 0.7f),
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = if (isSynced) Icons.Rounded.CloudDone else Icons.Rounded.CloudUpload,
                contentDescription = if (isSynced) "Cloud synced" else "Sync to cloud",
                tint = if (isSynced) EmeraldAccent else GoldBright,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = statusLabel,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = if (isSynced) Color(0xFFD5FFF0) else GoldBright,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (!isSynced) {
                Text(
                    text = "Sync",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                    color = GoldBright,
                )
            }
        }
    }
}


@Composable
fun LobbyGameCardsRow(
    games: List<LobbyGame>,
    onCardClick: (LobbyGame) -> Unit,
    onFavoriteToggle: (String) -> Unit,
    onDownloadClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rows = remember(games) { games.take(9).chunked(3) }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        rows.forEachIndexed { rowIdx, rowGames ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                rowGames.forEachIndexed { colIdx, game ->
                    val globalIdx = rowIdx * 3 + colIdx
                    LobbyGameCard(
                        game = game,
                        showHeartAction = (globalIdx == 0),
                        isCustomPosterCard = false,
                        onClick = { onCardClick(game) },
                        onFavoriteToggle = { onFavoriteToggle(game.id) },
                        onDownloadClick = { onDownloadClick(game.id) },
                        modifier = Modifier.weight(1f),
                    )
                }
                repeat(3 - rowGames.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun LobbyGameCard(
    game: LobbyGame,
    showHeartAction: Boolean,
    isCustomPosterCard: Boolean = false,
    onClick: () -> Unit,
    onFavoriteToggle: () -> Unit,
    onDownloadClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(game.imageRes) else null

    Surface(
        modifier = modifier
            .aspectRatio(0.74f)
            .testTag("game_card_${game.id}")
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF0A2229),
        border = BorderStroke(
            width = 2.dp,
            brush = Brush.verticalGradient(listOf(GoldBright, GoldPrimary, GoldDeep)),
        ),
        shadowElevation = 8.dp,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (isCustomPosterCard) {
                val gradientColors = when (game.id) {
                    "jalsa_party" -> listOf(Color(0xFF6B21A8), Color(0xFF2D0A4E))
                    "slots_777" -> listOf(Color(0xFFB71C1C), Color(0xFF430A0F))
                    "ocean_shark" -> listOf(Color(0xFF0277BD), Color(0xFF012B47))
                    "emerald_cards" -> listOf(Color(0xFF0F7F53), Color(0xFF06291C))
                    else -> listOf(Color(0xFF103738), Color(0xFF061621))
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(gradientColors)),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .offset(y = (-12).dp)
                            .size(58.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        when (game.id) {
                            "jalsa_party" -> GiftBox3DIcon(modifier = Modifier.size(54.dp))
                            "slots_777" -> Slots777Icon3D(modifier = Modifier.size(56.dp))
                            "ocean_shark" -> SharkFishIcon3D(modifier = Modifier.size(56.dp))
                            "emerald_cards" -> CasinoCardsIcon3D(modifier = Modifier.size(54.dp))
                            else -> LuckyWheel3DIcon(modifier = Modifier.size(54.dp))
                        }
                    }
                    Text(
                        text = game.maxMultiplier,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp,
                        ),
                        color = GoldBright,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0x88000000))
                            .padding(horizontal = 5.dp, vertical = 2.dp),
                    )
                }
            } else {
                AsyncImage(
                    model = game.imageRes,
                    contentDescription = game.title,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            // Bottom title scrim
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(listOf(Color.Transparent, Color(0xEE041016))),
                    ),
            )

            // HOT flame badge
            if (game.isHot) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFFFF3D00), Color(0xFFFF9100))))
                        .padding(horizontal = 5.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = Color(0xFFFFF59D),
                        modifier = Modifier.size(11.dp),
                    )
                    Text(
                        text = "HOT",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Black,
                        ),
                        color = Color.White,
                    )
                }
            }

            // Bottom title & action button (Heart for Card 1, Green Download/Play for others)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 5.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = game.title,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.5.sp,
                            lineHeight = 10.sp,
                            fontWeight = FontWeight.Black,
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (game.isDownloading) {
                        Spacer(modifier = Modifier.height(3.dp))
                        LinearProgressIndicator(
                            progress = { game.downloadProgress },
                            color = EmeraldAccent,
                            trackColor = Color.White.copy(alpha = 0.25f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                        )
                    }
                }
                Spacer(modifier = Modifier.width(3.dp))
                if (showHeartAction) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(28.dp)
                            .testTag("favorite_${game.id}")
                            .clip(CircleShape)
                            .background(Color(0xBB0A1922))
                            .border(1.dp, GoldPrimary.copy(alpha = 0.7f), CircleShape)
                            .clickable(onClick = onFavoriteToggle),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (game.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Favorite ${game.title}",
                            tint = if (game.isFavorite) Color(0xFFFF4D6D) else Color.White,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(28.dp)
                            .testTag("download_${game.id}")
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(Color(0xFF5BFF95), EmeraldAccent, EmeraldDeep)))
                            .border(1.dp, Color(0xFFD8F3DC), CircleShape)
                            .clickable {
                                if (game.isDownloaded || game.launchesLuckyWheel) onClick() else onDownloadClick()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (game.isDownloaded || game.launchesLuckyWheel) Icons.Rounded.PlayArrow else Icons.Rounded.Download,
                            contentDescription = if (game.isDownloaded || game.launchesLuckyWheel) "Open ${game.title}" else "Download ${game.title}",
                            tint = Color(0xFF032314),
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LobbyBottomNavigationBar(
    activeTab: BottomNavTab,
    onTabClick: (BottomNavTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(16.dp)
            .background(Brush.verticalGradient(listOf(NavBrownTop, NavBrownBottom)))
            .navigationBarsPadding(),
    ) {
        // Decorative gold upper border
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.5.dp)
                .align(Alignment.TopCenter)
                .background(Brush.horizontalGradient(listOf(GoldDeep, GoldBright, GoldPrimary, GoldBright, GoldDeep))),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BottomNavTab.entries.forEach { tab ->
                val isSelected = tab == activeTab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(64.dp)
                        .testTag("bottom_nav_${tab.name.lowercase()}")
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (isSelected) GoldPrimary.copy(alpha = 0.16f) else Color.Transparent,
                        )
                        .clickable { onTabClick(tab) },
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Box(contentAlignment = Alignment.TopCenter) {
                            when (tab) {
                                BottomNavTab.BANK -> Bank3DIcon(modifier = Modifier.size(32.dp))
                                BottomNavTab.GAME -> SlotMachine3DIcon(modifier = Modifier.size(32.dp))
                                BottomNavTab.LUCKY_WHEEL -> LuckyWheel3DIcon(modifier = Modifier.size(35.dp))
                                BottomNavTab.REFER -> Referral3DIcon(modifier = Modifier.size(32.dp))
                                BottomNavTab.EVENTS -> GiftBox3DIcon(modifier = Modifier.size(31.dp))
                            }
                            if (tab == BottomNavTab.REFER) {
                                Box(
                                    modifier = Modifier
                                        .offset(y = (-6).dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(GoldPrimary)
                                        .border(0.8.dp, Color.White, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 4.dp, vertical = 0.5.dp),
                                ) {
                                    Text(
                                        text = "50,000",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = Color(0xFF281600),
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                            ),
                            color = if (isSelected) GoldBright else CyanLabel,
                            maxLines = 1,
                            textAlign = TextAlign.Center,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
