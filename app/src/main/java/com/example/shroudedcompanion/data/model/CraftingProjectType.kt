package com.example.shroudedcompanion.data.model

enum class CraftingProjectType(val displayName: String) {
    CREATION("Creation Project"),
    REPAIR_DAMAGED("Repair: Damaged"),
    REPAIR_BROKEN("Repair: Broken");

    companion object {
        fun fromString(name: String?): CraftingProjectType {
            return entries.find { it.name.equals(name, ignoreCase = true) } ?: CREATION
        }
    }
}
