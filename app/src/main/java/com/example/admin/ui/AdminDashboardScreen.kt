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
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.ui.util.CurrencyFormatter

private data class DashboardMetric(
    val title: String,
    val value: String,
    val icon: ImageVector,
    val accent: Color,
    val softBg: Color,
    val targetSection: AdminSection,
)

@Composable
fun AdminDashboardScreen(
    uiState: AdminUiState,
    onNavigate: (AdminSection) -> Unit,
    onSignInClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onSavePukaarRtp: (Double) -> Unit = {},
    onShowError: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val metrics = listOf(
        // Row 1 (3 boxes in single line)
        DashboardMetric("Total User", uiState.totalUsers.toString(), Icons.Rounded.Group, AdminColors.Blue, AdminColors.BlueSoft, AdminSection.ALL_USERS),
        DashboardMetric("Total Admin", uiState.totalAdmins.toString(), Icons.Rounded.AdminPanelSettings, AdminColors.Amber, AdminColors.AmberSoft, AdminSection.ALL_USERS),
        DashboardMetric("Active User", uiState.activeUsers.toString(), Icons.Rounded.CheckCircle, AdminColors.Emerald, AdminColors.EmeraldSoft, AdminSection.ALL_USERS),
        // Row 2 (3 boxes in single line)
        DashboardMetric("Total Withdrawal", CurrencyFormatter.formatRupees(uiState.totalWithdrawalAmount), Icons.Rounded.AccountBalanceWallet, AdminColors.Amber, AdminColors.AmberSoft, AdminSection.WITHDRAWAL),
        DashboardMetric("Withdraw Req", uiState.pendingWithdrawalRequests.toString(), Icons.Rounded.PendingActions, AdminColors.Danger, AdminColors.DangerSoft, AdminSection.WITHDRAWAL),
        DashboardMetric("Add Money Req", uiState.pendingAddMoneyRequests.toString(), Icons.Rounded.AddCard, AdminColors.Blue, AdminColors.BlueSoft, AdminSection.ADD_MONEY),
        // Row 3 (3 boxes in single line)
        DashboardMetric("Chat Request", uiState.openChatRequests.toString(), Icons.Rounded.SupportAgent, AdminColors.Purple, AdminColors.PurpleSoft, AdminSection.CONTACT_US),
        DashboardMetric("Total Game", uiState.totalGames.toString(), Icons.Rounded.SportsEsports, AdminColors.Blue, AdminColors.BlueSoft, AdminSection.GAMES),
        DashboardMetric("Live Games", uiState.visibleGames.toString(), Icons.Rounded.Visibility, AdminColors.Emerald, AdminColors.EmeraldSoft, AdminSection.GAMES),
    )

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Real-time Cloud Firestore status card (zero fake data banner)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = if (uiState.isCloudLive) AdminColors.EmeraldSoft else AdminColors.Surface,
            border = BorderStroke(
                1.dp,
                if (uiState.isCloudLive) AdminColors.EmeraldBorder else AdminColors.AmberBorder,
            ),
            shadowElevation = 1.dp,
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (uiState.isCloudLive) AdminColors.Emerald else AdminColors.AmberSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (uiState.isCloudLive) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                            contentDescription = "Cloud status",
                            tint = if (uiState.isCloudLive) Color.White else AdminColors.Amber,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (uiState.isCloudLive) {
                                "Live Cloud Firestore Connected"
                            } else {
                                "Waiting for Cloud Firestore"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = AdminColors.TextPrimary,
                        )
                        Text(
                            text = when {
                                uiState.isCloudLive -> "Streaming real-time data from spin-e81bc. Zero demo data is shown."
                                uiState.cloudError.isNotBlank() -> uiState.cloudError
                                else -> "Sign in as an authorized /admins/{uid} account in spin-e81bc to view live users, games, and requests."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = AdminColors.TextSecondary,
                        )
                    }
                }
                if (!uiState.isCloudLive) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (uiState.isFirebaseConfigured && !uiState.isAdminSignedIn) {
                            Button(
                                onClick = onSignInClick,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AdminColors.Emerald,
                                    contentColor = Color.White,
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("admin_google_signin_button"),
                            ) {
                                Icon(Icons.Rounded.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("Admin Google Sign-In", fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                        OutlinedButton(
                            onClick = onRefreshClick,
                            border = BorderStroke(1.dp, AdminColors.BorderStrong),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("admin_dash_refresh_button"),
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = AdminColors.TextPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Retry", color = AdminColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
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

        Text(
            text = "Quick Controls",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = AdminColors.TextPrimary,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            QuickJumpCard("Manage Games", "${uiState.visibleGames}/${uiState.totalGames} Visible", AdminColors.Emerald, AdminColors.EmeraldBorder, { onNavigate(AdminSection.GAMES) }, Modifier.weight(1f))
            QuickJumpCard("Add Money", "${uiState.pendingAddMoneyRequests} Pending", AdminColors.Blue, AdminColors.BlueBorder, { onNavigate(AdminSection.ADD_MONEY) }, Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            QuickJumpCard("Withdrawals", "${uiState.pendingWithdrawalRequests} Pending", AdminColors.Amber, AdminColors.AmberBorder, { onNavigate(AdminSection.WITHDRAWAL) }, Modifier.weight(1f))
            QuickJumpCard("Promo Codes", "${uiState.promos.count { it.isActive }} Active", AdminColors.Purple, AdminColors.PurpleBorder, { onNavigate(AdminSection.ADD_PROMO_CODE) }, Modifier.weight(1f))
        }

        // Live Pukaar 777 Revenue, RTP, Win/Loss & Daily/Monthly Reports
        AdminPukaarReportsPanel(
            totalUsers = uiState.totalUsers,
            config = uiState.pukaarConfig,
            spins = uiState.pukaarSpins,
            auditLogs = uiState.adminAuditLogs,
            onSaveRtpConfig = onSavePukaarRtp,
            onShowError = onShowError,
        )

        val pending = uiState.requests.filter { it.status == "PENDING" }.take(4)
        Text(
            text = "Pending Requests",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = AdminColors.TextPrimary,
        )
        if (pending.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = AdminColors.Surface,
                border = BorderStroke(1.dp, AdminColors.Border),
            ) {
                Text(
                    text = if (uiState.isCloudLive) {
                        "No pending wallet requests in Firestore right now."
                    } else {
                        "Connect Firebase Firestore to view real-time player requests."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = AdminColors.TextMuted,
                    modifier = Modifier.padding(16.dp),
                )
            }
        } else {
            pending.forEach { req ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onNavigate(if (req.type == "ADD_MONEY") AdminSection.ADD_MONEY else AdminSection.WITHDRAWAL)
                        },
                    shape = RoundedCornerShape(14.dp),
                    color = AdminColors.Surface,
                    border = BorderStroke(1.dp, AdminColors.Border),
                    shadowElevation = 1.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(req.userName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AdminColors.TextPrimary)
                            Text(
                                text = if (req.type == "ADD_MONEY") "Add Money Request" else "Withdrawal Request",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (req.type == "ADD_MONEY") AdminColors.Blue else AdminColors.Danger,
                            )
                        }
                        Text(
                            text = CurrencyFormatter.formatRupees(req.amount),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black, fontFeatureSettings = "tnum"),
                            color = AdminColors.Amber,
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
            .height(144.dp)
            .testTag(testTag)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = AdminColors.Surface,
        border = BorderStroke(1.dp, AdminColors.Border),
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(metric.softBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = metric.icon,
                    contentDescription = metric.title,
                    tint = metric.accent,
                    modifier = Modifier.size(27.dp),
                )
            }
            Text(
                text = metric.value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 22.5.sp,
                    fontFeatureSettings = "tnum",
                ),
                color = AdminColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = metric.title,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 14.25.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = AdminColors.TextSecondary,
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
    border: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = AdminColors.Surface,
        border = BorderStroke(1.dp, border),
        shadowElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AdminColors.TextPrimary, maxLines = 1)
            Text(subtitle, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = accent, maxLines = 1)
        }
    }
}
