package com.janetseran.shroudedcompanion.data.model

import java.util.UUID

data class CharacterProfile(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val background: CharacterBackground = CharacterBackground(),
    val attributes: CharacterAttributes = CharacterAttributes(),
    val skills: CharacterSkills = CharacterSkills(),
    val inventory: List<InventoryItem> = emptyList(),
    val craftingProjects: List<CraftingProject> = emptyList(),
    val magicObjects: List<MagicObject> = emptyList(),
    val money: CharacterMoney = CharacterMoney(),
    val createdAt: Long = System.currentTimeMillis(),
    val lastOpenedAt: Long = System.currentTimeMillis()
)
