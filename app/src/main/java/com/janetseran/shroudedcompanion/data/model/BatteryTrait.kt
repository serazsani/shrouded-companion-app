package com.janetseran.shroudedcompanion.data.model

data class BatteryTrait(
    val id: String,
    val name: String,
    val description: String,
    val bindingBonus: Double = 0.0,
    val capacityBonus: Int = 0
)
