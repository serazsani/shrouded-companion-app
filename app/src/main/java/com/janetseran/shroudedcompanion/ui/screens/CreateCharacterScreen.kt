package com.janetseran.shroudedcompanion.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import com.janetseran.shroudedcompanion.data.model.CharacterAttributes
import com.janetseran.shroudedcompanion.data.model.CharacterBackground
import com.janetseran.shroudedcompanion.data.model.CharacterMoney
import com.janetseran.shroudedcompanion.data.model.CharacterSkills
import com.janetseran.shroudedcompanion.data.model.SkillPointCalculator
import com.janetseran.shroudedcompanion.data.repository.SkillsRepository
import com.janetseran.shroudedcompanion.ui.components.AttributePointPoolCard
import com.janetseran.shroudedcompanion.ui.components.AttributesSection
import com.janetseran.shroudedcompanion.ui.components.BackgroundForm
import com.janetseran.shroudedcompanion.ui.components.SkillsSection

@Composable
fun CreateCharacterScreen(
    canCancel: Boolean,
    isImportMode: Boolean = false,
    onCreateCharacter: (String, CharacterBackground, CharacterAttributes, CharacterSkills, CharacterMoney) -> Unit,
    onCancel: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var background by remember { mutableStateOf(CharacterBackground()) }
    var attributes by remember { mutableStateOf(CharacterAttributes()) }
    var skills by remember { mutableStateOf(CharacterSkills()) }
    var isNameError by remember { mutableStateOf(false) }
    var attributeWarningMessage by remember { mutableStateOf<String?>(null) }
    var skillWarningMessage by remember { mutableStateOf<String?>(null) }
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    val scrollState = rememberScrollState()

    LaunchedEffect(selectedTabIndex) {
        scrollState.scrollTo(0)
    }

    val totalSpent = attributes.getTotalPointsSpent()

    val skillPoolStatus = remember(skills, attributes, background) {
        SkillPointCalculator.calculatePools(skills, attributes, background)
    }

    fun tryNavigateToTab(targetTab: Int) {
        if (!isImportMode && targetTab == 2) {
            if (totalSpent != 50) {
                attributeWarningMessage = "All 50 attribute points must be spent before proceeding to skills! (Currently: $totalSpent/50)"
                selectedTabIndex = 1
                return
            }
        }
        attributeWarningMessage = null
        selectedTabIndex = targetTab
    }

    fun submit() {
        if (name.isBlank()) {
            isNameError = true
            selectedTabIndex = 0
        } else if (!isImportMode && totalSpent != 50) {
            attributeWarningMessage = "All 50 attribute points must be spent before finishing creation! (Currently: $totalSpent/50)"
            selectedTabIndex = 1
        } else if (!isImportMode && skillPoolStatus.isOverBudget) {
            skillWarningMessage = "Cannot finish character creation: General skill point pool is over budget! (${skillPoolStatus.generalPoolSpent.toInt()}/40)"
            selectedTabIndex = 2
        } else {
            attributeWarningMessage = null
            skillWarningMessage = null

            // Convert leftover skill points from all pools to initial General XP (1 point = 10 XP)
            val leftoverBody = skillPoolStatus.bodyPoolRemaining
            val leftoverMind = skillPoolStatus.mindPoolRemaining
            val leftoverGeneral = skillPoolStatus.generalPoolRemaining

            val totalLeftoverPoints = leftoverBody + leftoverMind + leftoverGeneral
            val initialGeneralXp = (totalLeftoverPoints * 10.0).roundToInt().coerceAtLeast(0)

            val finalizedSkills = skills.copy(generalXp = initialGeneralXp)

            // Starting Cash calculation: 100 * preludeSkillLevel * moneyMultiplier
            val preludeSkillState = skills.skillsMap.values.find { it.isPreludeSkill }
            val startingCash = if (preludeSkillState != null) {
                val preludeLevel = preludeSkillState.level
                val skillDef = SkillsRepository.getSkillById(preludeSkillState.skillId)
                val preludePerk = skillDef?.level5Perks?.find { it.id == preludeSkillState.preludePerkId }

                val moneyMultiplier = preludePerk?.moneyModifier ?: skillDef?.moneyModifier ?: 1.0
                (100 * preludeLevel * moneyMultiplier).roundToInt().coerceAtLeast(0)
            } else {
                0
            }

            val initialMoney = CharacterMoney(cash = startingCash)

            onCreateCharacter(name.trim(), background, attributes, finalizedSkills, initialMoney)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = if (isImportMode) "Import Character Profile" else "New Character Profile",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (isNameError && it.isNotBlank()) {
                            isNameError = false
                        }
                    },
                    label = { Text("Character Name") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    isError = isNameError,
                    supportingText = {
                        if (isNameError) {
                            Text("Character name is required", color = MaterialTheme.colorScheme.error)
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        PrimaryTabRow(selectedTabIndex = selectedTabIndex) {
            Tab(
                selected = selectedTabIndex == 0,
                onClick = { tryNavigateToTab(0) },
                text = { Text("1. Background") }
            )
            Tab(
                selected = selectedTabIndex == 1,
                onClick = { tryNavigateToTab(1) },
                text = { Text("2. Attributes") }
            )
            Tab(
                selected = selectedTabIndex == 2,
                onClick = { tryNavigateToTab(2) },
                text = { Text("3. Skills") }
            )
        }

        if (!isImportMode && attributeWarningMessage != null && selectedTabIndex == 1) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = attributeWarningMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (!isImportMode && (skillWarningMessage != null || skillPoolStatus.isOverBudget) && selectedTabIndex == 2) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = skillWarningMessage ?: "Skill point pool is over budget! Reduce skill levels or perks before creating.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Pinned Header outside the scrollable area
        if (selectedTabIndex == 1) {
            AttributePointPoolCard(
                totalSpent = totalSpent,
                isImportMode = isImportMode,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
        } else if (selectedTabIndex == 2) {
            val showOverBudgetWarning = skillPoolStatus.isOverBudget && !isImportMode
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (showOverBudgetWarning) MaterialTheme.colorScheme.errorContainer
                    else MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isImportMode)
                            "Import Mode - Skill points not tracked!"
                        else
                            "Pools — Gen/Combat: ${skillPoolStatus.bodyPoolSpent.toInt()}/${skillPoolStatus.bodyPoolMax} | Know/Magic: ${skillPoolStatus.mindPoolSpent.toInt()}/${skillPoolStatus.mindPoolMax} | Gen: ${skillPoolStatus.generalPoolSpent.toInt()}/40",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (showOverBudgetWarning) MaterialTheme.colorScheme.onErrorContainer
                        else MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp)
        ) {
            when (selectedTabIndex) {
                0 -> {
                    BackgroundForm(
                        background = background,
                        isCreationPhase = true,
                        onBackgroundChange = { newBg ->
                            background = newBg
                        },
                        onValidateMuscleScale = { candidateScale ->
                            attributes.isMuscleScaleValid(candidateScale)
                        }
                    )
                }

                1 -> {
                    AttributesSection(
                        attributes = attributes,
                        muscleScale = background.muscleComposition,
                        isCreationPhase = true,
                        onRawLevelChange = { key, newRaw ->
                            val currentRawMap = attributes.rawLevels.toMutableMap()
                            currentRawMap[key] = newRaw
                            attributes = attributes.copy(rawLevels = currentRawMap)
                            if (attributes.getTotalPointsSpent() == 50) {
                                attributeWarningMessage = null
                            }
                        },
                        onCurrentValueChange = { _, _ -> },
                        pinnedPointHeader = { /* Rendered above in pinned bar */ }
                    )
                }

                2 -> {
                    SkillsSection(
                        characterSkills = skills,
                        characterAttributes = attributes,
                        characterBackground = background,
                        isCreationPhase = true,
                        isImportMode = isImportMode,
                        onSkillSelectToggle = { skillId, selected ->
                            val currentMap = skills.skillsMap.toMutableMap()
                            val existing = skills.getSkillState(skillId)
                            val newLevel = if (selected && existing.level == 0) 1 else existing.level
                            currentMap[skillId] = existing.copy(isSelected = selected, level = newLevel)
                            skills = skills.copy(skillsMap = currentMap)
                            if (!skillPoolStatus.isOverBudget) {
                                skillWarningMessage = null
                            }
                        },
                        onSkillLevelChange = { skillId, newLevel ->
                            val currentMap = skills.skillsMap.toMutableMap()
                            val existing = skills.getSkillState(skillId)
                            val skillDef = SkillsRepository.getSkillById(skillId)

                            val updatedPerkSet = if (newLevel < 5) {
                                if (existing.isPreludeSkill && existing.preludePerkId != null) {
                                    setOf(existing.preludePerkId) // Keep free prelude perk
                                } else {
                                    emptySet() // Clear perks if level drops below 5
                                }
                            } else if (newLevel < 10) {
                                val level10Ids = skillDef?.level10Perks?.map { it.id }?.toSet() ?: emptySet()
                                val perksWithoutLvl10 = existing.selectedPerkIds.filterNot { it in level10Ids }
                                val preludeId = existing.preludePerkId
                                val nonPrelude = perksWithoutLvl10.filter { it != preludeId }
                                if (nonPrelude.size > 1) {
                                    val keptNonPrelude = nonPrelude.take(1).toSet()
                                    if (preludeId != null) keptNonPrelude + preludeId else keptNonPrelude
                                } else {
                                    perksWithoutLvl10.toSet()
                                }
                            } else {
                                existing.selectedPerkIds
                            }

                            currentMap[skillId] = existing.copy(
                                level = newLevel,
                                selectedPerkIds = updatedPerkSet
                            )
                            skills = skills.copy(skillsMap = currentMap)
                            if (!skillPoolStatus.isOverBudget) {
                                skillWarningMessage = null
                            }
                        },
                        onPerkToggle = { skillId, perkId ->
                            val currentMap = skills.skillsMap.toMutableMap()
                            val existing = skills.getSkillState(skillId)
                            val skillDef = SkillsRepository.getSkillById(skillId)
                            val perkSet = existing.selectedPerkIds.toMutableSet()
                            var preludePerkId = existing.preludePerkId

                            if (perkSet.contains(perkId)) {
                                perkSet.remove(perkId)
                                if (preludePerkId == perkId) {
                                    preludePerkId = perkSet.firstOrNull()
                                }
                                if (perkId.endsWith("5a")) {
                                    perkSet.remove(perkId.replace("5a", "10a"))
                                } else if (perkId.endsWith("5b")) {
                                    perkSet.remove(perkId.replace("5b", "10b"))
                                }
                            } else {
                                val isLevel10Perk = skillDef?.level10Perks?.any { it.id == perkId } == true
                                if (isLevel10Perk) {
                                    val basePerkId = if (perkId.endsWith("10a")) perkId.replace("10a", "5a")
                                    else if (perkId.endsWith("10b")) perkId.replace("10b", "5b")
                                    else ""
                                    val isBaseSelected = basePerkId.isBlank() || perkSet.contains(basePerkId)
                                    if (existing.level >= 10 && isBaseSelected) {
                                        perkSet.add(perkId)
                                    }
                                } else {
                                    if (existing.isPreludeSkill) {
                                        if (preludePerkId == null) {
                                            preludePerkId = perkId
                                        }
                                        perkSet.add(perkId)
                                    } else {
                                        val nonPreludePerks = perkSet.filter { it != preludePerkId }
                                        val maxAllowed = if (existing.level >= 10) 2 else 1
                                        if (nonPreludePerks.size >= maxAllowed) {
                                            val toRemove = nonPreludePerks.firstOrNull { !it.endsWith("10a") && !it.endsWith("10b") }
                                            if (toRemove != null) {
                                                perkSet.remove(toRemove)
                                                if (toRemove.endsWith("5a")) perkSet.remove(toRemove.replace("5a", "10a"))
                                                if (toRemove.endsWith("5b")) perkSet.remove(toRemove.replace("5b", "10b"))
                                            }
                                        }
                                        perkSet.add(perkId)
                                    }
                                }
                            }

                            currentMap[skillId] = existing.copy(
                                selectedPerkIds = perkSet,
                                preludePerkId = preludePerkId
                            )
                            skills = skills.copy(skillsMap = currentMap)
                            if (!skillPoolStatus.isOverBudget) {
                                skillWarningMessage = null
                            }
                        },
                        onBuyPerk = { _, _, _ -> },
                        onLevelUpPostCreation = { _, _ -> },
                        onSetPreludeSkill = { skillId ->
                            val currentMap = skills.skillsMap.toMutableMap()

                            // Unset Prelude from previous prelude skill and clean up prelude-only perks
                            for ((id, state) in currentMap) {
                                if (state.isPreludeSkill) {
                                    val skillDef = SkillsRepository.getSkillById(id)
                                    val updatedPerks = if (state.level < 5) {
                                        emptySet()
                                    } else {
                                        state.selectedPerkIds.filter { pId ->
                                            val perk = skillDef?.level5Perks?.find { it.id == pId }
                                            perk?.isPreludeOnly != true
                                        }.take(1).toSet()
                                    }

                                    currentMap[id] = state.copy(
                                        isPreludeSkill = false,
                                        preludePerkId = null,
                                        selectedPerkIds = updatedPerks
                                    )
                                }
                            }

                            val existing = skills.getSkillState(skillId)
                            val newIsPrelude = !existing.isPreludeSkill
                            if (newIsPrelude) {
                                val firstPerk = existing.selectedPerkIds.firstOrNull()
                                currentMap[skillId] = existing.copy(
                                    isPreludeSkill = true,
                                    isSelected = true,
                                    preludePerkId = firstPerk
                                )
                            } else {
                                currentMap[skillId] = existing.copy(
                                    isPreludeSkill = false,
                                    preludePerkId = null
                                )
                            }
                            skills = skills.copy(skillsMap = currentMap)
                            if (!skillPoolStatus.isOverBudget) {
                                skillWarningMessage = null
                            }
                        },
                        onSkillXpChange = { skillId, newXp ->
                            val currentMap = skills.skillsMap.toMutableMap()
                            val existing = skills.getSkillState(skillId)
                            currentMap[skillId] = existing.copy(xp = newXp)
                            skills = skills.copy(skillsMap = currentMap)
                        },
                        onGeneralXpChange = { _ -> },
                        onLearnSkill = { _, _ -> },
                        onScience5bTargetChange = { targetSkillId ->
                            val currentMap = skills.skillsMap.toMutableMap()
                            val existing = skills.getSkillState("science")
                            currentMap["science"] = existing.copy(science5bTargetSkillId = targetSkillId)
                            skills = skills.copy(skillsMap = currentMap)
                        },
                        pinnedSkillHeader = { /* Rendered above in pinned bar */ }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                if (canCancel) {
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                }

                if (selectedTabIndex < 2) {
                    Button(
                        onClick = { tryNavigateToTab(selectedTabIndex + 1) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (selectedTabIndex == 0) "Next: Attributes" else "Next: Skills")
                    }
                } else {
                    Button(
                        onClick = { submit() },
                        enabled = isImportMode || !skillPoolStatus.isOverBudget,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (isImportMode) "Finish & Import" else "Finish & Create")
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
