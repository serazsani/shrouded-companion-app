package com.janetseran.shroudedcompanion.data.model

enum class ShieldSize(val displayName: String) {
    SMALL("Small Shield"),
    MEDIUM("Medium Shield"),
    LARGE("Large Shield");

    companion object {
        fun fromString(name: String?): ShieldSize? {
            return entries.find { it.name.equals(name, ignoreCase = true) }
        }
    }
}
