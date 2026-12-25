package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BerryIcon
import com.example.data.BoutiqueItem
import com.example.data.BoutiqueSlot
import com.example.data.FurColorOption
import com.example.data.MoritaProfile
import com.example.data.OutingFoodItem
import com.example.data.PaseoPlace
import com.example.data.PetStyleState
import com.example.ui.components.MoritaCharacter

@Composable
fun PaseoScreen(
    profile: MoritaProfile,
    petStyle: PetStyleState,
    moritaSpeech: String,
    petReactionTick: Int,
    feedReactionTick: Int,
    onPet: () -> Unit,
    onOrderFood: (OutingFoodItem) -> Unit,
    onBoutiqueItemClick: (BoutiqueItem) -> Unit,
    onSelectFurColor: (FurColorOption) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    var activePlace by remember { mutableStateOf(PaseoPlace.CAFE) }

    // Boutique & Peluquería free try-on preview state (never buys or deducts berries on tap)
    var previewHatId by remember { mutableStateOf<String?>(null) }
    var previewClothingId by remember { mutableStateOf<String?>(null) }
    var previewGlassesId by remember { mutableStateOf<String?>(null) }
    var previewJewelryIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var previewFurColorId by remember { mutableStateOf<String?>(null) }

    val clearPreviews = {
        previewHatId = null
        previewClothingId = null
        previewGlassesId = null
        previewJewelryIds = emptySet()
        previewFurColorId = null
    }

    val isFurUnlocked: (FurColorOption) -> Boolean = { fur ->
        fur.cost == 0 || fur.id in petStyle.unlockedFurIds
    }

    val isPreviewingItem: (BoutiqueItem) -> Boolean = { item ->
        item.id !in petStyle.ownedItemIds && when (item.slot) {
            BoutiqueSlot.HAT -> previewHatId == item.id
            BoutiqueSlot.CLOTHING -> previewClothingId == item.id
            BoutiqueSlot.GLASSES -> previewGlassesId == item.id
            BoutiqueSlot.JEWELRY -> item.id in previewJewelryIds
        }
    }

    val isPreviewingFur: (FurColorOption) -> Boolean = { fur ->
        !isFurUnlocked(fur) && previewFurColorId == fur.id
    }

    val hasActiveBoutiquePreview = activePlace == PaseoPlace.BOUTIQUE &&
        BoutiqueItem.entries.any { isPreviewingItem(it) }
    val hasActiveFurPreview = activePlace == PaseoPlace.PELUQUERIA &&
        FurColorOption.entries.any { isPreviewingFur(it) }
    val hasActivePreview = hasActiveBoutiquePreview || hasActiveFurPreview

    val displayStyle = remember(
        petStyle,
        activePlace,
        previewHatId,
        previewClothingId,
        previewGlassesId,
        previewJewelryIds,
        previewFurColorId,
    ) {
        when (activePlace) {
            PaseoPlace.BOUTIQUE -> {
                val activeHat = previewHatId?.takeIf { it !in petStyle.ownedItemIds } ?: petStyle.equippedHatId
                val activeClothing = previewClothingId?.takeIf { it !in petStyle.ownedItemIds } ?: petStyle.equippedClothingId
                val activeGlasses = previewGlassesId?.takeIf { it !in petStyle.ownedItemIds } ?: petStyle.equippedGlassesId
                val extraJewelry = previewJewelryIds.filter { it !in petStyle.ownedItemIds }.toSet()
                petStyle.copy(
                    equippedHatId = activeHat,
                    equippedClothingId = activeClothing,
                    equippedGlassesId = activeGlasses,
                    equippedJewelryIds = petStyle.equippedJewelryIds + extraJewelry,
                )
            }
            PaseoPlace.PELUQUERIA -> {
                val activeFur = previewFurColorId?.takeIf { id ->
                    FurColorOption.entries.any { it.id == id && !isFurUnlocked(it) }
                } ?: petStyle.furColorId
                petStyle.copy(furColorId = activeFur)
            }
            else -> petStyle
        }
    }

    val stageTint = remember(activePlace, isDark) {
        when (activePlace) {
            PaseoPlace.CAFE -> if (isDark) Color(0xFF28211C) else Color(0xFFF6EFE7)
            PaseoPlace.BOUTIQUE -> if (isDark) Color(0xFF281F29) else Color(0xFFF8EFF5)
            PaseoPlace.RESTAURANTE -> if (isDark) Color(0xFF1F2722) else Color(0xFFEDF4EF)
            PaseoPlace.PELUQUERIA -> if (isDark) Color(0xFF231E2D) else Color(0xFFF2ECFA)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Minimalist Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("paseo_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Volver a la sala",
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Paseo",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "Lleva a ${profile.petName} a pasear",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.tertiaryContainer,
                modifier = Modifier.padding(end = 8.dp),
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
                        text = "${profile.foodCount}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Interactive Outing Stage showing the pet wearing live outfits & fur color
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = stageTint,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(248.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        // Subtle minimalist venue awning / stripe decoration
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            when (activePlace) {
                                PaseoPlace.CAFE -> {
                                    val stripeW = size.width / 10f
                                    for (i in 0 until 10) {
                                        val c = if (i % 2 == 0) {
                                            Color(0x229C7858)
                                        } else {
                                            Color.Transparent
                                        }
                                        drawRect(c, topLeft = Offset(i * stripeW, 0f), size = Size(stripeW, 28f))
                                    }
                                }
                                PaseoPlace.BOUTIQUE -> {
                                    drawCircle(
                                        color = Color(0x1EE5B339),
                                        radius = size.height * 0.42f,
                                        center = Offset(size.width * 0.12f, size.height * 0.22f),
                                    )
                                    drawCircle(
                                        color = Color(0x1A9B6BC9),
                                        radius = size.height * 0.36f,
                                        center = Offset(size.width * 0.88f, size.height * 0.78f),
                                    )
                                }
                                PaseoPlace.RESTAURANTE -> {
                                    drawArc(
                                        color = Color(0x22558B6E),
                                        startAngle = 180f,
                                        sweepAngle = 180f,
                                        useCenter = false,
                                        topLeft = Offset(size.width * 0.18f, size.height * 0.12f),
                                        size = Size(size.width * 0.64f, size.height * 0.90f),
                                        style = Stroke(2.5f),
                                    )
                                }
                                PaseoPlace.PELUQUERIA -> {
                                    drawCircle(
                                        color = displayStyle.furColor.base.copy(alpha = 0.25f),
                                        radius = size.height * 0.44f,
                                        center = Offset(size.width * 0.5f, size.height * 0.58f),
                                    )
                                }
                            }
                        }

                        if (hasActivePreview) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                                    .clip(CircleShape)
                                    .testTag(
                                        if (hasActiveFurPreview) "peluqueria_clear_preview" else "boutique_clear_preview",
                                    )
                                    .clickable { clearPreviews() },
                            ) {
                                Text(
                                    text = "Probando · Quitar",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = 14.dp, bottom = 6.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.widthIn(max = 280.dp),
                            ) {
                                AnimatedContent(
                                    targetState = when {
                                        hasActiveBoutiquePreview -> "Así se ve puesto. Toca Comprar si te gusta."
                                        hasActiveFurPreview -> "Así le queda este color. Toca Comprar si te gusta."
                                        else -> moritaSpeech
                                    },
                                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                                    label = "paseo_speech",
                                ) { text ->
                                    Text(
                                        text = text,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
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
                                style = displayStyle,
                                modifier = Modifier.size(188.dp),
                            )
                        }
                    }
                }
            }

            // 4 Destination Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PaseoPlace.entries) { place ->
                        val selected = place == activePlace
                        FilterChip(
                            selected = selected,
                            onClick = {
                                if (place != activePlace) clearPreviews()
                                activePlace = place
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = place.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp),
                                )
                            },
                            label = { Text(place.title) },
                            modifier = Modifier.testTag("paseo_place_${place.name.lowercase()}"),
                        )
                    }
                }
            }

            // Active venue title
            item {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = activePlace.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = when (activePlace) {
                            PaseoPlace.BOUTIQUE -> "Toca una prenda para probarla. Compra solo si te gusta."
                            PaseoPlace.PELUQUERIA -> "Toca un color para probarlo. Compra solo si te gusta."
                            else -> activePlace.subtitle
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Venue contents
            when (activePlace) {
                PaseoPlace.CAFE, PaseoPlace.RESTAURANTE -> {
                    val menu = OutingFoodItem.forPlace(activePlace)
                    items(menu, key = { it.id }) { item ->
                        OutingFoodCard(
                            item = item,
                            canAfford = profile.foodCount >= item.cost,
                            onOrder = { onOrderFood(item) },
                        )
                    }
                }

                PaseoPlace.BOUTIQUE -> {
                    BoutiqueSlot.entries.forEach { slot ->
                        val slotItems = BoutiqueItem.entries.filter { it.slot == slot }
                        item(key = "header_${slot.name}") {
                            Text(
                                text = slot.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                        items(slotItems, key = { it.id }) { item ->
                            val isOwned = item.id in petStyle.ownedItemIds
                            val isPreviewed = isPreviewingItem(item)
                            BoutiqueItemCard(
                                item = item,
                                isOwned = isOwned,
                                isEquipped = petStyle.isEquipped(item),
                                isPreviewed = isPreviewed,
                                canAfford = profile.foodCount >= item.cost,
                                onTryOrToggle = {
                                    if (isOwned) {
                                        onBoutiqueItemClick(item)
                                    } else {
                                        when (item.slot) {
                                            BoutiqueSlot.HAT -> previewHatId = if (previewHatId == item.id) null else item.id
                                            BoutiqueSlot.CLOTHING -> previewClothingId = if (previewClothingId == item.id) null else item.id
                                            BoutiqueSlot.GLASSES -> previewGlassesId = if (previewGlassesId == item.id) null else item.id
                                            BoutiqueSlot.JEWELRY -> {
                                                previewJewelryIds = if (item.id in previewJewelryIds) {
                                                    previewJewelryIds - item.id
                                                } else {
                                                    previewJewelryIds + item.id
                                                }
                                            }
                                        }
                                    }
                                },
                                onBuy = { onBoutiqueItemClick(item) },
                            )
                        }
                    }
                }

                PaseoPlace.PELUQUERIA -> {
                    val rows = FurColorOption.entries.chunked(2)
                    items(rows) { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            pair.forEach { fur ->
                                val unlocked = isFurUnlocked(fur)
                                val previewed = isPreviewingFur(fur)
                                FurColorCard(
                                    fur = fur,
                                    isUnlocked = unlocked,
                                    isSelected = petStyle.furColorId == fur.id,
                                    isPreviewed = previewed,
                                    canAfford = profile.foodCount >= fur.cost,
                                    onTryOrSelect = {
                                        if (unlocked) {
                                            previewFurColorId = null
                                            onSelectFurColor(fur)
                                        } else {
                                            previewFurColorId = if (previewFurColorId == fur.id) null else fur.id
                                        }
                                    },
                                    onBuy = {
                                        onSelectFurColor(fur)
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OutingFoodCard(
    item: OutingFoodItem,
    canAfford: Boolean,
    onOrder: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .testTag("paseo_food_${item.id}")
            .clickable(onClick = onOrder),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(item.label, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(item.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = "+${item.xpGain} XP · +${item.hungerGain} pancita",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            BerryPricePill(cost = item.cost, enabled = canAfford)
        }
    }
}

@Composable
private fun BoutiqueItemCard(
    item: BoutiqueItem,
    isOwned: Boolean,
    isEquipped: Boolean,
    isPreviewed: Boolean,
    canAfford: Boolean,
    onTryOrToggle: () -> Unit,
    onBuy: () -> Unit,
) {
    val highlighted = isEquipped || isPreviewed
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = when {
            isPreviewed -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f)
            isEquipped -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            else -> MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (highlighted) 1.5.dp else 1.dp,
            color = when {
                isPreviewed -> MaterialTheme.colorScheme.secondary
                isEquipped -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.outlineVariant
            },
        ),
        tonalElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .testTag("boutique_item_${item.id}")
            .clickable(onClick = onTryOrToggle),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Live swatch showing leopard print spots, purple, cream, or chunky gold!
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(item.swatchColor)
                        if (item.isLeopard) {
                            val dark = Color(0xFF3A2417)
                            val mid = Color(0xFFA76B38)
                            listOf(
                                Offset(size.width * 0.30f, size.height * 0.32f),
                                Offset(size.width * 0.68f, size.height * 0.38f),
                                Offset(size.width * 0.46f, size.height * 0.70f),
                            ).forEach { pos ->
                                drawCircle(mid, radius = size.minDimension * 0.08f, center = pos)
                                drawCircle(dark, radius = size.minDimension * 0.11f, center = pos, style = Stroke(2.8f))
                            }
                        } else if (item.slot == BoutiqueSlot.JEWELRY) {
                            drawCircle(Color(0xFFFFF0A8).copy(alpha = 0.7f), radius = size.minDimension * 0.22f, style = Stroke(6f))
                        }
                    }
                    if (!item.isLeopard && item.slot != BoutiqueSlot.JEWELRY) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = if (item.swatchColor.luminance() > 0.65f) Color(0xFF5D466E) else Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(item.label, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text(item.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                if (isOwned) {
                    Surface(
                        shape = CircleShape,
                        color = if (isEquipped) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            if (isEquipped) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                            Text(
                                text = if (isEquipped) "Puesto" else "Poner",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isEquipped) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            if (!isOwned) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (isPreviewed) "Probando ahora (toca para quitar)" else "Toca la prenda para probar",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isPreviewed) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Surface(
                        shape = CircleShape,
                        color = if (canAfford) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .clip(CircleShape)
                            .testTag("boutique_buy_${item.id}")
                            .clickable(onClick = onBuy),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Text(
                                text = "Comprar",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (canAfford) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Icon(
                                imageVector = BerryIcon,
                                contentDescription = null,
                                tint = if (canAfford) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = "${item.cost}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (canAfford) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FurColorCard(
    fur: FurColorOption,
    isUnlocked: Boolean,
    isSelected: Boolean,
    isPreviewed: Boolean,
    canAfford: Boolean,
    onTryOrSelect: () -> Unit,
    onBuy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val highlighted = isSelected || isPreviewed
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = when {
            isPreviewed -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f)
            isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            else -> MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (highlighted) 1.5.dp else 1.dp,
            color = when {
                isPreviewed -> MaterialTheme.colorScheme.secondary
                isSelected -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.outlineVariant
            },
        ),
        tonalElevation = 0.dp,
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .testTag("fur_color_${fur.id}")
            .clickable(onClick = onTryOrSelect),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(fur.base)
                    .border(2.dp, fur.stroke.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Color actual",
                        tint = fur.stroke,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            Text(
                text = fur.label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (isUnlocked) {
                Text(
                    text = if (isSelected) "En uso" else "Usar",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Text(
                    text = if (isPreviewed) "Probando" else "Toca para probar",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isPreviewed) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Surface(
                    shape = CircleShape,
                    color = if (canAfford) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .clip(CircleShape)
                        .testTag("fur_buy_${fur.id}")
                        .clickable(onClick = onBuy),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text(
                            text = "Comprar",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (canAfford) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Icon(
                            imageVector = BerryIcon,
                            contentDescription = null,
                            tint = if (canAfford) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = "${fur.cost}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (canAfford) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BerryPricePill(
    cost: Int,
    enabled: Boolean,
) {
    Surface(
        shape = CircleShape,
        color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Icon(
                imageVector = BerryIcon,
                contentDescription = null,
                tint = if (enabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(13.dp),
            )
            Text(
                text = "$cost",
                style = MaterialTheme.typography.labelMedium,
                color = if (enabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
