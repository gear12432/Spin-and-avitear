package com.example.ui.lobby

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.HeadsetMic
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firebase.FsGameHistory
import com.example.firebase.FsWalletRequest
import com.example.ui.theme.OutfitFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val TxHeaderTop = Color(0xFF1A9D6B)
private val TxHeaderBottom = Color(0xFF0A6646)
private val TxBgDark = Color(0xFF044A34)
private val TxBgDeep = Color(0xFF023827)
private val TxBarDark = Color(0xFF02261A)
private val TxCardGreenTop = Color(0xFF16B274)
private val TxCardGreenBottom = Color(0xFF0C8F5C)
private val TxYellow = Color(0xFFFDE047)
private val TxOrange = Color(0xFFF59E0B)
private val TxBlue = Color(0xFF2563EB)
private val TxRed = Color(0xFFDC2626)
private val TxMint = Color(0xFF34D399)

private enum class TxTab(val label: String) {
    DEPOSITS("Deposits"),
    WITHDRAWALS("Withdrawals"),
    BALANCE("Balance"),
    HIGHLIGHTS("Highlights"),
}

private enum class TxDateRange(val label: String, val days: Int) {
    ONE_DAY("1 Day", 1),
    SEVEN_DAYS("7 Days", 7),
    THIRTY_DAYS("30 Days", 30),
}

private fun copyOrderId(context: Context, orderId: String) {
    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    cb.setPrimaryClip(ClipData.newPlainText("Order ID", orderId))
}

private fun formatTxDate(date: Date?): String {
    if (date == null) return ""
    return SimpleDateFormat("MM/dd/yyyy HH:mm", Locale.US).format(date)
}

@Composable
fun MyTransactionsScreen(
    requests: List<FsWalletRequest>,
    gameHistory: List<FsGameHistory>,
    initialTabIndex: Int = 0,
    onContactSupport: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var selectedTab by remember {
        mutableStateOf(TxTab.entries.getOrElse(initialTabIndex) { TxTab.DEPOSITS })
    }
    var selectedRange by remember { mutableStateOf(TxDateRange.THIRTY_DAYS) }
    var depositStatusFilter by remember { mutableStateOf<String?>(null) } // APPROVED, PENDING, REJECTED
    var withdrawalStatusFilter by remember { mutableStateOf<String?>(null) } // APPROVED, PENDING, REJECTED, REFUND
    var balanceFilter by remember { mutableStateOf<String?>(null) } // IN, OUT
    var highlightFilter by remember { mutableIntStateOf(0) } // 0 = All, 1 = Big Wins

    val cutoffMs = remember(selectedRange) {
        System.currentTimeMillis() - (selectedRange.days * 24L * 60L * 60L * 1000L)
    }

    val filteredDeposits = remember(requests, depositStatusFilter, cutoffMs) {
        requests
            .filter { it.type.equals("ADD_MONEY", ignoreCase = true) }
            .filter {
                val ts = it.createdAt?.toDate()?.time
                ts == null || ts >= cutoffMs
            }
            .filter { req ->
                when (depositStatusFilter) {
                    "APPROVED" -> req.status.equals("APPROVED", ignoreCase = true)
                    "PENDING" -> req.status.equals("PENDING", ignoreCase = true)
                    "REJECTED" -> req.status.equals("REJECTED", ignoreCase = true)
                    else -> true
                }
            }
            .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
    }

    val filteredWithdrawals = remember(requests, withdrawalStatusFilter, cutoffMs) {
        requests
            .filter { it.type.equals("WITHDRAWAL", ignoreCase = true) }
            .filter {
                val ts = it.createdAt?.toDate()?.time
                ts == null || ts >= cutoffMs
            }
            .filter { req ->
                when (withdrawalStatusFilter) {
                    "APPROVED" -> req.status.equals("APPROVED", ignoreCase = true)
                    "PENDING" -> req.status.equals("PENDING", ignoreCase = true)
                    "REJECTED" -> req.status.equals("REJECTED", ignoreCase = true)
                    "REFUND" -> req.note.contains("refund", ignoreCase = true)
                    else -> true
                }
            }
            .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
    }

    val filteredBalance = remember(gameHistory, balanceFilter) {
        gameHistory
            .filter { row ->
                val isCredit = row.status.equals("WIN", ignoreCase = true) ||
                    row.status.equals("CASHOUT", ignoreCase = true)
                when (balanceFilter) {
                    "IN" -> isCredit
                    "OUT" -> !isCredit
                    else -> true
                }
            }
            .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
    }

    val filteredHighlights = remember(gameHistory, highlightFilter) {
        gameHistory
            .filter {
                (it.status.equals("WIN", ignoreCase = true) || it.status.equals("CASHOUT", ignoreCase = true)) &&
                    it.resultAmount > 0L
            }
            .filter { if (highlightFilter == 1) it.resultAmount >= 100L else true }
            .sortedByDescending { it.resultAmount }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(TxHeaderTop, TxBgDark, TxBgDeep))),
        contentAlignment = Alignment.TopCenter,
    ) {
        // Subtle vertical emerald grid texture matching reference screenshots
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 28.dp.toPx()
            val lineColor = Color.White.copy(alpha = 0.03f)
            var x = 0f
            while (x < size.width) {
                drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawLine(lineColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                y += step
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 540.dp)
                .windowInsetsPadding(WindowInsets.statusBars)
                .navigationBarsPadding(),
        ) {
            // Header bar matching Screenshot_20261229-222336
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(TxHeaderTop, TxHeaderBottom)))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onBack)
                        .testTag("transactions_back_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(Color(0xFF21C08A), Color(0xFF075D40))))
                            .border(1.4.dp, Color(0xFF8EFAD0), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = TxYellow,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                Text(
                    text = "My Transactions",
                    color = Color.White,
                    fontFamily = OutfitFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                )

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { onContactSupport("24/7 customer service for transaction inquiries.") }
                        .testTag("transactions_support_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(Color(0xFF66F0A3), Color(0xFF10A865))))
                            .border(1.4.dp, Color.White.copy(alpha = 0.7f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.HeadsetMic,
                            contentDescription = "Customer Service",
                            tint = Color(0xFF033322),
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }

            // Segmented Tabs Bar: Deposits | Withdrawals | Balance | Highlights
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                shape = RoundedCornerShape(999.dp),
                color = TxBarDark,
                border = BorderStroke(1.dp, Color(0xFF0E684A)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TxTab.entries.forEach { tab ->
                        val active = selectedTab == tab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .then(
                                    if (active) {
                                        Modifier
                                            .background(Brush.verticalGradient(listOf(Color(0xFF28C68E), Color(0xFF0B6F4C))))
                                            .border(1.dp, Color(0xFF8CF7CE), RoundedCornerShape(999.dp))
                                    } else {
                                        Modifier
                                    },
                                )
                                .clickable { selectedTab = tab }
                                .testTag("tx_tab_${tab.name.lowercase(Locale.US)}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = tab.label,
                                color = Color.White,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Funnel bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 2.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFF02261A).copy(alpha = 0.72f))
                    .border(1.dp, Color(0xFF0F6B4D), RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.FilterAlt,
                    contentDescription = "Filter",
                    tint = TxMint,
                    modifier = Modifier.size(16.dp),
                )
            }

            // Filter Pills row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                when (selectedTab) {
                    TxTab.DEPOSITS -> {
                        TxFilterPill("Succeed", depositStatusFilter == "APPROVED") {
                            depositStatusFilter = if (depositStatusFilter == "APPROVED") null else "APPROVED"
                        }
                        TxFilterPill("Pending", depositStatusFilter == "PENDING") {
                            depositStatusFilter = if (depositStatusFilter == "PENDING") null else "PENDING"
                        }
                        TxFilterPill("Request failed", depositStatusFilter == "REJECTED") {
                            depositStatusFilter = if (depositStatusFilter == "REJECTED") null else "REJECTED"
                        }
                    }

                    TxTab.WITHDRAWALS -> {
                        TxFilterPill("Succeed", withdrawalStatusFilter == "APPROVED") {
                            withdrawalStatusFilter = if (withdrawalStatusFilter == "APPROVED") null else "APPROVED"
                        }
                        TxFilterPill("Pending", withdrawalStatusFilter == "PENDING") {
                            withdrawalStatusFilter = if (withdrawalStatusFilter == "PENDING") null else "PENDING"
                        }
                        TxFilterPill("Fail", withdrawalStatusFilter == "REJECTED") {
                            withdrawalStatusFilter = if (withdrawalStatusFilter == "REJECTED") null else "REJECTED"
                        }
                        TxFilterPill("Refund", withdrawalStatusFilter == "REFUND") {
                            withdrawalStatusFilter = if (withdrawalStatusFilter == "REFUND") null else "REFUND"
                        }
                    }

                    TxTab.BALANCE -> {
                        TxFilterPill("Balance in", balanceFilter == "IN") {
                            balanceFilter = if (balanceFilter == "IN") null else "IN"
                        }
                        TxFilterPill("Balance out", balanceFilter == "OUT") {
                            balanceFilter = if (balanceFilter == "OUT") null else "OUT"
                        }
                    }

                    TxTab.HIGHLIGHTS -> {
                        TxFilterPill("All Wins", highlightFilter == 0) { highlightFilter = 0 }
                        TxFilterPill("Big Wins (₹100+)", highlightFilter == 1) { highlightFilter = 1 }
                    }
                }
            }

            // Yellow Info Notice Strip
            val noticeText = when (selectedTab) {
                TxTab.DEPOSITS -> "Deposit is usually credited in minutes"
                TxTab.WITHDRAWALS -> "Withdraw is usually processed in minutes"
                TxTab.BALANCE -> "All your balance records are displayed here"
                TxTab.HIGHLIGHTS -> "Your winning highlights from games"
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF042D20))
                    .border(1.dp, Color(0xFF0E684A), RoundedCornerShape(6.dp))
                    .padding(vertical = 8.dp, horizontal = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = noticeText,
                    color = TxYellow,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
            }

            // Date range switcher bar (Deposits & Withdrawals)
            if (selectedTab == TxTab.DEPOSITS || selectedTab == TxTab.WITHDRAWALS) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    shape = RoundedCornerShape(999.dp),
                    color = TxBarDark,
                    border = BorderStroke(1.dp, Color(0xFF0E684A)),
                ) {
                    Row(modifier = Modifier.fillMaxWidth().padding(3.dp)) {
                        TxDateRange.entries.forEach { range ->
                            val active = selectedRange == range
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(32.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(
                                        if (active) Brush.horizontalGradient(listOf(Color(0xFF178960), Color(0xFF28B982)))
                                        else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent)),
                                    )
                                    .clickable { selectedRange = range },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = range.label,
                                    color = if (active) Color.White else Color.White.copy(alpha = 0.72f),
                                    fontSize = 12.5.sp,
                                    fontWeight = if (active) FontWeight.Black else FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(10.dp))
            }

            // List Content
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                when (selectedTab) {
                    TxTab.DEPOSITS -> {
                        if (filteredDeposits.isEmpty()) {
                            item {
                                TxEmptyState("No deposit records found yet.\nSubmit a deposit to track it here.")
                            }
                        } else {
                            items(filteredDeposits, key = { it.id.ifBlank { "${it.utrNumber}_${it.amount}_${it.dateTime}" } }) { req ->
                                WalletRequestOrderCard(
                                    request = req,
                                    isWithdrawal = false,
                                    onCopyOrderId = { orderId ->
                                        copyOrderId(context, orderId)
                                        onShowMessage("Order ID copied!")
                                    },
                                    onContactClick = {
                                        onContactSupport("Need help with Deposit Order ${req.utrNumber.ifBlank { req.id }} (₹${req.amount}).")
                                    },
                                )
                            }
                        }
                    }

                    TxTab.WITHDRAWALS -> {
                        if (filteredWithdrawals.isEmpty()) {
                            item {
                                TxEmptyState("No withdrawal records found yet.")
                            }
                        } else {
                            items(filteredWithdrawals, key = { it.id.ifBlank { "${it.amount}_${it.dateTime}" } }) { req ->
                                WalletRequestOrderCard(
                                    request = req,
                                    isWithdrawal = true,
                                    onCopyOrderId = { orderId ->
                                        copyOrderId(context, orderId)
                                        onShowMessage("Order ID copied!")
                                    },
                                    onContactClick = {
                                        onContactSupport("Need help with Withdrawal Order ${req.id} (₹${req.amount}).")
                                    },
                                )
                            }
                        }
                    }

                    TxTab.BALANCE -> {
                        if (filteredBalance.isEmpty()) {
                            item {
                                TxEmptyState("No balance history records yet.\nPlay a game to see live records.")
                            }
                        } else {
                            items(filteredBalance.indices.toList(), key = { idx -> "${filteredBalance[idx].id}_$idx" }) { idx ->
                                val row = filteredBalance[idx]
                                BalanceLedgerRow(record = row)
                                if (idx < filteredBalance.lastIndex) {
                                    HorizontalDivider(color = Color(0xFF0E684A).copy(alpha = 0.65f), thickness = 1.dp)
                                }
                            }
                        }
                    }

                    TxTab.HIGHLIGHTS -> {
                        if (filteredHighlights.isEmpty()) {
                            item {
                                TxEmptyState("No winning highlights yet.\nWin a round to appear here!")
                            }
                        } else {
                            items(filteredHighlights.indices.toList(), key = { idx -> "hl_${filteredHighlights[idx].id}_$idx" }) { idx ->
                                val row = filteredHighlights[idx]
                                BalanceLedgerRow(record = row, highlightGold = true)
                                if (idx < filteredHighlights.lastIndex) {
                                    HorizontalDivider(color = Color(0xFF0E684A).copy(alpha = 0.65f), thickness = 1.dp)
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(14.dp)) }
            }
        }
    }
}

@Composable
private fun TxFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = if (selected) Color(0xFF14855D) else Color.Transparent,
        border = BorderStroke(1.2.dp, if (selected) Color(0xFF7BF2C6) else Color.White.copy(alpha = 0.55f)),
        modifier = Modifier.height(34.dp),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 13.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Black else FontWeight.SemiBold,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun WalletRequestOrderCard(
    request: FsWalletRequest,
    isWithdrawal: Boolean,
    onCopyOrderId: (String) -> Unit,
    onContactClick: () -> Unit,
) {
    val displayOrderId = request.utrNumber.trim().ifBlank {
        request.id.trim().ifBlank { "ORD${request.amount}" }
    }
    val statusUpper = request.status.uppercase(Locale.US)
    val (statusLabel, statusBg) = when (statusUpper) {
        "APPROVED" -> "Succeed" to TxOrange
        "REJECTED" -> "Failed" to TxRed
        else -> "Pending" to TxBlue
    }
    val showHelpStrip = statusUpper != "APPROVED" || isWithdrawal
    val timeLabel = request.dateTime.ifBlank { formatTxDate(request.createdAt?.toDate()) }
    val subtitle = if (isWithdrawal) {
        request.note.ifBlank { "Bank Account / UPI" }
    } else {
        if (request.upiId.isNotBlank()) "UPI QR" else "UPI / Paytm+QR"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.verticalGradient(listOf(TxCardGreenTop, TxCardGreenBottom)))
            .border(1.dp, Color(0xFF56F0B6).copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 8.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = displayOrderId,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .clickable { onCopyOrderId(displayOrderId) },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = "Copy Order ID",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp),
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Surface(
                shape = RoundedCornerShape(topStart = 999.dp, bottomStart = 999.dp),
                color = statusBg,
            ) {
                Text(
                    text = statusLabel,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (isWithdrawal) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.95f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = Color(0xFF0E9F6E),
                        modifier = Modifier.size(28.dp),
                    )
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.White,
                    modifier = Modifier.size(44.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("UPI", color = Color(0xFF0284C7), fontSize = 12.sp, fontWeight = FontWeight.Black)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF0284C7))
                                .padding(vertical = 1.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("QR", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = subtitle,
                    color = Color.White.copy(alpha = 0.94f),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (timeLabel.isNotBlank()) {
                    Text(
                        text = timeLabel,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Text(
                text = String.format(Locale.US, "%.2f", request.amount.toDouble()),
                color = TxYellow,
                fontFamily = OutfitFontFamily,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
            )
        }

        if (showHelpStrip) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Need help with this order? Tap to contact us.",
                    color = Color(0xFF6B7280),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Surface(
                    onClick = onContactClick,
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFF0FB677),
                    modifier = Modifier.height(30.dp),
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Contact us",
                            color = Color.White,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Black,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BalanceLedgerRow(
    record: FsGameHistory,
    highlightGold: Boolean = false,
) {
    val isCredit = record.status.equals("WIN", ignoreCase = true) ||
        record.status.equals("CASHOUT", ignoreCase = true)
    val amountValue = if (isCredit) record.resultAmount else record.betAmount
    val amountColor = when {
        highlightGold -> TxYellow
        isCredit -> Color(0xFF22E574)
        else -> Color(0xFFFF2B2B)
    }
    val iconColor = if (isCredit) Color(0xFF1ED760) else Color(0xFFEF2B2D)
    val timeLabel = formatTxDate(record.createdAt?.toDate())
    val orderLabel = record.id.ifBlank { "${record.gameName.take(2).uppercase(Locale.US)}${amountValue}" }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(iconColor),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (isCredit) Icons.Rounded.AccountBalanceWallet else Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp),
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = orderLabel,
                color = Color.White,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "Type:[${record.gameName}] ${if (isCredit) "Win" else "Bet"}",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
            )
            if (timeLabel.isNotBlank()) {
                Text(
                    text = timeLabel,
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 10.5.sp,
                )
            }
        }

        Text(
            text = "${if (isCredit) "+" else "-"}${String.format(Locale.US, "%.2f", amountValue.toDouble())}",
            color = amountColor,
            fontFamily = OutfitFontFamily,
            fontSize = 14.5.sp,
            fontWeight = FontWeight.Black,
        )
    }
}

@Composable
private fun TxEmptyState(message: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.History,
            contentDescription = null,
            tint = TxMint.copy(alpha = 0.5f),
            modifier = Modifier.size(48.dp),
        )
        Text(
            text = message,
            color = Color.White.copy(alpha = 0.72f),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            lineHeight = 19.sp,
        )
    }
}
