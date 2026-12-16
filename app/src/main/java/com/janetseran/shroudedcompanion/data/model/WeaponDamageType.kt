package com.janetseran.shroudedcompanion.data.model

enum class WeaponDamageType(val displayName: String) {
    BLUDGEONING("Bludgeoning"),
    PIERCING("Piercing"),
    SLASHING("Slashing"),

    //elemental damage types
    FIRE("Fire"),
    ICE("Ice"),
    ELECTRIC("Electric"),
    LIGHT("Light"),
    SHADOW("Shadow"),
    INTERNAL("Internal"),
    PSYCHIC("Psychic");

    companion object {
        fun fromString(name: String?): WeaponDamageType? {
            return entries.find { it.name.equals(name, ignoreCase = true) }
        }
    }
}
