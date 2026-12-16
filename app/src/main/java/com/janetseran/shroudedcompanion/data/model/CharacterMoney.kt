package com.janetseran.shroudedcompanion.data.model

data class CharacterMoney(
    val cash: Int = 0,
    val banked: Int = 0,
    val valuables: Int = 0
) {
    companion object {
        const val CURRENCY_SYMBOL = "Ł"
    }
}
