package com.janetseran.shroudedcompanion.data.model

enum class EncounterBaselineType(val displayName: String) {
    ANIMAL("Animal"),
    CONSTRUCT("Construct"),
    PERSON("Person (NPC)");

    companion object {
        fun fromString(value: String?): EncounterBaselineType {
            return entries.find { it.name.equals(value, ignoreCase = true) || it.displayName.equals(value, ignoreCase = true) }
                ?: PERSON
        }
    }
}
