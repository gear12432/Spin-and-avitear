package com.example.ui.lobby

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldPrimary
import kotlinx.coroutines.launch

@Composable
fun LobbyHomeScreen(
    lobbyState: LobbyUiState,
    totalBalance: Long,
    onProfileClick: () -> Unit,
    onVipClick: () -> Unit,
    onAddCoinsClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onAviatorBannerClick: () -> Unit,
    onGameCardClick: (LobbyGame) -> Unit,
    onFavoriteToggle: (String) -> Unit,
    onDownloadClick: (String) -> Unit,
    marqueeText: String = "Latest Update: Welcome to Spin 567  •  New artwork live for Spin Game, Lottery, Teen Patti, 777 Game, Lotus Game & Aviator  •  Play with virtual demo coins for fun!",
    isCloudSynced: Boolean = false,
    cloudSyncLabel: String = "Tap to sign in with Google & save data to Cloud Firestore",
    onCloudSyncClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val showTopButton by remember {
        derivedStateOf { scrollState.value > 180 }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 1. Top Profile & Wallet Header
            LobbyTopHeader(
                balanceAmount = totalBalance,
                vipLevel = lobbyState.vipLevel,
                profileBadgeCount = lobbyState.profileBadgeCount,
                notificationBadgeCount = lobbyState.unreadNotificationCount,
                onProfileClick = onProfileClick,
                onVipClick = onVipClick,
                onAddCoinsClick = onAddCoinsClick,
                onNotificationsClick = onNotificationsClick,
                onSettingsClick = onSettingsClick,
            )

            // 2. Aviator Title Tab & Main Promotional Card
            AviatorMainGameBanner(
                onBannerClick = onAviatorBannerClick,
            )

            // 3. Compact Glass-morphism Running Latest Updates Marquee Bar
            LatestUpdatesMarqueeBar(
                tickerText = marqueeText,
            )

            // 4. Real-time Cloud Firestore Sync Status Pill
            CloudSyncStatusPill(
                isSynced = isCloudSynced,
                statusLabel = cloudSyncLabel,
                onClick = onCloudSyncClick,
            )

            // 5. Glossy Games Dropdown Box Button (6 requested games)
            LobbyGamesDropdownBox(
                games = lobbyState.games,
                onGameClick = onGameCardClick,
            )

            // 6. Nine-Card Game Grid (3 rows × 3 columns)
            LobbyGameCardsRow(
                games = lobbyState.games,
                onCardClick = onGameCardClick,
                onFavoriteToggle = onFavoriteToggle,
                onDownloadClick = onDownloadClick,
            )

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Floating TOP button to scroll smoothly back to the top
        AnimatedVisibility(
            visible = showTopButton,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 14.dp, bottom = 14.dp),
        ) {
            Surface(
                modifier = Modifier
                    .size(50.dp)
                    .testTag("scroll_to_top_button")
                    .clip(CircleShape)
                    .clickable {
                        scope.launch { scrollState.animateScrollTo(0) }
                    },
                shape = CircleShape,
                color = Color.Transparent,
                border = BorderStroke(1.5.dp, GoldBright),
                shadowElevation = 8.dp,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(GoldBright, GoldPrimary, GoldDeep))),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowUp,
                            contentDescription = "Scroll to top",
                            tint = Color(0xFF231500),
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "TOP",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                            ),
                            color = Color(0xFF231500),
                        )
                    }
                }
            }
        }
    }
}
