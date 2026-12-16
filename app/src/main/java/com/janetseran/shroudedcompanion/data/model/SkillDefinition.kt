package com.janetseran.shroudedcompanion.data.model

data class SkillDefinition(
    val id: String,
    val name: String,
    val category: SkillCategory,
    val baseDifficulty: Double = 1.0,
    val description: String,
    val associatedAttribute: AttributeKey,
    val moneyModifier: Double = 1.0,
    val level5Perks: List<SkillPerk> = emptyList(),
    val level10Perks: List<SkillPerk> = emptyList()
) {
    val difficultyDisplay: String
        get() = if (baseDifficulty % 1.0 == 0.0) {
            baseDifficulty.toInt().toString()
        } else {
            baseDifficulty.toString()
        }
}
