package com.janetseran.shroudedcompanion.data.model

object AttributeHelpInfo {
    val CATEGORY_HELPTEXTS: Map<AttributeCategory, String> = mapOf(
        AttributeCategory.BODY to "Body attributes represent a person’s physical characteristics: how much weight they can lift, how quick their reflexes are, how much damage they can take, or how resistant they are to poisoning and drugs.",
        AttributeCategory.MIND to "Mind attributes represent a person’s mental capabilities – how quick their thinking is, how good they are at solving problems, their learning ability, their prowess at maintaining magical effects over periods of time, and their resistance to mind-based effects and magic.",
        AttributeCategory.SPIRIT to "Spirit attributes represent a person’s force of personality, social presence, and emotions: how easily they can affect and manipulate others and how resistant they are to emotional manipulation",
        AttributeCategory.ESSENCE to "Essence attributes represent the person’s metaphysical essence, the source of energy for their entire existence – Power is free potential, allowing them to wield magic, while Integrity represents how healthy or fractured their essence is. These attributes show how quickly and effectively a character can use magic, as well as determining the size of their magic reserves."
    )

    val CATEGORY_SPECIAL_NOTES: Map<AttributeCategory, List<String>> = mapOf(
        AttributeCategory.BODY to listOf(
            "The higher value between Strength and Agility determines the number of starting Skill Points for General and Combat skills.",
            "If Strength or Agility is reduced to 0, the character is paralyzed (unable to move or take Combat Actions, but can speak or use Magic Actions).",
            "If Vitality reaches 0, the character is dead and must be revived. If not revived shortly, they are resurrected by a necromancer into a new body at a life insurance clinic."
        ),
        AttributeCategory.MIND to listOf(
            "If either Intelligence or Willpower is reduced to 0, the character is unconscious and cannot take any action."
        ),
        AttributeCategory.SPIRIT to listOf(
            "If either Charisma or Resilience is reduced to 0, the character loses the ability to communicate in any way including speaking and sign language, and cannot take any Magic Action. However, they can still move and take Combat Actions."
        ),
        AttributeCategory.ESSENCE to listOf(
            "If Power is reduced to 0, all binding is immediately deactivated (including rune tattoos, which vanish completely), magic reserves immediately drop 0 and magic reserve regeneration is halted until Power is restored to maximum",
            "If Integrity is reduced to 0, the character dies and cannot be revived or resurrected by any means, nor do they go into an afterlife – they simply cease to exist"
        )
    )

    val ATTRIBUTE_BULLET_POINTS: Map<AttributeKey, List<String>> = mapOf(
        AttributeKey.STR to listOf(
            "Determines how much weight of equipment a character can use in combat",
            "Can affect damage dealt with melee and certain ranged weapons",
            "A high Strength character is physically fit and muscular, and tends to work out often",
            "A low Strength character is typically soft and weak"
        ),
        AttributeKey.AGI to listOf(
            "Determines the number of Combat Actions a character can take per round in combat",
            "Used as a base value for attack and defense rolls in combat",
            "Used as part of the calculation for determining turn order in combat",
            "A high Agility character has quick reflexes, nimble moves and high flexibility",
            "A low Agility character is usually more rigid and tense, or even outright clumsy"
        ),
        AttributeKey.VIT to listOf(
            "Used as part of the calculation of a character’s hit points",
            "Used as a base value for Body Resistance, which governs resistance to physical effects such as poison",
            "A high Vitality character is healthy, rarely gets sick and has an iron stomach",
            "A low Vitality character is sickly and catches illnesses more often"
        ),
        AttributeKey.INT to listOf(
            "Determines the number of starting Skill Points for Knowledge and Magic skills",
            "Used as a basis for knowledge and crafting-related skills",
            "Used as part of the calculation for determining turn order in combat",
            "A high Intelligence character solves problems quickly and may routinely do puzzles to stay sharp",
            "A low Intelligence character is a slow learner who may not retain information very well"
        ),
        AttributeKey.WIL to listOf(
            "Determines the number of magic effects that can be maintained at the same time",
            "Used as a base roll for maintaining magic effects over time",
            "Used as part of the calculation of a character’s hit points",
            "Used as a base value for Mind Resistance, which governs resistance to mental effects such as hallucinations",
            "A high Willpower character is mentally sound and maintains focus well",
            "A low Willpower character tends to lose focus and can be easily tricked"
        ),
        AttributeKey.CHA to listOf(
            "Used as a base value for most social skills",
            "With certain perks, also part of the calculation for determining turn order in combat",
            "With certain perks, can be used as a form of defense against attacks",
            "A high Charisma character persuasive, approachable, and social",
            "A low Charisma character typically has antisocial tendencies and has trouble talking convincingly"
        ),
        AttributeKey.RES to listOf(
            "Used as a base value for Spirit Resistance, which governs resistance to emotional effects such as fear",
            "Used as part of the calculation of a character’s hit points",
            "A high Resilience character is emotionally stable and remains resolute in stressful situations",
            "A low Resilience character is quickly triggered and easily falls for emotional manipulation"
        ),
        AttributeKey.POW to listOf(
            "Determines the number of Magic Actions a character can take per round in combat",
            "A minimum (current) value of 4 is necessary for the use of magic without supplements",
            "Used as a base value for spellcrafting and magic attacks",
            "Used as part of the calculation for magic reserves",
            "Used as a base value for Essence Resistance, which might allow a character to completely ignore magical effects",
            "Bound items and runes reduce it while the item/rune is equipped",
            "A high Power character has a strong aura and can easily manipulate surrounding energy",
            "A low Power character’s aura is dimmer and less intense"
        ),
        AttributeKey.IGR to listOf(
            "Default level is 10 for new characters",
            "Used as part of the calculation for magic reserves",
            "Can be permanently reduced to fuel exceptionally powerful magic effects",
            "Cannot be healed if reduced",
            "A character with reduced Integrity can seem fractured and broken for magical observers"
        )
    )
}
