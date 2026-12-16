package com.janetseran.shroudedcompanion

import com.janetseran.shroudedcompanion.data.model.InventoryItem
import com.janetseran.shroudedcompanion.data.model.ItemCategory
import com.janetseran.shroudedcompanion.data.model.MagicObject
import com.janetseran.shroudedcompanion.data.model.MagicType
import com.janetseran.shroudedcompanion.data.model.WeaponSize
import com.janetseran.shroudedcompanion.data.model.WeaponTrait
import com.janetseran.shroudedcompanion.data.model.WeaponTraitCategory
import com.janetseran.shroudedcompanion.data.model.WeaponType
import com.janetseran.shroudedcompanion.data.repository.WeaponsRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class BallisticWeaponTest {

    private val overchargedTrait = WeaponsRepository.ALL_WEAPON_TRAITS.find { it.id == "trait_overcharged" }!!
    private val efficientTrait = WeaponsRepository.ALL_WEAPON_TRAITS.find { it.id == "trait_efficient" }!!

    @Test
    fun testBaseBallisticMpCostBySize() {
        // One-Handed base = 2
        assertEquals(2, WeaponsRepository.calculateBallisticMpCost(WeaponSize.ONE_HANDED, emptyList()))
        // Two-Handed base = 3
        assertEquals(3, WeaponsRepository.calculateBallisticMpCost(WeaponSize.TWO_HANDED, emptyList()))
        // Heavy base = 5
        assertEquals(5, WeaponsRepository.calculateBallisticMpCost(WeaponSize.HEAVY, emptyList()))
    }

    @Test
    fun testOverchargedTraitIncreasesMpCost() {
        // One-Handed (base 2) + 1x Overcharged (+100%) = 4
        assertEquals(4, WeaponsRepository.calculateBallisticMpCost(WeaponSize.ONE_HANDED, listOf(overchargedTrait)))

        // Two-Handed (base 3) + 1x Overcharged (+100%) = 6
        assertEquals(6, WeaponsRepository.calculateBallisticMpCost(WeaponSize.TWO_HANDED, listOf(overchargedTrait)))

        // Heavy (base 5) + 1x Overcharged (+100%) = 10
        assertEquals(10, WeaponsRepository.calculateBallisticMpCost(WeaponSize.HEAVY, listOf(overchargedTrait)))

        // Two-Handed (base 3) + 2x Overcharged (+200%) = 9
        assertEquals(9, WeaponsRepository.calculateBallisticMpCost(WeaponSize.TWO_HANDED, listOf(overchargedTrait, overchargedTrait)))
    }

    @Test
    fun testEfficientTraitDecreasesMpCost() {
        // One-Handed (base 2) + Efficient (-50%) = 1
        assertEquals(1, WeaponsRepository.calculateBallisticMpCost(WeaponSize.ONE_HANDED, listOf(efficientTrait)))

        // Two-Handed (base 3) + Efficient (-50%) = ceil(1.5) = 2
        assertEquals(2, WeaponsRepository.calculateBallisticMpCost(WeaponSize.TWO_HANDED, listOf(efficientTrait)))

        // Heavy (base 5) + Efficient (-50%) = ceil(2.5) = 3
        assertEquals(3, WeaponsRepository.calculateBallisticMpCost(WeaponSize.HEAVY, listOf(efficientTrait)))
    }

    @Test
    fun testCombinedOverchargedAndEfficientTraits() {
        // One-Handed (base 2) + Overcharged (+100%) + Efficient (-50%) -> 2 * 2.0 * 0.5 = 2
        assertEquals(2, WeaponsRepository.calculateBallisticMpCost(WeaponSize.ONE_HANDED, listOf(overchargedTrait, efficientTrait)))

        // Heavy (base 5) + Overcharged (+100%) + Efficient (-50%) -> 5 * 2.0 * 0.5 = 5
        assertEquals(5, WeaponsRepository.calculateBallisticMpCost(WeaponSize.HEAVY, listOf(overchargedTrait, efficientTrait)))
    }

    @Test
    fun testBallisticMockRuneGeneration() {
        val ballisticItem = InventoryItem(
            id = "test_ballistic_1",
            name = "Ballistic Pistol",
            category = ItemCategory.WEAPONS,
            weaponType = WeaponType.BALLISTIC,
            weaponSize = WeaponSize.ONE_HANDED,
            selectedTraitIds = listOf("trait_overcharged")
        )

        val mockRune = WeaponsRepository.getBallisticMockRune(ballisticItem)
        assertNotNull(mockRune)
        assertEquals("ballistic_mock_rune_test_ballistic_1", mockRune!!.id)
        assertEquals("Accelerator", mockRune.name)
        assertEquals(4, mockRune.mpCost)

        val meleeItem = InventoryItem(
            id = "test_melee_1",
            name = "Longsword",
            category = ItemCategory.WEAPONS,
            weaponType = WeaponType.MELEE,
            weaponSize = WeaponSize.ONE_HANDED
        )
        assertNull(WeaponsRepository.getBallisticMockRune(meleeItem))
    }

    @Test
    fun testGetInstalledRunesIncludesMockRuneForBallistic() {
        val ballisticItem = InventoryItem(
            id = "test_ballistic_2",
            name = "Ballistic Rifle",
            category = ItemCategory.WEAPONS,
            weaponType = WeaponType.BALLISTIC,
            weaponSize = WeaponSize.TWO_HANDED
        )

        val runes = WeaponsRepository.getInstalledRunes(ballisticItem, emptyList())
        assertEquals(1, runes.size)
        assertEquals("Accelerator", runes[0].name)
        assertEquals(3, runes[0].mpCost)
    }
}
