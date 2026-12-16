package com.janetseran.shroudedcompanion.data.model

data class ArmorTrait(
    val id: String,
    val name: String,
    val description: String,
    val category: ArmorTraitCategory,
    val applicableToSoft: Boolean = true,
    val applicableToHard: Boolean = true,
    val allowMultiple: Boolean = false,
    val physicalDrModifier: Int = 0,
    val physicalDrByTier: Boolean = false,
    val elementalDrPoolModifier: Int = 0,
    val universalConversion: Int = 0, //0: no conversion; 1: tier-based; 2: half of physical to uni
    val weightModifier: Double = 0.0,
    val runeCapacityModifier: Int = 0,
    val batterySlotIncrease: Int = 0,
    val batterySizeIncrease: Int = 0,
    val carryModifier: Int = 0,
    val cvModifier: Int = 0,
    val dcModifier: Int = 0,
    val craftCostModifier: Double = 0.0,
    val buyCostModifier: Double = 0.0
)
