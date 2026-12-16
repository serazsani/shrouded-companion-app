package com.janetseran.shroudedcompanion.data.model

enum class BatterySize(val displayName: String, val level: Int,val sizeMultiplier: Double, val weight: Int) {
    SMALL("Small", 1,1.0, 0),
    MEDIUM("Medium", 2,1.5, 0),
    LARGE("Large", 3,2.0, 1),
    INDUSTRIAL("Industrial",4, 3.0, 2);

    companion object {
        fun fromString(name: String?): BatterySize {
            return entries.find { it.name.equals(name, ignoreCase = true) } ?: SMALL
        }
    }
}
