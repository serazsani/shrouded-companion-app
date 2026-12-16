package com.janetseran.shroudedcompanion.data.model

import com.janetseran.shroudedcompanion.data.repository.ArtCopyTier
import com.janetseran.shroudedcompanion.data.repository.DisguiseTier
import com.janetseran.shroudedcompanion.data.repository.ForgeryType
import com.janetseran.shroudedcompanion.data.repository.OriginalArtQuality
import com.janetseran.shroudedcompanion.data.repository.PoisonEffectType
import com.janetseran.shroudedcompanion.data.repository.PotionType
import com.janetseran.shroudedcompanion.data.repository.SecurityItemTier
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
    val shieldValue: Int = 0,
    val forgeryType: ForgeryType? = null,
    val disguiseTier: DisguiseTier? = null,
    val artCopyTier: ArtCopyTier? = null,
    val securityItemTier: SecurityItemTier? = null,
    val originalArtQuality: OriginalArtQuality? = null,
    val originalArtSkillLevel: Int = 1,
    val revealDc: Int = 0,
    val revealDcBonus: Int = 0,
    val portionCount: Int = 1,
    val volumePerPortionOz: Double = 0.0,
    val prepDc: Int = 0,
    val prepCv: Int = 0,
    val prepCraftCost: Int = 0,
    val distillDc: Int = 0,
    val distillCv: Int = 0,
    val potionType: PotionType? = null,
    val resistanceDcBonus: Int = 1,
    val resistanceDcDisplay: String = "",
    val potionPotency: Int = 1,
    val potionSvLimit: Int = 25,
    val poisonEffect: PoisonEffectType? = null,
    val poisonValue: Int = 2,
    val poisonTargetName: String = "",
    val alcoholTaste: Int = 1,
    val alcoholPerOz: Double = 0.1,
    val potionEffectDescription: String = "",
    val perkLastingEffects: Boolean = false,
    val perkMedicant: Boolean = false,
    val perkPotent: Boolean = false,
    val perkHarmacist: Boolean = false
) {
    val isEquippable: Boolean get() = category.isEquippable
}
