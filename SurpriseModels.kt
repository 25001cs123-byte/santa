package com.example.model

import androidx.annotation.StringRes
import com.example.R

enum class SurpriseScene(val index: Int) {
    ARRIVAL(0),
    DELIVERY(1),
    GARDEN(2),
    FINAL_DELIVERY(3),
    ENDING(4),
}

enum class GardenItem(
    val id: String,
    @param:StringRes val messageRes: Int,
    @param:StringRes val contentDescRes: Int,
    val label: String,
    val emoji: String,
) {
    STAR(
        id = "star",
        messageRes = R.string.scene3_msg_star,
        contentDescRes = R.string.cd_garden_star,
        label = "Glowing Star",
        emoji = "⭐",
    ),
    MOON(
        id = "moon",
        messageRes = R.string.scene3_msg_moon,
        contentDescRes = R.string.cd_garden_moon,
        label = "Crescent Moon",
        emoji = "🌙",
    ),
    FLOWER(
        id = "flower",
        messageRes = R.string.scene3_msg_flower,
        contentDescRes = R.string.cd_garden_flower,
        label = "Winter Flower",
        emoji = "🌷",
    ),
    TREE(
        id = "tree",
        messageRes = R.string.scene3_msg_tree,
        contentDescRes = R.string.cd_garden_tree,
        label = "Snowy Tree",
        emoji = "🎄",
    ),
    GIFT(
        id = "gift",
        messageRes = R.string.scene3_msg_gift,
        contentDescRes = R.string.cd_garden_gift,
        label = "Tiny Gift",
        emoji = "🎁",
    ),
}

enum class UnwrapPhase {
    WRAPPED,
    UNTYING,
    BURSTING,
}

enum class FinalDeliveryPhase {
    WAITING_TO_OPEN,
    HEART_REVEALED,
    SANTA_LEAVING,
}

data class SurpriseUiState(
    val currentScene: SurpriseScene = SurpriseScene.ARRIVAL,
    val isMuted: Boolean = false,
    val doorbellRung: Boolean = false,
    val unwrapPhase: UnwrapPhase = UnwrapPhase.WRAPPED,
    val discoveredGardenItems: Set<GardenItem> = emptySet(),
    val activeGardenItem: GardenItem? = null,
    val finalDeliveryPhase: FinalDeliveryPhase = FinalDeliveryPhase.WAITING_TO_OPEN,
    val burstTriggerId: Int = 0,
)
