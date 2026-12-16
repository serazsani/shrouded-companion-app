package com.janetseran.shroudedcompanion.data.static

import com.janetseran.shroudedcompanion.data.repository.ForgeryTrait

object ForgeryTraitsData {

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
}
