package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class MoritaRepository(context: Context) {

    private val storageFile = File(context.applicationContext.filesDir, FILE_NAME)
    private val mutex = Mutex()

    private val _profile = MutableStateFlow<MoritaProfile?>(null)
    private val _missions = MutableStateFlow<List<DailyMission>>(emptyList())
    private val _moods = MutableStateFlow<List<MoodEntry>>(emptyList())
    private val _notes = MutableStateFlow<List<FeelingNote>>(emptyList())
    private val _comforts = MutableStateFlow<List<ComfortItem>>(emptyList())
    private val _frames = MutableStateFlow<List<PhotoFrame>>(emptyList())

    private fun todayDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun nowMillis(): Long = System.currentTimeMillis()

    private fun newId(prefix: String): String = "${prefix}_${UUID.randomUUID().toString().take(12)}"

    fun observeProfile(userId: String): Flow<MoritaProfile?> = _profile.asStateFlow()

    fun observeMissions(userId: String): Flow<List<DailyMission>> = _missions.asStateFlow()

    fun observeMoods(userId: String): Flow<List<MoodEntry>> = _moods.asStateFlow()

    fun observeNotes(userId: String): Flow<List<FeelingNote>> = _notes.asStateFlow()

    fun observeComforts(userId: String): Flow<List<ComfortItem>> = _comforts.asStateFlow()

    fun observeFrames(userId: String): Flow<List<PhotoFrame>> = _frames.asStateFlow()

    suspend fun ensureInitialized(userId: String): Result<Unit> = withContext(Dispatchers.IO) {
        mutex.withLock {
            runCatching {
                val today = todayDateKey()
                val now = nowMillis()

                if (storageFile.exists()) {
                    loadFromDisk(userId, today, now)
                } else {
                    val profile = MoritaProfile(
                        id = userId,
                        userId = userId,
                        petName = "Morita",
                        girlfriendName = "Bonita",
                        xp = 0L,
                        foodCount = 4L,
                        hunger = 68L,
                        happiness = 82L,
                        currentMood = MoodType.ENAMORADA.name,
                        currentMoodNote = "¡Qué bonito que estés aquí hoy!",
                        currentEnergy = 4L,
                        lastMissionResetDate = today,
                        streakDays = 1L,
                        rugOneClean = false,
                        rugTwoClean = false,
                        webOneClean = false,
                        webTwoClean = false,
                        webThreeClean = false,
                        createdAt = now,
                        updatedAt = now,
                    )
                    val missions = MoritaSeeds.defaultMissions.map { seed ->
                        DailyMission(
                            id = seed.docId,
                            title = seed.title,
                            detail = seed.detail,
                            category = seed.category.name,
                            actionType = seed.actionType.name,
                            xpReward = seed.xpReward,
                            foodReward = seed.foodReward,
                            completed = false,
                            completedDate = "",
                            customMission = false,
                            sortOrder = seed.sortOrder,
                            createdAt = now,
                            updatedAt = now,
                        )
                    }
                    val comforts = MoritaSeeds.defaultComforts.map { seed ->
                        ComfortItem(
                            id = seed.docId,
                            title = seed.title,
                            detail = seed.detail,
                            category = seed.category.name,
                            neededNow = seed.neededNow,
                            fulfilled = false,
                            createdAt = now,
                            updatedAt = now,
                        )
                    }
                    val frames = MoritaSeeds.defaultFrames.map { seed ->
                        PhotoFrame(
                            id = seed.docId,
                            slotIndex = seed.slotIndex,
                            title = seed.title,
                            caption = seed.caption,
                            presetArt = seed.presetArt.name,
                            localPhotoName = "",
                            createdAt = now,
                            updatedAt = now,
                        )
                    }
                    _profile.value = profile
                    _missions.value = missions
                    _moods.value = emptyList()
                    _notes.value = emptyList()
                    _comforts.value = comforts
                    _frames.value = frames
                    saveToDiskLocked()
                }
            }
        }
    }

    private fun loadFromDisk(userId: String, today: String, now: Long) {
        val raw = runCatching { JSONObject(storageFile.readText(Charsets.UTF_8)) }.getOrNull()
            ?: run {
                storageFile.delete()
                return
            }

        var profile = raw.optJSONObject("profile")?.toProfile(userId) ?: MoritaProfile(
            id = userId,
            userId = userId,
            lastMissionResetDate = today,
            createdAt = now,
            updatedAt = now,
        )

        var missions = raw.optJSONArray("missions")?.toList { it.toMission() }
            ?.sortedBy { it.sortOrder }
            .orEmpty()
        if (missions.isEmpty()) {
            missions = MoritaSeeds.defaultMissions.map { seed ->
                DailyMission(
                    id = seed.docId,
                    title = seed.title,
                    detail = seed.detail,
                    category = seed.category.name,
                    actionType = seed.actionType.name,
                    xpReward = seed.xpReward,
                    foodReward = seed.foodReward,
                    sortOrder = seed.sortOrder,
                    createdAt = now,
                    updatedAt = now,
                )
            }
        }

        val moods = raw.optJSONArray("moods")?.toList { it.toMoodEntry() }
            ?.sortedByDescending { it.createdAt ?: 0L }
            .orEmpty()

        val notes = raw.optJSONArray("notes")?.toList { it.toNote() }
            ?.sortedByDescending { it.updatedAt ?: it.createdAt ?: 0L }
            .orEmpty()

        var comforts = raw.optJSONArray("comforts")?.toList { it.toComfortItem() }
            ?.sortedByDescending { it.createdAt ?: 0L }
            .orEmpty()
        if (comforts.isEmpty()) {
            comforts = MoritaSeeds.defaultComforts.map { seed ->
                ComfortItem(
                    id = seed.docId,
                    title = seed.title,
                    detail = seed.detail,
                    category = seed.category.name,
                    neededNow = seed.neededNow,
                    createdAt = now,
                    updatedAt = now,
                )
            }
        }

        var frames = raw.optJSONArray("frames")?.toList { it.toPhotoFrame() }
            ?.sortedBy { it.slotIndex }
            .orEmpty()
        if (frames.isEmpty()) {
            frames = MoritaSeeds.defaultFrames.map { seed ->
                PhotoFrame(
                    id = seed.docId,
                    slotIndex = seed.slotIndex,
                    title = seed.title,
                    caption = seed.caption,
                    presetArt = seed.presetArt.name,
                    createdAt = now,
                    updatedAt = now,
                )
            }
        }

        var changed = false
        if (profile.lastMissionResetDate.isNotBlank() && profile.lastMissionResetDate != today) {
            missions = missions.map { m ->
                if (m.completed) m.copy(completed = false, completedDate = "", updatedAt = now) else m
            }
            profile = profile.copy(
                lastMissionResetDate = today,
                streakDays = profile.streakDays + 1L,
                rugOneClean = false,
                rugTwoClean = false,
                webOneClean = false,
                webTwoClean = false,
                webThreeClean = false,
                updatedAt = now,
            )
            changed = true
        }

        _profile.value = profile
        _missions.value = missions
        _moods.value = moods
        _notes.value = notes
        _comforts.value = comforts
        _frames.value = frames

        if (changed) saveToDiskLocked()
    }

    private fun saveToDiskLocked() {
        val root = JSONObject().apply {
            _profile.value?.let { put("profile", it.toJson()) }
            put("missions", JSONArray().apply { _missions.value.forEach { put(it.toJson()) } })
            put("moods", JSONArray().apply { _moods.value.forEach { put(it.toJson()) } })
            put("notes", JSONArray().apply { _notes.value.forEach { put(it.toJson()) } })
            put("comforts", JSONArray().apply { _comforts.value.forEach { put(it.toJson()) } })
            put("frames", JSONArray().apply { _frames.value.forEach { put(it.toJson()) } })
        }
        val parent = storageFile.parentFile ?: return
        if (!parent.exists()) parent.mkdirs()
        val tmpFile = File(parent, "${storageFile.name}.tmp")
        tmpFile.writeText(root.toString(), Charsets.UTF_8)
        if (!tmpFile.renameTo(storageFile)) {
            storageFile.writeText(root.toString(), Charsets.UTF_8)
            tmpFile.delete()
        }
    }

    suspend fun feedMorita(userId: String, profile: MoritaProfile, snack: SnackType): Result<Boolean> =
        spendBerriesForReward(
            userId = userId,
            profile = profile,
            berryCost = snack.cost,
            xpGain = snack.xpGain,
            hungerGain = snack.hungerGain,
            happinessGain = snack.happinessGain,
        )

    suspend fun spendBerriesForReward(
        userId: String,
        profile: MoritaProfile,
        berryCost: Int,
        xpGain: Int = 0,
        hungerGain: Int = 0,
        happinessGain: Int = 0,
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        mutex.withLock {
            runCatching {
                val cur = _profile.value ?: profile
                if (cur.foodCount < berryCost) {
                    throw IllegalStateException("No tienes suficientes bayitas todavía.")
                }
                val oldStage = cur.growthStage
                val newXp = (cur.xp + xpGain).coerceAtMost(1_000_000L)
                _profile.value = cur.copy(
                    xp = newXp,
                    foodCount = (cur.foodCount - berryCost).coerceAtLeast(0L),
                    hunger = (cur.hunger + hungerGain).coerceIn(0L, 100L),
                    happiness = (cur.happiness + happinessGain).coerceIn(0L, 100L),
                    updatedAt = nowMillis(),
                )
                saveToDiskLocked()
                GrowthStage.fromXp(newXp).level > oldStage.level
            }
        }
    }

    suspend fun petMorita(userId: String, profile: MoritaProfile): Result<Boolean> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                runCatching {
                    val cur = _profile.value ?: profile
                    val oldStage = cur.growthStage
                    val newXp = (cur.xp + 2L).coerceAtMost(1_000_000L)
                    _profile.value = cur.copy(
                        xp = newXp,
                        happiness = (cur.happiness + 4L).coerceIn(0L, 100L),
                        updatedAt = nowMillis(),
                    )
                    saveToDiskLocked()
                    GrowthStage.fromXp(newXp).level > oldStage.level
                }
            }
        }

    suspend fun updateNames(userId: String, petName: String, girlfriendName: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                runCatching {
                    val cleanPet = petName.trim().take(30)
                    val cleanGf = girlfriendName.trim().take(30)
                    require(cleanPet.isNotEmpty() && cleanGf.isNotEmpty()) {
                        "Los nombres no pueden estar vacíos."
                    }
                    val cur = _profile.value ?: return@runCatching
                    _profile.value = cur.copy(
                        petName = cleanPet,
                        girlfriendName = cleanGf,
                        updatedAt = nowMillis(),
                    )
                    saveToDiskLocked()
                }
            }
        }

    suspend fun cleanRoomSpot(
        userId: String,
        profile: MoritaProfile,
        fieldKey: String,
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        mutex.withLock {
            runCatching {
                val cur = _profile.value ?: profile
                val alreadyClean = when (fieldKey) {
                    "rugOneClean" -> cur.rugOneClean
                    "rugTwoClean" -> cur.rugTwoClean
                    "webOneClean" -> cur.webOneClean
                    "webTwoClean" -> cur.webTwoClean
                    "webThreeClean" -> cur.webThreeClean
                    else -> throw IllegalArgumentException("Elemento de sala inválido.")
                }
                if (alreadyClean) return@runCatching false
                val oldStage = cur.growthStage
                val newXp = (cur.xp + 10L).coerceAtMost(1_000_000L)
                _profile.value = cur.copy(
                    rugOneClean = if (fieldKey == "rugOneClean") true else cur.rugOneClean,
                    rugTwoClean = if (fieldKey == "rugTwoClean") true else cur.rugTwoClean,
                    webOneClean = if (fieldKey == "webOneClean") true else cur.webOneClean,
                    webTwoClean = if (fieldKey == "webTwoClean") true else cur.webTwoClean,
                    webThreeClean = if (fieldKey == "webThreeClean") true else cur.webThreeClean,
                    xp = newXp,
                    foodCount = (cur.foodCount + 1L).coerceAtMost(10_000L),
                    happiness = (cur.happiness + 6L).coerceIn(0L, 100L),
                    updatedAt = nowMillis(),
                )
                saveToDiskLocked()
                GrowthStage.fromXp(newXp).level > oldStage.level
            }
        }
    }

    suspend fun refreshRoomDust(userId: String): Result<Unit> = withContext(Dispatchers.IO) {
        mutex.withLock {
            runCatching {
                val cur = _profile.value ?: return@runCatching
                _profile.value = cur.copy(
                    rugOneClean = false,
                    rugTwoClean = false,
                    webOneClean = false,
                    webTwoClean = false,
                    webThreeClean = false,
                    updatedAt = nowMillis(),
                )
                saveToDiskLocked()
            }
        }
    }

    suspend fun toggleMission(
        userId: String,
        profile: MoritaProfile,
        mission: DailyMission,
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        mutex.withLock {
            runCatching {
                val now = nowMillis()
                val today = todayDateKey()
                val markDone = !mission.completed
                _missions.value = _missions.value.map { m ->
                    if (m.id == mission.id) {
                        m.copy(
                            completed = markDone,
                            completedDate = if (markDone) today else "",
                            updatedAt = now,
                        )
                    } else {
                        m
                    }
                }
                val cur = _profile.value ?: profile
                val leveledUp = if (markDone) {
                    val oldStage = cur.growthStage
                    val newXp = (cur.xp + mission.xpReward).coerceAtMost(1_000_000L)
                    _profile.value = cur.copy(
                        xp = newXp,
                        foodCount = (cur.foodCount + mission.foodReward).coerceAtMost(10_000L),
                        happiness = (cur.happiness + 8L).coerceIn(0L, 100L),
                        updatedAt = now,
                    )
                    GrowthStage.fromXp(newXp).level > oldStage.level
                } else {
                    _profile.value = cur.copy(
                        xp = (cur.xp - mission.xpReward).coerceAtLeast(0L),
                        foodCount = (cur.foodCount - mission.foodReward).coerceAtLeast(0L),
                        updatedAt = now,
                    )
                    false
                }
                saveToDiskLocked()
                leveledUp
            }
        }
    }

    suspend fun addCustomMission(
        userId: String,
        title: String,
        detail: String,
        category: MissionCategory,
        nextSortOrder: Long,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        mutex.withLock {
            runCatching {
                val cleanTitle = title.trim().take(100)
                val cleanDetail = detail.trim().take(240)
                require(cleanTitle.isNotEmpty()) { "Escribe el nombre de la misión." }
                val now = nowMillis()
                val action = when (category) {
                    MissionCategory.AMOR -> MissionActionType.SAY_LOVE
                    MissionCategory.FOTO -> MissionActionType.SEND_PHOTO
                    MissionCategory.CUIDADO -> MissionActionType.HYGIENE
                    MissionCategory.PERSONAL -> MissionActionType.CHECK
                }
                val newMission = DailyMission(
                    id = newId("m"),
                    title = cleanTitle,
                    detail = cleanDetail,
                    category = category.name,
                    actionType = action.name,
                    xpReward = 15L,
                    foodReward = 2L,
                    completed = false,
                    completedDate = "",
                    customMission = true,
                    sortOrder = nextSortOrder.coerceIn(0L, 1000L),
                    createdAt = now,
                    updatedAt = now,
                )
                _missions.value = (_missions.value + newMission).sortedBy { it.sortOrder }
                saveToDiskLocked()
            }
        }
    }

    suspend fun deleteMission(userId: String, missionId: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                runCatching {
                    _missions.value = _missions.value.filterNot { it.id == missionId }
                    saveToDiskLocked()
                }
            }
        }

    suspend fun logMood(
        userId: String,
        profile: MoritaProfile,
        mood: MoodType,
        energy: Int,
        note: String,
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        mutex.withLock {
            runCatching {
                val now = nowMillis()
                val cleanNote = note.trim().take(300)
                val clampedEnergy = energy.coerceIn(1, 5).toLong()
                val entry = MoodEntry(
                    id = newId("mood"),
                    mood = mood.name,
                    energy = clampedEnergy,
                    note = cleanNote,
                    createdAt = now,
                    updatedAt = now,
                )
                _moods.value = listOf(entry) + _moods.value
                val cur = _profile.value ?: profile
                val oldStage = cur.growthStage
                val newXp = (cur.xp + 10L).coerceAtMost(1_000_000L)
                _profile.value = cur.copy(
                    currentMood = mood.name,
                    currentMoodNote = cleanNote,
                    currentEnergy = clampedEnergy,
                    xp = newXp,
                    foodCount = (cur.foodCount + 1L).coerceAtMost(10_000L),
                    updatedAt = now,
                )
                saveToDiskLocked()
                GrowthStage.fromXp(newXp).level > oldStage.level
            }
        }
    }

    suspend fun saveNote(
        userId: String,
        profile: MoritaProfile?,
        noteId: String?,
        title: String,
        content: String,
        moodTag: MoodType,
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        mutex.withLock {
            runCatching {
                val now = nowMillis()
                val cleanTitle = title.trim().take(100)
                val cleanContent = content.trim().take(1500)
                require(cleanTitle.isNotEmpty() && cleanContent.isNotEmpty()) {
                    "Escribe un título y cómo te sientes."
                }
                val leveledUp = if (noteId.isNullOrBlank()) {
                    val created = FeelingNote(
                        id = newId("note"),
                        title = cleanTitle,
                        content = cleanContent,
                        moodTag = moodTag.name,
                        createdAt = now,
                        updatedAt = now,
                    )
                    _notes.value = listOf(created) + _notes.value
                    val cur = _profile.value ?: profile
                    if (cur != null) {
                        val oldStage = cur.growthStage
                        val newXp = (cur.xp + 12L).coerceAtMost(1_000_000L)
                        _profile.value = cur.copy(
                            xp = newXp,
                            foodCount = (cur.foodCount + 1L).coerceAtMost(10_000L),
                            updatedAt = now,
                        )
                        GrowthStage.fromXp(newXp).level > oldStage.level
                    } else {
                        false
                    }
                } else {
                    _notes.value = _notes.value.map { n ->
                        if (n.id == noteId) {
                            n.copy(
                                title = cleanTitle,
                                content = cleanContent,
                                moodTag = moodTag.name,
                                updatedAt = now,
                            )
                        } else {
                            n
                        }
                    }.sortedByDescending { it.updatedAt ?: it.createdAt ?: 0L }
                    false
                }
                saveToDiskLocked()
                leveledUp
            }
        }
    }

    suspend fun deleteNote(userId: String, noteId: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                runCatching {
                    _notes.value = _notes.value.filterNot { it.id == noteId }
                    saveToDiskLocked()
                }
            }
        }

    suspend fun addComfortItem(
        userId: String,
        title: String,
        detail: String,
        category: ComfortCategory,
        neededNow: Boolean,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        mutex.withLock {
            runCatching {
                val now = nowMillis()
                val cleanTitle = title.trim().take(100)
                val cleanDetail = detail.trim().take(300)
                require(cleanTitle.isNotEmpty()) { "Escribe qué te haría sentir mejor." }
                val created = ComfortItem(
                    id = newId("c"),
                    title = cleanTitle,
                    detail = cleanDetail,
                    category = category.name,
                    neededNow = neededNow,
                    fulfilled = false,
                    createdAt = now,
                    updatedAt = now,
                )
                _comforts.value = listOf(created) + _comforts.value
                saveToDiskLocked()
            }
        }
    }

    suspend fun toggleComfortNeeded(userId: String, item: ComfortItem): Result<Unit> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                runCatching {
                    val now = nowMillis()
                    _comforts.value = _comforts.value.map { c ->
                        if (c.id == item.id) {
                            c.copy(neededNow = !item.neededNow, fulfilled = false, updatedAt = now)
                        } else {
                            c
                        }
                    }
                    saveToDiskLocked()
                }
            }
        }

    suspend fun toggleComfortFulfilled(
        userId: String,
        profile: MoritaProfile,
        item: ComfortItem,
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        mutex.withLock {
            runCatching {
                val now = nowMillis()
                val nowFulfilled = !item.fulfilled
                _comforts.value = _comforts.value.map { c ->
                    if (c.id == item.id) {
                        c.copy(
                            fulfilled = nowFulfilled,
                            neededNow = if (nowFulfilled) false else item.neededNow,
                            updatedAt = now,
                        )
                    } else {
                        c
                    }
                }
                val cur = _profile.value ?: profile
                val leveledUp = if (nowFulfilled) {
                    val oldStage = cur.growthStage
                    val newXp = (cur.xp + 12L).coerceAtMost(1_000_000L)
                    _profile.value = cur.copy(
                        xp = newXp,
                        foodCount = (cur.foodCount + 1L).coerceAtMost(10_000L),
                        happiness = (cur.happiness + 10L).coerceIn(0L, 100L),
                        updatedAt = now,
                    )
                    GrowthStage.fromXp(newXp).level > oldStage.level
                } else {
                    false
                }
                saveToDiskLocked()
                leveledUp
            }
        }
    }

    suspend fun deleteComfortItem(userId: String, itemId: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                runCatching {
                    _comforts.value = _comforts.value.filterNot { it.id == itemId }
                    saveToDiskLocked()
                }
            }
        }

    suspend fun updateFrame(
        userId: String,
        frameId: String,
        title: String,
        caption: String,
        presetArt: PresetFrameArt,
        localPhotoName: String,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        mutex.withLock {
            runCatching {
                val now = nowMillis()
                val cleanTitle = title.trim().take(80).ifEmpty { "Recuerdo" }
                val cleanCaption = caption.trim().take(300)
                val cleanLocalName = localPhotoName.trim().take(120)
                _frames.value = _frames.value.map { f ->
                    if (f.id == frameId) {
                        f.copy(
                            title = cleanTitle,
                            caption = cleanCaption,
                            presetArt = presetArt.name,
                            localPhotoName = cleanLocalName,
                            updatedAt = now,
                        )
                    } else {
                        f
                    }
                }.sortedBy { it.slotIndex }
                saveToDiskLocked()
            }
        }
    }

    private fun <T> JSONArray.toList(mapper: (JSONObject) -> T): List<T> =
        (0 until length()).mapNotNull { i -> optJSONObject(i)?.let(mapper) }

    private fun MoritaProfile.toJson() = JSONObject().apply {
        put("id", id)
        put("userId", userId)
        put("petName", petName)
        put("girlfriendName", girlfriendName)
        put("xp", xp)
        put("foodCount", foodCount)
        put("hunger", hunger)
        put("happiness", happiness)
        put("currentMood", currentMood)
        put("currentMoodNote", currentMoodNote)
        put("currentEnergy", currentEnergy)
        put("lastMissionResetDate", lastMissionResetDate)
        put("streakDays", streakDays)
        put("rugOneClean", rugOneClean)
        put("rugTwoClean", rugTwoClean)
        put("webOneClean", webOneClean)
        put("webTwoClean", webTwoClean)
        put("webThreeClean", webThreeClean)
        createdAt?.let { put("createdAt", it) }
        updatedAt?.let { put("updatedAt", it) }
    }

    private fun JSONObject.toProfile(fallbackUserId: String) = MoritaProfile(
        id = optString("id", fallbackUserId),
        userId = optString("userId", fallbackUserId),
        petName = optString("petName", "Morita"),
        girlfriendName = optString("girlfriendName", "Bonita"),
        xp = optLong("xp", 0L),
        foodCount = optLong("foodCount", 4L),
        hunger = optLong("hunger", 68L),
        happiness = optLong("happiness", 82L),
        currentMood = optString("currentMood", MoodType.ENAMORADA.name),
        currentMoodNote = optString("currentMoodNote", ""),
        currentEnergy = optLong("currentEnergy", 4L),
        lastMissionResetDate = optString("lastMissionResetDate", ""),
        streakDays = optLong("streakDays", 1L),
        rugOneClean = optBoolean("rugOneClean", false),
        rugTwoClean = optBoolean("rugTwoClean", false),
        webOneClean = optBoolean("webOneClean", false),
        webTwoClean = optBoolean("webTwoClean", false),
        webThreeClean = optBoolean("webThreeClean", false),
        createdAt = if (has("createdAt")) optLong("createdAt") else null,
        updatedAt = if (has("updatedAt")) optLong("updatedAt") else null,
    )

    private fun DailyMission.toJson() = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("detail", detail)
        put("category", category)
        put("actionType", actionType)
        put("xpReward", xpReward)
        put("foodReward", foodReward)
        put("completed", completed)
        put("completedDate", completedDate)
        put("customMission", customMission)
        put("sortOrder", sortOrder)
        createdAt?.let { put("createdAt", it) }
        updatedAt?.let { put("updatedAt", it) }
    }

    private fun JSONObject.toMission() = DailyMission(
        id = optString("id", ""),
        title = optString("title", ""),
        detail = optString("detail", ""),
        category = optString("category", MissionCategory.CUIDADO.name),
        actionType = optString("actionType", MissionActionType.CHECK.name),
        xpReward = optLong("xpReward", 15L),
        foodReward = optLong("foodReward", 2L),
        completed = optBoolean("completed", false),
        completedDate = optString("completedDate", ""),
        customMission = optBoolean("customMission", false),
        sortOrder = optLong("sortOrder", 0L),
        createdAt = if (has("createdAt")) optLong("createdAt") else null,
        updatedAt = if (has("updatedAt")) optLong("updatedAt") else null,
    )

    private fun MoodEntry.toJson() = JSONObject().apply {
        put("id", id)
        put("mood", mood)
        put("energy", energy)
        put("note", note)
        createdAt?.let { put("createdAt", it) }
        updatedAt?.let { put("updatedAt", it) }
    }

    private fun JSONObject.toMoodEntry() = MoodEntry(
        id = optString("id", ""),
        mood = optString("mood", MoodType.TRANQUILA.name),
        energy = optLong("energy", 3L),
        note = optString("note", ""),
        createdAt = if (has("createdAt")) optLong("createdAt") else null,
        updatedAt = if (has("updatedAt")) optLong("updatedAt") else null,
    )

    private fun FeelingNote.toJson() = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("content", content)
        put("moodTag", moodTag)
        createdAt?.let { put("createdAt", it) }
        updatedAt?.let { put("updatedAt", it) }
    }

    private fun JSONObject.toNote() = FeelingNote(
        id = optString("id", ""),
        title = optString("title", ""),
        content = optString("content", ""),
        moodTag = optString("moodTag", MoodType.TRANQUILA.name),
        createdAt = if (has("createdAt")) optLong("createdAt") else null,
        updatedAt = if (has("updatedAt")) optLong("updatedAt") else null,
    )

    private fun ComfortItem.toJson() = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("detail", detail)
        put("category", category)
        put("neededNow", neededNow)
        put("fulfilled", fulfilled)
        createdAt?.let { put("createdAt", it) }
        updatedAt?.let { put("updatedAt", it) }
    }

    private fun JSONObject.toComfortItem() = ComfortItem(
        id = optString("id", ""),
        title = optString("title", ""),
        detail = optString("detail", ""),
        category = optString("category", ComfortCategory.CARINO.name),
        neededNow = optBoolean("neededNow", false),
        fulfilled = optBoolean("fulfilled", false),
        createdAt = if (has("createdAt")) optLong("createdAt") else null,
        updatedAt = if (has("updatedAt")) optLong("updatedAt") else null,
    )

    private fun PhotoFrame.toJson() = JSONObject().apply {
        put("id", id)
        put("slotIndex", slotIndex)
        put("title", title)
        put("caption", caption)
        put("presetArt", presetArt)
        put("localPhotoName", localPhotoName)
        createdAt?.let { put("createdAt", it) }
        updatedAt?.let { put("updatedAt", it) }
    }

    private fun JSONObject.toPhotoFrame() = PhotoFrame(
        id = optString("id", ""),
        slotIndex = optLong("slotIndex", 0L),
        title = optString("title", ""),
        caption = optString("caption", ""),
        presetArt = optString("presetArt", PresetFrameArt.SUNSET.name),
        localPhotoName = optString("localPhotoName", ""),
        createdAt = if (has("createdAt")) optLong("createdAt") else null,
        updatedAt = if (has("updatedAt")) optLong("updatedAt") else null,
    )

    private companion object {
        const val FILE_NAME = "lumar_data_v1.json"
    }
}
