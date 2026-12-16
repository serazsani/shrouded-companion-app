package com.janetseran.shroudedcompanion.data.model

enum class SpellDuration(val displayName: String) {
    INSTANT("Instant"),
    ROUNDS("Rounds"),
    MINUTES("Minutes"),
    TEN_MINUTES("10-Minutes"),
    HOURS("Hours"),
    SIX_HOURS("6-Hours"),
    DAYS("Days"),
    WEEKS("Weeks");

    companion object {
        fun fromString(name: String?): SpellDuration {
            return entries.find { it.name.equals(name, ignoreCase = true) } ?: INSTANT
        }
    }
}
