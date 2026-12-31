package com.example.ui.lobby

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.firebase.FsSupportChat
import com.example.ui.theme.OutfitFontFamily
import kotlin.math.abs

private const val OFFICIAL_WEBSITE_URL = "https://www.spin567vip.com"
private const val SUPPORT_EMAIL = "support@spin777.in"

private fun buildDisplayUid(rawUid: String): String {
    if (rawUid.isBlank()) return "3566757"
    val numericOnly = rawUid.filter { it.isDigit() }
    if (numericOnly.length >= 6) return numericOnly.take(7)
    val hashed = (abs(rawUid.hashCode().toLong()) % 8_999_999L) + 1_000_000L
    return hashed.toString()
}

/**
 * Full-screen modal Contact Us dialog backed by the exact uploaded neon-emerald background artwork.
 * Plays close.wav via onDismiss when tapping TAP TO CLOSE or outside the dialog.
 */
@Composable
fun ContactUsDialog(
    rawUid: String,
    chats: List<FsSupportChat>,
    onSendMessage: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onCloseSound: () -> Unit = {},
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val displayUid = remember(rawUid) { buildDisplayUid(rawUid) }
    var showChatModal by remember { mutableStateOf(false) }
    var showBugReportModal by remember { mutableStateOf(false) }

    fun copyUid() {
        runCatching {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            clipboard?.setPrimaryClip(ClipData.newPlainText("Spin 567 UID", displayUid))
        }
        onShowMessage("UID copied: $displayUid")
    }

    fun openExternalUrl(url: String, fallbackMessage: String) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }.onFailure {
            onShowMessage(fallbackMessage)
        }
    }

    fun openSupportEmail() {
        runCatching {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:$SUPPORT_EMAIL")
                putExtra(Intent.EXTRA_SUBJECT, "Spin 567 Support - UID $displayUid")
            }
            context.startActivity(intent)
        }.onFailure {
            onShowMessage("Email: $SUPPORT_EMAIL")
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.68f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                )
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center,
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .padding(horizontal = 12.dp, vertical = 14.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}, // consume card taps
                    )
                    .testTag("contact_us_dialog_card"),
                contentAlignment = Alignment.Center,
            ) {
                val aspect = 540f / 775f
                val maxH: Dp = maxHeight.coerceAtLeast(360.dp)
                val cardW: Dp
                val cardH: Dp
                if (maxWidth / maxH > aspect) {
                    cardH = maxH
                    cardW = cardH * aspect
                } else {
                    cardW = maxWidth
                    cardH = cardW / aspect
                }

                Box(
                    modifier = Modifier
                        .width(cardW)
                        .height(cardH),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.bg_contact_us_dialog),
                        contentDescription = "Contact Us",
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize(),
                    )

                    // Top-right copy icon hitbox
                    Box(
                        modifier = Modifier
                            .offset(x = cardW * 0.80f, y = cardH * 0.10f)
                            .width(cardW * 0.12f)
                            .height(cardH * 0.08f)
                            .clickable(onClick = ::copyUid)
                            .semantics {
                                role = Role.Button
                                contentDescription = "Copy UID"
                            },
                    )

                    // Dynamic UID text inside dark pill (y = 0.212..0.258)
                    Box(
                        modifier = Modifier
                            .offset(x = cardW * 0.250f, y = cardH * 0.211f)
                            .width(cardW * 0.530f)
                            .height(cardH * 0.048f)
                            .testTag("contact_us_uid_value"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = displayUid,
                            color = Color.White,
                            fontFamily = OutfitFontFamily,
                            fontSize = (cardW.value * 0.048f).coerceIn(14f, 19f).sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.8.sp,
                            maxLines = 1,
                        )
                    }

                    // UID row copy button hitbox
                    Box(
                        modifier = Modifier
                            .offset(x = cardW * 0.80f, y = cardH * 0.195f)
                            .width(cardW * 0.12f)
                            .height(cardH * 0.075f)
                            .clickable(onClick = ::copyUid)
                            .semantics {
                                role = Role.Button
                                contentDescription = "Copy player UID"
                            }
                            .testTag("contact_us_copy_uid"),
                    )

                    // Row 1: Official website icon (uploaded SPIN 567 logo) + URL text
                    Image(
                        painter = painterResource(id = R.drawable.ic_spin567_logo),
                        contentDescription = "Spin 567 Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .offset(x = cardW * 0.108f, y = cardH * 0.289f)
                            .size(cardW * 0.112f)
                            .clip(RoundedCornerShape(10.dp)),
                    )
                    Box(
                        modifier = Modifier
                            .offset(x = cardW * 0.268f, y = cardH * 0.284f)
                            .width(cardW * 0.540f)
                            .height(cardH * 0.036f),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(
                            text = OFFICIAL_WEBSITE_URL,
                            color = Color.White,
                            fontFamily = OutfitFontFamily,
                            fontSize = (cardW.value * 0.037f).coerceIn(11.5f, 14.5f).sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            style = TextStyle(
                                shadow = Shadow(
                                    color = Color.Black.copy(alpha = 0.65f),
                                    offset = Offset(0f, 1f),
                                    blurRadius = 2f,
                                ),
                            ),
                        )
                    }
                    // Official website row hitbox
                    Box(
                        modifier = Modifier
                            .offset(x = cardW * 0.08f, y = cardH * 0.278f)
                            .width(cardW * 0.84f)
                            .height(cardH * 0.086f)
                            .clickable {
                                openExternalUrl(OFFICIAL_WEBSITE_URL, "Website: $OFFICIAL_WEBSITE_URL")
                            }
                            .testTag("contact_us_website_row"),
                    )

                    // Row 2: Online Customer Service 24/7 hitbox
                    Box(
                        modifier = Modifier
                            .offset(x = cardW * 0.08f, y = cardH * 0.376f)
                            .width(cardW * 0.84f)
                            .height(cardH * 0.090f)
                            .clickable { showChatModal = true }
                            .testTag("contact_us_online_service_row"),
                    )

                    // Row 3: Email subtitle completion ("Tap to" ... "in") + row hitbox
                    Box(
                        modifier = Modifier
                            .offset(x = cardW * 0.266f, y = cardH * 0.525f)
                            .width(cardW * 0.105f)
                            .height(cardH * 0.026f),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(
                            text = "Tap to",
                            color = Color.White.copy(alpha = 0.92f),
                            fontSize = (cardW.value * 0.027f).coerceIn(8.5f, 10.5f).sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .offset(x = cardW * 0.742f, y = cardH * 0.525f)
                            .width(cardW * 0.060f)
                            .height(cardH * 0.026f),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(
                            text = "in",
                            color = Color.White.copy(alpha = 0.92f),
                            fontSize = (cardW.value * 0.027f).coerceIn(8.5f, 10.5f).sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .offset(x = cardW * 0.08f, y = cardH * 0.478f)
                            .width(cardW * 0.84f)
                            .height(cardH * 0.092f)
                            .clickable(onClick = ::openSupportEmail)
                            .testTag("contact_us_email_row"),
                    )

                    // Social media icon hitboxes: YouTube, Telegram, WhatsApp
                    Box(
                        modifier = Modifier
                            .offset(x = cardW * 0.270f, y = cardH * 0.718f)
                            .width(cardW * 0.130f)
                            .height(cardH * 0.100f)
                            .clickable {
                                openExternalUrl("https://www.youtube.com", "Follow Spin 567 on YouTube!")
                            }
                            .semantics {
                                role = Role.Button
                                contentDescription = "YouTube"
                            }
                            .testTag("contact_us_youtube"),
                    )
                    Box(
                        modifier = Modifier
                            .offset(x = cardW * 0.440f, y = cardH * 0.718f)
                            .width(cardW * 0.132f)
                            .height(cardH * 0.100f)
                            .clickable {
                                openExternalUrl("https://t.me", "Join Spin 567 Telegram channel!")
                            }
                            .semantics {
                                role = Role.Button
                                contentDescription = "Telegram"
                            }
                            .testTag("contact_us_telegram"),
                    )
                    Box(
                        modifier = Modifier
                            .offset(x = cardW * 0.614f, y = cardH * 0.718f)
                            .width(cardW * 0.132f)
                            .height(cardH * 0.100f)
                            .clickable {
                                openExternalUrl("https://whatsapp.com", "Connect with Spin 567 on WhatsApp!")
                            }
                            .semantics {
                                role = Role.Button
                                contentDescription = "WhatsApp"
                            }
                            .testTag("contact_us_whatsapp"),
                    )

                    // Bottom yellow button: Games Ideas & Bugs Report
                    Box(
                        modifier = Modifier
                            .offset(x = cardW * 0.155f, y = cardH * 0.826f)
                            .width(cardW * 0.690f)
                            .height(cardH * 0.068f)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { showBugReportModal = true }
                            .semantics {
                                role = Role.Button
                                contentDescription = "Games Ideas & Bugs Report"
                            }
                            .testTag("contact_us_bugs_report"),
                    )

                    // Painted TAP TO CLOSE footer hitbox
                    Box(
                        modifier = Modifier
                            .offset(x = cardW * 0.25f, y = cardH * 0.940f)
                            .width(cardW * 0.50f)
                            .height(cardH * 0.060f)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onDismiss,
                            )
                            .semantics {
                                role = Role.Button
                                contentDescription = "TAP TO CLOSE"
                            }
                            .testTag("contact_us_tap_to_close"),
                    )
                }
            }
        }
    }

    if (showChatModal) {
        ContactSupportChatPopup(
            title = "Online Customer Service",
            chats = chats,
            onSend = { msg -> onSendMessage(msg) },
            onDismiss = {
                onCloseSound()
                showChatModal = false
            },
        )
    }

    if (showBugReportModal) {
        var reportText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = {
                onCloseSound()
                showBugReportModal = false
            },
            containerColor = Color(0xFF043B2E),
            titleContentColor = Color(0xFFFFD54F),
            textContentColor = Color.White,
            title = { Text("Games Ideas & Bugs Report", fontWeight = FontWeight.Black) },
            text = {
                OutlinedTextField(
                    value = reportText,
                    onValueChange = { reportText = it.take(400) },
                    placeholder = { Text("Describe your idea or bug...", color = Color.White.copy(alpha = 0.55f)) },
                    minLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF39E8A5),
                        unfocusedBorderColor = Color(0xFF217A5A),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            dismissButton = {
                TextButton(onClick = {
                    onCloseSound()
                    showBugReportModal = false
                }) {
                    Text("Close", color = Color.White.copy(alpha = 0.8f), fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = reportText.trim()
                        if (trimmed.isNotBlank()) {
                            onSendMessage("[Idea/Bug] $trimmed")
                            onShowMessage("Report sent! Thank you for your feedback.")
                            showBugReportModal = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD54F), contentColor = Color(0xFF281900)),
                ) {
                    Text("Submit", fontWeight = FontWeight.Black)
                }
            },
        )
    }
}

@Composable
private fun ContactSupportChatPopup(
    title: String,
    chats: List<FsSupportChat>,
    onSend: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var draft by remember { mutableStateOf("") }
    val ordered = remember(chats) { chats.sortedBy { it.createdAt?.toDate()?.time ?: 0L } }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF032D22),
        titleContentColor = Color(0xFFFFD54F),
        title = { Text(title, fontFamily = OutfitFontFamily, fontWeight = FontWeight.Black, fontSize = 18.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp, max = 240.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (ordered.isEmpty()) {
                        item {
                            Text(
                                text = "Send a message to connect with 24/7 support.",
                                color = Color.White.copy(alpha = 0.72f),
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                            )
                        }
                    } else {
                        items(ordered, key = { it.id.ifBlank { it.message.hashCode().toString() } }) { chat ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFF159B69),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(chat.message, color = Color.White, fontSize = 12.sp, modifier = Modifier.padding(8.dp))
                            }
                            if (chat.reply.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFF044432),
                                    border = BorderStroke(1.dp, Color(0xFFFFD54F)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text("Support: ${chat.reply}", color = Color(0xFFFFD54F), fontSize = 12.sp, modifier = Modifier.padding(8.dp))
                                }
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it.take(300) },
                        placeholder = { Text("Type message...", color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF39E8A5),
                            unfocusedBorderColor = Color(0xFF217A5A),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                        ),
                        modifier = Modifier.weight(1f),
                    )
                    Button(
                        onClick = {
                            val text = draft.trim()
                            if (text.isNotBlank()) {
                                onSend(text)
                                draft = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD54F), contentColor = Color(0xFF281900)),
                    ) {
                        Text("Send", fontWeight = FontWeight.Black, fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = Color(0xFF39E8A5), fontWeight = FontWeight.Black)
            }
        },
    )
}
