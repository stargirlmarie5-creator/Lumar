package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.BerryIcon
import com.example.data.GrowthStage
import com.example.data.LocalPhotoStorage
import com.example.data.MoritaProfile
import com.example.data.MoritaSeeds
import com.example.data.PetStyleState
import com.example.data.PhotoFrame
import com.example.data.PresetFrameArt
import com.example.data.SnackType
import com.example.ui.components.EmptyCornerCobweb
import com.example.ui.components.InteractiveRug
import com.example.ui.components.MoritaCharacter
import com.example.ui.components.PhotoFrameDetailSheet
import com.example.ui.components.SnackTraySheet
import com.example.ui.components.WallPhotoFrame

@Composable
fun LivingRoomScreen(
    profile: MoritaProfile,
    frames: List<PhotoFrame>,
    moritaSpeech: String,
    petReactionTick: Int,
    feedReactionTick: Int,
    onPet: () -> Unit,
    onFeed: (SnackType) -> Unit,
    onCleanSpot: (fieldKey: String, friendlyName: String) -> Unit,
    onRefreshDust: () -> Unit,
    onUpdateFrame: (frameId: String, title: String, caption: String, preset: PresetFrameArt, localPhotoName: String) -> Unit,
    onOpenMoodTab: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPaseo: () -> Unit,
    onRenamePet: (String) -> Unit,
    petStyle: PetStyleState,
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var showSnackTray by remember { mutableStateOf(false) }
    var showNicknameDialog by remember { mutableStateOf(false) }
    var activeFrame by remember { mutableStateOf<PhotoFrame?>(null) }

    val framePhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        val frame = activeFrame ?: return@rememberLauncherForActivityResult
        if (uri != null) {
            val savedName = LocalPhotoStorage.copyPhotoToAppStorage(context, uri, frame.slotIndex)
            if (savedName != null) {
                onUpdateFrame(frame.id, frame.title, frame.caption, frame.presetEnum, savedName)
                activeFrame = frame.copy(localPhotoName = savedName)
            }
        }
    }

    // Fallback frame objects while Firestore initial seed finishes
    val resolvedFrames = remember(frames) {
        if (frames.size >= 3) {
            frames.sortedBy { it.slotIndex }.take(3)
        } else {
            MoritaSeeds.defaultFrames.map { seed ->
                frames.firstOrNull { it.slotIndex == seed.slotIndex } ?: PhotoFrame(
                    id = seed.docId,
                    slotIndex = seed.slotIndex,
                    title = seed.title,
                    caption = seed.caption,
                    presetArt = seed.presetArt.name,
                )
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val roomWidth = maxWidth
        val roomHeight = maxHeight

        val bgPreview = if (LocalInspectionMode.current) {
            painterResource(R.drawable.img_living_room_bg)
        } else {
            null
        }

        // Cozy storybook living room background (no spiders, sunlit arched window, wood floor)
        AsyncImage(
            model = R.drawable.img_living_room_bg,
            contentDescription = "Sala de estar acogedora de ${profile.petName}",
            placeholder = bgPreview,
            error = bgPreview,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // Calm evening tint when dark mode is enabled
        if (isDarkMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x7814101C)),
            )
        }

        // Subtle minimalist readability scrims matching current theme
        val topScrimColor = MaterialTheme.colorScheme.background.copy(alpha = if (isDarkMode) 0.55f else 0.65f)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .align(Alignment.TopCenter)
                .background(Brush.verticalGradient(listOf(topScrimColor, Color.Transparent))),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, MaterialTheme.colorScheme.background.copy(alpha = 0.72f)),
                    ),
                ),
        )

        // Delicate EMPTY corner cobwebs (ZERO spiders!)
        EmptyCornerCobweb(
            isClean = profile.webOneClean,
            alignRight = false,
            onDust = { onCleanSpot("webOneClean", "la esquina izquierda") },
            testTag = "cobweb_one",
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(y = 112.dp)
                .size(104.dp),
        )
        EmptyCornerCobweb(
            isClean = profile.webTwoClean,
            alignRight = true,
            onDust = { onCleanSpot("webTwoClean", "la esquina derecha") },
            testTag = "cobweb_two",
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(y = 112.dp)
                .size(104.dp),
        )
        EmptyCornerCobweb(
            isClean = profile.webThreeClean,
            alignRight = false,
            onDust = { onCleanSpot("webThreeClean", "la pared") },
            testTag = "cobweb_three",
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = 6.dp, y = roomHeight * 0.42f)
                .size(82.dp),
        )

        // 3 Interactive Wall Photo Frames flanking the arched window
        WallPhotoFrame(
            frame = resolvedFrames[0],
            onClick = { activeFrame = resolvedFrames[0] },
            testTag = "photo_frame_0",
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = 18.dp, y = roomHeight * 0.25f)
                .size(width = 78.dp, height = 64.dp),
        )
        WallPhotoFrame(
            frame = resolvedFrames[1],
            onClick = { activeFrame = resolvedFrames[1] },
            testTag = "photo_frame_1",
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-18).dp, y = roomHeight * 0.24f)
                .size(width = 78.dp, height = 64.dp),
        )
        WallPhotoFrame(
            frame = resolvedFrames[2],
            onClick = { activeFrame = resolvedFrames[2] },
            testTag = "photo_frame_2",
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-22).dp, y = roomHeight * 0.37f)
                .size(width = 70.dp, height = 58.dp),
        )

        // 2 Interactive Dusty Rugs on the oak floor
        InteractiveRug(
            isClean = profile.rugOneClean,
            baseColor = Color(0xFFFFDCE8),
            stripeColor = Color(0xFFE8A4BF),
            onClean = { onCleanSpot("rugOneClean", "la alfombra rosita") },
            testTag = "rug_one",
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = 20.dp, y = (-126).dp)
                .size(width = 136.dp, height = 68.dp),
        )
        InteractiveRug(
            isClean = profile.rugTwoClean,
            baseColor = Color(0xFFE4D8FF),
            stripeColor = Color(0xFFB59AEB),
            onClean = { onCleanSpot("rugTwoClean", "la alfombra lila") },
            testTag = "rug_two",
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-20).dp, y = (-104).dp)
                .size(width = 136.dp, height = 68.dp),
        )

        // Center-stage Animated Purple Monster "Morita" + Speech Bubble
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 148.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                tonalElevation = 4.dp,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .widthIn(max = (roomWidth * 0.78f).coerceAtMost(300.dp))
                    .padding(bottom = 4.dp),
            ) {
                AnimatedContent(
                    targetState = moritaSpeech,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "morita_speech",
                ) { text ->
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }

            MoritaCharacter(
                stage = profile.growthStage,
                xp = profile.xp,
                mood = profile.moodType,
                petReactionTick = petReactionTick,
                feedReactionTick = feedReactionTick,
                onPet = onPet,
                style = petStyle,
                modifier = Modifier.size(220.dp),
            )
        }

        // Top HUD Status Cards
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                    tonalElevation = 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                        .testTag("edit_pet_nickname_card")
                        .clickable { showNicknameDialog = true },
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Text(
                                    text = "${profile.growthStage.title} ${profile.petName}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Cambiar apodo de tu mascota",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(13.dp),
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "${profile.xp} XP",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Spacer(Modifier.height(5.dp))
                        LinearProgressIndicator(
                            progress = { GrowthStage.progressFraction(profile.xp) },
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(CircleShape),
                        )
                    }
                }

                // Minimalist Light / Dark toggle button
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                    tonalElevation = 0.dp,
                    modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                ) {
                    IconButton(
                        onClick = { onToggleDarkMode(!isDarkMode) },
                        modifier = Modifier.testTag("room_theme_toggle"),
                    ) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = if (isDarkMode) "Cambiar a modo claro" else "Cambiar a modo oscuro",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                // Settings button (48.dp touch target)
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                    tonalElevation = 0.dp,
                    modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                ) {
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("room_settings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Ajustes y nombres",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Secondary compact status chips
            val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isDark) {
                        profile.moodType.accentColor.copy(alpha = 0.28f)
                    } else {
                        profile.moodType.containerColor.copy(alpha = 0.95f)
                    },
                    tonalElevation = 0.dp,
                    modifier = Modifier
                        .clip(CircleShape)
                        .testTag("room_mood_badge")
                        .clickable(onClick = onOpenMoodTab),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = profile.moodType.icon,
                            contentDescription = null,
                            tint = profile.moodType.accentColor,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = "Hoy: ${profile.moodType.label}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Spacer(Modifier.weight(1f))

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.95f),
                    tonalElevation = 0.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = BerryIcon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "${profile.foodCount}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = if (profile.roomSpotless) {
                        if (isDark) Color(0xFF1E3B33) else Color(0xFFE0F5EE)
                    } else {
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.93f)
                    },
                    tonalElevation = 0.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = if (profile.roomSpotless) {
                                if (isDark) Color(0xFF7AD6B5) else Color(0xFF2F8B6D)
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "${profile.cleanCount}/5",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        // Bottom Interactive Action Bar inside the Living Room
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .align(Alignment.BottomCenter)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                onClick = { showSnackTray = true },
                shape = RoundedCornerShape(18.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("feed_morita_button"),
            ) {
                Icon(Icons.Rounded.Restaurant, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(5.dp))
                Text("Comer", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            Button(
                onClick = onPet,
                shape = RoundedCornerShape(18.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("pet_morita_button"),
            ) {
                Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(5.dp))
                Text("Mimos", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                tonalElevation = 0.dp,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                        RoundedCornerShape(18.dp),
                    )
                    .testTag("open_paseo_button")
                    .clickable(onClick = onOpenPaseo),
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DirectionsWalk,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "Pasear",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (profile.roomSpotless) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    tonalElevation = 0.dp,
                    modifier = Modifier.border(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant,
                        RoundedCornerShape(18.dp),
                    ),
                ) {
                    IconButton(
                        onClick = onRefreshDust,
                        modifier = Modifier
                            .size(50.dp)
                            .testTag("refresh_dust_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Volver a poner polvito",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }

    if (showSnackTray) {
        SnackTraySheet(
            foodCount = profile.foodCount,
            petName = profile.petName,
            onDismiss = { showSnackTray = false },
            onSelectSnack = onFeed,
        )
    }

    activeFrame?.let { frame ->
        PhotoFrameDetailSheet(
            frame = frame,
            onDismiss = { activeFrame = null },
            onPickPhoto = {
                framePhotoPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                )
            },
            onSave = { title, caption, preset ->
                onUpdateFrame(frame.id, title, caption, preset, frame.localPhotoName)
                activeFrame = null
            },
        )
    }

    if (showNicknameDialog) {
        var nicknameInput by remember(profile.petName) { mutableStateOf(profile.petName) }
        AlertDialog(
            onDismissRequest = { showNicknameDialog = false },
            title = { Text("Apodo de tu mascota", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "¿Cómo quieres llamar a tu monstruito morado?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = nicknameInput,
                        onValueChange = { nicknameInput = it.take(30) },
                        label = { Text("Apodo") },
                        placeholder = { Text("Ej. Bolita, Lumi, Nube...") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pet_nickname_input"),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRenamePet(nicknameInput)
                        showNicknameDialog = false
                    },
                    enabled = nicknameInput.isNotBlank(),
                    modifier = Modifier.testTag("save_pet_nickname_button"),
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNicknameDialog = false }) {
                    Text("Cancelar")
                }
            },
        )
    }
}
