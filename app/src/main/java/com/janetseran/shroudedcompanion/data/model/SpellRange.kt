package com.janetseran.shroudedcompanion.data.model

enum class SpellRange(val displayName: String) {
    MELEE("Melee"),
    SHORT("Short"),
    MEDIUM("Medium"),
    LONG("Long");

    companion object {
        fun fromString(name: String?): SpellRange {
            return entries.find { it.name.equals(name, ignoreCase = true) } ?: MELEE
        }
    }
}
