package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MoritaRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    private fun requireUserId(expectedUid: String): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("Debes iniciar sesión con Google para guardar tus datos.")
        check(uid == expectedUid) { "La sesión cambió; operación cancelada." }
        return uid
    }

    private fun todayDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    fun observeProfile(userId: String): Flow<MoritaProfile?> = flow {
        val uid = requireUserId(userId)
        val docRef = userDoc(uid)
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        MoritaProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.GET, docRef.path, uid)
                    throw error
                },
        )
    }

    fun observeMissions(userId: String): Flow<List<DailyMission>> = flow {
        val uid = requireUserId(userId)
        val colRef = userDoc(uid).collection("missions")
        emitAll(
            colRef.orderBy("sortOrder", Query.Direction.ASCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        DailyMission::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, colRef.path, uid)
                    throw error
                },
        )
    }

    fun observeMoods(userId: String): Flow<List<MoodEntry>> = flow {
        val uid = requireUserId(userId)
        val colRef = userDoc(uid).collection("moods")
        emitAll(
            colRef.orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        MoodEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, colRef.path, uid)
                    throw error
                },
        )
    }

    fun observeNotes(userId: String): Flow<List<FeelingNote>> = flow {
        val uid = requireUserId(userId)
        val colRef = userDoc(uid).collection("notes")
        emitAll(
            colRef.orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FeelingNote::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, colRef.path, uid)
                    throw error
                },
        )
    }

    fun observeComforts(userId: String): Flow<List<ComfortItem>> = flow {
        val uid = requireUserId(userId)
        val colRef = userDoc(uid).collection("comforts")
        emitAll(
            colRef.orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ComfortItem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, colRef.path, uid)
                    throw error
                },
        )
    }

    fun observeFrames(userId: String): Flow<List<PhotoFrame>> = flow {
        val uid = requireUserId(userId)
        val colRef = userDoc(uid).collection("frames")
        emitAll(
            colRef.orderBy("slotIndex", Query.Direction.ASCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        PhotoFrame::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, colRef.path, uid)
                    throw error
                },
        )
    }

    private fun logStreamErrorIfActive(
        error: Throwable,
        operation: OperationType,
        path: String,
        uid: String,
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val target = firestoreError ?: (error as? Exception)
        if (target != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(target, operation, path)
        }
    }

    suspend fun ensureInitialized(userId: String): Result<Unit> {
        var path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val profileRef = userDoc(uid)
            path = profileRef.path
            val today = todayDateKey()
            val profileSnap = profileRef.get().await()

            if (!profileSnap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "petName" to "Morita",
                    "girlfriendName" to "Bonita",
                    "xp" to 0L,
                    "foodCount" to 4L,
                    "hunger" to 68L,
                    "happiness" to 82L,
                    "currentMood" to MoodType.ENAMORADA.name,
                    "currentMoodNote" to "¡Qué bonito que estés aquí hoy!",
                    "currentEnergy" to 4L,
                    "lastMissionResetDate" to today,
                    "streakDays" to 1L,
                    "rugOneClean" to false,
                    "rugTwoClean" to false,
                    "webOneClean" to false,
                    "webTwoClean" to false,
                    "webThreeClean" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                profileRef.set(payload).await()
            } else {
                val lastReset = profileSnap.getString("lastMissionResetDate").orEmpty()
                if (lastReset.isNotBlank() && lastReset != today) {
                    resetDailyItemsInternal(uid, today)
                }
            }

            // Seed missions if empty, or update exact legacy wording on untouched seed docs
            val missionsSnap = profileRef.collection("missions").get().await()
            if (missionsSnap.isEmpty) {
                val batch = db.batch()
                MoritaSeeds.defaultMissions.forEach { seed ->
                    val docRef = profileRef.collection("missions").document(seed.docId)
                    batch.set(
                        docRef,
                        mapOf(
                            "title" to seed.title,
                            "detail" to seed.detail,
                            "category" to seed.category.name,
                            "actionType" to seed.actionType.name,
                            "xpReward" to seed.xpReward,
                            "foodReward" to seed.foodReward,
                            "completed" to false,
                            "completedDate" to "",
                            "customMission" to false,
                            "sortOrder" to seed.sortOrder,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }
                batch.commit().await()
            } else {
                val seedById = MoritaSeeds.defaultMissions.associateBy { it.docId }
                val legacyTitles = setOf(
                    "Lavar su piercing",
                    "Decirle “te amo” a tu novia",
                    "Mandarle una foto de lo que haces",
                    "Recordarle tomar agüita",
                    "Preguntarle cómo durmió",
                    "Darle un abrazo o mensaje tierno",
                )
                val batch = db.batch()
                var changed = false
                missionsSnap.documents.forEach { doc ->
                    val seed = seedById[doc.id]
                    if (seed != null && doc.getString("title") in legacyTitles) {
                        batch.update(
                            doc.reference,
                            mapOf(
                                "title" to seed.title,
                                "detail" to seed.detail,
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                        changed = true
                    }
                }
                if (changed) batch.commit().await()
            }

            // Seed comfort items if empty, or update exact legacy wording on untouched seed docs
            val comfortsSnap = profileRef.collection("comforts").get().await()
            if (comfortsSnap.isEmpty) {
                val batch = db.batch()
                MoritaSeeds.defaultComforts.forEach { seed ->
                    val docRef = profileRef.collection("comforts").document(seed.docId)
                    batch.set(
                        docRef,
                        mapOf(
                            "title" to seed.title,
                            "detail" to seed.detail,
                            "category" to seed.category.name,
                            "neededNow" to seed.neededNow,
                            "fulfilled" to false,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }
                batch.commit().await()
            } else {
                val seedById = MoritaSeeds.defaultComforts.associateBy { it.docId }
                val legacyDetails = setOf(
                    "Sin prisas, solo sentir que estoy segura contigo.",
                    "Dime algo que te guste de mí o cuánto me quieres.",
                    "Algo dulce o un chocolatito caliente me alegra el alma.",
                    "Manta calientita, lucecitas y nuestra serie favorita.",
                    "Solo que me abraces y me escuches sin juzgar.",
                    "Escuchar tu voz unos minutos me tranquiliza muchísimo.",
                )
                val batch = db.batch()
                var changed = false
                comfortsSnap.documents.forEach { doc ->
                    val seed = seedById[doc.id]
                    if (seed != null && doc.getString("detail") in legacyDetails) {
                        batch.update(
                            doc.reference,
                            mapOf(
                                "title" to seed.title,
                                "detail" to seed.detail,
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                        changed = true
                    }
                }
                if (changed) batch.commit().await()
            }

            // Seed 3 living room photo frames if empty
            val framesSnap = profileRef.collection("frames").limit(1).get().await()
            if (framesSnap.isEmpty) {
                val batch = db.batch()
                MoritaSeeds.defaultFrames.forEach { seed ->
                    val docRef = profileRef.collection("frames").document(seed.docId)
                    batch.set(
                        docRef,
                        mapOf(
                            "slotIndex" to seed.slotIndex,
                            "title" to seed.title,
                            "caption" to seed.caption,
                            "presetArt" to seed.presetArt.name,
                            "localPhotoName" to "",
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }
                batch.commit().await()
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private suspend fun resetDailyItemsInternal(uid: String, today: String) {
        val profileRef = userDoc(uid)
        val missions = profileRef.collection("missions").get().await()
        val batch = db.batch()
        missions.documents.forEach { doc ->
            if (doc.getBoolean("completed") == true) {
                batch.update(
                    doc.reference,
                    mapOf(
                        "completed" to false,
                        "completedDate" to "",
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
        }
        batch.update(
            profileRef,
            mapOf(
                "lastMissionResetDate" to today,
                "streakDays" to FieldValue.increment(1L),
                "rugOneClean" to false,
                "rugTwoClean" to false,
                "webOneClean" to false,
                "webTwoClean" to false,
                "webThreeClean" to false,
                "updatedAt" to FieldValue.serverTimestamp(),
            ),
        )
        batch.commit().await()
    }

    suspend fun feedMorita(userId: String, profile: MoritaProfile, snack: SnackType): Result<Boolean> {
        var path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val docRef = userDoc(uid)
            path = docRef.path
            if (profile.foodCount < snack.cost) {
                return Result.failure(IllegalStateException("No tienes suficientes bayitas todavía."))
            }
            val oldStage = profile.growthStage
            val newXp = (profile.xp + snack.xpGain).coerceAtMost(1_000_000L)
            val newFood = (profile.foodCount - snack.cost).coerceAtLeast(0L)
            val newHunger = (profile.hunger + snack.hungerGain).coerceIn(0L, 100L)
            val newHappiness = (profile.happiness + snack.happinessGain).coerceIn(0L, 100L)
            docRef.update(
                mapOf(
                    "xp" to newXp,
                    "foodCount" to newFood,
                    "hunger" to newHunger,
                    "happiness" to newHappiness,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            val leveledUp = GrowthStage.fromXp(newXp).level > oldStage.level
            Result.success(leveledUp)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun spendBerriesForReward(
        userId: String,
        profile: MoritaProfile,
        berryCost: Int,
        xpGain: Int = 0,
        hungerGain: Int = 0,
        happinessGain: Int = 0,
    ): Result<Boolean> {
        var path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val docRef = userDoc(uid)
            path = docRef.path
            if (profile.foodCount < berryCost) {
                return Result.failure(IllegalStateException("No tienes suficientes bayitas todavía."))
            }
            val oldStage = profile.growthStage
            val newXp = (profile.xp + xpGain).coerceAtMost(1_000_000L)
            val newFood = (profile.foodCount - berryCost).coerceAtLeast(0L)
            val newHunger = (profile.hunger + hungerGain).coerceIn(0L, 100L)
            val newHappiness = (profile.happiness + happinessGain).coerceIn(0L, 100L)
            docRef.update(
                mapOf(
                    "xp" to newXp,
                    "foodCount" to newFood,
                    "hunger" to newHunger,
                    "happiness" to newHappiness,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            val leveledUp = GrowthStage.fromXp(newXp).level > oldStage.level
            Result.success(leveledUp)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun petMorita(userId: String, profile: MoritaProfile): Result<Boolean> {
        var path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val docRef = userDoc(uid)
            path = docRef.path
            val oldStage = profile.growthStage
            val newXp = (profile.xp + 2L).coerceAtMost(1_000_000L)
            val newHappiness = (profile.happiness + 4L).coerceIn(0L, 100L)
            docRef.update(
                mapOf(
                    "xp" to newXp,
                    "happiness" to newHappiness,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(GrowthStage.fromXp(newXp).level > oldStage.level)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateNames(userId: String, petName: String, girlfriendName: String): Result<Unit> {
        var path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val cleanPet = petName.trim().take(30)
            val cleanGf = girlfriendName.trim().take(30)
            require(cleanPet.isNotEmpty() && cleanGf.isNotEmpty()) {
                "Los nombres no pueden estar vacíos."
            }
            val docRef = userDoc(uid)
            path = docRef.path
            docRef.update(
                mapOf(
                    "petName" to cleanPet,
                    "girlfriendName" to cleanGf,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun cleanRoomSpot(
        userId: String,
        profile: MoritaProfile,
        fieldKey: String,
    ): Result<Boolean> {
        var path = "users/$userId"
        return try {
            val allowedKeys = setOf("rugOneClean", "rugTwoClean", "webOneClean", "webTwoClean", "webThreeClean")
            require(fieldKey in allowedKeys) { "Elemento de sala inválido." }
            val uid = requireUserId(userId)
            val docRef = userDoc(uid)
            path = docRef.path
            val alreadyClean = when (fieldKey) {
                "rugOneClean" -> profile.rugOneClean
                "rugTwoClean" -> profile.rugTwoClean
                "webOneClean" -> profile.webOneClean
                "webTwoClean" -> profile.webTwoClean
                else -> profile.webThreeClean
            }
            if (alreadyClean) return Result.success(false)
            val oldStage = profile.growthStage
            val newXp = (profile.xp + 10L).coerceAtMost(1_000_000L)
            val newFood = (profile.foodCount + 1L).coerceAtMost(10_000L)
            val newHappiness = (profile.happiness + 6L).coerceIn(0L, 100L)
            docRef.update(
                mapOf(
                    fieldKey to true,
                    "xp" to newXp,
                    "foodCount" to newFood,
                    "happiness" to newHappiness,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(GrowthStage.fromXp(newXp).level > oldStage.level)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun refreshRoomDust(userId: String): Result<Unit> {
        var path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val docRef = userDoc(uid)
            path = docRef.path
            docRef.update(
                mapOf(
                    "rugOneClean" to false,
                    "rugTwoClean" to false,
                    "webOneClean" to false,
                    "webTwoClean" to false,
                    "webThreeClean" to false,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleMission(
        userId: String,
        profile: MoritaProfile,
        mission: DailyMission,
    ): Result<Boolean> {
        var path = "users/$userId/missions/${mission.id}"
        return try {
            val uid = requireUserId(userId)
            require(mission.id.isNotBlank()) { "ID de misión vacío." }
            val missionRef = userDoc(uid).collection("missions").document(mission.id)
            val profileRef = userDoc(uid)
            path = missionRef.path

            val markDone = !mission.completed
            val today = todayDateKey()
            val batch = db.batch()
            batch.update(
                missionRef,
                mapOf(
                    "completed" to markDone,
                    "completedDate" to if (markDone) today else "",
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            val leveledUp = if (markDone) {
                val oldStage = profile.growthStage
                val newXp = (profile.xp + mission.xpReward).coerceAtMost(1_000_000L)
                val newFood = (profile.foodCount + mission.foodReward).coerceAtMost(10_000L)
                val newHappiness = (profile.happiness + 8L).coerceIn(0L, 100L)
                batch.update(
                    profileRef,
                    mapOf(
                        "xp" to newXp,
                        "foodCount" to newFood,
                        "happiness" to newHappiness,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                GrowthStage.fromXp(newXp).level > oldStage.level
            } else {
                val newXp = (profile.xp - mission.xpReward).coerceAtLeast(0L)
                val newFood = (profile.foodCount - mission.foodReward).coerceAtLeast(0L)
                batch.update(
                    profileRef,
                    mapOf(
                        "xp" to newXp,
                        "foodCount" to newFood,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                false
            }
            batch.commit().await()
            Result.success(leveledUp)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addCustomMission(
        userId: String,
        title: String,
        detail: String,
        category: MissionCategory,
        nextSortOrder: Long,
    ): Result<Unit> {
        var path = "users/$userId/missions"
        return try {
            val uid = requireUserId(userId)
            val cleanTitle = title.trim().take(100)
            val cleanDetail = detail.trim().take(240)
            require(cleanTitle.isNotEmpty()) { "Escribe el nombre de la misión." }
            val docRef = userDoc(uid).collection("missions").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "title" to cleanTitle,
                    "detail" to cleanDetail,
                    "category" to category.name,
                    "actionType" to when (category) {
                        MissionCategory.AMOR -> MissionActionType.SAY_LOVE.name
                        MissionCategory.FOTO -> MissionActionType.SEND_PHOTO.name
                        MissionCategory.CUIDADO -> MissionActionType.HYGIENE.name
                        MissionCategory.PERSONAL -> MissionActionType.CHECK.name
                    },
                    "xpReward" to 15L,
                    "foodReward" to 2L,
                    "completed" to false,
                    "completedDate" to "",
                    "customMission" to true,
                    "sortOrder" to nextSortOrder.coerceIn(0L, 1000L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteMission(userId: String, missionId: String): Result<Unit> {
        var path = "users/$userId/missions/$missionId"
        return try {
            val uid = requireUserId(userId)
            require(missionId.isNotBlank())
            val docRef = userDoc(uid).collection("missions").document(missionId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun logMood(
        userId: String,
        profile: MoritaProfile,
        mood: MoodType,
        energy: Int,
        note: String,
    ): Result<Boolean> {
        var path = "users/$userId/moods"
        return try {
            val uid = requireUserId(userId)
            val cleanNote = note.trim().take(300)
            val clampedEnergy = energy.coerceIn(1, 5).toLong()
            val moodRef = userDoc(uid).collection("moods").document()
            val profileRef = userDoc(uid)
            path = moodRef.path
            val oldStage = profile.growthStage
            val newXp = (profile.xp + 10L).coerceAtMost(1_000_000L)
            val newFood = (profile.foodCount + 1L).coerceAtMost(10_000L)

            val batch = db.batch()
            batch.set(
                moodRef,
                mapOf(
                    "mood" to mood.name,
                    "energy" to clampedEnergy,
                    "note" to cleanNote,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.update(
                profileRef,
                mapOf(
                    "currentMood" to mood.name,
                    "currentMoodNote" to cleanNote,
                    "currentEnergy" to clampedEnergy,
                    "xp" to newXp,
                    "foodCount" to newFood,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.commit().await()
            Result.success(GrowthStage.fromXp(newXp).level > oldStage.level)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveNote(
        userId: String,
        profile: MoritaProfile?,
        noteId: String?,
        title: String,
        content: String,
        moodTag: MoodType,
    ): Result<Boolean> {
        var path = "users/$userId/notes"
        return try {
            val uid = requireUserId(userId)
            val cleanTitle = title.trim().take(100)
            val cleanContent = content.trim().take(1500)
            require(cleanTitle.isNotEmpty() && cleanContent.isNotEmpty()) {
                "Escribe un título y cómo te sientes."
            }
            val notesCol = userDoc(uid).collection("notes")
            if (noteId.isNullOrBlank()) {
                val docRef = notesCol.document()
                path = docRef.path
                val batch = db.batch()
                batch.set(
                    docRef,
                    mapOf(
                        "title" to cleanTitle,
                        "content" to cleanContent,
                        "moodTag" to moodTag.name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                val leveledUp = if (profile != null) {
                    val oldStage = profile.growthStage
                    val newXp = (profile.xp + 12L).coerceAtMost(1_000_000L)
                    val newFood = (profile.foodCount + 1L).coerceAtMost(10_000L)
                    batch.update(
                        userDoc(uid),
                        mapOf(
                            "xp" to newXp,
                            "foodCount" to newFood,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                    GrowthStage.fromXp(newXp).level > oldStage.level
                } else {
                    false
                }
                batch.commit().await()
                Result.success(leveledUp)
            } else {
                val docRef = notesCol.document(noteId)
                path = docRef.path
                docRef.update(
                    mapOf(
                        "title" to cleanTitle,
                        "content" to cleanContent,
                        "moodTag" to moodTag.name,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
                Result.success(false)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteNote(userId: String, noteId: String): Result<Unit> {
        var path = "users/$userId/notes/$noteId"
        return try {
            val uid = requireUserId(userId)
            val docRef = userDoc(uid).collection("notes").document(noteId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun addComfortItem(
        userId: String,
        title: String,
        detail: String,
        category: ComfortCategory,
        neededNow: Boolean,
    ): Result<Unit> {
        var path = "users/$userId/comforts"
        return try {
            val uid = requireUserId(userId)
            val cleanTitle = title.trim().take(100)
            val cleanDetail = detail.trim().take(300)
            require(cleanTitle.isNotEmpty()) { "Escribe qué te haría sentir mejor." }
            val docRef = userDoc(uid).collection("comforts").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "title" to cleanTitle,
                    "detail" to cleanDetail,
                    "category" to category.name,
                    "neededNow" to neededNow,
                    "fulfilled" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleComfortNeeded(userId: String, item: ComfortItem): Result<Unit> {
        var path = "users/$userId/comforts/${item.id}"
        return try {
            val uid = requireUserId(userId)
            val docRef = userDoc(uid).collection("comforts").document(item.id)
            path = docRef.path
            docRef.update(
                mapOf(
                    "neededNow" to !item.neededNow,
                    "fulfilled" to false,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleComfortFulfilled(
        userId: String,
        profile: MoritaProfile,
        item: ComfortItem,
    ): Result<Boolean> {
        var path = "users/$userId/comforts/${item.id}"
        return try {
            val uid = requireUserId(userId)
            val docRef = userDoc(uid).collection("comforts").document(item.id)
            path = docRef.path
            val nowFulfilled = !item.fulfilled
            val batch = db.batch()
            batch.update(
                docRef,
                mapOf(
                    "fulfilled" to nowFulfilled,
                    "neededNow" to if (nowFulfilled) false else item.neededNow,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            val leveledUp = if (nowFulfilled) {
                val oldStage = profile.growthStage
                val newXp = (profile.xp + 12L).coerceAtMost(1_000_000L)
                val newFood = (profile.foodCount + 1L).coerceAtMost(10_000L)
                val newHappiness = (profile.happiness + 10L).coerceIn(0L, 100L)
                batch.update(
                    userDoc(uid),
                    mapOf(
                        "xp" to newXp,
                        "foodCount" to newFood,
                        "happiness" to newHappiness,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                GrowthStage.fromXp(newXp).level > oldStage.level
            } else {
                false
            }
            batch.commit().await()
            Result.success(leveledUp)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteComfortItem(userId: String, itemId: String): Result<Unit> {
        var path = "users/$userId/comforts/$itemId"
        return try {
            val uid = requireUserId(userId)
            val docRef = userDoc(uid).collection("comforts").document(itemId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun updateFrame(
        userId: String,
        frameId: String,
        title: String,
        caption: String,
        presetArt: PresetFrameArt,
        localPhotoName: String,
    ): Result<Unit> {
        var path = "users/$userId/frames/$frameId"
        return try {
            val uid = requireUserId(userId)
            val cleanTitle = title.trim().take(80).ifEmpty { "Recuerdo" }
            val cleanCaption = caption.trim().take(300)
            val cleanLocalName = localPhotoName.trim().take(120)
            val docRef = userDoc(uid).collection("frames").document(frameId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "title" to cleanTitle,
                    "caption" to cleanCaption,
                    "presetArt" to presetArt.name,
                    "localPhotoName" to cleanLocalName,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
