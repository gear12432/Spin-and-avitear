package com.example.ui.lobby

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Redeem
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firebase.FsLobbySlider
import com.example.firebase.FsPromoCode
import com.example.ui.theme.OutfitFontFamily
import java.util.Locale

internal val SideBgTop = Color(0xFF0A6646)
internal val SideBgMid = Color(0xFF043B29)
internal val SideBgDeep = Color(0xFF02261A)
internal val SideCardBg = Color(0xFF032D20)
internal val SideMint = Color(0xFF28E09E)
internal val SideGold = Color(0xFFFFD54F)
internal val SideBorder = Color(0xFF147855)

@Composable
internal fun SideMenuScreenShell(
    title: String,
    backTestTag: String,
    onBack: () -> Unit,
    trailing: (@Composable () -> Unit)? = null,
    scrollable: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SideBgTop, SideBgMid, SideBgDeep))),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 540.dp)
                .windowInsetsPadding(WindowInsets.statusBars)
                .navigationBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color(0xFF159B69), Color(0xFF0C744F))))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onBack)
                        .testTag(backTestTag),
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
                            tint = SideGold,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Text(
                    text = title,
                    color = Color.White,
                    fontFamily = OutfitFontFamily,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                )
                Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                    trailing?.invoke()
                }
            }

            val bodyModifier = if (scrollable) {
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            } else {
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
            }
            Column(
                modifier = bodyModifier,
                verticalArrangement = if (scrollable) Arrangement.spacedBy(12.dp) else Arrangement.Top,
                content = content,
            )
        }
    }
}

private fun copyText(context: Context, label: String, text: String) {
    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    cb.setPrimaryClip(ClipData.newPlainText(label, text))
}

private fun shareInvite(context: Context, code: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, "Join me on Spin 567! Use my referral code: $code")
    }
    runCatching { context.startActivity(Intent.createChooser(intent, "Share Referral Code")) }
}

@Composable
fun NoticeScreen(
    sliders: List<FsLobbySlider>,
    notifications: List<LobbyNotification>,
    onMarkAllRead: () -> Unit,
    onBack: () -> Unit,
) {
    SideMenuScreenShell(title = "Notice", backTestTag = "notice_back_button", onBack = onBack) {
        if (sliders.isNotEmpty()) {
            Text("Live Announcements", color = SideGold, fontSize = 14.sp, fontWeight = FontWeight.Black)
            sliders.filter { it.active }.forEach { slider ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF084B32),
                    border = BorderStroke(1.2.dp, SideGold.copy(alpha = 0.55f)),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(Icons.Rounded.Campaign, contentDescription = null, tint = SideGold, modifier = Modifier.size(26.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(slider.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Black)
                            Text(slider.message, color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp, lineHeight = 17.sp)
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("App Notices", color = SideMint, fontSize = 14.sp, fontWeight = FontWeight.Black)
            if (notifications.any { it.isUnread }) {
                Text(
                    text = "Mark all read",
                    color = SideGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable(onClick = onMarkAllRead).padding(6.dp),
                )
            }
        }

        if (notifications.isEmpty() && sliders.isEmpty()) {
            Text(
                text = "No notices right now.",
                color = Color.White.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
            )
        } else {
            notifications.forEach { n ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = SideCardBg,
                    border = BorderStroke(1.dp, if (n.isUnread) SideMint else SideBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = if (n.isUnread) SideMint else Color.White.copy(alpha = 0.5f),
                            modifier = Modifier.size(22.dp),
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(n.title, color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.Black)
                                Text(n.timeAgo, color = SideGold, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                            }
                            Text(n.message, color = Color.White.copy(alpha = 0.78f), fontSize = 12.sp, lineHeight = 17.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PromoCodeScreen(
    livePromos: List<FsPromoCode>,
    ownReferralCode: String = "",
    onRedeemPromo: (code: String, bonusAmount: Long) -> Unit,
    onApplyReferralCode: (code: String) -> Unit = {},
    onBack: () -> Unit,
) {
    var codeInput by remember { mutableStateOf("") }
    var redeemedCodes by remember { mutableStateOf(setOf<String>()) }
    var statusMessage by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    SideMenuScreenShell(title = "Promo Code", backTestTag = "promo_code_back_button", onBack = onBack) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = SideCardBg,
            border = BorderStroke(1.5.dp, SideGold.copy(alpha = 0.75f)),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(Icons.Rounded.ConfirmationNumber, contentDescription = null, tint = SideGold, modifier = Modifier.size(44.dp))
                Text("Enter Your Promo Code", color = Color.White, fontFamily = OutfitFontFamily, fontSize = 18.sp, fontWeight = FontWeight.Black)
                OutlinedTextField(
                    value = codeInput,
                    onValueChange = {
                        codeInput = it.uppercase(Locale.US).filter { ch -> ch.isLetterOrDigit() || ch == '_' || ch == '-' }.take(24)
                        statusMessage = null
                    },
                    label = { Text("Promo Code") },
                    placeholder = { Text("e.g. BONUS100", color = Color.White.copy(alpha = 0.45f)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SideMint,
                        unfocusedBorderColor = SideBorder,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = SideMint,
                        unfocusedLabelColor = Color.White.copy(alpha = 0.7f),
                        cursorColor = SideGold,
                        focusedContainerColor = Color(0xFF022017),
                        unfocusedContainerColor = Color(0xFF022017),
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("promo_code_input"),
                )

                statusMessage?.let { (ok, msg) ->
                    Text(
                        text = msg,
                        color = if (ok) SideMint else Color(0xFFFF8A80),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                }

                Button(
                    onClick = {
                        val clean = codeInput.trim().uppercase(Locale.US)
                        val match = livePromos.firstOrNull { it.code.equals(clean, ignoreCase = true) }
                        when {
                            clean.isBlank() -> statusMessage = false to "Please enter a promo or invite code."
                            clean in redeemedCodes -> statusMessage = false to "You already applied this code."
                            match != null && !match.active -> statusMessage = false to "This promo code is currently inactive."
                            match != null && match.usageLimit in 1..match.usedCount -> statusMessage = false to "Promo code usage limit reached."
                            match != null -> {
                                redeemedCodes = redeemedCodes + clean
                                onRedeemPromo(match.code, match.bonusAmount)
                                onApplyReferralCode(match.code)
                                statusMessage = true to "Success! ₹${match.bonusAmount} bonus added & invite counted."
                                codeInput = ""
                            }
                            ownReferralCode.isNotBlank() && clean.equals(ownReferralCode.trim(), ignoreCase = true) -> {
                                statusMessage = false to "You cannot apply your own referral code."
                            }
                            clean.length >= 4 -> {
                                redeemedCodes = redeemedCodes + clean
                                onApplyReferralCode(clean)
                                statusMessage = true to "Invite code $clean applied! Valid invite counted."
                                codeInput = ""
                            }
                            else -> statusMessage = false to "Invalid promo or invite code."
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SideGold, contentColor = Color(0xFF281900)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("promo_redeem_button"),
                ) {
                    Text("Redeem Now", fontFamily = OutfitFontFamily, fontWeight = FontWeight.Black, fontSize = 15.sp)
                }
            }
        }

        val activePromos = livePromos.filter { it.active }
        if (activePromos.isNotEmpty()) {
            Text("Active Promo Codes", color = SideMint, fontSize = 13.5.sp, fontWeight = FontWeight.Black)
            activePromos.forEach { promo ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF06442F),
                    border = BorderStroke(1.dp, SideBorder),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { codeInput = promo.code.uppercase(Locale.US) }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(promo.code.uppercase(Locale.US), color = SideGold, fontSize = 15.sp, fontWeight = FontWeight.Black)
                            Text("Tap to apply", color = Color.White.copy(alpha = 0.65f), fontSize = 11.sp)
                        }
                        Text("+₹${promo.bonusAmount}", color = SideMint, fontFamily = OutfitFontFamily, fontSize = 16.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }
}
