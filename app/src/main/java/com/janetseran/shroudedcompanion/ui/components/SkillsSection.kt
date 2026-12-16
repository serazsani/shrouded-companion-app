package com.janetseran.shroudedcompanion.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.janetseran.shroudedcompanion.data.model.CharacterAttributes
import com.janetseran.shroudedcompanion.data.model.CharacterBackground
import com.janetseran.shroudedcompanion.data.model.CharacterSkills
import com.janetseran.shroudedcompanion.data.model.SkillCategory
import com.janetseran.shroudedcompanion.data.model.SkillPointCalculator
import com.janetseran.shroudedcompanion.data.repository.SkillsRepository

@Composable
fun SkillsSection(
    characterSkills: CharacterSkills,
    characterAttributes: CharacterAttributes,
    characterBackground: CharacterBackground,
    isCreationPhase: Boolean,
    onSkillSelectToggle: (String, Boolean) -> Unit,
    onSkillLevelChange: (String, Int) -> Unit,
    onPerkToggle: (String, String) -> Unit,
    onBuyPerk: (String, String, Int) -> Unit,
    onLevelUpPostCreation: (String, Int) -> Unit,
    onSetPreludeSkill: (String) -> Unit,
    onSkillXpChange: (String, Int) -> Unit,
    onGeneralXpChange: (Int) -> Unit,
    onLearnSkill: (String, Int) -> Unit,
    onScience5bTargetChange: (String?) -> Unit = {},
    modifier: Modifier = Modifier,
    pinnedSkillHeader: (@Composable () -> Unit)? = null,
    isImportMode: Boolean = false
) {
    val selectedCount = characterSkills.getSelectedSkillsCount()
    val maxSelectable = CharacterSkills.MAX_SELECTED_SKILLS_CREATION
    val canSelectMore = selectedCount < maxSelectable

    val poolStatus = remember(characterSkills, characterAttributes, characterBackground) {
        SkillPointCalculator.calculatePools(characterSkills, characterAttributes, characterBackground)
    }

    val showOverBudgetWarning = poolStatus.isOverBudget && !isImportMode

    val allPerkIds = remember(characterSkills) {
        characterSkills.skillsMap.values.flatMap { it.selectedPerkIds }.toSet()
    }

    var expandedSkillId by remember { mutableStateOf<String?>(null) }
    var showLearnSkillDialog by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        if (pinnedSkillHeader != null) {
            pinnedSkillHeader()
        } else if (isCreationPhase) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (showOverBudgetWarning) MaterialTheme.colorScheme.errorContainer
                    else MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isImportMode) "Skill Point Pools (Import Mode)" else "Skill Point Pools",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (showOverBudgetWarning) MaterialTheme.colorScheme.onErrorContainer
                                else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = if (showOverBudgetWarning) "Over General Pool budget!"
                                else if (isImportMode) "Selected Skills: $selectedCount / $maxSelectable (No pool limit)"
                                else "Selected Skills: $selectedCount / $maxSelectable",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (showOverBudgetWarning) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Body Pool
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .padding(8.dp)
                        ) {
                            Column {
                                Text(
                                    text = "General/Combat",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.outline
                                )
                                Text(
                                    text = "${poolStatus.bodyPoolSpent.toInt()} / ${poolStatus.bodyPoolMax}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.size(6.dp))

                        // Mind Pool
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .padding(8.dp)
                        ) {
                            Column {
                                Text(
                                    text = "Knowledge/Magic",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.outline
                                )
                                Text(
                                    text = "${poolStatus.mindPoolSpent.toInt()} / ${poolStatus.mindPoolMax}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.size(6.dp))

                        // General Pool
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (showOverBudgetWarning) MaterialTheme.colorScheme.error
                                    else MaterialTheme.colorScheme.tertiaryContainer
                                )
                                .padding(8.dp)
                        ) {
                            Column {
                                Text(
                                    text = "General",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (showOverBudgetWarning) MaterialTheme.colorScheme.onError
                                    else MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = "${poolStatus.generalPoolSpent.toInt()} / ${poolStatus.generalPoolMax}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (showOverBudgetWarning) MaterialTheme.colorScheme.onError
                                    else MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Pinned General XP Display for Post-Creation / Finished Character
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "General XP",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Shared XP pool for leveling up skills & perks",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        IconButton(
                            onClick = { if (characterSkills.generalXp > 0) onGeneralXpChange(characterSkills.generalXp - 1) },
                            enabled = characterSkills.generalXp > 0,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease General XP", modifier = Modifier.size(16.dp))
                        }

                        OutlinedTextField(
                            value = if (characterSkills.generalXp == 0) "" else characterSkills.generalXp.toString(),
                            onValueChange = { input ->
                                val parsed = input.filter { it.isDigit() }.toIntOrNull() ?: 0
                                onGeneralXpChange(parsed)
                            },
                            suffix = { Text("XP") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.width(95.dp),
                            textStyle = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )

                        IconButton(
                            onClick = { onGeneralXpChange(characterSkills.generalXp + 1) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Increase General XP", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            if (selectedCount < maxSelectable) {
                Button(
                    onClick = { showLearnSkillDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Learn New Skill ($selectedCount/$maxSelectable)")
                }
            }
        }

        val allDefinedSkills = SkillsRepository.ALL_SKILLS
        val displaySkills = if (isCreationPhase) {
            allDefinedSkills
        } else {
            allDefinedSkills.filter { characterSkills.isSkillSelected(it.id) }
        }

        if (displaySkills.isEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (isCreationPhase) "Skills List Placeholder" else "No Skills Learned",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isCreationPhase) "The skill definitions list is currently empty. You can populate skill items into SkillsRepository.ALL_SKILLS manually."
                        else "No skills have been learned yet. Tap 'Learn New Skill' to select a starting skill.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            SkillCategory.entries.forEach { category ->
                val skillsInCategory = displaySkills.filter { it.category == category }

                if (skillsInCategory.isNotEmpty()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "${category.displayName} Skills",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            skillsInCategory.forEach { skill ->
                                val skillState = characterSkills.getSkillState(skill.id)
                                val isExpanded = expandedSkillId == skill.id

                                SkillCard(
                                    skill = skill,
                                    skillState = skillState,
                                    characterSkills = characterSkills,
                                    characterAttributes = characterAttributes,
                                    characterBackground = characterBackground,
                                    isCreationPhase = isCreationPhase,
                                    canSelectMoreSkills = canSelectMore,
                                    isExpanded = isExpanded,
                                    onToggleExpand = {
                                        expandedSkillId = if (isExpanded) null else skill.id
                                    },
                                    onToggleSelect = { selected ->
                                        onSkillSelectToggle(skill.id, selected)
                                    },
                                    onLevelChange = { newLevel ->
                                        onSkillLevelChange(skill.id, newLevel)
                                    },
                                    onPerkToggle = { perkId ->
                                        onPerkToggle(skill.id, perkId)
                                    },
                                    onBuyPerk = { perkId, costXp ->
                                        onBuyPerk(skill.id, perkId, costXp)
                                    },
                                    onLevelUpPostCreation = { costXp ->
                                        onLevelUpPostCreation(skill.id, costXp)
                                    },
                                    onSetPreludeSkill = {
                                        onSetPreludeSkill(skill.id)
                                    },
                                    onSkillXpChange = { newXp ->
                                        onSkillXpChange(skill.id, newXp)
                                    },
                                    onScience5bTargetChange = onScience5bTargetChange,
                                    isImportMode = isImportMode
                                )

                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLearnSkillDialog) {
        LearnSkillDialog(
            characterSkills = characterSkills,
            characterBackground = characterBackground,
            allSelectedPerkIds = allPerkIds,
            onLearnSkill = { skillId, learnCost ->
                onLearnSkill(skillId, learnCost)
                showLearnSkillDialog = false
            },
            onDismissRequest = { showLearnSkillDialog = false }
        )
    }
}
