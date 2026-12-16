package com.janetseran.shroudedcompanion.data.repository

import com.janetseran.shroudedcompanion.data.model.ArmorStats
import com.janetseran.shroudedcompanion.data.model.ArmorTrait
import com.janetseran.shroudedcompanion.data.model.ArmorTraitCategory
import com.janetseran.shroudedcompanion.data.model.ArmorType
import com.janetseran.shroudedcompanion.data.model.BatterySize
import com.janetseran.shroudedcompanion.data.model.CalculatedArmorStats
import com.janetseran.shroudedcompanion.data.model.CalculatedShieldStats
import com.janetseran.shroudedcompanion.data.model.ItemTier
import com.janetseran.shroudedcompanion.data.model.ShieldSize
import com.janetseran.shroudedcompanion.data.model.ShieldStats
import com.janetseran.shroudedcompanion.data.model.ShieldTrait
import com.janetseran.shroudedcompanion.data.static.ArmorTraitsData
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max

object ArmorRepository {

    val ALL_ARMOR_TRAITS: List<ArmorTrait> get() = ArmorTraitsData.ALL_ARMOR_TRAITS
    val ALL_SHIELD_TRAITS: List<ShieldTrait> get() = ArmorTraitsData.ALL_SHIELD_TRAITS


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
