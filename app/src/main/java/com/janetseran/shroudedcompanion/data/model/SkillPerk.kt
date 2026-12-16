package com.janetseran.shroudedcompanion.data.model

data class SkillPerk(
    val id: String,
    val name: String,
    val description: String,
    val moneyModifier: Double = 1.0,
    val isPreludeOnly: Boolean = false,
    val levelRequired: Int = 5
)
