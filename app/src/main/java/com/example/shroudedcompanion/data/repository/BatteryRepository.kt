package com.example.shroudedcompanion.data.repository

import com.example.shroudedcompanion.data.model.BatterySize
import com.example.shroudedcompanion.data.model.BatteryStats
import com.example.shroudedcompanion.data.model.BatteryTrait
import com.example.shroudedcompanion.data.model.CalculatedBatteryStats
import com.example.shroudedcompanion.data.model.ItemTier
import kotlin.math.floor
import kotlin.math.max

object BatteryRepository {

    val ALL_BATTERY_TRAITS: List<BatteryTrait> = listOf(
        BatteryTrait(
            id = "battery_attractive",
            name = "Attractive",
            description = "The battery passively recharges using ambient magic energy, restoring 1 MP per quality every 10 minutes."
        ),
        BatteryTrait(
            id = "battery_data",
            name = "Data",
            description = "The battery can be used to store data provided by sensor glyphs, but cannot be used for power (Binding is 0). This data can be transferred into the battery via a linked rune, or with the Spellcraft: Transfer skill.",
            bindingBonus = -99.0
        ),
        BatteryTrait(
            id = "battery_dense",
            name = "Dense",
            description = "Capacity increases by 5 × size.",
            capacityBonus = 5
        ),
        BatteryTrait(
            id = "battery_overcharged",
            name = "Overcharged",
            description = "The battery’s binding level becomes infinite – it can spend all of its capacity in a single turn – but every time a rune powered by the battery is used, roll MP Used + d10 against the rune’s coherence: if the roll is higher, the rune becomes Overloaded.",
            bindingBonus = 99.0
        ),
        BatteryTrait(
            id = "battery_stabilized",
            name = "Stabilized",
            description = "The Coherence of any rune powered by the battery increases by the battery’s quality (1 to 5)"
        )
    )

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
