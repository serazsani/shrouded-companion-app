package com.janetseran.shroudedcompanion

import com.janetseran.shroudedcompanion.data.model.CraftingProjectType
import com.janetseran.shroudedcompanion.data.repository.PoisonEffectType
import com.janetseran.shroudedcompanion.data.repository.PotionRepository
import org.junit.Assert.assertEquals
import org.junit.Test

class PotionTest {

    @Test
    fun testSpellEmulationPotionStats() {
        // Total SV = 50, SV Per Potency = 10, Skill Difficulty = 1.0, Duration Inc = 0, Potency = 4, Resist Bonus = 2
        // Default Crafter INT = 5, Potions = 5 -> Base Resist = 5 + 5 + 4 + 2 = 16
        // Prep Cost = ceil((50 / 10 * 1.0) + 5*2) = 15
        // Buy Cost = 2 * 15 + 5*0 = 30
        // Prep DC = 5 + 10 + 0 + 2 = 17
        // Prep CV = 50 + 5*2 = 60
        // Distill DC = 5 + 10 + 4 = 19
        // Distill CV = ceil(50 / 25 * 1.0) = 2
        // Base Volume = max(1.0, ceil(4 / 2.0)) = 2.0 oz
        val stats = PotionRepository.calculateSpellEmulationStats(
            totalSv = 50,
            svPerPotency = 10,
            skillDifficulty = 1.0,
            durationIncrement = 0,
            potency = 4,
            resistanceDcBonus = 2,
            crafterInt = 5,
            crafterPotionsSkill = 5
        )

        assertEquals(17, stats.prepDc)
        assertEquals(60, stats.prepCvPerPortion)
        assertEquals(15, stats.prepCraftCostPerPortion)
        assertEquals(30, stats.buyCostPerPortion)
        assertEquals(19, stats.distillDc)
        assertEquals(2, stats.distillCvPerPortion)
        assertEquals(2.0, stats.volumePerPortionOz, 0.01)
        assertEquals("16", stats.resistanceDcDisplay)
    }

    @Test
    fun testMedicineTraitEffect() {
        // Medicine trait: fixed volume = 1 oz, Prep DC += svPerPotency (10), Distill DC += potency (4), CVs * 2
        val medicineTrait = PotionRepository.ALL_POTION_TRAITS.first { it.isMedicine }

        val stats = PotionRepository.calculateSpellEmulationStats(
            totalSv = 50,
            svPerPotency = 10,
            skillDifficulty = 1.0,
            durationIncrement = 0,
            potency = 4,
            resistanceDcBonus = 2,
            crafterInt = 5,
            crafterPotionsSkill = 5,
            selectedTraits = listOf(medicineTrait)
        )

        // Prep DC = 17 + 10 = 27
        assertEquals(27, stats.prepDc)
        // Distill DC = 19 + 4 = 23
        assertEquals(23, stats.distillDc)
        // Prep CV = 60 * 2 = 120
        assertEquals(120, stats.prepCvPerPortion)
        // Distill CV = 2 * 2 = 4
        assertEquals(4, stats.distillCvPerPortion)
        // Volume = 1.0 oz (fixed)
        assertEquals(1.0, stats.volumePerPortionOz, 0.01)
        // Buy Cost = 2 * 15 + 5*1 = 35
        assertEquals(35, stats.buyCostPerPortion)
    }

    @Test
    fun testHarmacistPerk() {
        // Harmacist allows resist DC bonus up to 20 and resist DC bonus no longer adds to prep/distill CVs
        val stats = PotionRepository.calculatePoisonStats(
            potency = 5,
            poisonEffect = PoisonEffectType.REDUCE_ATTRIBUTE_LEVEL_PER_POTENCY,
            targetName = "Agility",
            resistanceDcBonus = 15, // > 10, unlocked by Harmacist
            crafterInt = 5,
            crafterPotionsSkill = 5,
            hasHarmacist = true
        )

        // Resist DC = 5 + 5 + 5 + 15 = 30
        assertEquals("30", stats.resistanceDcDisplay)
        // Prep DC = 5 + 10 + 5 + 15 = 35
        assertEquals(35, stats.prepDc)
        // Prep CV = 5 * 10 (no +5*bonus) = 50
        assertEquals(50, stats.prepCvPerPortion)
        // Distill CV = 2 * 50 = 100
        assertEquals(100, stats.distillCvPerPortion)
    }

    @Test
    fun testPotentPerkOnPoison() {
        // Potency = 6. With Potent perk, effective potency = 6 + 6/3 = 8.
        // Poison Value = 10 (Reduce Attribute Level).
        // Raw volume uses base potency 6: ceil((10 + 6) / 4.0) = 4 oz.
        val stats = PotionRepository.calculatePoisonStats(
            potency = 6,
            poisonEffect = PoisonEffectType.REDUCE_ATTRIBUTE_LEVEL_PER_POTENCY,
            targetName = "Strength",
            resistanceDcBonus = 1,
            crafterInt = 5,
            crafterPotionsSkill = 5,
            hasPotent = true
        )

        // Resist DC = 5 + 5 + 8 + 1 = 19
        assertEquals("19", stats.resistanceDcDisplay)
        // Prep DC = 5 + 10 + 8 + 1 = 24
        assertEquals(24, stats.prepDc)
        // Volume remains 4 oz
        assertEquals(4.0, stats.volumePerPortionOz, 0.01)
        assertEquals("Reduces effective level of Strength by 8. (Potent Perk: Effective Potency 8)", stats.effectDescription)
    }

    @Test
    fun testAlcoholStatsAndBuyCost() {
        // Taste = 5, alcoholPerOz = 1.0, portionSize = 6 oz
        // Prep Cost = (25 * 1.0) * 6 = 150
        // Buy Cost = 2 * 150 + 0 = 300
        val stats = PotionRepository.calculateAlcoholStats(
            taste = 5,
            alcoholPerOz = 1.0,
            portionSizeOz = 6.0
        )

        assertEquals(15, stats.prepDc)
        assertEquals(300, stats.prepCvPerPortion)
        assertEquals(150, stats.prepCraftCostPerPortion)
        assertEquals(300, stats.buyCostPerPortion)
        assertEquals(6.0, stats.volumePerPortionOz, 0.01)
        assertEquals("6 ounces of a decent tasting drink.", stats.effectDescription)
    }

    @Test
    fun testPotionProjectTypeEnum() {
        assertEquals("Potion: Preparation", CraftingProjectType.POTION_PREPARATION.displayName)
        assertEquals("Potion: Distillation", CraftingProjectType.POTION_DISTILLATION.displayName)
    }
}
