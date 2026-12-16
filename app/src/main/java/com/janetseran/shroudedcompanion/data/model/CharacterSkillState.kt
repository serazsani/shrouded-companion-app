package com.janetseran.shroudedcompanion.data.model

data class CharacterSkillState(
    val skillId: String,
    val isSelected: Boolean = false,
    val level: Int = 0,
    val xp: Int = 0,
    val selectedPerkIds: Set<String> = emptySet(),
    val isPreludeSkill: Boolean = false,
    val preludePerkId: String? = null,
    val science5bTargetSkillId: String? = null
)
