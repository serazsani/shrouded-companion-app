package com.example.shroudedcompanion.data.repository

import kotlin.math.ceil
import kotlin.math.max

enum class PotionType(val displayName: String) {
    SPELL_EMULATION("Spell Emulation"),
    MAGIC_STORING("Magic Storing"),
    POISON("Poison"),
    ALCOHOL("Alcohol");

    companion object {
        fun fromString(name: String?): PotionType {
            if (name == null) return SPELL_EMULATION
            return entries.find { it.name.equals(name, ignoreCase = true) } ?: SPELL_EMULATION
        }
    }
}

enum class PoisonTargetType {
    SPECIFIC_SKILL,
    SKILL_GROUP,
    ATTRIBUTE,
    NONE
}

enum class PoisonEffectType(
    val displayName: String,
    val poisonValue: Int,
    val targetType: PoisonTargetType
) {
    DISADVANTAGE_PER_3_POTENCY_SKILL(
        "1 Disadvantage per 3 potency for a specific skill",
        2,
        PoisonTargetType.SPECIFIC_SKILL
    ),
    REDUCE_SKILL_LEVEL_PER_POTENCY(
        "Reduce effective skill level of a specific skill per potency",
        3,
        PoisonTargetType.SPECIFIC_SKILL
    ),
    DISADVANTAGE_PER_3_POTENCY_SKILL_GROUP(
        "1 Disadvantage per 3 potency for a Skill Group",
        5,
        PoisonTargetType.SKILL_GROUP
    ),
    DISADVANTAGE_PER_3_POTENCY_ATTRIBUTE_SKILLS(
        "1 Disadvantage per 3 potency for all skills related to an Attribute",
        6,
        PoisonTargetType.ATTRIBUTE
    ),
    REDUCE_ATTRIBUTE_LEVEL_PER_POTENCY(
        "Reduce effective level of an Attribute per potency (except Vitality, POW, IGR)",
        10,
        PoisonTargetType.ATTRIBUTE
    ),
    DISADVANTAGE_PER_3_POTENCY_ALL_SKILLS(
        "1 Disadvantage per 3 potency to all skills",
        10,
        PoisonTargetType.NONE
    ),
    REDUCE_VITALITY_PER_POTENCY(
        "Reduce effective Vitality by 1 per potency",
        15,
        PoisonTargetType.NONE
    ),
    REDUCE_ALL_SKILLS_PER_POTENCY(
        "Reduce effective level of all skills per potency",
        15,
        PoisonTargetType.NONE
    ),
    REDUCE_POWER_PER_POTENCY(
        "Reduce effective Power by 1 per potency",
        20,
        PoisonTargetType.NONE
    );

    companion object {
        fun fromString(name: String?): PoisonEffectType {
            if (name == null) return DISADVANTAGE_PER_3_POTENCY_SKILL
            return entries.find { it.name.equals(name, ignoreCase = true) } ?: DISADVANTAGE_PER_3_POTENCY_SKILL
        }
    }
}

data class PotionTrait(
    val id: String,
    val name: String,
    val description: String,
    val applicableToEmulation: Boolean = true,
    val applicableToMagicStoring: Boolean = true,
    val applicableToPoison: Boolean = true,
    val requiresMedicantPerk: Boolean = false,
    val dcModifier: Int = 0,
    val cvPercentModifier: Double = 0.0,
    val craftCostFlat: Int = 0,
    val volumeIncrementOz: Int = 0,
    val reducesVolumeQuarter: Boolean = false,
    val isMedicine: Boolean = false
)

data class CalculatedPotionStats(
    val prepDc: Int,
    val prepCvPerPortion: Int,
    val prepCraftCostPerPortion: Int,
    val distillDc: Int,
    val distillCvPerPortion: Int,
    val volumePerPortionOz: Double,
    val buyCostPerPortion: Int,
    val resistanceDcDisplay: String,
    val effectDescription: String
)

object PotionRepository {

    val ALL_POTION_TRAITS: List<PotionTrait> = listOf(
        PotionTrait(
            id = "medicine",
            name = "Medicine",
            description = "Converts the emulation potion into a concentrated medicinal dose of 1 oz. Increases Prep DC by SV/potency, Distill DC by potency, and doubles Prep & Distill CV.",
            applicableToEmulation = true,
            applicableToMagicStoring = false,
            applicableToPoison = false,
            requiresMedicantPerk = true,
            isMedicine = true
        ),
        PotionTrait(
            id = "long_shelf_life",
            name = "Long Shelf Life",
            description = "Prevents chemical or magical degradation over long periods of storage.",
            dcModifier = 1,
            cvPercentModifier = 0.10,
            craftCostFlat = 5
        ),
        PotionTrait(
            id = "concentrated_extract",
            name = "Concentrated Extract",
            description = "Reduces final volume per portion by 1/4 calculated after other volume increments.",
            dcModifier = 2,
            cvPercentModifier = 0.25,
            craftCostFlat = 10,
            reducesVolumeQuarter = true
        ),
        PotionTrait(
            id = "masked_taste",
            name = "Masked Taste",
            description = "Conceals the bitter or pungent odor and flavor of active ingredients.",
            dcModifier = 2,
            cvPercentModifier = 0.15,
            craftCostFlat = 5
        ),
        PotionTrait(
            id = "stabilized_emulsion",
            name = "Stabilized Emulsion",
            description = "Prevents separation of active ingredients under extreme temperature fluctuations.",
            dcModifier = 1,
            cvPercentModifier = 0.15,
            craftCostFlat = 5
        ),
        PotionTrait(
            id = "fast_acting_catalyst",
            name = "Fast-Acting Catalyst",
            description = "Accelerates metabolic absorption upon contact, ingestion, or administration (+1 oz volume).",
            dcModifier = 2,
            cvPercentModifier = 0.25,
            craftCostFlat = 15,
            volumeIncrementOz = 1
        ),
        PotionTrait(
            id = "painful",
            name = "Painful",
            description = "Causes severe localized pain and shock upon administration.",
            applicableToEmulation = false,
            applicableToMagicStoring = false,
            applicableToPoison = true,
            dcModifier = 2,
            cvPercentModifier = 0.20,
            craftCostFlat = 10
        ),
        PotionTrait(
            id = "odorless_volatile",
            name = "Odorless Volatile",
            description = "Makes the poison completely odorless and colorless, rendering it undetectable in food or drink.",
            applicableToEmulation = false,
            applicableToMagicStoring = false,
            applicableToPoison = true,
            dcModifier = 3,
            cvPercentModifier = 0.25,
            craftCostFlat = 15
        )
    )

    fun getTraitsForType(potionType: PotionType, hasMedicantPerk: Boolean = false): List<PotionTrait> {
        if (potionType == PotionType.ALCOHOL) return emptyList()
        return ALL_POTION_TRAITS.filter { trait ->
            val typeMatch = when (potionType) {
                PotionType.SPELL_EMULATION -> trait.applicableToEmulation
                PotionType.MAGIC_STORING -> trait.applicableToMagicStoring
                PotionType.POISON -> trait.applicableToPoison
                PotionType.ALCOHOL -> false
            }
            val perkMatch = !trait.requiresMedicantPerk || hasMedicantPerk
            typeMatch && perkMatch
        }
    }

    fun getTasteDescriptor(taste: Int): String {
        return when (taste.coerceIn(1, 10)) {
            1 -> "foul tasting"
            2 -> "harsh tasting"
            3 -> "bitter and unrefined"
            4 -> "plain tasting"
            5 -> "decent tasting"
            6 -> "smooth tasting"
            7 -> "flavorful and rich"
            8 -> "delightfully aromatic"
            9 -> "exquisite"
            10 -> "heavenly masterwork"
            else -> "decent tasting"
        }
    }

    fun generatePoisonEffectDescription(
        effectType: PoisonEffectType,
        potency: Int,
        targetName: String = ""
    ): String {
        val safePotency = max(1, potency)
        val disCount = safePotency / 3

        return when (effectType) {
            PoisonEffectType.DISADVANTAGE_PER_3_POTENCY_SKILL -> {
                val tStr = targetName.ifBlank { "a specific skill" }
                if (disCount > 0) "Causes $disCount Disadvantage(s) (1 per 3 potency) to $tStr skill."
                else "Causes 1 Disadvantage per 3 potency to $tStr skill."
            }
            PoisonEffectType.REDUCE_SKILL_LEVEL_PER_POTENCY -> {
                val tStr = targetName.ifBlank { "a specific skill" }
                "Reduces effective skill level of $tStr by $safePotency."
            }
            PoisonEffectType.DISADVANTAGE_PER_3_POTENCY_SKILL_GROUP -> {
                val tStr = targetName.ifBlank { "a Skill Group" }
                if (disCount > 0) "Causes $disCount Disadvantage(s) (1 per 3 potency) to all $tStr skills."
                else "Causes 1 Disadvantage per 3 potency to all $tStr skills."
            }
            PoisonEffectType.DISADVANTAGE_PER_3_POTENCY_ATTRIBUTE_SKILLS -> {
                val tStr = targetName.ifBlank { "an Attribute" }
                if (disCount > 0) "Causes $disCount Disadvantage(s) (1 per 3 potency) to all skills associated with $tStr."
                else "Causes 1 Disadvantage per 3 potency to all skills associated with $tStr."
            }
            PoisonEffectType.REDUCE_ATTRIBUTE_LEVEL_PER_POTENCY -> {
                val tStr = targetName.ifBlank { "an Attribute" }
                "Reduces effective level of $tStr by $safePotency."
            }
            PoisonEffectType.DISADVANTAGE_PER_3_POTENCY_ALL_SKILLS -> {
                if (disCount > 0) "Causes $disCount Disadvantage(s) (1 per 3 potency) to all skills."
                else "Causes 1 Disadvantage per 3 potency to all skills."
            }
            PoisonEffectType.REDUCE_VITALITY_PER_POTENCY -> {
                "Reduces effective Vitality by $safePotency (1 per potency)."
            }
            PoisonEffectType.REDUCE_ALL_SKILLS_PER_POTENCY -> {
                "Reduces effective level of all skills by $safePotency (1 per potency)."
            }
            PoisonEffectType.REDUCE_POWER_PER_POTENCY -> {
                "Reduces effective Power by $safePotency (1 per potency)."
            }
        }
    }

    private fun calculateFinalVolume(
        rawBaseVolumeOz: Double,
        selectedTraits: List<PotionTrait>
    ): Double {
        val hasMedicine = selectedTraits.any { it.isMedicine }
        if (hasMedicine) return 1.0

        val addedOz = selectedTraits.sumOf { it.volumeIncrementOz }
        val volWithIncrements = rawBaseVolumeOz + addedOz

        val hasQuarterReduction = selectedTraits.any { it.reducesVolumeQuarter }
        val finalVol = if (hasQuarterReduction) volWithIncrements * 0.75 else volWithIncrements

        return max(1.0, ceil(finalVol))
    }

    fun calculateSpellEmulationStats(
        totalSv: Int,
        svPerPotency: Int,
        skillDifficulty: Double,
        durationIncrement: Int,
        durationSvMod: Int = 0,
        potency: Int,
        resistanceDcBonus: Int = 1,
        crafterInt: Int = 5,
        crafterPotionsSkill: Int = 5,
        hasLastingEffects: Boolean = false,
        hasPotent: Boolean = false,
        hasHarmacist: Boolean = false,
        spellShortDescription: String = "",
        selectedTraits: List<PotionTrait> = emptyList()
    ): CalculatedPotionStats {
        val maxResistBonus = if (hasHarmacist) 20 else 10
        val safeBonus = resistanceDcBonus.coerceIn(1, maxResistBonus)

        val effectivePotency = if (hasPotent) potency + (potency / 3) else potency
        val baseResistDc = crafterInt.coerceIn(1, 13) + crafterPotionsSkill.coerceIn(1, 10) + effectivePotency + safeBonus

        val cvSv = if (hasLastingEffects) max(1, totalSv - durationSvMod) else totalSv
        val bonusResistCv = if (hasHarmacist) 0 else (5 * safeBonus)

        val traitDc = selectedTraits.sumOf { it.dcModifier }
        val traitCvPct = selectedTraits.sumOf { it.cvPercentModifier }
        val traitCraftCostFlat = selectedTraits.sumOf { it.craftCostFlat }

        val hasMedicine = selectedTraits.any { it.isMedicine }
        val medicinePrepDc = if (hasMedicine) svPerPotency else 0
        val medicineDistillDc = if (hasMedicine) potency else 0
        val medicineCvMultiplier = if (hasMedicine) 2.0 else 1.0

        val rawPrepCost = (totalSv / 10.0 * skillDifficulty) + (5 * safeBonus) + traitCraftCostFlat
        val prepCraftCost = max(0, ceil(rawPrepCost).toInt())

        val prepDc = max(1, 5 + svPerPotency + max(0, durationIncrement) + safeBonus + traitDc + medicinePrepDc)
        val prepCv = max(1, ceil((cvSv + bonusResistCv) * (1.0 + traitCvPct) * medicineCvMultiplier).toInt())

        val distillDc = max(1, 5 + svPerPotency + potency + medicineDistillDc)
        val distillCv = max(1, ceil(((cvSv / 25.0) * skillDifficulty) * (1.0 + traitCvPct) * medicineCvMultiplier).toInt())

        val rawVolumeOz = max(1.0, ceil(potency / 2.0))
        val finalVolumeOz = calculateFinalVolume(rawVolumeOz, selectedTraits)

        val buyCost = (2 * prepCraftCost) + (5 * selectedTraits.size)

        val effDesc = if (hasPotent && effectivePotency > potency) {
            "$spellShortDescription (Potent Perk: Effective Potency $effectivePotency)"
        } else {
            spellShortDescription.ifBlank { "Emulates a magical spell effect." }
        }

        return CalculatedPotionStats(
            prepDc = prepDc,
            prepCvPerPortion = prepCv,
            prepCraftCostPerPortion = prepCraftCost,
            distillDc = distillDc,
            distillCvPerPortion = distillCv,
            volumePerPortionOz = finalVolumeOz,
            buyCostPerPortion = buyCost,
            resistanceDcDisplay = "$baseResistDc",
            effectDescription = effDesc
        )
    }

    fun calculateMagicStoringStats(
        svLimit: Int,
        resistanceDcBonus: Int = 1,
        crafterInt: Int = 5,
        crafterPotionsSkill: Int = 5,
        hasPotent: Boolean = false,
        hasHarmacist: Boolean = false,
        selectedTraits: List<PotionTrait> = emptyList()
    ): CalculatedPotionStats {
        val safeLimit = max(1, svLimit)
        val maxResistBonus = if (hasHarmacist) 20 else 10
        val safeBonus = resistanceDcBonus.coerceIn(1, maxResistBonus)

        val baseResistDc = crafterInt.coerceIn(1, 13) + crafterPotionsSkill.coerceIn(1, 10) + safeBonus
        val resistDisplay = "$baseResistDc + Potency"

        val bonusResistCv = if (hasHarmacist) 0 else (5 * safeBonus)

        val traitDc = selectedTraits.sumOf { it.dcModifier }
        val traitCvPct = selectedTraits.sumOf { it.cvPercentModifier }
        val traitCraftCostFlat = selectedTraits.sumOf { it.craftCostFlat }

        val rawPrepCost = (safeLimit / 20.0) + (5 * safeBonus) + traitCraftCostFlat
        val prepCraftCost = max(0, ceil(rawPrepCost).toInt())

        val prepDc = max(1, 5 + ceil(safeLimit / 25.0).toInt() + traitDc)
        val prepCv = max(1, ceil(((safeLimit / 5.0) + bonusResistCv) * (1.0 + traitCvPct)).toInt())

        val distillDc = max(1, 5 + ceil(2.0 * safeLimit / 25.0).toInt() + safeBonus)
        val distillCv = max(1, ceil(((safeLimit / 2.0) + bonusResistCv) * (1.0 + traitCvPct)).toInt())

        val svPerOz = if (hasPotent) 35.0 else 25.0
        val rawVolumeOz = max(1.0, ceil(safeLimit / svPerOz))
        val finalVolumeOz = calculateFinalVolume(rawVolumeOz, selectedTraits)

        val buyCost = (2 * prepCraftCost) + (5 * selectedTraits.size)

        return CalculatedPotionStats(
            prepDc = prepDc,
            prepCvPerPortion = prepCv,
            prepCraftCostPerPortion = prepCraftCost,
            distillDc = distillDc,
            distillCvPerPortion = distillCv,
            volumePerPortionOz = finalVolumeOz,
            buyCostPerPortion = buyCost,
            resistanceDcDisplay = resistDisplay,
            effectDescription = "Stores a spell of up to $safeLimit spellcasting value."
        )
    }

    fun calculatePoisonStats(
        potency: Int,
        poisonEffect: PoisonEffectType,
        targetName: String = "",
        resistanceDcBonus: Int = 1,
        crafterInt: Int = 5,
        crafterPotionsSkill: Int = 5,
        hasPotent: Boolean = false,
        hasHarmacist: Boolean = false,
        selectedTraits: List<PotionTrait> = emptyList()
    ): CalculatedPotionStats {
        val safePotency = max(1, potency)
        val effectivePotency = if (hasPotent) safePotency + (safePotency / 3) else safePotency
        val maxResistBonus = if (hasHarmacist) 20 else 10
        val safeBonus = resistanceDcBonus.coerceIn(1, maxResistBonus)
        val poisonVal = poisonEffect.poisonValue

        val bonusResistCv = if (hasHarmacist) 0 else (5 * safeBonus)

        val traitDc = selectedTraits.sumOf { it.dcModifier }
        val traitCvPct = selectedTraits.sumOf { it.cvPercentModifier }
        val traitCraftCostFlat = selectedTraits.sumOf { it.craftCostFlat }

        val baseResistDc = crafterInt.coerceIn(1, 13) + crafterPotionsSkill.coerceIn(1, 10) + effectivePotency + safeBonus

        val rawPrepCost = ((safePotency * poisonVal) + (5 * safeBonus) + traitCraftCostFlat).toDouble()
        val prepCraftCost = max(0, ceil(rawPrepCost).toInt())

        val prepDc = max(1, 5 + poisonVal + effectivePotency + safeBonus + traitDc)
        val prepCv = max(1, ceil(((safePotency * poisonVal) + bonusResistCv) * (1.0 + traitCvPct)).toInt())

        val distillDc = max(1, 5 + poisonVal + safePotency + safeBonus)
        val distillCv = max(1, ceil(((2 * safePotency * poisonVal) + bonusResistCv) * (1.0 + traitCvPct)).toInt())

        val rawVolumeOz = max(1.0, ceil((poisonVal + safePotency) / 4.0))
        val finalVolumeOz = calculateFinalVolume(rawVolumeOz, selectedTraits)

        val buyCost = (2 * prepCraftCost) + (5 * selectedTraits.size)

        val baseEffectDesc = generatePoisonEffectDescription(poisonEffect, effectivePotency, targetName)
        val effectDesc = if (hasPotent && effectivePotency > safePotency) {
            "$baseEffectDesc (Potent Perk: Effective Potency $effectivePotency)"
        } else {
            baseEffectDesc
        }

        return CalculatedPotionStats(
            prepDc = prepDc,
            prepCvPerPortion = prepCv,
            prepCraftCostPerPortion = prepCraftCost,
            distillDc = distillDc,
            distillCvPerPortion = distillCv,
            volumePerPortionOz = finalVolumeOz,
            buyCostPerPortion = buyCost,
            resistanceDcDisplay = "$baseResistDc",
            effectDescription = effectDesc
        )
    }

    fun calculateAlcoholStats(
        taste: Int,
        alcoholPerOz: Double,
        portionSizeOz: Double
    ): CalculatedPotionStats {
        val safeTaste = taste.coerceIn(1, 10)
        val safeAlc = alcoholPerOz.coerceIn(0.1, 5.0)
        val safePortionSize = max(1.0, ceil(portionSizeOz.coerceIn(1.0, 10.0)))

        val rawPrepCost = (safeTaste * safeTaste * safeAlc) * safePortionSize
        val prepCraftCost = max(0, ceil(rawPrepCost).toInt())

        val prepDc = max(1, 5 + safeTaste * 2)
        val prepCv = max(1, ceil(2.0 * safeTaste * safeTaste * safePortionSize).toInt())

        val distillDc = max(1, 5 + ceil(5.0 * safeAlc).toInt())
        val distillCv = max(1, ceil(5.0 * (safeAlc * safePortionSize)).toInt())

        val buyCost = 2 * prepCraftCost

        val tasteText = getTasteDescriptor(safeTaste)
        val effectDesc = "${safePortionSize.toInt()} ounces of a $tasteText drink."

        return CalculatedPotionStats(
            prepDc = prepDc,
            prepCvPerPortion = prepCv,
            prepCraftCostPerPortion = prepCraftCost,
            distillDc = distillDc,
            distillCvPerPortion = distillCv,
            volumePerPortionOz = safePortionSize,
            buyCostPerPortion = buyCost,
            resistanceDcDisplay = "",
            effectDescription = effectDesc
        )
    }
}
