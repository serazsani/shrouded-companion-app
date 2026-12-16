package com.janetseran.shroudedcompanion.data.model

object SkillDifficultyModifiers {

    fun isEligibleScience5bTarget(skill: SkillDefinition): Boolean {
        if (skill.id == "science") return false
        val isKnowledge = skill.category == SkillCategory.KNOWLEDGE
        val isScientificMagic = skill.category == SkillCategory.MAGIC && !skill.id.startsWith("sc")
        return isKnowledge || isScientificMagic
    }

    /**
     * Calculates difficulty modifier for a skill based on the Light/Shadow Magic species trait scale.
     */
    fun calculateTraitDifficultyModifier(
        skill: SkillDefinition,
        lightShadowMagicScale: HybridizationScale
    ): Double {
        return when (skill.id) {
            "light" -> {
                when (lightShadowMagicScale) {
                    HybridizationScale.PURE_HUMAN -> 0.0
                    HybridizationScale.MOSTLY_HUMAN -> 0.2
                    HybridizationScale.PURE_GRAY -> 0.5
                    HybridizationScale.MOSTLY_SHADE -> 0.7
                    HybridizationScale.PURE_SHADE -> 98.0
                }
            }
            "shadow" -> {
                when (lightShadowMagicScale) {
                    HybridizationScale.PURE_HUMAN -> 0.0
                    HybridizationScale.MOSTLY_HUMAN -> -0.2
                    HybridizationScale.PURE_GRAY -> -0.5
                    HybridizationScale.MOSTLY_SHADE -> -0.7
                    HybridizationScale.PURE_SHADE -> -1.0
                }
            }
            else -> 0.0
        }
    }

    /**
     * Calculates difficulty modifier for a skill based on active perks selected across all skills.
     */
    fun calculatePerkDifficultyModifier(
        skill: SkillDefinition,
        characterSkills: CharacterSkills
    ): Double {
        var modifier = 0.0

        // Science 5b Perk ("Specialized"): reduces difficulty of selected Knowledge (non-Science) or non-sc_ Magic skill by 0.5
        val scienceState = characterSkills.getSkillState("science")
        if (scienceState.selectedPerkIds.contains("science5b") && scienceState.science5bTargetSkillId == skill.id) {
            if (isEligibleScience5bTarget(skill)) {
                modifier -= 0.5
            }
        }

        return modifier
    }

    /**
     * Computes final effective difficulty for a skill.
     */
    fun getEffectiveDifficulty(
        skill: SkillDefinition,
        lightShadowMagicScale: HybridizationScale,
        characterSkills: CharacterSkills
    ): Double {
        val traitMod = calculateTraitDifficultyModifier(skill, lightShadowMagicScale)
        val perkMod = calculatePerkDifficultyModifier(skill, characterSkills)
        val finalDiff = skill.baseDifficulty + traitMod + perkMod

        val scienceState = characterSkills.getSkillState("science")
        val isScience5bActive = scienceState.selectedPerkIds.contains("science5b") && scienceState.science5bTargetSkillId == skill.id
        val minAllowed = if (isScience5bActive) 0.5 else 0.5

        return finalDiff.coerceAtLeast(minAllowed)
    }

    /**
     * Overload for backward compatibility / preview where CharacterSkills is constructed from perk set.
     */
    fun getEffectiveDifficulty(
        skill: SkillDefinition,
        lightShadowMagicScale: HybridizationScale,
        allSelectedPerkIds: Set<String>
    ): Double {
        val dummySkillsMap = mutableMapOf<String, CharacterSkillState>()
        if (allSelectedPerkIds.contains("science5b")) {
            dummySkillsMap["science"] = CharacterSkillState("science", isSelected = true, level = 5, selectedPerkIds = setOf("science5b"))
        }
        return getEffectiveDifficulty(skill, lightShadowMagicScale, CharacterSkills(skillsMap = dummySkillsMap))
    }
}
