package com.janetseran.shroudedcompanion.data.model

data class EncounterTrait(
    val id: String,
    val name: String,
    val description: String,
    val cost: Int = 1,
    val allowMultiple: Boolean = false,
    val applicableBaselines: List<EncounterBaselineType> = listOf(EncounterBaselineType.ANIMAL, EncounterBaselineType.CONSTRUCT),
    val hpBonus: Int = 0,
    val hpBonusPerRating: Int = 0,
    val caBonus: Int = 0,
    val naturalDmgBonus: Int = 0,
    val damageReduction: DamageReduction = DamageReduction(),
    val physDrPerRating: Int = 0,
    val elementalDrPoolPerRating: Int = 0,
    val maxStrength: Int = 13,
    val extraRuneSlots: Int = 0,
    val isSize: Boolean = false,
    val isDoubleVit: Boolean = true,
    val isMagicalBeast: Boolean = false,
    val isAgileStrike: Boolean = false,
    val extraNotes: String = ""
)
