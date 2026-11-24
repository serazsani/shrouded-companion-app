package com.example.shroudedcompanion.data.model

data class CharacterAttributes(
    val rawLevels: Map<AttributeKey, Int> = defaultRawLevels(),
    val currentValues: Map<AttributeKey, Int> = emptyMap()
) {
    companion object {
        const val TOTAL_CREATION_POINTS = 50
        const val MIN_ATTRIBUTE_VALUE = 1
        const val MAX_ATTRIBUTE_VALUE = 13
        const val POST_CREATION_MIN = 0
        const val POST_CREATION_MAX = 20

        fun defaultRawLevels(): Map<AttributeKey, Int> {
            return AttributeKey.entries.associateWith { key ->
                if (key == AttributeKey.IGR) 0 else 1
            }
        }

        fun getCumulativeCost(level: Int): Int {
            if (level <= 0) return 0
            var total = 0
            for (lvl in 1..level) {
                total += when {
                    lvl <= 10 -> 1
                    lvl == 11 -> 2
                    lvl == 12 -> 3
                    lvl == 13 -> 4
                    else -> 5
                }
            }
            return total
        }

        fun getMuscleCompositionModifiers(scale: HybridizationScale): Map<AttributeKey, Int> {
            return when (scale) {
                HybridizationScale.PURE_HUMAN -> mapOf(
                    AttributeKey.AGI to 2,
                    AttributeKey.STR to -1
                )
                HybridizationScale.MOSTLY_HUMAN -> mapOf(
                    AttributeKey.AGI to 1,
                    AttributeKey.VIT to 1,
                    AttributeKey.STR to -1
                )
                HybridizationScale.PURE_GRAY -> mapOf(
                    AttributeKey.VIT to 1
                )
                HybridizationScale.MOSTLY_SHADE -> mapOf(
                    AttributeKey.STR to 1,
                    AttributeKey.VIT to 1,
                    AttributeKey.AGI to -1
                )
                HybridizationScale.PURE_SHADE -> mapOf(
                    AttributeKey.STR to 2,
                    AttributeKey.AGI to -1
                )
            }
        }
    }

    fun getModifier(key: AttributeKey, muscleScale: HybridizationScale): Int {
        return getMuscleCompositionModifiers(muscleScale)[key] ?: 0
    }

    fun getRawLevel(key: AttributeKey): Int {
        if (!key.isSpendable) return key.defaultBase
        return rawLevels[key] ?: 1
    }

    fun getFinalBaseValue(key: AttributeKey, muscleScale: HybridizationScale): Int {
        if (!key.isSpendable) return key.defaultBase
        val raw = getRawLevel(key)
        val mod = getModifier(key, muscleScale)
        return raw + mod
    }

    fun isMuscleScaleValid(scale: HybridizationScale): Boolean {
        for (key in AttributeKey.entries) {
            if (!key.isSpendable) continue
            val raw = getRawLevel(key)
            val mod = getModifier(key, scale)
            val finalVal = raw + mod
            if (finalVal < MIN_ATTRIBUTE_VALUE || finalVal > MAX_ATTRIBUTE_VALUE) {
                return false
            }
        }
        return true
    }

    fun getTotalPointsSpent(): Int {
        return AttributeKey.entries
            .filter { it.isSpendable }
            .sumOf { getCumulativeCost(getRawLevel(it)) }
    }

    fun getCurrentValue(key: AttributeKey, muscleScale: HybridizationScale): Int {
        if (currentValues.containsKey(key)) {
            return currentValues[key] ?: getFinalBaseValue(key, muscleScale)
        }
        return getFinalBaseValue(key, muscleScale)
    }
}
