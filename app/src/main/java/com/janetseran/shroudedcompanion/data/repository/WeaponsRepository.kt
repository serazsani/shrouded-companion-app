package com.janetseran.shroudedcompanion.data.repository

import com.janetseran.shroudedcompanion.data.model.BatterySize
import com.janetseran.shroudedcompanion.data.model.CalculatedWeaponStats
import com.janetseran.shroudedcompanion.data.model.InventoryItem
import com.janetseran.shroudedcompanion.data.model.ItemTier
import com.janetseran.shroudedcompanion.data.model.MagicObject
import com.janetseran.shroudedcompanion.data.model.MagicType
import com.janetseran.shroudedcompanion.data.model.RuneType
import com.janetseran.shroudedcompanion.data.model.SpellRange
import com.janetseran.shroudedcompanion.data.model.WeaponDamageType
import com.janetseran.shroudedcompanion.data.model.WeaponSize
import com.janetseran.shroudedcompanion.data.model.WeaponStats
import com.janetseran.shroudedcompanion.data.model.WeaponTrait
import com.janetseran.shroudedcompanion.data.model.WeaponTraitCategory
import com.janetseran.shroudedcompanion.data.model.WeaponType
import com.janetseran.shroudedcompanion.data.static.WeaponTraitsData
import kotlin.math.ceil
import kotlin.math.max

object WeaponsRepository {

    val ALL_WEAPON_TRAITS: List<WeaponTrait> get() = WeaponTraitsData.ALL_WEAPON_TRAITS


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
