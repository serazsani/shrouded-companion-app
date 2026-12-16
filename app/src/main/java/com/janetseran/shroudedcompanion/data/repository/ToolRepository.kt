package com.janetseran.shroudedcompanion.data.repository

import com.janetseran.shroudedcompanion.data.model.ItemTier
import com.janetseran.shroudedcompanion.data.model.ToolSize
import com.janetseran.shroudedcompanion.data.model.ToolTrait
import com.janetseran.shroudedcompanion.data.model.WeaponTraitCategory
import com.janetseran.shroudedcompanion.data.static.ToolTraitsData
import kotlin.math.ceil
import kotlin.math.max

data class ToolStats(
    val size: ToolSize,
    val tier: ItemTier,
    val skillBonus: Int,
    val maxTraits: Int,
    val dc: Int,
    val cv: Int,
    val craftCost: Int,
    val buyCost: Int
)

object ToolRepository {
    val ALL_TOOL_TRAITS: List<ToolTrait> get() = ToolTraitsData.ALL_TOOL_TRAITS


    fun getTraitsForTier(tier: ItemTier): List<ToolTrait> {
        return ALL_TOOL_TRAITS.filter { trait ->
            trait.category != WeaponTraitCategory.MASTERWORK || tier.isMasterworkAllowed
        }
    }

    fun calculateToolStats(
        size: ToolSize,
        tier: ItemTier,
        selectedTraits: List<ToolTrait>
    ): ToolStats {
        val baseBonus = when (size) {
            ToolSize.PORTABLE -> when (tier) {
                ItemTier.MAKESHIFT -> 0
                ItemTier.BASIC -> 1
                ItemTier.DECENT -> 2
                ItemTier.GREAT -> 2
                ItemTier.TOP_TIER -> 3
            }
            ToolSize.STATIONARY -> when (tier) {
                ItemTier.MAKESHIFT -> 1
                ItemTier.BASIC -> 2
                ItemTier.DECENT -> 3
                ItemTier.GREAT -> 4
                ItemTier.TOP_TIER -> 5
            }
        }

        val maxTraits = when (size) {
            ToolSize.PORTABLE -> when (tier) {
                ItemTier.MAKESHIFT -> 0
                ItemTier.BASIC -> 0
                ItemTier.DECENT -> 1
                ItemTier.GREAT -> 2
                ItemTier.TOP_TIER -> 2
            }
            ToolSize.STATIONARY -> when (tier) {
                ItemTier.MAKESHIFT -> 0
                ItemTier.BASIC -> 1
                ItemTier.DECENT -> 2
                ItemTier.GREAT -> 3
                ItemTier.TOP_TIER -> 5
            }
        }

        val baseDc = when (tier) {
                ItemTier.MAKESHIFT -> 5
                ItemTier.BASIC -> 10
                ItemTier.DECENT -> 15
                ItemTier.GREAT -> 20
                ItemTier.TOP_TIER -> 25
            }

        val baseCv = when (size) {
            ToolSize.PORTABLE -> when (tier) {
                ItemTier.MAKESHIFT -> 10
                ItemTier.BASIC -> 25
                ItemTier.DECENT -> 50
                ItemTier.GREAT -> 100
                ItemTier.TOP_TIER -> 250
            }
            ToolSize.STATIONARY -> when (tier) {
                ItemTier.MAKESHIFT -> 25
                ItemTier.BASIC -> 50
                ItemTier.DECENT -> 100
                ItemTier.GREAT -> 250
                ItemTier.TOP_TIER -> 500
            }
        }

        val baseCraftCost = when (size) {
            ToolSize.PORTABLE -> when (tier) {
                ItemTier.MAKESHIFT -> 5
                ItemTier.BASIC -> 25
                ItemTier.DECENT -> 50
                ItemTier.GREAT -> 100
                ItemTier.TOP_TIER -> 500
            }
            ToolSize.STATIONARY -> when (tier) {
                ItemTier.MAKESHIFT -> 25
                ItemTier.BASIC -> 100
                ItemTier.DECENT -> 250
                ItemTier.GREAT -> 500
                ItemTier.TOP_TIER -> 2500
            }
        }

        val baseBuyCost = baseCraftCost * 4

        var totalBonus = baseBonus
        var totalDc = baseDc
        var totalCv = baseCv
        var craftCostMultiplier = 1.0
        var buyCostMultiplier = 1.0

        for (trait in selectedTraits) {
            totalBonus += trait.skillBonusModifier
            totalDc += trait.dcModifier
            totalCv += trait.cvModifier
            craftCostMultiplier += trait.craftCostModifier
            buyCostMultiplier += trait.buyCostModifier
        }

        val finalDc = max(1, totalDc)
        val finalCv = max(1, totalCv)
        val finalCraftCost = max(0, ceil(baseCraftCost * craftCostMultiplier).toInt())
        val finalBuyCost = max(0, ceil(baseBuyCost * buyCostMultiplier).toInt())

        return ToolStats(
            size = size,
            tier = tier,
            skillBonus = totalBonus,
            maxTraits = maxTraits,
            dc = finalDc,
            cv = finalCv,
            craftCost = finalCraftCost,
            buyCost = finalBuyCost
        )
    }
}
