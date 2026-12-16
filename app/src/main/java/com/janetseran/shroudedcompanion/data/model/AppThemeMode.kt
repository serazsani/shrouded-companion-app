package com.janetseran.shroudedcompanion.data.model

enum class AppThemeMode(val label: String) {
    SYSTEM_DEFAULT("System Default"),
    LIGHT("Light"),
    DARK("Dark");

    companion object {
        fun fromString(value: String?): AppThemeMode {
            return entries.firstOrNull { it.name == value } ?: SYSTEM_DEFAULT
        }
    }
}
