package com.janetseran.shroudedcompanion.data.model

enum class SpellShapeType(val displayName: String, val svPerM: Int, val shapingPerM: Int, val isAreaOfEffect: Boolean) {
    SINGLE_TARGET("Single Target",0,0, false),
    STRAIGHT_LINE("Straight Line",2,1, true),
    CURVED_LINE("Curved Line", 2,2, true),
    CONE("Cone", 3,2,true),
    SPHERE("Sphere",5,3, true);

    companion object {
        fun fromString(name: String?): SpellShapeType {
            return entries.find { it.name.equals(name, ignoreCase = true) } ?: SINGLE_TARGET
        }
    }
}

data class SpellShape(
    val type: SpellShapeType = SpellShapeType.SINGLE_TARGET,
    val meters: Int = 0
) {
    val displayString: String
        get() = if (type.isAreaOfEffect) "${type.displayName} ($meters m)" else type.displayName
}
