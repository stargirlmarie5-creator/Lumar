package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.GrowthStage
import com.example.data.MoritaProfile
import com.example.data.MoritaRepository
import com.example.data.PetStylePreferences
import com.example.data.UiState
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutUser
import com.example.ui.screens.ComfortScreen
import com.example.ui.screens.LivingRoomScreen
import com.example.ui.screens.MissionsScreen
import com.example.ui.screens.MoodScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.PaseoScreen
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

enum class MoritaTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    SALA("Sala", Icons.Rounded.Home, Icons.Outlined.Home, "nav_sala"),
    MISIONES("Misiones", Icons.Rounded.CheckCircle, Icons.Outlined.CheckCircle, "nav_misiones"),
    ANIMO("Ánimo", Icons.Rounded.Favorite, Icons.Outlined.FavoriteBorder, "nav_animo"),
    NOTAS("Notas", Icons.Rounded.EditNote, Icons.Outlined.EditNote, "nav_notas"),
    MIMOS("Mimos", Icons.Rounded.VolunteerActivism, Icons.Outlined.VolunteerActivism, "nav_mimos"),
}

@Composable
fun MoritaApp(
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
) {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            isDarkMode = isDarkMode,
            onToggleDarkMode = onToggleDarkMode,
        )
    } else {
        key(user.uid) {
            AuthenticatedMoritaShell(
                currentUserId = user.uid,
                userEmail = user.email.orEmpty(),
                isDarkMode = isDarkMode,
                onToggleDarkMode = onToggleDarkMode,
            )
        }
    }
}

@Composable
private fun AuthenticatedMoritaShell(
    currentUserId: String,
    userEmail: String,
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: MoritaViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                val initialStyle = PetStylePreferences.load(app, currentUserId)
                MoritaViewModel(
                    repository = MoritaRepository(db),
                    currentUserId = currentUserId,
                    initialStyle = initialStyle,
                    onPersistStyle = { updated -> PetStylePreferences.save(app, currentUserId, updated) },
                )
            }
        },
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val missionsState by viewModel.missionsState.collectAsStateWithLifecycle()
    val moodsState by viewModel.moodsState.collectAsStateWithLifecycle()
    val notesState by viewModel.notesState.collectAsStateWithLifecycle()
    val comfortsState by viewModel.comfortsState.collectAsStateWithLifecycle()
    val framesState by viewModel.framesState.collectAsStateWithLifecycle()
    val petStyle by viewModel.petStyle.collectAsStateWithLifecycle()
    val speech by viewModel.moritaSpeech.collectAsStateWithLifecycle()
    val petTick by viewModel.petReactionTick.collectAsStateWithLifecycle()
    val feedTick by viewModel.feedReactionTick.collectAsStateWithLifecycle()
    val levelUpStage by viewModel.levelUpStage.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(MoritaTab.SALA) }
    var showPaseo by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Back from secondary tabs returns gracefully to Sala
    BackHandler(enabled = !showPaseo && currentTab != MoritaTab.SALA) {
        currentTab = MoritaTab.SALA
    }

    val profile = (profileState as? UiState.Success)?.data ?: MoritaProfile(userId = currentUserId)
    val missions = (missionsState as? UiState.Success)?.data.orEmpty()
    val moods = (moodsState as? UiState.Success)?.data.orEmpty()
    val notes = (notesState as? UiState.Success)?.data.orEmpty()
    val comforts = (comfortsState as? UiState.Success)?.data.orEmpty()
    val frames = (framesState as? UiState.Success)?.data.orEmpty()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 720.dp

        Scaffold(
            contentWindowInsets = WindowInsets.statusBars,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    Column {
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant,
                        )
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp,
                            windowInsets = WindowInsets.navigationBars,
                        ) {
                            MoritaTab.entries.forEach { tab ->
                                val selected = tab == currentTab
                                NavigationBarItem(
                                    selected = selected && !showPaseo,
                                    onClick = {
                                        showPaseo = false
                                        currentTab = tab
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            maxLines = 1,
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    ),
                                    modifier = Modifier.testTag(tab.testTag),
                                )
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars),
                    ) {
                        Spacer(Modifier.height(12.dp))
                        MoritaTab.entries.forEach { tab ->
                            val selected = tab == currentTab
                            NavigationRailItem(
                                selected = selected && !showPaseo,
                                onClick = {
                                    showPaseo = false
                                    currentTab = tab
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background),
                ) {
                    when (val pState = profileState) {
                        is UiState.Loading -> {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                    Text(
                                        "Preparando Lumar...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        is UiState.Error -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Text(
                                        "Ups, no pudimos cargar tu salita",
                                        style = MaterialTheme.typography.titleLarge,
                                        textAlign = TextAlign.Center,
                                    )
                                    Text(
                                        pState.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }

                        is UiState.Success -> {
                            if (showPaseo) {
                                PaseoScreen(
                                    profile = profile,
                                    petStyle = petStyle,
                                    moritaSpeech = speech,
                                    petReactionTick = petTick,
                                    feedReactionTick = feedTick,
                                    onPet = viewModel::petMorita,
                                    onOrderFood = viewModel::orderOutingFood,
                                    onBoutiqueItemClick = viewModel::buyOrToggleBoutiqueItem,
                                    onSelectFurColor = viewModel::selectOrBuyFurColor,
                                    onBack = { showPaseo = false },
                                )
                            } else when (currentTab) {
                                MoritaTab.SALA -> LivingRoomScreen(
                                    profile = profile,
                                    frames = frames,
                                    moritaSpeech = speech,
                                    petReactionTick = petTick,
                                    feedReactionTick = feedTick,
                                    onPet = viewModel::petMorita,
                                    onFeed = viewModel::feedMorita,
                                    onCleanSpot = viewModel::cleanRoomSpot,
                                    onRefreshDust = viewModel::refreshRoomDust,
                                    onUpdateFrame = viewModel::updateFrame,
                                    onOpenMoodTab = { currentTab = MoritaTab.ANIMO },
                                    onOpenSettings = { showSettings = true },
                                    onOpenPaseo = { showPaseo = true },
                                    onRenamePet = viewModel::updatePetNickname,
                                    petStyle = petStyle,
                                    isDarkMode = isDarkMode,
                                    onToggleDarkMode = onToggleDarkMode,
                                )

                                MoritaTab.MISIONES -> MissionsScreen(
                                    profile = profile,
                                    missions = missions,
                                    onToggleMission = viewModel::toggleMission,
                                    onAddMission = viewModel::addCustomMission,
                                    onDeleteMission = viewModel::deleteMission,
                                )

                                MoritaTab.ANIMO -> MoodScreen(
                                    profile = profile,
                                    moods = moods,
                                    onSaveMood = viewModel::logMood,
                                )

                                MoritaTab.NOTAS -> NotesScreen(
                                    profile = profile,
                                    notes = notes,
                                    onSaveNote = viewModel::saveNote,
                                    onDeleteNote = viewModel::deleteNote,
                                )

                                MoritaTab.MIMOS -> ComfortScreen(
                                    profile = profile,
                                    comforts = comforts,
                                    onAddComfort = viewModel::addComfortItem,
                                    onToggleNeeded = viewModel::toggleComfortNeeded,
                                    onToggleFulfilled = viewModel::toggleComfortFulfilled,
                                    onDeleteComfort = viewModel::deleteComfortItem,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    levelUpStage?.let { stage ->
        LevelUpDialog(
            stage = stage,
            petName = profile.petName,
            onDismiss = viewModel::dismissLevelUp,
        )
    }

    if (showSettings) {
        SettingsDialog(
            profile = profile,
            userEmail = userEmail,
            isDarkMode = isDarkMode,
            onToggleDarkMode = onToggleDarkMode,
            onDismiss = { showSettings = false },
            onSaveNames = { petName, gfName ->
                viewModel.updateNames(petName, gfName)
                showSettings = false
            },
            onSignOut = {
                showSettings = false
                signOutUser(credentialManager, scope)
            },
        )
    }
}

@Composable
private fun LevelUpDialog(
    stage: GrowthStage,
    petName: String,
    onDismiss: () -> Unit,
) {
    val isHatch = stage == GrowthStage.BEBE
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(34.dp),
            )
        },
        title = {
            Text(
                text = if (isHatch) "¡$petName nació!" else "¡$petName creció!",
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
            )
        },
        text = {
            Text(
                text = if (isHatch) {
                    "Tu huevito moradito se rompió con todo tu cariño. Ahora tienes a ${stage.title} $petName."
                } else {
                    "Gracias por tanto cuidado. Ahora está en Nivel ${stage.level}: ${stage.title} $petName. ${stage.subtitle}."
                },
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("¡Yay!")
            }
        },
    )
}

@Composable
private fun SettingsDialog(
    profile: MoritaProfile,
    userEmail: String,
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    onSaveNames: (petName: String, girlfriendName: String) -> Unit,
    onSignOut: () -> Unit,
) {
    var petName by remember(profile.petName) { mutableStateOf(profile.petName) }
    var gfName by remember(profile.girlfriendName) { mutableStateOf(profile.girlfriendName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ajustes", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("Modo oscuro", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = if (isDarkMode) "Activado" else "Desactivado (claro)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = isDarkMode,
                        onCheckedChange = onToggleDarkMode,
                        modifier = Modifier.testTag("settings_dark_mode_switch"),
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                OutlinedTextField(
                    value = petName,
                    onValueChange = { petName = it.take(30) },
                    label = { Text("Apodo de tu mascota") },
                    placeholder = { Text("Ej. Bolita, Lumi, Nube...") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = gfName,
                    onValueChange = { gfName = it.take(30) },
                    label = { Text("Tu apodo") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (userEmail.isNotBlank()) {
                    Text(
                        text = "Sesión: $userEmail",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                OutlinedButton(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sign_out_button"),
                ) {
                    Icon(Icons.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(8.dp))
                    Text("Cerrar sesión")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSaveNames(petName, gfName) },
                enabled = petName.isNotBlank() && gfName.isNotBlank(),
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        },
    )
}
