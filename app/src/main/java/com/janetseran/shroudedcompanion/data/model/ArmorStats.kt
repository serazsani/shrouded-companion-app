package com.janetseran.shroudedcompanion.data.model

data class ArmorStats(
    val physicalDr: Int,
    val elementalDrPool: Int,
    val weight: Int,
    val runeCapacity: Int,
    val batterySlots: Map<BatterySize, Int> = emptyMap(),
    val dc: Int,
    val cv: Int,
    val craftCost: Int,
    val buyCost: Int
)

data class CalculatedArmorStats(
    val physicalDr: Int,
    val elementalDrPool: Int,
    val universalDr: Int,
    val weight: Int,
    val runeCapacity: Int,
    val batterySlots: Map<BatterySize, Int> = emptyMap(),
    val dc: Int,
    val cv: Int,
    val craftCost: Int,
    val buyCost: Int
)

data class ShieldStats(
    val shieldValue: Int,
    val weight: Int,
    val runeCapacity: Int,
    val batterySlots: Map<BatterySize, Int> = emptyMap(),
    val dc: Int,
    val cv: Int,
    val craftCost: Int,
    val buyCost: Int
)

data class CalculatedShieldStats(
    val shieldValue: Int,
    val elementalDrPool: Int,
    val weight: Int,
    val runeCapacity: Int,
    val batterySlots: Map<BatterySize, Int> = emptyMap(),
    val dc: Int,
    val cv: Int,
    val craftCost: Int,
    val buyCost: Int
)
