package com.janetseran.shroudedcompanion.data.model

data class ToolTrait(
    val id: String,
    val name: String,
    val description: String,
    val category: WeaponTraitCategory = WeaponTraitCategory.STANDARD,
    val allowMultiple: Boolean = false,
    val skillBonusModifier: Int = 0,
    val allowsExtraSkill: Boolean = false,
    val cvModifier: Int = 0,
    val dcModifier: Int = 0,
    val craftCostModifier: Double = 0.0,
    val buyCostModifier: Double = 0.0
)
