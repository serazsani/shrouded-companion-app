package com.example.shroudedcompanion.data.repository

import com.example.shroudedcompanion.data.model.ArmorStats
import com.example.shroudedcompanion.data.model.ArmorTrait
import com.example.shroudedcompanion.data.model.ArmorTraitCategory
import com.example.shroudedcompanion.data.model.ArmorType
import com.example.shroudedcompanion.data.model.BatterySize
import com.example.shroudedcompanion.data.model.CalculatedArmorStats
import com.example.shroudedcompanion.data.model.CalculatedShieldStats
import com.example.shroudedcompanion.data.model.ItemTier
import com.example.shroudedcompanion.data.model.ShieldSize
import com.example.shroudedcompanion.data.model.ShieldStats
import com.example.shroudedcompanion.data.model.ShieldTrait
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max

object ArmorRepository {

    val ALL_ARMOR_TRAITS: List<ArmorTrait> = listOf(
        ArmorTrait(
            id = "armor_insulated",
            name = "Insulated",
            description = "In addition to the base DR, the armor also provides 1 point of a chosen elemental DR.",
            category = ArmorTraitCategory.STANDARD,
            allowMultiple = true,
            elementalDrPoolModifier = 1,
            cvModifier = 25,
            dcModifier = 3,
            craftCostModifier = 0.1,
            buyCostModifier = 0.1
        ),
        ArmorTrait(
            id = "armor_padded",
            name = "Padded",
            description = "The armor provides 1 point of physical DR. If applied multiple times, adds 1 weight per 2 applications.",
            category = ArmorTraitCategory.STANDARD,
            applicableToHard = false,
            allowMultiple = true,
            physicalDrModifier = 1,
            weightModifier = 0.5,
            cvModifier = 25,
            dcModifier = 2,
            craftCostModifier = 0.1,
            buyCostModifier = 0.1
        ),
        ArmorTrait(
            id = "armor_extra_pocket",
            name = "Extra pocket",
            description = "The armor can house one more medium battery.",
            category = ArmorTraitCategory.STANDARD,
            applicableToHard = false,
            allowMultiple = true,
            batterySlotIncrease = 1,
            cvModifier = 25,
            dcModifier = 2,
            craftCostModifier = 0.1,
            buyCostModifier = 0.1
        ),
        ArmorTrait(
            id = "armor_elegant",
            name = "Elegant",
            description = "The armor functions as elegant wear, providing 1 Advantage on Charisma-based checks in formal environments.",
            category = ArmorTraitCategory.STANDARD,
            applicableToHard = false,
            allowMultiple = true,
            cvModifier = 25,
            dcModifier = 2,
            craftCostModifier = 0.1,
            buyCostModifier = 0.1
        ),
        ArmorTrait(
            id = "armor_stealthy",
            name = "Stealthy",
            description = "The armor functions as stealth wear, providing 1 Advantage on all Stealth and Thievery checks.",
            category = ArmorTraitCategory.STANDARD,
            applicableToHard = false,
            allowMultiple = true,
            cvModifier = 25,
            dcModifier = 2,
            craftCostModifier = 0.1,
            buyCostModifier = 0.1
        ),
        ArmorTrait(
            id = "armor_weapon_link",
            name = "Weapon link",
            description = "The armor’s batteries can be used by any weapon carried by the wearer.",
            category = ArmorTraitCategory.STANDARD,
            cvModifier = 25,
            dcModifier = 2,
            craftCostModifier = 0.1,
            buyCostModifier = 0.1
        ),
        ArmorTrait(
            id = "armor_linked",
            name = "Linked",
            description = "The armor can have Essence Bound runes applied to it.",
            category = ArmorTraitCategory.STANDARD,
            cvModifier = 20,
            dcModifier = 3,
            craftCostModifier = 0.2,
            buyCostModifier = 0.2
        ),
        ArmorTrait(
            id = "armor_folded_soft",
            name = "Folded",
            description = "Increases the rune capacity of the armor by 20.",
            category = ArmorTraitCategory.STANDARD,
            applicableToHard = false,
            allowMultiple = true,
            runeCapacityModifier = 20,
            cvModifier = 20,
            dcModifier = 2,
            craftCostModifier = 0.1,
            buyCostModifier = 0.1
        ),
        ArmorTrait(
            id = "armor_comfortable",
            name = "Comfortable",
            description = "The armor increases the wearer’s Carry by 1.",
            category = ArmorTraitCategory.STANDARD,
            applicableToHard = false,
            carryModifier = 1,
            allowMultiple = true,
            cvModifier = 50,
            dcModifier = 3,
            craftCostModifier = 0.15,
            buyCostModifier = 0.15
        ),
        ArmorTrait(
            id = "armor_layered",
            name = "Layered",
            description = "+1 physical DR, +1 weight.",
            category = ArmorTraitCategory.STANDARD,
            applicableToSoft = false,
            allowMultiple = true,
            physicalDrModifier = 1,
            weightModifier = 1.0,
            cvModifier = 50,
            dcModifier = 5,
            craftCostModifier = 0.2,
            buyCostModifier = 0.2
        ),
        ArmorTrait(
            id = "armor_lightweight",
            name = "Lightweight",
            description = "-1 weight.",
            category = ArmorTraitCategory.STANDARD,
            applicableToSoft = false,
            allowMultiple = true,
            weightModifier = -1.0,
            cvModifier = 25,
            dcModifier = 3,
            craftCostModifier = 0.1,
            buyCostModifier = 0.1
        ),
        ArmorTrait(
            id = "armor_extra_battery",
            name = "Extra battery",
            description = "The armor can house one more medium battery.",
            category = ArmorTraitCategory.STANDARD,
            applicableToSoft = false,
            allowMultiple = true,
            batterySlotIncrease = 1,
            cvModifier = 25,
            dcModifier = 2,
            craftCostModifier = 0.1,
            buyCostModifier = 0.1
        ),
        ArmorTrait(
            id = "armor_battery_pack",
            name = "Battery pack",
            description = "The armor can house a large battery instead of the default medium. Can be applied multiple times if combined with the Extra battery trait, each time applying to a different battery.",
            category = ArmorTraitCategory.STANDARD,
            applicableToSoft = false,
            allowMultiple = true,
            batterySizeIncrease = 1,
            cvModifier = 25,
            dcModifier = 2,
            craftCostModifier = 0.1,
            buyCostModifier = 0.1
        ),
        ArmorTrait(
            id = "armor_folded_hard",
            name = "Folded",
            description = "Increases the rune capacity of the armor by 10.",
            category = ArmorTraitCategory.STANDARD,
            applicableToSoft = false,
            allowMultiple = true,
            runeCapacityModifier = 10,
            cvModifier = 20,
            dcModifier = 2,
            craftCostModifier = 0.1,
            buyCostModifier = 0.1
        ),
        ArmorTrait(
            id = "armor_lunamoth_silk",
            name = "Lunamoth silk (material)",
            description = "Rune magic costs and binding requirements are halved. This does not affect the crafting cost of the runes, only the magic energy or binding required to use them.",
            category = ArmorTraitCategory.MASTERWORK,
            applicableToHard = false,
            cvModifier = 200,
            dcModifier = 10,
            craftCostModifier = 1.0,
            buyCostModifier = 1.0
        ),
        ArmorTrait(
            id = "armor_faux_drakeskin",
            name = "Faux drakeskin (material)",
            description = "The armor provides additional Universal DR (applied to all damage except Internal and Psychic) based on category. Decent: 1, Great: 2, Top Tier: 3.",
            category = ArmorTraitCategory.MASTERWORK,
            applicableToHard = false,
            universalConversion = 1,
            cvModifier = 200,
            dcModifier = 10,
            craftCostModifier = 1.0,
            buyCostModifier = 1.0
        ),
        ArmorTrait(
            id = "armor_godweave",
            name = "Godweave (material)",
            description = "All Resistance checks against conditions applied by weapons and magic gain 1 Advantage. Additionally, gain 1 Advantage on all ER rolls.",
            category = ArmorTraitCategory.MASTERWORK,
            applicableToHard = false,
            cvModifier = 200,
            dcModifier = 10,
            craftCostModifier = 1.0,
            buyCostModifier = 1.0
        ),
        ArmorTrait(
            id = "armor_attuned",
            name = "Attuned",
            description = "The armor’s batteries can be used by the wearer as if it was their own magic reserve. Usable MP per round is still limited by the battery’s Binding level.",
            category = ArmorTraitCategory.MASTERWORK,
            applicableToHard = false,
            cvModifier = 50,
            dcModifier = 5,
            craftCostModifier = 0.25,
            buyCostModifier = 0.25
        ),
        ArmorTrait(
            id = "armor_protective",
            name = "Protective",
            description = "The armor provides physical DR based on its tier (Decent: 1, Great: 2, Top Tier: 3) without increasing weight.",
            category = ArmorTraitCategory.MASTERWORK,
            applicableToHard = false,
            physicalDrByTier = true,
            cvModifier = 50,
            dcModifier = 5,
            craftCostModifier = 0.25,
            buyCostModifier = 0.25
        ),
        ArmorTrait(
            id = "armor_moonsilver",
            name = "Moonsilver (material)",
            description = "Rune magic costs and binding requirements are halved. This does not affect the crafting cost of the runes, only the magic energy or binding required to use them. The armor is also considered to have 1 level of the Grounded trait. Weight -1.",
            category = ArmorTraitCategory.MASTERWORK,
            applicableToSoft = false,
            weightModifier = -1.0,
            cvModifier = 200,
            dcModifier = 10,
            craftCostModifier = 1.0,
            buyCostModifier = 1.0
        ),
        ArmorTrait(
            id = "armor_shadesteel",
            name = "Shadesteel (material)",
            description = "Indestructible: the armor cannot gain the Damaged or Broken status. The armor has a permanent, undisruptable Shadow>Absorb glyph with potency equal to tier level and provides Light DR equal to this potency. The armor is also considered to have the Critical Protection trait. Weight +1, physical DR +2.",
            category = ArmorTraitCategory.MASTERWORK,
            applicableToSoft = false,
            physicalDrModifier = 2,
            weightModifier = 1.0,
            cvModifier = 200,
            dcModifier = 10,
            craftCostModifier = 1.0,
            buyCostModifier = 1.0
        ),
        ArmorTrait(
            id = "armor_black_glass",
            name = "Black glass (material)",
            description = "The physical DR of the armor is halved (rounded down), but provides Universal DR instead. The armor is also considered to be Demagnetized. Weight -1.",
            category = ArmorTraitCategory.MASTERWORK,
            applicableToSoft = false,
            universalConversion = 2,
            weightModifier = -1.0,
            cvModifier = 200,
            dcModifier = 10,
            craftCostModifier = 1.0,
            buyCostModifier = 1.0
        ),
        ArmorTrait(
            id = "armor_critical_protection",
            name = "Critical protection",
            description = "The wearer cannot be critically hit.",
            category = ArmorTraitCategory.MASTERWORK,
            applicableToSoft = false,
            cvModifier = 50,
            dcModifier = 5,
            craftCostModifier = 0.25,
            buyCostModifier = 0.25
        ),
        ArmorTrait(
            id = "armor_motorized_joints",
            name = "Motorized joints",
            description = "Reduce Rune capacity by 25 (minimum: 0). While wearing the armor, the wearer’s effective Strength increases by +2. This is a permanent Kinetic magic effect with a coherence of 15. Can be applied multiple times: the effect increases by only 1 for each additional application, while the coherence increases by 2.",
            category = ArmorTraitCategory.MASTERWORK,
            applicableToSoft = false,
            allowMultiple = true,
            runeCapacityModifier = -25,
            cvModifier = 50,
            dcModifier = 3,
            craftCostModifier = 0.2,
            buyCostModifier = 0.2
        ),
        ArmorTrait(
            id = "armor_demagnetized",
            name = "Demagnetized",
            description = "The armor cannot be affected by Attract and Repulse effects.",
            category = ArmorTraitCategory.MASTERWORK,
            applicableToSoft = false,
            cvModifier = 50,
            dcModifier = 5,
            craftCostModifier = 0.25,
            buyCostModifier = 0.25
        ),
        ArmorTrait(
            id = "armor_grounded",
            name = "Grounded",
            description = "Disrupt checks against the runes on the armor have 1 Disadvantage.",
            category = ArmorTraitCategory.MASTERWORK,
            applicableToSoft = false,
            allowMultiple = true,
            cvModifier = 25,
            dcModifier = 3,
            craftCostModifier = 0.2,
            buyCostModifier = 0.2
        ),
        ArmorTrait(
            id = "armor_fancy",
            name = "Fancy",
            description = "The armor’s final selling price is increased by 25%.",
            category = ArmorTraitCategory.MASTERWORK,
            allowMultiple = true,
            cvModifier = 50,
            dcModifier = 2,
            craftCostModifier = 0.1,
            buyCostModifier = 0.25
        ),
        ArmorTrait(
            id = "armor_salvaged_scraps",
            name = "Salvaged Scraps",
            description = "The armor’s crafting cost is reduced. When calculating buying or selling price, ignore this trait’s modifier.",
            category = ArmorTraitCategory.MASTERWORK,
            cvModifier = 25,
            dcModifier = 2,
            craftCostModifier = -0.1
        )
    )


    val ALL_SHIELD_TRAITS: List<ShieldTrait> = listOf(
        ShieldTrait(
            id = "shield_agile",
            name = "Agile",
            description = "Light shields only. Add Agi/2 to the Shield Value, up to a max total of 10. Incompatible with the Floating trait.",
            category = ArmorTraitCategory.STANDARD,
            applicableSizes = listOf(ShieldSize.SMALL),
            agile = true,
            cvModifier = 25,
            dcModifier = 3,
            craftCostModifier = 0.1,
            buyCostModifier = 0.1
        ),
        ShieldTrait(
            id = "shield_disarming",
            name = "Disarming",
            description = "On a successful Defense, as a reaction roll Agi + Shields against enemy Defense for 1 CA. On a success, Disarm.",
            category = ArmorTraitCategory.STANDARD,
            cvModifier = 50,
            dcModifier = 5,
            craftCostModifier = 0.2,
            buyCostModifier = 0.2
        ),
        ShieldTrait(
            id = "shield_parrying",
            name = "Parrying",
            description = "Gain 1 Advantage on Parry checks.",
            category = ArmorTraitCategory.STANDARD,
            allowMultiple = true,
            cvModifier = 25,
            dcModifier = 2,
            craftCostModifier = 0.1,
            buyCostModifier = 0.1
        ),
        ShieldTrait(
            id = "shield_resisting",
            name = "Resisting",
            description = "The shield provides 1 DR against a selected elemental damage type.",
            category = ArmorTraitCategory.STANDARD,
            allowMultiple = true,
            elementalDrPoolModifier = 1,
            cvModifier = 25,
            dcModifier = 2,
            craftCostModifier = 0.1,
            buyCostModifier = 0.1
        ),
        ShieldTrait(
            id = "shield_spacious",
            name = "Spacious",
            description = "The shield can have one more battery based on its size.",
            category = ArmorTraitCategory.STANDARD,
            allowMultiple = true,
            batterySlotIncrease = 1,
            cvModifier = 20,
            dcModifier = 3,
            craftCostModifier = 0.2,
            buyCostModifier = 0.2
        ),
        ShieldTrait(
            id = "shield_linked",
            name = "Linked",
            description = "The shield can have Essence Bound runes applied to it.",
            category = ArmorTraitCategory.STANDARD,
            cvModifier = 20,
            dcModifier = 3,
            craftCostModifier = 0.2,
            buyCostModifier = 0.2
        ),
        ShieldTrait(
            id = "shield_folded",
            name = "Folded",
            description = "Increases the rune capacity of the shield by 15.",
            category = ArmorTraitCategory.STANDARD,
            allowMultiple = true,
            runeCapacityModifier = 15,
            cvModifier = 50,
            dcModifier = 5,
            craftCostModifier = 0.2,
            buyCostModifier = 0.2
        ),
        ShieldTrait(
            id = "shield_wooden",
            name = "Wooden",
            description = "The shield is considered Demagnetized, but becomes Damaged when used against Fire damage attacks, whether the defense was successful or not. Sacrificing the shield against Fire damage immediately applies Broken. Weight -1 (minimum 1).",
            category = ArmorTraitCategory.STANDARD,
            weightModifier = -1,
            cvModifier = -10,
            dcModifier = -2,
            craftCostModifier = -0.25,
            buyCostModifier = -0.25
        ),
        ShieldTrait(
            id = "shield_bladed",
            name = "Bladed",
            description = "When attacking with the shield, if the original attack is critical and its damage exceeds the target’s DR, deal Shield Value / 2 additional slashing damage that bypasses DR.",
            category = ArmorTraitCategory.STANDARD,
            cvModifier = 25,
            dcModifier = 3,
            craftCostModifier = 0.1,
            buyCostModifier = 0.1
        ),
        ShieldTrait(
            id = "shield_spiked",
            name = "Spiked",
            description = "On a successful melee defense, or when attacking with the shield, deal additional physical damage equal to half of its Shield Value.",
            category = ArmorTraitCategory.STANDARD,
            cvModifier = 25,
            dcModifier = 3,
            craftCostModifier = 0.1,
            buyCostModifier = 0.1
        ),
        ShieldTrait(
            id = "shield_flimsy",
            name = "Flimsy",
            description = "The shield is permanently Damaged and cannot be repaired beyond this condition. This trait cannot be applied to Great and Top Tier weapons.",
            category = ArmorTraitCategory.STANDARD,
            craftCostModifier = -0.5,
            buyCostModifier = -0.5
        ),
        ShieldTrait(
            id = "shield_moonsilver",
            name = "Moonsilver",
            description = "Rune magic costs and binding requirements are halved. This does not affect the crafting cost of the runes, only the magic energy or binding required to use them. The shield is also considered to have 1 level of the Grounded trait. Weight -1.",
            category = ArmorTraitCategory.MASTERWORK,
            weightModifier = -1,
            cvModifier = 200,
            dcModifier = 10,
            craftCostModifier = 1.0,
            buyCostModifier = 1.0
        ),
        ShieldTrait(
            id = "shield_shadesteel",
            name = "Shadesteel",
            description = "Indestructible: the shield cannot gain the Damaged or Broken status. The shield has a permanent, undisruptable Shadow>Absorb glyph with potency equal to tier level and provides Light DR equal to this potency. The shield also has the Spiked trait. Weight +1.",
            category = ArmorTraitCategory.MASTERWORK,
            weightModifier = 1,
            cvModifier = 200,
            dcModifier = 10,
            craftCostModifier = 1.0,
            buyCostModifier = 1.0
        ),
        ShieldTrait(
            id = "shield_black_glass",
            name = "Black glass",
            description = "Increases any Shadow magic rune’s effective potency by ½ of the original value. Light magic runes cannot be applied. +1 Advantage on defense rolls. The shield is also considered to be Demagnetized. Weight -1.",
            category = ArmorTraitCategory.MASTERWORK,
            weightModifier = -1,
            cvModifier = 200,
            dcModifier = 10,
            craftCostModifier = 1.0,
            buyCostModifier = 1.0
        ),
        ShieldTrait(
            id = "shield_floating",
            name = "Floating",
            description = "Reduce Rune capacity by 15 per weight and shield value by 2. The shield floats around their user, allowing both hands to be free while providing full protection. This is a permanent Kinetic magic effect with a coherence of 15. Incompatible with the Agile trait.",
            category = ArmorTraitCategory.MASTERWORK,
            shieldValueModifier = -2,
            cvModifier = 50,
            dcModifier = 5,
            craftCostModifier = 0.25,
            buyCostModifier = 0.25
        ),
        ShieldTrait(
            id = "shield_demagnetized",
            name = "Demagnetized",
            description = "The shield cannot be affected by Attract and Repulse effects.",
            category = ArmorTraitCategory.MASTERWORK,
            cvModifier = 50,
            dcModifier = 5,
            craftCostModifier = 0.25,
            buyCostModifier = 0.25
        ),
        ShieldTrait(
            id = "shield_grounded",
            name = "Grounded",
            description = "Disrupt checks against the runes on the shield have 1 Disadvantage.",
            category = ArmorTraitCategory.MASTERWORK,
            allowMultiple = true,
            cvModifier = 25,
            dcModifier = 3,
            craftCostModifier = 0.2,
            buyCostModifier = 0.2
        ),
        ShieldTrait(
            id = "shield_resisting_plus",
            name = "Resisting+",
            description = "The shield provides elemental DR equal to its Tier level which can be split across multiple types.",
            category = ArmorTraitCategory.MASTERWORK,
            allowMultiple = true,
            elementalDrByTier = true,
            cvModifier = 50,
            dcModifier = 3,
            craftCostModifier = 0.25,
            buyCostModifier = 0.25
        ),
        ShieldTrait(
            id = "shield_fancy",
            name = "Fancy",
            description = "The shield’s final selling price is increased by 25%.",
            category = ArmorTraitCategory.MASTERWORK,
            allowMultiple = true,
            cvModifier = 50,
            dcModifier = 2,
            craftCostModifier = 0.1,
            buyCostModifier = 0.25
        ),
        ShieldTrait(
            id = "shield_salvaged_scraps",
            name = "Salvaged Scraps",
            description = "The shield’s crafting cost is reduced. When calculating buying or selling price, ignore this trait’s modifier.",
            category = ArmorTraitCategory.MASTERWORK,
            cvModifier = 25,
            dcModifier = 2,
            craftCostModifier = -0.1
        )
    )


    fun generateArmorStats(type: ArmorType, tier: ItemTier): ArmorStats {
        val physicalDr: Int
        val elementalDrPool: Int
        val weight: Int
        val runeCapacity: Int
        val batterySlots: Map<BatterySize, Int>
        val dc: Int
        val cv: Int
        val craftCost: Int
        val buyCost: Int

        when (type) {
            ArmorType.SOFT -> {
                weight = 0
                physicalDr = 0
                elementalDrPool = when (tier) {
                    ItemTier.MAKESHIFT -> 0
                    ItemTier.BASIC -> 1
                    ItemTier.DECENT -> 3
                    ItemTier.GREAT -> 5
                    ItemTier.TOP_TIER -> 7
                }
                runeCapacity = 100
                batterySlots = mapOf(BatterySize.MEDIUM to 1)
            }

            ArmorType.HARD -> {
                weight = if (tier == ItemTier.MAKESHIFT) 3 else 4
                physicalDr = when (tier) {
                    ItemTier.MAKESHIFT -> 1
                    ItemTier.BASIC -> 3
                    ItemTier.DECENT -> 5
                    ItemTier.GREAT -> 7
                    ItemTier.TOP_TIER -> 10
                }
                elementalDrPool = 0
                runeCapacity = 50
                batterySlots = mapOf(BatterySize.MEDIUM to 1)
            }
        }

        when (tier) {
            ItemTier.MAKESHIFT -> { dc = 5; cv = 25; craftCost = 5; buyCost = 20 }
            ItemTier.BASIC -> { dc = 10; cv = 50; craftCost = 10; buyCost = 40 }
            ItemTier.DECENT -> { dc = 15; cv = 100; craftCost = 50; buyCost = 200 }
            ItemTier.GREAT -> { dc = 20; cv = 200; craftCost = 100; buyCost = 400 }
            ItemTier.TOP_TIER -> { dc = 25; cv = 500; craftCost = 1000; buyCost = 4000 }
        }

        return ArmorStats(physicalDr, elementalDrPool, weight, runeCapacity, batterySlots, dc, cv, craftCost, buyCost)
    }

    fun generateShieldStats(size: ShieldSize, tier: ItemTier): ShieldStats {
        val shieldValue = when (size) {
            ShieldSize.SMALL -> when (tier) {
                ItemTier.MAKESHIFT -> 2
                ItemTier.BASIC -> 3
                ItemTier.DECENT -> 4
                ItemTier.GREAT -> 5
                ItemTier.TOP_TIER -> 6
            }
            ShieldSize.MEDIUM -> when (tier) {
                ItemTier.MAKESHIFT -> 3
                ItemTier.BASIC -> 5
                ItemTier.DECENT -> 6
                ItemTier.GREAT -> 7
                ItemTier.TOP_TIER -> 8
            }
            ShieldSize.LARGE -> when (tier) {
                ItemTier.MAKESHIFT -> 4
                ItemTier.BASIC -> 6
                ItemTier.DECENT -> 7
                ItemTier.GREAT -> 8
                ItemTier.TOP_TIER -> 10
            }
        }

        val weight = when (size) {
            ShieldSize.SMALL -> 1
            ShieldSize.MEDIUM -> 2
            ShieldSize.LARGE -> 3
        }

        val runeCapacity = when (size) {
            ShieldSize.SMALL -> 50
            ShieldSize.MEDIUM -> 75
            ShieldSize.LARGE -> 100
        }

        val batterySlots = when (size) {
            ShieldSize.SMALL -> mapOf(BatterySize.SMALL to 1)
            ShieldSize.MEDIUM -> mapOf(BatterySize.MEDIUM to 1)
            ShieldSize.LARGE -> mapOf(BatterySize.LARGE to 1)
        }

        val dc = when (tier) {
            ItemTier.MAKESHIFT -> 5
            ItemTier.BASIC -> 10
            ItemTier.DECENT -> 15
            ItemTier.GREAT -> 20
            ItemTier.TOP_TIER -> 25
        }

        val cv = when (tier) {
            ItemTier.MAKESHIFT -> 25
            ItemTier.BASIC -> 50
            ItemTier.DECENT -> 100
            ItemTier.GREAT -> 200
            ItemTier.TOP_TIER -> 500
        }

        val craftCost = when (tier) {
            ItemTier.MAKESHIFT -> 5
            ItemTier.BASIC -> 10
            ItemTier.DECENT -> 50
            ItemTier.GREAT -> 100
            ItemTier.TOP_TIER -> 1000
        }

        val buyCost = craftCost * 4

        return ShieldStats(shieldValue, weight, runeCapacity, batterySlots, dc, cv, craftCost, buyCost)
    }

    fun getArmorTraits(type: ArmorType, tier: ItemTier): List<ArmorTrait> {
        return ALL_ARMOR_TRAITS.filter { trait ->
            val matchesType = (type == ArmorType.SOFT && trait.applicableToSoft) || (type == ArmorType.HARD && trait.applicableToHard)
            val matchesCategory = trait.category == ArmorTraitCategory.STANDARD || (trait.category == ArmorTraitCategory.MASTERWORK && tier.isMasterworkAllowed)
            matchesType && matchesCategory
        }
    }

    fun getShieldTraits(tier: ItemTier): List<ShieldTrait> {
        return ALL_SHIELD_TRAITS.filter { trait ->
            trait.category == ArmorTraitCategory.STANDARD || (trait.category == ArmorTraitCategory.MASTERWORK && tier.isMasterworkAllowed)
        }
    }

    fun calculateArmorStats(
        type: ArmorType,
        tier: ItemTier,
        selectedTraits: List<ArmorTrait>
    ): CalculatedArmorStats {
        val base = generateArmorStats(type, tier)

        var totalPhysicalDr = base.physicalDr
        var totalElementalDrPool = base.elementalDrPool
        var totalUniversalDr = 0
        var totalWeight = base.weight
        var totalRuneCapacity = base.runeCapacity
        var totalDc = base.dc
        var totalCv = base.cv

        var traitPhysicalDrByTier = false
        var traitUniversalConversion = 0
        var traitBatterySlotIncrease = 0
        var traitBatterySizeIncrease = 0
        var traitCraftCostModifier = 1.0
        var traitBuyCostModifier = 1.0

        for (trait in selectedTraits) {
            totalPhysicalDr += trait.physicalDrModifier
            totalElementalDrPool += trait.elementalDrPoolModifier
            if (traitPhysicalDrByTier || trait.physicalDrByTier) traitPhysicalDrByTier = true
            traitUniversalConversion += trait.universalConversion
            totalWeight += floor(trait.weightModifier).toInt()
            totalRuneCapacity += trait.runeCapacityModifier
            traitBatterySlotIncrease += trait.batterySlotIncrease
            traitBatterySizeIncrease += trait.batterySizeIncrease
            totalDc += trait.dcModifier
            totalCv += trait.cvModifier
            traitCraftCostModifier += trait.craftCostModifier
            traitBuyCostModifier += trait.buyCostModifier
        }

        if (traitPhysicalDrByTier) totalPhysicalDr += tier.level - 2

        when (traitUniversalConversion) {
            0 -> totalUniversalDr = 0
            1 -> totalUniversalDr = tier.level - 2
            2 -> {
                totalUniversalDr = floor(totalPhysicalDr.toDouble() / 2.0).toInt()
                totalPhysicalDr = 0
            }
            else -> totalUniversalDr = 0
        }

        val totalBatterySlots = WeaponsRepository.applyBatteryModifiers(
            baseSlots = base.batterySlots,
            slotIncrease = traitBatterySlotIncrease,
            sizeIncrease = traitBatterySizeIncrease
        )

        val totalCraftCost = ceil(base.craftCost.toDouble() * traitCraftCostModifier).toInt()
        val totalBuyCost = ceil(base.buyCost.toDouble() * traitBuyCostModifier).toInt()

        return CalculatedArmorStats(
            physicalDr = max(0, totalPhysicalDr),
            elementalDrPool = max(0, totalElementalDrPool),
            universalDr = max(0, totalUniversalDr),
            weight = if (type == ArmorType.SOFT) max(0, totalWeight) else max(1, totalWeight),
            runeCapacity = max(0, totalRuneCapacity),
            batterySlots = totalBatterySlots,
            dc = max(0, totalDc),
            cv = max(0, totalCv),
            craftCost = max(0, totalCraftCost),
            buyCost = max(0, totalBuyCost)
        )
    }

    fun calculateShieldStats(
        size: ShieldSize,
        tier: ItemTier,
        selectedTraits: List<ShieldTrait>
    ): CalculatedShieldStats {
        val base = generateShieldStats(size, tier)

        var totalSv = base.shieldValue
        var totalElementalDrPool = 0
        var totalWeight = base.weight
        var totalRuneCapacity = base.runeCapacity
        var totalDc = base.dc
        var totalCv = base.cv

        var traitElementalDrByTier = false
        var traitBatterySlotIncrease = 0
        var traitBatterySizeIncrease = 0
        var traitCraftCostModifier = 1.0
        var traitBuyCostModifier = 1.0

        for (trait in selectedTraits) {
            totalSv += trait.shieldValueModifier
            totalElementalDrPool += trait.elementalDrPoolModifier
            if (traitElementalDrByTier || trait.elementalDrByTier) traitElementalDrByTier = true
            totalWeight += trait.weightModifier
            totalRuneCapacity += trait.runeCapacityModifier
            traitBatterySlotIncrease += trait.batterySlotIncrease
            traitBatterySizeIncrease += trait.batterySizeIncrease
            totalDc += trait.dcModifier
            totalCv += trait.cvModifier
            traitCraftCostModifier += trait.craftCostModifier
            traitBuyCostModifier += trait.buyCostModifier
        }

        if (traitElementalDrByTier) totalElementalDrPool += tier.level

        val totalBatterySlots = WeaponsRepository.applyBatteryModifiers(
            baseSlots = base.batterySlots,
            slotIncrease = traitBatterySlotIncrease,
            sizeIncrease = traitBatterySizeIncrease
        )

        val totalCraftCost = ceil(base.craftCost.toDouble() * traitCraftCostModifier).toInt()
        val totalBuyCost = ceil(base.buyCost.toDouble() * traitBuyCostModifier).toInt()

        return CalculatedShieldStats(
            shieldValue = max(0, totalSv),
            elementalDrPool = max(0, totalElementalDrPool),
            weight = max(1, totalWeight),
            runeCapacity = max(0, totalRuneCapacity),
            batterySlots = totalBatterySlots,
            dc = max(0, totalDc),
            cv = max(0, totalCv),
            craftCost = max(0, totalCraftCost),
            buyCost = max(0, totalBuyCost)
        )
    }
}
