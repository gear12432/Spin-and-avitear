package com.example.admin.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddCard
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.RoyalPurpleBright
import com.example.ui.theme.SapphireAccent
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.util.CurrencyFormatter

private data class DashboardMetric(
    val title: String,
    val value: String,
    val icon: ImageVector,
    val accent: Color,
    val targetSection: AdminSection,
)

@Composable
fun AdminDashboardScreen(
    uiState: AdminUiState,
    onNavigate: (AdminSection) -> Unit,
    modifier: Modifier = Modifier,
) {
    val metrics = listOf(
        // Row 1 (3 boxes in single line)
        DashboardMetric("Total User", uiState.totalUsers.toString(), Icons.Rounded.Group, SapphireAccent, AdminSection.ALL_USERS),
        DashboardMetric("Total Admin", uiState.totalAdmins.toString(), Icons.Rounded.AdminPanelSettings, GoldBright, AdminSection.ALL_USERS),
        DashboardMetric("Active User", uiState.activeUsers.toString(), Icons.Rounded.CheckCircle, EmeraldAccent, AdminSection.ALL_USERS),
        // Row 2 (3 boxes in single line)
        DashboardMetric("Total Withdrawal", CurrencyFormatter.formatRupees(uiState.totalWithdrawalAmount), Icons.Rounded.AccountBalanceWallet, GoldPrimary, AdminSection.WITHDRAWAL),
        DashboardMetric("Withdraw Req", uiState.pendingWithdrawalRequests.toString(), Icons.Rounded.PendingActions, Color(0xFFFF7B7B), AdminSection.WITHDRAWAL),
        DashboardMetric("Add Money Req", uiState.pendingAddMoneyRequests.toString(), Icons.Rounded.AddCard, CyanGlow, AdminSection.ADD_MONEY),
        // Row 3 (3 boxes in single line)
        DashboardMetric("Chat Request", uiState.openChatRequests.toString(), Icons.Rounded.SupportAgent, RoyalPurpleBright, AdminSection.CONTACT_US),
        DashboardMetric("Total Game", uiState.totalGames.toString(), Icons.Rounded.SportsEsports, SapphireAccent, AdminSection.GAMES),
        DashboardMetric("Live Games", uiState.visibleGames.toString(), Icons.Rounded.Visibility, EmeraldAccent, AdminSection.GAMES),
    )

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Honest data-mode status pill
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = SurfaceCard.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.Info, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                Text(
                    text = if (uiState.isCloudLive) {
                        "LIVE Cloud Firestore connected (spin-e81bc). All users, games, requests, sliders & chats update in real time."
                    } else {
                        "Local mode active. Register com.spinindiaspin.admin.gkgame & sign in as an /admins/{uid} user in Firebase spin-e81bc to stream live cloud data."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                )
            }
        }

        // Strict 3-box-per-row KPI Grid (3 rows × 3 columns)
        metrics.chunked(3).forEachIndexed { rowIdx, rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                rowItems.forEachIndexed { colIdx, metric ->
                    DashboardStatCard(
                        metric = metric,
                        testTag = "dash_box_${rowIdx}_$colIdx",
                        onClick = { onNavigate(metric.targetSection) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Quick Actions section
        Text(
            text = "Quick Controls",
            style = MaterialTheme.typography.titleLarge,
            color = GoldBright,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            QuickJumpCard("Manage Games", "${uiState.visibleGames}/${uiState.totalGames} Visible", EmeraldAccent, { onNavigate(AdminSection.GAMES) }, Modifier.weight(1f))
            QuickJumpCard("Add Money", "${uiState.pendingAddMoneyRequests} Pending", CyanGlow, { onNavigate(AdminSection.ADD_MONEY) }, Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            QuickJumpCard("Withdrawals", "${uiState.pendingWithdrawalRequests} Pending", GoldPrimary, { onNavigate(AdminSection.WITHDRAWAL) }, Modifier.weight(1f))
            QuickJumpCard("Promo Codes", "${uiState.promos.count { it.isActive }} Active", RoyalPurpleBright, { onNavigate(AdminSection.ADD_PROMO_CODE) }, Modifier.weight(1f))
        }

        // Pending Requests Snapshot
        val pending = uiState.requests.filter { it.status == "PENDING" }.take(4)
        if (pending.isNotEmpty()) {
            Text(
                text = "Pending Requests",
                style = MaterialTheme.typography.titleLarge,
                color = GoldBright,
            )
            pending.forEach { req ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onNavigate(if (req.type == "ADD_MONEY") AdminSection.ADD_MONEY else AdminSection.WITHDRAWAL)
                        },
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceCardElevated,
                    border = BorderStroke(1.dp, SurfaceBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(req.userName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                text = if (req.type == "ADD_MONEY") "Add Money Request" else "Withdrawal Request",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (req.type == "ADD_MONEY") CyanGlow else Color(0xFFFF8A80),
                            )
                        }
                        Text(
                            text = CurrencyFormatter.formatRupees(req.amount),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black, fontFeatureSettings = "tnum"),
                            color = GoldBright,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun DashboardStatCard(
    metric: DashboardMetric,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .height(104.dp)
            .testTag(testTag)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCard,
        border = BorderStroke(1.3.dp, metric.accent.copy(alpha = 0.55f)),
        tonalElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(metric.accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = metric.icon,
                    contentDescription = metric.title,
                    tint = metric.accent,
                    modifier = Modifier.size(17.dp),
                )
            }
            Text(
                text = metric.value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    fontFeatureSettings = "tnum",
                ),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = metric.title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.5.sp,
                    lineHeight = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = TextSecondary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun QuickJumpCard(
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = SurfaceCardElevated,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary, maxLines = 1)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = accent, maxLines = 1)
        }
    }
}
