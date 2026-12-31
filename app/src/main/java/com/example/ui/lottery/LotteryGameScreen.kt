package com.example.ui.lottery

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.firebase.FsGameHistory
import com.example.ui.teenpatti.TeenPattiSoundEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val ScreenGoldLight = Color(0xFFFFF59D)
private val ScreenGold = Color(0xFFFFCA28)
private val ScreenGoldDeep = Color(0xFFB45309)
private val ScreenNavyPill = Color(0xCC062870)

@Composable
fun LotteryGameScreen(
    userName: String,
    totalBalance: Long,
    soundEnabled: Boolean,
    myGameHistory: List<FsGameHistory>,
    onBackToLobby: () -> Unit,
    onAddMoneyClick: () -> Unit,
    onPlaceBet: suspend (Long) -> Boolean,
    onRecordRoundHistory: (String, Long, String, Long, String) -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val soundEngine = remember { TeenPattiSoundEngine() }
    LaunchedEffect(soundEnabled) {
        soundEngine.setSoundEnabled(soundEnabled)
    }

    var selectedSlot by remember { mutableStateOf(LotteryDrawSlot.MORNING) }
    var elapsedSeconds by remember { mutableLongStateOf(0L) }
    var showHistory by remember { mutableStateOf(false) }
    var isBooking by remember { mutableStateOf(false) }
    var confirmedTicket by remember { mutableStateOf<PurchasedLotteryTicket?>(null) }
    val purchasedTickets = remember { mutableStateListOf<PurchasedLotteryTicket>() }

    val shortDate = remember { LotteryCatalog.currentDateShort() }
    val prettyDate = remember { LotteryCatalog.currentDatePretty() }
    val tickets = remember(selectedSlot, shortDate) {
        LotteryCatalog.ticketsForSlot(selectedSlot, shortDate)
    }
    val lotteryHistory = remember(myGameHistory) {
        myGameHistory.filter { it.gameName.contains("lottery", ignoreCase = true) }
    }

    // Live 1-second countdown ticker for all lottery tickets
    LaunchedEffect(Unit) {
        while (true) {
            delay(1_000L)
            elapsedSeconds += 1L
        }
    }

    BackHandler {
        when {
            confirmedTicket != null -> confirmedTicket = null
            showHistory -> showHistory = false
            else -> onBackToLobby()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF03174A)),
        contentAlignment = Alignment.Center,
    ) {
        // Full-bleed uploaded Lottery background behind system bars
        Image(
            painter = painterResource(id = R.drawable.bg_lottery_screen),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 540.dp)
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Top Bar: Back + Welcome Pill + Wallet Pill + History Button
                LotteryTopBar(
                    userName = userName.ifBlank { "Player001" },
                    totalBalance = totalBalance,
                    bookedCount = purchasedTickets.size,
                    onBackClick = onBackToLobby,
                    onAddMoneyClick = onAddMoneyClick,
                    onHistoryClick = { showHistory = true },
                )

                // Hero Banner: Crown + Family Lottery + 1-3-5 Balls + Big Rewards
                FamilyLotteryHeroBanner(
                    modifier = Modifier.padding(top = 2.dp),
                )

                // Slot Tabs: Morning | Night | Evening | More
                LotterySlotTabsBar(
                    selectedSlot = selectedSlot,
                    onSelectSlot = { selectedSlot = it },
                    onMoreClick = { showHistory = true },
                    modifier = Modifier.padding(top = 2.dp, bottom = 8.dp),
                )

                // 2-Column Scrollable Grid of 6 Golden Lottery Ticket Cards
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    tickets.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            pair.forEach { offer ->
                                val remaining = (offer.initialCountdownSeconds - elapsedSeconds).coerceAtLeast(0L)
                                val booked = purchasedTickets.any { it.ticketNumber == offer.ticketNumber }
                                LotteryTicketCard(
                                    ticket = offer,
                                    remainingSeconds = remaining,
                                    isBooked = booked,
                                    onPlayClick = {
                                        if (isBooking) return@LotteryTicketCard
                                        if (totalBalance < offer.entryPrice) {
                                            onShowMessage("Insufficient balance! Tap + to add money.")
                                            return@LotteryTicketCard
                                        }
                                        isBooking = true
                                        scope.launch {
                                            try {
                                                val ok = onPlaceBet(offer.entryPrice)
                                                if (ok) {
                                                    val record = PurchasedLotteryTicket(
                                                        ticketNumber = offer.ticketNumber,
                                                        slotLabel = offer.slot.label,
                                                        entryPrice = offer.entryPrice,
                                                        prizeAmount = offer.prizeAmount,
                                                        drawDateLabel = offer.drawDateLabel,
                                                    )
                                                    purchasedTickets.add(record)
                                                    if (soundEnabled) {
                                                        soundEngine.playCoinSound()
                                                    }
                                                    onRecordRoundHistory(
                                                        "Lottery",
                                                        offer.entryPrice,
                                                        "${offer.slot.label} #${offer.ticketNumber}",
                                                        0L,
                                                        "BOOKED",
                                                    )
                                                    confirmedTicket = record
                                                } else {
                                                    onShowMessage("Could not book ticket. Please try again.")
                                                }
                                            } finally {
                                                isBooking = false
                                            }
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }

                // Bottom Curved Marquee "Next Draw" Banner resting above the glowing podium
                LotteryNextDrawMarquee(
                    slot = selectedSlot,
                    dateText = prettyDate,
                    modifier = Modifier.padding(top = 4.dp, bottom = 10.dp),
                )
            }

            // History Overlay (opened via History icon or More pill)
            LotteryHistoryOverlay(
                visible = showHistory,
                purchasedTickets = purchasedTickets,
                remoteHistory = lotteryHistory,
                onDismiss = { showHistory = false },
            )
        }
    }

    // Confirmation Dialog after booking a ticket
    confirmedTicket?.let { ticket ->
        LotteryTicketBookedDialog(
            ticket = ticket,
            onDismiss = { confirmedTicket = null },
            onViewHistory = {
                confirmedTicket = null
                showHistory = true
            },
        )
    }
}

@Composable
private fun LotteryTopBar(
    userName: String,
    totalBalance: Long,
    bookedCount: Int,
    onBackClick: () -> Unit,
    onAddMoneyClick: () -> Unit,
    onHistoryClick: () -> Unit,
) {
    val outfit = com.example.ui.theme.OutfitFontFamily
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        // Circular Back Button (48.dp touch target)
        Box(
            modifier = Modifier
                .size(48.dp)
                .clickable(onClick = onBackClick)
                .testTag("lottery_back_button"),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .shadow(6.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(Color(0xFF2563EB), Color(0xFF0A328A), Color(0xFF041C54))))
                    .border(2.dp, Brush.verticalGradient(listOf(ScreenGoldLight, ScreenGold, ScreenGoldDeep)), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        // Welcome Player Pill
        Row(
            modifier = Modifier
                .weight(1.05f)
                .height(40.dp)
                .shadow(5.dp, RoundedCornerShape(999.dp))
                .clip(RoundedCornerShape(999.dp))
                .background(Brush.verticalGradient(listOf(Color(0xE60B44BA), Color(0xE6052164))))
                .border(1.5.dp, Color(0xFF60A5FA), RoundedCornerShape(999.dp))
                .padding(start = 3.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(ScreenGoldLight, ScreenGold, ScreenGoldDeep)))
                    .border(1.6.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = "Player",
                    tint = Color(0xFF0F2B6B),
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Welcome Back!",
                    fontFamily = outfit,
                    color = Color(0xFFDBEAFE),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    lineHeight = 9.sp,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = userName,
                        fontFamily = outfit,
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = null,
                        tint = Color(0xFF4ADE80),
                        modifier = Modifier.size(12.dp),
                    )
                }
            }
        }

        // Wallet Pill with Glossy 3D Gold Coin + Balance + Green "+" Add Money Button
        Row(
            modifier = Modifier
                .height(40.dp)
                .shadow(5.dp, RoundedCornerShape(999.dp))
                .clip(RoundedCornerShape(999.dp))
                .background(Brush.verticalGradient(listOf(Color(0xE60B44BA), Color(0xE6052164))))
                .border(1.8.dp, Brush.verticalGradient(listOf(ScreenGoldLight, ScreenGold)), RoundedCornerShape(999.dp))
                .padding(start = 5.dp, end = 3.dp)
                .testTag("lottery_wallet_pill"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .shadow(3.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Brush.radialGradient(listOf(Color(0xFFFFF9C4), Color(0xFFFFC107), Color(0xFFB45309))))
                    .border(1.2.dp, Color(0xFF78350F), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "₹",
                    fontFamily = outfit,
                    color = Color(0xFF78350F),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                )
            }
            Text(
                text = "%,d".format(totalBalance),
                fontFamily = outfit,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1,
            )
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(Color(0xFF5BF531), Color(0xFF1FB922), Color(0xFF0B7D14))))
                    .border(1.3.dp, Color(0xFFD9FFBF), CircleShape)
                    .clickable(onClick = onAddMoneyClick)
                    .testTag("lottery_add_money_button"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Add Money",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        // History Circular Icon Button (48.dp touch target)
        Box(
            modifier = Modifier
                .size(48.dp)
                .clickable(onClick = onHistoryClick)
                .testTag("lottery_history_button"),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .shadow(6.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(Color(0xFF2563EB), Color(0xFF0A328A), Color(0xFF041C54))))
                    .border(1.8.dp, Brush.verticalGradient(listOf(ScreenGoldLight, ScreenGold)), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = "Lottery History",
                    tint = Color.White,
                    modifier = Modifier.size(21.dp),
                )
            }
            if (bookedCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-2).dp, y = 2.dp)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(Brush.verticalGradient(listOf(Color(0xFFFF4D4D), Color(0xFFDC2626))))
                        .border(1.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = bookedCount.coerceAtMost(9).toString(),
                        fontFamily = outfit,
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                    )
                }
            }
        }
    }
}

@Composable
private fun LotteryTicketBookedDialog(
    ticket: PurchasedLotteryTicket,
    onDismiss: () -> Unit,
    onViewHistory: () -> Unit,
) {
    val outfit = com.example.ui.theme.OutfitFontFamily
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("lottery_booking_dialog"),
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFF062870),
            border = BorderStroke(2.5.dp, Brush.verticalGradient(listOf(ScreenGoldLight, ScreenGold, ScreenGoldDeep))),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Booked",
                    tint = Color(0xFF4ADE80),
                    modifier = Modifier.size(52.dp),
                )
                Text(
                    text = "Ticket Booked!",
                    fontFamily = outfit,
                    color = ScreenGoldLight,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Black,
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF0A3994),
                    border = BorderStroke(1.dp, ScreenGold.copy(alpha = 0.65f)),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "Ticket No. ${ticket.ticketNumber}",
                            fontFamily = outfit,
                            color = Color.White,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Black,
                        )
                        Text(
                            text = "${ticket.slotLabel} Draw • ${ticket.drawDateLabel}",
                            fontFamily = outfit,
                            color = Color(0xFFBFDBFE),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Entry: ₹%,d  •  1st Prize: ₹%,d".format(ticket.entryPrice, ticket.prizeAmount),
                            fontFamily = outfit,
                            color = Color(0xFF86EFAC),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = onViewHistory,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                    ) {
                        Text("History", fontFamily = outfit, fontWeight = FontWeight.Black, color = Color.White)
                    }
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                    ) {
                        Text("Done", fontFamily = outfit, fontWeight = FontWeight.Black, color = Color.White)
                    }
                }
            }
        }
    }
}
