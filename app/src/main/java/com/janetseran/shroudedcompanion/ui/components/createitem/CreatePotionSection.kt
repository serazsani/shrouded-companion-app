package com.janetseran.shroudedcompanion.ui.components.createitem

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import com.janetseran.shroudedcompanion.data.model.AttributeKey
import com.janetseran.shroudedcompanion.data.model.MagicFrameDefinition
import com.janetseran.shroudedcompanion.data.model.MagicGlyphDefinition
import com.janetseran.shroudedcompanion.data.model.SkillCategory
import com.janetseran.shroudedcompanion.data.model.SpellDuration
import com.janetseran.shroudedcompanion.data.repository.CalculatedPotionStats
import com.janetseran.shroudedcompanion.data.repository.MagicRepository
import com.janetseran.shroudedcompanion.data.repository.PoisonEffectType
import com.janetseran.shroudedcompanion.data.repository.PoisonTargetType
import com.janetseran.shroudedcompanion.data.repository.PotionRepository
import com.janetseran.shroudedcompanion.data.repository.PotionTrait
import com.janetseran.shroudedcompanion.data.repository.PotionType
import com.janetseran.shroudedcompanion.data.repository.SkillsRepository

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CreatePotionSection(
    perkLastingEffects: Boolean,
    onToggleLastingEffects: (Boolean) -> Unit,
    perkMedicant: Boolean,
    onToggleMedicant: (Boolean) -> Unit,
    perkPotent: Boolean,
    onTogglePotent: (Boolean) -> Unit,
    perkHarmacist: Boolean,
    onToggleHarmacist: (Boolean) -> Unit,
    potionType: PotionType,
    onSelectPotionType: (PotionType) -> Unit,
    potionPortionCount: Int,
    onUpdatePotionPortionCount: (Int) -> Unit,
    crafterInt: Int,
    onUpdateCrafterInt: (Int) -> Unit,
    crafterPotionsSkill: Int,
    onUpdateCrafterPotionsSkill: (Int) -> Unit,
    potionResistanceDcBonus: Int,
    onUpdatePotionResistanceDcBonus: (Int) -> Unit,
    selectedMagicFrameId: String,
    onSelectMagicFrameId: (String) -> Unit,
    selectedGlyphId: String,
    onSelectGlyphId: (String) -> Unit,
    selectedMagicFrame: MagicFrameDefinition,
    selectedGlyph: MagicGlyphDefinition,
    potionSpellPotency: Int,
    onUpdatePotionSpellPotency: (Int) -> Unit,
    potionSpellDuration: SpellDuration,
    onSelectPotionSpellDuration: (SpellDuration) -> Unit,
    potionSvLimit: Int,
    onUpdatePotionSvLimit: (Int) -> Unit,
    poisonEffect: PoisonEffectType,
    onSelectPoisonEffect: (PoisonEffectType) -> Unit,
    poisonSelectedSkillId: String,
    onSelectPoisonSkillId: (String) -> Unit,
    poisonSelectedSkillGroup: SkillCategory,
    onSelectPoisonSkillGroup: (SkillCategory) -> Unit,
    poisonSelectedAttribute: AttributeKey,
    onSelectPoisonAttribute: (AttributeKey) -> Unit,
    poisonPotency: Int,
    onUpdatePoisonPotency: (Int) -> Unit,
    alcoholTaste: Int,
    onUpdateAlcoholTaste: (Int) -> Unit,
    alcoholPerOz: Double,
    onUpdateAlcoholPerOz: (Double) -> Unit,
    alcoholPortionSizeOz: Double,
    onUpdateAlcoholPortionSizeOz: (Double) -> Unit,
    selectedPotionTraits: List<PotionTrait>,
    onUpdatePotionTraits: (List<PotionTrait>) -> Unit,
    calculatedPotionStats: CalculatedPotionStats?,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // Potions Perks Selection Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                Text(
                    text = "Crafter's Potions Perks",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Select active Potions perks for the crafter of this potion.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleLastingEffects(!perkLastingEffects) }
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = perkLastingEffects,
                        onCheckedChange = { onToggleLastingEffects(it) }
                    )
                    Column(modifier = Modifier.padding(start = 6.dp)) {
                        Text("Lasting effects (Lvl 5)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        Text("Duration increment no longer affects prep & distill CVs.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleMedicant(!perkMedicant) }
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = perkMedicant,
                        onCheckedChange = { onToggleMedicant(it) }
                    )
                    Column(modifier = Modifier.padding(start = 6.dp)) {
                        Text("Medicant (Lvl 5)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        Text("Unlocks the Medicine trait for emulation potions.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onTogglePotent(!perkPotent) }
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = perkPotent,
                        onCheckedChange = { onTogglePotent(it) }
                    )
                    Column(modifier = Modifier.padding(start = 6.dp)) {
                        Text("Potent (Lvl 10)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        Text("+1 effective potency per 3 potency (emulated) / 35 SV per oz (storing).", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleHarmacist(!perkHarmacist) }
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = perkHarmacist,
                        onCheckedChange = { onToggleHarmacist(it) }
                    )
                    Column(modifier = Modifier.padding(start = 6.dp)) {
                        Text("Harmacist (Lvl 10)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        Text("Increases max resist DC bonus to +20. Resist bonus no longer increases CV.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Potion Type Selector
        Text(
            text = "Potion Type",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(4.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PotionType.entries.forEach { pType ->
                val isSelected = potionType == pType
                Card(
                    modifier = Modifier.clickable { onSelectPotionType(pType) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = pType.displayName,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Portions Stepper
        Text(
            text = "Potion Portions",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Portions to Create:",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = { if (potionPortionCount > 1) onUpdatePotionPortionCount(potionPortionCount - 1) },
                enabled = potionPortionCount > 1,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(18.dp))
            }
            Text(
                text = "$potionPortionCount",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            IconButton(
                onClick = { onUpdatePotionPortionCount(potionPortionCount + 1) },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(18.dp))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Resistance DC Setup (for Spell Emulation, Magic Storing, Poison)
        if (potionType != PotionType.ALCOHOL) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                    Text(
                        text = "Resistance DC Configuration",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "Crafter INT Attribute:", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        IconButton(onClick = { if (crafterInt > 0) onUpdateCrafterInt(crafterInt - 1) }, enabled = crafterInt > 0, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                        }
                        Text(text = "$crafterInt", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                        IconButton(onClick = { if (crafterInt < 13) onUpdateCrafterInt(crafterInt + 1) }, enabled = crafterInt < 13, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "Potions Skill Level:", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        IconButton(onClick = { if (crafterPotionsSkill > 0) onUpdateCrafterPotionsSkill(crafterPotionsSkill - 1) }, enabled = crafterPotionsSkill > 0, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                        }
                        Text(text = "$crafterPotionsSkill", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                        IconButton(onClick = { if (crafterPotionsSkill < 10) onUpdateCrafterPotionsSkill(crafterPotionsSkill + 1) }, enabled = crafterPotionsSkill < 10, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "Resistance DC Bonus (0 - ${if (perkHarmacist) crafterPotionsSkill*2 else crafterPotionsSkill}):", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        IconButton(onClick = { if (potionResistanceDcBonus > 0) onUpdatePotionResistanceDcBonus(potionResistanceDcBonus - 1) }, enabled = potionResistanceDcBonus > 0, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                        }
                        Text(text = "+$potionResistanceDcBonus", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(horizontal = 8.dp))
                        IconButton(onClick = { if ((perkHarmacist && potionResistanceDcBonus < crafterPotionsSkill *2) || (!perkHarmacist && potionResistanceDcBonus < crafterPotionsSkill)) onUpdatePotionResistanceDcBonus(potionResistanceDcBonus + 1) }, enabled = (perkHarmacist && potionResistanceDcBonus < crafterPotionsSkill *2) || (!perkHarmacist && potionResistanceDcBonus < crafterPotionsSkill), modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                        }
                    }

                    calculatedPotionStats?.let { stats ->
                        if (stats.resistanceDcDisplay.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Calculated Resistance DC: ${stats.resistanceDcDisplay}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        // Subtype Specific Configuration
        when (potionType) {
            PotionType.SPELL_EMULATION -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                        Text(text = "Emulated Spell Selection", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))

                        // Magic Frame Dropdown
                        var expandedFrameMenu by remember { mutableStateOf(false) }
                        Text(text = "Magic Skill / Frame", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        ExposedDropdownMenuBox(expanded = expandedFrameMenu, onExpandedChange = { expandedFrameMenu = !expandedFrameMenu }) {
                            OutlinedTextField(
                                value = selectedMagicFrame.name,
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedFrameMenu) },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(expanded = expandedFrameMenu, onDismissRequest = { expandedFrameMenu = false }) {
                                MagicRepository.ALL_MAGIC_FRAMES.forEach { frame ->
                                    DropdownMenuItem(
                                        text = { Text(frame.name) },
                                        onClick = {
                                            onSelectMagicFrameId(frame.id)
                                            expandedFrameMenu = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Magic Glyph Dropdown
                        var expandedGlyphMenu by remember { mutableStateOf(false) }
                        Text(text = "Spell Glyph", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        ExposedDropdownMenuBox(expanded = expandedGlyphMenu, onExpandedChange = { expandedGlyphMenu = !expandedGlyphMenu }) {
                            OutlinedTextField(
                                value = selectedGlyph.name,
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedGlyphMenu) },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(expanded = expandedGlyphMenu, onDismissRequest = { expandedGlyphMenu = false }) {
                                selectedMagicFrame.glyphs.forEach { glyph ->
                                    DropdownMenuItem(
                                        text = { Text(glyph.name) },
                                        onClick = {
                                            onSelectGlyphId(glyph.id)
                                            expandedGlyphMenu = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Potency Stepper
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "Potency (1 - 10):", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            IconButton(onClick = { if (potionSpellPotency > 1) onUpdatePotionSpellPotency(potionSpellPotency - 1) }, enabled = potionSpellPotency > 1, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                            }
                            Text(text = "$potionSpellPotency", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                            IconButton(onClick = { if (potionSpellPotency < 10) onUpdatePotionSpellPotency(potionSpellPotency + 1) }, enabled = potionSpellPotency < 10, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Duration Dropdown
                        var expandedDurationMenu by remember { mutableStateOf(false) }
                        Text(text = "Spell Duration", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        ExposedDropdownMenuBox(expanded = expandedDurationMenu, onExpandedChange = { expandedDurationMenu = !expandedDurationMenu }) {
                            OutlinedTextField(
                                value = potionSpellDuration.displayName,
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDurationMenu) },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(expanded = expandedDurationMenu, onDismissRequest = { expandedDurationMenu = false }) {
                                SpellDuration.entries.forEach { duration ->
                                    DropdownMenuItem(
                                        text = { Text(duration.displayName) },
                                        onClick = {
                                            onSelectPotionSpellDuration(duration)
                                            expandedDurationMenu = false
                                        }
                                    )
                                }
                            }
                        }

                        calculatedPotionStats?.let { stats ->
                            if (stats.effectDescription.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(text = "Effect Summary:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(text = stats.effectDescription, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
            PotionType.MAGIC_STORING -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                        Text(text = "Magic Storing Capacity", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "SV Limit (10 - 200):", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            IconButton(onClick = { if (potionSvLimit > 5) onUpdatePotionSvLimit(potionSvLimit - 5) }, enabled = potionSvLimit > 5, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                            }
                            Text(text = "$potionSvLimit SV", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                            IconButton(onClick = { onUpdatePotionSvLimit(potionSvLimit + 5) }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Stores a spell of up to $potionSvLimit spellcasting value.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            PotionType.POISON -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                        Text(text = "Poison Effect Configuration", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))

                        // Poison Effect Dropdown
                        var expandedPoisonMenu by remember { mutableStateOf(false) }
                        Text(text = "Poison Effect Type", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        ExposedDropdownMenuBox(expanded = expandedPoisonMenu, onExpandedChange = { expandedPoisonMenu = !expandedPoisonMenu }) {
                            OutlinedTextField(
                                value = poisonEffect.displayName,
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedPoisonMenu) },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(expanded = expandedPoisonMenu, onDismissRequest = { expandedPoisonMenu = false }) {
                                PoisonEffectType.entries.forEach { pEff ->
                                    DropdownMenuItem(
                                        text = { Text(pEff.displayName) },
                                        onClick = {
                                            onSelectPoisonEffect(pEff)
                                            expandedPoisonMenu = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Target Selectors depending on targetType
                        when (poisonEffect.targetType) {
                            PoisonTargetType.SPECIFIC_SKILL -> {
                                var expandedSkillMenu by remember { mutableStateOf(false) }
                                val curSkill = SkillsRepository.getSkillById(poisonSelectedSkillId)
                                Text(text = "Target Skill", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                ExposedDropdownMenuBox(expanded = expandedSkillMenu, onExpandedChange = { expandedSkillMenu = !expandedSkillMenu }) {
                                    OutlinedTextField(
                                        value = curSkill?.name ?: "Select Skill",
                                        onValueChange = {},
                                        readOnly = true,
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedSkillMenu) },
                                        modifier = Modifier.menuAnchor().fillMaxWidth()
                                    )
                                    ExposedDropdownMenu(expanded = expandedSkillMenu, onDismissRequest = { expandedSkillMenu = false }) {
                                        SkillsRepository.ALL_SKILLS.forEach { skill ->
                                            DropdownMenuItem(
                                                text = { Text("${skill.name} (${skill.category.displayName})") },
                                                onClick = {
                                                    onSelectPoisonSkillId(skill.id)
                                                    expandedSkillMenu = false
                                                }
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                            PoisonTargetType.SKILL_GROUP -> {
                                var expandedGroupMenu by remember { mutableStateOf(false) }
                                Text(text = "Target Skill Group", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                ExposedDropdownMenuBox(expanded = expandedGroupMenu, onExpandedChange = { expandedGroupMenu = !expandedGroupMenu }) {
                                    OutlinedTextField(
                                        value = poisonSelectedSkillGroup.displayName,
                                        onValueChange = {},
                                        readOnly = true,
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedGroupMenu) },
                                        modifier = Modifier.menuAnchor().fillMaxWidth()
                                    )
                                    ExposedDropdownMenu(expanded = expandedGroupMenu, onDismissRequest = { expandedGroupMenu = false }) {
                                        SkillCategory.entries.forEach { cat ->
                                            DropdownMenuItem(
                                                text = { Text(cat.displayName) },
                                                onClick = {
                                                    onSelectPoisonSkillGroup(cat)
                                                    expandedGroupMenu = false
                                                }
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                            PoisonTargetType.ATTRIBUTE -> {
                                var expandedAttrMenu by remember { mutableStateOf(false) }
                                Text(text = "Target Attribute", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                ExposedDropdownMenuBox(expanded = expandedAttrMenu, onExpandedChange = { expandedAttrMenu = !expandedAttrMenu }) {
                                    OutlinedTextField(
                                        value = poisonSelectedAttribute.fullName,
                                        onValueChange = {},
                                        readOnly = true,
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedAttrMenu) },
                                        modifier = Modifier.menuAnchor().fillMaxWidth()
                                    )
                                    ExposedDropdownMenu(expanded = expandedAttrMenu, onDismissRequest = { expandedAttrMenu = false }) {
                                        listOf(AttributeKey.STR, AttributeKey.AGI, AttributeKey.VIT, AttributeKey.INT, AttributeKey.WIL, AttributeKey.CHA).forEach { attr ->
                                            DropdownMenuItem(
                                                text = { Text(attr.fullName) },
                                                onClick = {
                                                    onSelectPoisonAttribute(attr)
                                                    expandedAttrMenu = false
                                                }
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                            PoisonTargetType.NONE -> {}
                        }

                        // Potency Stepper
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "Poison Potency (1 - 10):", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            IconButton(onClick = { if (poisonPotency > 1) onUpdatePoisonPotency(poisonPotency - 1) }, enabled = poisonPotency > 1, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                            }
                            Text(text = "$poisonPotency", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                            IconButton(onClick = { if (poisonPotency < 10) onUpdatePoisonPotency(poisonPotency + 1) }, enabled = poisonPotency < 10, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                            }
                        }

                        calculatedPotionStats?.let { stats ->
                            if (stats.effectDescription.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(text = "Effect Summary:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(text = stats.effectDescription, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
            PotionType.ALCOHOL -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                        Text(text = "Alcohol Properties", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))

                        // Taste Stepper
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "Taste Rating (1-10): ${PotionRepository.getTasteDescriptor(alcoholTaste)}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            IconButton(onClick = { if (alcoholTaste > 1) onUpdateAlcoholTaste(alcoholTaste - 1) }, enabled = alcoholTaste > 1, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                            }
                            Text(text = "$alcoholTaste", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                            IconButton(onClick = { if (alcoholTaste < 10) onUpdateAlcoholTaste(alcoholTaste + 1) }, enabled = alcoholTaste < 10, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Alcohol per oz Stepper
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val alcFormatted = String.format("%.1f", alcoholPerOz)
                            Text(text = "Alcohol Content / oz (0.1 - 5.0):", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            IconButton(onClick = { if (alcoholPerOz > 0.15) onUpdateAlcoholPerOz((alcoholPerOz - 0.1).coerceAtLeast(0.1)) }, enabled = alcoholPerOz > 0.15, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                            }
                            Text(text = alcFormatted, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                            IconButton(onClick = { if (alcoholPerOz < 4.95) onUpdateAlcoholPerOz((alcoholPerOz + 0.1).coerceAtMost(5.0)) }, enabled = alcoholPerOz < 4.95, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Portion size in oz Stepper
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "Portion Size (1 - 10 oz):", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            IconButton(onClick = { if (alcoholPortionSizeOz > 1.0) onUpdateAlcoholPortionSizeOz(alcoholPortionSizeOz - 1.0) }, enabled = alcoholPortionSizeOz > 1.0, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                            }
                            Text(text = "${alcoholPortionSizeOz.toInt()} oz", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                            IconButton(onClick = { if (alcoholPortionSizeOz < 10.0) onUpdateAlcoholPortionSizeOz(alcoholPortionSizeOz + 1.0) }, enabled = alcoholPortionSizeOz < 10.0, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                            }
                        }

                        calculatedPotionStats?.let { stats ->
                            if (stats.effectDescription.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(text = "Effect Summary:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(text = stats.effectDescription, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Potion Traits Selection Card (For Spell Emulation, Magic Storing, Poison)
        if (potionType != PotionType.ALCOHOL) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                    Text(
                        text = "Potion Traits (${selectedPotionTraits.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    PotionRepository.getTraitsForType(potionType, perkMedicant).forEach { pTrait ->
                        val isSelected = selectedPotionTraits.any { it.id == pTrait.id }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clickable {
                                    onUpdatePotionTraits(
                                        if (isSelected) selectedPotionTraits.filter { it.id != pTrait.id }
                                        else selectedPotionTraits + pTrait
                                    )
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = pTrait.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                    Text(text = pTrait.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }

                                RadioButton(
                                    selected = isSelected,
                                    onClick = {
                                        onUpdatePotionTraits(
                                            if (isSelected) selectedPotionTraits.filter { it.id != pTrait.id }
                                            else selectedPotionTraits + pTrait
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        // Live Calculated Potion Stats Card
        calculatedPotionStats?.let { stats ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                    Text(
                        text = "Calculated Potion Stats ($potionPortionCount portions)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    if (stats.resistanceDcDisplay.isNotBlank()) {
                        Text(
                            text = "Resistance DC: ${stats.resistanceDcDisplay}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Text(
                        text = "Stage 1 (Preparation): DC ${stats.prepDc} | Total CV ${stats.prepCvPerPortion * potionPortionCount} | Cost ${stats.prepCraftCostPerPortion * potionPortionCount} Ł",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Stage 2 (Distillation): DC ${stats.distillDc} | Total CV ${stats.distillCvPerPortion * potionPortionCount} | Cost 0 Ł",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Total Volume: ${potionPortionCount * stats.volumePerPortionOz} oz (${stats.volumePerPortionOz} oz / portion)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}
