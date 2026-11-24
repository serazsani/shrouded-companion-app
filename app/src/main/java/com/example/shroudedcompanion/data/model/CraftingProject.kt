package com.example.shroudedcompanion.data.model

import java.util.UUID

data class CraftingProject(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val itemName: String,
    val projectType: CraftingProjectType,
    val skillId: String = "craft",
    val dc: Int,
    val cv: Int,
    val craftCost: Int,
    val description: String,
    val progress: Int = 0,
    val associatedItem: InventoryItem? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    val isRepair: Boolean get() = projectType != CraftingProjectType.CREATION
    val isCompleted: Boolean get() = progress >= cv
}
