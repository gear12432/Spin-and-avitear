package com.example.admin.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.firebase.GameImageCodec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Crisp white Add Game screen in the Admin panel.
 * Lets Admin pick a game image (zero-permission Photo Picker or URL), enter a Game Name,
 * and tap Save to publish directly into Cloud Firestore [games] — loaded live in the User app.
 */
@Composable
fun AdminAddGameScreen(
    isAdminSignedIn: Boolean,
    onSignInClick: () -> Unit,
    onSaveGame: (
        title: String,
        imageUrl: String,
        category: String,
        maxMultiplier: String,
        minBet: Long,
        maxBet: Long,
        visible: Boolean,
    ) -> Unit,
    onShowError: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var gameName by remember { mutableStateOf("") }
    var imageUrlInput by remember { mutableStateOf("") }
    var pickedDataUri by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Slots") }
    var maxMultiplier by remember { mutableStateOf("100x") }
    var minBetText by remember { mutableStateOf("10") }
    var maxBetText by remember { mutableStateOf("5000") }
    var showInLobby by remember { mutableStateOf(true) }
    var isProcessingImage by remember { mutableStateOf(false) }
    var nameError by remember { mutableStateOf(false) }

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
            scope.launch {
                val res = withContext(Dispatchers.IO) {
                    GameImageCodec.encodePickedImageToDataUri(context, uri)
                }
                isProcessingImage = false
                if (res.isSuccess) {
                    pickedDataUri = res.getOrThrow()
                    imageUrlInput = ""
                } else {
                    onShowError(res.exceptionOrNull()?.localizedMessage ?: "Failed to load selected image")
                }
            }
        }
    }

    val categories = remember { listOf("Slots", "Cards", "Crash", "Wheel", "Lotto", "Fish") }

    Column(
        modifier = modifier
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
                                text = "Firebase requires an authorized /admins/{uid} Google account to save games live to the User app.",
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
                            .testTag("add_game_google_signin_button"),
                    ) {
                        Text("Sign in with Google", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 1. Game Image Picker Card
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
                    text = "Game Image",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = AdminColors.TextPrimary,
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(AdminColors.SurfaceAlt)
                        .clickable {
                            if (!isProcessingImage) {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                )
                            }
                        }
                        .testTag("add_game_image_preview"),
                    contentAlignment = Alignment.Center,
                ) {
                    if (previewModel != null) {
                        AsyncImage(
                            model = previewModel,
                            contentDescription = "Selected game image",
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
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(AdminColors.BlueSoft),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AddPhotoAlternate,
                                    contentDescription = "Pick game image",
                                    tint = AdminColors.Blue,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                            Text(
                                text = "Tap to pick game image",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = AdminColors.TextPrimary,
                            )
                            Text(
                                text = "Loads live inside User app game box",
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
                            .testTag("add_game_pick_image_button"),
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = AdminColors.Blue, modifier = Modifier.size(18.dp))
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
                                .testTag("add_game_clear_image_button"),
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Clear image", tint = AdminColors.Danger, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Clear", color = AdminColors.Danger, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                OutlinedTextField(
                    value = imageUrlInput,
                    onValueChange = {
                        imageUrlInput = it
                        if (it.isNotBlank()) pickedDataUri = ""
                    },
                    label = { Text("Or Paste Image URL (https://...)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = adminTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_game_image_url_input"),
                )
            }
        }

        // 2. Game Name & Details Card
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
                    text = "Game Details",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = AdminColors.TextPrimary,
                )

                OutlinedTextField(
                    value = gameName,
                    onValueChange = {
                        gameName = it
                        if (it.isNotBlank()) nameError = false
                    },
                    label = { Text("Game Name *") },
                    placeholder = { Text("e.g. Dragon Tiger") },
                    isError = nameError,
                    supportingText = if (nameError) {
                        { Text("Game name is required", color = AdminColors.Danger) }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = adminTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_game_name_input"),
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Category",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = AdminColors.TextSecondary,
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        categories.forEach { cat ->
                            val selected = selectedCategory == cat
                            FilterChip(
                                selected = selected,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat, fontWeight = FontWeight.SemiBold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = AdminColors.SurfaceAlt,
                                    selectedContainerColor = AdminColors.EmeraldSoft,
                                    selectedLabelColor = AdminColors.Emerald,
                                    labelColor = AdminColors.TextSecondary,
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = AdminColors.Border,
                                    selectedBorderColor = AdminColors.EmeraldBorder,
                                ),
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = minBetText,
                        onValueChange = { minBetText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Min Bet (₹)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        colors = adminTextFieldColors(),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = maxBetText,
                        onValueChange = { maxBetText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Max Bet (₹)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        colors = adminTextFieldColors(),
                        modifier = Modifier.weight(1f),
                    )
                }

                OutlinedTextField(
                    value = maxMultiplier,
                    onValueChange = { maxMultiplier = it },
                    label = { Text("Max Multiplier (e.g. 100x)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = adminTextFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Show in User App",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = AdminColors.TextPrimary,
                        )
                        Text(
                            text = if (showInLobby) "Immediately visible in User lobby" else "Saved hidden until turned on",
                            style = MaterialTheme.typography.labelSmall,
                            color = AdminColors.TextSecondary,
                        )
                    }
                    Switch(
                        checked = showInLobby,
                        onCheckedChange = { showInLobby = it },
                        colors = adminSwitchColors(),
                    )
                }
            }
        }

        // 3. Save Game Button
        Button(
            onClick = {
                if (gameName.isBlank()) {
                    nameError = true
                    onShowError("Please enter a game name before saving.")
                } else {
                    onSaveGame(
                        gameName.trim(),
                        activeImage,
                        selectedCategory,
                        maxMultiplier.trim().ifBlank { "100x" },
                        minBetText.toLongOrNull() ?: 10L,
                        maxBetText.toLongOrNull() ?: 5000L,
                        showInLobby,
                    )
                }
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
                .testTag("add_game_save_button"),
        ) {
            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = "Save Game",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}
