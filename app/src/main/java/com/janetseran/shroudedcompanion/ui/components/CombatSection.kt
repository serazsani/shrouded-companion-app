package com.janetseran.shroudedcompanion.ui.components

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
import com.janetseran.shroudedcompanion.data.calculator.StatCalculator
import com.janetseran.shroudedcompanion.data.model.CalculatedShieldStats
import com.janetseran.shroudedcompanion.data.model.CalculatedWeaponStats
import com.janetseran.shroudedcompanion.data.model.CharacterProfile
import com.janetseran.shroudedcompanion.data.model.CharacterSkills
import com.janetseran.shroudedcompanion.data.model.DamageReduction
import com.janetseran.shroudedcompanion.data.model.InventoryItem
import com.janetseran.shroudedcompanion.data.model.ItemCategory
import com.janetseran.shroudedcompanion.data.model.ItemTier
import com.janetseran.shroudedcompanion.data.model.MagicObject
import com.janetseran.shroudedcompanion.data.model.MagicType
import com.janetseran.shroudedcompanion.data.model.SpellRange
import com.janetseran.shroudedcompanion.data.model.WeaponDamageType
import com.janetseran.shroudedcompanion.data.model.WeaponSize
import com.janetseran.shroudedcompanion.data.model.WeaponType
import com.janetseran.shroudedcompanion.data.repository.ArmorRepository
import com.janetseran.shroudedcompanion.data.repository.MagicRepository
import com.janetseran.shroudedcompanion.data.repository.WeaponsRepository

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

    val stats = remember(character) { StatCalculator.calculateCharacterStats(character) }

    val str = stats.str
    val agi = stats.agi
    val pow = stats.pow

    val maxHp = stats.maxHp
    val initiative = stats.initiative

    val br = stats.br
    val mr = stats.mr
    val sr = stats.sr
    val er = stats.er

    val carryCapacity = stats.carryCapacity
    val totalEquippedWeight = stats.totalEquippedWeight
    val encumbranceLevel = stats.encumbranceLevel
    val combatActions = stats.combatActions
    val magicActions = stats.magicActions
    val totalDr = stats.totalDr
    val trainedPerkIds = stats.trainedPerkIds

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

                val hasEnd5b = trainedPerkIds.contains("end5b")
                val hasEnd10b = trainedPerkIds.contains("end10b")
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
            val weaponAtk = StatCalculator.calculateWeaponAtk(mockUnarmedItem, null, character.skills, str, agi, pow, trainedPerkIds)
            val weaponDmgResult = StatCalculator.calculateWeaponDmg(mockUnarmedItem, null, emptyList(), str, agi, trainedPerkIds)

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

                val weaponAtk = StatCalculator.calculateWeaponAtk(weapon, weaponStats, character.skills, str, agi, pow, trainedPerkIds)
                val weaponDmgResult = StatCalculator.calculateWeaponDmg(weapon, weaponStats, installedRunes, str, agi, trainedPerkIds)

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

                val shieldAtk = StatCalculator.calculateShieldAtk(shield, character.skills, str, agi, trainedPerkIds)
                val shieldSv = StatCalculator.calculateShieldSv(shield, shieldStats, character.skills, agi)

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
                val spellAtk = StatCalculator.calculateSpellAtk(spell, character.skills, pow, trainedPerkIds)
                val spellDmgResult = StatCalculator.calculateSpellDmgOrHeal(spell, pow, trainedPerkIds)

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
