package com.janetseran.shroudedcompanion.ui.components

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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.janetseran.shroudedcompanion.data.model.AnimalRules
import com.janetseran.shroudedcompanion.data.model.AttributeKey
import com.janetseran.shroudedcompanion.data.model.EncounterBaselineType
import com.janetseran.shroudedcompanion.data.model.EncounterProfile
import com.janetseran.shroudedcompanion.data.model.InventoryItem
import com.janetseran.shroudedcompanion.data.model.MagicObject
import com.janetseran.shroudedcompanion.data.repository.EncounterRepository
import com.janetseran.shroudedcompanion.data.calculator.StatCalculator
import com.janetseran.shroudedcompanion.data.repository.MagicRepository
import com.janetseran.shroudedcompanion.data.repository.SkillsRepository
import com.janetseran.shroudedcompanion.data.repository.WeaponsRepository

@Composable
fun EncounterCard(
    encounter: EncounterProfile,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onDelete: () -> Unit,
    onExportPdf: () -> Unit,
    modifier: Modifier = Modifier,
    gmInventory: List<InventoryItem> = emptyList(),
    gmMagicObjects: List<MagicObject> = emptyList(),
    onUpdateEncounter: ((EncounterProfile) -> Unit)? = null
) {
    var showEditEquipmentDialog by remember { mutableStateOf(false) }

    val stats = remember(encounter, gmInventory, gmMagicObjects) {
        StatCalculator.calculateEncounterStats(encounter, gmInventory, gmMagicObjects)
    }

    val isAnimal = stats.isAnimal
    val isConstruct = stats.isConstruct
    val isNpc = stats.isNpc

    val str = stats.str
    val agi = stats.agi
    val vit = stats.vit
    val intVal = stats.intVal
    val wil = stats.wil
    val cha = stats.cha
    val res = stats.res
    val pow = stats.pow
    val igr = stats.igr

    val maxHp = stats.maxHp
    val initiative = stats.initiative
    val br = stats.br
    val mr = stats.mr
    val sr = stats.sr
    val er = stats.er

    val cas = stats.cas
    val mas = stats.mas

    val totalDrPhysical = stats.totalDr.physical
    val totalDrFire = stats.totalDr.fire
    val totalDrIce = stats.totalDr.ice
    val totalDrElectric = stats.totalDr.electric
    val totalDrLight = stats.totalDr.light
    val totalDrShadow = stats.totalDr.shadow
    val totalDrUniversal = stats.totalDr.universal

    val unarmedAtk = stats.unarmedAtk
    val unarmedDmg = stats.unarmedDmg

    val resolvedTraits = stats.resolvedTraits

    // Equipment Resolutions
    val assignedWeapon = remember(encounter.assignedWeaponId, gmInventory) {
        encounter.assignedWeaponId?.let { id -> gmInventory.find { it.id == id } }
    }

    val assignedSoft = remember(encounter.assignedSoftArmorId, gmInventory) {
        encounter.assignedSoftArmorId?.let { id -> gmInventory.find { it.id == id } }
    }

    val assignedHard = remember(encounter.assignedHardArmorId, gmInventory) {
        encounter.assignedHardArmorId?.let { id -> gmInventory.find { it.id == id } }
    }

    val assignedRunes = remember(encounter.assignedRuneIds, gmMagicObjects) {
        encounter.assignedRuneIds.mapNotNull { id -> gmMagicObjects.find { it.id == id } }
    }

    // Trained Skills List for display
    val trainedSkillsSummary = remember(encounter.skills) {
        val list = encounter.skills.skillsMap.values
            .filter { it.isSelected && it.level > 0 }
            .mapNotNull { state ->
                val sDef = SkillsRepository.getSkillById(state.skillId)
                if (sDef != null) "${sDef.name} (${state.level})" else null
            }
        if (list.isNotEmpty()) list.joinToString(", ") else "None"
    }

    // NPC Perks List for display
    val npcPerksSummary = remember(encounter.skills, isNpc) {
        if (!isNpc) ""
        else {
            val allPerkIds = encounter.skills.skillsMap.values.flatMap { it.selectedPerkIds }.toSet()
            val list = allPerkIds.mapNotNull { pId ->
                SkillsRepository.ALL_SKILLS.flatMap { s -> s.level5Perks + s.level10Perks }.find { it.id == pId }?.name
            }
            if (list.isNotEmpty()) list.joinToString(", ") else "None"
        }
    }

    val constructTraitsAndRunes = remember(resolvedTraits, isConstruct, assignedRunes) {
        val traitsPart = if (resolvedTraits.isNotEmpty()) resolvedTraits.joinToString(", ") else "None"
        if (isConstruct && assignedRunes.isNotEmpty()) {
            val runesList = assignedRunes.joinToString(", ") { it.name }
            if (traitsPart != "None") "$traitsPart\n\nRunes:\n$runesList" else "Runes:\n$runesList"
        } else {
            traitsPart
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onToggleExpand() },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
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
                Column(modifier = Modifier.weight(1f)) {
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
                                text = encounter.baselineType.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.secondary)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = encounter.challengeRating.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Text(
                        text = encounter.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "HP: $maxHp  |  Init: $initiative  |  CAs: $cas, MAs: $mas  |  Resistances: BR $br, MR $mr, SR $sr, ER $er",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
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

                    Text(
                        text = "Attributes: STR $str, AGI $agi, VIT $vit | INT $intVal, WIL $wil | CHA $cha, RES $res, POW $pow, IGR $igr",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    if (isNpc) {
                        Text(
                            text = "NPC Perks: $npcPerksSummary",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    } else {
                        Text(
                            text = "Traits & Features: $constructTraitsAndRunes",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Trained Skills: $trainedSkillsSummary",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )

                    if (totalDrPhysical > 0 || totalDrFire > 0 || totalDrIce > 0 || totalDrElectric > 0 || totalDrLight > 0 || totalDrShadow > 0 || totalDrUniversal > 0) {
                        Spacer(modifier = Modifier.height(4.dp))
                        val drList = mutableListOf<String>()
                        if (totalDrPhysical > 0) drList.add("Physical DR $totalDrPhysical")
                        if (totalDrFire > 0) drList.add("Fire DR $totalDrFire")
                        if (totalDrIce > 0) drList.add("Ice DR $totalDrIce")
                        if (totalDrElectric > 0) drList.add("Electric DR $totalDrElectric")
                        if (totalDrLight > 0) drList.add("Light DR $totalDrLight")
                        if (totalDrShadow > 0) drList.add("Shadow DR $totalDrShadow")
                        if (totalDrUniversal > 0) drList.add("Universal DR $totalDrUniversal")
                        Text(
                            text = "Damage Reduction: ${drList.joinToString(", ")}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Attack / Weapon Display
                    Text(
                        text = "Combat Attack:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    if (assignedWeapon != null) {
                        val wSelectedTraits = assignedWeapon.selectedTraitIds.mapNotNull { tId -> WeaponsRepository.ALL_WEAPON_TRAITS.find { it.id == tId } }
                        val wStats = if (assignedWeapon.weaponType != null && assignedWeapon.weaponSize != null) {
                            WeaponsRepository.calculateWeaponStats(
                                type = assignedWeapon.weaponType,
                                size = assignedWeapon.weaponSize,
                                damageType = assignedWeapon.weaponDamageType,
                                tier = assignedWeapon.tier,
                                selectedTraits = wSelectedTraits
                            )
                        } else null

                        val weaponRunes = WeaponsRepository.getInstalledRunes(assignedWeapon, gmMagicObjects)
                        val weaponRuneDmg = weaponRunes.sumOf { rune ->
                            val gDef = MagicRepository.ALL_MAGIC_FRAMES.flatMap { f -> f.glyphs }.find { g -> g.id == rune.glyphId && g.damageType != null }
                            if (gDef != null) rune.potency else 0
                        }

                        val wSkillId = assignedWeapon.associatedSkillId ?: wStats?.associatedSkillId ?: ""
                        val wSkillLvl = encounter.skills.getSkillState(wSkillId).level
                        val wAtk = wSkillLvl + maxOf(str, agi)
                        val baseAndBonusDmg = (wStats?.damage ?: 0) + str / 2
                        val totalWDmg = baseAndBonusDmg + weaponRuneDmg

                        val dmgText = if (weaponRuneDmg > 0) {
                            "$baseAndBonusDmg + $weaponRuneDmg Rune DMG (Total: $totalWDmg)"
                        } else {
                            "$totalWDmg"
                        }

                        Text(
                            text = "${assignedWeapon.name}: ATK +$wAtk | DMG $dmgText (${assignedWeapon.weaponType?.displayName ?: "Weapon"})",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Text(
                            text = "Unarmed: ATK +$unarmedAtk | DMG $unarmedDmg Physical",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Armor / Defense Summary
                    if (!isAnimal) {
                        Spacer(modifier = Modifier.height(6.dp))
                        val armorNames = listOfNotNull(assignedSoft?.name, assignedHard?.name)
                        Text(
                            text = "Armor & Defense: ${if (armorNames.isNotEmpty()) armorNames.joinToString(", ") else "Unarmored"}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(onClick = onExportPdf) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = "Export PDF",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export PDF")
                        }

                        if ((isConstruct || isNpc) && onUpdateEncounter != null) {
                            OutlinedButton(onClick = { showEditEquipmentDialog = true }) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit Equipment",
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Equipment")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(onClick = onDelete) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Encounter",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Delete", color = MaterialTheme.colorScheme.error)
                        }
                    }

                    if (showEditEquipmentDialog && onUpdateEncounter != null) {
                        EditEncounterEquipmentDialog(
                            encounter = encounter,
                            gmInventory = gmInventory,
                            gmMagicObjects = gmMagicObjects,
                            onSave = { updated ->
                                onUpdateEncounter.invoke(updated)
                                showEditEquipmentDialog = false
                            },
                            onDismissRequest = { showEditEquipmentDialog = false }
                        )
                    }
                }
            }
        }
    }
}
