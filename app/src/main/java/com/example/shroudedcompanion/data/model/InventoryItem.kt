package com.example.shroudedcompanion.data.model

import java.util.UUID

data class InventoryItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val category: ItemCategory,
    val tier: ItemTier = ItemTier.MAKESHIFT,
    val isEquipped: Boolean = false,
    val weight: Int = 0,
    val value: Int = 0,
    val armorType: ArmorType? = null,
    val shieldSize: ShieldSize? = null,
    val weaponType: WeaponType? = null,
    val weaponSize: WeaponSize? = null,
    val weaponDamageType: WeaponDamageType? = null,
    val selectedTraitIds: List<String> = emptyList(),
    val associatedSkillId: String? = null,
    val batterySize: BatterySize? = null,
    val capacity: Int = 0,
    val binding: String = "",
    val bindingValue: Double = 0.0,
    val mpCapacity: Int = 0,
    val installedBatteryIds: List<String> = emptyList(),
    val installedRuneIds: List<String> = emptyList(),
    val attachedItemId: String? = null,
    val toolProperties: String = "",
    val toolSize: ToolSize? = null,
    val toolSkillIds: List<String> = emptyList(),
    val skillBonus: Int = 0,
    val spellId: String? = null,
    val isCraftingProject: Boolean = false,
    val cv: Int = 0,
    val dc: Int = 0,
    val craftCost: Int = 0,
    val damageReduction: DamageReduction = DamageReduction(),
    val shieldValue: Int = 0
) {
    val isEquippable: Boolean get() = category.isEquippable
}
