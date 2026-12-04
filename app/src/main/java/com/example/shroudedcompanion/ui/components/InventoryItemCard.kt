package com.example.shroudedcompanion.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.shroudedcompanion.data.model.BatterySize
import com.example.shroudedcompanion.data.model.InventoryItem
import com.example.shroudedcompanion.data.model.ItemCategory
import com.example.shroudedcompanion.data.model.MagicObject
import com.example.shroudedcompanion.data.repository.AccessoryRepository
import com.example.shroudedcompanion.data.repository.ArmorRepository
import com.example.shroudedcompanion.data.repository.ForgeryRepository
import com.example.shroudedcompanion.data.repository.ForgeryType
import com.example.shroudedcompanion.data.repository.MagicRepository
import com.example.shroudedcompanion.data.repository.PotionRepository
import com.example.shroudedcompanion.data.repository.PotionType
import com.example.shroudedcompanion.data.repository.SkillsRepository
import com.example.shroudedcompanion.data.repository.ToolRepository
import com.example.shroudedcompanion.data.repository.WeaponsRepository

import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderZip

@Composable
fun InventoryItemCard(
    item: InventoryItem,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onToggleEquip: ((Boolean) -> Unit)?,
    onDeleteItem: () -> Unit,
    modifier: Modifier = Modifier,
    attachedItemName: String? = null,
    onRequestRepairProject: (() -> Unit)? = null,
    onRequestCraftMorePotion: (() -> Unit)? = null,
    onUpdatePortionCount: ((InventoryItem, Int) -> Unit)? = null,
    onExportPdf: (() -> Unit)? = null,
    onExportAsProject: (() -> Unit)? = null,
    allInventory: List<InventoryItem> = emptyList(),
    onUpdateFullInventory: ((List<InventoryItem>) -> Unit)? = null,
    allMagicObjects: List<MagicObject> = emptyList(),
    onUpdateFullMagicObjects: ((List<MagicObject>) -> Unit)? = null,
    showEquipCheckbox: Boolean = true,
    showEquippedBadge: Boolean = true,
    allowRuneBatteryEdits: Boolean = true,
    atk: Int? = null,
    dmg: Int? = null,
    dmgLabel: String? = "DMG",
    bonusDamageStr: String? = null,
    agi: Int? = null
) {
    var showTraitsInfoSheet by remember { mutableStateOf(false) }
    var manageBatterySlotTarget by remember { mutableStateOf<Pair<BatterySize, InventoryItem?>?>(null) }
    var showInscribeRuneDialog by remember { mutableStateOf(false) }

    // Resolve associated skill name
    val associatedSkillName = remember(item.associatedSkillId) {
        if (item.associatedSkillId != null) {
            SkillsRepository.getSkillById(item.associatedSkillId)?.name ?: item.associatedSkillId
        } else null
    }

    // Resolve traits and trait display counts
    val resolvedTraitInfos = remember(item.selectedTraitIds, item.category, item.weaponType, item.armorType, item.shieldSize) {
        if (item.selectedTraitIds.isEmpty()) emptyList()
        else {
            val traitCounts = item.selectedTraitIds.groupingBy { it }.eachCount()
            traitCounts.mapNotNull { (tId, count) ->
                val wTrait = WeaponsRepository.ALL_WEAPON_TRAITS.find { it.id == tId }
                val aTrait = ArmorRepository.ALL_ARMOR_TRAITS.find { it.id == tId }
                val sTrait = ArmorRepository.ALL_SHIELD_TRAITS.find { it.id == tId }
                val tTrait = ToolRepository.ALL_TOOL_TRAITS.find { it.id == tId }
                val fTrait = ForgeryRepository.ALL_FORGERY_TRAITS.find { it.id == tId }
                val pTrait = PotionRepository.ALL_POTION_TRAITS.find { it.id == tId }

                when {
                    wTrait != null -> DisplayTraitInfo(wTrait.name, wTrait.category.displayName, wTrait.description, count)
                    aTrait != null -> DisplayTraitInfo(aTrait.name, aTrait.category.displayName, aTrait.description, count)
                    sTrait != null -> DisplayTraitInfo(sTrait.name, sTrait.category.displayName, sTrait.description, count)
                    tTrait != null -> DisplayTraitInfo(tTrait.name, tTrait.category.displayName, tTrait.description, count)
                    fTrait != null -> DisplayTraitInfo(fTrait.name, "Forgery Trait", fTrait.description, count)
                    pTrait != null -> DisplayTraitInfo(pTrait.name, "Potion Trait", pTrait.description, count)
                    else -> null
                }
            }
        }
    }

    val traitFormattedSummary = remember(resolvedTraitInfos) {
        if (resolvedTraitInfos.isEmpty()) "None"
        else resolvedTraitInfos.joinToString(", ") { info ->
            if (info.count > 1) "${info.name} × ${info.count}" else info.name
        }
    }

    // Evaluate live calculated weapon stats
    val weaponStats = remember(item) {
        if (item.category == ItemCategory.WEAPONS && item.weaponType != null && item.weaponSize != null) {
            val selectedTraits = item.selectedTraitIds.mapNotNull { tId ->
                WeaponsRepository.ALL_WEAPON_TRAITS.find { it.id == tId }
            }
            WeaponsRepository.calculateWeaponStats(
                type = item.weaponType,
                size = item.weaponSize,
                damageType = item.weaponDamageType,
                tier = item.tier,
                selectedTraits = selectedTraits
            )
        } else null
    }

    // Evaluate live calculated armor stats
    val armorStats = remember(item) {
        if (item.category == ItemCategory.ARMOR_SHIELDS && item.armorType != null) {
            val selectedTraits = item.selectedTraitIds.mapNotNull { tId ->
                ArmorRepository.ALL_ARMOR_TRAITS.find { it.id == tId }
            }
            ArmorRepository.calculateArmorStats(
                type = item.armorType,
                tier = item.tier,
                selectedTraits = selectedTraits
            )
        } else null
    }

    // Evaluate live calculated shield stats
    val shieldStats = remember(item) {
        if (item.category == ItemCategory.ARMOR_SHIELDS && item.shieldSize != null) {
            val selectedTraits = item.selectedTraitIds.mapNotNull { tId ->
                ArmorRepository.ALL_SHIELD_TRAITS.find { it.id == tId }
            }
            ArmorRepository.calculateShieldStats(
                size = item.shieldSize,
                tier = item.tier,
                selectedTraits = selectedTraits
            )
        } else null
    }

    // Evaluate live calculated accessory stats
    val accessoryStats = remember(item) {
        if (item.category == ItemCategory.ACCESSORIES) {
            AccessoryRepository.calculateAccessoryStats(item.tier)
        } else null
    }

    // Evaluate live calculated tool stats
    val toolStats = remember(item) {
        if (item.category == ItemCategory.TOOLS && item.toolSize != null) {
            val selectedTraits = item.selectedTraitIds.mapNotNull { tId ->
                ToolRepository.ALL_TOOL_TRAITS.find { it.id == tId }
            }
            ToolRepository.calculateToolStats(item.toolSize, item.tier, selectedTraits)
        } else null
    }

    // Installed batteries evaluation
    val installedBatteries = remember(allInventory, item.installedBatteryIds, item.id) {
        allInventory.filter { it.category == ItemCategory.BATTERIES && (it.attachedItemId == item.id || item.installedBatteryIds.contains(it.id)) }
    }

    val totalBatteryWeight = installedBatteries.sumOf { it.weight }
    val totalBatteryBinding = installedBatteries.sumOf { it.bindingValue }
    val totalBatteryMp = installedBatteries.sumOf { it.mpCapacity }

    val baseWeight = weaponStats?.weight ?: armorStats?.weight ?: shieldStats?.weight ?: item.weight
    val formattedWeightDisplay = if (totalBatteryWeight > 0) "$baseWeight + $totalBatteryWeight" else "$baseWeight"

    val requiredBatterySlots = remember(weaponStats, armorStats, shieldStats) {
        weaponStats?.batterySlots ?: armorStats?.batterySlots ?: shieldStats?.batterySlots ?: emptyMap()
    }

    val slotList = remember(requiredBatterySlots) {
        val list = mutableListOf<Pair<BatterySize, Int>>()
        var idx = 0
        requiredBatterySlots.forEach { (bSize, count) ->
            repeat(count) {
                list.add(bSize to idx)
                idx++
            }
        }
        list
    }

    // Installed permanent runes evaluation
    val installedRunes = remember(allMagicObjects, item.installedRuneIds, item.id, item.selectedTraitIds, item.weaponType, item.weaponSize) {
        WeaponsRepository.getInstalledRunes(item, allMagicObjects)
    }

    val currentInscribedComplexity = installedRunes.sumOf { it.complexity }
    val maxRuneCapacity = weaponStats?.runeCapacity ?: armorStats?.runeCapacity ?: shieldStats?.runeCapacity ?: accessoryStats?.runeCapacity ?: if (item.capacity > 0) item.capacity else 50

    val combinedWeaponDamageDisplay = remember(weaponStats, item, installedRunes, bonusDamageStr) {
        if (weaponStats == null && item.weaponType == null) null
        else {
            val baseDmg = weaponStats?.damage ?: 0
            val baseDmgTypeStr = weaponStats?.damageType?.displayName ?: item.weaponDamageType?.displayName ?: "Physical"

            val runeWithDamage = installedRunes.firstNotNullOfOrNull { r ->
                val gDef = MagicRepository.ALL_MAGIC_FRAMES.flatMap { f -> f.glyphs }.find { g -> g.id == r.glyphId && g.damageType != null }
                if (gDef != null) r to gDef else null
            }

            val baseDisplay = if (runeWithDamage != null) {
                val (runeObj, gDef) = runeWithDamage
                val runeDmgTypeStr = gDef.damageType?.displayName ?: "Energy"
                val runeDmg = runeObj.potency
                if (baseDmg > 0) "$baseDmg $baseDmgTypeStr + $runeDmg $runeDmgTypeStr"
                else "$runeDmg $runeDmgTypeStr"
            } else {
                "$baseDmg $baseDmgTypeStr"
            }

            if (!bonusDamageStr.isNullOrBlank()) {
                "$baseDisplay $bonusDamageStr"
            } else {
                baseDisplay
            }
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onToggleExpand() },
        colors = CardDefaults.cardColors(
            containerColor = if (item.isEquipped && showEquippedBadge) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showEquipCheckbox && item.isEquippable && onToggleEquip != null) {
                    Checkbox(
                        checked = item.isEquipped,
                        onCheckedChange = { onToggleEquip.invoke(it) }
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }

                Column(modifier = Modifier.weight(1f)) {
                    if (showEquippedBadge && item.isEquipped) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(bottom = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MaterialTheme.colorScheme.primary)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "Equipped",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f, fill = false)
                        )

                        if (item.category == ItemCategory.POTIONS && onUpdatePortionCount != null) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        if (item.portionCount > 1) {
                                            onUpdatePortionCount(item, item.portionCount - 1)
                                        }
                                    },
                                    enabled = item.portionCount > 1,
                                    modifier = Modifier.size(22.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Remove,
                                        contentDescription = "Decrease Portion",
                                        modifier = Modifier.size(12.dp)
                                    )
                                }

                                Text(
                                    text = "${item.portionCount} ptn",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )

                                IconButton(
                                    onClick = {
                                        onUpdatePortionCount(item, item.portionCount + 1)
                                    },
                                    modifier = Modifier.size(22.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Increase Portion",
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (item.category == ItemCategory.WEAPONS && item.weaponType != null) {
                        Text(
                            text = "${item.weaponType.displayName} • ${item.tier.displayName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    } else if (item.category == ItemCategory.ARMOR_SHIELDS && item.armorType != null) {
                        Text(
                            text = "${item.armorType.displayName} • ${item.tier.displayName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    } else if (item.category == ItemCategory.ARMOR_SHIELDS && item.shieldSize != null) {
                        Text(
                            text = "${item.shieldSize.displayName} • ${item.tier.displayName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    } else if (item.category == ItemCategory.BATTERIES && item.batterySize != null) {
                        Text(
                            text = "${item.batterySize.displayName} Battery • ${item.tier.displayName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    } else if (item.category == ItemCategory.ACCESSORIES) {
                        Text(
                            text = "Accessory • ${item.tier.displayName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    } else if (item.category == ItemCategory.TOOLS) {
                        val sizeStr = item.toolSize?.displayName ?: "Tool"
                        Text(
                            text = "$sizeStr Tool • ${item.tier.displayName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    } else if (item.category == ItemCategory.FORGERY) {
                        val subTypeStr = when (item.forgeryType) {
                            ForgeryType.DISGUISE -> "Disguise • ${item.disguiseTier?.displayName ?: "False identity"}"
                            ForgeryType.ART_COPY -> "Art Copy • ${item.artCopyTier?.displayName ?: "Style copy"}"
                            ForgeryType.SECURITY_ITEM -> "Security Item • ${item.securityItemTier?.displayName ?: "Minimal"}"
                            ForgeryType.FALSIFIED_DOCUMENT -> "Falsified Document"
                            null -> "Forgery"
                        }
                        Text(
                            text = subTypeStr,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    } else if (item.category == ItemCategory.POTIONS) {
                        val totalVol = item.portionCount * item.volumePerPortionOz
                        Text(
                            text = "Potion • ${item.volumePerPortionOz} oz / ptn (${totalVol} oz total)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                if (item.category == ItemCategory.FORGERY && item.revealDc > 0) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    ) {
                        Text(
                            text = "REVEAL DC",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "${item.revealDc}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                if (atk != null && dmg != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        ) {
                            Text(
                                text = "ATK",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = if (atk >= 0) "+$atk" else "$atk",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        ) {
                            Text(
                                text = dmgLabel ?: "DMG",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "$dmg",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                IconButton(
                    onClick = { onToggleExpand() },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (isExpanded) "Collapse" else "Expand",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                ) {
                    HorizontalDivider(modifier = Modifier.padding(bottom = 12.dp))

                    // WEAPONS STATS
                    if (item.category == ItemCategory.WEAPONS && weaponStats != null) {
                        Text(text = "Weapon Type: ${item.weaponType?.displayName}", style = MaterialTheme.typography.bodySmall)
                        Text(text = "Size: ${item.weaponSize?.displayName}", style = MaterialTheme.typography.bodySmall)
                        if (associatedSkillName != null) {
                            Text(text = "Associated Skill: $associatedSkillName", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Text(text = "Weight: $formattedWeightDisplay", style = MaterialTheme.typography.bodySmall)
                        Text(text = "Damage: ${combinedWeaponDamageDisplay ?: "${weaponStats.damage} Physical"}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        Text(text = "Range: ${WeaponsRepository.formatWeaponRange(item.weaponType, weaponStats.range, installedRunes)}", style = MaterialTheme.typography.bodySmall)
                        Text(text = "Rune Capacity: ${weaponStats.runeCapacity}", style = MaterialTheme.typography.bodySmall)

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "Traits: $traitFormattedSummary", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            if (resolvedTraitInfos.isNotEmpty()) {
                                IconButton(onClick = { showTraitsInfoSheet = true }, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Default.Info, contentDescription = "Traits Info", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        Text(text = "Crafting Cost: ${weaponStats.craftCost} Ł | Buying Cost: ${weaponStats.buyCost} Ł", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                    }

                    // ARMOR STATS
                    else if (item.category == ItemCategory.ARMOR_SHIELDS && item.armorType != null && armorStats != null) {
                        Text(text = "Armor Type: ${item.armorType.displayName}", style = MaterialTheme.typography.bodySmall)
                        Text(text = "Weight: $formattedWeightDisplay", style = MaterialTheme.typography.bodySmall)

                        val dr = item.damageReduction
                        if (dr.physical > 0) Text(text = "Physical DR: ${dr.physical}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        if (dr.fire > 0) Text(text = "Fire DR: ${dr.fire}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        if (dr.ice > 0) Text(text = "Ice DR: ${dr.ice}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        if (dr.electric > 0) Text(text = "Electric DR: ${dr.electric}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        if (dr.light > 0) Text(text = "Light DR: ${dr.light}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        if (dr.shadow > 0) Text(text = "Shadow DR: ${dr.shadow}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        if (dr.universal > 0) Text(text = "Universal DR: ${dr.universal}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)

                        Text(text = "Rune Capacity: ${armorStats.runeCapacity}", style = MaterialTheme.typography.bodySmall)

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "Traits: $traitFormattedSummary", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            if (resolvedTraitInfos.isNotEmpty()) {
                                IconButton(onClick = { showTraitsInfoSheet = true }, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Default.Info, contentDescription = "Traits Info", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        Text(text = "Crafting Cost: ${armorStats.craftCost} Ł | Buying Cost: ${armorStats.buyCost} Ł", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                    }

                    // SHIELD STATS
                    else if (item.category == ItemCategory.ARMOR_SHIELDS && item.shieldSize != null && shieldStats != null) {
                        val agileBonus = remember(item, shieldStats, agi) {
                            if (item.selectedTraitIds.contains("shield_agile") && agi != null) {
                                val baseItemSv = shieldStats.shieldValue
                                val maxAllowedBonus = (10 - baseItemSv).coerceAtLeast(0)
                                minOf(agi / 2, maxAllowedBonus)
                            } else 0
                        }

                        Text(text = "Shield Size: ${item.shieldSize.displayName}", style = MaterialTheme.typography.bodySmall)
                        Text(text = "Weight: $formattedWeightDisplay", style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = "Shield Value (SV): ${if (agileBonus > 0) "${shieldStats.shieldValue} + $agileBonus (AGI)" else "${shieldStats.shieldValue}"}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )

                        val dr = item.damageReduction
                        if (dr.physical > 0) Text(text = "Physical DR: ${dr.physical}", style = MaterialTheme.typography.bodySmall)
                        if (dr.fire > 0) Text(text = "Fire DR: ${dr.fire}", style = MaterialTheme.typography.bodySmall)
                        if (dr.ice > 0) Text(text = "Ice DR: ${dr.ice}", style = MaterialTheme.typography.bodySmall)
                        if (dr.electric > 0) Text(text = "Electric DR: ${dr.electric}", style = MaterialTheme.typography.bodySmall)
                        if (dr.light > 0) Text(text = "Light DR: ${dr.light}", style = MaterialTheme.typography.bodySmall)
                        if (dr.shadow > 0) Text(text = "Shadow DR: ${dr.shadow}", style = MaterialTheme.typography.bodySmall)

                        Text(text = "Rune Capacity: ${shieldStats.runeCapacity}", style = MaterialTheme.typography.bodySmall)

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "Traits: $traitFormattedSummary", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            if (resolvedTraitInfos.isNotEmpty()) {
                                IconButton(onClick = { showTraitsInfoSheet = true }, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Default.Info, contentDescription = "Traits Info", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        Text(text = "Crafting Cost: ${shieldStats.craftCost} Ł | Buying Cost: ${shieldStats.buyCost} Ł", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                    }

                    // BATTERIES STATS
                    else if (item.category == ItemCategory.BATTERIES) {
                        Text(text = "Battery Size: ${item.batterySize?.displayName}", style = MaterialTheme.typography.bodySmall)
                        Text(text = "Binding Level: ${item.bindingValue.toInt()}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        Text(text = "MP Capacity: ${item.mpCapacity} MP", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(text = "Weight: ${item.weight}", style = MaterialTheme.typography.bodySmall)

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "Traits: $traitFormattedSummary", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            if (resolvedTraitInfos.isNotEmpty()) {
                                IconButton(onClick = { showTraitsInfoSheet = true }, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Default.Info, contentDescription = "Traits Info", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        Text(text = "Crafting Cost: ${item.craftCost} Ł | Buying Cost: ${item.value} Ł", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)

                        if (attachedItemName != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Installed In: $attachedItemName",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    // OTHER CATEGORIES
                    else if (item.category == ItemCategory.ACCESSORIES) {
                        val accStats = accessoryStats ?: AccessoryRepository.calculateAccessoryStats(item.tier)
                        val effectiveRuneCap = if (item.capacity > 0) item.capacity else accStats.runeCapacity
                        Text(text = "Tier: ${item.tier.displayName}", style = MaterialTheme.typography.bodySmall)
                        Text(text = "Rune Capacity: $effectiveRuneCap", style = MaterialTheme.typography.bodySmall)

                        val cCost = if (item.craftCost > 0) item.craftCost else accStats.craftCost
                        val bCost = if (item.value > 0) item.value else accStats.buyCost
                        Text(text = "Crafting Cost: $cCost Ł | Buying Cost: $bCost Ł", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                    }

                    else if (item.category == ItemCategory.TOOLS) {
                        val effectiveSize = item.toolSize?.displayName ?: "Portable"
                        val effectiveBonus = if (item.skillBonus > 0) item.skillBonus else (toolStats?.skillBonus ?: 1)

                        val skillNames = remember(item.toolSkillIds, item.associatedSkillId) {
                            val ids = item.toolSkillIds.ifEmpty { listOfNotNull(item.associatedSkillId) }
                            ids.mapNotNull { sId -> SkillsRepository.getSkillById(sId)?.name }
                        }
                        val skillsDisplay = if (skillNames.isNotEmpty()) skillNames.joinToString(", ") else "None"

                        Text(text = "Size: $effectiveSize", style = MaterialTheme.typography.bodySmall)
                        Text(text = "Tier: ${item.tier.displayName}", style = MaterialTheme.typography.bodySmall)
                        Text(text = "Skill Bonus: +$effectiveBonus", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(text = "Applied Skill(s): $skillsDisplay", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "Traits: $traitFormattedSummary", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            if (resolvedTraitInfos.isNotEmpty()) {
                                IconButton(onClick = { showTraitsInfoSheet = true }, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Default.Info, contentDescription = "Traits Info", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        val cCost = if (item.craftCost > 0) item.craftCost else (toolStats?.craftCost ?: 0)
                        val bCost = if (item.value > 0) item.value else (toolStats?.buyCost ?: 0)
                        Text(text = "Crafting Cost: $cCost Ł | Buying Cost: $bCost Ł", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                    }

                    else if (item.category == ItemCategory.FORGERY) {
                        if (item.revealDc > 0) {
                            Text(
                                text = "Total Reveal DC: ${item.revealDc}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        val tierStr = when (item.forgeryType) {
                            ForgeryType.DISGUISE -> item.disguiseTier?.displayName
                            ForgeryType.ART_COPY -> item.artCopyTier?.displayName
                            ForgeryType.SECURITY_ITEM -> item.securityItemTier?.displayName
                            ForgeryType.FALSIFIED_DOCUMENT -> null
                            null -> null
                        }
                        if (tierStr != null) {
                            Text(text = "Tier: $tierStr", style = MaterialTheme.typography.bodySmall)
                        }

                        if (item.forgeryType == ForgeryType.ART_COPY) {
                            Text(
                                text = "Original Piece Quality: ${item.originalArtQuality?.displayName ?: "Rough"} | Original Skill Level: ${item.originalArtSkillLevel}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "Traits: $traitFormattedSummary", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            if (resolvedTraitInfos.isNotEmpty()) {
                                IconButton(onClick = { showTraitsInfoSheet = true }, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Default.Info, contentDescription = "Traits Info", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        Text(
                            text = "Crafting Cost: ${item.craftCost} Ł",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    else if (item.category == ItemCategory.POTIONS) {
                        val volOzInt = item.volumePerPortionOz.toInt()
                        val totalVolInt = item.portionCount * volOzInt

                        Text(
                            text = "Portions: ${item.portionCount} | Portion Size: $volOzInt oz ($totalVolInt oz total)",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        if (item.potionType == PotionType.ALCOHOL) {
                            Text(
                                text = "Taste: ${item.alcoholTaste} / 10 | Alcohol Content: ${item.alcoholPerOz} alc/oz",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold
                            )
                        } else if (item.resistanceDcDisplay.isNotBlank()) {
                            Text(
                                text = "Resistance DC: ${item.resistanceDcDisplay}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }

                        if (item.potionEffectDescription.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Effect: ${item.potionEffectDescription}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        val pDc = if (item.prepDc > 0) item.prepDc else (if (item.dc > 0) item.dc else 10)
                        val pCv = if (item.prepCv > 0) item.prepCv else (if (item.cv > 0) item.cv else 25)
                        val pCost = if (item.prepCraftCost > 0) item.prepCraftCost else (if (item.craftCost > 0) item.craftCost else 15)
                        val dDc = if (item.distillDc > 0) item.distillDc else 12
                        val dCv = if (item.distillCv > 0) item.distillCv else 50

                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Prep Stage: DC $pDc | CV $pCv / ptn | Cost $pCost Ł / ptn",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "Distillation Stage: DC $dDc | CV $dCv / ptn | Cost 0 Ł",
                            style = MaterialTheme.typography.bodySmall
                        )

                        if (item.potionType != PotionType.ALCOHOL) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "Traits: $traitFormattedSummary", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                if (resolvedTraitInfos.isNotEmpty()) {
                                    IconButton(onClick = { showTraitsInfoSheet = true }, modifier = Modifier.size(24.dp)) {
                                        Icon(Icons.Default.Info, contentDescription = "Traits Info", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }

                        val bCost = if (item.value > 0) item.value else (2 * item.craftCost + 5 * item.selectedTraitIds.size)
                        Text(
                            text = "Crafting Cost: ${item.craftCost} Ł | Buying Cost: $bCost Ł",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )

                        if (onRequestCraftMorePotion != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { onRequestCraftMorePotion.invoke() }
                            ) {
                                Icon(Icons.Default.LocalPharmacy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Craft More")
                            }
                        }
                    }

                    else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "Weight: ", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(text = "${item.weight}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        }

                        if (item.category == ItemCategory.OTHER_LOOT) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "Value: ", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(text = "${item.value} Ł", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }

                    // INSCRIBED RUNES SECTION (For Equippable Items)
                    if (item.isEquippable && allowRuneBatteryEdits && onUpdateFullMagicObjects != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Inscribed Runes (Complexity: $currentInscribedComplexity / $maxRuneCapacity)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { showInscribeRuneDialog = true }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = "Inscribe Rune", tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(18.dp))
                            }
                        }

                        if (installedRunes.isNotEmpty()) {
                            installedRunes.forEach { rune ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f))
                                ) {
                                    Column(modifier = Modifier.padding(8.dp)) {
                                        Text(text = rune.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                        if (rune.id.startsWith("ballistic_mock_rune_")) {
                                            Text(text = "Built-In Rune • ${rune.mpCost} MP per shot", style = MaterialTheme.typography.bodySmall)
                                        } else {
                                            Text(text = "Complexity: ${rune.complexity} | SV: ${rune.sv} | MP: ${rune.mpCost} MP", style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }
                        } else {
                            Text(text = "No runes inscribed. Tap icon to inscribe a permanent rune.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                        }
                    } else if (item.isEquippable && !allowRuneBatteryEdits && installedRunes.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Inscribed Runes (${installedRunes.size})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }

                        installedRunes.forEach { rune ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f))
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text(text = rune.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                    if (rune.id.startsWith("ballistic_mock_rune_")) {
                                        Text(text = "Built-In Rune • ${rune.mpCost} MP per shot", style = MaterialTheme.typography.bodySmall)
                                    } else {
                                        Text(text = "Complexity: ${rune.complexity} | SV: ${rune.sv} | MP: ${rune.mpCost} MP", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }

                    // BATTERY SLOTS & ATTACHMENT SECTION (For Items with Battery Slots)
                    if (slotList.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.BatteryChargingFull, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Battery Slots (${installedBatteries.size} / ${slotList.size})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (installedBatteries.isNotEmpty()) {
                            Text(
                                text = "Total Battery Binding: ${totalBatteryBinding.toInt()} | Total MP Capacity: $totalBatteryMp MP",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(top = 2.dp, bottom = 6.dp)
                            )
                        }

                        slotList.forEachIndexed { slotIndex, (bSize, _) ->
                            val installedForSlot = installedBatteries.getOrNull(slotIndex)

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .then(
                                        if (allowRuneBatteryEdits) {
                                            Modifier.clickable {
                                                manageBatterySlotTarget = bSize to installedForSlot
                                            }
                                        } else Modifier
                                    ),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (installedForSlot != null) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                    else MaterialTheme.colorScheme.surfaceContainerHigh
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        if (installedForSlot != null) {
                                            Text(text = "${bSize.displayName} Slot: ${installedForSlot.name} (${installedForSlot.tier.displayName})", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                            Text(text = "Binding: ${installedForSlot.bindingValue.toInt()} | MP: ${installedForSlot.mpCapacity} | Weight: ${installedForSlot.weight}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        } else {
                                            Text(text = "${bSize.displayName} Slot: Empty", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                            if (allowRuneBatteryEdits) {
                                                Text(text = "Tap to select and install a ${bSize.displayName} battery", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Export Actions Row if enabled
                    if (onExportPdf != null || onExportAsProject != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (onExportPdf != null) {
                                OutlinedButton(
                                    onClick = onExportPdf,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Download,
                                        contentDescription = "Export PDF",
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Export PDF")
                                }
                            }

                            if (onExportAsProject != null) {
                                OutlinedButton(
                                    onClick = onExportAsProject,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FolderZip,
                                        contentDescription = "Export as Project",
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.tertiary
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Export Project")
                                }
                            }
                        }
                    }

                    // Bottom Action Row: Wrench/Repair Button & Delete Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if ((item.category == ItemCategory.WEAPONS || item.category == ItemCategory.ARMOR_SHIELDS) && onRequestRepairProject != null) {
                            OutlinedButton(
                                onClick = {
                                    onRequestRepairProject.invoke()
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Build,
                                    contentDescription = "Repair Project",
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Repair Project")
                            }
                        } else {
                            Spacer(modifier = Modifier.width(1.dp))
                        }

                        OutlinedButton(
                            onClick = onDeleteItem
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Delete", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }

    if (showTraitsInfoSheet) {
        ItemTraitsBottomSheet(
            itemName = item.name,
            traits = resolvedTraitInfos,
            onDismissRequest = { showTraitsInfoSheet = false }
        )
    }

    if (showInscribeRuneDialog && onUpdateFullMagicObjects != null) {
        InscribeRuneDialog(
            item = item,
            maxRuneCapacity = maxRuneCapacity,
            inscribedRunes = installedRunes,
            allMagicObjects = allMagicObjects,
            onInscribeRune = { chosenRune ->
                val updatedMagicList = allMagicObjects.map { existing ->
                    if (existing.id == chosenRune.id) {
                        existing.copy(attachedItemId = item.id)
                    } else {
                        existing
                    }
                }
                onUpdateFullMagicObjects(updatedMagicList)
                showInscribeRuneDialog = false
            },
            onRemoveRune = { runeToRemove ->
                val updatedMagicList = allMagicObjects.map { existing ->
                    if (existing.id == runeToRemove.id) {
                        existing.copy(attachedItemId = null)
                    } else {
                        existing
                    }
                }
                onUpdateFullMagicObjects(updatedMagicList)
            },
            onDismissRequest = { showInscribeRuneDialog = false }
        )
    }

    manageBatterySlotTarget?.let { (slotSize, installedForSlot) ->
        InstallBatteryDialog(
            slotSize = slotSize,
            installedBattery = installedForSlot,
            inventory = allInventory,
            onInstallBattery = { chosenBattery ->
                val updatedList = allInventory.map { existing ->
                    when (existing.id) {
                        item.id -> {
                            existing.copy(installedBatteryIds = (existing.installedBatteryIds + chosenBattery.id).distinct())
                        }
                        chosenBattery.id -> {
                            existing.copy(attachedItemId = item.id)
                        }
                        else -> {
                            existing
                        }
                    }
                }
                onUpdateFullInventory?.invoke(updatedList)
                manageBatterySlotTarget = null
            },
            onUninstallBattery = {
                if (installedForSlot != null) {
                    val updatedList = allInventory.map { existing ->
                        when (existing.id) {
                            item.id -> {
                                existing.copy(installedBatteryIds = existing.installedBatteryIds.filter { it != installedForSlot.id })
                            }
                            installedForSlot.id -> {
                                existing.copy(attachedItemId = null)
                            }
                            else -> {
                                existing
                            }
                        }
                    }
                    onUpdateFullInventory?.invoke(updatedList)
                }
                manageBatterySlotTarget = null
            },
            onDismissRequest = { manageBatterySlotTarget = null }
        )
    }
}
