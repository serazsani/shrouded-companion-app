package com.example.shroudedcompanion.data.static

import com.example.shroudedcompanion.data.repository.ForgeryTrait

object ForgeryTraitsData {

    val ALL_FORGERY_TRAITS: List<ForgeryTrait> = listOf(
        ForgeryTrait(
            id = "forgery_cool",
            name = "Cool Factor",
            description = "Reduced stress levels give 1 Advantage to Stealth and Thievery checks when wearing or using the item.",
            applicableToDisguise = true,
            applicableToSecurity = true,
            dcModifier = 3,
            cvModifier = 25,
            craftCostModifier = 0.10
        ),
        ForgeryTrait(
            id = "forgery_double",
            name = "Double concealment",
            description = "When a Perception check is passed against a Reveal DC, or when a security item is found, roll Persuasion + Charisma against MR to pass the item off as a regular item or outfit.",
            applicableToDisguise = true,
            applicableToSecurity = true,
            dcModifier = 5,
            cvModifier = 25,
            craftCostModifier = 0.10
        ),
        ForgeryTrait(
            id = "forgery_hidden",
            name = "Hidden weapon",
            description = "Only applicable to Disguises. A one handed weapon of any type can be concealed inside the disguise. It has the same Reveal DC as the disguise itself and can be produced as part of the Action for an attack using it.",
            applicableToDisguise = true,
            applicableToSecurity = false,
            dcModifier = 3,
            cvModifier = 50,
            craftCostModifier = 0.10
        ),
        ForgeryTrait(
            id = "forgery_inside_out",
            name = "Inside-out",
            description = "Only applicable to Disguises. Reduces the put-on time to a minute. ",
            applicableToDisguise = true,
            applicableToSecurity = false,
            dcModifier = 5,
            cvModifier = 50,
            craftCostModifier = 0.20
        ),
        ForgeryTrait(
            id = "forgery_psychic",
            name = "Psychic paper",
            description = "Subtle mental influence gives 1 Advantage to Persuasion and Intimidation checks when wearing or using the item.",
            applicableToDisguise = true,
            applicableToSecurity = true,
            dcModifier = 3,
            cvModifier = 25,
            craftCostModifier = 0.10
        ),
        ForgeryTrait(
            id = "forgery_trick",
            name = "Trick of the light",
            description = "When a Perception check is passed against a Reveal DC, force the inspector to reroll the check once.",
            applicableToDisguise = true,
            applicableToSecurity = true,
            dcModifier = 3,
            cvModifier = 25,
            craftCostModifier = 0.10
        )
    )
}
