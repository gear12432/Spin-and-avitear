package com.example.ui.lobby

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firebase.FsGameHistory
import com.example.firebase.FsSupportChat
import com.example.firebase.FsVipTier
import com.example.ui.theme.OutfitFontFamily
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun MonthlyCardsScreen(
    vipLevel: Int,
    vipTiers: List<FsVipTier>,
    totalDeposits: Double,
    onOpenVip: () -> Unit,
    onOpenDeposit: () -> Unit,
    onBack: () -> Unit,
) {
    val activeTier = vipTiers.firstOrNull { it.level == vipLevel }
    val weeklyBonus = activeTier?.dailyBonus?.times(7) ?: 60L
    val monthlyBonus = activeTier?.dailyBonus?.times(30) ?: 160L

    SideMenuScreenShell(title = "Cards", backTestTag = "cards_back_button", onBack = onBack) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = SideCardBg,
            border = BorderStroke(1.5.dp, SideGold.copy(alpha = 0.7f)),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.CreditCard, contentDescription = null, tint = SideGold, modifier = Modifier.size(28.dp))
                    Text("Your Active VIP $vipLevel Cards", color = SideGold, fontFamily = OutfitFontFamily, fontSize = 17.sp, fontWeight = FontWeight.Black)
                }
                Text(
                    text = "Current Total Deposit: ₹${String.format(Locale.US, "%,.2f", totalDeposits)}",
                    color = SideMint,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        // Weekly Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF0A4A7A),
            border = BorderStroke(1.5.dp, Color(0xFF7DD3FC)),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Weekly Bonus Card", color = Color.White, fontFamily = OutfitFontFamily, fontSize = 18.sp, fontWeight = FontWeight.Black)
                Text("Claim every Wednesday based on your VIP tier.", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                Text("Reward: ₹%,d".format(weeklyBonus), color = SideGold, fontSize = 22.sp, fontWeight = FontWeight.Black)
                Button(
                    onClick = onOpenVip,
                    colors = ButtonDefaults.buttonColors(containerColor = SideGold, contentColor = Color(0xFF281900)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(44.dp),
                ) {
                    Text("Open VIP Card", fontWeight = FontWeight.Black)
                }
            }
        }

        // Monthly Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF6B3E07),
            border = BorderStroke(1.5.dp, SideGold),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Monthly Super Card", color = Color.White, fontFamily = OutfitFontFamily, fontSize = 18.sp, fontWeight = FontWeight.Black)
                Text("Claim every 10th of the month with upgraded deposit perks.", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                Text("Reward: ₹%,d".format(monthlyBonus), color = SideGold, fontSize = 22.sp, fontWeight = FontWeight.Black)
                Button(
                    onClick = onOpenDeposit,
                    colors = ButtonDefaults.buttonColors(containerColor = SideMint, contentColor = Color(0xFF022B1E)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(44.dp),
                ) {
                    Text("Upgrade via Deposit", fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@Composable
fun LeaderboardScreen(
    displayName: String,
    vipLevel: Int,
    myGameHistory: List<FsGameHistory>,
    onBack: () -> Unit,
) {
    val topWins = remember(myGameHistory) {
        myGameHistory
            .filter {
                (it.status.equals("WIN", ignoreCase = true) || it.status.equals("CASHOUT", ignoreCase = true)) &&
                    it.resultAmount > 0L
            }
            .sortedByDescending { it.resultAmount }
            .take(15)
    }
    val totalWon = remember(topWins) { topWins.sumOf { it.resultAmount } }
    val biggestWin = remember(topWins) { topWins.firstOrNull()?.resultAmount ?: 0L }

    SideMenuScreenShell(title = "Leaderboard", backTestTag = "leaderboard_back_button", onBack = onBack) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = SideCardBg,
            border = BorderStroke(1.6.dp, SideGold.copy(alpha = 0.8f)),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = SideGold, modifier = Modifier.size(48.dp))
                Text(displayName, color = Color.White, fontFamily = OutfitFontFamily, fontSize = 18.sp, fontWeight = FontWeight.Black)
                Text("VIP $vipLevel", color = SideMint, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Best Win", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
                        Text("₹%,d".format(biggestWin), color = SideGold, fontSize = 18.sp, fontWeight = FontWeight.Black)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Top Wins Sum", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
                        Text("₹%,d".format(totalWon), color = SideMint, fontSize = 18.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }

        Text("Your Top Winning Rounds", color = SideGold, fontSize = 14.sp, fontWeight = FontWeight.Black)

        if (topWins.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF06442F),
                border = BorderStroke(1.dp, SideBorder),
            ) {
                Text(
                    text = "No winning rounds recorded yet.\nPlay games to climb your personal winning board!",
                    color = Color.White.copy(alpha = 0.78f),
                    fontSize = 12.5.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(20.dp),
                )
            }
        } else {
            topWins.forEachIndexed { idx, row ->
                val rankColor = when (idx) {
                    0 -> Color(0xFFFFD700)
                    1 -> Color(0xFFE2E8F0)
                    2 -> Color(0xFFF59E0B)
                    else -> SideMint
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = SideCardBg,
                    border = BorderStroke(1.dp, if (idx < 3) rankColor.copy(alpha = 0.75f) else SideBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(rankColor.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("#${idx + 1}", color = rankColor, fontWeight = FontWeight.Black, fontSize = 12.5.sp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(row.gameName, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Black)
                            Text("Bet ₹${row.betAmount} • ${row.multiplier}", color = Color.White.copy(alpha = 0.68f), fontSize = 11.5.sp)
                        }
                        Text("+₹${row.resultAmount}", color = SideGold, fontFamily = OutfitFontFamily, fontSize = 16.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }
}

@Composable
fun CustomerSupportScreen(
    rawUid: String = "",
    chats: List<FsSupportChat>,
    onSendMessage: (String) -> Unit,
    onShowMessage: (String) -> Unit = {},
    onCloseSound: () -> Unit = {},
    onBack: () -> Unit,
) {
    ContactUsDialog(
        rawUid = rawUid,
        chats = chats,
        onSendMessage = onSendMessage,
        onShowMessage = onShowMessage,
        onCloseSound = onCloseSound,
        onDismiss = onBack,
    )
}

@Composable
fun RewardsTodayScreen(
    weeklyBonusAmount: Long = 60L,
    weeklyClaimed: Boolean,
    promoCount: Int = 0,
    promoClaimed: Boolean = false,
    emailBonusAmount: Long = 0L,
    emailClaimed: Boolean = false,
    levelUpBonusAmount: Long = 50L,
    levelUpUnlocked: Boolean = false,
    levelUpClaimed: Boolean = false,
    monthlyBonusAmount: Long = 140L,
    monthlyUnlocked: Boolean = false,
    monthlyClaimed: Boolean = false,
    specialBonusAmount: Long = 25L,
    specialClaimed: Boolean = false,
    onClaimRow: (RewardTodayRowState) -> Unit,
    onBack: () -> Unit,
) {
    RewardsTodayDialog(
        weeklyBonusAmount = weeklyBonusAmount,
        weeklyClaimed = weeklyClaimed,
        promoCount = promoCount,
        promoClaimed = promoClaimed,
        emailBonusAmount = emailBonusAmount,
        emailClaimed = emailClaimed,
        levelUpBonusAmount = levelUpBonusAmount,
        levelUpUnlocked = levelUpUnlocked,
        levelUpClaimed = levelUpClaimed,
        monthlyBonusAmount = monthlyBonusAmount,
        monthlyUnlocked = monthlyUnlocked,
        monthlyClaimed = monthlyClaimed,
        specialBonusAmount = specialBonusAmount,
        specialClaimed = specialClaimed,
        onClaimRow = onClaimRow,
        onDismiss = onBack,
    )
}
