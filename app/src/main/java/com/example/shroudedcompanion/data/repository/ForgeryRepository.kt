package com.example.shroudedcompanion.data.repository

import com.example.shroudedcompanion.data.model.ItemTier
import kotlin.math.ceil
import kotlin.math.max

enum class ForgeryType(val displayName: String) {
    DISGUISE("Disguise"),
    ART_COPY("Art copy"),
    SECURITY_ITEM("Security item"),
    FALSIFIED_DOCUMENT("Falsified document");

    companion object {
        fun fromString(name: String?): ForgeryType {
            if (name == null) return DISGUISE
            return entries.find { it.name.equals(name, ignoreCase = true) } ?: DISGUISE
        }
    }
}

enum class DisguiseTier(val displayName: String, val equivalentItemTier: ItemTier) {
    FALSE_IDENTITY("False identity", ItemTier.BASIC),
    GROUP_IDENTITY("Group identity", ItemTier.DECENT),
    PERSONA("Persona", ItemTier.GREAT);

    companion object {
        fun fromString(name: String?): DisguiseTier {
            if (name == null) return FALSE_IDENTITY
            return entries.find { it.name.equals(name, ignoreCase = true) } ?: FALSE_IDENTITY
        }
    }
}

enum class ArtCopyTier(val displayName: String, val equivalentItemTier: ItemTier) {
    STYLE_COPY("Style copy", ItemTier.BASIC),
    PIECE_COPY("Piece copy", ItemTier.DECENT);

    companion object {
        fun fromString(name: String?): ArtCopyTier {
            if (name == null) return STYLE_COPY
            return entries.find { it.name.equals(name, ignoreCase = true) } ?: STYLE_COPY
        }
    }
}

enum class SecurityItemTier(val displayName: String, val maxTraits: Int, val equivalentItemTier: ItemTier) {
    MINIMAL("Minimal", 1, ItemTier.MAKESHIFT),
    BASIC("Basic", 2, ItemTier.BASIC),
    ADVANCED("Advanced", 2, ItemTier.DECENT),
    CORPORATE("Corporate", 3, ItemTier.GREAT),
    MAXIMUM("Maximum", 3, ItemTier.TOP_TIER);

    companion object {
        fun fromString(name: String?): SecurityItemTier {
            if (name == null) return MINIMAL
            return entries.find { it.name.equals(name, ignoreCase = true) } ?: MINIMAL
        }
    }
}

enum class OriginalArtQuality(val displayName: String) {
    ROUGH("Rough"),
    POLISHED("Polished"),
    MASTERPIECE("Masterpiece");

    companion object {
        fun fromString(name: String?): OriginalArtQuality {
            if (name == null) return ROUGH
            return entries.find { it.name.equals(name, ignoreCase = true) } ?: ROUGH
        }
    }
}

data class ForgeryTrait(
    val id: String,
    val name: String,
    val description: String,
    val applicableToDisguise: Boolean = true,
    val applicableToSecurity: Boolean = true,
    val dcModifier: Int = 0,
    val cvModifier: Int = 0,
    val craftCostModifier: Double = 0.0
)

data class ForgeryStats(
    val dc: Int,
    val cv: Int,
    val craftCost: Int,
    val totalRevealDc: Int = 0
)

object ForgeryRepository {

    val ALL_FORGERY_TRAITS: List<ForgeryTrait> = listOf(
        ForgeryTrait(
            id = "magical_signature_copy",
            name = "Magical Signature Copy",
            description = "Copies magical essence imprints or aura signatures to bypass mystical scanners and aura detection.",
            applicableToDisguise = true,
            applicableToSecurity = true,
            dcModifier = 3,
            cvModifier = 25,
            craftCostModifier = 0.30
        ),
        ForgeryTrait(
            id = "biometric_replication",
            name = "Biometric Replication",
            description = "Includes synthetic DNA, dermal ridges, or retinal spoofing for advanced biometric scanners.",
            applicableToDisguise = true,
            applicableToSecurity = true,
            dcModifier = 2,
            cvModifier = 20,
            craftCostModifier = 0.25
        ),
        ForgeryTrait(
            id = "voice_synthesizer",
            name = "Voice Synthesizer",
            description = "Incorporates vocal tract modifiers or acoustic modulation to mimic specific voice cadence and frequency.",
            applicableToDisguise = true,
            applicableToSecurity = false,
            dcModifier = 2,
            cvModifier = 15,
            craftCostModifier = 0.20
        ),
        ForgeryTrait(
            id = "thermal_masking",
            name = "Thermal Masking",
            description = "Regulates surface heat emission to disguise bodily or hardware thermal signatures against infrared detection.",
            applicableToDisguise = true,
            applicableToSecurity = true,
            dcModifier = 2,
            cvModifier = 15,
            craftCostModifier = 0.20
        ),
        ForgeryTrait(
            id = "dynamic_response_pattern",
            name = "Dynamic Response Pattern",
            description = "Adapts state or credentials dynamically when actively probed by security protocols or interrogators.",
            applicableToDisguise = true,
            applicableToSecurity = true,
            dcModifier = 3,
            cvModifier = 30,
            craftCostModifier = 0.35
        ),
        ForgeryTrait(
            id = "encrypted_core",
            name = "Encrypted Core",
            description = "Hardware encryption layers that resist physical tamper, signal interception, and digital extraction.",
            applicableToDisguise = false,
            applicableToSecurity = true,
            dcModifier = 2,
            cvModifier = 20,
            craftCostModifier = 0.25
        ),
        ForgeryTrait(
            id = "micro_texture_finish",
            name = "Micro-Texture Finish",
            description = "High-precision surface micro-etching that mimics natural wear, material grain, and physical feel.",
            applicableToDisguise = true,
            applicableToSecurity = true,
            dcModifier = 1,
            cvModifier = 10,
            craftCostModifier = 0.15
        ),
        ForgeryTrait(
            id = "self_destruct_wipe",
            name = "Self-Destruct Wipe",
            description = "Safely disintegrates or overwrites internal credentials upon unauthorized breach or failed access attempt.",
            applicableToDisguise = true,
            applicableToSecurity = true,
            dcModifier = 2,
            cvModifier = 15,
            craftCostModifier = 0.20
        ),
        ForgeryTrait(
            id = "holographic_overlay",
            name = "Holographic Overlay",
            description = "Projects dynamic sub-dermal or surface visual overlays to alter fine visual details and light reflections.",
            applicableToDisguise = true,
            applicableToSecurity = true,
            dcModifier = 2,
            cvModifier = 20,
            craftCostModifier = 0.25
        )
    )

    fun getTraitsForType(forgeryType: ForgeryType): List<ForgeryTrait> {
        return when (forgeryType) {
            ForgeryType.DISGUISE -> ALL_FORGERY_TRAITS.filter { it.applicableToDisguise }
            ForgeryType.SECURITY_ITEM -> ALL_FORGERY_TRAITS.filter { it.applicableToSecurity }
            else -> emptyList()
        }
    }

    fun calculateForgeryStats(
        type: ForgeryType,
        disguiseTier: DisguiseTier = DisguiseTier.FALSE_IDENTITY,
        artCopyTier: ArtCopyTier = ArtCopyTier.STYLE_COPY,
        securityTier: SecurityItemTier = SecurityItemTier.MINIMAL,
        originalArtQuality: OriginalArtQuality = OriginalArtQuality.ROUGH,
        originalArtSkillLevel: Int = 1,
        baseRevealDc: Int = 0,
        revealDcBonus: Int = 0,
        selectedTraits: List<ForgeryTrait> = emptyList()
    ): ForgeryStats {
        val totalRevealDc = max(0, baseRevealDc + revealDcBonus)
        val traitDcSum = selectedTraits.sumOf { it.dcModifier }
        val traitCvSum = selectedTraits.sumOf { it.cvModifier }
        val traitCostPercentSum = selectedTraits.sumOf { it.craftCostModifier }
        val craftCostMultiplier = 1.0 + traitCostPercentSum

        return when (type) {
            ForgeryType.DISGUISE -> {
                val (baseDc, baseCv, costMultiplierByTier) = when (disguiseTier) {
                    DisguiseTier.FALSE_IDENTITY -> Triple(5 + 2 * revealDcBonus, 25 + 5 * revealDcBonus, 3)
                    DisguiseTier.GROUP_IDENTITY -> Triple(10 + 3 * revealDcBonus, 100 + 10 * revealDcBonus, 5)
                    DisguiseTier.PERSONA -> Triple(15 + 4 * revealDcBonus, 200 + 20 * revealDcBonus, 10)
                }

                val finalDc = max(1, baseDc + traitDcSum)
                val finalCv = max(1, baseCv + traitCvSum)
                val baseCraftCost = costMultiplierByTier * totalRevealDc
                val finalCraftCost = max(0, ceil(baseCraftCost * craftCostMultiplier).toInt())

                ForgeryStats(
                    dc = finalDc,
                    cv = finalCv,
                    craftCost = finalCraftCost,
                    totalRevealDc = totalRevealDc
                )
            }
            ForgeryType.ART_COPY -> {
                val qualityDcBonus = when (artCopyTier) {
                    ArtCopyTier.STYLE_COPY -> when (originalArtQuality) {
                        OriginalArtQuality.ROUGH -> 0
                        OriginalArtQuality.POLISHED -> 5
                        OriginalArtQuality.MASTERPIECE -> 10
                    }
                    ArtCopyTier.PIECE_COPY -> when (originalArtQuality) {
                        OriginalArtQuality.ROUGH -> 5
                        OriginalArtQuality.POLISHED -> 10
                        OriginalArtQuality.MASTERPIECE -> 15
                    }
                }

                val baseDc = when (artCopyTier) {
                    ArtCopyTier.STYLE_COPY -> 5 + (originalArtSkillLevel / 2) + qualityDcBonus + revealDcBonus
                    ArtCopyTier.PIECE_COPY -> 10 + originalArtSkillLevel + qualityDcBonus + revealDcBonus
                }

                val baseCv = when (originalArtQuality) {
                    OriginalArtQuality.ROUGH -> 25
                    OriginalArtQuality.POLISHED -> 200
                    OriginalArtQuality.MASTERPIECE -> 1000
                }
                val bonusCv = ceil(baseCv * 0.10 * revealDcBonus).toInt()
                val finalCv = max(1, baseCv + bonusCv)

                val baseCraftCost = when (artCopyTier) {
                    ArtCopyTier.STYLE_COPY -> when (originalArtQuality) {
                        OriginalArtQuality.ROUGH -> 5
                        OriginalArtQuality.POLISHED -> 25
                        OriginalArtQuality.MASTERPIECE -> 100
                    }
                    ArtCopyTier.PIECE_COPY -> when (originalArtQuality) {
                        OriginalArtQuality.ROUGH -> 10
                        OriginalArtQuality.POLISHED -> 50
                        OriginalArtQuality.MASTERPIECE -> 200
                    }
                }
                val bonusCraftCost = ceil(baseCraftCost * 0.10 * revealDcBonus).toInt()
                val finalCraftCost = max(0, baseCraftCost + bonusCraftCost)

                ForgeryStats(
                    dc = max(1, baseDc),
                    cv = finalCv,
                    craftCost = finalCraftCost,
                    totalRevealDc = totalRevealDc
                )
            }
            ForgeryType.SECURITY_ITEM -> {
                val (baseDc, baseCv, baseCraftCost) = when (securityTier) {
                    SecurityItemTier.MINIMAL -> Triple(5, 25, 10)
                    SecurityItemTier.BASIC -> Triple(10, 50, 25)
                    SecurityItemTier.ADVANCED -> Triple(15, 100, 50)
                    SecurityItemTier.CORPORATE -> Triple(20, 200, 100)
                    SecurityItemTier.MAXIMUM -> Triple(25, 500, 500)
                }

                val finalDc = max(1, baseDc + traitDcSum)
                val finalCv = max(1, baseCv + traitCvSum)
                val finalCraftCost = max(0, ceil(baseCraftCost * craftCostMultiplier).toInt())

                ForgeryStats(
                    dc = finalDc,
                    cv = finalCv,
                    craftCost = finalCraftCost,
                    totalRevealDc = 0
                )
            }
            ForgeryType.FALSIFIED_DOCUMENT -> {
                val finalDc = max(1, 5 + 3 * revealDcBonus)
                val finalCv = max(1, 25 + 10 * revealDcBonus)
                val finalCraftCost = max(0, 10 + 5 * revealDcBonus)

                ForgeryStats(
                    dc = finalDc,
                    cv = finalCv,
                    craftCost = finalCraftCost,
                    totalRevealDc = totalRevealDc
                )
            }
        }
    }
}
