package com.example.admin.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.firebase.GameImageCodec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Full-screen white Add Slider screen in Admin Spin 567.
 * Lets Admin pick a banner image (zero-permission Photo Picker or https URL),
 * optionally select a game preset / enter Title & Scrolling Text, and publish directly
 * to Cloud Firestore [sliders] so it auto-slides live inside the User app lobby.
 */
@Composable
fun AdminAddSliderScreen(
    isAdminSignedIn: Boolean,
    onSignInClick: () -> Unit,
    onSaveSlider: (title: String, message: String, imageUrl: String) -> Unit,
    onShowError: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var imageUrlInput by remember { mutableStateOf("") }
    var pickedDataUri by remember { mutableStateOf("") }
    var selectedGame by remember { mutableStateOf("Select Game (optional)") }
    var gameMenuExpanded by remember { mutableStateOf(false) }
    var isProcessingImage by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val activeImage = pickedDataUri.ifBlank { imageUrlInput.trim() }
    val previewModel = remember(activeImage) {
        if (activeImage.isBlank()) null
        else if (activeImage.startsWith("data:image/", ignoreCase = true)) {
            GameImageCodec.decodeDataUri(activeImage)
        } else {
            activeImage
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            isProcessingImage = true
            validationError = null
            scope.launch {
                val res = withContext(Dispatchers.IO) {
                    GameImageCodec.encodePickedImageToDataUri(
                        context = context,
                        uri = uri,
                        maxDimensionPx = 640,
                    )
                }
                isProcessingImage = false
                if (res.isSuccess) {
                    pickedDataUri = res.getOrThrow()
                    imageUrlInput = ""
                } else {
                    onShowError(res.exceptionOrNull()?.localizedMessage ?: "Failed to load selected slider image")
                }
            }
        }
    }

    val sliderGames = remember {
        listOf(
            "All 6 Games" to ("Spin 567 Live Games" to "Spin Game • Lottery Game • Teen Patti Game • 777 Game • Lotus Game • Aviator Game"),
            "Spin Game" to ("Spin Game" to "Spin Game is live! Try 1× to 9× multiplier wheel on Spin 567."),
            "Lottery Game" to ("Lottery Game" to "Lottery Game draw is live now on Spin 567!"),
            "Teen Patti Game" to ("Teen Patti Game" to "Teen Patti Game royal 3-card table is live now!"),
            "777 Game" to ("777 Game" to "777 Game triple-seven slots are live on Spin 567!"),
            "Lotus Game" to ("Lotus Game" to "Lotus Game is live now — play on Spin 567!"),
            "Aviator Game" to ("Aviator Game" to "Aviator Game is live! Catch soaring multipliers on Spin 567."),
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (!isAdminSignedIn) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = AdminColors.AmberSoft,
                border = BorderStroke(1.dp, AdminColors.AmberBorder),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AdminPanelSettings,
                            contentDescription = "Admin sign-in required",
                            tint = AdminColors.Amber,
                            modifier = Modifier.size(22.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Admin Sign-In Required",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = AdminColors.Amber,
                            )
                            Text(
                                text = "Sign in with an authorized /admins/{uid} Google account to publish slider banners live.",
                                style = MaterialTheme.typography.labelSmall,
                                color = AdminColors.TextSecondary,
                            )
                        }
                    }
                    Button(
                        onClick = onSignInClick,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AdminColors.Amber,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("add_slider_google_signin_button"),
                    ) {
                        Text("Sign in with Google", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 1. Slider Banner Image Picker Card (wide 16:7.2 matching User App auto-slider)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = AdminColors.Surface,
            border = BorderStroke(1.dp, AdminColors.Border),
            shadowElevation = 2.dp,
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Slider Banner Image",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = AdminColors.TextPrimary,
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 7.2f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(AdminColors.SurfaceAlt)
                        .clickable {
                            if (!isProcessingImage) {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                )
                            }
                        }
                        .testTag("add_slider_image_preview"),
                    contentAlignment = Alignment.Center,
                ) {
                    if (previewModel != null) {
                        AsyncImage(
                            model = previewModel,
                            contentDescription = "Selected slider banner image",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(16.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(AdminColors.BlueSoft),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AddPhotoAlternate,
                                    contentDescription = "Pick slider image",
                                    tint = AdminColors.Blue,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                            Text(
                                text = "Tap to pick slider banner image",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = AdminColors.TextPrimary,
                            )
                            Text(
                                text = "Automatically slides inside User app lobby",
                                style = MaterialTheme.typography.labelSmall,
                                color = AdminColors.TextMuted,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        },
                        enabled = !isProcessingImage,
                        border = BorderStroke(1.dp, AdminColors.BlueBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("add_slider_pick_image_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoLibrary,
                            contentDescription = null,
                            tint = AdminColors.Blue,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = if (isProcessingImage) "Compressing..." else "Pick Image",
                            color = AdminColors.Blue,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    if (activeImage.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                pickedDataUri = ""
                                imageUrlInput = ""
                            },
                            border = BorderStroke(1.dp, AdminColors.DangerBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("add_slider_clear_image_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "Clear image",
                                tint = AdminColors.Danger,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Clear", color = AdminColors.Danger, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                OutlinedTextField(
                    value = imageUrlInput,
                    onValueChange = {
                        imageUrlInput = it
                        if (it.isNotBlank()) {
                            pickedDataUri = ""
                            validationError = null
                        }
                    },
                    label = { Text("Or Paste Image URL (https://...)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = adminTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_slider_image_url_input"),
                )
            }
        }

        // 2. Slider Banner Details Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = AdminColors.Surface,
            border = BorderStroke(1.dp, AdminColors.Border),
            shadowElevation = 2.dp,
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Slider Details",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = AdminColors.TextPrimary,
                )

                Box(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { gameMenuExpanded = true }
                            .testTag("slider_game_dropdown"),
                        shape = RoundedCornerShape(12.dp),
                        color = AdminColors.SurfaceAlt,
                        border = BorderStroke(1.dp, AdminColors.EmeraldBorder),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = selectedGame,
                                color = if (selectedGame.startsWith("Select")) AdminColors.TextMuted else AdminColors.Emerald,
                                fontWeight = if (selectedGame.startsWith("Select")) FontWeight.Normal else FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Choose game preset",
                                tint = AdminColors.Emerald,
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = gameMenuExpanded,
                        onDismissRequest = { gameMenuExpanded = false },
                        modifier = Modifier.background(AdminColors.Surface),
                    ) {
                        sliderGames.forEach { (label, preset) ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = label,
                                        color = AdminColors.TextPrimary,
                                        fontWeight = if (label == "All 6 Games") FontWeight.Bold else FontWeight.Medium,
                                    )
                                },
                                onClick = {
                                    selectedGame = label
                                    title = preset.first
                                    message = preset.second
                                    validationError = null
                                    gameMenuExpanded = false
                                },
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        validationError = null
                    },
                    label = { Text("Banner Title (optional with image)") },
                    placeholder = { Text("e.g. Aviator Mega Bonus") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = adminTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("slider_title_input"),
                )

                OutlinedTextField(
                    value = message,
                    onValueChange = {
                        message = it
                        validationError = null
                    },
                    label = { Text("Scrolling Update Text (optional with image)") },
                    placeholder = { Text("Text shown in the lobby marquee ticker") },
                    minLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    colors = adminTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("slider_message_input"),
                )

                if (validationError != null) {
                    Text(
                        text = validationError.orEmpty(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = AdminColors.Danger,
                    )
                }
            }
        }

        // 3. Save Slider Button
        Button(
            onClick = {
                val hasImage = activeImage.isNotBlank()
                val hasText = title.isNotBlank() || message.isNotBlank()
                if (!hasImage && !hasText) {
                    val msg = "Please pick a slider image or enter a title/update text."
                    validationError = msg
                    onShowError(msg)
                    return@Button
                }
                val finalTitle = title.trim().ifBlank {
                    if (selectedGame.startsWith("Select")) "Spin 567 Banner" else selectedGame
                }
                val finalMessage = message.trim().ifBlank {
                    "$finalTitle • Live on Spin 567"
                }
                onSaveSlider(finalTitle, finalMessage, activeImage)
            },
            enabled = !isProcessingImage,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AdminColors.Emerald,
                contentColor = Color.White,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("slider_save_button"),
        ) {
            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = "Save Slider Banner",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}
