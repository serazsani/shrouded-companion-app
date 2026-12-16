package com.janetseran.shroudedcompanion.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import com.janetseran.shroudedcompanion.data.model.CharacterAttributes
import com.janetseran.shroudedcompanion.data.model.CharacterBackground
import com.janetseran.shroudedcompanion.data.model.CharacterSkillState
import com.janetseran.shroudedcompanion.data.model.CharacterSkills
import com.janetseran.shroudedcompanion.data.model.SkillCategory
import com.janetseran.shroudedcompanion.data.model.SkillDefinition
import com.janetseran.shroudedcompanion.data.model.SkillDifficultyModifiers
import com.janetseran.shroudedcompanion.data.repository.SkillsRepository

@Composable
fun SkillCard(
    skill: SkillDefinition,
    skillState: CharacterSkillState,
    characterSkills: CharacterSkills,
    characterAttributes: CharacterAttributes,
    characterBackground: CharacterBackground,
    isCreationPhase: Boolean,
    canSelectMoreSkills: Boolean,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onToggleSelect: (Boolean) -> Unit,
    onLevelChange: (Int) -> Unit,
    onPerkToggle: (String) -> Unit,
    onBuyPerk: (String, Int) -> Unit,
    onLevelUpPostCreation: (Int) -> Unit,
    onSetPreludeSkill: () -> Unit,
    onSkillXpChange: (Int) -> Unit,
    onScience5bTargetChange: (String?) -> Unit = {},
    modifier: Modifier = Modifier,
    isImportMode: Boolean = false
) {
    val isSelected = skillState.isSelected
    val associatedAttr = skill.associatedAttribute
    val currentAttrValue = characterAttributes.getCurrentValue(associatedAttr, characterBackground.muscleComposition)

    val maxLevel = if (isCreationPhase && !isImportMode) 9 else 10

    var showScience5bTargetDialog by remember { mutableStateOf(false) }

    val effDifficulty = SkillDifficultyModifiers.getEffectiveDifficulty(
        skill = skill,
        lightShadowMagicScale = characterBackground.lightShadowMagic,
        characterSkills = characterSkills
    )

    val effDiffDisplay = if (effDifficulty % 1.0 == 0.0) effDifficulty.toInt().toString() else effDifficulty.toString()

    val levelUpCost = (skillState.level * effDifficulty * 10.0).roundToInt()
    val availableTotalXp = skillState.xp + characterSkills.generalXp
    val canLevelUpPostCreation = !isCreationPhase && skillState.level in 1..9 && availableTotalXp >= levelUpCost

    // Prelude Skill Restriction: Only General and Knowledge skills can be prelude skills
    val canBePreludeSkill = skill.category == SkillCategory.GENERAL || skill.category == SkillCategory.KNOWLEDGE

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onToggleExpand() },
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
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
            if (isCreationPhase) {
                // Creation Mode Row format required: [Difficulty], [Name], [Level]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isSelected,
                        onCheckedChange = { checked ->
                            if (checked && !canSelectMoreSkills && !isSelected) {
                                // Exceeded 20 skill limit
                            } else {
                                onToggleSelect(checked)
                            }
                        },
                        enabled = isSelected || canSelectMoreSkills
                    )
                    Spacer(modifier = Modifier.width(4.dp))

                    // 1. Difficulty
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = effDiffDisplay,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // 2. Name
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = skill.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (skillState.isPreludeSkill) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Prelude",
                                    tint = Color(0xFFFFB300),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Prelude Skill (Free Perk)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.tertiary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // 3. Level
                    if (isSelected) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .padding(horizontal = 2.dp, vertical = 2.dp)
                        ) {
                            IconButton(
                                onClick = { if (skillState.level > 0) onLevelChange(skillState.level - 1) },
                                enabled = skillState.level > 0,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Remove,
                                    contentDescription = "Decrease Level",
                                    modifier = Modifier.size(14.dp)
                                )
                            }

                            Text(
                                text = "Lvl ${skillState.level}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )

                            IconButton(
                                onClick = { if (skillState.level < maxLevel) onLevelChange(skillState.level + 1) },
                                enabled = skillState.level < maxLevel,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Increase Level",
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Lvl ${skillState.level}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(4.dp))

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
            } else {
                // Post-Creation / Finished Character Row format required: [Name], [Level], [Associated Attribute Level]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 1. Name
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = skill.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (skillState.isPreludeSkill) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Prelude",
                                    tint = Color(0xFFFFB300),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Prelude Skill",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.tertiary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // 2. Level
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "LVL",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                        Text(
                            text = "${skillState.level}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    // 3. Associated Attribute Level
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = associatedAttr.shorthand,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                        Text(
                            text = "$currentAttrValue",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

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
            }

            // Expandable View with Full Skill Details & Progression Controls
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

                    if (isCreationPhase && canBePreludeSkill) {
                        OutlinedButton(
                            onClick = onSetPreludeSkill,
                            colors = if (skillState.isPreludeSkill) {
                                ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                            } else {
                                ButtonDefaults.outlinedButtonColors()
                            },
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
                            Text(
                                if (skillState.isPreludeSkill) "Designated as Prelude Skill (Free Perk)"
                                else "Set as Prelude Skill"
                            )
                        }
                    }

                    // Level Up Button for Post-Creation
                    if (!isCreationPhase) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Skill Level Up",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (skillState.level >= 10) "Max Level (10) Reached"
                                        else "Cost: $levelUpCost XP (${skillState.level} × $effDiffDisplay × 10)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Button(
                                    onClick = { if (canLevelUpPostCreation) onLevelUpPostCreation(levelUpCost) },
                                    enabled = canLevelUpPostCreation,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowUpward,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Level Up")
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Difficulty: $effDiffDisplay",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f)
                        )

                        // Editable XP Stepper & Number Field for Skill XP
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Skill XP: ",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            IconButton(
                                onClick = { if (skillState.xp > 0) onSkillXpChange(skillState.xp - 1) },
                                enabled = skillState.xp > 0,
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease XP", modifier = Modifier.size(12.dp))
                            }
                            OutlinedTextField(
                                value = if (skillState.xp == 0) "" else skillState.xp.toString(),
                                onValueChange = { input ->
                                    val parsed = input.filter { it.isDigit() }.toIntOrNull() ?: 0
                                    onSkillXpChange(parsed)
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.width(70.dp),
                                textStyle = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                            IconButton(
                                onClick = { onSkillXpChange(skillState.xp + 1) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Increase XP", modifier = Modifier.size(12.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Description",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = skill.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 2.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Associated Attribute
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Associated Ability: ",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${associatedAttr.fullName} (${associatedAttr.shorthand} - $currentAttrValue)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Level 5 Perks Section
                    if (skill.level5Perks.isNotEmpty()) {
                        Text(
                            text = "Level 5 Perks",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )

                        val nonPreludePerksCount = skillState.selectedPerkIds.filter { it != skillState.preludePerkId }.size
                        val maxNonPreludePerksAllowed = if (skillState.level >= 10) 2 else 1
                        val level5CostXp = (50.0 * effDifficulty).roundToInt()

                        val isLevel5Unlocked = skillState.level >= 5

                        skill.level5Perks.forEach { perk ->
                            val isPerkSelected = skillState.selectedPerkIds.contains(perk.id)
                            val isPreludePerk = perk.id == skillState.preludePerkId

                            // For Prelude Skills below Level 5:
                            // User can select/change 1 free Prelude Perk.
                            // Once selected, any OTHER Level 5 perk is locked until skill level >= 5.
                            val isPerkUnlockedForCreation = isPreludePerk || (skillState.isPreludeSkill && skillState.preludePerkId == null) || isLevel5Unlocked

                            // Post-creation purchase evaluation:
                            val canBuyPostCreation = !isCreationPhase && !isPerkSelected &&
                                    (isLevel5Unlocked || isPreludePerk) &&
                                    nonPreludePerksCount < maxNonPreludePerksAllowed &&
                                    availableTotalXp >= level5CostXp &&
                                    (!perk.isPreludeOnly || skillState.isPreludeSkill)

                            // Creation phase evaluation:
                            val canToggleCreation = isCreationPhase &&
                                    isPerkUnlockedForCreation &&
                                    (!perk.isPreludeOnly || skillState.isPreludeSkill) &&
                                    (isPerkSelected || nonPreludePerksCount < maxNonPreludePerksAllowed || skillState.isPreludeSkill)

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isPerkSelected) MaterialTheme.colorScheme.secondaryContainer
                                    else MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = isPerkSelected,
                                            onCheckedChange = {
                                                if (isCreationPhase) {
                                                    onPerkToggle(perk.id)
                                                }
                                            },
                                            enabled = canToggleCreation
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))

                                        if (isPreludePerk) {
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = "Prelude Perk",
                                                tint = Color(0xFFFFB300),
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                        }

                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = perk.name,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                if (isPreludePerk) {
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .background(Color(0xFFFFB300).copy(alpha = 0.2f))
                                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                                    ) {
                                                        Text(
                                                            text = "Prelude Perk (Free)",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = Color(0xFFE65100),
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                } else if (perk.isPreludeOnly) {
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .background(MaterialTheme.colorScheme.errorContainer)
                                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                                    ) {
                                                        Text(
                                                            text = "Prelude Only",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                } else if (isCreationPhase && !isPerkUnlockedForCreation) {
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .background(MaterialTheme.colorScheme.surfaceVariant)
                                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                                    ) {
                                                        Text(
                                                            text = "Requires Lvl 5",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.outline,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                text = perk.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(top = 2.dp)
                                            )
                                        }

                                        if (!isCreationPhase && !isPerkSelected) {
                                            Button(
                                                onClick = { if (canBuyPostCreation) onBuyPerk(perk.id, level5CostXp) },
                                                enabled = canBuyPostCreation,
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text("Buy ($level5CostXp XP)")
                                            }
                                        }
                                    }

                                    // Special UI for Science 5b ("Specialized"): Target Skill Selector
                                    if (perk.id == "science5b" && isPerkSelected) {
                                        val targetSkill = skillState.science5bTargetSkillId?.let { tId ->
                                            SkillsRepository.getSkillById(tId)
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "Target Skill (-0.5 Difficulty):",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = targetSkill?.name ?: "None selected",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }

                                                OutlinedButton(
                                                    onClick = { showScience5bTargetDialog = true }
                                                ) {
                                                    Text("Select Target")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Level 10 Perks (Upgrades) Section
                    if (skill.level10Perks.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Level 10 Perks (Upgrades)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.tertiary
                        )

                        val level10CostXp = (100.0 * effDifficulty).roundToInt()

                        skill.level10Perks.forEach { perk ->
                            val isPerkSelected = skillState.selectedPerkIds.contains(perk.id)

                            // Level 10a requires 5a; Level 10b requires 5b
                            val basePerkId = if (perk.id.endsWith("10a")) perk.id.replace("10a", "5a")
                            else if (perk.id.endsWith("10b")) perk.id.replace("10b", "5b")
                            else ""

                            val isBasePerkSelected = basePerkId.isBlank() || skillState.selectedPerkIds.contains(basePerkId)
                            val isLevel10Unlocked = skillState.level >= 10 && isBasePerkSelected

                            val canBuyLvl10 = !isCreationPhase && !isPerkSelected &&
                                    isLevel10Unlocked &&
                                    availableTotalXp >= level10CostXp

                            val canToggleLvl10Creation = isCreationPhase && isLevel10Unlocked

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isPerkSelected) MaterialTheme.colorScheme.tertiaryContainer
                                    else MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (isCreationPhase) {
                                        Checkbox(
                                            checked = isPerkSelected,
                                            onCheckedChange = {
                                                onPerkToggle(perk.id)
                                            },
                                            enabled = canToggleLvl10Creation
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                            tint = MaterialTheme.colorScheme.tertiary
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = perk.name,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (isCreationPhase && !isLevel10Unlocked) {
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = if (skillState.level < 10) "Requires Lvl 10" else "Requires ${basePerkId.uppercase()}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.outline,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = perk.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                    }

                                    if (!isCreationPhase && !isPerkSelected) {
                                        Button(
                                            onClick = { if (canBuyLvl10) onBuyPerk(perk.id, level10CostXp) },
                                            enabled = canBuyLvl10,
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text("Upgrade ($level10CostXp XP)")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showScience5bTargetDialog) {
        val eligibleSkills = SkillsRepository.ALL_SKILLS.filter {
            SkillDifficultyModifiers.isEligibleScience5bTarget(it)
        }

        AlertDialog(
            onDismissRequest = { showScience5bTargetDialog = false },
            title = { Text("Select Target Skill for Specialized (Science 5b)") },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Choose a Knowledge skill (other than Science) or non-sc_ Magic skill to reduce its difficulty by 0.5:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    LazyColumn(modifier = Modifier.height(250.dp)) {
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .clickable {
                                        onScience5bTargetChange(null)
                                        showScience5bTargetDialog = false
                                    },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Text(
                                    text = "None (Clear Target)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        items(eligibleSkills, key = { it.id }) { tSkill ->
                            val isCurrentTarget = skillState.science5bTargetSkillId == tSkill.id
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .clickable {
                                        onScience5bTargetChange(tSkill.id)
                                        showScience5bTargetDialog = false
                                    },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isCurrentTarget) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(text = tSkill.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                    Text(text = "Category: ${tSkill.category.displayName} | Base Difficulty: ${tSkill.baseDifficulty}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showScience5bTargetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
