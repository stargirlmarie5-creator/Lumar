package com.example.data

import android.content.Context

object PetStylePreferences {
    private const val PREFS_NAME = "lumar_pet_style_prefs"

    private fun key(userId: String, name: String) = "${userId}_$name"

    fun load(context: Context, userId: String): PetStyleState {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val furColorId = prefs.getString(key(userId, "fur_color"), FurColorOption.LILA_PASTEL.id)
            ?: FurColorOption.LILA_PASTEL.id
        val unlockedFurs = prefs.getStringSet(key(userId, "unlocked_furs"), null)
            ?.toSet()
            ?.plus(FurColorOption.LILA_PASTEL.id)
            ?: setOf(FurColorOption.LILA_PASTEL.id)
        val ownedItems = prefs.getStringSet(key(userId, "owned_items"), null)?.toSet() ?: emptySet()
        val equippedHat = prefs.getString(key(userId, "equipped_hat"), null)
        val equippedClothing = prefs.getString(key(userId, "equipped_clothing"), null)
        val equippedGlasses = prefs.getString(key(userId, "equipped_glasses"), null)
        val equippedJewelry = prefs.getStringSet(key(userId, "equipped_jewelry"), null)?.toSet() ?: emptySet()
        return PetStyleState(
            furColorId = furColorId,
            unlockedFurIds = unlockedFurs,
            ownedItemIds = ownedItems,
            equippedHatId = equippedHat,
            equippedClothingId = equippedClothing,
            equippedGlassesId = equippedGlasses,
            equippedJewelryIds = equippedJewelry,
        )
    }

    fun save(context: Context, userId: String, state: PetStyleState) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(key(userId, "fur_color"), state.furColorId)
            .putStringSet(key(userId, "unlocked_furs"), state.unlockedFurIds.toSet())
            .putStringSet(key(userId, "owned_items"), state.ownedItemIds.toSet())
            .putString(key(userId, "equipped_hat"), state.equippedHatId)
            .putString(key(userId, "equipped_clothing"), state.equippedClothingId)
            .putString(key(userId, "equipped_glasses"), state.equippedGlassesId)
            .putStringSet(key(userId, "equipped_jewelry"), state.equippedJewelryIds.toSet())
            .apply()
    }
}
