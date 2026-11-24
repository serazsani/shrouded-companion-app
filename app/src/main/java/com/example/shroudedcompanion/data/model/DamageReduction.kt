package com.example.shroudedcompanion.data.model

data class DamageReduction(
    val physical: Int = 0,
    val fire: Int = 0,
    val ice: Int = 0,
    val electric: Int = 0,
    val light: Int = 0,
    val shadow: Int = 0,
    val universal: Int = 0
) {
    val totalElemental: Int get() = fire + ice + electric + light + shadow
    val totalAll: Int get() = physical + totalElemental + universal
}
