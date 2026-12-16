package com.janetseran.shroudedcompanion.data.model

enum class ItemCategory(val displayName: String, val isEquippable: Boolean) {
    WEAPONS("Weapons", true),
    ARMOR_SHIELDS("Armor & Shields", true),
    ACCESSORIES("Accessories", true),
    BATTERIES("Batteries", false),
    TOOLS("Tools", false),
    FORGERY("Forgery", false),
    POTIONS("Potions", false),
    OTHER_LOOT("Other / Loot", false);

    companion object {
        fun fromString(name: String?): ItemCategory {
            if (name == null) return OTHER_LOOT
            if (name.equals("WEAPONS_SHIELDS", ignoreCase = true)) return WEAPONS
            if (name.equals("ARMOR", ignoreCase = true)) return ARMOR_SHIELDS
            return entries.find { it.name.equals(name, ignoreCase = true) } ?: OTHER_LOOT
        }
    }
}
