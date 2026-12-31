package com.example.ui.lobby

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.CurrencyBitcoin
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.viewmodel.MAX_ADD_MONEY_AMOUNT
import kotlin.math.roundToLong

private val DepBgTop = Color(0xFF0A6646)
private val DepBgDark = Color(0xFF043B29)
private val DepCardDark = Color(0xFF032D20)
private val DepCardSelected = Color(0xFF0E6E4E)
private val DepMint = Color(0xFF28E09E)
private val DepGold = Color(0xFFFFD54F)

private data class DepositPreset(val amount: Long, val wheelBadge: String? = null)
private data class PaymentChannel(
    val id: String,
    val label: String,
    val shortBadge: String,
    val badgeBg: Color,
    val badgeText: Color,
    val minAmount: Long,
    val maxAmount: Long,
)

private val OnlinePresets = listOf(
    DepositPreset(20L),
    DepositPreset(30L),
    DepositPreset(50L),
    DepositPreset(100L),
    DepositPreset(200L, "+1"),
    DepositPreset(300L, "+1"),
    DepositPreset(500L, "+2"),
    DepositPreset(1_000L, "+3"),
    DepositPreset(2_000L, "+4"),
    DepositPreset(3_000L, "+4"),
    DepositPreset(5_000L, "+5"),
    DepositPreset(10_000L, "+6"),
    DepositPreset(20_000L, "+7"),
)

private val OnlineChannels = listOf(
    PaymentChannel("spin567_vip", "SPIN567 VIP", "UPI", Color(0xFFFFF8E1), Color(0xFF1B5E20), 500L, 5_000L),
    PaymentChannel("upi_best", "UPI BEST", "UPI", Color(0xFFFFF8E1), Color(0xFFB45309), 100L, 10_000L),
    PaymentChannel("paytm_qr", "Paytm+QR", "Paytm", Color(0xFF0284C7), Color.White, 100L, 20_000L),
    PaymentChannel("upi_01", "UPI 01", "UPI", Color(0xFFFFF8E1), Color(0xFF047857), 20L, 5_000L),
    PaymentChannel("upay", "UPAY", "UPAY", Color(0xFF7C3AED), Color.White, 100L, 20_000L),
)

private val CryptoChannels = listOf(
    PaymentChannel("usdt_trc20", "USDT TRC20", "USDT", Color(0xFF059669), Color.White, 500L, 50_000L),
    PaymentChannel("usdt_bep20", "USDT BEP20", "BNB", Color(0xFFD97706), Color.White, 500L, 50_000L),
    PaymentChannel("btc_pay", "Bitcoin", "BTC", Color(0xFFF59E0B), Color(0xFF1F1200), 1_000L, 100_000L),
)

/**
 * Full-screen Deposit / Add Money screen matching Screenshot_20261228-170743_8eb75639.jpg
 * and Screenshot_20261228-170746_76ba3f71.jpg.
 */
@Composable
fun DepositAddMoneyScreen(
    currentBalance: Long,
    onAddCoins: (Long) -> Unit,
    onOpenSupport: (String) -> Unit,
    onBack: () -> Unit,
    onProceedToPayment: ((Long) -> Unit)? = null,
    onOpenTransactions: (() -> Unit)? = null,
    adminQuickAmounts: List<Long> = emptyList(),
) {
    var selectedTab by remember { mutableStateOf(0) } // 0 = Online, 1 = Crypto
    val displayPresets = remember(adminQuickAmounts) {
        if (adminQuickAmounts.isNotEmpty()) {
            adminQuickAmounts.distinct().sorted().map { amt ->
                val badge = OnlinePresets.firstOrNull { it.amount == amt }?.wheelBadge
                DepositPreset(amt, badge)
            }
        } else {
            OnlinePresets
        }
    }
    var amountText by remember {
        mutableStateOf(
            if (adminQuickAmounts.isNotEmpty()) adminQuickAmounts.sorted().first().toString() else "500",
        )
    }
    var selectedChannelId by remember { mutableStateOf(OnlineChannels.first().id) }
    var voucherSelected by remember { mutableStateOf(true) }

    val activeChannels = if (selectedTab == 0) OnlineChannels else CryptoChannels
    val selectedChannel = activeChannels.firstOrNull { it.id == selectedChannelId } ?: activeChannels.first()

    val parsedAmount = amountText.toLongOrNull() ?: 0L
    val voucherEligible = voucherSelected && parsedAmount >= 500L
    val voucherBonus = if (voucherEligible) {
        (parsedAmount * 0.10).roundToLong().coerceAtMost(10_000L)
    } else 0L
    val totalCashCredited = parsedAmount + voucherBonus
    val isValidAmount = parsedAmount in 1L..MAX_ADD_MONEY_AMOUNT

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(DepBgTop, DepBgDark, Color(0xFF022B1E)),
                ),
            ),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 540.dp)
                .windowInsetsPadding(WindowInsets.statusBars)
                .navigationBarsPadding(),
        ) {
            // Top Deposit Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF159B69), Color(0xFF0C744F)),
                        ),
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onBack)
                        .testTag("deposit_back_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(Color(0xFF1DC48C), Color(0xFF086646))))
                            .border(1.4.dp, Color(0xFF8EFAD0), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = DepGold,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                Text(
                    text = "Deposit",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                )

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable {
                            if (onOpenTransactions != null) onOpenTransactions()
                            else onOpenSupport("Deposit records are tracked inside your wallet history.")
                        }
                        .testTag("deposit_history_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(Color(0xFF1DC48C), Color(0xFF086646))))
                            .border(1.4.dp, Color(0xFF8EFAD0), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EditNote,
                            contentDescription = "Deposit Records",
                            tint = Color(0xFFFFF5C2),
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }

            // Scrollable Deposit Content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Current Balance Banner
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "Current Balance",
                        color = DepMint,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = String.format("%,.2f", currentBalance.toDouble()),
                        color = Color.White,
                        fontSize = 31.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.testTag("deposit_current_balance"),
                    )
                }

                // Online | Crypto Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DepositModeTab(
                        label = "Online",
                        icon = Icons.Rounded.PhoneAndroid,
                        active = selectedTab == 0,
                        onClick = {
                            selectedTab = 0
                            selectedChannelId = OnlineChannels.first().id
                        },
                    )
                    DepositModeTab(
                        label = "Crypto",
                        icon = Icons.Rounded.CurrencyBitcoin,
                        active = selectedTab == 1,
                        onClick = {
                            selectedTab = 1
                            selectedChannelId = CryptoChannels.first().id
                        },
                    )
                }

                // Amount Input Pill with ₹ prefix & X clear button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(DepCardDark)
                        .border(1.dp, Color(0xFF0E6C4D), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "₹",
                        color = DepMint,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(end = 10.dp),
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        if (amountText.isEmpty()) {
                            Text(
                                text = "Enter amount",
                                color = Color.White.copy(alpha = 0.4f),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        BasicTextField(
                            value = amountText,
                            onValueChange = { raw -> amountText = raw.filter { it.isDigit() }.take(6) },
                            singleLine = true,
                            textStyle = TextStyle(
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Black,
                            ),
                            cursorBrush = SolidColor(DepMint),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("deposit_amount_input"),
                        )
                    }
                    if (amountText.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .clickable { amountText = "" }
                                .testTag("deposit_clear_amount_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear amount",
                                tint = Color.White,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }
                }

                // 4-Column Amount Preset Grid (live from Admin Add UPI, or defaults if empty)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    displayPresets.chunked(4).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            rowItems.forEach { preset ->
                                val selected = parsedAmount == preset.amount
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(top = 4.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (selected) DepCardSelected else DepCardDark)
                                            .border(
                                                width = if (selected) 1.6.dp else 1.dp,
                                                color = if (selected) DepMint else Color(0xFF0A523B),
                                                shape = RoundedCornerShape(6.dp),
                                            )
                                            .clickable { amountText = preset.amount.toString() }
                                            .testTag("deposit_preset_${preset.amount}"),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "%,d".format(preset.amount),
                                            color = Color.White,
                                            fontSize = 14.sp,
                                            fontWeight = if (selected) FontWeight.Black else FontWeight.SemiBold,
                                        )
                                    }

                                    // Mini rainbow wheel +1..+7 badge at top-left corner
                                    if (preset.wheelBadge != null) {
                                        MiniWheelBonusBadge(
                                            label = preset.wheelBadge,
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .offset(x = (-2).dp, y = (-2).dp),
                                        )
                                    }
                                }
                            }
                            repeat(4 - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                // Payment Method Section
                SectionAccentHeader(title = "Payment Method")
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    activeChannels.chunked(3).forEach { rowChannels ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            rowChannels.forEach { channel ->
                                val selected = selectedChannel.id == channel.id
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (selected) DepCardSelected else DepCardDark)
                                        .border(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) DepMint else Color(0xFF0B5840),
                                            shape = RoundedCornerShape(6.dp),
                                        )
                                        .clickable { selectedChannelId = channel.id }
                                        .padding(horizontal = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(channel.badgeBg),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = channel.shortBadge,
                                            color = channel.badgeText,
                                            fontSize = 7.5.sp,
                                            fontWeight = FontWeight.Black,
                                            maxLines = 1,
                                        )
                                    }
                                    Text(
                                        text = channel.label,
                                        color = Color.White,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            repeat(3 - rowChannels.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                // Cash / Bonus Summary Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = DepCardDark,
                    border = BorderStroke(1.dp, Color(0xFF0C5F44)),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "Deposit min:%,d & max:%,d allowed each time".format(
                                selectedChannel.minAmount,
                                selectedChannel.maxAmount,
                            ),
                            color = Color.White.copy(alpha = 0.92f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            DepositSummaryPill(
                                label = "Cash",
                                value = String.format("%,.2f", totalCashCredited.toDouble()),
                                modifier = Modifier.weight(1f),
                            )
                            DepositSummaryPill(
                                label = "Bonus",
                                value = "0",
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                // Deposit Offer Voucher Section
                SectionAccentHeader(title = "Deposit Offer Voucher")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(DepCardDark)
                        .border(1.dp, Color(0xFF0C5F44), RoundedCornerShape(10.dp))
                        .clickable { voucherSelected = !voucherSelected }
                        .padding(horizontal = 10.dp, vertical = 10.dp)
                        .testTag("deposit_voucher_toggle"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // Selection radio circle
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .border(2.dp, if (voucherSelected) Color(0xFF7BFF9F) else Color(0xFF64748B), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (voucherSelected) {
                            Box(
                                modifier = Modifier
                                    .size(11.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF4ADE80)),
                            )
                        }
                    }

                    // Golden +10% Deposit Voucher ticket
                    GoldenDepositVoucherTicket(
                        modifier = Modifier.weight(1f),
                    )

                    // Right red count badge & chevron
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFDC2626)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("2", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black)
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Exact Uploaded Glossy Green-Gold "Deposit Now" Button Image
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.btn_deposit_now),
                        contentDescription = "Deposit Now",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .width(236.dp)
                            .height(80.dp)
                            .alpha(if (isValidAmount) 1f else 0.48f)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(enabled = isValidAmount) {
                                if (onProceedToPayment != null) {
                                    onProceedToPayment(parsedAmount)
                                } else {
                                    onAddCoins(totalCashCredited)
                                    onBack()
                                }
                            }
                            .testTag("add_coins_confirm_button"),
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Exact Uploaded Glossy Green-Gold "Deposit History" & "Customer Care" Buttons
                Image(
                    painter = painterResource(id = R.drawable.btn_deposit_history),
                    contentDescription = "Deposit History",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(78.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            if (onOpenTransactions != null) onOpenTransactions()
                            else onOpenSupport("Deposit history opens inside My Transactions.")
                        }
                        .testTag("deposit_history_image_button"),
                )
                Image(
                    painter = painterResource(id = R.drawable.btn_customer_care),
                    contentDescription = "Customer Care",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(78.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onOpenSupport("24/7 online customer service is available inside the app.") }
                        .testTag("deposit_customer_care_image_button"),
                )

                // Warning footer matching Screenshot 5
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Warning,
                        contentDescription = null,
                        tint = DepGold,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "1. Make sure to verify account details from payment channel",
                        color = DepGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Text(
                    text = "Virtual play currency for entertainment only. No real money transactions.",
                    color = Color.White.copy(alpha = 0.50f),
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                )
            }
        }
    }
}

@Composable
private fun DepositModeTab(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    active: Boolean,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) DepMint else Color.White,
                modifier = Modifier.size(19.dp),
            )
            Text(
                text = label,
                color = if (active) DepMint else Color.White,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.ExtraBold,
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .width(74.dp)
                .height(2.5.dp)
                .background(if (active) DepMint else Color.Transparent, RoundedCornerShape(999.dp)),
        )
    }
}

@Composable
private fun SectionAccentHeader(title: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(17.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(DepMint),
        )
        Text(
            text = title,
            color = DepMint,
            fontSize = 15.sp,
            fontWeight = FontWeight.Black,
        )
    }
}

@Composable
private fun DepositSummaryPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(
                Brush.radialGradient(
                    listOf(Color(0xFF0A4D38), Color(0xFF021610)),
                ),
            )
            .border(1.dp, DepGold.copy(alpha = 0.72f), RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = label,
            color = DepMint,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.TopStart),
        )
        Text(
            text = value,
            color = Color.White,
            fontSize = 17.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 1.dp),
        )
    }
}

@Composable
private fun MiniWheelBonusBadge(label: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(22.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val colors = listOf(Color(0xFFEF4444), Color(0xFFF59E0B), Color(0xFF10B981), Color(0xFF3B82F6), Color(0xFFA855F7))
            val sweep = 360f / colors.size
            colors.forEachIndexed { i, c ->
                drawArc(
                    color = c,
                    startAngle = i * sweep,
                    sweepAngle = sweep,
                    useCenter = true,
                )
            }
            drawCircle(color = Color.White, radius = size.minDimension * 0.44f, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx()))
        }
        Text(
            text = label,
            color = Color.White,
            fontSize = 8.sp,
            fontWeight = FontWeight.Black,
        )
    }
}

@Composable
private fun GoldenDepositVoucherTicket(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .height(92.dp)
            .shadow(4.dp, RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFFFFD600), Color(0xFFFFEA61), Color(0xFFFFB300)),
                ),
            )
            .border(1.2.dp, Color(0xFFB45309), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // Left +10% seal
        Column(
            modifier = Modifier.width(66.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(0xFFDC2626))
                    .padding(horizontal = 8.dp, vertical = 1.5.dp),
            ) {
                Text("+10%", color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Black)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "DEPOSIT\nVOUCHER",
                color = Color(0xFF92400E),
                fontSize = 9.5.sp,
                lineHeight = 11.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
            )
        }

        // Perforated cut divider + scissors icon
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.height(74.dp),
        ) {
            Box(modifier = Modifier.width(1.dp).weight(1f).background(Color(0xFF92400E).copy(alpha = 0.55f)))
            Icon(
                imageVector = Icons.Rounded.ContentCut,
                contentDescription = null,
                tint = Color(0xFF92400E),
                modifier = Modifier.size(11.dp),
            )
            Box(modifier = Modifier.width(1.dp).weight(1f).background(Color(0xFF92400E).copy(alpha = 0.55f)))
        }

        // Right terms & countdown badge (cleanly spaced with zero overlap)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = "10% RECHARGE VOUCHER — 100% BONUS!",
                color = Color(0xFF7F1D1D),
                fontSize = 7.6.sp,
                fontWeight = FontWeight.Black,
                lineHeight = 9.5.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text("1 Minimum Deposit: 500", color = Color(0xFF5C2800), fontSize = 7.2.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text("2 Get Extra 10%", color = Color(0xFF5C2800), fontSize = 7.2.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text("3 Max Rewards 10,000", color = Color(0xFF5C2800), fontSize = 7.2.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0xFF3E3518))
                        .padding(horizontal = 6.dp, vertical = 2.5.dp),
                ) {
                    Text("06:53:44", color = Color.White, fontSize = 7.8.sp, fontWeight = FontWeight.Bold)
                }
            }
            Text(
                text = "Expire Today 23:59:59",
                color = Color(0xFF78350F),
                fontSize = 6.8.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
        }
    }
}

