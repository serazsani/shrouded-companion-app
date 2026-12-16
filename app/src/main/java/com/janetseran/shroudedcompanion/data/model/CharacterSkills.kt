package com.janetseran.shroudedcompanion.data.model

data class CharacterSkills(
    val skillsMap: Map<String, CharacterSkillState> = emptyMap(),
    val generalXp: Int = 0
) {
    companion object {
        const val MAX_SELECTED_SKILLS_CREATION = 22
    }

    fun getSkillState(skillId: String): CharacterSkillState {
        return skillsMap[skillId] ?: CharacterSkillState(skillId = skillId)
    }

    fun getSelectedSkillsCount(): Int {
        return skillsMap.values.count { it.isSelected && it.level >= 1 }
    }

    fun isSkillSelected(skillId: String): Boolean {
        return skillsMap[skillId]?.isSelected == true && (skillsMap[skillId]?.level ?: 0) >= 1
    }
}
