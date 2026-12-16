package com.janetseran.shroudedcompanion.data.model

enum class WeaponSize(val displayName: String) {
    ONE_HANDED("One-Handed"),
    TWO_HANDED("Two-Handed"),
    HEAVY("Heavy");

    companion object {
        fun fromString(name: String?): WeaponSize {
            return entries.find { it.name.equals(name, ignoreCase = true) } ?: ONE_HANDED
        }
    }
}
