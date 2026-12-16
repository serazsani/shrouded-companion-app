package com.janetseran.shroudedcompanion.data.model

enum class MagicType(val displayName: String) {
    SPELL("Spell"),
    RUNE("Rune");

    companion object {
        fun fromString(name: String?): MagicType {
            return entries.find { it.name.equals(name, ignoreCase = true) } ?: SPELL
        }
    }
}
