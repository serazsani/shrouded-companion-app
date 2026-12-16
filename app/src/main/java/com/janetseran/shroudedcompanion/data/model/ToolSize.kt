package com.janetseran.shroudedcompanion.data.model

enum class ToolSize(val displayName: String) {
    PORTABLE("Portable"),
    STATIONARY("Stationary");

    companion object {
        fun fromString(name: String?): ToolSize? {
            if (name == null) return null
            return entries.find { it.name.equals(name, ignoreCase = true) || it.displayName.equals(name, ignoreCase = true) }
        }
    }
}
