package com.example.shroudedcompanion.data.repository

import android.content.ClipData
import com.example.shroudedcompanion.data.model.BatterySize
import com.example.shroudedcompanion.data.model.CalculatedWeaponStats
import com.example.shroudedcompanion.data.model.InventoryItem
import com.example.shroudedcompanion.data.model.ItemTier
import com.example.shroudedcompanion.data.model.MagicObject
import com.example.shroudedcompanion.data.model.MagicType
import com.example.shroudedcompanion.data.model.RuneType
import com.example.shroudedcompanion.data.model.SpellRange
import com.example.shroudedcompanion.data.model.WeaponDamageType
import com.example.shroudedcompanion.data.model.WeaponSize
import com.example.shroudedcompanion.data.model.WeaponStats
import com.example.shroudedcompanion.data.model.WeaponTrait
import com.example.shroudedcompanion.data.model.WeaponTraitCategory
import com.example.shroudedcompanion.data.model.WeaponType
import kotlin.math.ceil
import kotlin.math.max

object WeaponsRepository {

    val ALL_WEAPON_TRAITS: List<WeaponTrait> = listOf(
        WeaponTrait(
            id = "trait_altered_condition",
            name = "Altered Condition",
            description = "Conditions applied by the weapon include one other physical damage type’s effect.",
            category = WeaponTraitCategory.STANDARD,
            associatedTypes = listOf(WeaponType.MELEE, WeaponType.UNARMED),
            allowMultiple = true,
            cvModifier = 20,
            dcModifier = 2,
            craftCostModifier = 0.1,
            buyCostModifier = 0.1
        ),
        WeaponTrait(
            id = "trait_deadly",
            name = "Deadly",
            description = "Crits deal +2 additional damage.",
            category = WeaponTraitCategory.STANDARD,
            associatedTypes = listOf(WeaponType.MELEE, WeaponType.UNARMED, WeaponType.BOW, WeaponType.CROSSBOW, WeaponType.DART_GUN),
            cvModifier = 20,
            dcModifier = 3,
            craftCostModifier = 0.1,
            buyCostModifier = 0.1
        ),
        WeaponTrait(
            id = "trait_penetrating",
            name = "Penetrating",
            description = "The weapon ignores DR equal to its tier level. This does not apply to Universal DR or DR provided by magic.",
            category = WeaponTraitCategory.STANDARD,
            associatedTypes = listOf(WeaponType.MELEE, WeaponType.UNARMED, WeaponType.BOW, WeaponType.CROSSBOW, WeaponType.DART_GUN),
            cvModifier = 20,
            dcModifier = 3,
            craftCostModifier = 0.1,
            buyCostModifier = 0.1
        ),
        WeaponTrait(
            id = "trait_spacious",
            name = "Spacious",
            description = "The weapon can have one more battery based on its size.",
            category = WeaponTraitCategory.STANDARD,
            associatedTypes = listOf(WeaponType.MELEE, WeaponType.BOW, WeaponType.CROSSBOW, WeaponType.DART_GUN, WeaponType.ENERGY, WeaponType.BALLISTIC, WeaponType.MAGIC),
            allowMultiple = true,
            batterySlotIncrease = 1,
            cvModifier = 20,
            dcModifier = 2,
            craftCostModifier = 0.1,
            buyCostModifier = 0.1
        ),
        WeaponTrait(
            id = "trait_linked",
            name = "Linked",
            description = "The weapon can have Essence Bound runes applied to it.",
            category = WeaponTraitCategory.STANDARD,
            associatedTypes = listOf(WeaponType.MELEE, WeaponType.BOW, WeaponType.CROSSBOW, WeaponType.DART_GUN, WeaponType.ENERGY, WeaponType.MAGIC),
            cvModifier = 20,
            dcModifier = 3,
            craftCostModifier = 0.1,
            buyCostModifier = 0.1
        ),
        WeaponTrait(
            id = "trait_linked_ballistic",
            name = "Linked",
            description = "The weapon can have Essence Binding (a Kinetic Rune with the Pull/Push glyph and Long range).",
            category = WeaponTraitCategory.STANDARD,
            associatedTypes = listOf(WeaponType.BALLISTIC),
            cvModifier = 20,
            dcModifier = 3,
            craftCostModifier = 0.1,
            buyCostModifier = 0.1
        ),
        WeaponTrait(
            id = "trait_folded",
            name = "Folded",
            description = "Increases the rune capacity of the weapon by 10.",
            category = WeaponTraitCategory.STANDARD,
            associatedTypes = listOf(WeaponType.MELEE, WeaponType.UNARMED, WeaponType.BOW, WeaponType.CROSSBOW, WeaponType.DART_GUN),
            allowMultiple = true,
            runeCapacityModifier = 10,
            cvModifier = 20,
            dcModifier = 2,
            craftCostModifier = 0.1,
            buyCostModifier = 0.1
        ),
        WeaponTrait(
            id = "trait_folded_energy",
            name = "Folded",
            description = "Increases the rune capacity of the weapon by 15.",
            category = WeaponTraitCategory.STANDARD,
            associatedTypes = listOf(WeaponType.ENERGY),
            allowMultiple = true,
            runeCapacityModifier = 15,
            cvModifier = 20,
            dcModifier = 2,
            craftCostModifier = 0.2,
            buyCostModifier = 0.2
        ),
        WeaponTrait(
            id = "trait_folded_magic",
            name = "Folded",
            description = "Increases the rune capacity of the weapon by 20.",
            category = WeaponTraitCategory.STANDARD,
            associatedTypes = listOf(WeaponType.MAGIC),
            allowMultiple = true,
            runeCapacityModifier = 20,
            cvModifier = 20,
            dcModifier = 2,
            craftCostModifier = 0.2,
            buyCostModifier = 0.2
        ),
        WeaponTrait(
            id = "trait_lightweight",
            name = "Lightweight",
            description = "Reduce base damage and weight by 1 (min 1)",
            category = WeaponTraitCategory.STANDARD,
            associatedTypes = listOf(WeaponType.MELEE, WeaponType.UNARMED, WeaponType.BOW, WeaponType.CROSSBOW, WeaponType.DART_GUN),
            allowMultiple = true,
            weightModifier = -1,
            damageModifier = -1,
            cvModifier = 10,
            dcModifier = 2,
            craftCostModifier = -0.1,
            buyCostModifier = -0.1
        ),
        WeaponTrait(
            id = "trait_hefty",
            name = "Hefty",
            description = "Increase base damage and weight by 1",
            category = WeaponTraitCategory.STANDARD,
            associatedTypes = listOf(WeaponType.MELEE, WeaponType.UNARMED, WeaponType.BOW, WeaponType.CROSSBOW, WeaponType.DART_GUN),
            allowMultiple = true,
            weightModifier = 1,
            damageModifier = 1,
            cvModifier = 10,
            dcModifier = 2,
            craftCostModifier = 0.05,
            buyCostModifier = 0.05
        ),
        WeaponTrait(
            id = "trait_breaking",
            name = "Breaking",
            description = "One-handed: Allows using the Break Equipment action. Two-handed or Heavy: When using the Break Equipment action, gain 1 Advantage to the attack roll.",
            category = WeaponTraitCategory.STANDARD,
            associatedTypes = listOf(WeaponType.MELEE),
            cvModifier = 10,
            dcModifier = 2,
            craftCostModifier = 0.1,
            buyCostModifier = 0.1
        ),
        WeaponTrait(
            id = "trait_parrying",
            name = "Parrying",
            description = "Doubles the defense bonus based on the weapon’s quality. When using this weapon, the Parry reaction costs no CA.",
            category = WeaponTraitCategory.STANDARD,
            associatedTypes = listOf(WeaponType.MELEE),
            cvModifier = 10,
            dcModifier = 2,
            craftCostModifier = 0.1,
            buyCostModifier = 0.1
        ),
        WeaponTrait(
            id = "trait_reaching",
            name = "Reaching",
            description = "Melee attacks can be made at increased range (+1 meter). This affects a weapon’s shape – reaching weapons are spears, whips, and similar. Cannot be added to Unarmed type weapons.",
            category = WeaponTraitCategory.STANDARD,
            associatedTypes = listOf(WeaponType.MELEE),
            rangeModifier = 1,
            cvModifier = 30,
            dcModifier = 3,
            craftCostModifier = 0.1,
            buyCostModifier = 0.1
        ),
        WeaponTrait(
            id = "trait_concealed",
            name = "Concealed",
            description = "One-handed only. The weapon can be concealed with a Thievery + Agi check opposed by Perception + Int.",
            category = WeaponTraitCategory.STANDARD,
            associatedTypes = listOf(WeaponType.MELEE, WeaponType.UNARMED, WeaponType.BOW, WeaponType.CROSSBOW, WeaponType.DART_GUN, WeaponType.ENERGY, WeaponType.BALLISTIC, WeaponType.MAGIC),
            cvModifier = 20,
            dcModifier = 2,
            craftCostModifier = 0.1,
            buyCostModifier = 0.1
        ),
        WeaponTrait(
            id = "trait_flimsy",
            name = "Flimsy",
            description = "The weapon is permanently Damaged and cannot be repaired beyond this condition. This trait cannot be applied to Great and Top Tier weapons for non-melee weapons.",
            category = WeaponTraitCategory.STANDARD,
            associatedTypes = listOf(WeaponType.MELEE, WeaponType.UNARMED, WeaponType.BOW, WeaponType.CROSSBOW, WeaponType.DART_GUN, WeaponType.ENERGY, WeaponType.BALLISTIC, WeaponType.MAGIC),
            craftCostModifier = -0.5,
            buyCostModifier = -0.5
        ),
        WeaponTrait(
            id = "trait_heavy_draw",
            name = "Heavy Draw",
            description = "Can only be applied to bows. Allows users to add half (for two-handed) or full (for heavy) Strength value to the damage.",
            category = WeaponTraitCategory.STANDARD,
            associatedTypes = listOf(WeaponType.BOW),
            cvModifier = 20,
            dcModifier = 2,
            craftCostModifier = 0.1,
            buyCostModifier = 0.1
        ),
        WeaponTrait(
            id = "trait_long_draw",
            name = "Long Draw",
            description = "Can only be applied to bows. Increases range by +50%.",
            category = WeaponTraitCategory.STANDARD,
            associatedTypes = listOf(WeaponType.BOW),
            rangePercentModifier = 0.5,
            cvModifier = 50,
            dcModifier = 3,
            craftCostModifier = 0.15,
            buyCostModifier = 0.15
        ),
        WeaponTrait(
            id = "trait_bayonet",
            name = "Bayonet",
            description = "Can use Melee weapon skill (based on the weapon’s size) to defend in melee or attack with the bayonet. The bayonet’s weight is 1, its damage is piercing and based on the weapon’s Category as if it was a one-handed weapon and it cannot have any traits, runes, or batteries.",
            category = WeaponTraitCategory.STANDARD,
            associatedTypes = listOf(WeaponType.CROSSBOW, WeaponType.ENERGY, WeaponType.BALLISTIC),
            cvModifier = 50,
            dcModifier = 5,
            craftCostModifier = 0.2,
            buyCostModifier = 0.2
        ),
        WeaponTrait(
            id = "trait_scoped",
            name = "Scoped",
            description = "Reduce the Defense Bonus for targets at Long and Over-long range by 5, and increase the Defense Bonus for targets at Short range by 5. For Ballistic weapons, only Long range is specified.",
            category = WeaponTraitCategory.STANDARD,
            associatedTypes = listOf(WeaponType.BOW, WeaponType.CROSSBOW, WeaponType.DART_GUN, WeaponType.BALLISTIC),
            cvModifier = 20,
            dcModifier = 2,
            craftCostModifier = 0.1,
            buyCostModifier = 0.1
        ),
        WeaponTrait(
            id = "trait_extended",
            name = "Extended",
            description = "One of the weapon’s batteries increases by 1 size category. Can be applied multiple times, each time applying to a different battery.",
            category = WeaponTraitCategory.STANDARD,
            associatedTypes = listOf(WeaponType.ENERGY, WeaponType.BALLISTIC, WeaponType.MAGIC),
            allowMultiple = true,
            batterySizeIncrease = 1,
            cvModifier = 50,
            dcModifier = 3,
            craftCostModifier = 0.2,
            buyCostModifier = 0.2
        ),
        WeaponTrait(
            id = "trait_overcharged",
            name = "Overcharged",
            description = "The weapon has +25% range and deals +⅓ base damage, but the MP cost per shot increases by 2/3/5.",
            category = WeaponTraitCategory.STANDARD,
            associatedTypes = listOf(WeaponType.BALLISTIC),
            rangePercentModifier = 0.25,
            damagePercentModifier = 0.33,
            mpPerShotIncrease = 1.0,
            allowMultiple = true,
            cvModifier = 20,
            dcModifier = 2,
            craftCostModifier = 0.25,
            buyCostModifier = 0.25
        ),
        WeaponTrait(
            id = "trait_reinforced",
            name = "Reinforced",
            description = "The weapon can be used as a melee weapon of equal size, using its Weight as its base damage. It is always Bludgeoning and it triggers its magic effect on a hit.",
            category = WeaponTraitCategory.STANDARD,
            associatedTypes = listOf(WeaponType.MAGIC),
            cvModifier = 25,
            dcModifier = 3,
            craftCostModifier = 0.1,
            buyCostModifier = 0.1
        ),
        WeaponTrait(
            id = "trait_focusing",
            name = "Focusing",
            description = "The weapon can be used as a magic focus, allowing the user to use Gestures for any spells they cast while wielding it even if they don’t have an empty hand.",
            category = WeaponTraitCategory.STANDARD,
            associatedTypes = listOf(WeaponType.MAGIC),
            cvModifier = 50,
            dcModifier = 5,
            craftCostModifier = 0.25,
            buyCostModifier = 0.25
        ),
        WeaponTrait(
            id = "trait_auric",
            name = "Auric",
            description = "The wielder can consider weapon’s Range in place of their POW when determining the range of their spells.",
            category = WeaponTraitCategory.STANDARD,
            associatedTypes = listOf(WeaponType.MAGIC),
            cvModifier = 50,
            dcModifier = 5,
            craftCostModifier = 0.25,
            buyCostModifier = 0.25
        ),
        WeaponTrait(
            id = "trait_moonsilver",
            name = "Moonsilver (material)",
            description = "Rune magic costs are halved, weight -1 (min 1). This does not affect the crafting cost of the runes, only the magic energy or binding required to use them. For Ballistic weapons, this applies to their built-in energy drain.",
            category = WeaponTraitCategory.MASTERWORK,
            associatedTypes = listOf(WeaponType.MELEE, WeaponType.UNARMED, WeaponType.BOW, WeaponType.CROSSBOW, WeaponType.DART_GUN, WeaponType.ENERGY, WeaponType.BALLISTIC, WeaponType.MAGIC),
            weightModifier = -1,
            cvModifier = 200,
            dcModifier = 10,
            craftCostModifier = 1.0,
            buyCostModifier = 1.0
        ),
        WeaponTrait(
            id = "trait_shadesteel_melee",
            name = "Shadesteel (material)",
            description = "Indestructible: the weapon cannot gain the Damaged or Broken status. The weapon has a permanent, undisruptable Shadow>Absorb glyph with potency equal to tier level. Base weight increases by +1 and base damage increases by ⅓ of the original value.",
            category = WeaponTraitCategory.MASTERWORK,
            associatedTypes = listOf(WeaponType.MELEE, WeaponType.UNARMED, WeaponType.BOW, WeaponType.CROSSBOW, WeaponType.DART_GUN),
            damagePercentModifier = 0.33,
            weightModifier = 1,
            cvModifier = 200,
            dcModifier = 10,
            craftCostModifier = 1.0,
            buyCostModifier = 1.0
        ),
        WeaponTrait(
            id = "trait_shadesteel",
            name = "Shadesteel (material)",
            description = "Indestructible: the weapon cannot gain the Damaged or Broken status. The weapon has a permanent, undisruptable Shadow>Absorb glyph with potency equal to tier level. Attacks with this weapon apply this Absorb on any target hit as a separate spell effect. Base weight increases by +1, and ballistic weapons increase base damage by ⅓ of the original value.",
            category = WeaponTraitCategory.MASTERWORK,
            associatedTypes = listOf(WeaponType.ENERGY, WeaponType.BALLISTIC, WeaponType.MAGIC),
            damagePercentModifier = 0.33,
            weightModifier = 1,
            cvModifier = 200,
            dcModifier = 10,
            craftCostModifier = 1.0,
            buyCostModifier = 1.0
        ),
        WeaponTrait(
            id = "trait_black_glass_physical",
            name = "Black glass (material)",
            description = "Attacks deal an additional base damage /2 shadow damage that ignores DR (but not immunity). Light magic runes cannot be applied to this weapon. +1 Advantage on attacks.",
            category = WeaponTraitCategory.MASTERWORK,
            associatedTypes = listOf(WeaponType.MELEE, WeaponType.UNARMED, WeaponType.BOW, WeaponType.CROSSBOW, WeaponType.DART_GUN),
            cvModifier = 200,
            dcModifier = 10,
            craftCostModifier = 1.0,
            buyCostModifier = 1.0
        ),
        WeaponTrait(
            id = "trait_black_glass",
            name = "Black glass (material)",
            description = "Increases any Shadow magic rune’s effective potency by ½ of the original value. Shadow damage dealt by the weapon ignores all DR and deals damage instead of shock (species resistance and immunity still applies). Light magic runes cannot be applied to this weapon. +1 Advantage on attacks. Ballistic weapons add base damage/2 additional shadow damage instead, which ignores DR (but species resistance and immunity applies).",
            category = WeaponTraitCategory.MASTERWORK,
            associatedTypes = listOf(WeaponType.ENERGY, WeaponType.BALLISTIC, WeaponType.MAGIC),
            cvModifier = 200,
            dcModifier = 10,
            craftCostModifier = 1.0,
            buyCostModifier = 1.0
        ),
        WeaponTrait(
            id = "trait_deadly_plus",
            name = "Deadly+",
            description = "Crits deal additional damage equal to base damage.",
            category = WeaponTraitCategory.MASTERWORK,
            associatedTypes = listOf(WeaponType.MELEE, WeaponType.UNARMED, WeaponType.BOW, WeaponType.CROSSBOW, WeaponType.DART_GUN),
            cvModifier = 100,
            dcModifier = 5,
            craftCostModifier = 0.25,
            buyCostModifier = 0.25
        ),
        WeaponTrait(
            id = "trait_deadly_plus_plus",
            name = "Deadly++",
            description = "Critical hits ignore DR.",
            category = WeaponTraitCategory.MASTERWORK,
            associatedTypes = listOf(WeaponType.ENERGY, WeaponType.BALLISTIC, WeaponType.MAGIC),
            cvModifier = 100,
            dcModifier = 5,
            craftCostModifier = 0.25,
            buyCostModifier = 0.25
        ),
        WeaponTrait(
            id = "trait_offensive",
            name = "Offensive",
            description = "+1 Advantage on attack rolls made with the weapon.",
            category = WeaponTraitCategory.MASTERWORK,
            associatedTypes = listOf(WeaponType.MELEE, WeaponType.UNARMED),
            allowMultiple = true,
            cvModifier = 100,
            dcModifier = 5,
            craftCostModifier = 0.25,
            buyCostModifier = 0.25
        ),
        WeaponTrait(
            id = "trait_defensive",
            name = "Defensive",
            description = "+1 Advantage on defense rolls made with the weapon.",
            category = WeaponTraitCategory.MASTERWORK,
            associatedTypes = listOf(WeaponType.MELEE, WeaponType.UNARMED),
            allowMultiple = true,
            cvModifier = 100,
            dcModifier = 5,
            craftCostModifier = 0.25,
            buyCostModifier = 0.25
        ),
        WeaponTrait(
            id = "trait_unassuming",
            name = "Unassuming",
            description = "The weapon does not look like a weapon at first glance, but a Perception + Int check against a DC 5 + tier level × 3 check reveals it as a weapon.",
            category = WeaponTraitCategory.MASTERWORK,
            associatedTypes = listOf(WeaponType.MELEE, WeaponType.UNARMED, WeaponType.BOW, WeaponType.CROSSBOW, WeaponType.DART_GUN, WeaponType.ENERGY, WeaponType.BALLISTIC, WeaponType.MAGIC),
            cvModifier = 50,
            dcModifier = 2,
            craftCostModifier = 0.1,
            buyCostModifier = 0.1
        ),
        WeaponTrait(
            id = "trait_modular",
            name = "Modular",
            description = "Runes can be replaced by spending 1 minute. Separate rune sheets must be crafted at 10% of the final CV and cost of the weapon with a -10 on the crafting DC.",
            category = WeaponTraitCategory.MASTERWORK,
            associatedTypes = listOf(WeaponType.MELEE, WeaponType.BOW, WeaponType.CROSSBOW, WeaponType.DART_GUN, WeaponType.ENERGY, WeaponType.MAGIC),
            cvModifier = 100,
            dcModifier = 5,
            craftCostModifier = 0.25,
            buyCostModifier = 0.25
        ),
        WeaponTrait(
            id = "trait_efficient",
            name = "Efficient",
            description = "Can only be applied to Ballistic Weapons. The MP per shot is reduced by 50%.",
            category = WeaponTraitCategory.MASTERWORK,
            associatedTypes = listOf(WeaponType.BALLISTIC),
            mpPerShotDecrease = 0.5,
            cvModifier = 100,
            dcModifier = 5,
            craftCostModifier = 0.3,
            buyCostModifier = 0.3
        ),
        WeaponTrait(
            id = "trait_malleable",
            name = "Malleable",
            description = "The user’s Spellcrafting skills can be applied to the weapon’s magic effect.",
            category = WeaponTraitCategory.MASTERWORK,
            associatedTypes = listOf(WeaponType.MAGIC),
            cvModifier = 50,
            dcModifier = 5,
            craftCostModifier = 0.2,
            buyCostModifier = 0.2
        ),
        WeaponTrait(
            id = "trait_fancy",
            name = "Fancy",
            description = "The weapon’s final selling price is increased by 25%.",
            category = WeaponTraitCategory.MASTERWORK,
            associatedTypes = listOf(WeaponType.MELEE, WeaponType.UNARMED, WeaponType.BOW, WeaponType.CROSSBOW, WeaponType.DART_GUN, WeaponType.ENERGY, WeaponType.BALLISTIC, WeaponType.MAGIC),
            allowMultiple = true,
            cvModifier = 50,
            dcModifier = 2,
            craftCostModifier = 0.1,
            buyCostModifier = 0.25
        ),
        WeaponTrait(
            id = "trait_salvaged_scraps",
            name = "Salvaged Scraps",
            description = "The weapon’s crafting cost is reduced. When calculating buying or selling price, ignore this trait’s modifier.",
            category = WeaponTraitCategory.MASTERWORK,
            associatedTypes = listOf(WeaponType.MELEE, WeaponType.UNARMED, WeaponType.BOW, WeaponType.CROSSBOW, WeaponType.DART_GUN, WeaponType.ENERGY, WeaponType.BALLISTIC, WeaponType.MAGIC),
            cvModifier = 25,
            dcModifier = 2,
            craftCostModifier = -0.1
        )
    )

    fun generateWeaponStats(type: WeaponType, size: WeaponSize, tier: ItemTier, defaultDamageType: WeaponDamageType?): WeaponStats {
        var associatedSkillId = ""
        var damage = 0
        var damageType: WeaponDamageType?
        var weight = 0
        var range = 0
        var runeCapacity = 0
        var batterySlots: Map<BatterySize, Int> = emptyMap()
        var dc = 0
        var cv = 0
        var craftCost = 0
        var buyCost = 0

        when (type) {
            WeaponType.MELEE -> {
                damageType = defaultDamageType
                when (size) {
                    WeaponSize.ONE_HANDED -> {
                        associatedSkillId = "mw1h"
                        weight = if (tier == ItemTier.MAKESHIFT) 1 else 2
                        runeCapacity = 20
                        batterySlots = mapOf(BatterySize.SMALL to 1)
                        damage = when (tier) {
                            ItemTier.MAKESHIFT -> 1
                            ItemTier.BASIC -> 2
                            ItemTier.DECENT -> 3
                            ItemTier.GREAT -> 5
                            ItemTier.TOP_TIER -> 8
                        }
                    }
                    WeaponSize.TWO_HANDED -> {
                        associatedSkillId = "mw2h"
                        weight = if (tier == ItemTier.MAKESHIFT) 2 else 3
                        runeCapacity = 30
                        batterySlots = mapOf(BatterySize.MEDIUM to 1)
                        damage = when (tier) {
                            ItemTier.MAKESHIFT -> 2
                            ItemTier.BASIC -> 4
                            ItemTier.DECENT -> 6
                            ItemTier.GREAT -> 9
                            ItemTier.TOP_TIER -> 12
                        }
                    }
                    WeaponSize.HEAVY -> {
                        associatedSkillId = "mw2h"
                        weight = if (tier == ItemTier.MAKESHIFT) 4 else 6
                        runeCapacity = 40
                        batterySlots = mapOf(BatterySize.LARGE to 1)
                        damage = when (tier) {
                            ItemTier.MAKESHIFT -> 5
                            ItemTier.BASIC -> 7
                            ItemTier.DECENT -> 9
                            ItemTier.GREAT -> 12
                            ItemTier.TOP_TIER -> 15
                        }
                    }
                }
            }
            WeaponType.UNARMED -> {
                associatedSkillId = "unarmed"
                weight = if (tier == ItemTier.MAKESHIFT) 0 else 1
                runeCapacity = 20
                damageType = WeaponDamageType.BLUDGEONING
                damage = when (tier) {
                    ItemTier.MAKESHIFT -> 1
                    ItemTier.BASIC -> 2
                    ItemTier.DECENT -> 3
                    ItemTier.GREAT -> 5
                    ItemTier.TOP_TIER -> 8
                }
            }
            WeaponType.BOW -> {
                associatedSkillId = "projectile"
                damageType = WeaponDamageType.PIERCING
                if (size == WeaponSize.TWO_HANDED) {
                    weight = if (tier == ItemTier.MAKESHIFT) 2 else 3
                    runeCapacity = 20
                    batterySlots = mapOf(BatterySize.MEDIUM to 1)
                    when (tier) {
                        ItemTier.MAKESHIFT -> { damage = 2; range = 10 }
                        ItemTier.BASIC -> { damage = 4; range = 15 }
                        ItemTier.DECENT -> { damage = 6; range = 15 }
                        ItemTier.GREAT -> { damage = 8; range = 20 }
                        ItemTier.TOP_TIER -> { damage = 11; range = 25 }
                    }
                }
                if (size == WeaponSize.HEAVY) {
                    weight = if (tier == ItemTier.MAKESHIFT) 4 else 5
                    runeCapacity = 30
                    batterySlots = mapOf(BatterySize.LARGE to 1)
                    when (tier) {
                        ItemTier.MAKESHIFT -> { damage = 4; range = 10 }
                        ItemTier.BASIC -> { damage = 6; range = 15 }
                        ItemTier.DECENT -> { damage = 8; range = 20 }
                        ItemTier.GREAT -> { damage = 11; range = 25 }
                        ItemTier.TOP_TIER -> { damage = 14; range = 25 }
                    }
                }
            }
            WeaponType.CROSSBOW -> {
                associatedSkillId = "projectile"
                damageType = WeaponDamageType.PIERCING
                when (size) {
                    WeaponSize.ONE_HANDED -> {
                        weight = if (tier == ItemTier.MAKESHIFT) 1 else 2
                        runeCapacity = 20
                        batterySlots = mapOf(BatterySize.SMALL to 1)
                        when (tier) {
                            ItemTier.MAKESHIFT -> { damage = 1; range = 10 }
                            ItemTier.BASIC -> { damage = 2; range = 10 }
                            ItemTier.DECENT -> { damage = 3; range = 15 }
                            ItemTier.GREAT -> { damage = 4; range = 15 }
                            ItemTier.TOP_TIER -> { damage = 6; range = 20 }
                        }
                    }
                    WeaponSize.TWO_HANDED -> {
                        weight = if (tier == ItemTier.MAKESHIFT) 2 else 3
                        runeCapacity = 30
                        batterySlots = mapOf(BatterySize.MEDIUM to 1)
                        when (tier) {
                            ItemTier.MAKESHIFT -> { damage = 2; range = 15 }
                            ItemTier.BASIC -> { damage = 3; range = 15 }
                            ItemTier.DECENT -> { damage = 4; range = 15 }
                            ItemTier.GREAT -> { damage = 6; range = 20 }
                            ItemTier.TOP_TIER -> { damage = 8; range = 25 }
                        }
                    }
                    WeaponSize.HEAVY -> {
                        weight = if (tier == ItemTier.MAKESHIFT) 3 else 5
                        runeCapacity = 40
                        batterySlots = mapOf(BatterySize.LARGE to 1)
                        when (tier) {
                            ItemTier.MAKESHIFT -> { damage = 4; range = 15 }
                            ItemTier.BASIC -> { damage = 5; range = 20 }
                            ItemTier.DECENT -> { damage = 6; range = 20 }
                            ItemTier.GREAT -> { damage = 8; range = 25 }
                            ItemTier.TOP_TIER -> { damage = 12; range = 25 }
                        }
                    }
                }
            }
            WeaponType.DART_GUN -> {
                associatedSkillId = "projectile"
                weight = if (tier == ItemTier.MAKESHIFT || tier == ItemTier.TOP_TIER) 1 else 2
                runeCapacity = 50
                batterySlots = mapOf(BatterySize.MEDIUM to 1)
                damage = 1
                damageType = WeaponDamageType.PIERCING
                range = when (tier) {
                    ItemTier.MAKESHIFT -> 5
                    ItemTier.BASIC -> 5
                    ItemTier.DECENT -> 10
                    ItemTier.GREAT -> 10
                    ItemTier.TOP_TIER -> 15
                }
            }
            WeaponType.BALLISTIC -> {
                associatedSkillId = "energy"
                damageType = WeaponDamageType.PIERCING
                when (size) {
                    WeaponSize.ONE_HANDED -> {
                        weight = if (tier == ItemTier.MAKESHIFT) 1 else 2
                        batterySlots = mapOf(BatterySize.SMALL to 1)
                        damage = when (tier) {
                            ItemTier.MAKESHIFT -> 3
                            ItemTier.BASIC -> 5
                            ItemTier.DECENT -> 7
                            ItemTier.GREAT -> 10
                            ItemTier.TOP_TIER -> 15
                        }
                        range = when (tier) {
                            ItemTier.MAKESHIFT -> 20
                            ItemTier.BASIC, ItemTier.DECENT, ItemTier.GREAT -> 25
                            ItemTier.TOP_TIER -> 30
                        }
                    }
                    WeaponSize.TWO_HANDED -> {
                        weight = if (tier == ItemTier.MAKESHIFT) 2 else 3
                        batterySlots = mapOf(BatterySize.MEDIUM to 1)
                        damage = when (tier) {
                            ItemTier.MAKESHIFT -> 4
                            ItemTier.BASIC -> 7
                            ItemTier.DECENT -> 10
                            ItemTier.GREAT -> 14
                            ItemTier.TOP_TIER -> 20
                        }
                        range = when (tier) {
                            ItemTier.MAKESHIFT -> 30
                            ItemTier.BASIC, ItemTier.DECENT -> 35
                            ItemTier.GREAT -> 40
                            ItemTier.TOP_TIER -> 45
                        }
                    }
                    WeaponSize.HEAVY -> {
                        weight = if (tier == ItemTier.MAKESHIFT) 3 else 5
                        batterySlots = mapOf(BatterySize.LARGE to 1)
                        damage = when (tier) {
                            ItemTier.MAKESHIFT -> 6
                            ItemTier.BASIC -> 10
                            ItemTier.DECENT -> 14
                            ItemTier.GREAT -> 18
                            ItemTier.TOP_TIER -> 25
                        }
                        range = when (tier) {
                            ItemTier.MAKESHIFT -> 40
                            ItemTier.BASIC, ItemTier.DECENT -> 45
                            ItemTier.GREAT -> 50
                            ItemTier.TOP_TIER -> 60
                        }
                    }
                }
            }
            WeaponType.ENERGY -> {
                associatedSkillId = "energy"
                damage = 0
                damageType = null
                when (size) {
                    WeaponSize.ONE_HANDED -> {
                        weight = if (tier == ItemTier.MAKESHIFT) 1 else 2
                        runeCapacity = 40
                        batterySlots = mapOf(BatterySize.SMALL to 2)
                        range = when (tier) {
                            ItemTier.MAKESHIFT -> 5
                            ItemTier.BASIC -> 10
                            ItemTier.DECENT -> 10
                            ItemTier.GREAT -> 15
                            ItemTier.TOP_TIER -> 15
                        }
                    }
                    WeaponSize.TWO_HANDED -> {
                        weight = if (tier == ItemTier.MAKESHIFT) 2 else 3
                        runeCapacity = 60
                        batterySlots = mapOf(BatterySize.MEDIUM to 2)
                        range = when (tier) {
                            ItemTier.MAKESHIFT -> 10
                            ItemTier.BASIC -> 15
                            ItemTier.DECENT -> 15
                            ItemTier.GREAT -> 20
                            ItemTier.TOP_TIER -> 20
                        }
                    }
                    WeaponSize.HEAVY -> {
                        weight = if (tier == ItemTier.MAKESHIFT) 4 else 6
                        runeCapacity = 80
                        batterySlots = mapOf(BatterySize.LARGE to 2)
                        range = when (tier) {
                            ItemTier.MAKESHIFT -> 10
                            ItemTier.BASIC -> 15
                            ItemTier.DECENT -> 15
                            ItemTier.GREAT -> 20
                            ItemTier.TOP_TIER -> 25
                        }
                    }
                }
            }
            WeaponType.MAGIC -> {
                associatedSkillId = "sctarget"
                damage = 0
                damageType = null
                when (size) {
                    WeaponSize.ONE_HANDED -> {
                        weight = if (tier == ItemTier.MAKESHIFT) 1 else 2
                        runeCapacity = 40
                        batterySlots = mapOf(BatterySize.SMALL to 2)
                        range = when (tier) {
                            ItemTier.MAKESHIFT -> 5
                            ItemTier.BASIC -> 10
                            ItemTier.DECENT -> 10
                            ItemTier.GREAT -> 15
                            ItemTier.TOP_TIER -> 15
                        }
                    }
                    WeaponSize.TWO_HANDED -> {
                        weight = if (tier == ItemTier.MAKESHIFT) 2 else 3
                        runeCapacity = 60
                        batterySlots = mapOf(BatterySize.MEDIUM to 2)
                        range = when (tier) {
                            ItemTier.MAKESHIFT -> 5
                            ItemTier.BASIC -> 10
                            ItemTier.DECENT -> 10
                            ItemTier.GREAT -> 15
                            ItemTier.TOP_TIER -> 20
                        }
                    }
                    WeaponSize.HEAVY -> {
                        weight = if (tier == ItemTier.MAKESHIFT) 4 else 6
                        runeCapacity = 80
                        batterySlots = mapOf(BatterySize.LARGE to 2)
                        range = when (tier) {
                            ItemTier.MAKESHIFT -> 10
                            ItemTier.BASIC -> 15
                            ItemTier.DECENT -> 15
                            ItemTier.GREAT -> 20
                            ItemTier.TOP_TIER -> 20
                        }
                    }
                }
            }
        }

        when (tier) {
            ItemTier.MAKESHIFT -> { dc = 5; cv = 25; craftCost = 10; buyCost = 40 }
            ItemTier.BASIC -> { dc = 10; cv = 50; craftCost = 20; buyCost = 80 }
            ItemTier.DECENT -> { dc = 15; cv = 100; craftCost = 50; buyCost = 200 }
            ItemTier.GREAT -> { dc = 20; cv = 200; craftCost = 100; buyCost = 400 }
            ItemTier.TOP_TIER -> { dc = 25; cv = 500; craftCost = 1000; buyCost = 4000 }
        }
        return WeaponStats(associatedSkillId, damage, damageType, weight, range, runeCapacity, batterySlots, dc, cv, craftCost, buyCost)
    }

    fun getTraitsForType(type: WeaponType, tier: ItemTier): List<WeaponTrait> {
        return ALL_WEAPON_TRAITS.filter { trait ->
            val matchesSkill = trait.associatedTypes.contains(type)
            val matchesCategory = trait.category == WeaponTraitCategory.STANDARD || (trait.category == WeaponTraitCategory.MASTERWORK && tier.isMasterworkAllowed)
            matchesSkill && matchesCategory
        }
    }

    fun applyBatteryModifiers(
        baseSlots: Map<BatterySize, Int>,
        slotIncrease: Int,
        sizeIncrease: Int
    ): Map<BatterySize, Int> {
        if (baseSlots.isEmpty()) return emptyMap()

        // Find the default battery size category used by the weapon
        val defaultSize = baseSlots.entries.find { it.value > 0 }?.key ?: return baseSlots

        val result = baseSlots.toMutableMap()

        // 1. Apply slot count increase (e.g. Spacious trait: +1 battery slot of default size)
        if (slotIncrease > 0) {
            val currentCount = result.getOrDefault(defaultSize, 0)
            result[defaultSize] = currentCount + slotIncrease
        }

        // 2. Apply size increase (e.g. Extended trait: upgrades default size slot to 1 size category larger)
        if (sizeIncrease > 0) {
            val nextSize = when (defaultSize) {
                BatterySize.SMALL -> BatterySize.MEDIUM
                BatterySize.MEDIUM -> BatterySize.LARGE
                BatterySize.LARGE -> BatterySize.INDUSTRIAL
                BatterySize.INDUSTRIAL -> BatterySize.INDUSTRIAL
            }

            if (nextSize != defaultSize) {
                val availableDefaultSlots = result.getOrDefault(defaultSize, 0)
                val slotsToUpgrade = minOf(availableDefaultSlots, sizeIncrease)

                if (slotsToUpgrade > 0) {
                    result[defaultSize] = availableDefaultSlots - slotsToUpgrade
                    val currentNextSizeCount = result.getOrDefault(nextSize, 0)
                    result[nextSize] = currentNextSizeCount + slotsToUpgrade
                }
            }
        }

        return result.filterValues { it > 0 }
    }

    fun calculateWeaponStats(
        type: WeaponType,
        size: WeaponSize,
        damageType: WeaponDamageType?,
        tier: ItemTier,
        selectedTraits: List<WeaponTrait>
    ): CalculatedWeaponStats {
        val base = generateWeaponStats(type, size, tier, damageType)

        var totalDamage = base.damage
        var totalWeight = base.weight
        var totalRange = base.range
        var totalRuneCapacity = base.runeCapacity
        var totalDc = base.dc
        var totalCv = base.cv

        var traitBatterySlotIncrease = 0
        var traitBatterySizeIncrease = 0
        var traitCraftCostModifier = 1.0
        var traitBuyCostModifier = 1.0
        var traitDmgPercentModifier = 1.0
        var traitRangePercentModifier = 1.0

        for (trait in selectedTraits) {
            totalDamage += trait.damageModifier
            traitDmgPercentModifier += trait.damagePercentModifier
            totalWeight += trait.weightModifier
            totalRuneCapacity += trait.runeCapacityModifier
            totalRange += trait.rangeModifier
            traitRangePercentModifier += trait.rangePercentModifier
            traitBatterySlotIncrease += trait.batterySlotIncrease
            traitBatterySizeIncrease += trait.batterySizeIncrease
            totalDc += trait.dcModifier
            totalCv += trait.cvModifier
            traitCraftCostModifier += trait.craftCostModifier
            traitBuyCostModifier += trait.buyCostModifier
        }

        val totalBatterySlots = applyBatteryModifiers(
            baseSlots = base.batterySlots,
            slotIncrease = traitBatterySlotIncrease,
            sizeIncrease = traitBatterySizeIncrease
        )

        totalRange = (totalRange * traitRangePercentModifier).toInt()
        totalDamage = (totalDamage * traitDmgPercentModifier).toInt()

        val totalCraftCost = ceil(base.craftCost.toDouble() * traitCraftCostModifier).toInt()
        val totalBuyCost = ceil(base.buyCost.toDouble() * traitBuyCostModifier).toInt()

        return CalculatedWeaponStats(
            associatedSkillId = base.associatedSkillId,
            damage = max(0, totalDamage),
            damageType = base.damageType,
            weight = if (type == WeaponType.UNARMED) max(0, totalWeight) else max(1, totalWeight),
            range = totalRange,
            runeCapacity = max(0, totalRuneCapacity),
            batterySlots = totalBatterySlots,
            dc = max(0, totalDc),
            cv = max(0, totalCv),
            craftCost = max(0, totalCraftCost),
            buyCost = max(0, totalBuyCost)
        )
    }

    fun formatWeaponRange(
        weaponType: WeaponType?,
        shortRange: Int,
        attachedRunes: List<MagicObject> = emptyList()
    ): String {
        if (weaponType == null) return if (shortRange == 0) "(melee)" else shortRange.toString()
        return when (weaponType) {
            WeaponType.MELEE, WeaponType.UNARMED -> if (shortRange == 0) "Melee" else "$shortRange (melee)"
            WeaponType.BOW, WeaponType.CROSSBOW, WeaponType.DART_GUN, WeaponType.BALLISTIC -> {
                "$shortRange/${shortRange * 2}/${shortRange * 3}"
            }
            WeaponType.MAGIC, WeaponType.ENERGY -> {
                if (attachedRunes.isEmpty()) {
                    "None"
                } else {
                    val maxRuneRange = attachedRunes.maxOfOrNull { it.range } ?: SpellRange.MELEE
                    when (maxRuneRange) {
                        SpellRange.MELEE -> "Melee"
                        SpellRange.SHORT -> shortRange.toString()
                        SpellRange.MEDIUM -> "$shortRange/${shortRange * 2}"
                        SpellRange.LONG -> "$shortRange/${shortRange * 2}/${shortRange * 3}"
                    }
                }
            }
        }
    }

    fun calculateBallisticMpCost(
        size: WeaponSize?,
        selectedTraits: List<WeaponTrait>
    ): Int {
        val baseMp = when (size) {
            WeaponSize.ONE_HANDED -> 2
            WeaponSize.TWO_HANDED -> 3
            WeaponSize.HEAVY -> 5
            null -> 2
        }
        val mpIncrease = selectedTraits.sumOf { it.mpPerShotIncrease }
        val mpDecrease = selectedTraits.sumOf { it.mpPerShotDecrease }
        val finalMp = baseMp.toDouble() * (1.0 + mpIncrease) * (1.0 - mpDecrease)
        return max(1, ceil(finalMp).toInt())
    }

    fun calculateBallisticMpCost(item: InventoryItem): Int {
        val selectedTraits = item.selectedTraitIds.mapNotNull { tId -> ALL_WEAPON_TRAITS.find { it.id == tId } }
        return calculateBallisticMpCost(item.weaponSize, selectedTraits)
    }

    fun getBallisticMockRune(item: InventoryItem): MagicObject? {
        if (item.weaponType != WeaponType.BALLISTIC) return null
        val mpCost = calculateBallisticMpCost(item)
        return MagicObject(
            id = "ballistic_mock_rune_${item.id}",
            name = "Accelerator",
            type = MagicType.RUNE,
            runeType = RuneType.PERMANENT,
            attachedItemId = item.id,
            associatedSkillId = item.associatedSkillId ?: "energy",
            frameId = "",
            glyphId = "",
            overrideMpCost = mpCost,
            shortDescription = "",
            longDescription = ""
        )
    }

    fun getInstalledRunes(item: InventoryItem, allMagicObjects: List<MagicObject>): List<MagicObject> {
        val realRunes = allMagicObjects.filter {
            it.type == MagicType.RUNE && (it.attachedItemId == item.id || item.installedRuneIds.contains(it.id))
        }
        val mockRune = getBallisticMockRune(item)
        return if (mockRune != null) realRunes + mockRune else realRunes
    }
}
