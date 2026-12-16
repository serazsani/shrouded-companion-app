package com.janetseran.shroudedcompanion.data.static

import com.janetseran.shroudedcompanion.data.model.BatteryTrait

object BatteryTraitsData {

    val ALL_BATTERY_TRAITS: List<BatteryTrait> = listOf(
        BatteryTrait(
            id = "battery_attractive",
            name = "Attractive",
            description = "The battery passively recharges using ambient magic energy, restoring 1 MP per quality every 10 minutes."
        ),
        BatteryTrait(
            id = "battery_data",
            name = "Data",
            description = "The battery can be used to store data provided by sensor glyphs, but cannot be used for power (Binding is 0). This data can be transferred into the battery via a linked rune, or with the Spellcraft: Transfer skill.",
            bindingBonus = -99.0
        ),
        BatteryTrait(
            id = "battery_dense",
            name = "Dense",
            description = "Capacity increases by 5 × size.",
            capacityBonus = 5
        ),
        BatteryTrait(
            id = "battery_overcharged",
            name = "Overcharged",
            description = "The battery’s binding level becomes infinite – it can spend all of its capacity in a single turn – but every time a rune powered by the battery is used, roll MP Used + d10 against the rune’s coherence: if the roll is higher, the rune becomes Overloaded.",
            bindingBonus = 99.0
        ),
        BatteryTrait(
            id = "battery_stabilized",
            name = "Stabilized",
            description = "The Coherence of any rune powered by the battery increases by the battery’s quality (1 to 5)"
        )
    )
}
