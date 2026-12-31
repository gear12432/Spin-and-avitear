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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firebase.FsAdminAuditLog
import com.example.firebase.FsPukaarConfig
import com.example.firebase.FsPukaarSpinRecord
import com.example.ui.diamond777.PukaarGameEngine
import com.example.ui.util.CurrencyFormatter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminPukaarReportsPanel(
    totalUsers: Int,
    config: FsPukaarConfig,
    spins: List<FsPukaarSpinRecord>,
    auditLogs: List<FsAdminAuditLog>,
    onSaveRtpConfig: (Double) -> Unit,
    onShowError: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val summary = remember(spins) {
        PukaarGameEngine.summarizeRevenue(
            spins.map { Triple(it.betAmount, it.winningAmount, it.status) },
        )
    }
    val dailyReports = remember(spins) {
        PukaarGameEngine.groupByPeriod(
            spins.map { Triple(it.createdAt?.toDate()?.time ?: 0L, it.betAmount, it.winningAmount) },
            daily = true,
        )
    }
    val monthlyReports = remember(spins) {
        PukaarGameEngine.groupByPeriod(
            spins.map { Triple(it.createdAt?.toDate()?.time ?: 0L, it.betAmount, it.winningAmount) },
            daily = false,
        )
    }

    var rtpInput by remember(config.targetRtpPercent) {
        mutableStateOf(String.format(Locale.US, "%.1f", config.targetRtpPercent))
    }
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Wins, 1=Losses, 2=Daily, 3=Monthly, 4=Audit
    val timeFmt = remember { SimpleDateFormat("dd MMM HH:mm", Locale.US) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Summary KPI card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = AdminColors.Surface,
            border = BorderStroke(1.dp, AdminColors.EmeraldBorder),
            shadowElevation = 1.dp,
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val adminProfitPct = if (summary.totalBets > 0L) {
                    (summary.grossRevenue.toDouble() / summary.totalBets.toDouble()) * 100.0
                } else {
                    100.0
                }
                Text(
                    text = "Pukaar 777 • Firestore 80/20 Profit Engine",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                    color = AdminColors.TextPrimary,
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReportMiniKpi("Total Users", totalUsers.toString(), AdminColors.Blue, Modifier.weight(1f))
                    ReportMiniKpi("Total Spins", summary.totalSpins.toString(), AdminColors.Purple, Modifier.weight(1f))
                    ReportMiniKpi(
                        "Admin Profit %",
                        "${String.format(Locale.US, "%.1f", adminProfitPct)}%",
                        if (adminProfitPct >= 80.0) AdminColors.Emerald else AdminColors.Danger,
                        Modifier.weight(1f),
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReportMiniKpi("Total Bets", CurrencyFormatter.formatRupees(summary.totalBets), AdminColors.Blue, Modifier.weight(1f))
                    ReportMiniKpi(
                        "User Payout (${String.format(Locale.US, "%.1f", summary.actualRtpPercent)}%)",
                        CurrencyFormatter.formatRupees(summary.totalPayouts),
                        AdminColors.Amber,
                        Modifier.weight(1f),
                    )
                    ReportMiniKpi(
                        "Admin Profit",
                        CurrencyFormatter.formatRupees(summary.grossRevenue),
                        if (summary.grossRevenue >= 0L) AdminColors.Emerald else AdminColors.Danger,
                        Modifier.weight(1f),
                    )
                }
                Text(
                    text = "Cloud Firestore 80/20 Engine • Target: 80% Admin Profit / max 20% User Payout  |  Wins: ${summary.winSpins} / Loss: ${summary.lossSpins}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AdminColors.TextSecondary,
                )
            }
        }

        // Disclosed Global RTP Config Card (Immutable Audit Logged)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = AdminColors.Surface,
            border = BorderStroke(1.dp, AdminColors.Border),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Global RTP Config (Fair for All Players)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = AdminColors.TextPrimary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = rtpInput,
                        onValueChange = { rtpInput = it.filter { ch -> ch.isDigit() || ch == '.' }.take(5) },
                        label = { Text("RTP % (70-98)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_pukaar_rtp_input"),
                    )
                    Button(
                        onClick = {
                            val parsed = rtpInput.toDoubleOrNull()
                            if (parsed == null || parsed < 70.0 || parsed > 98.0) {
                                onShowError("Enter a valid global RTP between 70.0% and 98.0%.")
                            } else {
                                onSaveRtpConfig(parsed)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AdminColors.Emerald),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("admin_pukaar_save_rtp_button"),
                    ) {
                        Text("Save RTP", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Filter tabs: Wins | Losses | Daily | Monthly | Audit
        val tabs = listOf(
            "Wins (${summary.winSpins})",
            "Loss (${summary.lossSpins})",
            "Daily",
            "Monthly",
            "Audit",
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            tabs.forEachIndexed { idx, label ->
                val selected = selectedTab == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) AdminColors.Emerald else AdminColors.Surface)
                        .clickable { selectedTab = idx }
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) Color.White else AdminColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // Content Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = AdminColors.Surface,
            border = BorderStroke(1.dp, AdminColors.Border),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                when (selectedTab) {
                    0, 1 -> {
                        val filtered = spins.filter {
                            if (selectedTab == 0) it.winningAmount > 0L else it.winningAmount == 0L
                        }.take(25)
                        if (filtered.isEmpty()) {
                            Text("No records yet.", color = AdminColors.TextMuted, style = MaterialTheme.typography.bodySmall)
                        } else {
                            filtered.forEach { rec ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "${rec.userName} • ${rec.winningPayline} (${rec.multiplier})",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AdminColors.TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            "Bet ₹${rec.betAmount} • Bal ₹${rec.finalBalance} • ${rec.txId.takeLast(8)}",
                                            fontSize = 10.sp,
                                            color = AdminColors.TextSecondary,
                                        )
                                    }
                                    Text(
                                        text = if (rec.winningAmount > 0L) "+₹${rec.winningAmount}" else "₹0",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (rec.winningAmount > 0L) AdminColors.Emerald else AdminColors.Danger,
                                    )
                                }
                                HorizontalDivider(color = AdminColors.Border)
                            }
                        }
                    }

                    2, 3 -> {
                        val list = if (selectedTab == 2) dailyReports else monthlyReports
                        if (list.isEmpty()) {
                            Text("No revenue reports yet.", color = AdminColors.TextMuted, style = MaterialTheme.typography.bodySmall)
                        } else {
                            list.take(15).forEach { r ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column {
                                        Text(r.periodKey, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AdminColors.TextPrimary)
                                        Text(
                                            "${r.spins} spins • Bet ₹${r.totalBets} • Pay ₹${r.totalPayouts}",
                                            fontSize = 10.sp,
                                            color = AdminColors.TextSecondary,
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "₹${r.grossRevenue}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Black,
                                            color = if (r.grossRevenue >= 0L) AdminColors.Emerald else AdminColors.Danger,
                                        )
                                        Text(
                                            "RTP ${String.format(Locale.US, "%.1f", r.actualRtpPercent)}%",
                                            fontSize = 10.sp,
                                            color = AdminColors.TextMuted,
                                        )
                                    }
                                }
                                HorizontalDivider(color = AdminColors.Border)
                            }
                        }
                    }

                    else -> {
                        if (auditLogs.isEmpty()) {
                            Text("No admin config changes logged yet.", color = AdminColors.TextMuted, style = MaterialTheme.typography.bodySmall)
                        } else {
                            auditLogs.take(20).forEach { log ->
                                val tsStr = log.createdAt?.toDate()?.let { timeFmt.format(it) } ?: "Now"
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        "${log.action} • ${log.adminEmail}",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AdminColors.TextPrimary,
                                    )
                                    Text(
                                        "${log.previousValue} → ${log.newValue} ($tsStr)",
                                        fontSize = 10.sp,
                                        color = AdminColors.TextSecondary,
                                    )
                                }
                                HorizontalDivider(color = AdminColors.Border)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportMiniKpi(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(AdminColors.Background)
            .padding(horizontal = 8.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Black, color = accent, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(modifier = Modifier.height(2.dp))
        Text(label, fontSize = 9.5.sp, color = AdminColors.TextSecondary, maxLines = 1)
    }
}
