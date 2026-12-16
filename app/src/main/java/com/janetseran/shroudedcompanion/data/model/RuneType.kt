package com.janetseran.shroudedcompanion.data.model

enum class RuneType(val displayName: String) {
    PERMANENT("Permanent"),
    SINGLE_USE("Single-Use");

    companion object {
        fun fromString(name: String?): RuneType? {
            return entries.find { it.name.equals(name, ignoreCase = true) }
        }
    }
}
