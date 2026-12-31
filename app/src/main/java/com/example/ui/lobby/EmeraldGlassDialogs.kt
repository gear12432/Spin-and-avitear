package com.example.ui.lobby

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Drafts
import androidx.compose.material.icons.rounded.MarkEmailUnread
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig

private val GlassBorderTop = Color(0xFF28F2A9)
private val GlassBorderBottom = Color(0xFF0A8F64)
private val GlassBgTop = Color(0xF0054736)
private val GlassBgMid = Color(0xF2032E24)
private val GlassBgBottom = Color(0xF5043B2E)
private val GlassInnerDark = Color(0x99021C16)
private val GlassTitleGoldTop = Color(0xFFFFF494)
private val GlassTitleGoldMid = Color(0xFFFFC107)
private val GlassTitleGoldDeep = Color(0xFFCC7A00)
private val GlassMintText = Color(0xFF39E8A5)
private val GlassGoldActive = Color(0xFFFFCA28)

/**
 * Shared emerald-glass modal frame with subtle sparkling halftone dots, glowing rim,
 * floating 3D golden title straddling the top border, and underlined "TAP TO CLOSE" footer.
 */
@Composable
internal fun EmeraldGlassModalFrame(
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.68f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 390.dp)
                    .padding(horizontal = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}, // Consume clicks inside glass card
                        ),
                ) {
                    // Main rounded emerald glass card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp)
                            .shadow(
                                elevation = 22.dp,
                                shape = RoundedCornerShape(26.dp),
                                ambientColor = GlassBorderTop,
                                spotColor = GlassBorderTop,
                            )
                            .clip(RoundedCornerShape(26.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(GlassBgTop, GlassBgMid, GlassBgBottom),
                                ),
                            )
                            .border(
                                width = 2.6.dp,
                                brush = Brush.verticalGradient(
                                    listOf(GlassBorderTop, Color(0xFF14B881), GlassBorderBottom, GlassBorderTop.copy(alpha = 0.85f)),
                                ),
                                shape = RoundedCornerShape(26.dp),
                            ),
                    ) {
                        // Subtle sparkling emerald dot matrix matching reference screenshots
                        Canvas(modifier = Modifier.matchParentSize()) {
                            // Top inner sheen
                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color(0x385CFFC4), Color.Transparent),
                                    startY = 0f,
                                    endY = size.height * 0.16f,
                                ),
                                cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
                            )
                            // Center dotted ambient sparkle cluster
                            val cx = size.width * 0.5f
                            val cy = size.height * 0.48f
                            val step = 12.dp.toPx()
                            var y = step
                            var rowIdx = 0
                            while (y < size.height - step) {
                                var x = step + if (rowIdx % 2 == 1) step * 0.5f else 0f
                                while (x < size.width - step) {
                                    val dx = (x - cx) / (size.width * 0.48f)
                                    val dy = (y - cy) / (size.height * 0.44f)
                                    val distSq = dx * dx + dy * dy
                                    if (distSq < 1.0f) {
                                        val alpha = (1f - distSq) * 0.18f
                                        drawCircle(
                                            color = Color(0xFF56FFCA).copy(alpha = alpha),
                                            radius = (1.6f + (1f - distSq) * 1.4f).dp.toPx() * 0.55f,
                                            center = Offset(x, y),
                                        )
                                    }
                                    x += step
                                }
                                y += step
                                rowIdx++
                            }
                        }

                        // Content inside the emerald glass panel
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 24.dp, bottom = 18.dp, start = 16.dp, end = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            content = content,
                        )
                    }

                    // Floating 3D glossy gold title badge straddling the top edge
                    Gold3DBannerTitle(
                        text = title,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = 0.dp),
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Underlined "TAP TO CLOSE" footer matching both reference dialogs
                Text(
                    text = "TAP TO CLOSE",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.8.sp,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .testTag("glass_dialog_tap_to_close"),
                )
            }
        }
    }
}

@Composable
private fun Gold3DBannerTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        // Thick dark emerald outline shadow behind text
        Text(
            text = text,
            style = TextStyle(
                color = Color(0xFF044A30),
                fontSize = 31.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.6.sp,
                drawStyle = Stroke(width = 14f, cap = StrokeCap.Round),
            ),
        )
        // Secondary dark amber extrusion
        Text(
            text = text,
            style = TextStyle(
                color = Color(0xFF7A3E00),
                fontSize = 31.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.6.sp,
                shadow = Shadow(color = Color.Black.copy(alpha = 0.6f), offset = Offset(0f, 5f), blurRadius = 8f),
            ),
            modifier = Modifier.offset(y = 2.dp),
        )
        // Glossy gold foreground text
        Text(
            text = text,
            style = TextStyle(
                brush = Brush.verticalGradient(
                    listOf(GlassTitleGoldTop, GlassTitleGoldMid, GlassTitleGoldDeep),
                ),
                fontSize = 31.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.6.sp,
            ),
        )
    }
}

/**
 * Home Settings Glass Dialog matching Screenshot_20261228-170111_bdb8c839.jpg verbatim.
 */
@Composable
fun SettingsGlassDialog(
    selectedLanguage: String,
    musicEnabled: Boolean,
    soundEnabled: Boolean,
    onSelectLanguage: (String) -> Unit,
    onToggleMusic: () -> Unit,
    onToggleSound: () -> Unit,
    onSafeCenterClick: () -> Unit,
    onCleanInactiveClick: () -> Unit,
    onOpenInfo: (title: String, body: String) -> Unit,
    onDismiss: () -> Unit,
) {
    var languageMenuExpanded by remember { mutableStateOf(false) }
    val languages = remember { listOf("English", "हिन्दी", "বাংলা") }

    EmeraldGlassModalFrame(
        title = "SETTINGS",
        onDismiss = onDismiss,
        modifier = Modifier.testTag("settings_glass_dialog"),
    ) {
        // Language Selector
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Language",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(start = 4.dp),
            )
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xD9031C16))
                        .border(1.dp, Color(0xFF0E6E52), RoundedCornerShape(10.dp))
                        .clickable { languageMenuExpanded = true }
                        .padding(horizontal = 14.dp)
                        .testTag("settings_language_dropdown"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = selectedLanguage,
                        color = Color.White,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Icon(
                        imageVector = Icons.Rounded.ArrowDropDown,
                        contentDescription = "Choose Language",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp),
                    )
                }

                DropdownMenu(
                    expanded = languageMenuExpanded,
                    onDismissRequest = { languageMenuExpanded = false },
                    modifier = Modifier.background(Color(0xFF053326)),
                ) {
                    languages.forEach { lang ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = lang,
                                    color = if (lang == selectedLanguage) GlassGoldActive else Color.White,
                                    fontWeight = FontWeight.Bold,
                                )
                            },
                            onClick = {
                                onSelectLanguage(lang)
                                languageMenuExpanded = false
                            },
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Music & Sound toggle row (exact side-by-side layout!)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Music",
                    color = Color.White,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Black,
                )
                EmeraldGlassSwitch(
                    checked = musicEnabled,
                    onToggle = onToggleMusic,
                    contentDescription = "Toggle Music",
                    modifier = Modifier.testTag("settings_music_switch"),
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Sound",
                    color = Color.White,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Black,
                )
                EmeraldGlassSwitch(
                    checked = soundEnabled,
                    onToggle = onToggleSound,
                    contentDescription = "Toggle Sound",
                    modifier = Modifier.testTag("settings_sound_switch"),
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Action rows matching exact reference order & pill colors
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SettingsActionRow(
                label = "Safe Center",
                buttonColors = listOf(Color(0xFF43C6FF), Color(0xFF1B88E5), Color(0xFF0E5BB5)),
                borderColor = Color(0xFF8BE2FF),
                icon = Icons.Rounded.Security,
                onClick = onSafeCenterClick,
                tag = "settings_safe_center_button",
            )
            SettingsActionRow(
                label = "Inactive games",
                buttonColors = listOf(Color(0xFF43C6FF), Color(0xFF1B88E5), Color(0xFF0E5BB5)),
                borderColor = Color(0xFF8BE2FF),
                icon = Icons.Rounded.CleaningServices,
                onClick = onCleanInactiveClick,
                tag = "settings_inactive_games_button",
            )
            SettingsActionRow(
                label = "About Us",
                buttonColors = listOf(Color(0xFF44FF9F), Color(0xFF0BB86F), Color(0xFF047544)),
                borderColor = Color(0xFF91FFCA),
                buttonText = "Check",
                onClick = {
                    onOpenInfo(
                        "About Us",
                        "Spin 567 brings classic card, wheel, color, and crash games together with smooth animations and instant virtual play wallets.",
                    )
                },
                tag = "settings_about_us_button",
            )
            SettingsActionRow(
                label = "Responsible Gaming",
                buttonColors = listOf(Color(0xFF44FF9F), Color(0xFF0BB86F), Color(0xFF047544)),
                borderColor = Color(0xFF91FFCA),
                buttonText = "Check",
                onClick = {
                    onOpenInfo(
                        "Responsible Gaming",
                        "All modes in this app use virtual play currency for entertainment. Take regular breaks and enjoy playing responsibly.",
                    )
                },
                tag = "settings_responsible_gaming_button",
            )
            SettingsActionRow(
                label = "Fairplay",
                buttonColors = listOf(Color(0xFF44FF9F), Color(0xFF0BB86F), Color(0xFF047544)),
                borderColor = Color(0xFF91FFCA),
                buttonText = "Check",
                onClick = {
                    onOpenInfo(
                        "Fairplay",
                        "Card deals and game rounds use secure shuffling and transparent payout tables to ensure consistent, fair gameplay for everyone.",
                    )
                },
                tag = "settings_fairplay_button",
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Terms & Privacy links
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Term&Conditions",
                color = GlassMintText,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.ExtraBold,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable {
                        onOpenInfo(
                            "Terms & Conditions",
                            "By using Spin 567, you agree to abide by fair-play rules, account security guidelines, and entertainment-only virtual currency usage.",
                        )
                    }
                    .padding(horizontal = 6.dp, vertical = 8.dp),
            )
            Text(
                text = "Privacy Policy",
                color = GlassMintText,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.ExtraBold,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable {
                        onOpenInfo(
                            "Privacy Policy",
                            "Your profile and game preferences are stored securely using Firebase Authentication and Cloud Firestore with strict per-user access controls.",
                        )
                    }
                    .padding(horizontal = 6.dp, vertical = 8.dp),
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Version: ${BuildConfig.VERSION_NAME}(${BuildConfig.VERSION_CODE})",
            color = GlassMintText.copy(alpha = 0.9f),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun EmeraldGlassSwitch(
    checked: Boolean,
    onToggle: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 32.dp else 2.dp,
        animationSpec = tween(180),
        label = "glass_switch_thumb",
    )
    val trackColor by animateColorAsState(
        targetValue = if (checked) Color(0xFF06A873) else Color(0xFF334155),
        animationSpec = tween(180),
        label = "glass_switch_track",
    )

    Box(
        modifier = modifier
            .size(width = 66.dp, height = 34.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(
                Brush.verticalGradient(
                    if (checked) listOf(Color(0xFF3EF2A8), trackColor, Color(0xFF036A47))
                    else listOf(Color(0xFF475569), trackColor, Color(0xFF1E293B)),
                ),
            )
            .border(1.4.dp, if (checked) Color(0xFF91FFCA) else Color(0xFF94A3B8), RoundedCornerShape(999.dp))
            .clickable(onClick = onToggle),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (checked) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = contentDescription,
                tint = Color.White,
                modifier = Modifier
                    .padding(start = 8.dp)
                    .size(18.dp),
            )
        }
        // Glossy thumb pill
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(width = 30.dp, height = 26.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(
                    Brush.verticalGradient(
                        if (checked) listOf(Color(0xFF56FFBC), Color(0xFF10C885), Color(0xFF047548))
                        else listOf(Color(0xFFE2E8F0), Color(0xFF94A3B8)),
                    ),
                )
                .border(1.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(999.dp)),
        )
    }
}

@Composable
private fun SettingsActionRow(
    label: String,
    buttonColors: List<Color>,
    borderColor: Color,
    icon: ImageVector? = null,
    buttonText: String? = null,
    onClick: () -> Unit,
    tag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 14.5.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.weight(1f),
        )
        Box(
            modifier = Modifier
                .size(width = 92.dp, height = 36.dp)
                .shadow(4.dp, RoundedCornerShape(999.dp))
                .clip(RoundedCornerShape(999.dp))
                .background(Brush.verticalGradient(buttonColors))
                .border(1.5.dp, borderColor, RoundedCornerShape(999.dp))
                .clickable(onClick = onClick)
                .testTag(tag),
            contentAlignment = Alignment.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(19.dp),
                )
            } else if (buttonText != null) {
                Text(
                    text = buttonText,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                )
            }
        }
    }
}

/**
 * Home Mail / Gift Glass Dialog matching Screenshot_20261228-170507_f39401cd.jpg
 * and Screenshot_20261228-170458_299de98b.jpg verbatim.
 */
@Composable
fun MailGiftGlassDialog(
    lobbyState: LobbyUiState,
    initialTab: Int = 1, // 0 = Notification, 1 = Gift, 2 = Activity
    onClaimGift: (LobbyGiftItem) -> Unit,
    onClaimAll: () -> Unit,
    onDeleteAllInTab: (tab: Int) -> Unit,
    onMarkNotificationRead: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    val tabs = remember { listOf("Notification", "Gift", "Activity") }

    val claimableCount = when (selectedTab) {
        0 -> lobbyState.notifications.count { it.isUnread }
        1 -> lobbyState.giftItems.count { !it.isClaimed }
        else -> 0
    }
    val hasItemsInTab = when (selectedTab) {
        0 -> lobbyState.notifications.isNotEmpty()
        1 -> lobbyState.giftItems.isNotEmpty()
        else -> lobbyState.events.isNotEmpty()
    }

    EmeraldGlassModalFrame(
        title = "MAIL",
        onDismiss = onDismiss,
        modifier = Modifier.testTag("mail_gift_glass_dialog"),
    ) {
        // 3 Tabs header: Notification | Gift | Activity
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            tabs.forEachIndexed { idx, label ->
                val active = selectedTab == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                        .background(if (active) GlassInnerDark else Color.Transparent)
                        .clickable { selectedTab = idx }
                        .testTag("mail_tab_${label.lowercase()}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        color = if (active) GlassGoldActive else Color.White,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // Dark recessed emerald glass body box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = if (selectedTab == 0) 0.dp else 12.dp,
                        topEnd = if (selectedTab == 2) 0.dp else 12.dp,
                        bottomStart = 14.dp,
                        bottomEnd = 14.dp,
                    ),
                )
                .background(GlassInnerDark)
                .padding(10.dp),
        ) {
            when (selectedTab) {
                0 -> {
                    if (lobbyState.notifications.isEmpty()) {
                        EmptyMailPlaceholder()
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            lobbyState.notifications.forEach { item ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onMarkNotificationRead(item.id) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (item.isUnread) Color(0xFF0A4D3B) else Color(0xFF062C22),
                                    border = BorderStroke(
                                        1.dp,
                                        if (item.isUnread) GlassGoldActive.copy(alpha = 0.8f) else Color(0xFF0F6B51),
                                    ),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (item.isUnread) Icons.Rounded.MarkEmailUnread else Icons.Rounded.Drafts,
                                            contentDescription = null,
                                            tint = if (item.isUnread) GlassGoldActive else GlassMintText,
                                            modifier = Modifier.size(26.dp),
                                        )
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = item.title,
                                                color = Color.White,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Black,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = item.message,
                                                color = Color.White.copy(alpha = 0.82f),
                                                fontSize = 11.sp,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = item.timeAgo,
                                                color = GlassMintText,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.align(Alignment.End),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    if (lobbyState.giftItems.isEmpty()) {
                        EmptyMailPlaceholder()
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            lobbyState.giftItems.forEach { gift ->
                                GiftVoucherMailCard(
                                    gift = gift,
                                    onClick = { onClaimGift(gift) },
                                )
                            }
                        }
                    }
                }

                else -> {
                    if (lobbyState.events.isEmpty()) {
                        EmptyMailPlaceholder()
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            lobbyState.events.forEach { event ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xFF0A4D3B),
                                    border = BorderStroke(1.dp, Color(0xFF189E76)),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(event.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Black)
                                            Text(
                                                event.subtitle,
                                                color = Color.White.copy(alpha = 0.78f),
                                                fontSize = 11.sp,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        Text(
                                            text = event.rewardLabel,
                                            color = GlassGoldActive,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Black,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(Color(0xFF032A1F))
                                                .padding(horizontal = 8.dp, vertical = 4.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Bottom dual glossy action pills: Claim All | Delete all
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            GlossyMailActionPill(
                text = "Claim All",
                enabled = claimableCount > 0,
                enabledColors = listOf(Color(0xFF56FF99), Color(0xFF0BA35B), Color(0xFF045A32)),
                enabledBorder = GlassTitleGoldTop,
                disabledColors = listOf(Color(0xFFD1D5DB), Color(0xFF8C929C), Color(0xFF4B5563)),
                onClick = onClaimAll,
                modifier = Modifier
                    .weight(1f)
                    .testTag("mail_claim_all_button"),
            )
            GlossyMailActionPill(
                text = "Delete all",
                enabled = hasItemsInTab,
                enabledColors = listOf(Color(0xFFFF4D9E), Color(0xFFD81B60), Color(0xFF880E4F)),
                enabledBorder = GlassTitleGoldTop,
                disabledColors = listOf(Color(0xFF6B7280), Color(0xFF374151), Color(0xFF1F2937)),
                onClick = { onDeleteAllInTab(selectedTab) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("mail_delete_all_button"),
            )
        }
    }
}

@Composable
private fun EmptyMailPlaceholder() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.MarkEmailUnread,
                contentDescription = "No mail",
                tint = Color(0xFF0B6E56),
                modifier = Modifier.size(72.dp),
            )
            Text(
                text = "No mail",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}

@Composable
private fun GiftVoucherMailCard(
    gift: LobbyGiftItem,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF0B6B50), Color(0xFF0A4E3C), Color(0xFF094235)),
                ),
            )
            .border(1.4.dp, Color(0xFF28E09E), RoundedCornerShape(12.dp))
            .clickable(enabled = !gift.isClaimed, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .testTag("mail_gift_item_${gift.id}"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // 3D green & gold wrapped gift icon drawn with Canvas
            GreenGoldGiftBoxGraphic(modifier = Modifier.size(48.dp))

            // Subtle slanted golden divider line
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(52.dp)
                    .background(Color(0xFFFFD54F).copy(alpha = 0.7f)),
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = gift.title,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    // Mini yellow voucher ticket thumbnail (+10% / x1)
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xB3031A14))
                            .padding(horizontal = 7.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    Brush.verticalGradient(listOf(Color(0xFFFFF176), Color(0xFFFFB300))),
                                )
                                .border(0.8.dp, Color(0xFFB45309), RoundedCornerShape(4.dp))
                                .padding(horizontal = 5.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = gift.badgeTop,
                                color = Color(0xFF991B1B),
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Black,
                            )
                        }
                        Text(
                            text = if (gift.isClaimed) "Done" else gift.badgeQty,
                            color = Color.White,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }

                    Text(
                        text = if (gift.isClaimed) "Claimed" else gift.timestamp,
                        color = if (gift.isClaimed) GlassMintText else Color.White.copy(alpha = 0.85f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun GreenGoldGiftBoxGraphic(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Box body
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF4ADE80), Color(0xFF15803D))),
            topLeft = Offset(w * 0.14f, h * 0.40f),
            size = Size(w * 0.72f, h * 0.50f),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
        )
        // Box lid
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF86EFAC), Color(0xFF16A34A))),
            topLeft = Offset(w * 0.09f, h * 0.25f),
            size = Size(w * 0.82f, h * 0.19f),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
        )
        // Vertical gold ribbon
        drawRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFC107), Color(0xFFB45309))),
            topLeft = Offset(w * 0.42f, h * 0.25f),
            size = Size(w * 0.16f, h * 0.65f),
        )
        // Gold bow loops
        val bowLeft = Path().apply {
            moveTo(w * 0.50f, h * 0.27f)
            quadraticBezierTo(w * 0.18f, h * 0.04f, w * 0.26f, h * 0.26f)
            close()
        }
        val bowRight = Path().apply {
            moveTo(w * 0.50f, h * 0.27f)
            quadraticBezierTo(w * 0.82f, h * 0.04f, w * 0.74f, h * 0.26f)
            close()
        }
        drawPath(bowLeft, Color(0xFFFFD54F))
        drawPath(bowRight, Color(0xFFFFC107))
        drawCircle(Color(0xFFFFF59D), radius = w * 0.07f, center = Offset(w * 0.50f, h * 0.26f))
    }
}

@Composable
private fun GlossyMailActionPill(
    text: String,
    enabled: Boolean,
    enabledColors: List<Color>,
    enabledBorder: Color,
    disabledColors: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .shadow(if (enabled) 8.dp else 2.dp, RoundedCornerShape(999.dp))
            .clip(RoundedCornerShape(999.dp))
            .background(Brush.verticalGradient(if (enabled) enabledColors else disabledColors))
            .border(
                width = 1.8.dp,
                color = if (enabled) enabledBorder else Color.White.copy(alpha = 0.6f),
                shape = RoundedCornerShape(999.dp),
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Black,
            maxLines = 1,
            textAlign = TextAlign.Center,
        )
    }
}
