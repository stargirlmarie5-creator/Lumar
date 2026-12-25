package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.BerryIcon
import com.example.data.LocalPhotoStorage
import com.example.data.PhotoFrame
import com.example.data.PresetFrameArt
import com.example.data.SnackType

/**
 * Delicate corner cobweb to dust off.
 * IMPORTANT: Strictly silk threads and dust puffs — NO spiders ever!
 */
@Composable
fun EmptyCornerCobweb(
    isClean: Boolean,
    alignRight: Boolean,
    onDust: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .testTag(testTag)
            .semantics {
                contentDescription = if (isClean) "Esquina limpia" else "Telaraña sin araña, toca para desempolvar"
            }
            .then(
                if (!isClean) {
                    Modifier.clickable(role = Role.Button, onClick = onDust)
                } else {
                    Modifier
                },
            ),
        contentAlignment = if (alignRight) Alignment.TopEnd else Alignment.TopStart,
    ) {
        AnimatedVisibility(
            visible = !isClean,
            enter = fadeIn(tween(300)),
            exit = fadeOut(tween(260)) + scaleOut(tween(260)),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val origin = if (alignRight) Offset(w, 0f) else Offset(0f, 0f)
                val dir = if (alignRight) -1f else 1f
                val silkColor = Color(0xCCFFFFFF)
                val silkShadow = Color(0x66BFA9CF)

                // Radial silk strands (delicate lace, ZERO spiders)
                val angles = listOf(0.14f, 0.36f, 0.58f, 0.80f, 0.96f)
                angles.forEach { t ->
                    val endX = origin.x + dir * w * (0.98f - t * 0.25f)
                    val endY = h * (0.18f + t * 0.80f)
                    drawLine(silkShadow, origin, Offset(endX, endY), strokeWidth = 2.6f, cap = StrokeCap.Round)
                    drawLine(silkColor, origin, Offset(endX, endY), strokeWidth = 1.6f, cap = StrokeCap.Round)
                }

                // Concentric curved arcs
                listOf(0.30f, 0.54f, 0.78f).forEach { r ->
                    val path = Path().apply {
                        moveTo(origin.x + dir * w * r, h * 0.04f)
                        quadraticTo(
                            origin.x + dir * w * r * 0.62f,
                            h * r * 0.62f,
                            origin.x + dir * w * 0.04f,
                            h * r,
                        )
                    }
                    drawPath(path, silkShadow, style = Stroke(width = 2.4f, cap = StrokeCap.Round))
                    drawPath(path, silkColor, style = Stroke(width = 1.5f, cap = StrokeCap.Round))
                }

                // Soft tiny dust motes
                drawCircle(Color(0x99E7DDF0), radius = 4f, center = Offset(origin.x + dir * w * 0.36f, h * 0.32f))
                drawCircle(Color(0x99E7DDF0), radius = 3f, center = Offset(origin.x + dir * w * 0.56f, h * 0.22f))
                drawCircle(Color(0x99E7DDF0), radius = 3.5f, center = Offset(origin.x + dir * w * 0.22f, h * 0.54f))
            }
        }
    }
}

/**
 * Interactive cozy rug that gathers dust specks and sparkles brightly when swept clean.
 */
@Composable
fun InteractiveRug(
    isClean: Boolean,
    baseColor: Color,
    stripeColor: Color,
    onClean: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .testTag(testTag)
            .semantics {
                contentDescription = if (isClean) "Alfombra limpia" else "Alfombra con polvito, toca para limpiar"
            }
            .then(
                if (!isClean) {
                    Modifier.clickable(role = Role.Button, onClick = onClean)
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedVisibility(
            visible = !isClean,
            enter = fadeIn(tween(300)),
            exit = fadeOut(tween(260)) + scaleOut(tween(260)),
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val pad = 4f
                    // Soft shadow
                    drawRoundRect(
                        color = Color(0x283A2159),
                        topLeft = Offset(pad, pad + 6f),
                        size = Size(size.width - pad * 2, size.height - pad * 2),
                        cornerRadius = CornerRadius(size.height * 0.45f, size.height * 0.45f),
                    )
                    // Dusty rug body
                    drawRoundRect(
                        color = Color(0xFFD2C7D6),
                        topLeft = Offset(pad, pad),
                        size = Size(size.width - pad * 2, size.height - pad * 2),
                        cornerRadius = CornerRadius(size.height * 0.45f, size.height * 0.45f),
                    )
                    drawRoundRect(
                        color = Color(0xFFB5A7BC),
                        topLeft = Offset(size.width * 0.14f, size.height * 0.24f),
                        size = Size(size.width * 0.72f, size.height * 0.52f),
                        cornerRadius = CornerRadius(size.height * 0.30f, size.height * 0.30f),
                        style = Stroke(width = 6f),
                    )
                    // Little fringe tassels
                    val tasselCount = 5
                    for (i in 0 until tasselCount) {
                        val ty = size.height * (0.22f + i * 0.14f)
                        drawLine(Color(0xFFB5A7BC), Offset(0f, ty), Offset(10f, ty), strokeWidth = 3f, cap = StrokeCap.Round)
                        drawLine(Color(0xFFB5A7BC), Offset(size.width - 10f, ty), Offset(size.width, ty), strokeWidth = 3f, cap = StrokeCap.Round)
                    }

                    // Soft dusty specks to tap and sweep away
                    val specks = listOf(
                        Offset(size.width * 0.25f, size.height * 0.42f) to 5f,
                        Offset(size.width * 0.42f, size.height * 0.62f) to 6f,
                        Offset(size.width * 0.58f, size.height * 0.36f) to 4.5f,
                        Offset(size.width * 0.72f, size.height * 0.58f) to 5.5f,
                        Offset(size.width * 0.50f, size.height * 0.50f) to 4f,
                    )
                    specks.forEach { (pos, r) ->
                        drawCircle(Color(0x997D6E82), radius = r, center = pos)
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                    tonalElevation = 0.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CleaningServices,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = "Limpiar",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun presetArtRes(preset: PresetFrameArt): Int = when (preset) {
    PresetFrameArt.SUNSET -> R.drawable.img_frame_sunset
    PresetFrameArt.COZY -> R.drawable.img_frame_cozy
    PresetFrameArt.STARS -> R.drawable.img_frame_stars
}

@Composable
fun WallPhotoFrame(
    frame: PhotoFrame,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val localFile = remember(frame.localPhotoName) {
        LocalPhotoStorage.resolvePhotoFile(context, frame.localPhotoName)
    }
    val model: Any = localFile ?: presetArtRes(frame.presetEnum)
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(presetArtRes(frame.presetEnum))
    } else {
        null
    }

    Box(
        modifier = modifier
            .shadow(6.dp, RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFFF6E7D8))
            .border(3.dp, Color(0xFFB88B68), RoundedCornerShape(8.dp))
            .testTag(testTag)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(4.dp),
    ) {
        AsyncImage(
            model = model,
            contentDescription = "Cuadro: ${frame.title}",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(4.dp)),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoFrameDetailSheet(
    frame: PhotoFrame,
    onDismiss: () -> Unit,
    onPickPhoto: () -> Unit,
    onSave: (title: String, caption: String, preset: PresetFrameArt) -> Unit,
) {
    val context = LocalContext.current
    var title by remember(frame.id) { mutableStateOf(frame.title) }
    var caption by remember(frame.id) { mutableStateOf(frame.caption) }
    var selectedPreset by remember(frame.id) { mutableStateOf(frame.presetEnum) }
    val localFile = remember(frame.localPhotoName) {
        LocalPhotoStorage.resolvePhotoFile(context, frame.localPhotoName)
    }
    val model: Any = localFile ?: presetArtRes(selectedPreset)

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Cuadro de recuerdos",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(18.dp))
                    .border(4.dp, Color(0xFFB88B68), RoundedCornerShape(18.dp)),
            ) {
                AsyncImage(
                    model = model,
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            OutlinedButton(
                onClick = onPickPhoto,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("pick_frame_photo_button"),
            ) {
                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Elegir foto de mi galería")
            }

            Text(
                text = "O usa una ilustración de la salita:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PresetFrameArt.entries.forEach { preset ->
                    val selected = preset == selectedPreset
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(
                                width = if (selected) 2.dp else 0.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                shape = RoundedCornerShape(12.dp),
                            )
                            .clickable { selectedPreset = preset },
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(80) },
                label = { Text("Título del recuerdo") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = caption,
                onValueChange = { caption = it.take(300) },
                label = { Text("Notita de este momento") },
                maxLines = 3,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Button(
                onClick = { onSave(title, caption, selectedPreset) },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_frame_button"),
            ) {
                Text("Guardar recuerdo")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SnackTraySheet(
    foodCount: Long,
    petName: String,
    onDismiss: () -> Unit,
    onSelectSnack: (SnackType) -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Dale de comer a $petName",
                    style = MaterialTheme.typography.titleLarge,
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = BerryIcon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = "$foodCount",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                    }
                }
            }
            Text(
                text = "Completa misiones, registra el ánimo o limpia la sala para conseguir más bayitas.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            SnackType.entries.forEach { snack ->
                val canAfford = foodCount >= snack.cost
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (canAfford) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .testTag("snack_${snack.name.lowercase()}")
                        .clickable(enabled = canAfford) {
                            onSelectSnack(snack)
                            onDismiss()
                        },
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = snack.icon,
                                    contentDescription = null,
                                    tint = if (canAfford) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            Column {
                                Text(
                                    text = snack.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "+${snack.xpGain} XP · +${snack.hungerGain} pancita",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = if (canAfford) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outline
                            },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = BerryIcon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "${snack.cost}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
