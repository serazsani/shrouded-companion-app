package com.janetseran.shroudedcompanion.data.model

enum class ArmorType(val displayName: String) {
    SOFT("Soft Armor"),
    HARD("Hard Armor");

    companion object {
        fun fromString(name: String?): ArmorType? {
            return entries.find { it.name.equals(name, ignoreCase = true) }
        }
    }
}
