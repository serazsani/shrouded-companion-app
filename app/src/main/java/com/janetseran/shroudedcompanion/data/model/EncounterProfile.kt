package com.janetseran.shroudedcompanion.data.model

import java.util.UUID

data class EncounterProfile(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val baselineType: EncounterBaselineType,
    val challengeRating: ChallengeRating,
    val selectedTraitIds: List<String> = emptyList(),
    val attributes: CharacterAttributes = CharacterAttributes(),
    val skills: CharacterSkills = CharacterSkills(),
    val assignedWeaponId: String? = null,
    val assignedSoftArmorId: String? = null,
    val assignedHardArmorId: String? = null,
    val assignedRuneIds: List<String> = emptyList(),
    val allocatedElementalDr: Map<String, Int> = emptyMap(),
    val userComment: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
