package com.example.ui.lobby

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R

enum class HomeSideMenuItem(val label: String, val tag: String) {
    FREE_CASH("Free Cash", "side_menu_free_cash"),
    NOTICE("Notice", "side_menu_notice"),
    INVITE_REWARD_CHEST("Invite Reward Chest", "side_menu_invite_chest"),
    PROMO_CODE("Promo code", "side_menu_promo_code"),
    CARDS("CARDS", "side_menu_cards"),
    RECORDS("Records", "side_menu_records"),
    LEADERBOARD("Leaderboard", "side_menu_leaderboard"),
    CONTACT_US("24h Contact us", "side_menu_contact_us"),
    VIP("VIP", "side_menu_vip"),
    REWARDS_TODAY("Rewards Today", "side_menu_rewards_today"),
}

private data class MenuHotspot(
    val item: HomeSideMenuItem,
    val xFrac: Float,
    val yFrac: Float,
    val wFrac: Float,
    val hFrac: Float,
)

// Exact normalized bounding boxes matching bg_home_side_menu.webp (360 x 1079)
private val SideMenuHotspots = listOf(
    MenuHotspot(HomeSideMenuItem.FREE_CASH, 0.14f, 0.040f, 0.39f, 0.130f),
    MenuHotspot(HomeSideMenuItem.NOTICE, 0.56f, 0.040f, 0.39f, 0.130f),
    MenuHotspot(HomeSideMenuItem.INVITE_REWARD_CHEST, 0.14f, 0.180f, 0.39f, 0.130f),
    MenuHotspot(HomeSideMenuItem.PROMO_CODE, 0.56f, 0.180f, 0.39f, 0.130f),
    MenuHotspot(HomeSideMenuItem.CARDS, 0.14f, 0.318f, 0.39f, 0.125f),
    MenuHotspot(HomeSideMenuItem.RECORDS, 0.56f, 0.318f, 0.39f, 0.125f),
    MenuHotspot(HomeSideMenuItem.LEADERBOARD, 0.14f, 0.448f, 0.39f, 0.125f),
    MenuHotspot(HomeSideMenuItem.CONTACT_US, 0.14f, 0.580f, 0.39f, 0.128f),
    MenuHotspot(HomeSideMenuItem.VIP, 0.14f, 0.712f, 0.39f, 0.128f),
    MenuHotspot(HomeSideMenuItem.REWARDS_TODAY, 0.14f, 0.844f, 0.39f, 0.126f),
)

/**
 * Right-edge collapsible side menu box backed by the exact uploaded green-gold panel image.
 * Starts CLOSED with only the purple/gold arrow handle peeking on the right edge; tapping the
 * handle smoothly slides the panel out right-to-left, and tapping any icon navigates out cleanly.
 */
@Composable
fun HomeSideMenuOverlay(
    onItemClick: (HomeSideMenuItem) -> Unit,
    onOpenSound: () -> Unit = {},
    onCloseSound: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val maxH = maxHeight
        // Keep exact 360:1079 aspect ratio while adapting gracefully to shorter/taller screens
        val panelHeight: Dp = (maxH * 0.68f).coerceIn(390.dp, 540.dp)
        val panelWidth: Dp = panelHeight * (360f / 1079f)
        // When closed, keep only the left purple/gold handle tab (~15% of width) peeking on screen
        val closedOffsetX: Dp = panelWidth * 0.855f

        val slideOffsetX by animateDpAsState(
            targetValue = if (expanded) 0.dp else closedOffsetX,
            animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
            label = "side_menu_slide",
        )

        // Soft backdrop scrim when expanded so tapping anywhere outside closes the menu smoothly
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(tween(220)),
            exit = fadeOut(tween(200)),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.42f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        onCloseSound()
                        expanded = false
                    },
            )
        }

        // Sliding side menu panel anchored on the right edge
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = slideOffsetX)
                .width(panelWidth)
                .height(panelHeight)
                .testTag("home_side_menu_panel"),
        ) {
            Image(
                painter = painterResource(id = R.drawable.bg_home_side_menu),
                contentDescription = "Side Menu Panel",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize(),
            )

            // Purple/Gold Arrow Handle Tab (always toggles open / closed)
            Box(
                modifier = Modifier
                    .offset(x = 0.dp, y = panelHeight * 0.39f)
                    .width((panelWidth * 0.16f).coerceAtLeast(30.dp))
                    .height(panelHeight * 0.24f)
                    .clip(RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            if (expanded) onCloseSound() else onOpenSound()
                            expanded = !expanded
                        },
                    )
                    .semantics {
                        role = Role.Button
                        contentDescription = if (expanded) "Close side menu" else "Open side menu"
                    }
                    .testTag("home_side_menu_toggle"),
            )

            // Interactive hotspots mapped 1:1 over every icon in the background artwork
            if (expanded) {
                SideMenuHotspots.forEach { spot ->
                    Box(
                        modifier = Modifier
                            .offset(
                                x = panelWidth * spot.xFrac,
                                y = panelHeight * spot.yFrac,
                            )
                            .width(panelWidth * spot.wFrac)
                            .height(panelHeight * spot.hFrac)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                onOpenSound()
                                expanded = false
                                onItemClick(spot.item)
                            }
                            .semantics {
                                role = Role.Button
                                contentDescription = spot.item.label
                            }
                            .testTag(spot.item.tag),
                    )
                }
            }
        }
    }
}
