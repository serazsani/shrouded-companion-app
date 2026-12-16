package com.janetseran.shroudedcompanion.data.model

data class WeaponStats(
    val associatedSkillId: String,
    val damage: Int,
    val damageType: WeaponDamageType? = null,
    val weight: Int,
    val range: Int,
    val runeCapacity: Int,
    val batterySlots: Map<BatterySize, Int> = emptyMap(),
    val dc: Int,
    val cv: Int,
    val craftCost: Int,
    val buyCost: Int
)

data class CalculatedWeaponStats(
    val associatedSkillId: String,
    val damage: Int,
    val damageType: WeaponDamageType? = null,
    val weight: Int,
    val range: Int,
    val runeCapacity: Int,
    val batterySlots: Map<BatterySize, Int> = emptyMap(),
    val dc: Int,
    val cv: Int,
    val craftCost: Int,
    val buyCost: Int
)
