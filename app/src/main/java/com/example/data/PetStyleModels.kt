package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BakeryDining
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.DinnerDining
import androidx.compose.material.icons.rounded.EmojiFoodBeverage
import androidx.compose.material.icons.rounded.Icecream
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalPizza
import androidx.compose.material.icons.rounded.LunchDining
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SetMeal
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.MoritaFurBase
import com.example.ui.theme.MoritaFurLight
import com.example.ui.theme.MoritaFurStroke
import com.example.ui.theme.MoritaFurTuft

enum class PaseoPlace(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
) {
    CAFE("Cafetería", "Mates y cositas argentinas", Icons.Rounded.LocalCafe),
    BOUTIQUE("Boutique", "Leopardo, boinas y dorado", Icons.Rounded.Checkroom),
    RESTAURANTE("Restó", "Platos ricos y postres", Icons.Rounded.Restaurant),
    PELUQUERIA("Peluquería", "Color de su pelaje", Icons.Rounded.ContentCut),
}

enum class FurColorOption(
    val id: String,
    val label: String,
    val cost: Int,
    val base: Color,
    val light: Color,
    val tuft: Color,
    val stroke: Color,
) {
    LILA_PASTEL(
        id = "lila_pastel",
        label = "Lila pastel",
        cost = 0,
        base = MoritaFurBase,
        light = MoritaFurLight,
        tuft = MoritaFurTuft,
        stroke = MoritaFurStroke,
    ),
    LAVANDA_NUBE(
        id = "lavanda_nube",
        label = "Lavanda nube",
        cost = 2,
        base = Color(0xFFCBBBF4),
        light = Color(0xFFE7DFFE),
        tuft = Color(0xFFB4A0E8),
        stroke = Color(0xFF7D67B5),
    ),
    UVA_DULCE(
        id = "uva_dulce",
        label = "Uva dulce",
        cost = 3,
        base = Color(0xFFB48CD9),
        light = Color(0xFFD5BBEF),
        tuft = Color(0xFF996EC4),
        stroke = Color(0xFF684191),
    ),
    CIRUELA_SUAVE(
        id = "ciruela_suave",
        label = "Ciruela suave",
        cost = 3,
        base = Color(0xFFA975B8),
        light = Color(0xFFCFAAD9),
        tuft = Color(0xFF8D5B9E),
        stroke = Color(0xFF5D346C),
    ),
    ROSA_ALGODON(
        id = "rosa_algodon",
        label = "Rosa algodón",
        cost = 2,
        base = Color(0xFFF6BFD4),
        light = Color(0xFFFFDCE9),
        tuft = Color(0xFFE8A0BC),
        stroke = Color(0xFFB36584),
    ),
    VAINILLA_CREMA(
        id = "vainilla_crema",
        label = "Vainilla crema",
        cost = 2,
        base = Color(0xFFF3E7D3),
        light = Color(0xFFFFF8EC),
        tuft = Color(0xFFE0CFB2),
        stroke = Color(0xFF9E8869),
    ),
    CELESTE_CIELO(
        id = "celeste_cielo",
        label = "Celeste cielo",
        cost = 2,
        base = Color(0xFFB9DCF7),
        light = Color(0xFFDCF0FF),
        tuft = Color(0xFF9BC6EB),
        stroke = Color(0xFF5E8AB5),
    ),
    DURAZNO_PASTEL(
        id = "durazno_pastel",
        label = "Durazno pastel",
        cost = 2,
        base = Color(0xFFF9CDB0),
        light = Color(0xFFFFE5D4),
        tuft = Color(0xFFEDB18C),
        stroke = Color(0xFFB3744F),
    );

    companion object {
        fun fromId(id: String?): FurColorOption =
            entries.firstOrNull { it.id == id } ?: LILA_PASTEL
    }
}

enum class BoutiqueSlot(val label: String) {
    HAT("Boinas y sombreros"),
    CLOTHING("Ropa y abrigos"),
    GLASSES("Lentes"),
    JEWELRY("Joyería dorada"),
}

enum class BoutiqueItem(
    val id: String,
    val label: String,
    val description: String,
    val slot: BoutiqueSlot,
    val cost: Int,
    val swatchColor: Color,
    val isLeopard: Boolean = false,
    val icon: ImageVector = Icons.Rounded.Checkroom,
) {
    BOINA_MORADA(
        id = "boina_morada",
        label = "Boina morada",
        description = "Clásica boina parisina en morado profundo.",
        slot = BoutiqueSlot.HAT,
        cost = 3,
        swatchColor = Color(0xFF7B4CA8),
    ),
    BOINA_LEOPARDO(
        id = "boina_leopardo",
        label = "Boina leopardo",
        description = "Estampado animal print con manchitas oscuras.",
        slot = BoutiqueSlot.HAT,
        cost = 4,
        swatchColor = Color(0xFFD6A874),
        isLeopard = true,
    ),
    SOMBRERO_CHIC(
        id = "sombrero_chic",
        label = "Sombrero chic",
        description = "Ala ancha en crema con cinta lila.",
        slot = BoutiqueSlot.HAT,
        cost = 4,
        swatchColor = Color(0xFFF4E9D8),
    ),
    ABRIGO_LEOPARDO(
        id = "abrigo_leopardo",
        label = "Abrigo leopardo",
        description = "Tapadito esponjoso en leopard print.",
        slot = BoutiqueSlot.CLOTHING,
        cost = 5,
        swatchColor = Color(0xFFD6A874),
        isLeopard = true,
    ),
    BUFANDA_LEOPARDO(
        id = "bufanda_leopardo",
        label = "Bufanda leopardo",
        description = "Bufandita calentita con manchitas de leopardo.",
        slot = BoutiqueSlot.CLOTHING,
        cost = 3,
        swatchColor = Color(0xFFCFA06A),
        isLeopard = true,
    ),
    BUFANDA_VIOLETA(
        id = "bufanda_violeta",
        label = "Bufanda violeta",
        description = "Tejido suave en morado intenso.",
        slot = BoutiqueSlot.CLOTHING,
        cost = 2,
        swatchColor = Color(0xFF8C5FB8),
    ),
    CHALECO_CIRUELA(
        id = "chaleco_ciruela",
        label = "Chaleco ciruela",
        description = "Suéter cortito en tono ciruela con botones dorados.",
        slot = BoutiqueSlot.CLOTHING,
        cost = 4,
        swatchColor = Color(0xFF6B3E82),
    ),
    LENTES_LILAS(
        id = "lentes_lilas",
        label = "Lentes lilas",
        description = "Gafas ovaladas con cristal morado translúcido.",
        slot = BoutiqueSlot.GLASSES,
        cost = 3,
        swatchColor = Color(0xFFB58AE0),
        icon = Icons.Rounded.Visibility,
    ),
    COLLAR_DORADO_CHUNKY(
        id = "collar_dorado_chunky",
        label = "Collar dorado chunky",
        description = "Cadena gruesa dorada de eslabones brillantes.",
        slot = BoutiqueSlot.JEWELRY,
        cost = 4,
        swatchColor = Color(0xFFE3B23C),
        icon = Icons.Rounded.Diamond,
    ),
    AROS_DORADOS_CHUNKY(
        id = "aros_dorados_chunky",
        label = "Aros dorados chunky",
        description = "Argollas doradas anchas con brillo cálido.",
        slot = BoutiqueSlot.JEWELRY,
        cost = 3,
        swatchColor = Color(0xFFE9BA46),
        icon = Icons.Rounded.Diamond,
    );

    companion object {
        fun fromId(id: String?): BoutiqueItem? =
            entries.firstOrNull { it.id == id }
    }
}

enum class OutingFoodItem(
    val id: String,
    val place: PaseoPlace,
    val label: String,
    val detail: String,
    val cost: Int,
    val xpGain: Int,
    val hungerGain: Int,
    val happinessGain: Int,
    val speechLine: String,
    val icon: ImageVector,
) {
    // Cafetería Argentina
    MATE(
        id = "mate",
        place = PaseoPlace.CAFE,
        label = "Matecito",
        detail = "Calentito, con bombilla y yerba suave.",
        cost = 1,
        xpGain = 16,
        hungerGain = 18,
        happinessGain = 24,
        speechLine = "¡Qué rico matecito con bombilla!",
        icon = Icons.Rounded.EmojiFoodBeverage,
    ),
    EMPANADAS(
        id = "empanadas",
        place = PaseoPlace.CAFE,
        label = "Empanadas",
        detail = "Doraditas y recién salidas del horno.",
        cost = 2,
        xpGain = 28,
        hungerGain = 36,
        happinessGain = 24,
        speechLine = "¡Esas empanaditas están buenísimas!",
        icon = Icons.Rounded.BakeryDining,
    ),
    SANGUCHITOS(
        id = "sanguchitos",
        place = PaseoPlace.CAFE,
        label = "Sánguchitos de miga",
        detail = "Triples bien esponjosos de jamón y queso.",
        cost = 2,
        xpGain = 26,
        hungerGain = 34,
        happinessGain = 22,
        speechLine = "¡Amo los sánguchitos de miga!",
        icon = Icons.Rounded.LunchDining,
    ),
    MEDIALUNAS(
        id = "medialunas",
        place = PaseoPlace.CAFE,
        label = "Medialunas",
        detail = "De manteca, tibias y con almíbar.",
        cost = 1,
        xpGain = 18,
        hungerGain = 22,
        happinessGain = 20,
        speechLine = "¡Medialunitas calentitas!",
        icon = Icons.Rounded.BakeryDining,
    ),
    CHOCOTORTA(
        id = "chocotorta",
        place = PaseoPlace.CAFE,
        label = "Chocotorta",
        detail = "Capas de chocolinas y dulce de leche.",
        cost = 2,
        xpGain = 30,
        hungerGain = 28,
        happinessGain = 32,
        speechLine = "¡Chocotorta! Qué delicia.",
        icon = Icons.Rounded.Cake,
    ),
    ALFAJOR(
        id = "alfajor",
        place = PaseoPlace.CAFE,
        label = "Alfajor de maicena",
        detail = "Relleno de dulce de leche y coquito.",
        cost = 1,
        xpGain = 16,
        hungerGain = 20,
        happinessGain = 22,
        speechLine = "¡Llenito de dulce de leche!",
        icon = Icons.Rounded.Cake,
    ),

    // Restaurante
    MILANESA(
        id = "milanesa",
        place = PaseoPlace.RESTAURANTE,
        label = "Milanesa con puré",
        detail = "Crocante por fuera, puré cremoso al lado.",
        cost = 3,
        xpGain = 45,
        hungerGain = 55,
        happinessGain = 30,
        speechLine = "¡Milanesa con puré, mi favorita!",
        icon = Icons.Rounded.DinnerDining,
    ),
    NOQUIS(
        id = "noquis",
        place = PaseoPlace.RESTAURANTE,
        label = "Ñoquis con salsa",
        detail = "Suavecitos con tuco casero y quesito.",
        cost = 3,
        xpGain = 42,
        hungerGain = 50,
        happinessGain = 28,
        speechLine = "¡Qué ricos ñoquis calentitos!",
        icon = Icons.Rounded.SetMeal,
    ),
    PIZZA(
        id = "pizza",
        place = PaseoPlace.RESTAURANTE,
        label = "Pizza a la piedra",
        detail = "Muzzarella derretida y aceitunas verdes.",
        cost = 3,
        xpGain = 44,
        hungerGain = 52,
        happinessGain = 30,
        speechLine = "¡Pizza calentita para compartir!",
        icon = Icons.Rounded.LocalPizza,
    ),
    PASTA(
        id = "pasta",
        place = PaseoPlace.RESTAURANTE,
        label = "Pasta al pesto",
        detail = "Tallarines frescos con albahaca aromática.",
        cost = 2,
        xpGain = 32,
        hungerGain = 40,
        happinessGain = 24,
        speechLine = "¡Qué deliciosa pasta!",
        icon = Icons.Rounded.DinnerDining,
    ),
    HELADO_DDL(
        id = "helado_ddl",
        place = PaseoPlace.RESTAURANTE,
        label = "Helado de dulce de leche",
        detail = "Dos bochas cremosas de postre.",
        cost = 2,
        xpGain = 28,
        hungerGain = 24,
        happinessGain = 36,
        speechLine = "¡Helado de dulce de leche!",
        icon = Icons.Rounded.Icecream,
    );

    companion object {
        fun forPlace(place: PaseoPlace): List<OutingFoodItem> =
            entries.filter { it.place == place }
    }
}

data class PetStyleState(
    val furColorId: String = FurColorOption.LILA_PASTEL.id,
    val unlockedFurIds: Set<String> = setOf(FurColorOption.LILA_PASTEL.id),
    val ownedItemIds: Set<String> = emptySet(),
    val equippedHatId: String? = null,
    val equippedClothingId: String? = null,
    val equippedGlassesId: String? = null,
    val equippedJewelryIds: Set<String> = emptySet(),
) {
    val furColor: FurColorOption get() = FurColorOption.fromId(furColorId)

    fun isEquipped(item: BoutiqueItem): Boolean = when (item.slot) {
        BoutiqueSlot.HAT -> equippedHatId == item.id
        BoutiqueSlot.CLOTHING -> equippedClothingId == item.id
        BoutiqueSlot.GLASSES -> equippedGlassesId == item.id
        BoutiqueSlot.JEWELRY -> item.id in equippedJewelryIds
    }
}
