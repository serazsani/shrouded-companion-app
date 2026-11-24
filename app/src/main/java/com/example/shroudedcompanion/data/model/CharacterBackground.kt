package com.example.shroudedcompanion.data.model

data class CharacterBackground(
    val muscleComposition: HybridizationScale = HybridizationScale.PURE_HUMAN,
    val skinComposition: HybridizationScale = HybridizationScale.PURE_HUMAN,
    val blood_type: HybridizationScale = HybridizationScale.PURE_HUMAN,
    val sight: HybridizationScale = HybridizationScale.PURE_HUMAN,
    val lightShadowVulnerability: HybridizationScale = HybridizationScale.PURE_HUMAN,
    val lightShadowMagic: HybridizationScale = HybridizationScale.PURE_HUMAN,
    val birthplace: String = "",
    val occupation: String = "",
    val physicalAge: Int? = null,
    val realAge: Int? = null,
    val appearance: String = "",
    val isCreationFinalized: Boolean = false
)
