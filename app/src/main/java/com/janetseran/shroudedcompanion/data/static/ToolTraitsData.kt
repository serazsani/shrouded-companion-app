package com.janetseran.shroudedcompanion.data.static

import com.janetseran.shroudedcompanion.data.model.ToolTrait
import com.janetseran.shroudedcompanion.data.model.WeaponTraitCategory

object ToolTraitsData {

    val ALL_TOOL_TRAITS: List<ToolTrait> = listOf(
        ToolTrait(
            id = "tool_additional_skill",
            name = "Multipurpose",
            description = "Can be used for 1 additional skill.",
            category = WeaponTraitCategory.STANDARD,
            allowMultiple = true,
            allowsExtraSkill = true,
            dcModifier = 5,
            cvModifier = 50,
            craftCostModifier = 0.20,
            buyCostModifier = 0.20
        ),
        ToolTrait(
            id = "tool_fixing",
            name = "Fixing",
            description = "Gain 2 Advantages on repair checks.",
            allowMultiple = true,
            category = WeaponTraitCategory.STANDARD,
            dcModifier = 3,
            cvModifier = 25,
            craftCostModifier = 0.10,
            buyCostModifier = 0.10
        ),
        ToolTrait(
            id = "tool_power_storage",
            name = "Power Storage",
            description = "Toolkit and general use tool can house a Large battery. Workshop can house an Industrial battery.",
            allowMultiple = true,
            category = WeaponTraitCategory.STANDARD,
            dcModifier = 3,
            cvModifier = 25,
            craftCostModifier = 0.1,
            buyCostModifier = 0.1
        ),
        ToolTrait(
            id = "tool_enchanted",
            name = "Enchanted",
            description = "Allows adding 1 Rune effect. See rulebook for enchantment effects.",
            category = WeaponTraitCategory.STANDARD,
            allowMultiple = true,
            dcModifier = 2,
            cvModifier = 25,
            craftCostModifier = 0.1,
            buyCostModifier = 0.1
        ),
        ToolTrait(
            id = "tool_artisanal",
            name = "Artisanal",
            description = "-1 base DC per tier of crafted item, up to -5 on Top Tier. Only applies to items created by the Craft skill.",
            category = WeaponTraitCategory.MASTERWORK,
            dcModifier = 5,
            cvModifier = 100,
            craftCostModifier = 0.25,
            buyCostModifier = 0.25
        ),
        ToolTrait(
            id = "tool_modular",
            name = "Modular",
            description = "Requires at least 1 Enchantment. Rune effect(s) can be swapped out. The runes are stored on slabs, which can be kept for later use.",
            category = WeaponTraitCategory.MASTERWORK,
            dcModifier = 3,
            cvModifier = 50,
            craftCostModifier = 0.1,
            buyCostModifier = 0.1
        ),
        ToolTrait(
            id = "tool_secure",
            name = "Secure",
            description = "Tool can only be accessed and used with an Advanced security key.",
            category = WeaponTraitCategory.MASTERWORK,
            dcModifier = 3,
            cvModifier = 50,
            craftCostModifier = 0.1,
            buyCostModifier = 0.1
        )
    )
}
