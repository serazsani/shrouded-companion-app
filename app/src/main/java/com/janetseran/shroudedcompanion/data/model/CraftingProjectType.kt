package com.janetseran.shroudedcompanion.data.model

enum class CraftingProjectType(val displayName: String) {
    CREATION("Creation Project"),
    REPAIR_DAMAGED("Repair: Damaged"),
    REPAIR_BROKEN("Repair: Broken"),
    POTION_PREPARATION("Potion: Preparation"),
    POTION_DISTILLATION("Potion: Distillation");

    companion object {
        fun fromString(name: String?): CraftingProjectType {
            return entries.find { it.name.equals(name, ignoreCase = true) } ?: CREATION
        }
    }
}
