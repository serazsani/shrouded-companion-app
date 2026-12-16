package com.janetseran.shroudedcompanion.data.model

enum class AttributeKey(
    val fullName: String,
    val shorthand: String,
    val category: AttributeCategory,
    val isSpendable: Boolean = true,
    val defaultBase: Int = 0
) {
    STR("Strength", "STR", AttributeCategory.BODY),
    AGI("Agility", "AGI", AttributeCategory.BODY),
    VIT("Vitality", "VIT", AttributeCategory.BODY),
    INT("Intelligence", "INT", AttributeCategory.MIND),
    WIL("Willpower", "WIL", AttributeCategory.MIND),
    CHA("Charisma", "CHA", AttributeCategory.SPIRIT),
    RES("Resilience", "RES", AttributeCategory.SPIRIT),
    POW("Power", "POW", AttributeCategory.ESSENCE),
    IGR("Integrity", "IGR", AttributeCategory.ESSENCE, isSpendable = false, defaultBase = 10);

    companion object {
        fun fromString(value: String?): AttributeKey? {
            return entries.firstOrNull { it.name == value }
        }
    }
}
