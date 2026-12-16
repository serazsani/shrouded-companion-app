package com.janetseran.shroudedcompanion.data.model

data class BatteryStats(
    val binding: Double,
    val mpCapacity: Int,
    val weight: Int,
    val dc: Int,
    val cv: Int,
    val craftCost: Int,
    val buyCost: Int
)

data class CalculatedBatteryStats(
    val binding: Double,
    val mpCapacity: Int,
    val weight: Int,
    val dc: Int,
    val cv: Int,
    val craftCost: Int,
    val buyCost: Int
)
