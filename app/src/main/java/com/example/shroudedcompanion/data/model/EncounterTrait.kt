package com.example.shroudedcompanion.data.model

data class EncounterTrait(
    val id: String,
    val name: String,
    val description: String,
    val cost: Int = 1,
    val allowMultiple: Boolean = false,
    val applicableBaselines: List<EncounterBaselineType> = listOf(EncounterBaselineType.ANIMAL, EncounterBaselineType.CONSTRUCT),
    val hpBonus: Int = 0,
    val damageReduction: DamageReduction = DamageReduction(),
    val extraNotes: String = ""
)
