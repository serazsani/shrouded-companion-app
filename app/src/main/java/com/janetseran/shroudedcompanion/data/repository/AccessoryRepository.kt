package com.janetseran.shroudedcompanion.data.repository

import com.janetseran.shroudedcompanion.data.model.ItemTier

data class AccessoryStats(
    val runeCapacity: Int,
    val dc: Int,
    val cv: Int,
    val craftCost: Int,
    val buyCost: Int
)

object AccessoryRepository {
    fun calculateAccessoryStats(tier: ItemTier): AccessoryStats {
        val runeCapacity = when (tier) {
            ItemTier.MAKESHIFT -> 10
            ItemTier.BASIC -> 15
            ItemTier.DECENT -> 25
            ItemTier.GREAT -> 35
            ItemTier.TOP_TIER -> 50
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
            ItemTier.MAKESHIFT -> 10
            ItemTier.BASIC -> 25
            ItemTier.DECENT -> 50
            ItemTier.GREAT -> 100
            ItemTier.TOP_TIER -> 250
        }
        val buyCost = when (tier) {
            ItemTier.MAKESHIFT -> 40
            ItemTier.BASIC -> 100
            ItemTier.DECENT -> 200
            ItemTier.GREAT -> 400
            ItemTier.TOP_TIER -> 1000
        }
        return AccessoryStats(runeCapacity, dc, cv, craftCost, buyCost)
    }
}
