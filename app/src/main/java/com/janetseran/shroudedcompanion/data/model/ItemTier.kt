package com.janetseran.shroudedcompanion.data.model

enum class ItemTier(val level: Int, val displayName: String) {
    MAKESHIFT(1, "Makeshift"),
    BASIC(2, "Basic"),
    DECENT(3, "Decent"),
    GREAT(4, "Great"),
    TOP_TIER(5, "Top Tier");

    val isMasterworkAllowed: Boolean get() = level >= 3

    companion object {
        fun fromString(name: String?): ItemTier {
            return entries.find { it.name.equals(name, ignoreCase = true) } ?: BASIC
        }
    }
}
