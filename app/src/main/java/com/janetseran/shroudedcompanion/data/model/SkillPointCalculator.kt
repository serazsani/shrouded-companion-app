package com.janetseran.shroudedcompanion.data.model

import com.janetseran.shroudedcompanion.data.repository.SkillsRepository

data class SkillPointPoolStatus(
    val bodyPoolMax: Int,
    val bodyPoolSpent: Double,
    val mindPoolMax: Int,
    val mindPoolSpent: Double,
    val generalPoolMax: Int = 40,
    val generalPoolSpent: Double
) {
    val bodyPoolRemaining: Double get() = (bodyPoolMax - bodyPoolSpent).coerceAtLeast(0.0)
    val mindPoolRemaining: Double get() = (mindPoolMax - mindPoolSpent).coerceAtLeast(0.0)
    val generalPoolRemaining: Double get() = (generalPoolMax - generalPoolSpent).coerceAtLeast(0.0)
    val isOverBudget: Boolean get() = generalPoolSpent > generalPoolMax
}

object SkillPointCalculator {

    fun calculatePools(
        characterSkills: CharacterSkills,
        characterAttributes: CharacterAttributes,
        characterBackground: CharacterBackground
    ): SkillPointPoolStatus {
        val strVal = characterAttributes.getFinalBaseValue(AttributeKey.STR, characterBackground.muscleComposition)
        val agiVal = characterAttributes.getFinalBaseValue(AttributeKey.AGI, characterBackground.muscleComposition)
        val intVal = characterAttributes.getFinalBaseValue(AttributeKey.INT, characterBackground.muscleComposition)

        val bodyPoolMax = maxOf(strVal, agiVal) * 2
        val mindPoolMax = intVal * 2
        val generalPoolMax = 40

        var bodyPoolRemaining = bodyPoolMax.toDouble()
        var mindPoolRemaining = mindPoolMax.toDouble()
        var generalPoolSpent = 0.0

        var bodyPoolSpentTotal = 0.0
        var mindPoolSpentTotal = 0.0

        val allPerkIds = characterSkills.skillsMap.values.flatMap { it.selectedPerkIds }.toSet()

        for ((skillId, state) in characterSkills.skillsMap) {
            if (!state.isSelected) continue

            val skillDef = SkillsRepository.getSkillById(skillId) ?: continue
            val effDiff = SkillDifficultyModifiers.getEffectiveDifficulty(
                skillDef,
                characterBackground.lightShadowMagic,
                allPerkIds
            )

            val levelCost = state.level * effDiff

            // Prelude perk is free (0 pts). Secondary perks cost 1 pt each.
            val paidPerksCount = if (state.isPreludeSkill && state.preludePerkId != null) {
                state.selectedPerkIds.filter { it != state.preludePerkId }.size
            } else {
                state.selectedPerkIds.size
            }
            val perkCost = paidPerksCount * 1.0

            val totalSkillCost = levelCost + perkCost

            when (skillDef.category) {
                SkillCategory.GENERAL, SkillCategory.COMBAT -> {
                    val fromBody = minOf(totalSkillCost, bodyPoolRemaining)
                    val overflow = totalSkillCost - fromBody

                    bodyPoolRemaining -= fromBody
                    bodyPoolSpentTotal += fromBody
                    generalPoolSpent += overflow
                }

                SkillCategory.KNOWLEDGE, SkillCategory.MAGIC -> {
                    val fromMind = minOf(totalSkillCost, mindPoolRemaining)
                    val overflow = totalSkillCost - fromMind

                    mindPoolRemaining -= fromMind
                    mindPoolSpentTotal += fromMind
                    generalPoolSpent += overflow
                }
            }
        }

        return SkillPointPoolStatus(
            bodyPoolMax = bodyPoolMax,
            bodyPoolSpent = bodyPoolSpentTotal,
            mindPoolMax = mindPoolMax,
            mindPoolSpent = mindPoolSpentTotal,
            generalPoolMax = generalPoolMax,
            generalPoolSpent = generalPoolSpent
        )
    }
}
