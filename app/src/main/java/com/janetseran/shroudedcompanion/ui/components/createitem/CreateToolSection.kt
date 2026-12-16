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
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.janetseran.shroudedcompanion.data.model.ItemTier
import com.janetseran.shroudedcompanion.data.model.SkillDefinition
import com.janetseran.shroudedcompanion.data.model.ToolSize
import com.janetseran.shroudedcompanion.data.model.ToolTrait
import com.janetseran.shroudedcompanion.data.repository.SkillsRepository
import com.janetseran.shroudedcompanion.data.repository.ToolRepository
import com.janetseran.shroudedcompanion.data.repository.ToolStats

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CreateToolSection(
    selectedToolSize: ToolSize,
    onSelectToolSize: (ToolSize) -> Unit,
    selectedTier: ItemTier,
    onSelectTier: (ItemTier) -> Unit,
    selectedToolTraits: List<ToolTrait>,
    onUpdateToolTraits: (List<ToolTrait>) -> Unit,
    selectedToolSkillIds: List<String>,
    onUpdateToolSkillIds: (List<String>) -> Unit,
    nonCombatNonMagicSkills: List<SkillDefinition>,
    calculatedToolStats: ToolStats?,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // Tool Size Selector
        Text(
            text = "Tool Size",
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
            ToolSize.entries.forEach { tSize ->
                val isSelected = selectedToolSize == tSize
                Card(
                    modifier = Modifier.clickable { onSelectToolSize(tSize) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceContainerHigh
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = tSize.displayName,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Item Tier Selector
        Text(
            text = "Item Tier",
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
            ItemTier.entries.forEach { tier ->
                val isSelected = selectedTier == tier
                Card(
                    modifier = Modifier.clickable { onSelectTier(tier) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "${tier.displayName} (${tier.level})",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Tool Traits Selection
        val maxToolTraits = calculatedToolStats?.maxTraits ?: 1
        val applicableToolTraits = remember(selectedTier) { ToolRepository.getTraitsForTier(selectedTier) }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Tool Traits (${selectedToolTraits.size} / $maxToolTraits)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                applicableToolTraits.forEach { tTrait ->
                    val count = selectedToolTraits.count { it.id == tTrait.id }
                    val canAdd = selectedToolTraits.size < maxToolTraits && (tTrait.allowMultiple || count == 0)

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (count > 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (count > 1) "${tTrait.name} × $count" else tTrait.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = tTrait.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (count > 0) {
                                IconButton(
                                    onClick = {
                                        val idx = selectedToolTraits.indexOfLast { it.id == tTrait.id }
                                        if (idx >= 0) {
                                            onUpdateToolTraits(selectedToolTraits.toMutableList().apply { removeAt(idx) })
                                        }
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                                }
                            }

                            IconButton(
                                onClick = {
                                    if (canAdd) {
                                        onUpdateToolTraits(selectedToolTraits + tTrait)
                                    }
                                },
                                enabled = canAdd,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Skill Selection Card
        val extraSkillTraitsCount = selectedToolTraits.count { it.allowsExtraSkill }
        val requiredSkillsCount = 1 + extraSkillTraitsCount

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                Text(
                    text = if (requiredSkillsCount > 1) "Assigned Skills ($requiredSkillsCount skills)" else "Assigned Skill",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Select non-combat, non-magic skill(s) that receive the tool bonus.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))

                for (slotIndex in 0 until requiredSkillsCount) {
                    var expandedDropdown by remember { mutableStateOf(false) }
                    val currentSkillId = selectedToolSkillIds.getOrNull(slotIndex) ?: nonCombatNonMagicSkills.firstOrNull()?.id ?: ""
                    val currentSkill = nonCombatNonMagicSkills.find { it.id == currentSkillId }

                    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Text(
                            text = if (slotIndex == 0) "Primary Skill" else "Bonus Skill #${slotIndex + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.height(2.dp))

                        ExposedDropdownMenuBox(
                            expanded = expandedDropdown,
                            onExpandedChange = { expandedDropdown = !expandedDropdown }
                        ) {
                            OutlinedTextField(
                                value = currentSkill?.name ?: "Select Skill",
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDropdown) },
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = expandedDropdown,
                                onDismissRequest = { expandedDropdown = false }
                            ) {
                                nonCombatNonMagicSkills.forEach { skill ->
                                    DropdownMenuItem(
                                        text = { Text("${skill.name} (${skill.category.displayName})") },
                                        onClick = {
                                            val newList = selectedToolSkillIds.toMutableList()
                                            while (newList.size <= slotIndex) {
                                                newList.add(nonCombatNonMagicSkills.first().id)
                                            }
                                            newList[slotIndex] = skill.id
                                            onUpdateToolSkillIds(newList)
                                            expandedDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Live Calculated Tool Stats Preview Card
        calculatedToolStats?.let { stats ->
            val assignedSkillNames = selectedToolSkillIds.take(requiredSkillsCount).mapNotNull { sId ->
                SkillsRepository.getSkillById(sId)?.name
            }.ifEmpty { listOf("None") }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                    Text(text = "Calculated Tool Stats", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = "Size: ${stats.size.displayName} | Tier: ${stats.tier.displayName}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    Text(text = "Skill Bonus: +${stats.skillBonus}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(text = "Applied Skills: ${assignedSkillNames.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    Text(text = "Weight: 0", style = MaterialTheme.typography.bodySmall)
                    Text(text = "Crafting: DC ${stats.dc} | CV ${stats.cv}", style = MaterialTheme.typography.bodySmall)
                    Text(text = "Costs: Craft ${stats.craftCost} Ł | Buy ${stats.buyCost} Ł", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}
