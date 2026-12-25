package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BoutiqueItem
import com.example.data.BoutiqueSlot
import com.example.data.ComfortCategory
import com.example.data.ComfortItem
import com.example.data.DailyMission
import com.example.data.FeelingNote
import com.example.data.FurColorOption
import com.example.data.GrowthStage
import com.example.data.MissionCategory
import com.example.data.MoodEntry
import com.example.data.MoodType
import com.example.data.MoritaProfile
import com.example.data.MoritaRepository
import com.example.data.OutingFoodItem
import com.example.data.PetStyleState
import com.example.data.PhotoFrame
import com.example.data.PresetFrameArt
import com.example.data.SnackType
import com.example.data.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MoritaViewModel(
    private val repository: MoritaRepository,
    private val currentUserId: String,
    initialStyle: PetStyleState = PetStyleState(),
    private val onPersistStyle: (PetStyleState) -> Unit = {},
) : ViewModel() {

    private val _petStyle = MutableStateFlow(initialStyle)
    val petStyle: StateFlow<PetStyleState> = _petStyle.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    private val _levelUpStage = MutableStateFlow<GrowthStage?>(null)
    val levelUpStage: StateFlow<GrowthStage?> = _levelUpStage.asStateFlow()

    private val _moritaSpeech = MutableStateFlow("¡Hola! Ponme un apodo y cuídame mucho")
    val moritaSpeech: StateFlow<String> = _moritaSpeech.asStateFlow()

    private val _petReactionTick = MutableStateFlow(0)
    val petReactionTick: StateFlow<Int> = _petReactionTick.asStateFlow()

    private val _feedReactionTick = MutableStateFlow(0)
    val feedReactionTick: StateFlow<Int> = _feedReactionTick.asStateFlow()

    private val _isInitializing = MutableStateFlow(true)
    val isInitializing: StateFlow<Boolean> = _isInitializing.asStateFlow()

    val profileState: StateFlow<UiState<MoritaProfile?>> =
        repository.observeProfile(currentUserId).toUiState("profile")

    val missionsState: StateFlow<UiState<List<DailyMission>>> =
        repository.observeMissions(currentUserId).toUiState("missions")

    val moodsState: StateFlow<UiState<List<MoodEntry>>> =
        repository.observeMoods(currentUserId).toUiState("moods")

    val notesState: StateFlow<UiState<List<FeelingNote>>> =
        repository.observeNotes(currentUserId).toUiState("notes")

    val comfortsState: StateFlow<UiState<List<ComfortItem>>> =
        repository.observeComforts(currentUserId).toUiState("comforts")

    val framesState: StateFlow<UiState<List<PhotoFrame>>> =
        repository.observeFrames(currentUserId).toUiState("frames")

    init {
        viewModelScope.launch {
            val result = repository.ensureInitialized(currentUserId)
            result.onFailure { e ->
                _toastMessage.tryEmit(e.message ?: "No se pudo sincronizar la información.")
            }
            _isInitializing.value = false
        }
    }

    private fun <T> Flow<T>.toUiState(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "Error cargando datos"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    private fun currentProfileOrNull(): MoritaProfile? =
        (profileState.value as? UiState.Success)?.data

    private fun notifyLevelUpIfNeeded(profile: MoritaProfile, xpAdded: Int, leveledUp: Boolean) {
        if (leveledUp) {
            val next = GrowthStage.fromXp(profile.xp + xpAdded)
            _levelUpStage.value = next
            _moritaSpeech.value = if (next == GrowthStage.BEBE) {
                "¡Nací! ¡Hola mamá!"
            } else {
                "¡Crecí! Ahora soy ${next.title} ${profile.petName}"
            }
        }
    }

    fun dismissLevelUp() {
        _levelUpStage.value = null
    }

    fun petMorita() {
        val profile = currentProfileOrNull() ?: return
        _petReactionTick.value += 1
        val phrases = if (profile.growthStage == GrowthStage.HUEVO) {
            listOf(
                "¡Tiki tiki! El huevito se movió",
                "¡Qué calentito está aquí!",
                "Falta poquito para nacer",
                "¡Gracias por darme amorcito!",
            )
        } else {
            listOf(
                "¡Te quiero muchísimo!",
                "¡Gracias por los mimos!",
                "¿Qué necesitas hoy para sentirte mejor?",
                "¡Me encantan tus caricias!",
                "¡Qué salita tan bonita tienes!",
            )
        }
        _moritaSpeech.value = phrases.random()
        viewModelScope.launch {
            repository.petMorita(currentUserId, profile)
                .onSuccess { leveled -> notifyLevelUpIfNeeded(profile, 2, leveled) }
        }
    }

    fun feedMorita(snack: SnackType) {
        val profile = currentProfileOrNull() ?: return
        if (profile.foodCount < snack.cost) {
            _moritaSpeech.value = "Haz una misión o limpia para conseguir bayitas"
            _toastMessage.tryEmit("Necesitas ${snack.cost} bayita(s) para ${snack.label.lowercase()}.")
            return
        }
        viewModelScope.launch {
            repository.feedMorita(currentUserId, profile, snack)
                .onSuccess { leveled ->
                    _feedReactionTick.value += 1
                    _moritaSpeech.value = "¡Ñam ñam! Qué rica ${snack.label.lowercase()}"
                    _toastMessage.tryEmit("+${snack.xpGain} XP para ${profile.petName}")
                    notifyLevelUpIfNeeded(profile, snack.xpGain, leveled)
                }
                .onFailure { e ->
                    _toastMessage.tryEmit(e.message ?: "No se pudo alimentar a ${profile.petName}.")
                }
        }
    }

    fun cleanRoomSpot(fieldKey: String, friendlyName: String) {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.cleanRoomSpot(currentUserId, profile, fieldKey)
                .onSuccess { leveled ->
                    _moritaSpeech.value = "¡Qué limpiecito quedó $friendlyName!"
                    _toastMessage.tryEmit("¡Limpio! +10 XP y +1 bayita")
                    notifyLevelUpIfNeeded(profile, 10, leveled)
                }
                .onFailure { e ->
                    _toastMessage.tryEmit(e.message ?: "No se pudo limpiar ahora.")
                }
        }
    }

    fun refreshRoomDust() {
        viewModelScope.launch {
            repository.refreshRoomDust(currentUserId)
                .onSuccess {
                    _moritaSpeech.value = "¡Ups, cayó polvito en la salita!"
                    _toastMessage.tryEmit("¡Alfombras y telarañas listas para limpiar!")
                }
        }
    }

    fun toggleMission(mission: DailyMission) {
        val profile = currentProfileOrNull() ?: return
        val markingDone = !mission.completed
        viewModelScope.launch {
            repository.toggleMission(currentUserId, profile, mission)
                .onSuccess { leveled ->
                    if (markingDone) {
                        _petReactionTick.value += 1
                        _moritaSpeech.value = "¡Bravo! +${mission.foodReward} bayitas para mí"
                        _toastMessage.tryEmit("Misión cumplida: +${mission.xpReward} XP · +${mission.foodReward} bayitas")
                        notifyLevelUpIfNeeded(profile, mission.xpReward.toInt(), leveled)
                    }
                }
                .onFailure { e ->
                    _toastMessage.tryEmit(e.message ?: "No se pudo actualizar la misión.")
                }
        }
    }

    fun addCustomMission(title: String, detail: String, category: MissionCategory) {
        val currentCount = (missionsState.value as? UiState.Success)?.data?.size ?: 0
        viewModelScope.launch {
            repository.addCustomMission(currentUserId, title, detail, category, currentCount.toLong())
                .onSuccess { _toastMessage.tryEmit("Misión añadida") }
                .onFailure { e -> _toastMessage.tryEmit(e.message ?: "No se pudo crear la misión.") }
        }
    }

    fun deleteMission(missionId: String) {
        viewModelScope.launch {
            repository.deleteMission(currentUserId, missionId)
                .onSuccess { _toastMessage.tryEmit("Misión eliminada.") }
                .onFailure { e -> _toastMessage.tryEmit(e.message ?: "No se pudo eliminar.") }
        }
    }

    fun logMood(mood: MoodType, energy: Int, note: String) {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.logMood(currentUserId, profile, mood, energy, note)
                .onSuccess { leveled ->
                    _moritaSpeech.value = when (mood) {
                        MoodType.RADIANTE, MoodType.ENAMORADA -> "¡Qué alegría verte tan feliz!"
                        MoodType.SENSIBLE, MoodType.CANSADA, MoodType.ANSIOSA -> "Aquí estoy para darte muchos mimos"
                        else -> "Guardé cómo te sientes hoy"
                    }
                    _toastMessage.tryEmit("Tu estado se guardó: +10 XP · +1 bayita")
                    notifyLevelUpIfNeeded(profile, 10, leveled)
                }
                .onFailure { e -> _toastMessage.tryEmit(e.message ?: "No se pudo guardar el estado.") }
        }
    }

    fun saveNote(noteId: String?, title: String, content: String, moodTag: MoodType) {
        val profile = currentProfileOrNull()
        viewModelScope.launch {
            repository.saveNote(currentUserId, profile, noteId, title, content, moodTag)
                .onSuccess { leveled ->
                    if (noteId == null && profile != null) {
                        _toastMessage.tryEmit("Nota guardada: +12 XP · +1 bayita")
                        notifyLevelUpIfNeeded(profile, 12, leveled)
                    } else {
                        _toastMessage.tryEmit("Nota actualizada")
                    }
                }
                .onFailure { e -> _toastMessage.tryEmit(e.message ?: "No se pudo guardar la nota.") }
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            repository.deleteNote(currentUserId, noteId)
                .onSuccess { _toastMessage.tryEmit("Nota eliminada.") }
                .onFailure { e -> _toastMessage.tryEmit(e.message ?: "No se pudo eliminar.") }
        }
    }

    fun addComfortItem(
        title: String,
        detail: String,
        category: ComfortCategory,
        neededNow: Boolean,
    ) {
        viewModelScope.launch {
            repository.addComfortItem(currentUserId, title, detail, category, neededNow)
                .onSuccess { _toastMessage.tryEmit("Idea agregada con cariño") }
                .onFailure { e -> _toastMessage.tryEmit(e.message ?: "No se pudo guardar.") }
        }
    }

    fun toggleComfortNeeded(item: ComfortItem) {
        viewModelScope.launch {
            repository.toggleComfortNeeded(currentUserId, item)
                .onFailure { e -> _toastMessage.tryEmit(e.message ?: "Error al actualizar.") }
        }
    }

    fun toggleComfortFulfilled(item: ComfortItem) {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.toggleComfortFulfilled(currentUserId, profile, item)
                .onSuccess { leveled ->
                    if (!item.fulfilled) {
                        _moritaSpeech.value = "¡Qué bonito cuidarte así!"
                        _toastMessage.tryEmit("¡Cumplido! +12 XP · +1 bayita")
                        notifyLevelUpIfNeeded(profile, 12, leveled)
                    }
                }
                .onFailure { e -> _toastMessage.tryEmit(e.message ?: "Error al actualizar.") }
        }
    }

    fun deleteComfortItem(itemId: String) {
        viewModelScope.launch {
            repository.deleteComfortItem(currentUserId, itemId)
                .onSuccess { _toastMessage.tryEmit("Eliminado.") }
        }
    }

    fun updateFrame(
        frameId: String,
        title: String,
        caption: String,
        presetArt: PresetFrameArt,
        localPhotoName: String,
    ) {
        viewModelScope.launch {
            repository.updateFrame(currentUserId, frameId, title, caption, presetArt, localPhotoName)
                .onSuccess {
                    _moritaSpeech.value = "¡Qué cuadro tan lindo en nuestra sala!"
                    _toastMessage.tryEmit("Cuadro actualizado")
                }
                .onFailure { e -> _toastMessage.tryEmit(e.message ?: "No se pudo guardar el cuadro.") }
        }
    }

    fun updateNames(petName: String, girlfriendName: String) {
        viewModelScope.launch {
            repository.updateNames(currentUserId, petName, girlfriendName)
                .onSuccess {
                    val cleanPet = petName.trim().take(30)
                    if (cleanPet.isNotBlank()) {
                        _moritaSpeech.value = "¡Me encanta llamarme $cleanPet!"
                    }
                    _toastMessage.tryEmit("Nombres guardados")
                }
                .onFailure { e -> _toastMessage.tryEmit(e.message ?: "Error al guardar nombres.") }
        }
    }

    fun updatePetNickname(petName: String) {
        val cleanPet = petName.trim().take(30)
        if (cleanPet.isBlank()) return
        val gfName = currentProfileOrNull()?.girlfriendName ?: "Bonita"
        viewModelScope.launch {
            repository.updateNames(currentUserId, cleanPet, gfName)
                .onSuccess {
                    _moritaSpeech.value = "¡Me encanta llamarme $cleanPet!"
                    _toastMessage.tryEmit("Ahora tu mascota se llama $cleanPet")
                }
                .onFailure { e -> _toastMessage.tryEmit(e.message ?: "Error al guardar apodo.") }
        }
    }

    private fun updateAndPersistStyle(transform: (PetStyleState) -> PetStyleState) {
        val updated = transform(_petStyle.value)
        _petStyle.value = updated
        onPersistStyle(updated)
    }

    fun orderOutingFood(item: OutingFoodItem) {
        val profile = currentProfileOrNull() ?: return
        if (profile.foodCount < item.cost) {
            _moritaSpeech.value = "Necesitas ${item.cost} bayita(s) para ${item.label.lowercase()}"
            _toastMessage.tryEmit("Junta ${item.cost} bayita(s) en misiones o limpiando la sala.")
            return
        }
        viewModelScope.launch {
            repository.spendBerriesForReward(
                userId = currentUserId,
                profile = profile,
                berryCost = item.cost,
                xpGain = item.xpGain,
                hungerGain = item.hungerGain,
                happinessGain = item.happinessGain,
            ).onSuccess { leveled ->
                _feedReactionTick.value += 1
                _moritaSpeech.value = item.speechLine
                _toastMessage.tryEmit("${item.label}: +${item.xpGain} XP")
                notifyLevelUpIfNeeded(profile, item.xpGain, leveled)
            }.onFailure { e ->
                _toastMessage.tryEmit(e.message ?: "No se pudo pedir ahora.")
            }
        }
    }

    fun buyOrToggleBoutiqueItem(item: BoutiqueItem) {
        val style = _petStyle.value
        val owned = item.id in style.ownedItemIds
        if (owned) {
            updateAndPersistStyle { cur -> toggleEquipItem(cur, item) }
            val nowEquipped = _petStyle.value.isEquipped(item)
            _petReactionTick.value += 1
            _moritaSpeech.value = if (nowEquipped) {
                "¡Me queda divino ${item.label.lowercase()}!"
            } else {
                "Guardé ${item.label.lowercase()} en el armario"
            }
            return
        }
        val profile = currentProfileOrNull() ?: return
        if (profile.foodCount < item.cost) {
            _moritaSpeech.value = "Necesitas ${item.cost} bayitas para ${item.label.lowercase()}"
            _toastMessage.tryEmit("Te faltan bayitas para comprar ${item.label.lowercase()}.")
            return
        }
        viewModelScope.launch {
            repository.spendBerriesForReward(
                userId = currentUserId,
                profile = profile,
                berryCost = item.cost,
                xpGain = 14,
                happinessGain = 18,
            ).onSuccess { leveled ->
                updateAndPersistStyle { cur ->
                    toggleEquipItem(cur.copy(ownedItemIds = cur.ownedItemIds + item.id), item, forceEquip = true)
                }
                _petReactionTick.value += 1
                _moritaSpeech.value = "¡Qué chic me veo con ${item.label.lowercase()}!"
                _toastMessage.tryEmit("Compraste ${item.label} (+14 XP)")
                notifyLevelUpIfNeeded(profile, 14, leveled)
            }.onFailure { e ->
                _toastMessage.tryEmit(e.message ?: "No se pudo comprar ahora.")
            }
        }
    }

    private fun toggleEquipItem(
        cur: PetStyleState,
        item: BoutiqueItem,
        forceEquip: Boolean = false,
    ): PetStyleState = when (item.slot) {
        BoutiqueSlot.HAT -> cur.copy(
            equippedHatId = if (!forceEquip && cur.equippedHatId == item.id) null else item.id,
        )
        BoutiqueSlot.CLOTHING -> cur.copy(
            equippedClothingId = if (!forceEquip && cur.equippedClothingId == item.id) null else item.id,
        )
        BoutiqueSlot.GLASSES -> cur.copy(
            equippedGlassesId = if (!forceEquip && cur.equippedGlassesId == item.id) null else item.id,
        )
        BoutiqueSlot.JEWELRY -> {
            val nextSet = if (!forceEquip && item.id in cur.equippedJewelryIds) {
                cur.equippedJewelryIds - item.id
            } else {
                cur.equippedJewelryIds + item.id
            }
            cur.copy(equippedJewelryIds = nextSet)
        }
    }

    fun selectOrBuyFurColor(color: FurColorOption) {
        val style = _petStyle.value
        val unlocked = color.cost == 0 || color.id in style.unlockedFurIds
        if (unlocked) {
            updateAndPersistStyle { cur ->
                cur.copy(
                    furColorId = color.id,
                    unlockedFurIds = cur.unlockedFurIds + color.id,
                )
            }
            _petReactionTick.value += 1
            _moritaSpeech.value = "¡Qué lindo tono ${color.label.lowercase()}!"
            return
        }
        val profile = currentProfileOrNull() ?: return
        if (profile.foodCount < color.cost) {
            _moritaSpeech.value = "Necesitas ${color.cost} bayitas para este color"
            _toastMessage.tryEmit("Te faltan bayitas para ${color.label.lowercase()}.")
            return
        }
        viewModelScope.launch {
            repository.spendBerriesForReward(
                userId = currentUserId,
                profile = profile,
                berryCost = color.cost,
                xpGain = 12,
                happinessGain = 16,
            ).onSuccess { leveled ->
                updateAndPersistStyle { cur ->
                    cur.copy(
                        furColorId = color.id,
                        unlockedFurIds = cur.unlockedFurIds + color.id,
                    )
                }
                _petReactionTick.value += 1
                _moritaSpeech.value = "¡Estreno pelaje ${color.label.lowercase()}!"
                _toastMessage.tryEmit("Nuevo color: ${color.label} (+12 XP)")
                notifyLevelUpIfNeeded(profile, 12, leveled)
            }.onFailure { e ->
                _toastMessage.tryEmit(e.message ?: "No se pudo cambiar el color.")
            }
        }
    }

    private companion object {
        const val TAG = "MoritaVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
