package com.janetseran.shroudedcompanion.data.model

data class MagicGlyphDefinition(
    val id: String,
    val name: String,
    val damageType: WeaponDamageType? = null,
    val requiredPerkId: String? = null,
    val defaultDuration: SpellDuration = SpellDuration.INSTANT,
    val allowedRanges: List<SpellRange> = listOf(SpellRange.MELEE, SpellRange.SHORT, SpellRange.MEDIUM, SpellRange.LONG),
    val fixedShape: SpellShape? = null,
    val actionTemplate: String,
    val longDescription: String,
    val baseSvPerPotency: Int = 1
)

data class MagicFrameDefinition(
    val id: String,
    val name: String,
    val associatedSkillId: String,
    val requiredPerkId: String? = null,
    val glyphs: List<MagicGlyphDefinition> = emptyList()
)
