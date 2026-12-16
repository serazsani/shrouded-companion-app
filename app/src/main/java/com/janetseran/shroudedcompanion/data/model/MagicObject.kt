package com.janetseran.shroudedcompanion.data.model

import java.util.UUID
import kotlin.math.ceil

data class MagicObject(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val type: MagicType,
    val runeType: RuneType? = null,
    val isEquipped: Boolean = false,
    val attachedItemId: String? = null,
    val associatedSkillId: String,
    val frameId: String,
    val glyphId: String,
    val potency: Int = 1,
    val wrap: Int = 0,
    val crafterInt: Int = 5,
    val crafterRunesSkill: Int = 5,
    val coherence: Int = 0,
    val useGestures: Boolean = false,
    val useVoice: Boolean = false,
    val range: SpellRange = SpellRange.MELEE,
    val duration: SpellDuration = SpellDuration.INSTANT,
    val shape: SpellShape = SpellShape(),
    val sv: Int = 0,
    val dc: Int = 0,
    val cv: Int = 0,
    val craftCost: Int = 0,
    val shortDescription: String = "",
    val longDescription: String = "",
    val userComment: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val overrideMpCost: Int? = null
) {
    val complexity: Int get() = dc
    val mpCost: Int get() = overrideMpCost ?: maxOf(1, ceil(sv / 5.0).toInt())
}
