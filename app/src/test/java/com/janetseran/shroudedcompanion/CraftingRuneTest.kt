package com.janetseran.shroudedcompanion

import com.janetseran.shroudedcompanion.data.model.CraftingProject
import com.janetseran.shroudedcompanion.data.model.CraftingProjectType
import com.janetseran.shroudedcompanion.data.model.MagicObject
import com.janetseran.shroudedcompanion.data.model.MagicType
import com.janetseran.shroudedcompanion.data.model.RuneType
import com.janetseran.shroudedcompanion.ui.screens.createProjectFromRune
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CraftingRuneTest {

    @Test
    fun testCraftingProjectWithRune() {
        val magicObj = MagicObject(
            name = "Rune of Fire",
            type = MagicType.RUNE,
            runeType = RuneType.SINGLE_USE,
            associatedSkillId = "heat",
            frameId = "frame_heat_bolt",
            glyphId = "glyph_heat_bolt",
            potency = 2,
            sv = 15,
            dc = 12,
            cv = 60
        )

        val project = CraftingProject(
            name = "Create Rune: Rune of Fire",
            itemName = magicObj.name,
            projectType = CraftingProjectType.CREATION,
            skillId = "craft_magic",
            dc = 12,
            cv = 60,
            craftCost = 20,
            description = "Test Rune Creation",
            progress = 60,
            associatedMagicObject = magicObj
        )

        assertTrue(project.isCompleted)
        assertNotNull(project.associatedMagicObject)
        assertEquals("Rune of Fire", project.associatedMagicObject?.name)
        assertEquals(MagicType.RUNE, project.associatedMagicObject?.type)
        assertEquals(RuneType.SINGLE_USE, project.associatedMagicObject?.runeType)
    }

    @Test
    fun testCreateProjectFromRuneAttachesMagicObject() {
        val magicObj = MagicObject(
            name = "Rune of Shielding",
            type = MagicType.RUNE,
            runeType = RuneType.PERMANENT,
            associatedSkillId = "kinetic",
            frameId = "frame_barrier",
            glyphId = "glyph_barrier",
            sv = 20,
            dc = 14,
            cv = 70
        )

        val project = createProjectFromRune(magicObj)

        assertEquals("Create Rune: Rune of Shielding", project.name)
        assertEquals(CraftingProjectType.CREATION, project.projectType)
        assertNotNull(project.associatedMagicObject)
        assertEquals("Rune of Shielding", project.associatedMagicObject?.name)
    }
}
