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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.admin.data.AdminGameEntity
import com.example.firebase.GameImageCodec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun AdminGamesListScreen(
    games: List<AdminGameEntity>,
    gameImageUrls: Map<String, String>,
    isCloudLive: Boolean,
    isAdminSignedIn: Boolean,
    onAddGameClick: () -> Unit,
    onSignInClick: () -> Unit,
    onInitCoreGames: () -> Unit,
    onToggleVisibility: (AdminGameEntity) -> Unit,
    onUpdateGameDetails: (game: AdminGameEntity, newTitle: String, newImageUrl: String) -> Unit,
    onDeleteGameImage: (gameId: String, gameTitle: String) -> Unit,
    onDeleteGame: (gameId: String, gameTitle: String) -> Unit,
    onOpenGame: (AdminGameEntity) -> Unit,
    onShowError: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by remember { mutableStateOf("") }
    var editingGame by remember { mutableStateOf<AdminGameEntity?>(null) }

    val filtered = remember(games, query) {
        if (query.isBlank()) games
        else games.filter {
            it.title.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true)
        }
    }
    val visibleCount = games.count { it.isVisible }

    Column(
        modifier = modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // White summary header card with Add Game button
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = AdminColors.Surface,
            border = BorderStroke(1.dp, AdminColors.EmeraldBorder),
            shadowElevation = 1.dp,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(AdminColors.EmeraldSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Visibility,
                                contentDescription = "Visible games",
                                tint = AdminColors.Emerald,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column {
                            Text(
                                text = "Games & Live Images",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = AdminColors.TextPrimary,
                            )
                            Text(
                                text = "Tap any game to update name, image, or delete",
                                style = MaterialTheme.typography.labelSmall,
                                color = AdminColors.TextSecondary,
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = AdminColors.EmeraldSoft,
                        border = BorderStroke(1.dp, AdminColors.EmeraldBorder),
                    ) {
                        Text(
                            text = "$visibleCount / ${games.size}",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = AdminColors.Emerald,
                        )
                    }
                }

                // Prominent Add Game button
                Button(
                    onClick = onAddGameClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AdminColors.Emerald,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("games_add_new_button"),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add Game", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Add Game", fontWeight = FontWeight.Black)
                }
            }
        }

        // Search input
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search game name or category", color = AdminColors.TextMuted) },
            leadingIcon = {
                Icon(Icons.Rounded.Search, contentDescription = "Search games", tint = AdminColors.Blue)
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = adminTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("games_search_input"),
        )

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = AdminColors.Surface,
                    border = BorderStroke(1.dp, AdminColors.Border),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(AdminColors.BlueSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SportsEsports,
                                contentDescription = null,
                                tint = AdminColors.Blue,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                        Text(
                            text = if (isCloudLive) "No Games in Firestore Yet" else "Waiting for Cloud Firestore",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = AdminColors.TextPrimary,
                        )
                        Text(
                            text = if (isCloudLive) {
                                "Tap 'Add Game' above or load all 9 User app games into Cloud Firestore to edit their images & names live."
                            } else {
                                "No demo games are shown. Sign in as an /admins/{uid} user on spin-e81bc to manage real-time games and images."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = AdminColors.TextSecondary,
                            textAlign = TextAlign.Center,
                        )
                        if (isAdminSignedIn) {
                            OutlinedButton(
                                onClick = onInitCoreGames,
                                border = BorderStroke(1.dp, AdminColors.BlueBorder),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("init_core_games_button"),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = AdminColors.Blue, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("Load All 9 User Games to Firestore", color = AdminColors.Blue, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = onSignInClick,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AdminColors.Amber,
                                    contentColor = Color.White,
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("games_google_signin_button"),
                            ) {
                                Text("Sign in with Google", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(filtered, key = { it.id }) { game ->
                    AdminGameRowCard(
                        game = game,
                        imageUrl = gameImageUrls[game.id].orEmpty(),
                        onToggle = { onToggleVisibility(game) },
                        onClick = { editingGame = game },
                    )
                }
                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }

    editingGame?.let { game ->
        val currentImageUrl = gameImageUrls[game.id].orEmpty()
        EditGameImageDialog(
            game = game,
            currentImageUrl = currentImageUrl,
            onDismiss = { editingGame = null },
            onSaveDetails = { newTitle, newUrl ->
                onUpdateGameDetails(game, newTitle, newUrl)
                editingGame = null
            },
            onDeleteImage = {
                onDeleteGameImage(game.id, game.title)
                editingGame = null
            },
            onDeleteGame = {
                onDeleteGame(game.id, game.title)
                editingGame = null
            },
            onOpenRules = {
                editingGame = null
                onOpenGame(game)
            },
            onError = onShowError,
        )
    }
}

@Composable
private fun AdminGameRowCard(
    game: AdminGameEntity,
    imageUrl: String,
    onToggle: () -> Unit,
    onClick: () -> Unit,
) {
    val accent = if (game.isVisible) AdminColors.Emerald else AdminColors.Danger
    val border = if (game.isVisible) AdminColors.EmeraldBorder else AdminColors.DangerBorder
    val fallbackRes = remember(game.id) { GameImageCodec.defaultDrawableForGame(game.id) }
    val fallbackPainter = painterResource(fallbackRes)
    val imageModel = remember(imageUrl, fallbackRes) {
        GameImageCodec.resolveModel(imageUrl, fallbackRes)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("game_card_${game.id}")
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = AdminColors.Surface,
        border = BorderStroke(1.2.dp, border),
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Live game image thumbnail with edit badge
            Box(modifier = Modifier.size(56.dp)) {
                AsyncImage(
                    model = imageModel,
                    contentDescription = "${game.title} image",
                    placeholder = fallbackPainter,
                    error = fallbackPainter,
                    fallback = fallbackPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(12.dp))
                        .background(AdminColors.SurfaceAlt),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(AdminColors.Surface),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit image",
                        tint = AdminColors.Blue,
                        modifier = Modifier.size(12.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = game.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = AdminColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GameTagChip(text = game.category, accent = AdminColors.Blue, softBg = AdminColors.BlueSoft)
                    GameTagChip(text = "Max ${game.maxMultiplier}", accent = AdminColors.Amber, softBg = AdminColors.AmberSoft)
                    GameTagChip(
                        text = if (game.isVisible) "SHOW" else "HIDE",
                        accent = accent,
                        softBg = if (game.isVisible) AdminColors.EmeraldSoft else AdminColors.DangerSoft,
                    )
                }
                Text(
                    text = if (imageUrl.isNotBlank()) "Custom image active • Tap to edit" else "Default image • Tap to update",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (imageUrl.isNotBlank()) AdminColors.Blue else AdminColors.TextMuted,
                    maxLines = 1,
                )
            }

            Switch(
                checked = game.isVisible,
                onCheckedChange = { onToggle() },
                colors = adminSwitchColors(),
                modifier = Modifier.testTag("game_switch_${game.id}"),
            )
        }
    }
}

@Composable
private fun EditGameImageDialog(
    game: AdminGameEntity,
    currentImageUrl: String,
    onDismiss: () -> Unit,
    onSaveDetails: (newTitle: String, newImageUrl: String) -> Unit,
    onDeleteImage: () -> Unit,
    onDeleteGame: () -> Unit,
    onOpenRules: () -> Unit,
    onError: (String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var titleInput by remember(game.id, game.title) { mutableStateOf(game.title) }
    var urlInput by remember(game.id, currentImageUrl) {
        mutableStateOf(if (currentImageUrl.startsWith("data:image/", ignoreCase = true)) "" else currentImageUrl)
    }
    var pendingDataUri by remember(game.id, currentImageUrl) {
        mutableStateOf(if (currentImageUrl.startsWith("data:image/", ignoreCase = true)) currentImageUrl else "")
    }
    var isProcessing by remember { mutableStateOf(false) }

    val fallbackRes = remember(game.id) { GameImageCodec.defaultDrawableForGame(game.id) }
    val fallbackPainter = painterResource(fallbackRes)

    val previewUrl = pendingDataUri.ifBlank { urlInput.trim() }
    val previewModel = remember(previewUrl, fallbackRes) {
        GameImageCodec.resolveModel(previewUrl, fallbackRes)
    }

    // Zero-permission Android Photo Picker (compliant with Play Policy)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            isProcessing = true
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    GameImageCodec.encodePickedImageToDataUri(context, uri)
                }
                isProcessing = false
                if (result.isSuccess) {
                    pendingDataUri = result.getOrThrow()
                    urlInput = ""
                } else {
                    onError(result.exceptionOrNull()?.localizedMessage ?: "Failed to load image")
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AdminColors.Surface,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Edit ${game.title}",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                    color = AdminColors.TextPrimary,
                )
                Text(
                    text = "Changes update live in the User app game box",
                    style = MaterialTheme.typography.labelSmall,
                    color = AdminColors.TextSecondary,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(AdminColors.SurfaceAlt),
                ) {
                    AsyncImage(
                        model = previewModel,
                        contentDescription = "${game.title} preview",
                        placeholder = fallbackPainter,
                        error = fallbackPainter,
                        fallback = fallbackPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (previewUrl.isNotBlank()) AdminColors.Blue else AdminColors.TextPrimary.copy(alpha = 0.72f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp),
                    ) {
                        Text(
                            text = when {
                                pendingDataUri.isNotBlank() -> "Gallery Photo"
                                urlInput.isNotBlank() -> "Custom URL"
                                else -> "Default Image"
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                        )
                    }
                }

                OutlinedTextField(
                    value = titleInput,
                    onValueChange = { titleInput = it },
                    label = { Text("Game Name") },
                    singleLine = true,
                    colors = adminTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("game_name_edit_input"),
                )

                // Pick from Gallery (zero storage permissions!)
                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    enabled = !isProcessing,
                    border = BorderStroke(1.dp, AdminColors.BlueBorder),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("pick_game_image_button"),
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = AdminColors.Blue, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = if (isProcessing) "Compressing Photo..." else "Pick Image from Gallery",
                        color = AdminColors.Blue,
                        fontWeight = FontWeight.Bold,
                    )
                }

                OutlinedTextField(
                    value = urlInput,
                    onValueChange = {
                        urlInput = it
                        if (it.isNotBlank()) pendingDataUri = ""
                    },
                    label = { Text("Or Paste Image URL (https://...)") },
                    singleLine = true,
                    colors = adminTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("game_image_url_input"),
                )

                // Delete custom image button
                if (currentImageUrl.isNotBlank() || pendingDataUri.isNotBlank()) {
                    OutlinedButton(
                        onClick = onDeleteImage,
                        border = BorderStroke(1.dp, AdminColors.AmberBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("delete_game_image_button"),
                    ) {
                        Icon(Icons.Rounded.Delete, contentDescription = null, tint = AdminColors.Amber, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Remove Custom Image", color = AdminColors.Amber, fontWeight = FontWeight.Bold)
                    }
                }

                // Delete whole game button
                OutlinedButton(
                    onClick = onDeleteGame,
                    border = BorderStroke(1.dp, AdminColors.DangerBorder),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("delete_game_button"),
                ) {
                    Icon(Icons.Rounded.Delete, contentDescription = null, tint = AdminColors.Danger, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Delete Game", color = AdminColors.Danger, fontWeight = FontWeight.Bold)
                }

                // Shortcut to Game Rules & Limits screen
                TextButton(
                    onClick = onOpenRules,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("open_game_rules_button"),
                ) {
                    Icon(Icons.Rounded.Settings, contentDescription = null, tint = AdminColors.TextSecondary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Edit Bet Limits & Rules", color = AdminColors.TextSecondary, fontWeight = FontWeight.SemiBold)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalImage = pendingDataUri.ifBlank { urlInput.trim() }
                    onSaveDetails(titleInput.trim().ifBlank { game.title }, finalImage)
                },
                enabled = !isProcessing,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AdminColors.Emerald,
                    contentColor = Color.White,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("save_game_image_button"),
            ) {
                Text("Update", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = AdminColors.TextSecondary)
            }
        },
    )
}

@Composable
fun AdminSingleGameScreen(
    game: AdminGameEntity?,
    imageUrl: String,
    fallbackTitle: String,
    onToggleVisibility: (AdminGameEntity) -> Unit,
    onSaveGame: (AdminGameEntity) -> Unit,
    onUpdateGameDetails: (game: AdminGameEntity, newTitle: String, newImageUrl: String) -> Unit,
    onDeleteGameImage: (gameId: String, gameTitle: String) -> Unit,
    onDeleteGame: (gameId: String, gameTitle: String) -> Unit,
    onShowError: (String) -> Unit,
    modifier: Modifier = Modifier,
    aviatorControlPanel: (@Composable () -> Unit)? = null,
) {
    if (game == null) {
        if (aviatorControlPanel != null) {
            Column(
                modifier = modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                aviatorControlPanel()
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AdminColors.Surface,
                    border = BorderStroke(1.dp, AdminColors.Border),
                ) {
                    Text(
                        text = "$fallbackTitle game catalog doc is not loaded from Firestore yet. Connect Firebase to edit game image & bet limits.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AdminColors.TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
            return
        }
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = AdminColors.Surface,
                border = BorderStroke(1.dp, AdminColors.Border),
            ) {
                Text(
                    text = "$fallbackTitle is not loaded from Firestore yet. Connect Firebase to edit live game rules and image.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AdminColors.TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(20.dp),
                )
            }
        }
        return
    }

    var minBetText by remember(game.id) { mutableStateOf(game.minBet.toString()) }
    var maxBetText by remember(game.id) { mutableStateOf(game.maxBet.toString()) }
    var multiplierText by remember(game.id) { mutableStateOf(game.maxMultiplier) }
    var noticeText by remember(game.id) { mutableStateOf(game.notice) }
    var isVisible by remember(game.id) { mutableStateOf(game.isVisible) }
    var showImageDialog by remember { mutableStateOf(false) }

    LaunchedEffect(game.isVisible) {
        isVisible = game.isVisible
    }

    val fallbackRes = remember(game.id) { GameImageCodec.defaultDrawableForGame(game.id) }
    val fallbackPainter = painterResource(fallbackRes)
    val imageModel = remember(imageUrl, fallbackRes) {
        GameImageCodec.resolveModel(imageUrl, fallbackRes)
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        aviatorControlPanel?.invoke()
        // Live Game Image Preview & Edit Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable { showImageDialog = true },
            shape = RoundedCornerShape(16.dp),
            color = AdminColors.Surface,
            border = BorderStroke(1.dp, AdminColors.Border),
            shadowElevation = 2.dp,
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AsyncImage(
                    model = imageModel,
                    contentDescription = "${game.title} banner",
                    placeholder = fallbackPainter,
                    error = fallbackPainter,
                    fallback = fallbackPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AdminColors.SurfaceAlt),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "User App Game Image",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = AdminColors.TextPrimary,
                        )
                        Text(
                            text = if (imageUrl.isNotBlank()) "Custom Firestore image active" else "Using default built-in image",
                            style = MaterialTheme.typography.labelSmall,
                            color = AdminColors.TextSecondary,
                        )
                    }
                    OutlinedButton(
                        onClick = { showImageDialog = true },
                        border = BorderStroke(1.dp, AdminColors.BlueBorder),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp),
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, tint = AdminColors.Blue, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Edit", color = AdminColors.Blue, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Visibility Switch Card
        val statusColor = if (isVisible) AdminColors.Emerald else AdminColors.Danger
        val statusSoft = if (isVisible) AdminColors.EmeraldSoft else AdminColors.DangerSoft
        val statusBorder = if (isVisible) AdminColors.EmeraldBorder else AdminColors.DangerBorder
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = AdminColors.Surface,
            border = BorderStroke(1.dp, statusBorder),
            shadowElevation = 1.dp,
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(statusSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                            contentDescription = if (isVisible) "Game visible" else "Game hidden",
                            tint = statusColor,
                        )
                    }
                    Column {
                        Text(
                            text = game.title,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = AdminColors.TextPrimary,
                        )
                        Text(
                            text = if (isVisible) "Status: SHOWN in Lobby" else "Status: HIDDEN from Lobby",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = statusColor,
                        )
                    }
                }
                Switch(
                    checked = isVisible,
                    onCheckedChange = {
                        isVisible = it
                        onToggleVisibility(game)
                    },
                    colors = adminSwitchColors(),
                    modifier = Modifier.testTag("single_game_switch_${game.id}"),
                )
            }
        }

        // Editable Rules Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = AdminColors.Surface,
            border = BorderStroke(1.dp, AdminColors.Border),
            shadowElevation = 1.dp,
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Game Rules & Limits",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = AdminColors.TextPrimary,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = minBetText,
                        onValueChange = { input -> minBetText = input.filter { it.isDigit() } },
                        label = { Text("Min Bet (₹)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = adminTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("game_min_bet_input"),
                    )
                    OutlinedTextField(
                        value = maxBetText,
                        onValueChange = { input -> maxBetText = input.filter { it.isDigit() } },
                        label = { Text("Max Bet (₹)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = adminTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("game_max_bet_input"),
                    )
                }

                OutlinedTextField(
                    value = multiplierText,
                    onValueChange = { multiplierText = it },
                    label = { Text("Max Multiplier (e.g. 9x, 1000x)") },
                    singleLine = true,
                    colors = adminTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("game_multiplier_input"),
                )

                OutlinedTextField(
                    value = noticeText,
                    onValueChange = { noticeText = it },
                    label = { Text("Status / Maintenance Notice") },
                    minLines = 2,
                    maxLines = 4,
                    colors = adminTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("game_notice_input"),
                )

                Button(
                    onClick = {
                        val minBet = minBetText.toLongOrNull()?.coerceAtLeast(1L) ?: game.minBet
                        val maxBet = maxBetText.toLongOrNull()?.coerceAtLeast(minBet) ?: game.maxBet
                        onSaveGame(
                            game.copy(
                                isVisible = isVisible,
                                minBet = minBet,
                                maxBet = maxBet,
                                maxMultiplier = multiplierText.trim().ifBlank { game.maxMultiplier },
                                notice = noticeText.trim().ifBlank { "Live & running smoothly" },
                            ),
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AdminColors.Emerald,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("game_save_button"),
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = "Save ${game.title}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }

        // Info note
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = AdminColors.BlueSoft,
            border = BorderStroke(1.dp, AdminColors.BlueBorder),
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = AdminColors.Blue, modifier = Modifier.size(18.dp))
                Text(
                    text = "All updates save straight to Cloud Firestore and sync live to the User app.",
                    style = MaterialTheme.typography.labelSmall,
                    color = AdminColors.TextSecondary,
                )
            }
        }
    }

    if (showImageDialog) {
        EditGameImageDialog(
            game = game,
            currentImageUrl = imageUrl,
            onDismiss = { showImageDialog = false },
            onSaveDetails = { newTitle, newUrl ->
                onUpdateGameDetails(game, newTitle, newUrl)
                showImageDialog = false
            },
            onDeleteImage = {
                onDeleteGameImage(game.id, game.title)
                showImageDialog = false
            },
            onDeleteGame = {
                onDeleteGame(game.id, game.title)
                showImageDialog = false
            },
            onOpenRules = { showImageDialog = false },
            onError = onShowError,
        )
    }
}

@Composable
internal fun GameTagChip(
    text: String,
    accent: Color,
    softBg: Color = accent.copy(alpha = 0.12f),
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = softBg,
        border = BorderStroke(0.8.dp, accent.copy(alpha = 0.35f)),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = accent,
            maxLines = 1,
        )
    }
}

@Composable
internal fun adminTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AdminColors.Emerald,
    unfocusedBorderColor = AdminColors.BorderStrong,
    focusedLabelColor = AdminColors.Emerald,
    unfocusedLabelColor = AdminColors.TextSecondary,
    cursorColor = AdminColors.Emerald,
    focusedTextColor = AdminColors.TextPrimary,
    unfocusedTextColor = AdminColors.TextPrimary,
    focusedContainerColor = AdminColors.Surface,
    unfocusedContainerColor = AdminColors.Surface,
)

@Composable
internal fun adminSwitchColors() = SwitchDefaults.colors(
    checkedThumbColor = Color.White,
    checkedTrackColor = AdminColors.Emerald,
    uncheckedThumbColor = Color.White,
    uncheckedTrackColor = AdminColors.BorderStrong,
    uncheckedBorderColor = AdminColors.BorderStrong,
)
