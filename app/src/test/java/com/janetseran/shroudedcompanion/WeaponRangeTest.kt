package com.janetseran.shroudedcompanion

import com.janetseran.shroudedcompanion.data.model.MagicObject
import com.janetseran.shroudedcompanion.data.model.MagicType
import com.janetseran.shroudedcompanion.data.model.SpellRange
import com.janetseran.shroudedcompanion.data.model.WeaponType
import com.janetseran.shroudedcompanion.data.repository.WeaponsRepository
import org.junit.Assert.assertEquals
import org.junit.Test

class WeaponRangeTest {

    @Test
    fun testMeleeAndUnarmedWeaponRange() {
        // Melee weapon with 0 range
        assertEquals("Melee", WeaponsRepository.formatWeaponRange(WeaponType.MELEE, 0))
        // Melee weapon with >0 range (e.g. +1 from Reaching trait)
        assertEquals("1 (melee)", WeaponsRepository.formatWeaponRange(WeaponType.MELEE, 1))
        // Unarmed weapon
        assertEquals("Melee", WeaponsRepository.formatWeaponRange(WeaponType.UNARMED, 0))
        assertEquals("2 (melee)", WeaponsRepository.formatWeaponRange(WeaponType.UNARMED, 2))
    }

    @Test
    fun testStandardRangedWeaponRange() {
        // Bow with short range 15
        assertEquals("15/30/45", WeaponsRepository.formatWeaponRange(WeaponType.BOW, 15))
        // Crossbow with short range 10
        assertEquals("10/20/30", WeaponsRepository.formatWeaponRange(WeaponType.CROSSBOW, 10))
        // Dart gun with short range 5
        assertEquals("5/10/15", WeaponsRepository.formatWeaponRange(WeaponType.DART_GUN, 5))
        // Ballistic with short range 20
        assertEquals("20/40/60", WeaponsRepository.formatWeaponRange(WeaponType.BALLISTIC, 20))
    }

    @Test
    fun testMagicAndEnergyWeaponRangeWithoutRunes() {
        assertEquals("None", WeaponsRepository.formatWeaponRange(WeaponType.MAGIC, 10, emptyList()))
        assertEquals("None", WeaponsRepository.formatWeaponRange(WeaponType.ENERGY, 15, emptyList()))
    }

    @Test
    fun testMagicAndEnergyWeaponRangeWithRunes() {
        val shortRune = createDummyRune(SpellRange.SHORT)
        val mediumRune = createDummyRune(SpellRange.MEDIUM)
        val longRune = createDummyRune(SpellRange.LONG)
        val meleeRune = createDummyRune(SpellRange.MELEE)

        // Only SHORT rune attached
        assertEquals("10", WeaponsRepository.formatWeaponRange(WeaponType.MAGIC, 10, listOf(shortRune)))

        // Only MEDIUM rune attached
        assertEquals("10/20", WeaponsRepository.formatWeaponRange(WeaponType.MAGIC, 10, listOf(mediumRune)))

        // Both SHORT and MEDIUM runes attached -> should limit to highest (MEDIUM)
        assertEquals("10/20", WeaponsRepository.formatWeaponRange(WeaponType.MAGIC, 10, listOf(shortRune, mediumRune)))

        // SHORT, MEDIUM, and LONG runes attached -> should limit to highest (LONG)
        assertEquals("10/20/30", WeaponsRepository.formatWeaponRange(WeaponType.ENERGY, 10, listOf(shortRune, mediumRune, longRune)))

        // MELEE rune attached -> should show Melee
        assertEquals("Melee", WeaponsRepository.formatWeaponRange(WeaponType.MAGIC, 10, listOf(meleeRune)))
    }

    private fun createDummyRune(range: SpellRange): MagicObject {
        return MagicObject(
            name = "Test Rune",
            type = MagicType.RUNE,
            associatedSkillId = "sc1",
            frameId = "f1",
            glyphId = "g1",
            range = range
        )
    }
}
