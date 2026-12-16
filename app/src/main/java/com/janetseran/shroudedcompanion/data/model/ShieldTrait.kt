package com.janetseran.shroudedcompanion.data.model

data class ShieldTrait(
    val id: String,
    val name: String,
    val description: String,
    val category: ArmorTraitCategory,
    val allowMultiple: Boolean = false,
    val applicableSizes: List<ShieldSize> = listOf(ShieldSize.SMALL, ShieldSize.MEDIUM, ShieldSize.LARGE),
    val shieldValueModifier: Int = 0,
    val agile: Boolean = false,
    val elementalDrPoolModifier: Int = 0,
    val elementalDrByTier: Boolean = false,
    val weightModifier: Int = 0,
    val runeCapacityModifier: Int = 0,
    val batterySlotIncrease: Int = 0,
    val batterySizeIncrease: Int = 0,
    val cvModifier: Int = 0,
    val dcModifier: Int = 0,
    val craftCostModifier: Double = 0.0,
    val buyCostModifier: Double = 0.0
)
