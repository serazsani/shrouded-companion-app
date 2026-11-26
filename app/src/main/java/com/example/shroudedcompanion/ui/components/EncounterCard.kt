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
import androidx.compose.runtime.remember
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
import com.example.shroudedcompanion.data.model.MagicType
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
    gmMagicObjects: List<MagicObject> = emptyList()
) {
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

    val traitCounts = remember(encounter.selectedTraitIds) {
        encounter.selectedTraitIds.groupingBy { it }.eachCount()
    }

    val resolvedTraits = remember(traitCounts) {
        traitCounts.mapNotNull { (tId, count) ->
            val trait = EncounterRepository.ALL_ENCOUNTER_TRAITS.find { it.id == tId }
            if (trait != null) {
                if (count > 1) "${trait.name} × $count" else trait.name
            } else null
        }
    }

    val traitHpBonus = remember(traitCounts) {
        traitCounts.entries.sumOf { (tId, count) ->
            (EncounterRepository.ALL_ENCOUNTER_TRAITS.find { it.id == tId }?.hpBonus ?: 0) * count
        }
    }

    // Skills & Perks Lookup
    val enduranceLvl = remember(encounter.skills) { encounter.skills.getSkillState("end").level }
    val concLvl = remember(encounter.skills) { encounter.skills.getSkillState("conc").level }
    val stabLvl = remember(encounter.skills) { encounter.skills.getSkillState("stab").level }
    val resistLvl = remember(encounter.skills) { encounter.skills.getSkillState("scresist").level }
    val percLvl = remember(encounter.skills) { encounter.skills.getSkillState("perc").level }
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
            vit + wil + res + baseRatingHp + traitHpBonus + (if (hasEnd5b) enduranceLvl else 0) + (if (hasEnd10b) vit else 0)
        } else {
            vit + wil + res + (if (hasEnd5b) enduranceLvl else 0) + (if (hasEnd10b) vit else 0)
        }
    }

    // Resistances Calculation
    val br = remember(isConstruct, vit, enduranceLvl, str) {
        vit + enduranceLvl
    }
    val mr = remember(isConstruct, percLvl, wil, concLvl) {
        if (isConstruct) concLvl * 2 else wil + concLvl
    }
    val sr = remember(isConstruct, res, stabLvl) {
        if (isConstruct) stabLvl * 2 else res + stabLvl
    }
    val er = remember(isConstruct, resistLvl, pow) {
        if (isConstruct) resistLvl * 2 else pow + resistLvl
    }

    // Action Economy & Initiative
    val traitCaBonus = remember(traitCounts) {
        traitCounts.entries.sumOf { (tId, count) ->
            (EncounterRepository.ALL_ENCOUNTER_TRAITS.find { it.id == tId }?.extraNotes?.let { if (it.contains("+1 CA")) 1 else 0 } ?: 0) * count
        }
    }
    val cas = (agi / 4) + 1 + traitCaBonus
    val mas = pow / 4
    val initiative = agi + intVal + tacticsLvl + (if (hasEmpathy5b) cha else 0)

    // Damage Reduction calculation from traits + assigned armor
    val traitDrPhysical = traitCounts.entries.sumOf { (tId, count) ->
        (EncounterRepository.ALL_ENCOUNTER_TRAITS.find { it.id == tId }?.damageReduction?.physical ?: 0) * count
    }
    val traitDrFire = traitCounts.entries.sumOf { (tId, count) ->
        (EncounterRepository.ALL_ENCOUNTER_TRAITS.find { it.id == tId }?.damageReduction?.fire ?: 0) * count
    }
    val traitDrIce = traitCounts.entries.sumOf { (tId, count) ->
        (EncounterRepository.ALL_ENCOUNTER_TRAITS.find { it.id == tId }?.damageReduction?.ice ?: 0) * count
    }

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

    // Unarmed Attack calculation
    val unarmedSkillLevel = remember(encounter.skills) {
        encounter.skills.getSkillState("unarmed").level
    }
    val isAgileStrike = encounter.selectedTraitIds.contains("anim_agile_strike")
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = encounter.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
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
                        Spacer(modifier = Modifier.width(4.dp))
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
                        text = "Attributes: STR $str, AGI $agi, VIT $vit | INT $intVal, WIL $wil | CHA $cha, RES $res, POW $pow",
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
                            text = "Traits & Features: ${if (resolvedTraits.isNotEmpty()) resolvedTraits.joinToString(", ") else "None"}",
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

                    if (traitDrPhysical > 0 || traitDrFire > 0 || traitDrIce > 0) {
                        Spacer(modifier = Modifier.height(4.dp))
                        val drList = mutableListOf<String>()
                        if (traitDrPhysical > 0) drList.add("Physical DR $traitDrPhysical")
                        if (traitDrFire > 0) drList.add("Fire DR $traitDrFire")
                        if (traitDrIce > 0) drList.add("Ice DR $traitDrIce")
                        Text(
                            text = "Trait Damage Reduction: ${drList.joinToString(", ")}",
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

                        val weaponRunes = gmMagicObjects.filter { rune ->
                            rune.type == MagicType.RUNE && (rune.attachedItemId == assignedWeapon.id || assignedWeapon.installedRuneIds.contains(rune.id))
                        }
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

                    if (encounter.baselineType == EncounterBaselineType.CONSTRUCT && assignedRunes.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Inscribed Runes: ${assignedRunes.joinToString(", ") { it.name }}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.tertiary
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
                }
            }
        }
    }
}
