package com.janetseran.shroudedcompanion.data.model

data class WeaponTrait(
    val id: String,
    val name: String,
    val description: String,
    val category: WeaponTraitCategory,
    val associatedTypes: List<WeaponType> = emptyList(),
    val allowMultiple: Boolean = false,
    val weightModifier: Int = 0,
    val damageModifier: Int = 0,
    val damagePercentModifier: Double = 0.0,
    val rangeModifier: Int = 0,
    val rangePercentModifier: Double = 0.0,
    val runeCapacityModifier: Int = 0,
    val batterySlotIncrease: Int = 0,
    val batterySizeIncrease: Int = 0,
    val mpPerShotIncrease: Double = 0.0,
    val mpPerShotDecrease: Double = 0.0,
    val cvModifier: Int = 0,
    val dcModifier: Int = 0,
    val craftCostModifier: Double = 0.0,
    val buyCostModifier: Double = 0.0
)
