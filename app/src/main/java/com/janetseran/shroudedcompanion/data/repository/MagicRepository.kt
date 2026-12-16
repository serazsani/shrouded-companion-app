package com.janetseran.shroudedcompanion.data.repository

import com.janetseran.shroudedcompanion.data.model.MagicFrameDefinition
import com.janetseran.shroudedcompanion.data.model.MagicGlyphDefinition
import com.janetseran.shroudedcompanion.data.model.MagicType
import com.janetseran.shroudedcompanion.data.model.RuneType
import com.janetseran.shroudedcompanion.data.model.SpellDuration
import com.janetseran.shroudedcompanion.data.model.SpellRange
import com.janetseran.shroudedcompanion.data.model.SpellShape
import com.janetseran.shroudedcompanion.data.model.SpellShapeType
import com.janetseran.shroudedcompanion.data.static.MagicFramesData
import kotlin.math.ceil
import kotlin.math.max

data class CalculatedMagicStats(
    val sv: Int,
    val dc: Int,
    val cv: Int,
    val craftCost: Int
)

data class SpellMpCosts(
    val minMp: Int,
    val surecastMp: Int,
    val effectiveBasePower: Int
)

object MagicRepository {

    fun calculateCoherenceForSpell(
        powLevel: Int,
        associatedSkillLevel: Int,
        potency: Int,
        wrap: Int
    ): Int {
        return max(1, powLevel + associatedSkillLevel + potency + wrap)
    }

    fun calculateCoherenceForRune(
        crafterInt: Int,
        crafterRunesSkill: Int,
        potency: Int,
        wrap: Int
    ): Int {
        return max(1, crafterInt + crafterRunesSkill + potency + wrap)
    }

    fun calculateSpellMpCosts(
        sv: Int,
        associatedSkillLevel: Int,
        powLevel: Int,
        useGestures: Boolean = false,
        gestureSkillLevel: Int = 0,
        useVoice: Boolean = false,
        voiceSkillLevel: Int = 0
    ): SpellMpCosts {
        val basePower = associatedSkillLevel + powLevel
        val gestureBonus = if (useGestures) gestureSkillLevel else 0
        val voiceBonus = if (useVoice) voiceSkillLevel else 0
        val effectivePower = basePower + gestureBonus + voiceBonus

        val surecastDeficit = sv - effectivePower
        val surecastMp = if (surecastDeficit <= 0) 0 else ceil(surecastDeficit / 2.0).toInt()

        val minDeficit = (sv - 9) - effectivePower
        val minMp = if (minDeficit <= 0) 0 else ceil(minDeficit / 2.0).toInt()

        return SpellMpCosts(
            minMp = minMp,
            surecastMp = surecastMp,
            effectiveBasePower = effectivePower
        )
    }

    val ALL_MAGIC_FRAMES: List<MagicFrameDefinition> get() = MagicFramesData.ALL_MAGIC_FRAMES


    fun generateShortDescription(
        glyph: MagicGlyphDefinition,
        potency: Int,
        range: SpellRange,
        duration: SpellDuration,
        shape: SpellShape
    ): String {
        val dTypeStr = glyph.damageType?.displayName ?: ""
        val actionPart = glyph.actionTemplate
            .replace("{potency}", potency.toString())
            .replace("{damageType}", dTypeStr)
            .replace("  ", " ")
            .trim()

        val durationPart = when (duration) {
            SpellDuration.INSTANT -> "instantly"
            SpellDuration.ROUNDS -> "every round"
            else -> "every round over ${duration.displayName}"
        }

        val shapePart = if (shape.type.isAreaOfEffect) {
            "in a ${shape.meters} m ${shape.type.displayName}"
        } else {
            "to a single target"
        }

        val rangePart = if (range != SpellRange.MELEE) " up to ${range.displayName} Range" else ""

        return "$actionPart $durationPart $shapePart$rangePart".replace("  ", " ").trim()
    }

    fun getAvailableFramesForSkill(
        skillId: String,
        selectedPerkIds: Set<String>,
        ignorePerks: Boolean = false
    ): List<MagicFrameDefinition> {
        return ALL_MAGIC_FRAMES.filter { frame ->
            frame.associatedSkillId == skillId &&
                    (ignorePerks || frame.requiredPerkId == null || selectedPerkIds.contains(frame.requiredPerkId))
        }
    }

    fun getAvailableGlyphsForFrame(
        frame: MagicFrameDefinition,
        selectedPerkIds: Set<String>,
        ignorePerks: Boolean = false
    ): List<MagicGlyphDefinition> {
        return frame.glyphs.filter { glyph ->
            ignorePerks || glyph.requiredPerkId == null || selectedPerkIds.contains(glyph.requiredPerkId)
        }
    }

    fun calculateMagicObjectStats(
        glyph: MagicGlyphDefinition,
        potency: Int,
        range: SpellRange,
        duration: SpellDuration,
        shape: SpellShape,
        type: MagicType,
        runeType: RuneType? = null,
        wrap: Int = 0
    ): CalculatedMagicStats {
        val baseSv = potency * glyph.baseSvPerPotency

        val durationIncrement = max(0, duration.ordinal - glyph.defaultDuration.ordinal)

        val rangeMod = when (range) {
            SpellRange.MELEE -> 0
            SpellRange.SHORT -> 5
            SpellRange.MEDIUM -> 10
            SpellRange.LONG -> 20
        }

        val durationMod = when (durationIncrement) {
            1 -> 5
            2 -> 25
            3 -> 50
            4 -> 75
            5 -> 100
            6 -> 150
            7 -> 200
            else -> 0
        }

        val shapeMod = shape.type.svPerM * shape.meters

        // Each point of Wrap increases SV by +2
        val rawSv = max(1, baseSv + rangeMod + durationMod + shapeMod + (wrap * 2))

        val wrapDcBonus = if (type == MagicType.RUNE && wrap > 0) 2 else 0
        val wrapCvBonus = if (type == MagicType.RUNE) wrap * 2 else 0
        val wrapCostBonus = if (type == MagicType.RUNE) wrap * 5 else 0

        val baseDc = 5 +
                glyph.baseSvPerPotency +
                (if (range != SpellRange.MELEE) 3 else 0) +
                (if (durationIncrement != 0) 5 else 0) +
                (if (shape.type != SpellShapeType.SINGLE_TARGET) 3 else 0) +
                wrapDcBonus

        val baseCv = 10 +
                glyph.baseSvPerPotency * 2 +
                (if (range != SpellRange.MELEE) 10 else 0) +
                (if (durationIncrement != 0) 20 else 0) +
                (if (shape.type != SpellShapeType.SINGLE_TARGET) 10 else 0) +
                wrapCvBonus

        val baseCraftCost = glyph.baseSvPerPotency * 5 +
                (if (range != SpellRange.MELEE) 10 else 0) +
                (if (durationIncrement != 0) 20 else 0) +
                (if (shape.type != SpellShapeType.SINGLE_TARGET) 10 else 0) +
                wrapCostBonus

        if (type == MagicType.RUNE && runeType == RuneType.SINGLE_USE) {
            val singleSv = max(1, rawSv)
            val singleDc = max(1, baseDc - 5)
            val singleCv = max(1, baseCv / 2)
            val singleCost = max(0, baseCraftCost / 5)
            return CalculatedMagicStats(sv = singleSv, dc = singleDc, cv = singleCv, craftCost = singleCost)
        }

        return CalculatedMagicStats(
            sv = rawSv,
            dc = baseDc,
            cv = baseCv,
            craftCost = baseCraftCost
        )
    }
}
