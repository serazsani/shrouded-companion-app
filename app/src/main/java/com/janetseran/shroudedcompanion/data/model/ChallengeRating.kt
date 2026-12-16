package com.janetseran.shroudedcompanion.data.model

enum class ChallengeRating(
    val displayName: String,
    val defaultTraitPoints: Int
) {
    WEAK("Weak", 1),
    BASIC("Basic", 2),
    STANDARD("Standard", 3),
    ELITE("Elite", 5),
    CHAMPION("Champion", 8);

    companion object {
        fun fromString(value: String?): ChallengeRating {
            return entries.find { it.name.equals(value, ignoreCase = true) || it.displayName.equals(value, ignoreCase = true) }
                ?: STANDARD
        }
    }
}
