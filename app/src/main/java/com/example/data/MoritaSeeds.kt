package com.example.data

data class MissionSeed(
    val docId: String,
    val title: String,
    val detail: String,
    val category: MissionCategory,
    val actionType: MissionActionType,
    val xpReward: Long,
    val foodReward: Long,
    val sortOrder: Long,
)

data class ComfortSeed(
    val docId: String,
    val title: String,
    val detail: String,
    val category: ComfortCategory,
    val neededNow: Boolean,
)

data class FrameSeed(
    val docId: String,
    val slotIndex: Long,
    val title: String,
    val caption: String,
    val presetArt: PresetFrameArt,
)

object MoritaSeeds {
    val defaultMissions = listOf(
        MissionSeed(
            docId = "m_piercing",
            title = "Lavar tu piercing",
            detail = "Límpialo suavemente con suero fisiológico y cuidado.",
            category = MissionCategory.CUIDADO,
            actionType = MissionActionType.HYGIENE,
            xpReward = 20L,
            foodReward = 2L,
            sortOrder = 0L,
        ),
        MissionSeed(
            docId = "m_te_amo",
            title = "Decirle “te amo” a tu amor",
            detail = "Un mensajito dulce para recordarle cuánto lo quieres hoy.",
            category = MissionCategory.AMOR,
            actionType = MissionActionType.SAY_LOVE,
            xpReward = 15L,
            foodReward = 2L,
            sortOrder = 1L,
        ),
        MissionSeed(
            docId = "m_foto_dia",
            title = "Mandar una foto de lo que haces",
            detail = "Comparte un pedacito bonito de tu día.",
            category = MissionCategory.FOTO,
            actionType = MissionActionType.SEND_PHOTO,
            xpReward = 20L,
            foodReward = 3L,
            sortOrder = 2L,
        ),
        MissionSeed(
            docId = "m_agua",
            title = "Tomar agüita",
            detail = "Un vasito de agua fresca ayuda a tu ánimo y a tu energía.",
            category = MissionCategory.CUIDADO,
            actionType = MissionActionType.CHECK,
            xpReward = 10L,
            foodReward = 1L,
            sortOrder = 3L,
        ),
        MissionSeed(
            docId = "m_como_durmio",
            title = "Contar cómo dormiste hoy",
            detail = "Registra si descansaste bien o si te falta sueñito.",
            category = MissionCategory.AMOR,
            actionType = MissionActionType.CHECK,
            xpReward = 10L,
            foodReward = 1L,
            sortOrder = 4L,
        ),
        MissionSeed(
            docId = "m_abrazo",
            title = "Pedir un abrazo o mensaje tierno",
            detail = "Una frase dulce o un abrazo largo para recargar el corazón.",
            category = MissionCategory.AMOR,
            actionType = MissionActionType.SAY_LOVE,
            xpReward = 15L,
            foodReward = 2L,
            sortOrder = 5L,
        ),
    )

    val defaultComforts = listOf(
        ComfortSeed(
            docId = "c_abrazo",
            title = "Un abrazo largo y apretado",
            detail = "Sin prisas, solo sentirte segura y apapachada.",
            category = ComfortCategory.CARINO,
            neededNow = true,
        ),
        ComfortSeed(
            docId = "c_mensaje",
            title = "Un mensaje bonito sorpresa",
            detail = "Que te recuerden lo mucho que te aman hoy.",
            category = ComfortCategory.DETALLE,
            neededNow = false,
        ),
        ComfortSeed(
            docId = "c_snack",
            title = "Tu snack o bebida favorita",
            detail = "Algo dulce o un chocolatito caliente te alegra el alma.",
            category = ComfortCategory.DETALLE,
            neededNow = false,
        ),
        ComfortSeed(
            docId = "c_peli",
            title = "Ver una peli bajo la manta",
            detail = "Manta calientita, lucecitas y tu serie favorita.",
            category = ComfortCategory.PLAN,
            neededNow = false,
        ),
        ComfortSeed(
            docId = "c_calma",
            title = "Que te escuchen con calma",
            detail = "Desahogarte sin prisas y sin juicios.",
            category = ComfortCategory.CALMA,
            neededNow = false,
        ),
        ComfortSeed(
            docId = "c_llamada",
            title = "Una llamada rápida de voz",
            detail = "Escuchar una voz bonita unos minutos te tranquiliza.",
            category = ComfortCategory.CARINO,
            neededNow = false,
        ),
    )

    val defaultFrames = listOf(
        FrameSeed(
            docId = "frame_0",
            slotIndex = 0L,
            title = "Nuestro picnic",
            caption = "Tarde de fresas, cafecito y cielo rosado.",
            presetArt = PresetFrameArt.SUNSET,
        ),
        FrameSeed(
            docId = "frame_1",
            slotIndex = 1L,
            title = "Tarde calientita",
            caption = "Chocolate con malvaviscos y mantita.",
            presetArt = PresetFrameArt.COZY,
        ),
        FrameSeed(
            docId = "frame_2",
            slotIndex = 2L,
            title = "Bajo las estrellas",
            caption = "Contando estrellitas y pensando en ti.",
            presetArt = PresetFrameArt.STARS,
        ),
    )

    val loveMessages = listOf(
        "Te amo muchísimo, gracias por existir y hacer mis días tan bonitos.",
        "Solo pasaba a recordarte que te amo con todo mi corazón y tu monstruito también.",
        "Eres mi lugar favorito en el mundo. Te amo hoy y siempre.",
        "Espero que hoy te sientas muy querida. Te amo infinito.",
    )
}
