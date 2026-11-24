package com.example.shroudedcompanion.data.repository

import com.example.shroudedcompanion.data.model.AttributeKey
import com.example.shroudedcompanion.data.model.SkillCategory
import com.example.shroudedcompanion.data.model.SkillDefinition
import com.example.shroudedcompanion.data.model.SkillDifficultyModifiers
import com.example.shroudedcompanion.data.model.SkillPerk
import kotlin.String

object SkillsRepository {
    /**
     * Add your skill definitions manually to this list.
     * Skills are grouped into General, Knowledge, Combat, and Magic categories.
     */
    val ALL_SKILLS: List<SkillDefinition> = listOf(
        SkillDefinition(
            id = "art",
            name = "Art",
            category = SkillCategory.GENERAL,
            baseDifficulty = 1.0,
            description = "Crafting skill. Choose a form of creative art (painting, sculpting, woodworking, authoring, poetry, etc.): you may craft items related to the field you choose. Performative art (such as music) is not included in this skill. You can take this skill multiple times, choosing a different art form for each. Some rituals involve certain art pieces: you may provide these if your type of Art matches what the ritual asks for. You may choose the same or different perks for each of them, as they are considered separate skills.",
            associatedAttribute = AttributeKey.CHA,
            level5Perks = listOf(
                SkillPerk(
                    id = "art5a",
                    name = "Well-known",
                    description = "art pieces’ Fame category becomes Well-known, increasing potential selling price. If you chose this as your Prelude perk, multiply your starting money by 1.5.",
                    moneyModifier = 1.5,
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "art5b",
                    name = "Ritualistic",
                    description = "when a ritual is asking for an art piece as part of its process, your art pieces may be used as part of these rituals even if they are not the type of object the ritual originally asks for (for example, with this perk you may use a painting even if the ritual is originally intended to use a wooden figure).",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "art10a",
                    name = "Famous",
                    description = "art pieces’ Fame category becomes Famous, further increasing selling price. This fame can also influence social interactions: in situations where it is applicable, gain 2 Advantages on Cha-based checks like Persuasion or Intimidate.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "art10b",
                    name = "Iconic",
                    description = "when using your art pieces as part of a ritual, your Art skill level may be added to any rolls or DCs associated with the ritual, decided by the ritualist.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "charm",
            name = "Charm",
            category = SkillCategory.GENERAL,
            baseDifficulty = 1.0,
            description = "used to attract, influence and seduce people. A high Charm usually indicates a skill in makeup, etiquette, and a level of personal hygiene above average. Roll: Charm+Cha opposed by SR – on a success, the target’s attitude towards the charmer is improved.",
            associatedAttribute = AttributeKey.CHA,
            level5Perks = listOf(
                SkillPerk(
                    id = "charm5a",
                    name = "Distraction",
                    description = "in combat, spend a CA to roll Charm + Cha opposed by SR – on a success, the target is distracted by your charming display until the end of the turn, or until they are attacked. This is considered an Emotional Effect. While this lasts, their attack rolls against you gain 1 Disadvantage. The next attack against them by anyone other than the charmer is an automatic success with guaranteed critical. For each use of this effect against the same target, the target receives a +2 bonus on their resistance roll.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "charm5b",
                    name = "Too pretty to hurt",
                    description = "in combat, when you are not considered defenseless, you may roll Charm + Cha in place of a normal defense roll against attacks from opponents you have not dealt damage to. Dealing damage to a target makes them immune to this effect, and defense rolls must be rolled normally. Advantage and Disadvantage dice from Stances do not apply to this roll.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "charm10a",
                    name = "Soul Gaze",
                    description = "in combat, spend an Action to roll Charm + POW opposed by SR – on a success, you lock the target’s gaze with your own. They are unable to look away, become Stunned (only once, when this ability is first used on them), and they are considered Defenseless until your next Action. This is considered an Emotional Effect. While under this effect, any attack against them is an automatic success and crit, however, taking damage causes them to look away, canceling the accumulation of this effect. If you can maintain this effect for a number of subsequent Actions equal to the target’s Resilience attribute, the target becomes unconscious as if reduced to 0 HP by shock damage. Outside of combat, while Actions are not being used, the number of subsequent successful rolls are still required to make the target pass out. Despite not costing any magic energy to perform nor does it trigger Concentration rolls to maintain, this is a magical effect and as such counts towards your number of maintained effects.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "charm10b",
                    name = "No, that one",
                    description = "When Too pretty to hurt applies to an attack roll, if the defense roll is successful you may redirect the attack against any other target within range of it. If it hits, it’s guaranteed to be critical.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "conc",
            name = "Concentration",
            category = SkillCategory.GENERAL,
            baseDifficulty = 1.0,
            description = "Resistance skill. Used in the calculation of Mind Resistance and in rolls made to maintain magical effects with a duration. More about maintaining magical effects in the All you need to know about magic chapter of this book.",
            associatedAttribute = AttributeKey.WIL,
            level5Perks = listOf(
                SkillPerk(
                    id = "conc5a",
                    name = "Centered",
                    description = "when maintaining magical effects, the first Concentration roll for each individual effect automatically succeeds. Rolls that automatically succeed due to the DC being lower than the base of the check do not count for this effect: the perk grants an automatic success where a roll would otherwise be needed. Treat subsequent Concentration rolls normally. This perk applies even if the first roll for maintaining a spell is caused by the Stun condition.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "conc5b",
                    name = "Shake off",
                    description = "during combat, you may spend one Action to attempt removing a single Mental effect from yourself. The DC of this roll is the same as the DC of the initial roll to resist the effect. Outside of combat, as turns are not measured, you may remove any or all mind affecting effects from yourself, rolling for each of them individually. You may use an Action for this roll even if an effect would make you lose all Actions in a round.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "conc10a",
                    name = "Unmatched focus",
                    description = "when casting a magical effect with a duration, you may choose to maintain it indefinitely, without any rolls. This effect still counts towards your maximum limit of simultaneous maintained effects. Becoming stunned still triggers a Concentration check, and failing it, becoming unconscious, or dying still causes this magical effect to stop functioning as normal. You may only maintain a single effect this way at any time: choosing a new one causes the previous effect to start triggering Concentration checks as normal.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "conc10b",
                    name = "Zoning out",
                    description = "you can intentionally blank out your mind, removing any and all mind-affecting effects from yourself without any rolls. In combat, this uses up an entire round’s worth of Actions, during which you cannot take any Action or Reaction. You may use Actions for this even if an effect would make you lose all Actions in a round.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "craft_energy",
            name = "Craft (Energy W)",
            category = SkillCategory.GENERAL,
            baseDifficulty = 1.0,
            description = "Crafting skill. Choose a form of crafting (energy weapons, melee weapons, projectile weapons, magical weapons, accessories, soft armor, hard armor, tools): you may craft items related to the field you choose. Without perks, you may only craft items up to Decent quality. You can take this skill multiple times, choosing a different item type for each. You can choose the same or different perks for each of them, as they are considered separate skills. The chosen perks only apply to the crafting process of the specific crafting you chose them for. If you choose this as your Prelude skill, multiply your starting money by 1.5.",
            associatedAttribute = AttributeKey.INT,
            moneyModifier = 1.5,
            level5Perks = listOf(
                SkillPerk(
                    id = "craft5a",
                    name = "Artisan",
                    description = "you may craft items up to Great quality. Unlock Masterwork traits for items you craft.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "craft5b",
                    name = "Production line",
                    description = "when crafting multiple copies of the same item (up to a number equaling skill level), you may treat them as a single crafting process. The crafting DC is increased by 1 per additional copy, while the total crafting value is the sum of all items crafted, reduced by 10 points for each copy beyond the first. Total cost is the sum of all costs.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "craft10a",
                    name = "Grand Master",
                    description = "you may craft items up to Top Tier quality. The base DC of crafting higher quality items is reduced by 1 per quality level, and the final Crafting Cost of your items is reduced by 20% without affecting selling price. Crafting checks made with any crafting skill (including crafting skills other than Craft) gain 1 Advantage. This Advantage stacks for every Grand Master perk you unlock.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "craft10b",
                    name = "5-minute crafts",
                    description = "reduce the base crafting interval by one category. When crafting multiple copies of the same item, the DC is no longer increased by additional copies, and you can further decrease the total crafting value by 10 points for each copy beyond the first. You can also reduce the Crafting Cost of items beyond the first by 25% without affecting selling price.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "craft_melee",
            name = "Craft (Melee W)",
            category = SkillCategory.GENERAL,
            baseDifficulty = 1.0,
            description = "Crafting skill. Choose a form of crafting (energy weapons, melee weapons, projectile weapons, magical weapons, accessories, soft armor, hard armor, tools): you may craft items related to the field you choose. Without perks, you may only craft items up to Decent quality. You can take this skill multiple times, choosing a different item type for each. You can choose the same or different perks for each of them, as they are considered separate skills. The chosen perks only apply to the crafting process of the specific crafting you chose them for. If you choose this as your Prelude skill, multiply your starting money by 1.5.",
            associatedAttribute = AttributeKey.INT,
            moneyModifier = 1.5,
            level5Perks = listOf(
                SkillPerk(
                    id = "craft5a",
                    name = "Artisan",
                    description = "you may craft items up to Great quality. Unlock Masterwork traits for items you craft.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "craft5b",
                    name = "Production line",
                    description = "when crafting multiple copies of the same item (up to a number equaling skill level), you may treat them as a single crafting process. The crafting DC is increased by 1 per additional copy, while the total crafting value is the sum of all items crafted, reduced by 10 points for each copy beyond the first. Total cost is the sum of all costs.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "craft10a",
                    name = "Grand Master",
                    description = "you may craft items up to Top Tier quality. The base DC of crafting higher quality items is reduced by 1 per quality level, and the final Crafting Cost of your items is reduced by 20% without affecting selling price. Crafting checks made with any crafting skill (including crafting skills other than Craft) gain 1 Advantage. This Advantage stacks for every Grand Master perk you unlock.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "craft10b",
                    name = "5-minute crafts",
                    description = "reduce the base crafting interval by one category. When crafting multiple copies of the same item, the DC is no longer increased by additional copies, and you can further decrease the total crafting value by 10 points for each copy beyond the first. You can also reduce the Crafting Cost of items beyond the first by 25% without affecting selling price.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "craft_projectile",
            name = "Craft (Projectile W)",
            category = SkillCategory.GENERAL,
            baseDifficulty = 1.0,
            description = "Crafting skill. Choose a form of crafting (energy weapons, melee weapons, projectile weapons, magical weapons, accessories, soft armor, hard armor, tools): you may craft items related to the field you choose. Without perks, you may only craft items up to Decent quality. You can take this skill multiple times, choosing a different item type for each. You can choose the same or different perks for each of them, as they are considered separate skills. The chosen perks only apply to the crafting process of the specific crafting you chose them for. If you choose this as your Prelude skill, multiply your starting money by 1.5.",
            associatedAttribute = AttributeKey.INT,
            moneyModifier = 1.5,
            level5Perks = listOf(
                SkillPerk(
                    id = "craft5a",
                    name = "Artisan",
                    description = "you may craft items up to Great quality. Unlock Masterwork traits for items you craft.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "craft5b",
                    name = "Production line",
                    description = "when crafting multiple copies of the same item (up to a number equaling skill level), you may treat them as a single crafting process. The crafting DC is increased by 1 per additional copy, while the total crafting value is the sum of all items crafted, reduced by 10 points for each copy beyond the first. Total cost is the sum of all costs.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "craft10a",
                    name = "Grand Master",
                    description = "you may craft items up to Top Tier quality. The base DC of crafting higher quality items is reduced by 1 per quality level, and the final Crafting Cost of your items is reduced by 20% without affecting selling price. Crafting checks made with any crafting skill (including crafting skills other than Craft) gain 1 Advantage. This Advantage stacks for every Grand Master perk you unlock.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "craft10b",
                    name = "5-minute crafts",
                    description = "reduce the base crafting interval by one category. When crafting multiple copies of the same item, the DC is no longer increased by additional copies, and you can further decrease the total crafting value by 10 points for each copy beyond the first. You can also reduce the Crafting Cost of items beyond the first by 25% without affecting selling price.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "craft_magic",
            name = "Craft (Magical W)",
            category = SkillCategory.GENERAL,
            baseDifficulty = 1.0,
            description = "Crafting skill. Choose a form of crafting (energy weapons, melee weapons, projectile weapons, magical weapons, accessories, soft armor, hard armor, tools): you may craft items related to the field you choose. Without perks, you may only craft items up to Decent quality. You can take this skill multiple times, choosing a different item type for each. You can choose the same or different perks for each of them, as they are considered separate skills. The chosen perks only apply to the crafting process of the specific crafting you chose them for. If you choose this as your Prelude skill, multiply your starting money by 1.5.",
            associatedAttribute = AttributeKey.INT,
            moneyModifier = 1.5,
            level5Perks = listOf(
                SkillPerk(
                    id = "craft5a",
                    name = "Artisan",
                    description = "you may craft items up to Great quality. Unlock Masterwork traits for items you craft.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "craft5b",
                    name = "Production line",
                    description = "when crafting multiple copies of the same item (up to a number equaling skill level), you may treat them as a single crafting process. The crafting DC is increased by 1 per additional copy, while the total crafting value is the sum of all items crafted, reduced by 10 points for each copy beyond the first. Total cost is the sum of all costs.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "craft10a",
                    name = "Grand Master",
                    description = "you may craft items up to Top Tier quality. The base DC of crafting higher quality items is reduced by 1 per quality level, and the final Crafting Cost of your items is reduced by 20% without affecting selling price. Crafting checks made with any crafting skill (including crafting skills other than Craft) gain 1 Advantage. This Advantage stacks for every Grand Master perk you unlock.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "craft10b",
                    name = "5-minute crafts",
                    description = "reduce the base crafting interval by one category. When crafting multiple copies of the same item, the DC is no longer increased by additional copies, and you can further decrease the total crafting value by 10 points for each copy beyond the first. You can also reduce the Crafting Cost of items beyond the first by 25% without affecting selling price.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "craft_soft",
            name = "Craft (Soft A)",
            category = SkillCategory.GENERAL,
            baseDifficulty = 1.0,
            description = "Crafting skill. Choose a form of crafting (energy weapons, melee weapons, projectile weapons, magical weapons, accessories, soft armor, hard armor, tools): you may craft items related to the field you choose. Without perks, you may only craft items up to Decent quality. You can take this skill multiple times, choosing a different item type for each. You can choose the same or different perks for each of them, as they are considered separate skills. The chosen perks only apply to the crafting process of the specific crafting you chose them for. If you choose this as your Prelude skill, multiply your starting money by 1.5.",
            associatedAttribute = AttributeKey.INT,
            moneyModifier = 1.5,
            level5Perks = listOf(
                SkillPerk(
                    id = "craft5a",
                    name = "Artisan",
                    description = "you may craft items up to Great quality. Unlock Masterwork traits for items you craft.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "craft5b",
                    name = "Production line",
                    description = "when crafting multiple copies of the same item (up to a number equaling skill level), you may treat them as a single crafting process. The crafting DC is increased by 1 per additional copy, while the total crafting value is the sum of all items crafted, reduced by 10 points for each copy beyond the first. Total cost is the sum of all costs.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "craft10a",
                    name = "Grand Master",
                    description = "you may craft items up to Top Tier quality. The base DC of crafting higher quality items is reduced by 1 per quality level, and the final Crafting Cost of your items is reduced by 20% without affecting selling price. Crafting checks made with any crafting skill (including crafting skills other than Craft) gain 1 Advantage. This Advantage stacks for every Grand Master perk you unlock.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "craft10b",
                    name = "5-minute crafts",
                    description = "reduce the base crafting interval by one category. When crafting multiple copies of the same item, the DC is no longer increased by additional copies, and you can further decrease the total crafting value by 10 points for each copy beyond the first. You can also reduce the Crafting Cost of items beyond the first by 25% without affecting selling price.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "craft_hard",
            name = "Craft (Hard A)",
            category = SkillCategory.GENERAL,
            baseDifficulty = 1.0,
            description = "Crafting skill. Choose a form of crafting (energy weapons, melee weapons, projectile weapons, magical weapons, accessories, soft armor, hard armor, tools): you may craft items related to the field you choose. Without perks, you may only craft items up to Decent quality. You can take this skill multiple times, choosing a different item type for each. You can choose the same or different perks for each of them, as they are considered separate skills. The chosen perks only apply to the crafting process of the specific crafting you chose them for. If you choose this as your Prelude skill, multiply your starting money by 1.5.",
            associatedAttribute = AttributeKey.INT,
            moneyModifier = 1.5,
            level5Perks = listOf(
                SkillPerk(
                    id = "craft5a",
                    name = "Artisan",
                    description = "you may craft items up to Great quality. Unlock Masterwork traits for items you craft.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "craft5b",
                    name = "Production line",
                    description = "when crafting multiple copies of the same item (up to a number equaling skill level), you may treat them as a single crafting process. The crafting DC is increased by 1 per additional copy, while the total crafting value is the sum of all items crafted, reduced by 10 points for each copy beyond the first. Total cost is the sum of all costs.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "craft10a",
                    name = "Grand Master",
                    description = "you may craft items up to Top Tier quality. The base DC of crafting higher quality items is reduced by 1 per quality level, and the final Crafting Cost of your items is reduced by 20% without affecting selling price. Crafting checks made with any crafting skill (including crafting skills other than Craft) gain 1 Advantage. This Advantage stacks for every Grand Master perk you unlock.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "craft10b",
                    name = "5-minute crafts",
                    description = "reduce the base crafting interval by one category. When crafting multiple copies of the same item, the DC is no longer increased by additional copies, and you can further decrease the total crafting value by 10 points for each copy beyond the first. You can also reduce the Crafting Cost of items beyond the first by 25% without affecting selling price.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "craft_access",
            name = "Craft (Accessories)",
            category = SkillCategory.GENERAL,
            baseDifficulty = 1.0,
            description = "Crafting skill. Choose a form of crafting (energy weapons, melee weapons, projectile weapons, magical weapons, accessories, soft armor, hard armor, tools): you may craft items related to the field you choose. Without perks, you may only craft items up to Decent quality. You can take this skill multiple times, choosing a different item type for each. You can choose the same or different perks for each of them, as they are considered separate skills. The chosen perks only apply to the crafting process of the specific crafting you chose them for. If you choose this as your Prelude skill, multiply your starting money by 1.5.",
            associatedAttribute = AttributeKey.INT,
            moneyModifier = 1.5,
            level5Perks = listOf(
                SkillPerk(
                    id = "craft5a",
                    name = "Artisan",
                    description = "you may craft items up to Great quality. Unlock Masterwork traits for items you craft.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "craft5b",
                    name = "Production line",
                    description = "when crafting multiple copies of the same item (up to a number equaling skill level), you may treat them as a single crafting process. The crafting DC is increased by 1 per additional copy, while the total crafting value is the sum of all items crafted, reduced by 10 points for each copy beyond the first. Total cost is the sum of all costs.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "craft10a",
                    name = "Grand Master",
                    description = "you may craft items up to Top Tier quality. The base DC of crafting higher quality items is reduced by 1 per quality level, and the final Crafting Cost of your items is reduced by 20% without affecting selling price. Crafting checks made with any crafting skill (including crafting skills other than Craft) gain 1 Advantage. This Advantage stacks for every Grand Master perk you unlock.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "craft10b",
                    name = "5-minute crafts",
                    description = "reduce the base crafting interval by one category. When crafting multiple copies of the same item, the DC is no longer increased by additional copies, and you can further decrease the total crafting value by 10 points for each copy beyond the first. You can also reduce the Crafting Cost of items beyond the first by 25% without affecting selling price.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "craft_tool",
            name = "Craft (Tools)",
            category = SkillCategory.GENERAL,
            baseDifficulty = 1.0,
            description = "Crafting skill. Choose a form of crafting (energy weapons, melee weapons, projectile weapons, magical weapons, accessories, soft armor, hard armor, tools): you may craft items related to the field you choose. Without perks, you may only craft items up to Decent quality. You can take this skill multiple times, choosing a different item type for each. You can choose the same or different perks for each of them, as they are considered separate skills. The chosen perks only apply to the crafting process of the specific crafting you chose them for. If you choose this as your Prelude skill, multiply your starting money by 1.5.",
            associatedAttribute = AttributeKey.INT,
            moneyModifier = 1.5,
            level5Perks = listOf(
                SkillPerk(
                    id = "craft5a",
                    name = "Artisan",
                    description = "you may craft items up to Great quality. Unlock Masterwork traits for items you craft.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "craft5b",
                    name = "Production line",
                    description = "when crafting multiple copies of the same item (up to a number equaling skill level), you may treat them as a single crafting process. The crafting DC is increased by 1 per additional copy, while the total crafting value is the sum of all items crafted, reduced by 10 points for each copy beyond the first. Total cost is the sum of all costs.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "craft10a",
                    name = "Grand Master",
                    description = "you may craft items up to Top Tier quality. The base DC of crafting higher quality items is reduced by 1 per quality level, and the final Crafting Cost of your items is reduced by 20% without affecting selling price. Crafting checks made with any crafting skill (including crafting skills other than Craft) gain 1 Advantage. This Advantage stacks for every Grand Master perk you unlock.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "craft10b",
                    name = "5-minute crafts",
                    description = "reduce the base crafting interval by one category. When crafting multiple copies of the same item, the DC is no longer increased by additional copies, and you can further decrease the total crafting value by 10 points for each copy beyond the first. You can also reduce the Crafting Cost of items beyond the first by 25% without affecting selling price.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "drive",
            name = "Drive",
            category = SkillCategory.GENERAL,
            baseDifficulty = 1.0,
            description = "Agi or Int: drive various vehicles. Vehicles, driving rolls and DCs are explained in the Equipment, money, and all material things chapter of this book. Training in this skill includes owning a driver’s license, but does not include owning a vehicle. By default, the Drive skill allows operating only Small and Medium vehicles on Land, Rail, and Water. You can Provide a Service with this skill, but if you do not own a vehicle, you can only roll Attribute/2 + Skill level/2 (rounded down) dice as you need to use a provided one.",
            associatedAttribute = AttributeKey.AGI,
            level5Perks = listOf(
                SkillPerk(
                    id = "drive5a",
                    name = "Specialization",
                    description = "This Perk has two options, seen below. You can choose the other Specialization when you gain another Perk from this skill. Choosing either of them as your Prelude Perk multiplies your starting money by 1.5. - Heavy Vehicles: you can make Drive checks to operate Large and Massive vehicles OR: - Pilot: you can make Drive checks to operate Air vehicles",
                    moneyModifier = 1.5,
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "drive5b",
                    name = "Stunt driver",
                    description = "Unlocks stunt maneuvers when driving Small and Medium vehicles. Non-stunt maneuver checks gain 1 Advantage.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "drive10a",
                    name = "Professional",
                    description = "When driving a vehicle of your specialization, you may take 10 in place of any roll made to attempt maneuvers and on rolls made when Providing a Service. Obtaining this perk provides a one-time 50% discount on purchasing a single vehicle that you can operate.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "drive10b",
                    name = "Carbrained",
                    description = "Non-stunt maneuver checks gain 1 additional Advantage and Stunt maneuver checks gain 1 Advantage. If Power > 4, may roll Drive with POW instead of Agi or Int; while doing so, non-stunt maneuver checks (except Recovery) automatically succeed, Stunt checks gain 1 additional Advantage, and you can use the Overdrive maneuver.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "empathy",
            name = "Empathy",
            category = SkillCategory.GENERAL,
            baseDifficulty = 1.0,
            description = "used to identify intentions, truthfulness and the general attitude of someone based on body language and conversation. Roll: Empathy + Cha opposed by ER; or counter-rolls: you may roll Empathy + Cha against someone’s Persuasion, Intimidation or Charm roll in place of an MR or SR check. This does not work against magical effects that require an MR or SR roll.",
            associatedAttribute = AttributeKey.CHA,
            level5Perks = listOf(
                SkillPerk(
                    id = "empathy5a",
                    name = "Emotional attunement",
                    description = "spend 10 minutes to roll Empathy + Cha against an emotional effect’s DC or coherence on self or a single target to identify it. You can then roll again to remove it. Can also be used to restore 1 point of Spirit Attribute, in this case the DC is the target’s SR. Cannot be used in combat.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "empathy5b",
                    name = "Intuition",
                    description = "you add your Charisma to the Initiative calculated attribute. You automatically assume a Defensive stance during Surprise rounds in combat and aren’t considered Defenseless.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "empathy10a",
                    name = "Limited telepathy",
                    description = "able to suggest feelings and simple thoughts through concentration (without signing or speaking) to one target at a time. If the target knows about and willingly accepts the connection, no roll is needed, but you may roll Empathy + POW opposed by SR each round in case of unwilling targets. Only works on targets you can see and who are within your Large Aura. Despite not costing any magic energy to perform nor does it trigger Concentration rolls to maintain, this is a magical effect and as such counts towards your number of maintained effects. Your target cannot telepathically respond to you unless they also have this Perk.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "empathy10b",
                    name = "Limited precognition",
                    description = "in combat, you can spend 1 Action to study a target you can see who is within your Large Aura. Roll Empathy + Cha opposed by ER: on a success, all your attack and defense rolls against this target gain 1 Advantage for this round. Additionally, this target cannot critically hit you, even with guaranteed criticals.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "end",
            name = "Endurance",
            category = SkillCategory.GENERAL,
            baseDifficulty = 1.0,
            description = "Resistance skill. Used in the calculation of Body Resistance and in rolls made to perform feats of strength. Rolls: Endurance + Str to lift a few inches above ground (DC = weight/4), drag (DC = weight/3), lift overhead or carry (DC = weight/2) an object, person or creature. If lifting a person, add their equipment’s weight to their base weight. As this is not a combat skill, it cannot be used in combat against unwilling targets.",
            associatedAttribute = AttributeKey.STR,
            level5Perks = listOf(
                SkillPerk(
                    id = "end5a",
                    name = "Pack Mule",
                    description = "add Endurance skill level/2 (rounded down) to your Carry calculated attribute. Add Vit/2 (rounded down) to Endurance checks when performing feats of strength.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "end5b",
                    name = "Sturdy",
                    description = "add Endurance skill level to Hit Points and gain 1 Universal DR (effective against all damage except Internal and Psychic).",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "end10a",
                    name = "Bull’s strength",
                    description = "the Carry gained from Strength is doubled. You can also take 10 when performing feats of strength.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "end10b",
                    name = "Last stand",
                    description = "gain 1 additional Universal DR and the HP you gain from Vitality is doubled. When reduced to 0 Hit Points, you may choose to remain conscious and continue acting normally. Further damage received reduces your Vitality as normal. This perk does not prevent death.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "field",
            name = "Fieldcraft",
            category = SkillCategory.GENERAL,
            baseDifficulty = 1.0,
            description = "Agi or Int or Cha: knowledge about plants, animals, weather, fieldwork and cooking. Rolls: Fieldcraft + Int against DC to identify plants, animals, weather patterns; or to cook a meal using real food ingredients. Fieldcraft + Cha opposed by MR to handle animals, including riding ones large enough to carry a person. Fieldcraft + Agi to perform work related to tending plants or animals. You may use this skill to provide services in kitchens, gardens, greenhouses, farmlands and similar places to earn money.",
            associatedAttribute = AttributeKey.INT,
            level5Perks = listOf(
                SkillPerk(
                    id = "field5a",
                    name = "Animal friend",
                    description = "you have made an animal friend. Create a Basic animal following the rules in the Stories you play chapter of this book and gain it as a friend. Your animal obeys commands, has its own set of skills, and can even help you out in combat. You can train it in any skill it is capable of learning similar to the Instruction skill, but roll Fieldcraft + Int for the training check.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "field5b",
                    name = "Farmwork",
                    description = "you can take your Fieldcraft skill level in place of a roll for any check made with this skill. If you choose this as your Prelude perk, multiply your starting money by 1.5.",
                    moneyModifier = 1.5,
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "field10a",
                    name = "Animal companion",
                    description = "increase all attributes (excluding Integrity) of your animal companion by 1. Increase base HP and damage to Standard level. You can also train your animal in one of the following skills: Art, Charm, Empathy, Performance, Thievery.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "field10b",
                    name = "Farmer’s marketer",
                    description = "using your connections in the industry, when a ritual, crafting skill or spell needs you to provide some material with a monetary cost, you can reduce the total cost by 20%. In addition, when you provide services using this skill, gain 3 additional dice.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "forgery",
            name = "Forgery",
            category = SkillCategory.GENERAL,
            baseDifficulty = 1.0,
            description = "Crafting skill. May be used to craft disguises, forge documents, copy keys and signatures. If you choose this as your Prelude skill, multiply your starting money by 1.5.",
            associatedAttribute = AttributeKey.INT,
            moneyModifier = 1.5,
            level5Perks = listOf(
                SkillPerk(
                    id = "forgery5a",
                    name = "Magic forger",
                    description = "unlocks the option to craft forgeries that use magical identifiers, like security keys or ID badges.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "forgery5b",
                    name = "Impeccable",
                    description = "when rolling to craft forgeries or disguises, each result that surpasses the crafting DC by at least 5 increases the final Reveal DC of the forgery by 1, up to a maximum of your Forgery skill level. When crafting items without a Reveal DC such as keys, you may decide to take your Forgery skill level in place of a roll.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "forgery10a",
                    name = "Soulforger",
                    description = "unlocks the option to copy essence imprints and magical signatures, and craft magical disguises and forgeries using these.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "forgery10b",
                    name = "Perfect copies",
                    description = "the limitation of the bonus DC from Impeccable is removed. When crafting an item without a Reveal DC, you may immediately finish it at the end of the first crafting interval if your crafting roll is successful.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "intim",
            name = "Intimidation",
            category = SkillCategory.GENERAL,
            baseDifficulty = 1.0,
            description = "Str or Cha: used to frighten and taunt. Spend a CA to use in combat. Target must be able to see or hear you and you must be able to see the target. Roll: Intimidation + Str or Cha opposed by ER. On a successful frighten check, the target is demoralized and potentially becomes more helpful; in combat, they can’t take reactions until your next action and lose morale. On a successful taunt check, the target might become hostile and start a fight; in combat, they must target you with their next attack before your next action.",
            associatedAttribute = AttributeKey.CHA,
            level5Perks = listOf(
                SkillPerk(
                    id = "intim5a",
                    name = "Imposing",
                    description = "at the beginning of combat, enemies who can see you must make an SR check against your Str or Cha + 2 × your Intimidation skill level. On a failure, they lose their first action in the first round and lose morale.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "intim5b",
                    name = "Dauntless",
                    description = "if your Intimidation skill level is higher than your opponent’s, you automatically succeed against any Intimidation check made against you. Additionally, when an enemy attempts to attack a character other than you with an attack that you are within range of, you can use a reaction to taunt them. The taunt affects this attack as well as the target’s next attack.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "intim10a",
                    name = "You’re Next",
                    description = "when you affect at least one enemy with Imposing, or when you reduce an enemy to 0 Hit Points, or when you kill an opponent, you may choose one enemy who can see you and who you can see. Roll Intimidation + Str or Cha opposed by SR: if successful, their morale is immediately set to 0.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "intim10b",
                    name = "Daunting",
                    description = "increases the duration of frighten and taunt: their effects persist until the end of the round. The first Intimidation check you make each round costs no CA and can be used as part of another action, including attacks.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "perc",
            name = "Perception",
            category = SkillCategory.GENERAL,
            baseDifficulty = 1.0,
            description = "used to notice and search for things meant to be hidden. Roll: Perception + Int against notice DC-s or forgery reveal DC-s, or counter-rolls against Stealth and Thievery checks.",
            associatedAttribute = AttributeKey.INT,
            level5Perks = listOf(
                SkillPerk(
                    id = "perc5a",
                    name = "Investigator",
                    description = "when rolling Perception checks against forgeries or to notice hidden things, gain 1 Advantage. Counter-rolls against Stealth and Thievery are not affected.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "perc5b",
                    name = "Peripheral vision",
                    description = "when rolling counter-rolls against Stealth and Thievery, gain 1 Advantage. Perception checks against forgeries or to notice hidden things are not affected.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "perc10a",
                    name = "Prime detective",
                    description = "you can take 10 Perception rolls made against forgeries or to notice hidden things. You can act normally during Surprise rounds.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "perc10b",
                    name = "Spotter",
                    description = "when using a ranged weapon while Prone, your attacks are automatically successful and guaranteed critical. Instead of attacking, you can use a CA to communicate targets: you may transfer this effect to an ally’s next ranged attack. You can act normally during Surprise rounds.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "perf",
            name = "Performance",
            category = SkillCategory.GENERAL,
            baseDifficulty = 1.0,
            description = "choose a form of performative art: singing, dancing, or a genre of musical instrument. You may roll Performance + Cha opposed by SR to emotionally affect those who see or hear your performance. You can take this skill multiple times, choosing a different art form for each. You may choose the same or different perks for each of them, as they are considered separate skills. Some rituals involve certain performative elements: you may provide these elements if your type of Performance matches what the ritual asks for.",
            associatedAttribute = AttributeKey.CHA,
            level5Perks = listOf(
                SkillPerk(
                    id = "perf5a",
                    name = "Classical performer",
                    description = "you may perform at government-sanctioned events and places, either as a solo act or as part of a group, allowing you to make money using this skill. You need to pass a check depending on the level of the event – your compensation also depends on this. You have access to such venues even on days you are not performing there. If you choose this as your Prelude perk, multiply your starting money by 2.",
                    moneyModifier = 2.0,
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "perf5b",
                    name = "Slums performer",
                    description = "you perform in the streets, the slums, abandoned buildings and smoky pubs. You’re not in this for the money, but in exchange you potentially have a mob at your beck and call. Any time outside of combat in a populated, non-hostile area, you may spend a few minutes to summon your fans. Roll Performance + Cha and divide the result by 3 (rounded down): you gather this many weak-tier non-player characters who treat you with respect and help you to the best of their ability, including taking your side in combat. They leave after helping you with one or two things. When performing as a group, this roll is made using the highest skill level and charisma of the group, regardless of who in the group has this Perk. If you choose this as your Prelude perk, you gain a Standard-tier NPC as a buddy. You and your GM should work together to create them, assigning attributes and skills. You can call your buddy once per session who will help you with something, no questions asked.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "perf10a",
                    name = "Two-World Fame",
                    description = "your outstanding skill and fame grants you a protected celebrity status, which you may use to get out of certain situations involving law enforcement or gain access to information otherwise restricted. You have acquaintances among the nobility and politicians, may get backstage passes to venues, and even the Queens or Governors might recognize your talents. When you interact with high-class characters, you may roll Performance + Cha opposed by ER: on a success, you may ask for a favor that your target can reasonably provide for you. When you make money using this perk, gain 5 additional dice.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "perf10b",
                    name = "Instigator",
                    description = "you are one of those inciters government propaganda warns about. You can use your performance to fanaticize your audience, incite riots and command a mob of people clinging to your every word. When you are able to perform uninterrupted for at least an hour, you can roll Performance + Cha twice. Add up the results: you may command a fanatic mob of this many weak-tier NPCs until they disperse. When performing as a group, the rolls are made using the highest skill level and charisma of the group, regardless of who in the group has this Perk. If more than one person in the group has this perk, roll Performance + Cha one more time and add it to the final number.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "pers",
            name = "Persuasion",
            category = SkillCategory.GENERAL,
            baseDifficulty = 1.0,
            description = "Int or Cha: used to persuade people that you are right and they are wrong. Roll Persuasion + Int or Cha opposed by MR: on a success, they believe you. If you lie too obviously, you might be denied a roll.",
            associatedAttribute = AttributeKey.CHA,
            level5Perks = listOf(
                SkillPerk(
                    id = "pers5a",
                    name = "Barter",
                    description = "when attempting to trade, you may roll Persuasion + Int or Cha opposed by MR to haggle prices. On a success, you buy for less and sell for more. If you choose this as your Prelude perk, multiply your starting money by 1.5.",
                    moneyModifier = 1.5,
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "pers5b",
                    name = "Meek",
                    description = "in combat, if you have not yet attacked this round, you can spend a CA to choose any number of opponents you can see and who can see you. Roll Persuasion + Cha opposed by MR: any opponents that fail this opposed roll can’t target you with attacks or spells this round. Attacking with a weapon or spell cancels this effect.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "pers10a",
                    name = "Tradesperson",
                    description = "using your connections in the markets of the Two Worlds, when a ritual, crafting skill or spell needs you to provide materials with a fixed monetary cost, you can reduce the total cost by 20%. In addition, when you provide a service using any skill, multiply your earnings by 2 – this multiplies any other bonus you have when providing a service with that skill. When selling items you found or crafted, increase the money earned by half the original amount.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "pers10b",
                    name = "Not even there",
                    description = "using Meek no longer costs a CA and can be used as part of another action, excluding attacks. In addition, any enemy you have successfully convinced about you being Meek won’t even notice you: you are considered Hidden from these opponents.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "stab",
            name = "Stability",
            category = SkillCategory.GENERAL,
            baseDifficulty = 1.0,
            description = "Resistance skill. Used in the calculation of Spirit Resistance.",
            associatedAttribute = AttributeKey.RES,
            level5Perks = listOf(
                SkillPerk(
                    id = "stab5a",
                    name = "Inner strength",
                    description = "while you are affected by an Emotional effect in combat, you can spend an Action to ignore the effect for the rest of the round. You may use an Action for this even if an effect would make you lose all CA-s or MA-s in a round.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "stab5b",
                    name = "Inner peace",
                    description = "spend 10 minutes meditating to attempt to remove an Emotional Effect from yourself or restore 1 point of Spirit Ability damage. Make a Resilience check modified negatively by the potency of the effect: on a success, it is removed. Meditating together with others reduces the negative modifier: for each character other than you meditating with you within your Medium Aura, reduce the negative modifier by one. They do not need to be trained in this skill or perk for this effect to apply to you.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "stab10a",
                    name = "Inner fire",
                    description = "after spending the CA to activate Inner strength, you gain a bonus based on your current Stance: in Offensive stance, you can take 10 in place of attack rolls, or in Defensive stance, you can take 10 in place of defense rolls. These last until the end of the round. In Balanced stance, you can re-roll the SR against the effect you chose to ignore with Inner strength: on a success, remove it.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "stab10b",
                    name = "Calming aura",
                    description = "Inner peace checks are no longer modified by the effect’s potency. In addition, when you meditate together with others within your Medium Aura, they can use your Resilience check to remove emotional effects or restore Spirit Ability damage even if they do not have the Inner peace perk.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "stealth",
            name = "Stealth",
            category = SkillCategory.GENERAL,
            baseDifficulty = 1.0,
            description = "used to sneak and hide. Roll: Stealth + Agi opposed by Perception + Int: on a success, go by unnoticed. Certain conditions may modify the DC of this check. You cannot stealth while being actively watched.",
            associatedAttribute = AttributeKey.AGI,
            level5Perks = listOf(
                SkillPerk(
                    id = "stealth5a",
                    name = "Sneak attack",
                    description = "when attacking an unaware or defenseless opponent with a melee or projectile weapon, add Stealth skill level to the attack roll and Stealth skill level/2 rounded down to the damage of the attack.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "stealth5b",
                    name = "Prowler",
                    description = "when using stealth to bypass detection, you may take your Stealth skill level in place of a roll. You may use Stealth against magical detection: roll Stealth + Agi against the sensor’s coherence.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "stealth10a",
                    name = "Hide in plain sight",
                    description = "add your full Stealth skill level to your sneak attack damage instead of only half. In combat, if you have at least half cover, or you are affected by a spell that grants bonuses to Stealth (e.g. Illusions), you can spend a CA to roll Stealth + Agi opposed by the highest Perception + Int among your enemies, on a success, become Hidden until your next action. Certain conditions may modify this DC. If your next action that takes you out of hiding is a melee or projectile attack, it is a Sneak attack.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "stealth10b",
                    name = "Pass without trace",
                    description = "when you bypass detection by Stealth, you can roll Stealth + POW against the same DC to conceal any trace of your passing, including any magical signatures that can otherwise be detected. This makes any Perception or Arcane checks to follow or identify you impossible.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "thief",
            name = "Thievery",
            category = SkillCategory.GENERAL,
            baseDifficulty = 1.0,
            description = "used for picking locks or pockets, and stealing. Despite not being a service, you can make money with it following the Provide a Service rules, although the total earnings are halved. Roll: Thievery + Agi against a DC to pick locks and disarm traps, or Thievery + Agi opposed by Perception + Int to pickpocket, steal things or conceal small objects inside your clothing. Picking locks and disarming traps take 1 minute and cannot be done in combat.",
            associatedAttribute = AttributeKey.AGI,
            level5Perks = listOf(
                SkillPerk(
                    id = "thief5a",
                    name = "Expertise",
                    description = "Thievery checks to pick locks and disarm traps only take 1 round instead of 1 minute. Can also be used in combat by spending all CA-s for a round. You can roll Thievery + POW against magical locks and traps: the DC is their coherence. If chosen as your Prelude perk, multiply your starting money by 1.5.",
                    moneyModifier = 1.5,
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "thief5b",
                    name = "Fast hands",
                    description = "in combat, spend 1 CA to roll Thievery + Agi opposed by Perception + Int. On a success: steal a non-bound item from a target within melee range. This cannot be a piece of armor, clothing, or a weapon they are currently using.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "thief10a",
                    name = "Tool mastery",
                    description = "you can take 10 in place of rolls when picking locks. When “Providing a Service”, you no longer halve the earnings. Picking a lock in combat only costs 1 CA.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "thief10b",
                    name = "Disarming theft",
                    description = "when you use Thievery to pickpocket or steal, gain 1 Advantage. When using Fast hands to steal from an opponent in combat, you can also choose to steal your target’s current weapon or any they have equipped, however it is opposed by your target’s Defense check rather than Perception + Int. You still cannot steal armor or bound items.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "acad",
            name = "Academics",
            category = SkillCategory.KNOWLEDGE,
            baseDifficulty = 1.0,
            description = "knowledge regarding art, language, literature, culture, history and all things non-technical. The DC and duration of research checks depends on the obscurity and legality of the information. For reference: researching a famous painter whose life is recorded in many books is a DC of 5 and takes a few minutes in a library, while researching the specific celebratory practices of a long-extinct tribe of humans with barely any records is a DC of 30 and can take up to several weeks.",
            associatedAttribute = AttributeKey.INT,
            level5Perks = listOf(
                SkillPerk(
                    id = "acad5a",
                    name = "Higher education",
                    description = "when making Academics checks, gain 1 Advantage. You gain access to restricted areas in libraries, schools, and other places of study.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "acad5b",
                    name = "Fringe studies",
                    description = "you have knowledge about things most people have never heard or thought about. Pick a topic from the Classified information chapter of this book: you heard about that topic and may use Academics rolls to research information related to it. These checks are very difficult, as this information is obscure and often illegal.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "acad10a",
                    name = "Graduation",
                    description = "when making Academics checks, you can take 10. In addition, pick a Knowledge skill you have trained on level 5 or higher as your Minor: you immediately gain 100 skill-specific XP for that skill and reduce its difficulty by 0.2.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "acad10b",
                    name = "Keeper of secrets",
                    description = "after spending so much time in libraries scouring obscure knowledge, you have surface-level insight into all kinds of hidden information and rumors. When researching, you may find out pieces of information about any of the topics in the Classified information chapter of this book.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "arcane",
            name = "Arcane",
            category = SkillCategory.KNOWLEDGE,
            baseDifficulty = 1.0,
            description = "knowledge regarding magic, both scientific and ritualistic. Roll to identify details of runes, magic items, rituals and magical creatures. Analyzing runes and magic items follows the same rules as Spellcraft: Sight: roll an Arcane check and the result determines how much information is gained. Identifying rituals and creatures depends on their obscurity, the DC can range from 5 to 30.",
            associatedAttribute = AttributeKey.INT,
            level5Perks = listOf(
                SkillPerk(
                    id = "arcane5a",
                    name = "Sight synergy",
                    description = "when using Spellcraft: Sight to identify magical effects, add Arcane skill level/2 (rounded down) to any rolls. When using Arcane to identify magical effects, add Spellcraft: Sight skill level/2 to any rolls.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "arcane5b",
                    name = "Dismantle magic",
                    description = "roll Arcane + Int against the coherence of the target rune or magic item. If you succeed, the rune or magic item loses all its magic charge without being triggered. Cannot be used in combat and needs physical, direct access to the rune or item for at least a few minutes. Unlike Spellcraft: Disrupt, this method doesn’t have a chance of overloading a rune or causing feedback.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "arcane10a",
                    name = "Resistance synergy",
                    description = "when you are targeted by a rune, ritual, or magic item you identified with Arcane, or a magic effect you identified with Spellcraft: Sight, you may choose to add Arcane skill level/2 to rolls made to defend against or resist this effect, regardless of the type of Resistance check needed.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "arcane10b",
                    name = "Disrupt synergy",
                    description = "when using Spellcraft: Disrupt to disrupt or counter a spell, add Arcane skill level/2 to the Disrupt check. Disrupt no longer has a chance of causing feedback on failure. On a successful Disrupt check, you may choose to overload a rune or not. Add Disrupt skill level /2 to Dismantle magic checks.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "bureau",
            name = "Bureaucracy",
            category = SkillCategory.KNOWLEDGE,
            baseDifficulty = 1.0,
            description = "Navigate the legal and administrative system of the Kingdom and the Empire. Roll to speed up administrative processes by figuring out the correct phrases and forms to use; or to identify potential legal obstacles and vulnerabilities, or even loopholes. Can also be used to review and write legal contracts. The DC is determined by the processes and institutions involved.",
            associatedAttribute = AttributeKey.INT,
            level5Perks = listOf(
                SkillPerk(
                    id = "bureau5a",
                    name = "Legalese",
                    description = "you can use your Bureaucracy skill level in place of Charisma when making Persuasion or Intimidation checks. Additionally, when creating a falsified document with Forgery, the maximum Reveal DC bonus is increased by half of your Bureaucracy skill level, and the DC increment per Reveal DC bonus is reduced to 2. If you choose this as your Prelude perk, multiply your starting money by 1.5.",
                    levelRequired = 5,
                    moneyModifier = 1.5
                ),
                SkillPerk(
                    id = "bureau5b",
                    name = "Politician",
                    description = " you have established connections with two political or corporate entities, one in the Kingdom and one in the Empire – you choose these when you acquire this perk. When interacting with members of these entities, you can roll Bureaucracy + Int opposed by their MR (or their own Bureaucracy + Int, whichever is higher) to ask for a favor, request classified information, or gain entry to otherwise restricted areas – within the limit of the person’s authority. If the request poses personal risk for the target, they gain one or more Advantages on the MR roll. If you choose this as your Prelude Perk, you have made a powerful ally of high status that you can ask a single political favor from. Once you have used this favor however, it is gone forever.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "bureau10a",
                    name = "Objection!",
                    description = "if you fail a defense or resistance roll against an attack, spell, condition, or other harmful effect, you can object to it. Roll Bureaucracy + Int against the same DC you failed your defense or resistance roll against: on a success, you can treat the original roll as if it was a success. In combat, this costs your Reaction for the round. You can only use this Perk against the same effect once: if an effect requires multiple rolls, you can only object to one of them. This perk cannot be used against automatic hits or effects that don’t allow a defense or resistance roll, and against effects you caused or created, including Concentration checks to maintain spells.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "bureau10b",
                    name = "Do You Know Who I Am?",
                    description = "Your political influence grew to the point where you can manipulate institutions to work in your favor. Once per session, you can arrange for an official directive to be issued, altered, or withdrawn by an institution of your choosing that you personally visit. This can include arrest warrants, entry permits, or any other legal paperwork that is within the authority of the institution. Roll Bureaucracy + Int against a DC determined by the scope and legitimacy of the directive: on a success, your executive order is carried out and is considered perfectly legal at the time – but it does not prevent the directive from being challenged or investigated later. On a failure, the institution might become suspicious of your activities and you can be barred from interacting with them in the future.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "instr",
            name = "Instruction",
            category = SkillCategory.KNOWLEDGE,
            baseDifficulty = 1.0,
            description = "Instruct and teach others. Roll Instruction + Int + the target’s Int to temporarily increase a target’s skill level, or to provide skill-specific xp to the target. When providing temporary skill levels, the maximum level transferred is determined by the lower between the skill and Instruction: the DC of this check is 10 + the transferred skill level, on a success, the target may use this skill as if they were trained in it on the level provided. Perks are not transferred this way. This effect remains in place during the instruction process and for another 1 round for every minute spent instructing. You can use 6 hours of downtime to provide skill-specific xp to a single target: the DC of this check is 15 + the target’s current skill level, on a success, the skill-specific xp provided equals the amount by which the check was passed. Can only provide xp if the target’s skill level is lower than the lower between your skill and Instruction.  Magic skills are exempt from both of these uses. You are also able to provide Instruction as a service. If you choose this as your Prelude skill, multiply your starting money by 1.5.",
            associatedAttribute = AttributeKey.INT,
            moneyModifier = 1.5,
            level5Perks = listOf(
                SkillPerk(
                    id = "instr5a",
                    name = "Teacher",
                    description = "may use Instruction to provide xp for Magic skills if the target’s POW is 4 or higher with the exception of Spellcraft: Resist: it can be trained even if the target’s POW is lower than 4. When providing xp to others for Knowledge or Magic skills, increase the xp provided per session by d10. When temporarily transferring levels of a Knowledge skill, increase the retention duration to minutes. Magic skill levels still cannot be transferred with Instruction. When providing Instruction as a service to teach Knowledge skills, increase each roll by 1, or by 2 when teaching Magic skills.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "instr5b",
                    name = "Trainer",
                    description = "when providing xp to others for General or Combat skills, increase the xp provided per session by d10. When temporarily providing a target with levels of a General or Combat skill, increase the retention duration to minutes, and if the temporary level provided is 5 or higher, a single level 5 Perk can be transferred with it. When providing Instruction as a service to teach General skills, increase each roll by 1, or by 2 when teaching Combat skills.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "instr10a",
                    name = "Polymath",
                    description = "if POW is 4 or higher, choose 2 Magic and 2 Knowledge skills you are trained in; otherwise choose 4 Knowledge skills you are trained in. Rolls with these skills gain 1 Advantage. When using Instruction to transfer skill levels or provide xp for these skills, add the level of the skill to the roll. In addition, when providing xp for any Knowledge or Magic skill, increase the xp provided by d10. When providing Instruction as a service, gain 3 additional dice.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "instr10b",
                    name = "Drill sergeant",
                    description = "when providing xp to others for General or Combat skills, further increase the xp provided by d10. Able to provide xp for General or Combat skills to multiple targets per session: the DC is based on the highest skill level of the group. They all receive skill-specific xp equal to their own Int plus the 2d10 from the perk bonuses. When providing Instruction as a service, gain 3 additional dice.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "potions",
            name = "Potions",
            category = SkillCategory.KNOWLEDGE,
            baseDifficulty = 1.0,
            description = "Crafting skill. Allows the crafting of potions, which can emulate single-target magic effects or store single-target magic effects created by Magic skills; or poisons, which can inflict a variety of harmful effects. Training in magic skills is not required to craft potions. Resistance checks against magic effects caused by potions are always BR. Resistance DC is determined when crafting the potion.",
            associatedAttribute = AttributeKey.INT,
            level5Perks = listOf(
                SkillPerk(
                    id = "potions5a",
                    name = "Lasting effects",
                    description = "Preparation and Distillation CV-s are no longer increased by duration increments of the emulated spell.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "potions5b",
                    name = "Medicant",
                    description = "your beneficial potions (such as those with healing or boosting effects) no longer require a Resistance check to be made against. Additionally, your beneficial potions can have the Medicine trait applied to them. If you choose this as your Prelude perk, multiply your starting money by 1.5.",
                    levelRequired = 5,
                    moneyModifier = 1.5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "potions10a",
                    name = "Improved potency",
                    description = "the effective potency of emulated potions increases by 1 for each 3 potency (3 increases to 4, 6 increases to 8, etc.) without affecting volume. Magic-storing potions can store 10 more Spellcasting Value worth of magic per volume.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "potions10b",
                    name = "Harmacist",
                    description = "targets of your poisons and non-beneficial potions gain 1 Disadvantage on their BR check. When crafting poisons or non-beneficial potions, the maximum Resistance DC increase is 2× your Potions level, and Preparation and Distillation CV-s are no longer increased by raising the Resistance DC.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "religion",
            name = "Religion",
            category = SkillCategory.KNOWLEDGE,
            baseDifficulty = 1.0,
            description = "knowledge regarding the Lower Realms, major and minor deities, celestial and abyssal beings, religious practices and clerical texts. The DC and duration of research checks depends on the obscurity and legality of the information. For reference: researching a prayer widely used by followers of a major deity is a DC of 5 and takes a few minutes in a library, while researching a minor deity worshipped by a Pure Shade sect hiding in Jabal Nahas is a DC of 30 and can take up to several weeks.",
            associatedAttribute = AttributeKey.INT,
            level5Perks = listOf(
                SkillPerk(
                    id = "religion5a",
                    name = "Preacher",
                    description = "you can only choose this perk as your Prelude perk, not when leveling Religion up to level 5. Choose a major deity or The Religion of Shade: you are a lesser cleric of that deity or faith, and you can influence a small community of followers through your lectures. Mark the Mundane Skill listed for that deity or faith: when you use that skill, you may choose to Take your Religion skill level in place of a dice roll. When you choose this option, you gain +1 to the check in place of each Advantage you gain from other sources. You also gain access to places of service or worship for your chosen religion, and may provide services there. You also Multiply your starting money by 2.",
                    levelRequired = 5,
                    moneyModifier = 2.0
                ),
                SkillPerk(
                    id = "religion5b",
                    name = "Religious theory",
                    description = "you can take your Religion skill level in place of a roll for any checks made to identify rituals, practices, texts or creatures.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "religion10a",
                    name = "Beacon",
                    description = "your continued studies and practices of your faith allowed you to become a prominent member of your chosen church. Your words carry weight beyond your local community and may affect the politics of your city or even state, and you may also have access to a wide network of informants through your subordinates and followers. In addition, mark the Magic Skill listed for your deity or faith: when you use that skill for Spellcrafting, you may take your Religion skill level in place of a dice roll. When providing services using either your Religion skill or the Mundane skill listed for your faith, increase each roll by 5.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "religion10b",
                    name = "Applied theology",
                    description = "you gain 1 Advantage on all rolls made with the Mundane Skills listed for ALL deities and faiths. For the skills you are not trained in, you are considered trained and can treat your skill level as 1 when making rolls.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "runes",
            name = "Runes",
            category = SkillCategory.KNOWLEDGE,
            baseDifficulty = 1.0,
            description = "Crafting skill. Allows you to create magical effects by inscribing runes on objects or places. You can only create runes for schools of scientific magic you are trained in. You can apply Spellcraft skills you are trained in when applicable. Runes can be charged with magic by batteries or with Spellcraft: Transfer. If you choose this as your Prelude skill, multiply your starting money by 1.5. This skill can be used to Provide a Service.",
            associatedAttribute = AttributeKey.INT,
            moneyModifier = 1.5,
            level5Perks = listOf(
                SkillPerk(
                    id = "runes5a",
                    name = "Streamlining",
                    description = "further increase the Coherence of your runes by your Runes skill level. The base crafting interval for runes is reduced by 1 category. When providing Runes as a Service, re-roll any dice that rolled a 1.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "runes5b",
                    name = "Educated guess",
                    description = "you are able to make runes even for schools of magic you are not trained in. You can apply Spellcraft skills where applicable even if you are not trained in them: consider your effective skill level of these as equal to your Runes level. When making runes for a school of magic or applying a Spellcraft skill you are not trained in, you may not use any perk options from that school. When making runes of a school of magic or applying a Spellcraft skill you are trained in, you may use any level 5 perk that you chose for that skill. If you choose this as your Prelude perk, you may create Runes even if your POW being less than 4 makes you unable to learn magic skills.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "runes10a",
                    name = "Scalability",
                    description = "runes you create are charged more efficiently. Each level of Essence Binding provides +5 MP per round without affecting the POW reduction, while each level of Battery Binding provides +2 MP per round which is not removed from the battery’s MP reserves. When providing Runes as a service, gain 3 additional dice.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "runes10b",
                    name = "Runesmith",
                    description = "you are able to use one level 5 perk when making runes for schools of magic or applying Spellcraft skills you are not trained in. When making runes for schools of magic you are trained in, you may use either or both level 5 perks and one level 10 perk at a time in your runes, even if you are not trained in the perk.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "science",
            name = "Science",
            category = SkillCategory.KNOWLEDGE,
            baseDifficulty = 1.0,
            description = "knowledge regarding biology, chemistry, physics, mathematics, and all things technical. The DC and duration of research checks depends on the obscurity and legality of the information. For reference: calculating the volume of an object while being able to measure its dimensions is a DC of 5, while researching the composition and properties of a rare super-magiconducting material found in an Ancient digsite is a DC of 30 and can take up to several weeks.",
            associatedAttribute = AttributeKey.INT,
            level5Perks = listOf(
                SkillPerk(
                    id = "science5a",
                    name = "Magic 101",
                    description = "you may only choose this Perk if your POW is equal to or higher than 4. Choose a Scientific Magic skill that you have 3 or fewer levels in and increase its level by 1, or choose 3 Spellcraft skills that you have 3 or fewer levels in and increase their levels by 1. If this perk is taken during character creation (either by leveling Science to 5 or by choosing it as your Prelude perk), gain 3 skill points that you can spend on Magic skills instead.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "science5b",
                    name = "Specialized",
                    description = "choose a Knowledge skill other than Science, or a Scientific Magic skill: the learning Difficulty of that skill is reduced by 0.5. This does not refund any xp already spent on the skill, but if this perk is taken during character creation (either by leveling Science to 5 or by choosing it as your Prelude perk), the number of skill points required to level up the chosen skill is reduced accordingly.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "science10a",
                    name = "Arcane graduation",
                    description = "choose a Scientific Magic skill that you have at least 5 levels in: gain a level 5 perk for it that you haven’t chosen yet (if you have not chosen any perk for that skill yet, this choice allows you to learn two more perks for that skill in the standard way). You can take your Science skill level in place of rolls when spellcrafting with this skill.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "science10b",
                    name = "Degree in Science",
                    description = "gain a Perk you are qualified for in the skill you chose for Specialized. It is possible to have both level 10 perks of a skill as a result of this.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "sysuse",
            name = "System use",
            category = SkillCategory.KNOWLEDGE,
            baseDifficulty = 2.0,
            description = "user-level knowledge of the recently developed System. Allows using programs and running queries via a terminal. If System Programming is also trained, Immersion may be used in place of a terminal. More on programs, queries and the System in the A System of Information chapter of this book. Note: since using the System adds an extra layer of complexity to the game, it is optional, and new groups are recommended to ignore it until they are more familiar with the other rules of the game.",
            associatedAttribute = AttributeKey.INT,
            level5Perks = listOf(
                SkillPerk(
                    id = "sysuse5a",
                    name = "Magitech education",
                    description = "when querying information, may add Science skill level/2 to System use checks.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "sysuse5b",
                    name = "Hacking",
                    description = "may use Encrypt and Decrypt programs while using a terminal or Immersion to gain access to other programs or secure data on the System. When using such programs, add Forgery skill level/2 to System use checks. When using Forgery to create magical forgeries via the Magic Forger perk, add System use skill level/2 to the crafting checks.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "sysuse10a",
                    name = "Cross-reference",
                    description = "when querying information related to any specific Knowledge skill, add that skill’s level/2 to System use checks (in addition to Magitech education’s bonus). When using any Knowledge skill while having access to related data in the System via a terminal or Immersion, add System use skill level/2 to the Knowledge skill check. Queries can be performed one category faster.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "sysuse10b",
                    name = "Multitasking",
                    description = "when using a terminal to run programs, increase the effective potency of the terminal by 3. When using Immersion to run programs, increase the effective potency of the Immersion by 5.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "tactics",
            name = "Tactics",
            category = SkillCategory.KNOWLEDGE,
            baseDifficulty = 1.0,
            description = "used in the calculation of Initiative checks.",
            associatedAttribute = AttributeKey.INT,
            level5Perks = listOf(
                SkillPerk(
                    id = "tactics5a",
                    name = "Coordinated attacks",
                    description = "after successfully attacking an enemy with a weapon or spell, you can use your reaction to command an ally to attack the same target. Your ally must be able to attack the target without moving. If they accept, they can use a reaction to immediately attack the same target, adding your Tactics skill level/2 (rounded down) to the attack roll.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "tactics5b",
                    name = "Ambush tactics",
                    description = "when your party Surprises your opponents, you can roll Tactics + Int against a DC = 10 + 2 × the number of opponents: on a success, increase the initiative of your party by your Tactics skill level /2 (rounded down) for the entire combat. When your party is Surprised by opponents, you can roll Tactics + Int against a DC = 10 + 2 × the number of opponents: on a success, you and your allies aren’t considered defenseless in the Surprise round but still suffer the other consequences of being surprised.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "tactics10a",
                    name = "Leadership",
                    description = "Coordinated attacks no longer need neither you nor your ally to use a Reaction or spend Actions to order and execute the coordinated attack.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "tactics10b",
                    name = "Guerrilla warfare",
                    description = "your Ambush tactics roll when your team Surprises their opponents is automatically successful and you can take 10 in place of rolls when your party is Surprised by opponents. In addition, when your team Surprises their opponents, your and your allies’ first attacks against defenseless opponents are automatically successful, guaranteed critical, and have their damage dealt increased by your Tactics skill level/2. In the rare event where both parties have Guerrilla Warfare, the surprising party always gains the Ambush Tactics bonus but doesn’t gain the Guerrilla Warfare bonus.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "energy",
            name = "Energy weapons",
            category = SkillCategory.COMBAT,
            baseDifficulty = 1.0,
            description = "using weapons that shoot kinetic bullets or magical effects via physical triggers, such as pistols or rifles. Roll checks to attack with this type of weapon. If attacked in melee, you are considered Unarmed unless you’re also wielding a melee weapon.",
            associatedAttribute = AttributeKey.AGI,
            level5Perks = listOf(
                SkillPerk(
                    id = "energy5a",
                    name = "Gunslinger",
                    description = "when using more than one energy or ballistic weapon, you gain one more bonus CA you can use with your off-hand weapon(s) (for a total of 2 bonus CA).",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "energy5b",
                    name = "Directed Shot",
                    description = "gain access to the Apply Condition action for energy weapons with 1 Disadvantage. Gain access to Non-Damaging maneuvers with Ballistic weapons (which can normally only be used in melee) with 1 Disadvantage.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "energy10a",
                    name = "Run and gun",
                    description = "attacks you make with one-handed energy or ballistic weapons are Fast actions. When attacking without moving, you can attack with both your main- and an off-hand weapon for a single CA.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "energy10b",
                    name = "Perfect Shot",
                    description = "Energy and Ballistic weapon attacks ignore DR up to Energy Weapons skill level/2. The extra actions from Directed Shot no longer have Disadvantage, and both deal rune or weapon base damage /2 rounded down on a successful hit in addition to applying the original effect.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "mw1h",
            name = "Melee weapons (one-handed)",
            category = SkillCategory.COMBAT,
            baseDifficulty = 1.0,
            description = "using one-handed melee weapons. Roll checks for attack and defense with this type of weapon.",
            associatedAttribute = AttributeKey.AGI,
            level5Perks = listOf(
                SkillPerk(
                    id = "mw1h5a",
                    name = "Riposte",
                    description = "when only using a single one-handed melee weapon (with nothing, a ranged weapon, or a shield in your other hand), after a successful Parry, you can immediately attack the opponent whose attack you parried without spending a CA.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "mw1h5b",
                    name = "Ambidexterity",
                    description = "you can choose to use your Agility in place of Strength when determining bonus damage with one-handed melee weapons. Additionally, when wielding more than one one-handed melee weapon, you don’t suffer the damage penalty on your off-hand weapon(s).",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "mw1h10a",
                    name = "Virtuoso",
                    description = "when only using a single one-handed melee weapon, you can use the Parry reaction multiple times per round. Each round, the first time you use the Parry reaction, it does not cost a CA.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "mw1h10b",
                    name = "Multiattack",
                    description = "your Ambidexterity perk’s effects also apply to two-handed and heavy melee weapons. When wielding more than one melee weapon, you can forgo the bonus Action for your off-hand weapon in exchange for being able to use multiple weapons in a single action. For each Action you spend attacking, make an attack roll for each weapon you attack with, and calculate hits as normal. You can use this feature for up to 4 weapon attacks per Action – each attack must be with a different weapon. Additional note: when using CA-s to perform attacks or maneuvers, only manually wielded weapons can be used, while MA-s can only be used with Kinetic-wielded weapons. 1 CA and 1 MA can be spent as a single action when using Multiattack.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "mw2h",
            name = "Melee weapons (two-handed)",
            category = SkillCategory.COMBAT,
            baseDifficulty = 1.0,
            description = "using two-handed melee weapons. Roll checks for attack and defense with this type of weapon.",
            associatedAttribute = AttributeKey.AGI,
            level5Perks = listOf(
                SkillPerk(
                    id = "mw2h5a",
                    name = "Heavy weapon training",
                    description = "you are able to use heavy weapons, given you have enough CW to equip them. While using a melee heavy weapon in Offensive stance, you gain 2 Advantages on attack rolls and 2 Disadvantages on defense rolls. Other stances work like normal. You can use a ranged, projectile, or magical heavy weapon as if it was a two-handed melee weapon: consider half of its weight as its base damage, and it always deals bludgeoning damage. If you are attacked in melee while wielding a ranged, projectile, or magical heavy weapon, you can roll Defense using your MW2H skill.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "mw2h5b",
                    name = "Destroyer stance",
                    description = "when using a two-handed or heavy melee weapon, you gain access to Destroyer stance. This stance lets you take your skill level in place of rolls, but in exchange you must take 0 on defense rolls. In addition, this stance gives you access to certain special maneuvers detailed in the Basics of battle chapter of this book. Additionally, while in the Destroyer stance, your weapon’s effective base damage increases by MW2H skill level / 3 (rounded down).",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "mw2h10a",
                    name = "Execute",
                    description = "when using a heavy melee weapon in Offensive stance, you can take 10 all attacks. When you attack a Prone enemy with a two-handed or heavy melee weapon, if the attack is successful, you can choose to immediately kill them.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "mw2h10b",
                    name = "Crush",
                    description = "while in Destroyer stance, when you deal a critical hit against an opponent, you can use a reaction to roll Strength + MW2H increased by the weapon’s base damage opposed by BR to immediately reduce them to 0 HP. While in Destroyer stance, you can roll defense checks with 1 Disadvantage (like Offensive stance). Your bonus weapon damage increases to MW2H skill level / 2.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "projectile",
            name = "Projectile weapons",
            category = SkillCategory.COMBAT,
            baseDifficulty = 1.0,
            description = "using weapons that fire physical projectiles, such as bows or dart guns. Roll checks to attack with this type of weapon. If attacked in melee, you are considered Unarmed unless you’re also wielding a melee weapon.",
            associatedAttribute = AttributeKey.AGI,
            level5Perks = listOf(
                SkillPerk(
                    id = "projectile5a",
                    name = "Rapid shooting",
                    description = "when using projectile weapons, gain 1 bonus CA to make attacks.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "projectile5b",
                    name = "Pierce",
                    description = "your successful attacks with projectile weapons ignore the enemy’s physical DR, up to your Projectile weapons skill level/2 rounded down.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "projectile10a",
                    name = "Manyshot",
                    description = "when you reduce an enemy’s HP to 0 or you kill an enemy using projectile weapons, the CA you spent to make this attack is refunded. This effect can be used unlimited times.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "projectile10b",
                    name = "Sharpshot",
                    description = "when making attack rolls against enemies not behind half or full cover, your projectile weapon attacks are automatically successful and guaranteed critical. When making attack rolls with projectile weapons against enemies behind cover, ignore half cover and treat full cover as half.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "shields",
            name = "Shields",
            category = SkillCategory.COMBAT,
            baseDifficulty = 1.0,
            description = "using a shield in your off-hand. When using a shield, if you are in Balanced or Defensive stance, you add both your weapon skill and your shield bonus to you defense rolls. Shield bonus depends on your Shields skill level and the Shield Value of your shield: your shield bonus is whichever is lower. Against ranged attacks, in Balanced stance your shield is considered Half Cover and in Defensive stance it is considered Full Cover, but the actual cover bonus they provide is your half/full shield bonus.",
            associatedAttribute = AttributeKey.AGI,
            level5Perks = listOf(
                SkillPerk(
                    id = "shields5a",
                    name = "Shield other",
                    description = "you can add half your shield bonus (rounded down) to any other character’s defense rolls within reach. If you use your reaction to protect a character within reach, you can add your full shield bonus to their defense roll, or provide half cover for them against a ranged attack.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "shields5b",
                    name = "Shieldfight",
                    description = "consider a shield your off-hand weapon. You can make attacks and apply conditions with it as if it was a weapon, using its shield value as base damage. As per normal two-weapon rules, gain a bonus CA to make an attack with your shield. In Offensive stance, you retain half your shield bonus rounded down as part of your defense rolls.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "shields10a",
                    name = "Provide cover",
                    description = "you don’t need to use a reaction to provide your full shield bonus to the melee defense rolls of characters within reach. When using your reaction to protect someone within reach from a ranged attack, you provide full cover. If an attack hits a target within reach, you can choose to take part or all of the damage intended for them, applying your own DR against the damage.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "shields10b",
                    name = "Shield slam",
                    description = "after successfully defending against a melee attack while using a shield, you can use your reaction to make an attack with your shield against the opponent you defended against by spending a CA. Roll an attack with your shield: on a success, in addition to dealing damage, choose one of the following effects to apply: Stun, Bleed, Paralyze, Knock Down or Shove. This shield attack is considered a critical hit.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "unarmed",
            name = "Unarmed",
            category = SkillCategory.COMBAT,
            baseDifficulty = 1.0,
            description = "using your body as a weapon or fighting with improvised weapons. „Unarmed weapons” such as brass knuckles or fist wraps count as being unarmed, as well as ranged weapons when fighting in melee. Roll for attack and defense while unarmed. The damage type of unarmed attacks is bludgeoning.",
            associatedAttribute = AttributeKey.AGI,
            level5Perks = listOf(
                SkillPerk(
                    id = "unarmed5a",
                    name = "Martial arts",
                    description = "you fight with trained precision. Gain access to martial art stances. These replace the basic Offensive, Balanced and Defensive stances and give access to certain special options detailed in the Basics of battle chapter of this book.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "unarmed5b",
                    name = "Brawler",
                    description = "you hit your enemies with whatever is at hand. You may make attack rolls with Strength in place of Agility while unarmed or when using a melee weapon. The damage type of your unarmed attacks can be bludgeoning, piercing or slashing – you can change this at the beginning of each round without spending an Action. You can treat improvised weapons as if they were Standard quality to calculate modifiers based on weapon tier. You can also use Unarmed to Throw your improvised weapons.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "unarmed10a",
                    name = "Martial master",
                    description = "when calculating stance bonuses based on skill level, increase the effective skill level by 5. You can Parry and Damage Equipment while unarmed. You can change your stance for free when you spend CA-s to attack or when you use a Reaction.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "unarmed10b",
                    name = "Improvisation master",
                    description = "you can add your full strength bonus to your Unarmed attacks’ damage. Additionally, when spending CA-s to move, you can make an unarmed attack before, during or after moving using the same CA. When using CA-s to attack while unarmed, you may attack twice. You can treat improvised weapons as if they were of Top Tier quality to calculate modifiers based on weapon tier.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "alchemy",
            name = "Alchemy",
            category = SkillCategory.MAGIC,
            baseDifficulty = 3.0,
            description = "create, destroy and manipulate matter.",
            associatedAttribute = AttributeKey.POW,
            level5Perks = listOf(
                SkillPerk(
                    id = "alchemy5a",
                    name = "Reaching Alchemy",
                    description = "may add short range to Alchemy spells.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "alchemy5b",
                    name = "Restoration expert",
                    description = "gain access to the Restore glyph.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "alchemy10a",
                    name = "Penetration",
                    description = "with this perk, it is possible to use alchemy spells on objects held or worn by others, except bound items. When used this way, roll a spell attack against the target’s defense. Objects cannot be Shaped to enter a creature’s body, but they can be damaged or even destroyed.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "alchemy10b",
                    name = "Expeditious Alchemy",
                    description = "when using the Shape glyph, crafting checks gain 1 Advantage and can be made every MA instead of every Round. Additionally, on a success gain an additional 1d10 progress.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "electric",
            name = "Electric",
            category = SkillCategory.MAGIC,
            baseDifficulty = 2.0,
            description = "manipulate electricity and magnetism.",
            associatedAttribute = AttributeKey.POW,
            level5Perks = listOf(
                SkillPerk(
                    id = "electric5a",
                    name = "High voltage",
                    description = "electricity you create has a higher voltage than usual. When you deal electric damage, the attack can jump to another target within Short range of your initial target, with half the potency of the original spell, rounded down. For attacks with an area, apply this effect to only one target of your choice: the bounce attack is always single target.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "electric5b",
                    name = "Amped up",
                    description = "electricity you create has a stronger current than usual. Your electric attacks ignore DR up to Electric skill level/2 (rounded down). Additionally, when using an Arc glyph, for every 3 points of Electric damage you deal after accounting for DR, you additionally deal 1 point of Fire damage. This Fire damage ignores any fire DR. When you apply a condition (or your attack is critical) with an Arc glyph, you apply both paralyze and burn.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "electric10a",
                    name = "Chain lightning",
                    description = "when you deal electric damage, the attack can jump to another target within Short range of your initial target. The potency of this bouncing attack is reduced by 1 after each hit. You can keep repeating this until your spell runs of out of potency, you miss, or one of your targets takes 0 damage from the attack. These bounce attacks can hit the same target multiple times but must hit another target in-between. For attacks with an area, apply this effect for only one target of your choice: the bounce attacks are always single target.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "electric10b",
                    name = "Magnetic pull",
                    description = "Arc glyphs you create also apply the effects of an Attract or Repulse glyph of equal potency. Attract and Repulse glyphs you create have double potency for the same spellcrafting value.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "heat",
            name = "Heat",
            category = SkillCategory.MAGIC,
            baseDifficulty = 2.0,
            description = "manipulate temperature, including both heat and cold.",
            associatedAttribute = AttributeKey.POW,
            level5Perks = listOf(
                SkillPerk(
                    id = "heat5a",
                    name = "Subzero",
                    description = "your Decrease glyphs are harder to resist and disrupt. When calculating coherence, add the potency of the spell twice.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "heat5b",
                    name = "Heatwave",
                    description = "when you deal fire damage with a spell, it deals an additional POW/2 fire damage.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "heat10a",
                    name = "Chilled to the bone",
                    description = "the Chilled condition you apply with spells affect even warm-blooded targets: they lose 1 Action per round while affected, just like cold-blooded characters and creatures would. Cold-blooded targets lose 2 Actions instead.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "heat10b",
                    name = "Anti-fireproof",
                    description = "when you deal fire damage with a spell, ignore DR on the target up to your Heat skill level. All your fire damage spells are guaranteed critical (and therefore always apply Burn).",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "kinetic",
            name = "Kinetic",
            category = SkillCategory.MAGIC,
            baseDifficulty = 2.0,
            description = "manipulate kinetic energy, move objects and even people.",
            associatedAttribute = AttributeKey.POW,
            level5Perks = listOf(
                SkillPerk(
                    id = "kinetic5a",
                    name = "Heavy lifting",
                    description = "your Push, Pull and Lift glyphs gain additional potency equal to your POW.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "kinetic5b",
                    name = "Precise strength",
                    description = "your Aim glyph has potency/2 (rounded down) Strength. Your Carry glyph has potency/2 (rounded down) Agility.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "kinetic10a",
                    name = "Powerlifting",
                    description = "reduce the cost per potency for your Push, Pull, and Lift glyphs by 1.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "kinetic10b",
                    name = "True telekinesis",
                    description = "gain access to the Manipulate glyph. This glyph has Strength and Agility equal to its potency. One spell you cast with the Manipulate glyph can be maintained indefinitely without triggering Concentration rolls. It still counts toward your maximum number of spells you can maintain. This is in addition to the spell you can maintain indefinitely with the Unmatched focus perk.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "light",
            name = "Light",
            category = SkillCategory.MAGIC,
            baseDifficulty = 2.0,
            description = "manipulate light, including creating visual illusions.",
            associatedAttribute = AttributeKey.POW,
            level5Perks = listOf(
                SkillPerk(
                    id = "light5a",
                    name = "Sunbeam",
                    description = "critical hits with spells including a Pierce glyph burn targets as if the damage source was a Heat>Scald glyph. This burn can even affect targets that are immune to Light damage.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "light5b",
                    name = "Mirage",
                    description = "when creating an illusion with a potency of 5 or more you can apply any level 5 perk to the skill it emulates, even ones you are not trained in. An illusion can only benefit from one perk at a time.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "light10a",
                    name = "Lasercutter",
                    description = "your Pierce glyph deals 1 point of additional fire damage for every 2 potency. This bonus damage ignores fire DR and can affect targets that are immune to Light damage.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "light10b",
                    name = "Simulacra",
                    description = "when creating an illusion with a potency of 5 or more, you can apply either or both level 5 perks to it. When creating an illusion with a potency of 10 or more, you can apply one level 10 perk. These perks can be ones you are not trained in.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "medical",
            name = "Medical",
            category = SkillCategory.MAGIC,
            baseDifficulty = 2.0,
            description = "manipulate bodies, both healing and harming them. Unlike most magic, instead of ER, resisting it requires BR.",
            associatedAttribute = AttributeKey.POW,
            level5Perks = listOf(
                SkillPerk(
                    id = "medical5a",
                    name = "Healing adept",
                    description = "Cure glyphs no longer need attack rolls to hit when used on a willing ally. Your Cure and Restore glyphs gain additional potency equal to POW/2.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "medical5b",
                    name = "Combat medic",
                    description = "in combat, gain a bonus MA that can be used to cast a spell containing a Cure or Harm glyph.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "medical10a",
                    name = "Shapeshifter",
                    description = "you gain access to the Shapechange frame. You can use glyphs in this frame to change your appearance, Body abilities or even physical species traits.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "medical10b",
                    name = "Medical expertise",
                    description = "Harm and Cure glyphs cast with a duration don’t count towards your maximum number of spells maintained, but they trigger concentration checks as normal. For every 3 points of damage dealt by your Harm glyphs, deal 1 additional point of damage. For every 3 points of HP restored by your Cure glyphs, restore 1 additional point.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "mental",
            name = "Mental",
            category = SkillCategory.MAGIC,
            baseDifficulty = 3.0,
            description = "manipulate the minds and spirits of people. Unlike most magic, instead of ER, defending against it requires MR or ER, depending on the frame.",
            associatedAttribute = AttributeKey.POW,
            level5Perks = listOf(
                SkillPerk(
                    id = "mental5a",
                    name = "Access subconscious",
                    description = "your Read glyphs have double potency for the same spellcrafting cost.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "mental5b",
                    name = "Mental cleansing",
                    description = "you can use the Mind>Write Senses or Spirit>Write glyphs to remove existing Mental or Emotional effects from the target. The potency of the Write glyph must be equal or higher than the effect to be removed. For effects with no defined potency, treat their potency as 1.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "mental10a",
                    name = "Long term memory",
                    description = "if you can maintain a Mind>Write Memory glyph without interruption or the target remembering the real memory for at least 6 hours times the Intelligence of the affected creature, the memory alteration becomes permanent. This now-permanent alteration can only be undone by a Write Memory glyph of equal or higher potency.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "mental10b",
                    name = "Astromancy",
                    description = "you gain access to the Essence frame, allowing you to use Read, Write, Transfer, and Muddle glyphs on targets’ magical abilities and skills.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "shadow",
            name = "Shadow",
            category = SkillCategory.MAGIC,
            baseDifficulty = 2.0,
            description = "manipulate shadows, including shadow illusions. Pure shades and mostly-shade grays can have special options.",
            associatedAttribute = AttributeKey.POW,
            level5Perks = listOf(
                SkillPerk(
                    id = "shadow5a",
                    name = "Chilling darkness",
                    description = "critical hits with your shadow damage spells chill targets as if the damage source was a Heat>Freeze glyph. When you use a shadow damage spell to apply Enshroud, you can also apply Frozen. If you have the Chilled to the bone Perk, you can apply its effect to this critical hit.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "shadow5b",
                    name = "Enveloping shadows",
                    description = "spells including the Shield glyph provide physical DR equal to their potency/2 in addition to the Light DR they provide.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "shadow10a",
                    name = "Crippling shadows",
                    description = "your Strike glyph deals 1 point of internal damage for every 2 potency. This bonus damage ignores DR as normal for internal damage. On a critical hit, apply Agony as well as Enshroud.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "shadow10b",
                    name = "Dark matter",
                    description = "shadow illusions can manipulate objects, attack and even hurt targets if you choose to emulate a combat skill with them. Their Strength and Agility attributes are equal to your POW, and they deal potency/2 + POW/2 shadow damage on successful hits.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "summoning",
            name = "Summoning",
            category = SkillCategory.MAGIC,
            baseDifficulty = 2.0,
            description = "banish otherworldly beings and invoke or conjure abyssal fragments. This magic school is on the border of the scientific and the ritualistic and has special rules: Invoking abyssal fragments requires Resilience checks to resist possession in addition to any Concentration check needed to maintain the spell, while conjuring abyssal fragments requires an often costly ritual to build a vessel for the conjured creature with a chance of it getting out of control. More on abyssal fragments in the About the world chapter and at the end of the Everything you need to know about Magic chapter.",
            associatedAttribute = AttributeKey.POW,
            level5Perks = listOf(
                SkillPerk(
                    id = "summoning5a",
                    name = "Exorcism",
                    description = "your Banish spells are harder to resist by otherworldly creatures. When calculating coherence, add the potency of the Banish glyph twice.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "summoning5b",
                    name = "Borrowed power",
                    description = "if you have at least one abyssal fragment that you Control, in each combat round gain an extra Action (can be used as either a CA or a MA). This action can only be one that uses a skill one of your vessels is trained in, or to perform a Move action with the vessel itself.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "summoning10a",
                    name = "From whence you came",
                    description = "when you successfully Banish an otherworldly creature, you can harvest the leftover magical energy: any magic energy you spent on this Banish spell is immediately refunded. In addition, if you use Banish on one of your own conjured abyssal fragments, you can recover half of the materials needed to create the vessel.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "summoning10b",
                    name = "Spiritbinding",
                    description = "Increases the base duration of the Invoke glyph and the Bind and Control glyph to minutes. The max duration is still only Weeks – calculate duration increase costs by shifting the duration table one step up.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "systemprogramming",
            name = "System programming",
            category = SkillCategory.MAGIC,
            baseDifficulty = 3.0,
            description = "create System programs and magical pseudo-intellects. More details about programs and MPIs can be found in the A System of Information chapter of this book. Note: since using the System adds an extra layer of complexity to the game, it is optional, and new groups are recommended to ignore it until they are more familiar with the other rules of the game.",
            associatedAttribute = AttributeKey.POW,
            level5Perks = listOf(
                SkillPerk(
                    id = "systemprogramming5a",
                    name = "Second sight",
                    description = "System>Sight glyphs you cast can be maintained indefinitely without triggering Concentration rolls. They still count toward your maximum number of spells you can maintain. This is in addition to the spell you can maintain indefinitely with the Unmatched focus perk.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "systemprogramming5b",
                    name = "Developer mode",
                    description = "when using programs while in Immersion, you can add your System programming skill level/2 (rounded down) to any skill check you roll to use the program.",
                    levelRequired = 5
                )
            ),
            level10Perks = listOf(
                SkillPerk(
                    id = "systemprogramming10a",
                    name = "Dual presence",
                    description = "You no longer need to spend MAs to cast System>Sight or to interact with existing programs or MPIs. Your Immersion now also functions as a System>Sight of equal potency.",
                    levelRequired = 10
                ),
                SkillPerk(
                    id = "systemprogramming10b",
                    name = "Cryptology",
                    description = "Your Encryption glyphs (and programs using it) can only be decrypted by Decryption glyphs (or programs) made by a character who also has the Cryptology perk. Your Decryption glyphs can decrypt data encrypted with the Cryptology perk. Additionally, while in Immerison, you can optionally increase or decrease the effective potency of your Encryption and Decryption by up to half your System programming skill level (rounded down), even for those that are part of a chain. You can change the amount by which you alter a glyph’s effective potency once per round.",
                    levelRequired = 10
                )
            )
        ),
        SkillDefinition(
            id = "scdisrupt",
            name = "Spellcraft: Disrupt",
            category = SkillCategory.MAGIC,
            baseDifficulty = 0.5,
            description = "counter spells to prevent them from being cast, or disrupt existing magical effects.",
            associatedAttribute = AttributeKey.POW,
            level5Perks = listOf(
                SkillPerk(
                    id = "scdisrupt5a",
                    name = "Efficient counterspell",
                    description = "you can cast Disrupt as a Fast action. Using your reaction to cast Disrupt to prevent a spell from being cast does not cost a MA. You can still only use it as a reaction once per round.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "scdisrupt5b",
                    name = "Careful disruption",
                    description = "Feedback caused by failed Disrupt checks no longer deal HP damage to you. It still damages your magic energy as normal.",
                    levelRequired = 5
                )
            )
        ),
        SkillDefinition(
            id = "scgesture",
            name = "Spellcraft: Gesture",
            category = SkillCategory.MAGIC,
            baseDifficulty = 0.5,
            description = "use hand gestures to make casting spells easier. Spells cast this way cost 1 additional CA (used as one Action). You need at least one free hand to use this feature.",
            associatedAttribute = AttributeKey.POW,
            level5Perks = listOf(
                SkillPerk(
                    id = "scgesture5a",
                    name = "Mobile",
                    description = "when spending a CA as part of casting a spell with Gestures, you can also use the same CA for a Move action.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "scgesture5b",
                    name = "Spell throwing",
                    description = "when you roll Spellcraft: Target for a ranged attack to hit with spells you cast with Gesture, you can add your Gesture skill level/2 (rounded down) to the attack roll.",
                    levelRequired = 5
                )
            )
        ),
        SkillDefinition(
            id = "scresist",
            name = "Spellcraft: Resist",
            category = SkillCategory.MAGIC,
            baseDifficulty = 0.5,
            description = "Resistance skill. Used in the calculation of Essence Resistance. Unlike other Magic skills, this does not need POW >= 4 to train. If POW >= 4, you may actively resist spells by spending magic energy as a Magic Reaction: each MP spent increases the ER check by 1. You must spend this magic before rolling and determining success.",
            associatedAttribute = AttributeKey.POW,
            level5Perks = listOf(
                SkillPerk(
                    id = "scresist5a",
                    name = "Shrug off",
                    description = "you can shrug off an existing magical effect on yourself that you normally rolled ER to resist and failed. Spend 1 MA to roll Resist + POW against the effect’s coherence: if successful, you remove the effect from yourself. You can spend magic energy as if actively resisting to increase this roll.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "scresist5b",
                    name = "Protect",
                    description = "when a character adjacent to you fails their ER check to resist a magical effect, you can use your reaction to roll ER against the same effect. If successful, the spell is resisted. You can actively resist this effect by spending magic energy.",
                    levelRequired = 5
                )
            )
        ),
        SkillDefinition(
            id = "scshape",
            name = "Spellcraft: Shape",
            category = SkillCategory.MAGIC,
            baseDifficulty = 0.5,
            description = "add area of effect options for spellcrafting.",
            associatedAttribute = AttributeKey.POW,
            level5Perks = listOf(
                SkillPerk(
                    id = "scshape5a",
                    name = "Combination",
                    description = "allows combining different shapes, adding or subtracting them from each other.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "scshape5b",
                    name = "Spell sculptor",
                    description = "when spellcrafting Shapes, consider your Shape skill as if it was 1.5× its actual level (rounded down).",
                    levelRequired = 5
                )
            )
        ),
        SkillDefinition(
            id = "scsight",
            name = "Spellcraft: Sight",
            category = SkillCategory.MAGIC,
            baseDifficulty = 0.5,
            description = "detect magic and spot spells being cast. Spells can be spotted with unassisted Sight checks, or using Sight glyphs as supplements. More details about detecting magic can be found in the All you need to know about Magic chapter of this book.",
            associatedAttribute = AttributeKey.INT,
            level5Perks = listOf(
                SkillPerk(
                    id = "scsight5a",
                    name = "Foresight",
                    description = "when rolling Sight to detect a spell that is being cast, gain 1 Advantage.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "scsight5b",
                    name = "Hindsight",
                    description = "when rolling Sight to detect a magical effect already in place, gain 1 Advantage.",
                    levelRequired = 5
                )
            )
        ),
        SkillDefinition(
            id = "sctarget",
            name = "Spellcraft: Target",
            category = SkillCategory.MAGIC,
            baseDifficulty = 0.5,
            description = "hit targets with ranged spells or using weapons that fire magical projectiles via magical triggers such as wands or staves. Roll attack with this skill. When attacked in melee, you are considered unarmed unless you’re also wielding a melee weapon.",
            associatedAttribute = AttributeKey.POW,
            level5Perks = listOf(
                SkillPerk(
                    id = "sctarget5a",
                    name = "Curved shot",
                    description = "when attacking a target with half cover, ignore that cover.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "sctarget5b",
                    name = "Energy release",
                    description = "you gain access to the Apply Condition maneuver when using a magical weapon.",
                    levelRequired = 5
                )
            )
        ),
        SkillDefinition(
            id = "sctransfer",
            name = "Spellcraft: Transfer",
            category = SkillCategory.MAGIC,
            baseDifficulty = 0.5,
            description = "transfer magic energy between yourself and other people, runes or batteries. Transfer amount per MA spent is limited by this skill’s level.",
            associatedAttribute = AttributeKey.POW,
            level5Perks = listOf(
                SkillPerk(
                    id = "sctransfer5a",
                    name = "Ambient restoration",
                    description = "able to maintain a constant transfer between ambient magic and yourself. While active, you can add your Transfer skill level/2 (rounded down) to your Magic Regeneration. Keeping this effect active does not trigger Concentration rolls, but counts toward your maximum number of spells you can maintain.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "sctransfer5b",
                    name = "Shared burden",
                    description = "when Transferring magic energy between a target and yourself in either direction, with their consent you can take over the maintenance of one of the magic effects they are concentrating on, or pass one of your maintained spells over to them. When you take over a magic effect this way, treat it as if you have cast it at the time you took it over when determining Concentration checks. A spell can only be shared with other people if they are also trained in all Scientific Magic skills it was created with, but they do not need to have the Perks used in its creation. Spells can also be shared with MPI-s this way, in which case, the skill requirements are ignored.",
                    levelRequired = 5
                )
            )
        ),
        SkillDefinition(
            id = "scveil",
            name = "Spellcraft: Veil",
            category = SkillCategory.MAGIC,
            baseDifficulty = 0.5,
            description = "hide magical effects from detection or improve the coherence of magical effects. The maximum potency of Veil and Wrap effects is equal to the level of this skill.",
            associatedAttribute = AttributeKey.POW,
            level5Perks = listOf(
                SkillPerk(
                    id = "scveil5a",
                    name = "Background noise",
                    description = "when using a Veil to hide your spells, if the potency of the Veil is higher than the potency of the Veiled spell, Sight checks without an active Sight glyph automatically fail to detect them.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "scveil5b",
                    name = "Disruption resistance",
                    description = "when using a Wrap to increase the coherence of a spell, each potency of the Wrap increases the spell’s coherence by 2 (instead of 1).",
                    levelRequired = 5
                )
            )
        ),
        SkillDefinition(
            id = "scvoice",
            name = "Spellcraft: Voice",
            category = SkillCategory.MAGIC,
            baseDifficulty = 0.5,
            description = "use arcane incantation to make casting spells easier. Spells cast this way cost 1 additional CA (used as one Action).",
            associatedAttribute = AttributeKey.POW,
            level5Perks = listOf(
                SkillPerk(
                    id = "scvoice5a",
                    name = "Soundwaves",
                    description = "gain access to the Kinetic>Sound frame, allowing you to Create, Alter or Silence sound with Kinetic magic.",
                    levelRequired = 5
                ),
                SkillPerk(
                    id = "scvoice5b",
                    name = "Motormouth",
                    description = "using Voice no longer costs a CA.",
                    levelRequired = 5
                )
            )
        )

    )

    fun getSkillsByCategory() = ALL_SKILLS.groupBy { it.category }

    fun getSkillById(id: String) = ALL_SKILLS.find { it.id == id }
}
