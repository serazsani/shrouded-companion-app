package com.janetseran.shroudedcompanion.data.static

import com.janetseran.shroudedcompanion.data.repository.PotionTrait

object PotionTraitsData {

    val ALL_POTION_TRAITS: List<PotionTrait> = listOf(
        PotionTrait(
            id = "potion_flavored",
            name = "Flavored",
            description = "The potion’s taste and smell is masked, increasing the notice and analysis DC by 2.",
            prepDcModifier = 1,
            prepCvPercentModifier = 0.10,
            craftCostFlat = 5
        ),
        PotionTrait(
            id = "concentrated_extract",
            name = "Concentrated Extract",
            description = "Final Volume reduced by 1 ounce per 4 Volume (including volume increases from other traits)",
            distDcModifier = 2,
            distCvPercentModifier = 0.25,
            reducesVolumeQuarter = true
        ),
        PotionTrait(
            id = "potion_delayed",
            name = "Delayed",
            description = "The effect activates after a chosen amount of time, up to 1 hour.",
            applicableToEmulation = true,
            applicableToMagicStoring = true,
            applicableToPoison = true,
            craftCostFlat = 5,
            volumeIncrementOz = 1
        ),
        PotionTrait(
            id = "potion_medicine",
            name = "Medicine",
            description = "Requires the Medicant perk, and can only be applied to beneficial potions (such as those with healing or boosting effects). The potion is condensed into a pill with an effective volume of 1 ounce (can be used with a Fast Action) regardless of the original volume of the potion. This trait increases the selling price by 10 (instead of the default 5).",
            applicableToEmulation = true,
            applicableToMagicStoring = false,
            applicableToPoison = false,
            requiresMedicantPerk = true,
            isMedicine = true
        ),
        PotionTrait(
            id = "potion_painful",
            name = "Painful",
            description = "Only applicable to Poisons. When the effect activates, causes Potency/2 (rounded down) internal damage.",
            applicableToEmulation = false,
            applicableToMagicStoring = false,
            applicableToPoison = true,
            craftCostByPotency = 5,
            volumeIncrementOz = 1
        ),
        PotionTrait(
            id = "potion_preserved",
            name = "Preserved",
            description = "Increases shelf life to 1 month.",
            prepDcModifier = 1,
            distDcModifier = 2,
            craftCostPercentModifier = 0.1
        ),
        PotionTrait(
            id = "potion_prolonged",
            name = "Prolonged",
            description = "Only applicable to Poisons. Increases the roll interval to minutes.",
            applicableToEmulation = false,
            applicableToMagicStoring = false,
            applicableToPoison = true,
            craftCostByPoison = 1,
            prepDcModifier = 2,
            distDcModifier = 2,
            prepCvPercentModifier = 0.1,
            distCvPercentModifier = 0.1
        ),
        PotionTrait(
            id = "potion_tasteless",
            name = "Tasteless",
            description = "The potion has no taste or smell. Notice checks automatically fail and analysis checks DC increases by 10.",
            prepDcModifier = 3,
            distDcModifier = 3,
            prepCvPercentModifier = 0.25,
            distCvPercentModifier = 0.50
        )
    )
}
