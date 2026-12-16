package com.janetseran.shroudedcompanion.data.repository

import com.janetseran.shroudedcompanion.data.model.BatterySize
import com.janetseran.shroudedcompanion.data.model.BatteryStats
import com.janetseran.shroudedcompanion.data.model.BatteryTrait
import com.janetseran.shroudedcompanion.data.model.CalculatedBatteryStats
import com.janetseran.shroudedcompanion.data.model.ItemTier
import com.janetseran.shroudedcompanion.data.static.BatteryTraitsData
import kotlin.math.floor
import kotlin.math.max

object BatteryRepository {

    val ALL_BATTERY_TRAITS: List<BatteryTrait> get() = BatteryTraitsData.ALL_BATTERY_TRAITS

    fun generateBatteryStats(tier: ItemTier, size: BatterySize): BatteryStats {
        val binding = when (tier) {
            ItemTier.MAKESHIFT -> 1.0
            ItemTier.BASIC -> 1.0
            ItemTier.DECENT -> 2.0
            ItemTier.GREAT -> 2.0
            ItemTier.TOP_TIER -> 3.0
        }

        val baseCapacityMultiplier = when (tier) {
            ItemTier.MAKESHIFT -> 20
            ItemTier.BASIC -> 22
            ItemTier.DECENT -> 24
            ItemTier.GREAT -> 26
            ItemTier.TOP_TIER -> 30
        }

        val mpCapacity = floor(baseCapacityMultiplier.toDouble() * size.sizeMultiplier).toInt()
        val weight = size.weight

        val dc = when (tier) {
            ItemTier.MAKESHIFT -> 5
            ItemTier.BASIC -> 10
            ItemTier.DECENT -> 15
            ItemTier.GREAT -> 20
            ItemTier.TOP_TIER -> 25
        }

        val cv = when (tier) {
            ItemTier.MAKESHIFT -> 25*size.level
            ItemTier.BASIC -> 50*size.level
            ItemTier.DECENT -> 75*size.level
            ItemTier.GREAT -> 150*size.level
            ItemTier.TOP_TIER -> 250*size.level
        }

        val craftCost = when (tier) {
            ItemTier.MAKESHIFT -> 5*size.level
            ItemTier.BASIC -> 10*size.level
            ItemTier.DECENT -> 25*size.level
            ItemTier.GREAT -> 50*size.level
            ItemTier.TOP_TIER -> 100*size.level
        }

        val buyCost = craftCost * 4

        return BatteryStats(binding, mpCapacity, weight, dc, cv, craftCost, buyCost)
    }

    fun calculateBatteryStats(
        tier: ItemTier,
        size: BatterySize,
        selectedTrait: BatteryTrait?
    ): CalculatedBatteryStats {
        val base = generateBatteryStats(tier, size)

        val totalBinding = max(0.0, base.binding + (selectedTrait?.bindingBonus ?: 0.0))
        val totalMpCapacity = max(0, base.mpCapacity + ((selectedTrait?.capacityBonus ?: 0) * size.level))
        val weight = size.weight

        val dcBonus = if (selectedTrait != null) 5 else 0
        val cvBonus = if (selectedTrait != null) 20 * size.level else 0
        val craftCostBonus = if (selectedTrait != null) 20 * size.level else 0
        val buyCostBonus = if (selectedTrait != null) 60 * size.level else 0

        return CalculatedBatteryStats(
            binding = totalBinding,
            mpCapacity = totalMpCapacity,
            weight = weight,
            dc = max(1, base.dc + dcBonus),
            cv = max(1, base.cv + cvBonus),
            craftCost = max(0, base.craftCost + craftCostBonus),
            buyCost = max(0, base.buyCost + buyCostBonus)
        )
    }
}
