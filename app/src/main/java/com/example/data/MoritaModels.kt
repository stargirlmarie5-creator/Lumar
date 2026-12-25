package com.example.data

import androidx.annotation.Keep
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.BubbleChart
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Cookie
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Icecream
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.ButterContainer
import com.example.ui.theme.ButterJoy
import com.example.ui.theme.LilacPrimaryContainer
import com.example.ui.theme.BerryLavenderPrimary
import com.example.ui.theme.MintContainer
import com.example.ui.theme.MintFresh
import com.example.ui.theme.PetalPinkSecondaryContainer
import com.example.ui.theme.RosyBlushSecondary
import com.example.ui.theme.SkyCalm
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.WarmApricotContainer
import com.example.ui.theme.HoneyPeachTertiary
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

val BerryIcon: ImageVector = Icons.Rounded.BubbleChart

enum class MoodType(
    val label: String,
    val emoji: String,
    val icon: ImageVector,
    val description: String,
    val accentColor: Color,
    val containerColor: Color,
) {
    RADIANTE("Radiante", "✨", Icons.Rounded.WbSunny, "Feliz y llenita de energía", ButterJoy, ButterContainer),
    ENAMORADA("Enamorada", "💗", Icons.Rounded.Favorite, "Súper mimosa y romántica", RosyBlushSecondary, PetalPinkSecondaryContainer),
    TRANQUILA("Tranquila", "🌿", Icons.Rounded.Spa, "En paz y relajadita", MintFresh, MintContainer),
    SENSIBLE("Sensible", "🥺", Icons.Rounded.WaterDrop, "Necesitas muchos abracitos", BerryLavenderPrimary, LilacPrimaryContainer),
    CANSADA("Cansada", "🌙", Icons.Rounded.Cloud, "Con la batería bajita", SkyCalm, SkyContainer),
    ANSIOSA("Ansiosa", "🫧", Icons.Rounded.Air, "Con la mente muy acelerada", HoneyPeachTertiary, WarmApricotContainer),
    ENOJADITA("Enojadita", "🔥", Icons.Rounded.LocalFireDepartment, "Un poquito molesta hoy", Color(0xFFC94B5B), Color(0xFFFFE1E4)),
    SUENO("Con sueño", "😴", Icons.Rounded.Bedtime, "Lista para una siesta", Color(0xFF6B5BA8), Color(0xFFEBE6FA));

    companion object {
        fun fromCode(raw: String?): MoodType =
            entries.firstOrNull { it.name == raw } ?: TRANQUILA
    }
}

enum class MissionCategory(val label: String) {
    CUIDADO("Cuidado"),
    AMOR("Amor"),
    FOTO("Foto"),
    PERSONAL("Extra");

    companion object {
        fun fromCode(raw: String?): MissionCategory =
            entries.firstOrNull { it.name == raw } ?: CUIDADO
    }
}

enum class MissionActionType {
    CHECK,
    SAY_LOVE,
    SEND_PHOTO,
    HYGIENE;

    companion object {
        fun fromCode(raw: String?): MissionActionType =
            entries.firstOrNull { it.name == raw } ?: CHECK
    }
}

enum class ComfortCategory(val label: String, val emoji: String, val icon: ImageVector) {
    CARINO("Cariño", "🤗", Icons.Rounded.VolunteerActivism),
    DETALLE("Detalle", "🎀", Icons.Rounded.CardGiftcard),
    PLAN("Plan juntos", "🍿", Icons.Rounded.Movie),
    CALMA("Calma", "🍵", Icons.Rounded.LocalCafe);

    companion object {
        fun fromCode(raw: String?): ComfortCategory =
            entries.firstOrNull { it.name == raw } ?: CARINO
    }
}

enum class PresetFrameArt(val label: String) {
    SUNSET("Atardecer"),
    COZY("Chocolate"),
    STARS("Estrellas");

    companion object {
        fun fromCode(raw: String?): PresetFrameArt =
            entries.firstOrNull { it.name == raw } ?: SUNSET
    }
}

enum class SnackType(
    val label: String,
    val emoji: String,
    val icon: ImageVector,
    val cost: Int,
    val xpGain: Int,
    val hungerGain: Int,
    val happinessGain: Int,
) {
    UVITAS("Uvitas mágicas", "🍇", Icons.Rounded.BubbleChart, 1, 15, 22, 12),
    GALLETA("Galleta corazón", "🍪", Icons.Rounded.Cookie, 2, 32, 38, 22),
    MALVAVISCO("Malvavisco lila", "🍡", Icons.Rounded.Icecream, 3, 55, 50, 35),
}

enum class GrowthStage(
    val level: Int,
    val title: String,
    val subtitle: String,
    val minXp: Int,
    val nextXp: Int?,
) {
    HUEVO(1, "Huevito", "Cuídalo para que pronto nazca", 0, 50),
    BEBE(2, "Bebé", "¡Ya nació tu monstruito moradito!", 50, 130),
    PEQUE(3, "Peque", "Esponjosito y súper feliz", 130, 260),
    GUARDIAN(4, "Feliz", "Con su globito de corazón", 260, null);

    companion object {
        fun fromXp(xp: Long): GrowthStage = when {
            xp >= 260L -> GUARDIAN
            xp >= 130L -> PEQUE
            xp >= 50L -> BEBE
            else -> HUEVO
        }

        fun progressFraction(xp: Long): Float {
            val stage = fromXp(xp)
            val next = stage.nextXp ?: return 1f
            val span = (next - stage.minXp).coerceAtLeast(1)
            return ((xp - stage.minXp).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        }
    }
}

@Keep
@IgnoreExtraProperties
data class MoritaProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val petName: String = "Morita",
    val girlfriendName: String = "Bonita",
    val xp: Long = 0L,
    val foodCount: Long = 3L,
    val hunger: Long = 70L,
    val happiness: Long = 80L,
    val currentMood: String = MoodType.ENAMORADA.name,
    val currentMoodNote: String = "",
    val currentEnergy: Long = 4L,
    val lastMissionResetDate: String = "",
    val streakDays: Long = 1L,
    val rugOneClean: Boolean = false,
    val rugTwoClean: Boolean = false,
    val webOneClean: Boolean = false,
    val webTwoClean: Boolean = false,
    val webThreeClean: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val moodType: MoodType get() = MoodType.fromCode(currentMood)
    val growthStage: GrowthStage get() = GrowthStage.fromXp(xp)
    val cleanCount: Int
        get() = listOf(rugOneClean, rugTwoClean, webOneClean, webTwoClean, webThreeClean).count { it }
    val roomSpotless: Boolean get() = cleanCount == 5
}

@Keep
@IgnoreExtraProperties
data class DailyMission(
    @DocumentId val id: String = "",
    val title: String = "",
    val detail: String = "",
    val category: String = MissionCategory.CUIDADO.name,
    val actionType: String = MissionActionType.CHECK.name,
    val xpReward: Long = 15L,
    val foodReward: Long = 2L,
    val completed: Boolean = false,
    val completedDate: String = "",
    val customMission: Boolean = false,
    val sortOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val categoryEnum: MissionCategory get() = MissionCategory.fromCode(category)
    val actionEnum: MissionActionType get() = MissionActionType.fromCode(actionType)
}

@Keep
@IgnoreExtraProperties
data class MoodEntry(
    @DocumentId val id: String = "",
    val mood: String = MoodType.TRANQUILA.name,
    val energy: Long = 3L,
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val moodType: MoodType get() = MoodType.fromCode(mood)
}

@Keep
@IgnoreExtraProperties
data class FeelingNote(
    @DocumentId val id: String = "",
    val title: String = "",
    val content: String = "",
    val moodTag: String = MoodType.TRANQUILA.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val moodType: MoodType get() = MoodType.fromCode(moodTag)
}

@Keep
@IgnoreExtraProperties
data class ComfortItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val detail: String = "",
    val category: String = ComfortCategory.CARINO.name,
    val neededNow: Boolean = false,
    val fulfilled: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val categoryEnum: ComfortCategory get() = ComfortCategory.fromCode(category)
}

@Keep
@IgnoreExtraProperties
data class PhotoFrame(
    @DocumentId val id: String = "",
    val slotIndex: Long = 0L,
    val title: String = "",
    val caption: String = "",
    val presetArt: String = PresetFrameArt.SUNSET.name,
    val localPhotoName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val presetEnum: PresetFrameArt get() = PresetFrameArt.fromCode(presetArt)
}
