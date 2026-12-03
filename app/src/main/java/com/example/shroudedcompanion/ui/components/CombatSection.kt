package com.example.shroudedcompanion.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.shroudedcompanion.data.model.AttributeKey
import com.example.shroudedcompanion.data.model.CalculatedShieldStats
import com.example.shroudedcompanion.data.model.CalculatedWeaponStats
import com.example.shroudedcompanion.data.model.CharacterProfile
import com.example.shroudedcompanion.data.model.CharacterSkills
import com.example.shroudedcompanion.data.model.DamageReduction
import com.example.shroudedcompanion.data.model.InventoryItem
import com.example.shroudedcompanion.data.model.ItemCategory
import com.example.shroudedcompanion.data.model.ItemTier
import com.example.shroudedcompanion.data.model.MagicObject
import com.example.shroudedcompanion.data.model.MagicType
import com.example.shroudedcompanion.data.model.SpellRange
import com.example.shroudedcompanion.data.model.WeaponDamageType
import com.example.shroudedcompanion.data.model.WeaponSize
import com.example.shroudedcompanion.data.model.WeaponType
import com.example.shroudedcompanion.data.repository.ArmorRepository
import com.example.shroudedcompanion.data.repository.MagicRepository
import com.example.shroudedcompanion.data.repository.WeaponsRepository

private data class WeaponDmgResult(
    val totalDmg: Int,
    val bonusDmgStr: String?
)

private data class SpellDmgResult(
    val value: Int,
    val label: String
)

@Composable
fun CombatSection(
    character: CharacterProfile,
    onUpdateInventory: (List<InventoryItem>) -> Unit,
    onUpdateMagicObjects: (List<MagicObject>) -> Unit,
    modifier: Modifier = Modifier
) {
    var expandedItemIds by remember { mutableStateOf<Set<String>>(emptySet()) }

    fun toggleExpand(id: String) {
        expandedItemIds = if (expandedItemIds.contains(id)) {
            expandedItemIds - id
        } else {
            expandedItemIds + id
        }
    }

    val muscleScale = character.background.muscleComposition

    // Trained perks set across all skills
    val trainedPerkIds = remember(character.skills) {
        character.skills.skillsMap.values.flatMap { it.selectedPerkIds }.toSet()
    }

    // Attributes
    val str = character.attributes.getCurrentValue(AttributeKey.STR, muscleScale)
    val vit = character.attributes.getCurrentValue(AttributeKey.VIT, muscleScale)
    val wil = character.attributes.getCurrentValue(AttributeKey.WIL, muscleScale)
    val res = character.attributes.getCurrentValue(AttributeKey.RES, muscleScale)
    val agi = character.attributes.getCurrentValue(AttributeKey.AGI, muscleScale)
    val intVal = character.attributes.getCurrentValue(AttributeKey.INT, muscleScale)
    val cha = character.attributes.getCurrentValue(AttributeKey.CHA, muscleScale)
    val pow = character.attributes.getCurrentValue(AttributeKey.POW, muscleScale)

    // Skill levels
    val endSkillLevel = character.skills.getSkillState("end").level
    val tacticsSkillLevel = character.skills.getSkillState("tactics").level
    val concSkillLevel = character.skills.getSkillState("conc").level
    val stabSkillLevel = character.skills.getSkillState("stab").level
    val scresistSkillLevel = character.skills.getSkillState("scresist").level

    // Perk checks
    val hasEnd5b = trainedPerkIds.contains("end5b")
    val hasEnd10b = trainedPerkIds.contains("end10b")
    val hasEmpathy5b = trainedPerkIds.contains("empathy5b")

    // Calculations
    // Max HP = VIT + WIL + RES + (if "end5b" perk trained, "end" skill level) + (if "end10b" perk trained, VIT once more)
    val maxHp = vit + wil + res + (if (hasEnd5b) endSkillLevel else 0) + (if (hasEnd10b) vit else 0)

    // Initiative = AGI + INT + "tactics" skill + (if "empathy5b" perk trained, CHA)
    val initiative = agi + intVal + tacticsSkillLevel + (if (hasEmpathy5b) cha else 0)

    // Resistances: BR = VIT + "end", MR = WIL + "conc", SR = RES + "stab", ER = POW + "scresist"
    val br = vit + endSkillLevel
    val mr = wil + concSkillLevel
    val sr = res + stabSkillLevel
    val er = pow + scresistSkillLevel

    // Carry & Encumbrance calculations
    val hasEnd5a = trainedPerkIds.contains("end5a")
    val hasEnd10a = trainedPerkIds.contains("end10a")
    val armorCarryBonus = remember(character.inventory) {
        character.inventory
            .filter { it.isEquipped && it.category == ItemCategory.ARMOR_SHIELDS && it.armorType != null }
            .sumOf { item ->
                val traits = item.selectedTraitIds.mapNotNull { tId -> ArmorRepository.ALL_ARMOR_TRAITS.find { it.id == tId } }
                traits.sumOf { it.carryModifier }
            }
    }
    val carryCapacity = str + (if (hasEnd5a) endSkillLevel / 2 else 0) + (if (hasEnd10a) str else 0) + armorCarryBonus

    val totalEquippedWeight = remember(character.inventory) {
        character.inventory
            .filter { it.isEquipped && it.attachedItemId == null }
            .sumOf { item ->
                val baseW = when (item.category) {
                    ItemCategory.WEAPONS if item.weaponType != null && item.weaponSize != null -> {
                        val traits = item.selectedTraitIds.mapNotNull { tId -> WeaponsRepository.ALL_WEAPON_TRAITS.find { it.id == tId } }
                        WeaponsRepository.calculateWeaponStats(item.weaponType, item.weaponSize, item.weaponDamageType, item.tier, traits).weight
                    }
                    ItemCategory.ARMOR_SHIELDS if item.armorType != null -> {
                        val traits = item.selectedTraitIds.mapNotNull { tId -> ArmorRepository.ALL_ARMOR_TRAITS.find { it.id == tId } }
                        ArmorRepository.calculateArmorStats(item.armorType, item.tier, traits).weight
                    }
                    ItemCategory.ARMOR_SHIELDS if item.shieldSize != null -> {
                        val traits = item.selectedTraitIds.mapNotNull { tId -> ArmorRepository.ALL_SHIELD_TRAITS.find { it.id == tId } }
                        ArmorRepository.calculateShieldStats(item.shieldSize, item.tier, traits).weight
                    }
                    else -> item.weight
                }
                val installedBatteriesW = character.inventory
                    .filter { it.category == ItemCategory.BATTERIES && (it.attachedItemId == item.id || item.installedBatteryIds.contains(it.id)) }
                    .sumOf { it.weight }
                baseW + installedBatteriesW
            }
    }

    val encumbranceLevel = when {
        totalEquippedWeight <= carryCapacity -> "None"
        totalEquippedWeight <= carryCapacity + 2 -> "Light"
        totalEquippedWeight <= carryCapacity * 2 -> "Heavy"
        else -> "Over"
    }

    val agiReduction = when (encumbranceLevel) {
        "None" -> 0
        "Light" -> 1
        "Heavy" -> 4
        else -> 0
    }

    // Action counts: CA affected by encumbrance, MA = POW/4 (rounded down)
    val combatActions = if (encumbranceLevel == "Over") {
        0
    } else {
        val effectiveAgi = (agi - agiReduction).coerceAtLeast(0)
        (effectiveAgi / 4) + 1
    }
    val magicActions = pow / 4

    // Equipped armors & shield for DR calculation
    val equippedArmorsAndShields = remember(character.inventory) {
        character.inventory.filter { it.isEquipped && it.category == ItemCategory.ARMOR_SHIELDS }
    }

    val totalDr = remember(equippedArmorsAndShields, hasEnd5b, hasEnd10b) {
        var phys = 0
        var fire = 0
        var ice = 0
        var elec = 0
        var light = 0
        var shadow = 0
        var univ = 0

        for (item in equippedArmorsAndShields) {
            val dr = item.damageReduction
            var itemPhys = dr.physical
            var itemUniv = dr.universal

            // If damageReduction was not explicitly pre-computed on armor item, calculate via ArmorRepository
            if (itemPhys == 0 && itemUniv == 0 && item.armorType != null) {
                val selectedTraits = item.selectedTraitIds.mapNotNull { tId ->
                    ArmorRepository.ALL_ARMOR_TRAITS.find { it.id == tId }
                }
                val calc = ArmorRepository.calculateArmorStats(item.armorType, item.tier, selectedTraits)
                itemPhys = calc.physicalDr
                itemUniv = calc.universalDr
            }

            phys += itemPhys
            fire += dr.fire
            ice += dr.ice
            elec += dr.electric
            light += dr.light
            shadow += dr.shadow
            univ += itemUniv
        }

        // Perk Universal DR: +1 if end5b, +1 if end10b
        if (hasEnd5b) univ += 1
        if (hasEnd10b) univ += 1

        DamageReduction(
            physical = phys,
            fire = fire,
            ice = ice,
            electric = elec,
            light = light,
            shadow = shadow,
            universal = univ
        )
    }

    // Grouped lists for equipped gear
    val equippedWeapons = remember(character.inventory) {
        character.inventory.filter { it.isEquipped && it.category == ItemCategory.WEAPONS }
    }

    val equippedShields = remember(character.inventory) {
        character.inventory.filter { it.isEquipped && it.category == ItemCategory.ARMOR_SHIELDS && it.shieldSize != null }
    }

    val equippedSpells = remember(character.magicObjects) {
        character.magicObjects.filter { it.isEquipped && it.type == MagicType.SPELL }
    }

    val mockUnarmedItem = remember {
        InventoryItem(
            id = "mock_unarmed_weapon",
            name = "Unarmed",
            category = ItemCategory.WEAPONS,
            tier = ItemTier.MAKESHIFT,
            isEquipped = true,
            weight = 0,
            weaponType = WeaponType.UNARMED,
            weaponSize = WeaponSize.ONE_HANDED,
            weaponDamageType = WeaponDamageType.BLUDGEONING,
            associatedSkillId = "unarmed"
        )
    }

    fun handleInventoryEquipToggle(item: InventoryItem, shouldEquip: Boolean) {
        val updatedList = character.inventory.map { existing ->
            if (existing.id == item.id) {
                existing.copy(isEquipped = shouldEquip)
            } else if (shouldEquip && item.category == ItemCategory.ARMOR_SHIELDS && existing.category == ItemCategory.ARMOR_SHIELDS) {
                if (item.armorType != null && existing.armorType == item.armorType) {
                    existing.copy(isEquipped = false)
                } else if (item.shieldSize != null && existing.shieldSize != null) {
                    existing.copy(isEquipped = false)
                } else {
                    existing
                }
            } else {
                existing
            }
        }
        onUpdateInventory(updatedList)
    }

    fun handleSpellEquipToggle(mObj: MagicObject, shouldEquip: Boolean) {
        val updatedList = character.magicObjects.map { existing ->
            if (existing.id == mObj.id) existing.copy(isEquipped = shouldEquip) else existing
        }
        onUpdateMagicObjects(updatedList)
    }

    fun handleUpdateSpell(updatedObj: MagicObject) {
        val updatedList = character.magicObjects.map { existing ->
            if (existing.id == updatedObj.id) updatedObj else existing
        }
        onUpdateMagicObjects(updatedList)
    }

    fun handleDeleteInventoryItem(itemId: String) {
        val updatedList = character.inventory.filter { it.id != itemId }
        onUpdateInventory(updatedList)
    }

    fun handleDeleteMagicObject(objId: String) {
        val updatedList = character.magicObjects.filter { it.id != objId }
        onUpdateMagicObjects(updatedList)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        // Vital Statistics Card (HP, Actions, Initiative)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Text(
                    text = "Vital & Combat Overview",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Max HP
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Max HP",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$maxHp",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }

                    // Initiative
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Speed,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Initiative",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$initiative",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Actions Row (Combat Actions & Magic Actions)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Combat Actions (CA)
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Bolt,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Combat Actions",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$combatActions CA",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }

                    // Magic Actions (MA)
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Magic Actions",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$magicActions MA",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Carry & Encumbrance Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Carry (Equipped Weight / Capacity)
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Backpack,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Carry",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$totalEquippedWeight / $carryCapacity",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Encumbrance
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(
                            containerColor = when (encumbranceLevel) {
                                "None" -> MaterialTheme.colorScheme.surfaceContainer
                                "Light" -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)
                                "Heavy" -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                                else -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f)
                            }
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Scale,
                                    contentDescription = null,
                                    tint = when (encumbranceLevel) {
                                        "None" -> MaterialTheme.colorScheme.primary
                                        "Light" -> MaterialTheme.colorScheme.tertiary
                                        "Heavy" -> MaterialTheme.colorScheme.secondary
                                        else -> MaterialTheme.colorScheme.error
                                    },
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Encumbrance",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = when (encumbranceLevel) {
                                        "None" -> MaterialTheme.colorScheme.primary
                                        "Light" -> MaterialTheme.colorScheme.tertiary
                                        "Heavy" -> MaterialTheme.colorScheme.secondary
                                        else -> MaterialTheme.colorScheme.error
                                    }
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = encumbranceLevel,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = when (encumbranceLevel) {
                                    "None" -> MaterialTheme.colorScheme.onSurface
                                    "Light" -> MaterialTheme.colorScheme.onTertiaryContainer
                                    "Heavy" -> MaterialTheme.colorScheme.onSecondaryContainer
                                    else -> MaterialTheme.colorScheme.onErrorContainer
                                }
                            )
                        }
                    }
                }
            }
        }

        // Resistances Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Text(
                    text = "Resistances",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ResistanceBadge(title = "Body (BR)", value = br, modifier = Modifier.weight(1f))
                    ResistanceBadge(title = "Mind (MR)", value = mr, modifier = Modifier.weight(1f))
                    ResistanceBadge(title = "Spirit (SR)", value = sr, modifier = Modifier.weight(1f))
                    ResistanceBadge(title = "Essence (ER)", value = er, modifier = Modifier.weight(1f))
                }
            }
        }

        // Damage Reduction (DR) Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Damage Reduction (DR)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DrBadge(title = "Physical", value = totalDr.physical, modifier = Modifier.weight(1f))
                    DrBadge(title = "Fire", value = totalDr.fire, modifier = Modifier.weight(1f))
                    DrBadge(title = "Ice", value = totalDr.ice, modifier = Modifier.weight(1f))
                    DrBadge(title = "Electric", value = totalDr.electric, modifier = Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DrBadge(title = "Light", value = totalDr.light, modifier = Modifier.weight(1f))
                    DrBadge(title = "Shadow", value = totalDr.shadow, modifier = Modifier.weight(1f))
                    DrBadge(title = "Universal", value = totalDr.universal, isHighlight = true, modifier = Modifier.weight(2f))
                }

                if (hasEnd5b || hasEnd10b) {
                    Spacer(modifier = Modifier.height(8.dp))
                    val perkNotes = mutableListOf<String>()
                    if (hasEnd5b) perkNotes.add("+1 Universal DR from Sturdy")
                    if (hasEnd10b) perkNotes.add("+1 Universal DR from Last Stand")
                    Text(
                        text = "Perk Bonuses: ${perkNotes.joinToString(", ")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Section: Equipped Weapons
        EquippedGroupHeader(title = "Equipped Weapons (${equippedWeapons.size})")
        if (equippedWeapons.isEmpty()) {
            val weaponAtk = calculateWeaponAtk(mockUnarmedItem, null, character.skills, str, agi, pow, trainedPerkIds)
            val weaponDmgResult = calculateWeaponDmg(mockUnarmedItem, null, emptyList(), str, agi, trainedPerkIds)

            InventoryItemCard(
                item = mockUnarmedItem,
                isExpanded = expandedItemIds.contains(mockUnarmedItem.id),
                onToggleExpand = { toggleExpand(mockUnarmedItem.id) },
                onToggleEquip = {},
                onDeleteItem = {},
                showEquipCheckbox = false,
                showEquippedBadge = false,
                allowRuneBatteryEdits = false,
                atk = weaponAtk,
                dmg = weaponDmgResult.totalDmg,
                dmgLabel = "DMG",
                bonusDamageStr = weaponDmgResult.bonusDmgStr,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        } else {
            equippedWeapons.forEach { weapon ->
                val installedRunes = WeaponsRepository.getInstalledRunes(weapon, character.magicObjects)
                val weaponStats = if (weapon.weaponType != null && weapon.weaponSize != null) {
                    WeaponsRepository.calculateWeaponStats(
                        type = weapon.weaponType,
                        size = weapon.weaponSize,
                        damageType = weapon.weaponDamageType,
                        tier = weapon.tier,
                        selectedTraits = weapon.selectedTraitIds.mapNotNull { tId -> WeaponsRepository.ALL_WEAPON_TRAITS.find { it.id == tId } }
                    )
                } else null

                val weaponAtk = calculateWeaponAtk(weapon, weaponStats, character.skills, str, agi, pow, trainedPerkIds)
                val weaponDmgResult = calculateWeaponDmg(weapon, weaponStats, installedRunes, str, agi, trainedPerkIds)

                InventoryItemCard(
                    item = weapon,
                    isExpanded = expandedItemIds.contains(weapon.id),
                    onToggleExpand = { toggleExpand(weapon.id) },
                    onToggleEquip = { handleInventoryEquipToggle(weapon, it) },
                    onDeleteItem = { handleDeleteInventoryItem(weapon.id) },
                    allInventory = character.inventory,
                    onUpdateFullInventory = onUpdateInventory,
                    allMagicObjects = character.magicObjects,
                    onUpdateFullMagicObjects = onUpdateMagicObjects,
                    showEquipCheckbox = false,
                    showEquippedBadge = false,
                    allowRuneBatteryEdits = false,
                    atk = weaponAtk,
                    dmg = weaponDmgResult.totalDmg,
                    dmgLabel = "DMG",
                    bonusDamageStr = weaponDmgResult.bonusDmgStr,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Section: Equipped Shield
        EquippedGroupHeader(title = "Equipped Shield (${equippedShields.size})")
        if (equippedShields.isEmpty()) {
            EmptyGroupPlaceholder(text = "No shield equipped")
        } else {
            equippedShields.forEach { shield ->
                val shieldStats = if (shield.shieldSize != null) {
                    ArmorRepository.calculateShieldStats(
                        size = shield.shieldSize,
                        tier = shield.tier,
                        selectedTraits = shield.selectedTraitIds.mapNotNull { tId -> ArmorRepository.ALL_SHIELD_TRAITS.find { it.id == tId } }
                    )
                } else null

                val shieldAtk = calculateShieldAtk(shield, character.skills, str, agi, trainedPerkIds)
                val shieldSv = calculateShieldSv(shield, shieldStats, character.skills, agi)

                InventoryItemCard(
                    item = shield,
                    isExpanded = expandedItemIds.contains(shield.id),
                    onToggleExpand = { toggleExpand(shield.id) },
                    onToggleEquip = { handleInventoryEquipToggle(shield, it) },
                    onDeleteItem = { handleDeleteInventoryItem(shield.id) },
                    allInventory = character.inventory,
                    onUpdateFullInventory = onUpdateInventory,
                    allMagicObjects = character.magicObjects,
                    onUpdateFullMagicObjects = onUpdateMagicObjects,
                    showEquipCheckbox = false,
                    showEquippedBadge = false,
                    allowRuneBatteryEdits = false,
                    atk = shieldAtk,
                    dmg = shieldSv,
                    dmgLabel = "SV",
                    agi = agi,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Section: Equipped Spells
        EquippedGroupHeader(title = "Equipped Spells (${equippedSpells.size})")
        if (equippedSpells.isEmpty()) {
            EmptyGroupPlaceholder(text = "No spells equipped")
        } else {
            equippedSpells.forEach { spell ->
                val spellAtk = calculateSpellAtk(spell, character.skills, pow, trainedPerkIds)
                val spellDmgResult = calculateSpellDmgOrHeal(spell, pow, trainedPerkIds)

                MagicObjectCard(
                    magicObject = spell,
                    isExpanded = expandedItemIds.contains(spell.id),
                    onToggleExpand = { toggleExpand(spell.id) },
                    onDelete = { handleDeleteMagicObject(spell.id) },
                    characterSkills = character.skills,
                    characterAttributes = character.attributes,
                    characterBackground = character.background,
                    onUpdateMagicObject = ::handleUpdateSpell,
                    onToggleEquip = { handleSpellEquipToggle(spell, it) },
                    allInventory = character.inventory,
                    showEquipCheckbox = false,
                    showBadges = false,
                    atk = spellAtk,
                    dmg = spellDmgResult.value,
                    dmgLabel = spellDmgResult.label,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
        }
    }
}

private fun calculateWeaponAtk(
    item: InventoryItem,
    weaponStats: CalculatedWeaponStats?,
    characterSkills: CharacterSkills,
    str: Int,
    agi: Int,
    pow: Int,
    trainedPerks: Set<String>
): Int {
    val isMagicWeapon = item.weaponType == WeaponType.MAGIC
    return if (isMagicWeapon) {
        val associatedSkillId = item.associatedSkillId ?: weaponStats?.associatedSkillId ?: "sctarget"
        val skillLvl = characterSkills.getSkillState(associatedSkillId).level
        skillLvl + pow
    } else {
        val associatedSkillId = item.associatedSkillId ?: weaponStats?.associatedSkillId ?: ""
        val skillLvl = characterSkills.getSkillState(associatedSkillId).level
        val attrBonus = if (trainedPerks.contains("unarmed5b") && str > agi) str else agi
        skillLvl + attrBonus
    }
}

private fun calculateWeaponDmg(
    item: InventoryItem,
    weaponStats: CalculatedWeaponStats?,
    installedRunes: List<MagicObject>,
    str: Int,
    agi: Int,
    trainedPerks: Set<String>
): WeaponDmgResult {
    val baseDmg = weaponStats?.damage ?: 0

    val runeDmg = installedRunes.sumOf { rune ->
        val gDef = MagicRepository.ALL_MAGIC_FRAMES.flatMap { f -> f.glyphs }.find { g -> g.id == rune.glyphId && g.damageType != null }
        if (gDef != null) rune.potency else 0
    }

    var bonusDmg = 0
    var attrName = "STR"

    val weaponType = item.weaponType
    val size = item.weaponSize ?: WeaponSize.ONE_HANDED

    if (weaponType == WeaponType.MELEE || weaponType == WeaponType.UNARMED) {
        val useAgi = when {
            size == WeaponSize.ONE_HANDED && trainedPerks.contains("mw1h5b") && agi > str -> true
            trainedPerks.contains("mw1h10b") && agi > str -> true
            else -> false
        }
        val attrValue = if (useAgi) agi else str
        attrName = if (useAgi) "AGI" else "STR"

        bonusDmg = when (size) {
            WeaponSize.ONE_HANDED -> attrValue / 2
            WeaponSize.TWO_HANDED -> attrValue
            WeaponSize.HEAVY -> (attrValue * 1.5).toInt()
        }
    } else if (weaponType == WeaponType.BOW) {
        val hasHeavyDraw = item.selectedTraitIds.contains("trait_heavy_draw")
        if (hasHeavyDraw) {
            attrName = "STR"
            bonusDmg = when (size) {
                WeaponSize.TWO_HANDED -> str / 2
                WeaponSize.HEAVY -> str
                else -> 0
            }
        }
    }

    val totalDmg = baseDmg + runeDmg + bonusDmg
    val bonusDmgStr = if (bonusDmg > 0) "+ $bonusDmg ($attrName)" else null

    return WeaponDmgResult(totalDmg, bonusDmgStr)
}

private fun calculateShieldAtk(
    item: InventoryItem,
    characterSkills: CharacterSkills,
    str: Int,
    agi: Int,
    trainedPerks: Set<String>
): Int {
    val associatedSkillId = item.associatedSkillId ?: "shields"
    val skillLvl = characterSkills.getSkillState(associatedSkillId).level
    val attrBonus = if (trainedPerks.contains("unarmed5b") && str > agi) str else agi
    return skillLvl + attrBonus
}

private fun calculateShieldSv(
    item: InventoryItem,
    shieldStats: CalculatedShieldStats?,
    characterSkills: CharacterSkills,
    agi: Int
): Int {
    val shieldsSkillLvl = characterSkills.getSkillState("shields").level
    val baseItemSv = shieldStats?.shieldValue ?: item.shieldValue

    val hasAgile = item.selectedTraitIds.contains("shield_agile")
    val agileBonus = if (hasAgile) {
        val maxAllowedBonus = (10 - baseItemSv).coerceAtLeast(0)
        minOf(agi / 2, maxAllowedBonus)
    } else {
        0
    }

    val effectiveItemSv = baseItemSv + agileBonus
    return minOf(shieldsSkillLvl, effectiveItemSv)
}

private fun calculateSpellAtk(
    magicObject: MagicObject,
    characterSkills: CharacterSkills,
    pow: Int,
    trainedPerks: Set<String>
): Int {
    val sctargetLvl = characterSkills.getSkillState("sctarget").level
    val spellSkillLvl = characterSkills.getSkillState(magicObject.associatedSkillId).level

    val attackSkill = if (magicObject.range == SpellRange.MELEE && spellSkillLvl > sctargetLvl) {
        spellSkillLvl
    } else {
        sctargetLvl
    }

    var baseAtk = attackSkill + pow

    if (magicObject.useGestures && trainedPerks.contains("scgesture5b") && magicObject.range != SpellRange.MELEE) {
        val gestureLvl = characterSkills.getSkillState("scgesture").level
        baseAtk += (gestureLvl / 2)
    }

    return baseAtk
}

private fun calculateSpellDmgOrHeal(
    magicObject: MagicObject,
    pow: Int,
    trainedPerks: Set<String>
): SpellDmgResult {
    if (magicObject.glyphId == "glyph_medical_provide_cure") {
        val baseHeal = magicObject.potency
        val medicalBonus = if (trainedPerks.contains("medical5a")) pow / 2 else 0
        return SpellDmgResult(baseHeal + medicalBonus, "HEAL")
    }

    val frameDef = MagicRepository.ALL_MAGIC_FRAMES.find { it.id == magicObject.frameId }
    val glyphDef = frameDef?.glyphs?.find { it.id == magicObject.glyphId }

    if (glyphDef?.damageType != null) {
        val baseDmg = magicObject.potency
        val powBonus = pow / 2
        val heatBonus = if (trainedPerks.contains("heat5b") && glyphDef.damageType == WeaponDamageType.FIRE) pow / 2 else 0
        return SpellDmgResult(baseDmg + powBonus + heatBonus, "DMG")
    }

    return SpellDmgResult(0, "DMG")
}

@Composable
private fun ResistanceBadge(
    title: String,
    value: Int,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "$value",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun DrBadge(
    title: String,
    value: Int,
    isHighlight: Boolean = false,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = if (isHighlight) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            }
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = if (isHighlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "$value",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isHighlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun EquippedGroupHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.secondary,
        modifier = Modifier.padding(bottom = 6.dp, start = 4.dp)
    )
}

@Composable
private fun EmptyGroupPlaceholder(text: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
}
