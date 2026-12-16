package com.janetseran.shroudedcompanion

import com.janetseran.shroudedcompanion.data.model.AttributeKey
import com.janetseran.shroudedcompanion.data.model.CharacterAttributes
import com.janetseran.shroudedcompanion.data.model.CharacterBackground
import com.janetseran.shroudedcompanion.data.model.CharacterMoney
import com.janetseran.shroudedcompanion.data.model.CharacterProfile
import com.janetseran.shroudedcompanion.data.model.CharacterSkillState
import com.janetseran.shroudedcompanion.data.model.CharacterSkills
import com.janetseran.shroudedcompanion.data.model.HybridizationScale
import com.janetseran.shroudedcompanion.data.model.SkillPointCalculator
import com.janetseran.shroudedcompanion.data.repository.SkillsRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CharacterImportTest {

    @Test
    fun testImportCharacterWithNonStandardAttributePoints() {
        val rawLevels = CharacterAttributes.defaultRawLevels().toMutableMap()
        rawLevels[AttributeKey.STR] = 10
        rawLevels[AttributeKey.AGI] = 10
        rawLevels[AttributeKey.VIT] = 10
        rawLevels[AttributeKey.INT] = 10

        val attributes = CharacterAttributes(rawLevels = rawLevels)
        val totalSpent = attributes.getTotalPointsSpent()

        // Spent points exceed or differ from standard 50 points
        assertTrue(totalSpent > 0)

        // Attribute limits (1-13) apply with species trait
        val muscleScale = HybridizationScale.PURE_HUMAN
        val strBase = attributes.getFinalBaseValue(AttributeKey.STR, muscleScale)
        val agiBase = attributes.getFinalBaseValue(AttributeKey.AGI, muscleScale)

        assertEquals(9, strBase) // 10 - 1
        assertEquals(12, agiBase) // 10 + 2
        assertTrue(strBase in 1..13)
        assertTrue(agiBase in 1..13)
    }

    @Test
    fun testImportCharacterExceedingSkillPointPools() {
        val attributes = CharacterAttributes()
        val background = CharacterBackground()

        val map = mutableMapOf<String, CharacterSkillState>()
        val skillsList = SkillsRepository.ALL_SKILLS.take(5)
        for (skill in skillsList) {
            map[skill.id] = CharacterSkillState(skillId = skill.id, isSelected = true, level = 10)
        }

        val skills = CharacterSkills(skillsMap = map)

        val poolStatus = SkillPointCalculator.calculatePools(skills, attributes, background)

        // High level skills exceed standard general pool budget (40)
        assertTrue(poolStatus.isOverBudget)

        // Character profile can be created and stored normally
        val firstSkillId = skillsList.first().id
        val profile = CharacterProfile(
            name = "Imported Hero",
            background = background,
            attributes = attributes,
            skills = skills,
            money = CharacterMoney(cash = 500)
        )

        assertEquals("Imported Hero", profile.name)
        assertEquals(10, profile.skills.getSkillState(firstSkillId).level)
    }
}
