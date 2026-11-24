package com.example.shroudedcompanion.data.repository

import com.example.shroudedcompanion.data.model.CharacterProfile
import com.example.shroudedcompanion.data.model.CharacterSkills
import com.example.shroudedcompanion.data.model.MagicFrameDefinition
import com.example.shroudedcompanion.data.model.MagicGlyphDefinition
import com.example.shroudedcompanion.data.model.MagicType
import com.example.shroudedcompanion.data.model.RuneType
import com.example.shroudedcompanion.data.model.SpellDuration
import com.example.shroudedcompanion.data.model.SpellRange
import com.example.shroudedcompanion.data.model.SpellShape
import com.example.shroudedcompanion.data.model.SpellShapeType
import com.example.shroudedcompanion.data.model.WeaponDamageType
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

    val ALL_MAGIC_FRAMES: List<MagicFrameDefinition> = listOf(
        MagicFrameDefinition(
            id = "frame_alchemy_inorganic",
            name = "Alchemy > Inorganic",
            associatedSkillId = "alchemy",
            glyphs = listOf(
                MagicGlyphDefinition(
                    id = "glyph_alchemy_inorganic_create",
                    name = "Create",
                    allowedRanges = listOf(SpellRange.MELEE, SpellRange.SHORT),
                    actionTemplate = "Create 0.1 × {potency} weight of inorganic material",
                    longDescription =                     "▪ Can only be used in Melee range. The Reaching Alchemy perk allows adding Short range.\n" +
                            "▪ Specific type of matter defined by image. Only 1 type of matter can be created by a single casting, alloys and composites can only be created by linking multiple Create glyphs.\n" +
                            "▪ Allows creating 0.1 weight value of inorganic matter per potency.",
                    baseSvPerPotency = 200,
                ),
                MagicGlyphDefinition(
                    id = "glyph_alchemy_inorganic_destroy",
                    name = "Destroy",
                    allowedRanges = listOf(SpellRange.MELEE, SpellRange.SHORT),
                    actionTemplate = "Destroy 0.1 × {potency} weight of inorganic material",
                    longDescription =                     "▪ Destroyed object must fit into the Shape of the spell.\n" +
                            "▪ Can only be used in Melee range. The Reaching Alchemy perk allows adding Short range.\n" +
                            "▪ Allows destroying 0.1 weight value of inorganic matter per potency.\n" +
                            "▪ Can store the details of the destroyed object as data: 1 point of magic energy per weight value if stored on a data crystal. This data can be used as the image of a Shape or Restore glyph: for Shape glyphs, this adds 2 Advantages to the crafting check.\n" +
                            "▪ When more than 25% of an item’s weight is Destroyed, it becomes Damaged. When more than 50% of an item’s weight is Destroyed, it becomes Broken. Completely Destroyed items cannot be repaired except with a Restore glyph.",
                    baseSvPerPotency = 30,
                ),
                MagicGlyphDefinition(
                    id = "glyph_alchemy_inorganic_shape",
                    name = "Shape",
                    defaultDuration = SpellDuration.ROUNDS,
                    allowedRanges = listOf(SpellRange.MELEE, SpellRange.SHORT),
                    actionTemplate = "Shape 0.1 × {potency} weight or roll crafting checks with +{potency} modifier",
                    longDescription =                     "▪ Specific shape defined by image.\n" +
                            "▪ The final object must fit into the Shape of the spell.\n" +
                            "▪ Can only be used in Melee range. The Reaching Alchemy perk allows adding Short range.\n" +
                            "▪ Allows shaping inorganic matter into simple – cube, sphere, cylinder, etc. – shapes: without any additional rolls, shaping 0.1 weight value per potency per round).\n" +
                            "▪ Alternatively, use this glyph to speed up a crafting process. Roll Art, Craft, Forgery, Potions or Runes + POW (the relevant skill needs to be trained) and add the spell’s Potency to this check when crafting an item in this way. This replaces the default time interval of crafting with rounds and this interval cannot be changed to modify the crafting DC. When a Shape Rune is used this way, the effective POW and crafting skill are also equal to Potency.\n" +
                            "▪ Can also be used to change the state of matter without changing its temperature. For this, no crafting check is needed: the spell can change 0.1 weight value of inorganic matter per potency per round between solid, liquid and gaseous forms. If the matter is unstable in the new state it is put in, it reverts back when the spell ends. This reversion cannot happen inside a living creature – the matter is expelled from their body before it reverts.\n" +
                            "▪ With the Penetration perk, it can be used to shape equipment worn by a target: for this, roll Alchemy + POW every round and sum the results: once it reaches half of the CV of the item based on quality (special materials double it), it becomes Damaged; once it reaches the full CV of the item, it becomes Broken. The same method can be used without the perk to damage or break items not worn by others.",
                    baseSvPerPotency = 10,
                ),
                MagicGlyphDefinition(
                    id = "glyph_alchemy_inorganic_restore",
                    name = "Restore",
                    requiredPerkId = "alchemy5b",
                    defaultDuration = SpellDuration.ROUNDS,
                    allowedRanges = listOf(SpellRange.MELEE, SpellRange.SHORT),
                    actionTemplate = "Restore 0.1 × {potency} weight of recently destroyed inorganic material",
                    longDescription =                     "▪ Specific object defined by Image.\n" +
                            "▪ The final object must fit into the Shape of the spell.\n" +
                            "▪ Can only be used in Melee range. The Reaching Alchemy perk allows adding Short range.\n" +
                            "▪ Can only be used on items that were Destroyed less than 1 minute ago.\n" +
                            "▪ Allows recreating 0.1 weight value of inorganic matter per potency per round, already in its original shape without needing crafting checks. It can also restore parts of an item that was only partially destroyed.\n" +
                            "▪ If the item was Destroyed by anyone other than the caster of Restore, it can only be recreated at the exact spot it was destroyed in. If the item was Destroyed by the Caster, or when using stored data as the image, it can be recreated anywhere.",
                    baseSvPerPotency = 30,
                ),
                MagicGlyphDefinition(
                    id = "glyph_alchemy_inorganic_sense",
                    name = "Sense",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Identify {potency} pieces of information about inorganic materials",
                    longDescription =                     "▪ Specific material to be sensed defined by Image. Can also filter for specific amounts or concentration of the material or add a detection threshold.\n" +
                            "▪ Can detect and sense inorganic materials in its area. The output can be a trigger or specific information about the material (amount, concentration, density, etc.). 1 piece of information provided per potency.",
                    baseSvPerPotency = 3,
                ),
            )
        ),
        MagicFrameDefinition(
            id = "frame_alchemy_organic",
            name = "Alchemy > Organic",
            associatedSkillId = "alchemy",
            glyphs = listOf(
                MagicGlyphDefinition(
                    id = "glyph_alchemy_organic_create",
                    name = "Create",
                    allowedRanges = listOf(SpellRange.MELEE, SpellRange.SHORT),
                    actionTemplate = "Create 0.1 × {potency} weight of organic material",
                    longDescription =                     "▪ Specific type of matter defined by image. Only 1 type of matter can be created by a single casting, complex materials and composites can only be created by linking multiple Create glyphs.\n" +
                            "▪ Can only be used in Melee range. The Reaching Alchemy perk allows adding Short range.\n" +
                            "▪ Allows creating 0.1 weight value of organic matter per potency.",
                    baseSvPerPotency = 400,
                ),
                MagicGlyphDefinition(
                    id = "glyph_alchemy_organic_destroy",
                    name = "Destroy",
                    allowedRanges = listOf(SpellRange.MELEE, SpellRange.SHORT),
                    actionTemplate = "Destroy 0.1 × {potency} weight of organic material",
                    longDescription =                     "▪ Destroyed object must fit into the Shape of the spell.\n" +
                            "▪ Can only be used in Melee range. The Reaching Alchemy perk allows adding Short range.\n" +
                            "▪ Allows destroying 0.1 weight value of organic matter per potency.\n" +
                            "▪ Can store the details of the destroyed object as data: 1 point of magic energy per weight value if stored on a data crystal. This data can be used as the image of a Shape or Restore glyph, for Shape glyphs, this adds 2 Advantages to the crafting check.\n" +
                            "▪ When more than 25% of an item’s weight is Destroyed, it becomes Damaged. When more than 50% of an item’s weight is Destroyed, it becomes Broken. Completely Destroyed items cannot be repaired except with a Restore glyph.",
                    baseSvPerPotency = 50,
                ),
                MagicGlyphDefinition(
                    id = "glyph_alchemy_organic_shape",
                    name = "Shape",
                    defaultDuration = SpellDuration.ROUNDS,
                    allowedRanges = listOf(SpellRange.MELEE, SpellRange.SHORT),
                    actionTemplate = "Shape 0.1 × {potency} weight or roll crafting checks with +{potency} modifier",
                    longDescription =                     "▪ Can only be used in Melee range. The Reaching Alchemy perk allows adding Short range.\n" +
                            "▪ Allows shaping organic matter into simple – cube, sphere, cylinder, etc. – shapes: without any additional rolls, shape 0.1 weight value per potency per round).\n" +
                            "▪ Alternatively, use this glyph to speed up a crafting process. Roll Art, Craft, Forgery, Potions or Runes + POW (the relevant skill needs to be trained) and add the spell’s Potency to this check when crafting an item in this way. This replaces the default time interval of crafting with rounds and this interval cannot be changed to modify the crafting DC. When a Shape Rune is used this way, the effective POW and crafting skill are also equal to Potency.\n" +
                            "▪ Allows the creation of body parts and even whole bodies. For this, roll Medical (must be trained) + POW modified with the spell’s Potency.\n" +
                            "▪ Can also be used to change the state of matter without changing its temperature. For this, no crafting check is needed: the spell can change 0.1 weight value of organic matter per potency per round between solid, liquid and gaseous forms. If the matter is unstable in the new state it is put in, it reverts back when the spell ends. This reversion cannot happen inside a living creature – the matter is expelled from their body before it reverts.\n" +
                            "▪ With the Penetration perk, it can be used to shape equipment worn by a target: for this, roll Alchemy + POW every round and sum the results: once it reaches half of the CV of the item based on quality (special materials double it), it becomes Damaged; once it reaches the full CV of the item, it becomes Broken. The same method can be used without the perk to damage or break items not worn by others.",
                    baseSvPerPotency = 10,
                ),
                MagicGlyphDefinition(
                    id = "glyph_alchemy_organic_restore",
                    name = "Restore",
                    requiredPerkId = "alchemy5b",
                    defaultDuration = SpellDuration.ROUNDS,
                    allowedRanges = listOf(SpellRange.MELEE, SpellRange.SHORT),
                    actionTemplate = "Restore 0.1 × {potency} weight of recently destroyed organic material",
                    longDescription =                     "▪ Can only be used in Melee range. The Reaching Alchemy perk allows adding Short range.\n" +
                            "▪ Can only be used on items that were Destroyed less than 1 minute ago.\n" +
                            "▪ Allows recreating 0.1 weight value of organic matter per potency per round, already in its original shape without needing crafting checks. It can also restore parts of an item that was only partially destroyed.\n" +
                            "▪ If the item was Destroyed by anyone other than the caster of Restore, it can only be recreated at the exact spot it was destroyed in. If the item was Destroyed by the Caster, or when using stored data as the image, it can be recreated anywhere.",
                    baseSvPerPotency = 50,
                ),
                MagicGlyphDefinition(
                    id = "glyph_alchemy_organic_sense",
                    name = "Sense",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Identify {potency} pieces of information about organic materials",
                    longDescription =                     "▪ Specific material to be sensed defined by Image. Can also filter for specific amounts or concentration of the material or add a detection threshold.\n" +
                            "▪ Can detect and sense organic materials in its area. The output can be a trigger or specific information about the material (amount, concentration, density, etc.). 1 piece of information provided per potency.",
                    baseSvPerPotency = 3,
                ),
            )
        ),
        MagicFrameDefinition(
            id = "frame_electric_electricity",
            name = "Electric > Electricity",
            associatedSkillId = "electric",
            glyphs = listOf(
                MagicGlyphDefinition(
                    id = "glyph_electric_electricity_arc",
                    name = "Arc",
                    damageType = WeaponDamageType.ELECTRIC,
                    actionTemplate = "Deal {potency} electric damage",
                    longDescription =                     "▪ Deals 1 point of electric damage per potency",
                    baseSvPerPotency = 3,
                ),
                MagicGlyphDefinition(
                    id = "glyph_electric_electricity_shield",
                    name = "Shield",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Provide {potency} electric DR",
                    longDescription =                     "▪ Provides 1 point of Electric DR per potency.\n" +
                            "▪ Can be cast as a Fast Action or a Reaction.",
                    baseSvPerPotency = 5,
                ),
                MagicGlyphDefinition(
                    id = "glyph_electric_electricity_sense",
                    name = "Sense",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Identify {potency} pieces of information about electricity",
                    longDescription =                     "▪ Detection parameters or thresholds defined by Image.\n" +
                            "▪ Can detect and sense electricity in its area. The output can be a trigger or specific information about the electric field (current, voltage, frequency, etc.). 1 piece of information provided per potency.",
                    baseSvPerPotency = 3,
                ),
            )
        ),
        MagicFrameDefinition(
            id = "frame_electric_magnetism",
            name = "Electric > Magnetism",
            associatedSkillId = "electric",
            glyphs = listOf(
                MagicGlyphDefinition(
                    id = "glyph_electric_magnetism_attract",
                    name = "Attract",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Increase or decrese weight of metallic objects by {potency}",
                    longDescription =                     "▪ Metallic objects are attracted to the magnetic field. 1 Weight value of metallic objects can be held per potency\n" +
                            "▪ Metallic objects (weapons, armor, tools) have their weight value increased or decreased by the potency of the spell, depending on the direction of the field in relation to the character.\n" +
                            "▪ Attract-type magnetic fields repulse each other, but they attract Repulse-type magnetic fields.",
                    baseSvPerPotency = 3,
                ),
                MagicGlyphDefinition(
                    id = "glyph_electric_magnetism_repulse",
                    name = "Repulse",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Provide {potency} physical DR against metallic weapons and projectiles",
                    longDescription =                     "▪ Provides 1 point of Physical DR per potency, but only against weapons and projectiles with metal content.\n" +
                            "▪ Repulse-type magnetic fields repulse each other, but they attract Attract-type magnetic fields.",
                    baseSvPerPotency = 3,
                ),
                MagicGlyphDefinition(
                    id = "glyph_electric_magnetism_sense",
                    name = "Sense",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Identify {potency} pieces of information about magnetic fields",
                    longDescription =                     "▪ Detection parameters or thresholds defined by Image.\n" +
                            "▪ Can detect and sense magnetic fields in its area. The output can be a trigger or specific information about the magnetic field (strength, direction, etc.). 1 piece of information provided per potency.",
                    baseSvPerPotency = 3,
                ),
            )
        ),
        MagicFrameDefinition(
            id = "frame_heat_warmth",
            name = "Heat > Warmth",
            associatedSkillId = "heat",
            glyphs = listOf(
                MagicGlyphDefinition(
                    id = "glyph_heat_warmth_warm",
                    name = "Warm",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Increase temperature by up to 5K × {potency} (9F × {potency})",
                    longDescription =                     "▪ Specific temperature defined by Image.\n" +
                            "▪ Increase temperature by up to 5K (9F) per potency. A 50K (90F) increase deals 1 point of Fire damage, with every 25K (45F) increase above that dealing 1 more.",
                    baseSvPerPotency = 2,
                ),
                MagicGlyphDefinition(
                    id = "glyph_heat_warmth_scald",
                    name = "Scald",
                    damageType = WeaponDamageType.FIRE,
                    actionTemplate = "Deal {potency} fire damage",
                    longDescription =                     "▪ Deals 1 point of fire damage per potency",
                    baseSvPerPotency = 3,
                ),
                MagicGlyphDefinition(
                    id = "glyph_heat_warmth_shield",
                    name = "Shield",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Provide {potency} ice DR",
                    longDescription =                     "▪ Provides 1 point of Ice DR per potency.\n" +
                            "▪ Can be used as a Fast action or a Reaction.",
                    baseSvPerPotency = 5,
                ),
            )
        ),
        MagicFrameDefinition(
            id = "frame_heat_chill",
            name = "Heat > Chill",
            associatedSkillId = "heat",
            glyphs = listOf(
                MagicGlyphDefinition(
                    id = "glyph_heat_chill_cool",
                    name = "Cool",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Decrease temperature by up to 5K × {potency} (9F × {potency})",
                    longDescription =                     "▪ Specific temperature defined by Image.\n" +
                            "▪ Decrease temperature by up to 5K (9F) per potency. A 50K (90F) decrease deals 1 point of Ice damage, with every 25K (45F) decrease above that dealing 1 more.",
                    baseSvPerPotency = 2,
                ),
                MagicGlyphDefinition(
                    id = "glyph_heat_chill_freeze",
                    name = "Freeze",
                    damageType = WeaponDamageType.ICE,
                    actionTemplate = "Deal {potency} ice damage",
                    longDescription =                     "▪ Deals 1 point of ice damage per potency",
                    baseSvPerPotency = 3,
                ),
                MagicGlyphDefinition(
                    id = "glyph_heat_chill_shield",
                    name = "Shield",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Provide {potency} fire DR",
                    longDescription =                     "▪ Provides 1 point of Fire DR per potency.\n" +
                            "▪ Can be used as a Fast action or a Reaction.",
                    baseSvPerPotency = 5,
                ),
            )
        ),
        MagicFrameDefinition(
            id = "frame_heat_detection",
            name = "Heat > Detection",
            associatedSkillId = "heat",
            glyphs = listOf(
                MagicGlyphDefinition(
                    id = "glyph_heat_detection_sense",
                    name = "Sense",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Identify {potency} pieces of information about temperature",
                    longDescription =                     "▪ Detection parameters or thresholds defined by Image.\n" +
                            "▪ Can detect and sense specific temperatures or changes in temperature in its area. The output can be a trigger or specific information about the temperature (measurement, change amount, change direction, etc.). 1 piece of information provided per potency.",
                    baseSvPerPotency = 3,
                ),
            )
        ),
        MagicFrameDefinition(
            id = "frame_kinetic_movement",
            name = "Kinetic > Movement",
            associatedSkillId = "kinetic",
            glyphs = listOf(
                MagicGlyphDefinition(
                    id = "glyph_kinetic_movement_push_pull",
                    name = "Push/Pull",
                    actionTemplate = "Move things horizontally, up to {potency}/weight meters",
                    longDescription =                     "▪ Specific direction and distance defined by Image.\n" +
                            "▪ Moves an object horizontally. Distance moved in meters (per MA if duration is applied) is equal to Potency divided by Weight. This distance is doubled for floating, spherical, or wheeled objects.\n" +
                            "▪ Can also be used to turn and rotate objects. Turns up to 90° (per MA if duration is applied) for each Potency/Weight, doubled for floating, spherical or wheeled objects.\n" +
                            "▪ Unlike most magic, multiple Push/Pull effects affecting the same target can combine: based on their direction, they can add together, cancel each other out, or change the direction of the movement.",
                    baseSvPerPotency = 2,
                ),
                MagicGlyphDefinition(
                    id = "glyph_kinetic_movement_lift",
                    name = "Lift",
                    actionTemplate = "Move things vertically, up to {potency}/weight meters",
                    longDescription =                     "▪ Specific direction and height defined by Image.\n" +
                            "▪ Move an object or creature vertically. To calculate maximum height, divide the potency by the weight, and then subtract the weight from the total. If made with a duration, height can be maintained continuously, or changed between 0 and the maximum by spending an MA.\n" +
                            "▪ Unlike most magic, multiple Lift effects affecting the same target can combine: add maximum height values together to calculate the final maximum height.",
                    baseSvPerPotency = 3,
                ),
                MagicGlyphDefinition(
                    id = "glyph_kinetic_movement_shield",
                    name = "Shield",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Provide {potency} physical DR",
                    longDescription =                     "▪ Provides 1 point of Physical DR per potency.\n" +
                            "▪ Can be cast as a Fast Action or a Reaction.",
                    baseSvPerPotency = 5,
                ),
                MagicGlyphDefinition(
                    id = "glyph_kinetic_movement_sense",
                    name = "Sense",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Identify {potency} pieces of information about movement or pressure",
                    longDescription =                     "▪ Detection parameters or thresholds defined by Image.\n" +
                            "▪ Can detect and sense movement or pressure in its area. The output can be a trigger or specific information about the force (force, pressure, direction, etc.). 1 piece of information provided per potency.",
                    baseSvPerPotency = 3,
                ),
            )
        ),
        MagicFrameDefinition(
            id = "frame_kinetic_telekinesis",
            name = "Kinetic > Telekinesis",
            associatedSkillId = "kinetic",
            glyphs = listOf(
                MagicGlyphDefinition(
                    id = "glyph_kinetic_telekinesis_strike",
                    name = "Strike",
                    damageType = WeaponDamageType.BLUDGEONING,
                    actionTemplate = "Deal {potency} bludgeoning damage",
                    longDescription =                     "▪ Deals 1 point of bludgeoning damage per potency",
                    baseSvPerPotency = 3,
                ),
                MagicGlyphDefinition(
                    id = "glyph_kinetic_telekinesis_aim",
                    name = "Aim",
                    actionTemplate = "Make any check with {potency} Agility and 1 Strength",
                    longDescription =                     "▪ Make any skill check normally done by hand. The Agility used in this check equals the potency of the spell. Its Strength is 1. It can use equipment and tools with a Carry equal to its Strength.\n" +
                            "▪ Attacks and other maneuvers with Kinetic-wielded weapons costs MA-s instead of CA-s.",
                    baseSvPerPotency = 3,
                ),
                MagicGlyphDefinition(
                    id = "glyph_kinetic_telekinesis_carry",
                    name = "Carry",
                    actionTemplate = "Make any check with 1 Agility and {potency} Strength",
                    longDescription =                     "▪ Make any skill check normally done by hand. The Strength used in this check equals the potency of the spell. Its Agility is 1. It can use equipment and tools with a Carry equal to its Strength.\n" +
                            "▪ Attacks and other maneuvers with Kinetic-wielded weapons costs MA-s instead of CA-s.",
                    baseSvPerPotency = 3,
                ),
                MagicGlyphDefinition(
                    id = "glyph_kinetic_telekinesis_manipulate",
                    name = "Manipulate",
                    requiredPerkId = "kinetic10b",
                    actionTemplate = "Make any check with {potency} Agility and Strength",
                    longDescription =                     "▪ Make any skill check normally done by hand. The Agility and Strength used in this check equals the potency of the spell. It can use equipment and tools with a Carry equal to its Strength.\n" +
                            "▪ Attacks and other maneuvers with Kinetic-wielded weapons costs MA-s instead of CA-s.",
                    baseSvPerPotency = 4,
                ),
            )
        ),
        MagicFrameDefinition(
            id = "frame_kinetic_sound",
            name = "Kinetic > Sound",
            associatedSkillId = "kinetic",
            requiredPerkId = "scvoice5b",
            glyphs = listOf(
                MagicGlyphDefinition(
                    id = "glyph_kinetic_sound_create",
                    name = "Create",
                    actionTemplate = "Create a sound at 10 dB × {potency} volume",
                    longDescription =                     "▪ Default Shape: the soundwaves are emanating from a point-like source. Shape modifiers cannot be applied.\n" +
                            "▪ Specific sound and volume defined by Image.\n" +
                            "▪ Create a sound. Its volume is up to 10 dB per Potency. If instant, it’s a single monotone sound appearing once for one second. If created with a duration, it can have words or music. If used to emulate a skill, roll skill check as normal (N/A to runes).\n" +
                            "▪ For reference: a quiet whisper is approximately 30 dB, normal speaking voice is around 60 dB, while 130+ dB is loud enough to cause damage to hearing.",
                    baseSvPerPotency = 5,
                ),
                MagicGlyphDefinition(
                    id = "glyph_kinetic_sound_alter",
                    name = "Alter",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Alter {potency} characteristics of a sound",
                    longDescription =                     "▪ Default Shape: no Shape can be applied. Modifications affect the sound in its entire hearing distance.\n" +
                            "▪ Specific alterations defined by Image.\n" +
                            "▪ Modify a sound to change its tone, pitch, volume, and other characteristics, 1 per potency (10 dB change to volume per potency). If used in accordance with a skill, can add its potency to the skill check if applicable.\n" +
                            "▪ For reference: a quiet whisper is approximately 30 dB, normal speaking voice is around 60 dB, while 130+ dB is loud enough to cause damage to hearing.",
                    baseSvPerPotency = 5,
                ),
                MagicGlyphDefinition(
                    id = "glyph_kinetic_sound_silence",
                    name = "Silence",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Reduce the volume of sound by 10 dB × {potency}",
                    longDescription =                     "▪ Specific change in volume defined by image.\n" +
                            "▪ Reduce the volume of all sound within or crossing its area by up to 10 dB per Potency.\n" +
                            "▪ For reference: a quiet whisper is approximately 30 dB, normal speaking voice is around 60 dB, while 130+ dB is loud enough to cause damage to hearing.",
                    baseSvPerPotency = 5,
                ),
                MagicGlyphDefinition(
                    id = "glyph_kinetic_sound_sense",
                    name = "Sense",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Identify {potency} pieces of information about sound",
                    longDescription =                     "▪ Detection parameters or thresholds defined by Image. Can filter for specific sounds, specific words, tones, or even voice recognition (must be a voice that the caster knows).\n" +
                            "▪ Can detect and sense soundwaves in its area. The output can be a trigger or specific information about the sound (volume, words spoken, pitch, tone, etc.) or the sound itself as data. 1 piece of information provided per potency. Transferring the sound itself requires a minimum potency of 3. When storing sound, 1 minute of audio can be stored as 1 MP.",
                    baseSvPerPotency = 3,
                ),
            )
        ),
        MagicFrameDefinition(
            id = "frame_light_illumination",
            name = "Light > Illumination",
            associatedSkillId = "light",
            glyphs = listOf(
                MagicGlyphDefinition(
                    id = "glyph_light_illumination_glow",
                    name = "Glow",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Increase light level by {potency} at center, dropping by 1 per meter",
                    longDescription =                     "▪ Default Shape: Soft light is emanating from a point-like source, it’s potency reduced by 3 per 1 meter (3ft) of distance. When Shaped, this dropoff begins at the edge of the shape\n" +
                            "▪ Color defined by Image\n" +
                            "▪ Increases the light level of the affected area by 1 per potency, up to its own potency level. In sufficiently light areas, a low-potency Soft light does not make a difference.",
                    baseSvPerPotency = 3,
                ),
                MagicGlyphDefinition(
                    id = "glyph_light_illumination_pierce",
                    name = "Pierce",
                    damageType = WeaponDamageType.LIGHT,
                    actionTemplate = "Deal {potency} light damage, increase light level by {potency}/3",
                    longDescription =                     "▪ Deals 1 point of light damage per potency\n" +
                            "▪ Increases the light level of the affected area by 3 per potency",
                    baseSvPerPotency = 4,
                ),
                MagicGlyphDefinition(
                    id = "glyph_light_illumination_shield",
                    name = "Shield",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Provide {potency} shadow DR",
                    longDescription =                     "▪ Provides 1 point of Shadow DR per potency.\n" +
                            "▪ Can be used as a Fast action or a Reaction.",
                    baseSvPerPotency = 5,
                ),
            )
        ),
        MagicFrameDefinition(
            id = "frame_light_illusion",
            name = "Light > Illusion",
            associatedSkillId = "light",
            glyphs = listOf(
                MagicGlyphDefinition(
                    id = "glyph_light_illusion_apparate",
                    name = "Apparate",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Stationary illusion uses sight-based skill with {potency} + POW",
                    longDescription =                     "▪ Exact content shown and skill to be emulated defined by image\n" +
                            "▪ Create an illusion that stays in place, confined to its area as determined by its Shape. This illusion can be used to emulate a skill that relies on vision: roll checks using Potency + POW for spells or Potency × 2 for Runes. Examples include Charm, Intimidation, Performance, etc.\n" +
                            "▪ In light levels below 0, Light illusions stand out. Any opposed rolls to their effect gain 2 Advantages. Linking together a light and shadow illusion with the same potency and image cancels out this modifier.",
                    baseSvPerPotency = 3,
                ),
                MagicGlyphDefinition(
                    id = "glyph_light_illusion_surround",
                    name = "Surround",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Illusion follows target and adds +{potency} to sight-based skill check",
                    longDescription =                     "▪ Exact content shown and skill to be enhanced defined by image\n" +
                            "▪ Create an illusion that follows its target and their surroundings as determined by its Shape. This illusion can be used to enhance a skill that relies on vision: add its potency to skill checks made while inside it. Examples include Charm, Performance, Stealth, etc.\n" +
                            "▪ Alternatively, this illusion can be used to change the appearance of the target, including to look like someone else. When used this way, treat the Reveal DC as Potency+SP(+Forgery skill level, if trained).\n" +
                            "▪ In light levels below 0, Light illusions stand out. Any opposed rolls to their effect gain 2 Advantages. Linking together a light and shadow illusion with the same potency and image cancels out this modifier.",
                    baseSvPerPotency = 5,
                ),
            )
        ),
        MagicFrameDefinition(
            id = "frame_light_detection",
            name = "Light > Detection",
            associatedSkillId = "light",
            glyphs = listOf(
                MagicGlyphDefinition(
                    id = "glyph_light_detection_sense",
                    name = "Sense",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Identify {potency} pieces of information about light or images",
                    longDescription =                     "▪ Detection parameters or thresholds defined by Image. Can filter for specific colors, shapes, or even facial recognition.\n" +
                            "▪ Can detect and sense light, changes in light, shapes or images (including movement) in its area. The output can be a trigger or specific information about the picture (color, shape, size, etc.) or the image/recording itself as data. 1 piece of information provided per potency. Transferring the image itself requires a minimum potency of 3.",
                    baseSvPerPotency = 3,
                ),
            )
        ),
        MagicFrameDefinition(
            id = "frame_medical_provide",
            name = "Medical > Provide",
            associatedSkillId = "medical",
            glyphs = listOf(
                MagicGlyphDefinition(
                    id = "glyph_medical_provide_cure",
                    name = "Cure",
                    actionTemplate = "Remove {potency} damage, or 2 × {potency} shock, or {potency}/3 Body Ability damage",
                    longDescription =                     "▪ Restore 1 HP per potency; 2 shock per potency; or 1 point of permanent Body ability damage per 3 potency.",
                    baseSvPerPotency = 6,
                ),
                MagicGlyphDefinition(
                    id = "glyph_medical_provide_restore",
                    name = "Restore",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Target rolls BR + {potency} against specified illness, injury, or poison",
                    longDescription =                     "▪ Targeted poison, injury or illness determined by image.\n" +
                            "▪ When used on a targeted injury or poison, allows the recipient to roll BR against that physical injury or poison they suffer from, increased by the spell’s potency. On a success, the injury is healed or the poison’s effect removed.\n" +
                            "▪ When used on a targeted illness, allows the recipient to roll BR increased by the spell’s potency against that illness immediately. On a success, the illness’s symptoms are suppressed for the spell’s duration. Subsequent checks against the illness are also increased by the same amount.\n" +
                            "▪ Minor illnesses are cured after a total of 2 successful rolls while the spell is in effect. Serious illnesses are cured after a total of 3, while terminal illnesses are cured after a total of 6 successful rolls.",
                    baseSvPerPotency = 10,
                ),
                MagicGlyphDefinition(
                    id = "glyph_medical_provide_boost",
                    name = "Boost",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Increase target’s Strength, Agility, or Vitality by {potency} (up to 20)",
                    longDescription =                     "▪ Increase the target’s Strength, Agility or Vitality by the potency of the spell, up to a total of 20. 10 minutes of cumulated use causes Hunger, an hour of cumulated use causes Starvation. The accumulation resets after a full rest.",
                    baseSvPerPotency = 15,
                ),
            )
        ),
        MagicFrameDefinition(
            id = "frame_medical_inflict",
            name = "Medical > Inflict",
            associatedSkillId = "medical",
            glyphs = listOf(
                MagicGlyphDefinition(
                    id = "glyph_medical_inflict_harm",
                    name = "Harm",
                    damageType = WeaponDamageType.INTERNAL,
                    actionTemplate = "Deal {potency} internal damage or {potency}/5 Body ability damage",
                    longDescription =                     "▪ Deals 1 point of internal damage per potency, or 1 point of Body ability damage per 5 potency.",
                    baseSvPerPotency = 8,
                ),
                MagicGlyphDefinition(
                    id = "glyph_medical_inflict_afflict",
                    name = "Afflict",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Target rolls BR - {potency} against specified illness or injury",
                    longDescription =                     "▪ Selected injury or illness determined by image.\n" +
                            "▪ Target rolls BR against the selected illness or injury, negatively modified by the spell’s potency.\n" +
                            "▪ Afflicts the target with a physical illness temporarily for the duration of the spell, or an injury permanently until healed.\n" +
                            "▪ Minor illnesses become permanent after being maintained for 1 hour, Serious illnesses after 1 day, while Terminal illnesses after a week of nonstop application.",
                    baseSvPerPotency = 15,
                ),
                MagicGlyphDefinition(
                    id = "glyph_medical_inflict_hamper",
                    name = "Hamper",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Reduce target’s Strength, Agility or Vitality by {potency} (down to 1)",
                    longDescription =                     "▪ Reduce the target’s Strength, Agility or Vitality by the potency of the spell. This can’t reduce an ability to 0, but it is applied before accounting for permanent ability damage.",
                    baseSvPerPotency = 20,
                ),
            )
        ),
        MagicFrameDefinition(
            id = "frame_medical_shapechange",
            name = "Medical > Shapechange",
            associatedSkillId = "medical",
            requiredPerkId = "medical10a",
            glyphs = listOf(
                MagicGlyphDefinition(
                    id = "glyph_medical_shapechange_alter",
                    name = "Alter",
                    actionTemplate = "Modify {potency} things about appearance",
                    longDescription =                     "▪ Specific change(s) determined by image.\n" +
                            "▪ Change 1 thing about your appearance per potency, including height, body proportions, physical age, hair length and color, eye color, internal and external organs, etc. The new parameters must be within the natural range for your species or subspecies based on your traits. The changes take effect slowly over a 1 hour period.\n" +
                            "▪ If made to look like a specific other person, use an Int + Forgery + the spell’s potency check made to craft a Persona level disguise. Perform crafting checks as normal, with a fixed 10 minutes as the crafting interval.",
                    baseSvPerPotency = 15,
                ),
                MagicGlyphDefinition(
                    id = "glyph_medical_shapechange_mutate",
                    name = "Mutate",
                    actionTemplate = "Modify physical species traits by a total amount of {potency}",
                    longDescription =                     "▪ Specific change(s) determined by image.\n" +
                            "▪ Change 1 physical species trait by 1 level in either direction per potency. Non-physical traits cannot be changed this way. The changes take effect slowly over a 1 hour period.",
                    baseSvPerPotency = 50,
                ),
                MagicGlyphDefinition(
                    id = "glyph_medical_shapechange_rebuild",
                    name = "Rebuild",
                    actionTemplate = "Modify Abilities by a total of {potency}, character creation rules apply",
                    longDescription =                     "▪ Specific change(s) determined by image.\n" +
                            "▪ Change 1 Body ability point per potency following the rules used during character creation or resurrection. Abilities cannot be lowered to 0 or increased above 13. The changes take effect slowly over a 1 hour period.",
                    baseSvPerPotency = 50,
                ),
            )
        ),
        MagicFrameDefinition(
            id = "frame_medical_detection",
            name = "Medical > Detection",
            associatedSkillId = "medical",
            glyphs = listOf(
                MagicGlyphDefinition(
                    id = "glyph_medical_detection_sense",
                    name = "Sense",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Identify {potency} pieces of information about living beings",
                    longDescription =                     "▪ Detection parameters or thresholds defined by Image. Can filter for specific body attributes, health status, conditions, HP level or even whether the target is alive or not.\n" +
                            "▪ Can detect and sense living creatures in its area. The output can be a trigger or specific information about the creature (attribute level, conditions, HP level, etc.). 1 piece of information provided per potency.",
                    baseSvPerPotency = 3,
                ),
            )
        ),
        MagicFrameDefinition(
            id = "frame_mental_assault",
            name = "Mental > Assault",
            associatedSkillId = "mental",
            glyphs = listOf(
                MagicGlyphDefinition(
                    id = "glyph_mental_assault_hurt",
                    name = "Hurt",
                    damageType = WeaponDamageType.PSYCHIC,
                    actionTemplate = "Deal {potency} psychic damage",
                    longDescription =                     "▪ Cause the target to suffer from imaginary pain. Deals 1 point of psychic shock per potency.",
                    baseSvPerPotency = 4,
                ),
                MagicGlyphDefinition(
                    id = "glyph_mental_assault_shield",
                    name = "Shield",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Provide {potency} psychic DR",
                    longDescription =                     "▪ Provide 1 point of psychic DR per potency.\n" +
                            "▪ Can be used as a Fast action or a Reaction.",
                    baseSvPerPotency = 5,
                ),
                MagicGlyphDefinition(
                    id = "glyph_mental_assault_boost",
                    name = "Boost",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Provide +{potency} on MR and SR checks against Read and Write glyphs",
                    longDescription =                     "▪ Specific Resistance to boost defined by image\n" +
                            "▪ Provide a +1 modifier per potency on MR or SR checks",
                    baseSvPerPotency = 10,
                ),
            )
        ),
        MagicFrameDefinition(
            id = "frame_mental_mind",
            name = "Mental > Mind",
            associatedSkillId = "mental",
            glyphs = listOf(
                MagicGlyphDefinition(
                    id = "glyph_mental_mind_read",
                    name = "Read",
                    actionTemplate = "Ask {potency} mind-related questions or use as sensor",
                    longDescription =                     "▪ Questions defined by image. When used as a sensor, specific filters and thresholds defined by image.\n" +
                            "▪ For each potency, a single question is answered by reading the subject’s mind. Questions can pertain to information the target knows, or the level and perks of a specific skill they have.\n" +
                            "▪ This glyph is also used as a Mental sensor: it can detect and sense thoughts in its area. The output can be a trigger or the thought itself as data.",
                    baseSvPerPotency = 10,
                ),
                MagicGlyphDefinition(
                    id = "glyph_mental_mind_write_senses",
                    name = "Write – Senses",
                    actionTemplate = "Cause hallucinations, allowing skill checks with {potency} + (target’s Ability)",
                    longDescription =                     "▪ Hallucinations defined by image.\n" +
                            "▪ Causes the target to sense things that are not there. One sense can be covered for each potency of the spell. Can be used to create hallucinations that use a certain skill: the skill level equals the potency of the spell, while the roll uses the target’s own Ability levels (examples include Charm, Persuasion, Intimidation, etc.).",
                    baseSvPerPotency = 20,
                ),
                MagicGlyphDefinition(
                    id = "glyph_mental_mind_write_will",
                    name = "Write – Will",
                    actionTemplate = "Target rolls WIL - {potency} to perform a non-magic action. Caused",
                    longDescription =                     "▪ Specific action to be taken is defined by Image\n" +
                            "▪ Afflicts the target with a compulsion to perform 1 specific action, except to use magic. The target must roll a Willpower check negatively modified by the potency of the spell: if they fail, they must act on this impulse.",
                    baseSvPerPotency = 25,
                ),
                MagicGlyphDefinition(
                    id = "glyph_mental_mind_write_memory",
                    name = "Write – Memory",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Replaces specified event in targets memory. Affected time period = {potency} as duration increment. Caused",
                    longDescription =                     "▪ Specific altered memory defined in image.\n" +
                            "▪ Replaces a specific event in the target’s memory with something else. Potency determines the amount of time covered by the alteration: for each potency, increase the time covered by 1 category (a potency of 1 covers a single moment, 2 covers a round, etc). When trying to recall the true memory, the target rolls an Intelligence check negatively modified by potency of the spell: if they fail, they can only recall the altered memory with no sense of something amiss.\n" +
                            "▪ The alteration is reverted when the spell ends.",
                    baseSvPerPotency = 25,
                ),
                MagicGlyphDefinition(
                    id = "glyph_mental_mind_transfer",
                    name = "Transfer",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Transfer specified non-magic skill up to level {potency} (with Perks if {potency}>5)",
                    longDescription =                     "▪ Specific skill transferred defined by Image\n" +
                            "▪ Transfers a skill from the caster to the target. The level of the skill transferred equals the Potency of the spell but cannot be higher than the level of skill the caster has. Any perk the caster has can be transferred with it, if the potency is high enough. The target can choose to use their own skill level and perks or the transferred level and perks. Magic skills cannot be transferred this way.",
                    baseSvPerPotency = 10,
                ),
                MagicGlyphDefinition(
                    id = "glyph_mental_mind_muddle",
                    name = "Muddle",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Reduces specified non-magic skill level of target by {potency}",
                    longDescription =                     "▪ Specific skill muddled defined by Image\n" +
                            "▪ Reduces the level of a specific skill the target has by the potency of the spell. Cannot muddle Magic skills.",
                    baseSvPerPotency = 15,
                ),
            )
        ),
        MagicFrameDefinition(
            id = "frame_mental_spirit",
            name = "Mental > Spirit",
            associatedSkillId = "mental",
            glyphs = listOf(
                MagicGlyphDefinition(
                    id = "glyph_mental_spirit_read",
                    name = "Read",
                    actionTemplate = "Ask {potency} emotion-related questions or use as sensor",
                    longDescription =                     "▪ Questions defined by image. When used as a sensor, specific filters and thresholds defined by image.\n" +
                            "▪ For each potency, a single question is answered by reading the subject’s emotions. Questions can pertain to current emotions, general emotions toward subjects, or emotional effects currently affecting the target.\n" +
                            "▪ This glyph is also used as an Emotional sensor: it can detect and sense emotions in its area. The output can be a trigger, specific details about the emotion, or the emotion itself as data.",
                    baseSvPerPotency = 10,
                ),
                MagicGlyphDefinition(
                    id = "glyph_mental_spirit_write",
                    name = "Write",
                    actionTemplate = "Target rolls RES - {potency} to act on emotion. Caused",
                    longDescription =                     "▪ Emotions defined by image.\n" +
                            "▪ Afflicts the target with a specific emotion (fear, disgust, trust, attraction, etc.) towards a specific target (min. Potency: 1), a group of targets (min. Potency: 2) or a general concept/idea (min. Potency: 3). The target must roll a Resilience check negatively modified by the potency of the spell: if they fail, they must act on this emotion.\n" +
                            "▪ At a potency of 5 or higher, can also be used to inflict Mental Illnesses on the target for the duration of the spell. The target rolls SR against the mental illness’s DC, negatively modified by the spells potency. This mental illness becomes permanent if the effect is maintained successfully for a day.\n" +
                            "▪ At a potency of 5 or higher, can also be used to suppress Mental Illnesses on the target for the duration of the spell. The target rolls SR against the mental illness’s DC, increased by the spells potency. This mental illness is permanently cured if the effect is successfully suppressed for a day.",
                    baseSvPerPotency = 25,
                ),
            )
        ),
        MagicFrameDefinition(
            id = "frame_mental_essence",
            name = "Mental > Essence",
            associatedSkillId = "mental",
            requiredPerkId = "mental10b",
            glyphs = listOf(
                MagicGlyphDefinition(
                    id = "glyph_mental_essence_read",
                    name = "Read",
                    actionTemplate = "Ask {potency} magic-related questions or use as sensor",
                    longDescription =                     "▪ Questions defined by image. When used as a sensor, specific filters and thresholds defined by image.\n" +
                            "▪ For each potency, a single question is answered by reading the subject’s essence. Questions can pertain to information about magic use, including magic skill levels, current and previous active spells cast by or on the target, current and maximum magic reserves, etc.\n" +
                            "▪ This glyph is also used as a magical ability sensor: it can detect and sense the magical abilities of creatures in its area. The output can be a trigger or specific information about the creature (POW or IGR level, magic skill levels, current or maximum reserves, etc.). 2 pieces of information provided per potency.",
                    baseSvPerPotency = 10,
                ),
                MagicGlyphDefinition(
                    id = "glyph_mental_essence_write",
                    name = "Write",
                    actionTemplate = "Target rolls WIL - {potency} to perform a magic action. Caused",
                    longDescription =                     "▪ Specific action defined by image.\n" +
                            "▪ Afflicts the target with a compulsion to perform 1 specific magic action: use a magic-like ability, cast a spell, trigger a rune, etc. The target must roll a Willpower check negatively modified by the potency of the spell: if they fail, they must act on this impulse.",
                    baseSvPerPotency = 25,
                ),
                MagicGlyphDefinition(
                    id = "glyph_mental_essence_transfer",
                    name = "Transfer",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Transfer specified magic skill up to level {potency} (with Perks if {potency}>5)",
                    longDescription =                     "▪ Specific skill transferred defined by Image\n" +
                            "▪ Transfers a magic skill from the caster to the target. The level of the skill transferred equals to the Potency of the spell but cannot be higher than the level of skill the caster has. Any perk the caster has can be transferred with it, if the potency is high enough. The target can choose to use its own skill level and perks or the transferred level and perks. Only Magic skills can be transferred this way.",
                    baseSvPerPotency = 10,
                ),
                MagicGlyphDefinition(
                    id = "glyph_mental_essence_muddle",
                    name = "Muddle",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Reduces specified magic skill level of target by {potency}",
                    longDescription =                     "▪ Specific skill muddled defined by Image\n" +
                            "▪ Reduces the level of a specific magic skill the target has by the potency of the spell. Can only muddle Magic skills.",
                    baseSvPerPotency = 15,
                ),
            )
        ),
        MagicFrameDefinition(
            id = "frame_shadow_umbra",
            name = "Shadow > Umbra",
            associatedSkillId = "shadow",
            glyphs = listOf(
                MagicGlyphDefinition(
                    id = "glyph_shadow_umbra_absorb",
                    name = "Absorb",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Decrease light level by {potency} at center, dropping by 1 per meter",
                    longDescription =                     "▪ Default Shape: darkness is emanating is emanating from a point-like source, it’s potency reduced by 3 per 1 meter (3ft) of distance. When Shaped, this dropoff begins at the edge of the shape\n" +
                            "▪ Decreases the light level of the affected area by 1 per potency, up to its own potency level in the negative. In sufficiently dark areas, a low-potency Absorption does not make a difference.",
                    baseSvPerPotency = 3,
                ),
                MagicGlyphDefinition(
                    id = "glyph_shadow_umbra_strike",
                    name = "Strike",
                    damageType = WeaponDamageType.SHADOW,
                    actionTemplate = "Deal {potency} shadow damage, decrease light level by {potency}/3",
                    longDescription =                     "▪ Deals 1 point of shadow damage per potency\n" +
                            "▪ Decreases the light level of the affected area by 3 per potency",
                    baseSvPerPotency = 4,
                ),
                MagicGlyphDefinition(
                    id = "glyph_shadow_umbra_shield",
                    name = "Shield",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Provide {potency} light DR",
                    longDescription =                     "▪ Provides 1 point of Light DR per potency.\n" +
                            "▪ Can be used as a Fast action or a Reaction.",
                    baseSvPerPotency = 5,
                ),
            )
        ),
        MagicFrameDefinition(
            id = "frame_shadow_illusion",
            name = "Shadow > Illusion",
            associatedSkillId = "shadow",
            glyphs = listOf(
                MagicGlyphDefinition(
                    id = "glyph_shadow_illusion_apparate",
                    name = "Apparate",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Stationary illusion uses sight-based skill with {potency} + POW",
                    longDescription =                     "▪ Exact content shown and skill to be emulated defined by image\n" +
                            "▪ Create an illusion that stays in place, confined to its area as determined by its Shape. This illusion can be used to emulate a skill that relies on vision: roll checks using Potency + POW for spells or Potency × 2 for Runes. Examples include Charm, Intimidation, Performance, etc.\n" +
                            "▪ In light levels above 0, Shadow illusions stand out. Any opposed rolls to their effect gain 2 Advantages. Linking together a light and shadow illusion with the same potency and image cancels out this modifier.\n" +
                            "▪ With the Dark matter perk, phantoms can attack and deal shadow damage. This costs 1 MA from the caster, and their attack equals potency ×2 and their damage equals potency ×1.5 rounded down.",
                    baseSvPerPotency = 3,
                ),
                MagicGlyphDefinition(
                    id = "glyph_shadow_illusion_surround",
                    name = "Surround",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Illusion follows target and adds +{potency} to sight-based skill check",
                    longDescription =                     "▪ Exact content shown and skill to be enhanced defined by image\n" +
                            "▪ Create an illusion that follows its target and their surroundings as determined by its Shape. This illusion can be used to enhance a skill that relies on vision: add its potency to skill checks made while inside it. Examples include Charm, Performance, Stealth, etc.\n" +
                            "▪ Alternatively, this illusion can be used to change the appearance of the target, including to look like someone else. When used this way, treat the Reveal DC as Potency+SP(+Forgery skill level, if trained).\n" +
                            "▪ In light levels above 0, Shadow illusions stand out. Any opposed rolls to their effect gain 2 Advantages. Linking together a light and shadow illusion with the same potency and image cancels out this modifier.\n" +
                            "▪ With the Dark matter perk, a phantom attacks at the same time as the one it follows does: its attack equals potency ×2 and it deals potency ×1.5 shadow damage, rounded down.",
                    baseSvPerPotency = 5,
                ),
            )
        ),
        MagicFrameDefinition(
            id = "frame_shadow_shade",
            name = "Shadow > Shade",
            associatedSkillId = "shadow",
            glyphs = listOf(
                MagicGlyphDefinition(
                    id = "glyph_shadow_shade_blend",
                    name = "Blend",
                    defaultDuration = SpellDuration.ROUNDS,
                    fixedShape = SpellShape(SpellShapeType.SINGLE_TARGET),
                    actionTemplate = "As Surround, but only targets the caster and additionally provides +{potency} to Stealth and Defense rolls",
                    longDescription =                     "▪ Default shape: single target. Can only target the caster. No Shape options can be added.\n" +
                            "▪ A modified version of the Surround glyph. Can be used to partially blend into shadows: in areas where light level is <0, grants a +1 bonus to Stealth checks and defense rolls per potency and is considered a half cover against ranged attacks with the actual cover bonus equaling the potency.",
                    baseSvPerPotency = 5,
                ),
                MagicGlyphDefinition(
                    id = "glyph_shadow_shade_mend",
                    name = "Mend",
                    actionTemplate = "Remove {potency} damage or 2{potency} shock from targets that don’t take damage from shadow",
                    longDescription =                     "▪ Can only target creatures that take no damage or only shock from shadow magic. Restores 1 HP or 2 shock per potency.",
                    baseSvPerPotency = 4,
                ),
                MagicGlyphDefinition(
                    id = "glyph_shadow_shade_send",
                    name = "Send",
                    fixedShape = SpellShape(SpellShapeType.SINGLE_TARGET),
                    actionTemplate = "Send telepathic message to {potency} targets that also have this Frame unlocked",
                    longDescription =                     "▪ Default shape: single target. No Shape options can be added.\n" +
                            "▪ Leverage the ancient Shade hive-mind to send telepathic messages to other characters with access to the Shade frame. One target per potency.",
                    baseSvPerPotency = 5,
                ),
            )
        ),
        MagicFrameDefinition(
            id = "frame_summoning_banishment",
            name = "Summoning > Banishment",
            associatedSkillId = "summoning",
            glyphs = listOf(
                MagicGlyphDefinition(
                    id = "glyph_summoning_banishment_banish",
                    name = "Banish",
                    actionTemplate = "Banishes creature with {potency} weight or abyssal fragment with {potency} potency",
                    longDescription =                     "▪ Attempt to banish an otherworldly creature. This creature can be any one that was not born on the plane of existence where the glyph is cast. If they fail to resist this spell, they are immediately transported back to their home world at the location they were before they left it. For creatures with a physical body – excluding abyssals that possess someone or have vessels created by rituals – the Potency of the spell must be at least the weight value of the creature for this attempt to work.\n" +
                            "▪ Banishing abyssal fragments requires the Banish glyph to have equal or higher potency than that of the Invocation or Bind that summoned the fragment.",
                    baseSvPerPotency = 6,
                ),
            )
        ),
        MagicFrameDefinition(
            id = "frame_summoning_invocation",
            name = "Summoning > Invocation",
            associatedSkillId = "summoning",
            glyphs = listOf(
                MagicGlyphDefinition(
                    id = "glyph_summoning_invocation_invoke",
                    name = "Invoke",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Replace Ability or Skill level by {potency}, roll Resilience checks when used",
                    fixedShape = SpellShape(SpellShapeType.SINGLE_TARGET),
                    longDescription =                     "▪ Default shape: single target. Can only target the caster. No Shape options can be added.\n" +
                            "▪ Specific abyssal fragment type and ability or skill selection determined by image.\n" +
                            "▪ Invoke the powers of an abyssal fragment, replacing one of the caster’s ability scores or skill levels with that of the fragment. The ability and skill options depend on the type of the fragment. The replacement level is equal to the potency of the spell. For skills, if the granted skill level is high enough, perks can also be added for 1 additional potency each.\n" +
                            "▪ Every time the replaced ability or skill is used, the caster must roll a Resilience check with an increasing negative modifier after the first check. On a failure, their Resilience is reduced by 1. Their Resilience is NOT reset if they stop concentrating on the spell, it must be restored in other ways. If their Resilience drops to 0, they become possessed as the abyssal creature takes over: they no longer roll Concentration checks to maintain this spell nor can they cancel it willingly, and they lose control of their actions until the possession is dispelled.",
                    baseSvPerPotency = 8,
                ),
                MagicGlyphDefinition(
                    id = "glyph_summoning_invocation_bind",
                    name = "Bind",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Bind abyssal fragment with {potency} Ability and a total of 2{potency} skills to vessel created in ritual",
                    fixedShape = SpellShape(SpellShapeType.SINGLE_TARGET),
                    longDescription =                     "▪ Default shape: single target. Can only target the vessel the abyssal fragment is summoned into. No Shape options can be added.\n" +
                            "▪ Specific abyssal fragment type and skill selection determined by image.\n" +
                            "▪ After creating a suitable vessel for an abyssal fragment creature (details of the required rituals at the end of this chapter), use this glyph to bind the creature and allow the caster to control it. While maintaining control, every time the caster is required to roll a skill or resistance check, they can choose to instead roll with the abyssal fragment’s base values. They can also substitute the fragment’s ability score when calculating their own calculated attributes such as HP, CA, MA, resistances, or initiative (with the exception magic reserves, which cannot be calculated using an Envy fragment’s Power attribute).\n" +
                            "▪ The vessel can move individually from the caster, and its trained skills can be used either by themselves or by the caster – a choice made when perfoming the action. Casting spells using an Envy fragment’s skills can use the vessel or the caster as the point of origin when determining range. An abyssal fragment can only be controlled while its vessel is within the Large Aura of its summoner.\n" +
                            "▪ The fragment’s specialized ability level is equal to the potency of the spell, all other attributes are 1. Additionally, the fragment creature has a number of total skill points equal to the 2× potency of the spell plus its Intelligence score. Skills can be picked from the list of skills the fragment can be proficient in. Abyssal fragments can roll all skill checks they are trained in using their specialized attribute level in place of any ability the skill normally uses. Perks can be added to skills with sufficiently high levels by spending 1 skill point for each perk.\n" +
                            "▪ When the caster stops concentrating on the spell, the caster loses control of the abyssal fragment creature, but it stays summoned. The creature may choose to banish itself, attack the caster, attempt to escape, or become catatonic and stay motionless. When an abyssal fragment is banished, its vessel crumbles into fine dust, rendering any materials used in its creation unusable.\n" +
                            "▪ Can also be used to take control of a currently uncontrolled abyssal fragment regardless of its initial creator and summoner. To do this, the potency of the spell must be equal to or higher than the original spell that bound the fragment to its vessel, but the ability and skill levels are retained from the original binding of the vessel. Maintained control over a fragment cannot be overridden by another caster.",
                    baseSvPerPotency = 20,
                ),
            )
        ),
        MagicFrameDefinition(
            id = "frame_system_programming_system",
            name = "System programming > System",
            associatedSkillId = "system_programming",
            glyphs = listOf(
                MagicGlyphDefinition(
                    id = "glyph_system_programming_system_sight",
                    name = "Sight",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Identify {potency} pieces of information about programs or data",
                    longDescription =                     "▪ If used as sensor, filters and thresholds determined by image.\n" +
                            "▪ Used to detect and analyze MPIs and programs. More on MPI and program analysis can be found in the the A System of Information chapter of this book.\n" +
                            "▪ Can also be used as a sensor to detect and identify MPIs and programs. The output can be a trigger or specific information about the MPI (potency, Intelligence or Willpower score, information about its in- and outputs, etc.) or program (potency, inputs or outputs, pieces of transmitted data, etc.). 1 piece of information provided per potency.",
                    baseSvPerPotency = 3,
                ),
                MagicGlyphDefinition(
                    id = "glyph_system_programming_system_immersion",
                    name = "Immersion",
                    defaultDuration = SpellDuration.ROUNDS,
                    fixedShape = SpellShape(SpellShapeType.SINGLE_TARGET),
                    actionTemplate = "Emulate a terminal with {potency} potency",
                    longDescription =                     "▪ Default shape: single target. Can only target the caster with no shape modifications.\n" +
                            "▪ Run programs without using a terminal. The maximum total potency of programs that can be run simultaneously equals the potency of the Immersion. More information on terminals and Immersion can be found in the the A System of Information chapter of this book.\n" +
                            "▪ While Immersed, the character can only use their CAs to move. In case they need to roll Perception checks, they roll 2 d10s and take the worse result.",
                    baseSvPerPotency = 5,
                ),
            )
        ),
        MagicFrameDefinition(
            id = "frame_system_programming_mpi",
            name = "System programming > MPI",
            associatedSkillId = "system_programming",
            glyphs = listOf(
                MagicGlyphDefinition(
                    id = "glyph_system_programming_mpi_create",
                    name = "Create",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Create an MPI with {potency} total attributes",
                    fixedShape = SpellShape(SpellShapeType.SINGLE_TARGET),
                    longDescription =                     "▪ Intelligence, willpower and concentration distribution and specific behavior patterns defined by image.\n" +
                            "▪ Used to create a Magical Pseudo-Intelligence, an artificial energy form that can manipulate the magic linked to it. More information about the usage of MPIs can be found in the the A System of Information chapter of this book.\n" +
                            "▪ The MPI has a base Intelligence and Willpower stat of 1 and a Concentration skill level of 0 (but counts as trained). For each potency, one of these three attributes can be increased by 1. If its Concentration level reaches 5, it gains the Centered perk, and if it reaches level 10 it gains the Unmatched focus perk.\n" +
                            "▪ The MPI can roll Concentration+Willpower checks to maintain any spell linked to it, but cannot roll to maintain itself. Count the number of spells it can maintain as normal: Willpower/2 rounded down.\n" +
                            "▪ The number of inputs and outputs – linked spells or programs – the MPI can handle equals to its Intelligence score. The MPI can react to any input it receives (including a combination of multiple inputs) by triggering any or multiple of the output spells linked to it. Additionally, it can change the image of the output spells based on its inputs. Unlike programs, MPIs can’t handle data manipulation or data storage, but they can still transfer unchanged data from an input into an output, even if it is encrypted.\n" +
                            "▪ The MPI can cast any instant spells linked to it provided it has access to magical energy – a battery, essence binding or the power grid. Additionally, when a spell linked to the MPI ends for any reason, it can recast it as part of its programming, provided it can access the energy required to do so.\n" +
                            "▪ Spellcrafted MPIs are physically stationary, but MPIs created by runes are attached to the object the Create rune is inscribed or carved onto and can be moved with it. MPIs created by runes can maintain linked spells created by runes.",
                    baseSvPerPotency = 10,
                ),
                MagicGlyphDefinition(
                    id = "glyph_system_programming_mpi_shield",
                    name = "Shield",
                    defaultDuration = SpellDuration.ROUNDS,
                    fixedShape = SpellShape(SpellShapeType.SINGLE_TARGET),
                    actionTemplate = "Increase MPI coherence and MR by {potency}",
                    longDescription =                     "▪ Default shape: target a single MPI, no Shape modifiers can be added.\n" +
                            "▪ Increase the MPIs coherence and MR by the spell’s potency.",
                    baseSvPerPotency = 5,
                ),
                MagicGlyphDefinition(
                    id = "glyph_system_programming_mpi_override",
                    name = "Override",
                    actionTemplate = "Roll System Programming + POW + {potency} to force MPI to trigger an output",
                    longDescription =                     "▪ Roll System programming+SP+the spell’s Potency opposed by the target MPI’s MR. On a success, force the MPI to trigger one of its outputs.\n" +
                            "▪ Alternatively, can be used to stun the MPI. Roll System programming+SP+the spell’s Potency opposed by the target MPI’s MR. On a success, force the MPI to roll a concentration checks for all spells it maintains as if it was stunned.",
                    baseSvPerPotency = 5,
                ),
            )
        ),
        MagicFrameDefinition(
            id = "frame_system_programming_data",
            name = "System programming > Data",
            associatedSkillId = "system_programming",
            glyphs = listOf(
                MagicGlyphDefinition(
                    id = "glyph_system_programming_data_read",
                    name = "Read",
                    fixedShape = SpellShape(SpellShapeType.SINGLE_TARGET),
                    actionTemplate = "Read {potency} MP worth of data",
                    longDescription =                     "▪ Use this glyph to read data from a data crystal. The data can be passed on to a linked spell or experienced directly while using Immersion. One MP worth of data can be read per potency.\n" +
                            "▪ Data can be encrypted against reading. Encrypted data can only be read if it passes through a Decrypt glyph first.",
                    baseSvPerPotency = 2,
                ),
                MagicGlyphDefinition(
                    id = "glyph_system_programming_data_write",
                    name = "Write",
                    fixedShape = SpellShape(SpellShapeType.SINGLE_TARGET),
                    actionTemplate = "Write {potency} MP worth of data",
                    longDescription =                     "▪ Use this glyph to write data into a data crystal. The data can come from a linked spell or added directly while using Immersion. One MP worth of data can be written per potency. If the data crystal already has data on it, it will be overwritten.\n" +
                            "▪ Data can be encrypted against becoming overwritten (even if it is not encrypted against reading). The data must be decrypted first with a Decrypt glyph.",
                    baseSvPerPotency = 2,
                ),
                MagicGlyphDefinition(
                    id = "glyph_system_programming_data_encrypt",
                    name = "Encrypt",
                    fixedShape = SpellShape(SpellShapeType.SINGLE_TARGET),
                    actionTemplate = "Encyrpt data with {potency} as code",
                    longDescription =                     "▪ Use this glyph to encrypt data. Layers of encryption can be linked between the Write glyph and the data crystal, or linked to a Transmit glyph to encrypt the transmitted data. Data can be encrypted against only overwriting or against both reading and writing.\n" +
                            "▪ Encryption increases the size of the data. Each potency of the encryption increases the data size by 1 MP.\n" +
                            "▪ Encrypted data must be passed through a Decrypt glyph of matching potency to be read or overwritten. Multiple layers of encryption must be decrypted through multiple decryption layers of matching potency in matching order.",
                    baseSvPerPotency = 5,
                ),
                MagicGlyphDefinition(
                    id = "glyph_system_programming_data_decrypt",
                    name = "Decrypt",
                    fixedShape = SpellShape(SpellShapeType.SINGLE_TARGET),
                    actionTemplate = "Decrypt data that uses {potency} as code",
                    longDescription =                     "▪ Use this glyph to decrypt data. Layers of decryption can be linked between the data crystal and the Read or Write glyph, or linked to a Transmit glyph to decrypt the received data.\n" +
                            "▪ Encrypted data must be passed through a Decrypt glyph of matching potency to be read or overwritten. Multiple layers of encryption must be decrypted through multiple decryption layers of matching potency in matching order.",
                    baseSvPerPotency = 6,
                ),
                MagicGlyphDefinition(
                    id = "glyph_system_programming_data_code",
                    name = "Code",
                    defaultDuration = SpellDuration.ROUNDS,
                    fixedShape = SpellShape(SpellShapeType.SINGLE_TARGET),
                    actionTemplate = "Roll Int + System Programming + potency as a crafting check to write a program",
                    longDescription =                     "▪ Create programs. Roll Int + System Programming + potency every round as a crafting check to write the program. More information about programs and their creation can be found in the the A System of Information chapter of this book.\n" +
                            "▪ Can only be used while having access to a terminal or while in Immersion. This glyph counts as a program itself and has to exist parallel to the program being developed by it: their total potency is limited by the capacity of the terminal or Immersion.",
                    baseSvPerPotency = 5,
                ),
            )
        ),
        MagicFrameDefinition(
            id = "frame_spellcraft_disrupt_disrupt",
            name = "Spellcraft: Disrupt > Disrupt",
            associatedSkillId = "scdisrupt",
            glyphs = listOf(
                MagicGlyphDefinition(
                    id = "glyph_spellcraft_disrupt_disrupt_disrupt",
                    name = "Disrupt",
                    actionTemplate = "Roll POW + Disrupt + {potency} against target spell’s coherence",
                    longDescription =                     "▪ Attempt to disrupt an existing spell. Roll POW + Disrupt modified by the spell’s potency against the target spell’s coherence. On a success, the spell stops functioning.\n" +
                            "▪ On failure, causes Feedback: for every point by which the check missed the DC, the caster of the Disrupt loses 1 point of magic energy and takes 1 point of internal damage.\n" +
                            "▪ Critical hits with Disrupt checks against charged and Essence Bound runes cause the rune to overload. An overloaded rune can’t take in magic energy until it is repaired with a Rune crafting check and, in the case of Essence Bound runes, the overload deals 1 HP internal damage to their wearer for each Binding Level.\n" +
                            "▪ Can be used as a Magical Reaction to prevent a spell from manifesting.\n" +
                            "▪ When cast with a duration, roll Disrupt against one spell per round. If cast with a duration on a target, this targeted spell can be one that is in effect on them, or a spell being cast by them. When it fails to dispel a target spell, it fizzles out and immediately stops working in addition to causing Feedback.",
                    baseSvPerPotency = 3,
                ),
                MagicGlyphDefinition(
                    id = "glyph_spellcraft_disrupt_disrupt_block",
                    name = "Block",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Reduce potency of specified magic skill’s effects by {potency}",
                    longDescription =                     "▪ Targeted Magic skill defined by image\n" +
                            "▪ Makes spells belonging to the selected skill more difficult to cast for its target, or inside its area when Shaped. Every spell using the targeted skill has its potency reduced by the Blockade’s potency. Spells that have their potency reduced to 0 immediately fizzle out without taking effect. This reduction also applies to already existing magic effects, runes, and potions that store an actual spell rather than imitating one.\n" +
                            "▪ Characters that are trained in the targeted Magic skill can feel this effect’s presence as a strange, empty feeling; or as if being submerged underwater – but they cannot tell its potency without further analysis.",
                    baseSvPerPotency = 30,
                ),
            )
        ),
        MagicFrameDefinition(
            id = "frame_spellcraft_sight_sight",
            name = "Spellcraft: Sight > Sight",
            associatedSkillId = "scsight",
            glyphs = listOf(
                MagicGlyphDefinition(
                    id = "glyph_spellcraft_sight_sight_sight",
                    name = "Sight",
                    defaultDuration = SpellDuration.ROUNDS,
                    actionTemplate = "Roll INT + Sight + {potency} to analyze spells",
                    longDescription =                     "▪ Default shape: single target. Can only target the caster with no shape modifications.\n" +
                            "▪ See magic effects inside field of view. Add the potency of the spell to any Spellcraft: Sight checks made to identify and analyze magic. More details on magic analysis in the Detecting, disrupting and countering spells section of this chapter.",
                    baseSvPerPotency = 3,
                ),
            )
        ),
        MagicFrameDefinition(
            id = "frame_spellcraft_transfer_transfer",
            name = "Spellcraft: Transfer > Transfer",
            associatedSkillId = "sctransfer",
            glyphs = listOf(
                MagicGlyphDefinition(
                    id = "glyph_spellcraft_transfer_transfer_transfer_consented",
                    name = "Transfer – Consented",
                    actionTemplate = "Transfer {potency} MP to or from target, battery, or rune, where {potency} = Transfer skill level",
                    longDescription =                     "▪ Transfer magic energy to or from a consenting target, a battery, or rune. Spellcraft: Transfer skill level limits the maximum amount of magic energy that can be transferred for each MA spent.",
                    baseSvPerPotency = 0,
                ),
                MagicGlyphDefinition(
                    id = "glyph_spellcraft_transfer_transfer_transfer_forced",
                    name = "Transfer – Forced",
                    actionTemplate = "Transfer {potency} MP from unwilling target, where {potency} <= Transfer skill level",
                    longDescription =                     "▪ Transfer magic energy from an unwilling target. Transfer 1 point of magic energy per potency, up to Transfer skill level. The target can roll ER against this spell to resist its effects.",
                    baseSvPerPotency = 4,
                )
            )
        )
    )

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
