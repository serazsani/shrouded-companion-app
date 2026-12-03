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
import com.example.shroudedcompanion.data.model.AnimalRules
import com.example.shroudedcompanion.data.model.AttributeKey
import com.example.shroudedcompanion.data.model.EncounterBaselineType
import com.example.shroudedcompanion.data.model.EncounterProfile
import com.example.shroudedcompanion.data.model.InventoryItem
import com.example.shroudedcompanion.data.model.MagicObject
import com.example.shroudedcompanion.data.repository.EncounterRepository
import com.example.shroudedcompanion.data.repository.MagicRepository
import com.example.shroudedcompanion.data.repository.SkillsRepository
import com.example.shroudedcompanion.data.repository.WeaponsRepository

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

    val isAnimal = encounter.baselineType == EncounterBaselineType.ANIMAL
    val isConstruct = encounter.baselineType == EncounterBaselineType.CONSTRUCT
    val isNpc = encounter.baselineType == EncounterBaselineType.PERSON
    val animalConfig = remember(encounter.challengeRating) { AnimalRules.getConfig(encounter.challengeRating) }

    val str = remember(encounter.attributes) {
        encounter.attributes.currentValues[AttributeKey.STR] ?: encounter.attributes.rawLevels[AttributeKey.STR] ?: (if (isConstruct) 0 else 1)
    }
    val agi = remember(encounter.attributes) {
        encounter.attributes.currentValues[AttributeKey.AGI] ?: encounter.attributes.rawLevels[AttributeKey.AGI] ?: (if (isConstruct) 0 else 1)
    }
    val vit = remember(encounter.attributes) {
        encounter.attributes.currentValues[AttributeKey.VIT] ?: encounter.attributes.rawLevels[AttributeKey.VIT] ?: (if (isConstruct) 0 else 1)
    }
    val intVal = remember(encounter.attributes) {
        encounter.attributes.currentValues[AttributeKey.INT] ?: encounter.attributes.rawLevels[AttributeKey.INT] ?: (if (isConstruct) 0 else 1)
    }
    val wil = remember(encounter.attributes) {
        encounter.attributes.currentValues[AttributeKey.WIL] ?: encounter.attributes.rawLevels[AttributeKey.WIL] ?: (if (isConstruct) 0 else 1)
    }
    val cha = remember(encounter.attributes) {
        encounter.attributes.currentValues[AttributeKey.CHA] ?: encounter.attributes.rawLevels[AttributeKey.CHA] ?: (if (isConstruct) 0 else 1)
    }
    val res = remember(encounter.attributes) {
        encounter.attributes.currentValues[AttributeKey.RES] ?: encounter.attributes.rawLevels[AttributeKey.RES] ?: (if (isConstruct) 0 else 1)
    }
    val pow = remember(encounter.attributes) {
        encounter.attributes.currentValues[AttributeKey.POW] ?: encounter.attributes.rawLevels[AttributeKey.POW] ?: (if (isConstruct) 0 else 1)
    }
    val igr = remember(encounter.attributes) {
        encounter.attributes.currentValues[AttributeKey.IGR] ?: encounter.attributes.rawLevels[AttributeKey.IGR] ?: (if (isConstruct) 0 else 1)
    }

    val traitCounts = remember(encounter.selectedTraitIds) {
        encounter.selectedTraitIds.groupingBy { it }.eachCount()
    }

    val selectedTraitsList = remember(encounter.selectedTraitIds) {
        encounter.selectedTraitIds.mapNotNull { tId ->
            EncounterRepository.ALL_ENCOUNTER_TRAITS.find { it.id == tId }
        }
    }

    val resolvedTraits = remember(traitCounts) {
        traitCounts.mapNotNull { (tId, count) ->
            val trait = EncounterRepository.ALL_ENCOUNTER_TRAITS.find { it.id == tId }
            if (trait != null) {
                if (count > 1) "${trait.name} × $count" else trait.name
            } else null
        }
    }

    val traitHpBonus = remember(selectedTraitsList) {
        selectedTraitsList.sumOf { it.hpBonus + it.hpBonusPerRating * (encounter.challengeRating.ordinal +1 ) }
    }

    // Skills & Perks Lookup
    val enduranceLvl = remember(encounter.skills) { encounter.skills.getSkillState("end").level }
    val concLvl = remember(encounter.skills) { encounter.skills.getSkillState("conc").level }
    val stabLvl = remember(encounter.skills) { encounter.skills.getSkillState("stab").level }
    val resistLvl = remember(encounter.skills) { encounter.skills.getSkillState("scresist").level }
    val tacticsLvl = remember(encounter.skills) { encounter.skills.getSkillState("tactics").level }
    val hasEmpathy5b = remember(encounter.skills) { encounter.skills.getSkillState("empathy").selectedPerkIds.contains("empathy5b") }
    val hasEnd5b = remember(encounter.skills) { encounter.skills.getSkillState("end").selectedPerkIds.contains("end5b") }
    val hasEnd10b = remember(encounter.skills) { encounter.skills.getSkillState("end").selectedPerkIds.contains("end10b") }

    // Max HP Calculation
    val baseRatingHp = if (isAnimal) animalConfig.baseHp else 0
    val maxHp = remember(isConstruct, isAnimal, vit, wil, res, baseRatingHp, traitHpBonus, enduranceLvl, hasEnd5b, hasEnd10b) {
        if (isConstruct) {
            vit * 3 + traitHpBonus
        } else if (isAnimal) {
            vit + wil + res + baseRatingHp + traitHpBonus + (if (selectedTraitsList.any { it.isDoubleVit } ) vit else 0)
        } else {
            vit + wil + res + (if (hasEnd5b) enduranceLvl else 0) + (if (hasEnd10b) vit else 0)
        }
    }

    // Resistances Calculation
    val br = remember(isConstruct, vit, enduranceLvl, str) {
        vit + enduranceLvl
    }
    val mr = remember(isConstruct, wil, concLvl) {
        if (isConstruct) concLvl * 2 else wil + concLvl
    }
    val sr = remember(isConstruct, res, stabLvl) {
        if (isConstruct) stabLvl * 2 else res + stabLvl
    }
    val er = remember(isConstruct, resistLvl, pow) {
        if (isConstruct) resistLvl * 2 else pow + resistLvl
    }

    // Action Economy & Initiative
    val traitCaBonus = remember(selectedTraitsList) {
        selectedTraitsList.sumOf { it.caBonus }
    }
    val cas = (agi / 4) + 1 + traitCaBonus
    val mas = pow / 4
    val initiative = agi + intVal + tacticsLvl + (if (hasEmpathy5b) cha else 0)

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

    // Armor DR lifted directly from stored items
    val armorDrPhysical = (assignedSoft?.damageReduction?.physical ?: 0) + (assignedHard?.damageReduction?.physical ?: 0)
    val armorDrFire = (assignedSoft?.damageReduction?.fire ?: 0) + (assignedHard?.damageReduction?.fire ?: 0)
    val armorDrIce = (assignedSoft?.damageReduction?.ice ?: 0) + (assignedHard?.damageReduction?.ice ?: 0)
    val armorDrElectric = (assignedSoft?.damageReduction?.electric ?: 0) + (assignedHard?.damageReduction?.electric ?: 0)
    val armorDrLight = (assignedSoft?.damageReduction?.light ?: 0) + (assignedHard?.damageReduction?.light ?: 0)
    val armorDrShadow = (assignedSoft?.damageReduction?.shadow ?: 0) + (assignedHard?.damageReduction?.shadow ?: 0)
    val armorDrUniversal = (assignedSoft?.damageReduction?.universal ?: 0) + (assignedHard?.damageReduction?.universal ?: 0)

    // Trait DR calculations
    val traitDrPhysical = selectedTraitsList.sumOf { it.damageReduction.physical + it.physDrPerRating * (encounter.challengeRating.ordinal + 1) }
    val traitDrFire = selectedTraitsList.sumOf { it.damageReduction.fire }
    val traitDrIce = selectedTraitsList.sumOf { it.damageReduction.ice }
    val traitDrElectric = selectedTraitsList.sumOf { it.damageReduction.electric }
    val traitDrLight = selectedTraitsList.sumOf { it.damageReduction.light }
    val traitDrShadow = selectedTraitsList.sumOf { it.damageReduction.shadow }
    val traitDrUniversal = selectedTraitsList.sumOf { it.damageReduction.universal }

    val totalDrPhysical = armorDrPhysical + traitDrPhysical
    val totalDrFire = armorDrFire + (encounter.allocatedElementalDr["fire"] ?: 0) + traitDrFire
    val totalDrIce = armorDrIce + (encounter.allocatedElementalDr["ice"] ?: 0) + traitDrIce
    val totalDrElectric = armorDrElectric + (encounter.allocatedElementalDr["electric"] ?: 0) + traitDrElectric
    val totalDrLight = armorDrLight + (encounter.allocatedElementalDr["light"] ?: 0) + traitDrLight
    val totalDrShadow = armorDrShadow + (encounter.allocatedElementalDr["shadow"] ?: 0) + traitDrShadow
    val totalDrUniversal = armorDrUniversal + traitDrUniversal + if (hasEnd5b) 1 else 0 + if (hasEnd10b) 1 else 0

    // Unarmed Attack calculation
    val unarmedSkillLevel = remember(encounter.skills) {
        encounter.skills.getSkillState("unarmed").level
    }
    val isAgileStrike = selectedTraitsList.any { it.isAgileStrike }
    val ratingBaseDmg = if (isAnimal) animalConfig.baseUnarmedDmg else 0
    val unarmedAtk = unarmedSkillLevel + maxOf(str, agi)
    val unarmedDmg = (if (isAgileStrike) agi / 2 else str / 2) + ratingBaseDmg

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
