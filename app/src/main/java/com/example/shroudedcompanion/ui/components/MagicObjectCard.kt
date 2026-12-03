package com.example.shroudedcompanion.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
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
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.shroudedcompanion.data.model.AttributeKey
import com.example.shroudedcompanion.data.model.CharacterAttributes
import com.example.shroudedcompanion.data.model.CharacterBackground
import com.example.shroudedcompanion.data.model.CharacterSkills
import com.example.shroudedcompanion.data.model.InventoryItem
import com.example.shroudedcompanion.data.model.MagicObject
import com.example.shroudedcompanion.data.model.MagicType
import com.example.shroudedcompanion.data.model.RuneType
import com.example.shroudedcompanion.data.model.SpellDuration
import com.example.shroudedcompanion.data.model.SpellRange
import com.example.shroudedcompanion.data.model.SpellShape
import com.example.shroudedcompanion.data.repository.MagicRepository
import com.example.shroudedcompanion.data.repository.SkillsRepository

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MagicObjectCard(
    magicObject: MagicObject,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    characterSkills: CharacterSkills = CharacterSkills(),
    characterAttributes: CharacterAttributes = CharacterAttributes(),
    characterBackground: CharacterBackground = CharacterBackground(),
    onUpdateMagicObject: ((MagicObject) -> Unit)? = null,
    onToggleEquip: ((Boolean) -> Unit)? = null,
    onRequestRepairOverloaded: (() -> Unit)? = null,
    onExportPdf: (() -> Unit)? = null,
    onExportAsProject: (() -> Unit)? = null,
    allInventory: List<InventoryItem> = emptyList(),
    showEquipCheckbox: Boolean = true,
    showBadges: Boolean = true,
    atk: Int? = null,
    dmg: Int? = null,
    dmgLabel: String? = "DMG"
) {
    var showGlyphInfoSheet by remember { mutableStateOf(false) }

    val skillName = remember(magicObject.associatedSkillId) {
        SkillsRepository.getSkillById(magicObject.associatedSkillId)?.name ?: magicObject.associatedSkillId
    }

    val frameDef = remember(magicObject.frameId) {
        MagicRepository.ALL_MAGIC_FRAMES.find { it.id == magicObject.frameId }
    }

    val glyphDef = remember(frameDef, magicObject.glyphId) {
        frameDef?.glyphs?.find { it.id == magicObject.glyphId }
    }

    val attachedItemName = remember(magicObject.attachedItemId, allInventory) {
        if (magicObject.attachedItemId != null) {
            allInventory.find { it.id == magicObject.attachedItemId }?.name
        } else null
    }

    val powLevel = remember(characterAttributes, characterBackground) {
        characterAttributes.getCurrentValue(AttributeKey.POW, characterBackground.muscleComposition)
    }

    val associatedSkillLevel = remember(characterSkills, magicObject.associatedSkillId) {
        characterSkills.getSkillState(magicObject.associatedSkillId).level
    }

    val gestureSkillLevel = remember(characterSkills) {
        characterSkills.getSkillState("scgesture").level
    }

    val voiceSkillLevel = remember(characterSkills) {
        characterSkills.getSkillState("scvoice").level
    }

    val veilSkillLevel = remember(characterSkills) {
        characterSkills.getSkillState("scveil").level
    }

    val effectivePow = if (powLevel > 0) powLevel else (if (magicObject.crafterInt > 0) magicObject.crafterInt else 5)
    val effectiveSkillLevel = if (associatedSkillLevel > 0) associatedSkillLevel else (if (magicObject.crafterRunesSkill > 0) magicObject.crafterRunesSkill else 5)

    val mpCosts = remember(magicObject.sv, effectiveSkillLevel, effectivePow, magicObject.useGestures, gestureSkillLevel, magicObject.useVoice, voiceSkillLevel) {
        MagicRepository.calculateSpellMpCosts(
            sv = magicObject.sv,
            associatedSkillLevel = effectiveSkillLevel,
            powLevel = effectivePow,
            useGestures = magicObject.useGestures,
            gestureSkillLevel = gestureSkillLevel,
            useVoice = magicObject.useVoice,
            voiceSkillLevel = voiceSkillLevel
        )
    }

    val badgeLabel = when {
        magicObject.type == MagicType.SPELL -> "Spell"
        magicObject.runeType == RuneType.SINGLE_USE -> "Single-Use Rune"
        else -> "Permanent Rune"
    }

    fun updateFluidProperties(
        newPotency: Int = magicObject.potency,
        newWrap: Int = magicObject.wrap,
        newRange: SpellRange = magicObject.range,
        newDuration: SpellDuration = magicObject.duration,
        newShape: SpellShape = magicObject.shape,
        newUseGestures: Boolean = magicObject.useGestures,
        newUseVoice: Boolean = magicObject.useVoice
    ) {
        if (glyphDef == null || onUpdateMagicObject == null) return

        val validatedDuration = if (newDuration.ordinal < glyphDef.defaultDuration.ordinal) {
            glyphDef.defaultDuration
        } else {
            newDuration
        }

        val newStats = MagicRepository.calculateMagicObjectStats(
            glyph = glyphDef,
            potency = newPotency,
            range = newRange,
            duration = validatedDuration,
            shape = newShape,
            type = magicObject.type,
            runeType = magicObject.runeType,
            wrap = newWrap
        )

        val newCoh = if (magicObject.type == MagicType.SPELL) {
            MagicRepository.calculateCoherenceForSpell(effectivePow, effectiveSkillLevel, newPotency, newWrap)
        } else {
            MagicRepository.calculateCoherenceForRune(magicObject.crafterInt, magicObject.crafterRunesSkill, newPotency, newWrap)
        }

        val newShortDesc = MagicRepository.generateShortDescription(
            glyph = glyphDef,
            potency = newPotency,
            range = newRange,
            duration = validatedDuration,
            shape = newShape
        )

        val updated = magicObject.copy(
            potency = newPotency,
            wrap = newWrap,
            range = newRange,
            duration = validatedDuration,
            shape = newShape,
            useGestures = newUseGestures,
            useVoice = newUseVoice,
            sv = newStats.sv,
            dc = newStats.dc,
            cv = newStats.cv,
            craftCost = newStats.craftCost,
            coherence = newCoh,
            shortDescription = newShortDesc
        )
        onUpdateMagicObject(updated)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onToggleExpand() },
        colors = CardDefaults.cardColors(
            containerColor = if (magicObject.isEquipped && showBadges) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
            } else if (magicObject.type == MagicType.SPELL) {
                MaterialTheme.colorScheme.surfaceContainer
            } else {
                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f)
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
                if (showEquipCheckbox && magicObject.type == MagicType.SPELL && onToggleEquip != null) {
                    Checkbox(
                        checked = magicObject.isEquipped,
                        onCheckedChange = { onToggleEquip(it) }
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }

                Column(modifier = Modifier.weight(1f)) {
                    if (showBadges) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(bottom = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        if (magicObject.type == MagicType.SPELL) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.tertiary
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = badgeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (magicObject.isEquipped) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(MaterialTheme.colorScheme.secondary)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "Equipped",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = magicObject.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    if (magicObject.type == MagicType.SPELL) {
                        Text(
                            text = "$skillName • SV ${magicObject.sv} • Min: ${mpCosts.minMp} MP | Surecast: ${mpCosts.surecastMp} MP",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Text(
                            text = "$skillName • SV ${magicObject.sv} • ${magicObject.mpCost} MP",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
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

                    Text(text = "Associated Skill: $skillName", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(text = "Frame: ${frameDef?.name ?: magicObject.frameId}", style = MaterialTheme.typography.bodySmall)
                    Text(text = "Glyph: ${glyphDef?.name ?: magicObject.glyphId}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(text = "Effect: ${magicObject.shortDescription.ifBlank { glyphDef?.name ?: "" }}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)

                    // On-the-fly fluid parameter editing for Spells
                    if (magicObject.type == MagicType.SPELL && onUpdateMagicObject != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                                Text("Fluid Spell Parameters (Adjustable On-The-Fly)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                                Spacer(modifier = Modifier.height(6.dp))

                                // Potency Stepper
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Potency: ", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    IconButton(onClick = { if (magicObject.potency > 1) updateFluidProperties(newPotency = magicObject.potency - 1) }, enabled = magicObject.potency > 1, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Default.Remove, contentDescription = "Decrease Potency", modifier = Modifier.size(14.dp))
                                    }
                                    Text("${magicObject.potency}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp))
                                    IconButton(onClick = { updateFluidProperties(newPotency = magicObject.potency + 1) }, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Default.Add, contentDescription = "Increase Potency", modifier = Modifier.size(14.dp))
                                    }
                                }

                                // Wrap Stepper
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Wrap (Max Veil Lvl: $veilSkillLevel): ", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    IconButton(onClick = { if (magicObject.wrap > 0) updateFluidProperties(newWrap = magicObject.wrap - 1) }, enabled = magicObject.wrap > 0, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Default.Remove, contentDescription = "Decrease Wrap", modifier = Modifier.size(14.dp))
                                    }
                                    Text("${magicObject.wrap}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp))
                                    IconButton(onClick = { if (magicObject.wrap < veilSkillLevel) updateFluidProperties(newWrap = magicObject.wrap + 1) }, enabled = magicObject.wrap < veilSkillLevel, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Default.Add, contentDescription = "Increase Wrap", modifier = Modifier.size(14.dp))
                                    }
                                }

                                // Range Selection
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Range:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    SpellRange.entries.forEach { range ->
                                        val isAllowed = glyphDef?.allowedRanges?.contains(range) == true
                                        val isSelected = magicObject.range == range
                                        Card(
                                            modifier = Modifier.clickable(enabled = isAllowed) { updateFluidProperties(newRange = range) },
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (isSelected) MaterialTheme.colorScheme.primary else if (isAllowed) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant
                                            ),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = range.displayName,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else if (isAllowed) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }

                                // Duration Selection
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Duration:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                val availableDurations = remember(glyphDef) {
                                    val defaultDur = glyphDef?.defaultDuration ?: SpellDuration.INSTANT
                                    SpellDuration.entries.filter { it.ordinal >= defaultDur.ordinal }
                                }
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    availableDurations.forEach { duration ->
                                        val isSelected = magicObject.duration == duration
                                        Card(
                                            modifier = Modifier.clickable { updateFluidProperties(newDuration = duration) },
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                                            ),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = duration.displayName,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }

                                // Gestures & Voice Toggles
                                if (gestureSkillLevel > 0 || voiceSkillLevel > 0) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (gestureSkillLevel > 0) {
                                            Checkbox(checked = magicObject.useGestures, onCheckedChange = { updateFluidProperties(newUseGestures = it) })
                                            Text("Gestures (+$gestureSkillLevel)", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(end = 12.dp))
                                        }
                                        if (voiceSkillLevel > 0) {
                                            Checkbox(checked = magicObject.useVoice, onCheckedChange = { updateFluidProperties(newUseVoice = it) })
                                            Text("Voice (+$voiceSkillLevel)", style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Text(text = "Potency: ${magicObject.potency}", style = MaterialTheme.typography.bodySmall)
                        Text(text = "Wrap: ${magicObject.wrap}", style = MaterialTheme.typography.bodySmall)
                        Text(text = "Range: ${magicObject.range.displayName}", style = MaterialTheme.typography.bodySmall)
                        Text(text = "Duration: ${magicObject.duration.displayName}", style = MaterialTheme.typography.bodySmall)
                        Text(text = "Shape: ${magicObject.shape.displayString}", style = MaterialTheme.typography.bodySmall)
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(text = "Spellcasting Value (SV): ${magicObject.sv}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(text = "Coherence (Coh): ${magicObject.coherence}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                    if (magicObject.type == MagicType.SPELL) {
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Spell Casting Requirements", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                Text("Minimum MP: ${mpCosts.minMp} MP", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                Text("Surecast MP (No Roll Needed): ${mpCosts.surecastMp} MP", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                Text("Effective Base Power: ${mpCosts.effectiveBasePower}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f))
                            }
                        }
                    } else {
                        Text(text = "MP Cost: ${magicObject.mpCost} MP", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                        if (magicObject.runeType == RuneType.PERMANENT) {
                            Text(text = "Complexity: ${magicObject.complexity}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        }
                        if (attachedItemName != null) {
                            Text(text = "Inscribed In: $attachedItemName", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "Detailed Glyph Info:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        IconButton(onClick = { showGlyphInfoSheet = true }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Info, contentDescription = "Full Glyph Info", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        }
                    }

                    if (magicObject.userComment.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "Notes / Comment:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Text(text = magicObject.userComment, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Export Actions Row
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (magicObject.type == MagicType.RUNE && magicObject.runeType == RuneType.PERMANENT) {
                            OutlinedButton(
                                onClick = { onRequestRepairOverloaded?.invoke() }
                            ) {
                                Icon(Icons.Default.Build, contentDescription = "Repair Overloaded", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Repair Overloaded")
                            }
                        } else {
                            Spacer(modifier = Modifier.width(1.dp))
                        }

                        OutlinedButton(
                            onClick = onDelete,
                            enabled = magicObject.attachedItemId == null
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete",
                                modifier = Modifier.size(16.dp),
                                tint = if (magicObject.attachedItemId == null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (magicObject.attachedItemId != null) "Inscribed in Item" else "Delete ${magicObject.type.displayName}",
                                color = if (magicObject.attachedItemId == null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }
            }
        }
    }

    if (showGlyphInfoSheet && glyphDef != null) {
        GlyphInfoBottomSheet(
            glyphName = glyphDef.name,
            frameName = frameDef?.name ?: magicObject.frameId,
            skillName = skillName,
            damageTypeName = glyphDef.damageType?.displayName,
            longDescription = magicObject.longDescription.ifBlank { glyphDef.longDescription },
            onDismissRequest = { showGlyphInfoSheet = false }
        )
    }
}
