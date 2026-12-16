package com.janetseran.shroudedcompanion.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.janetseran.shroudedcompanion.data.model.CharacterAttributes
import com.janetseran.shroudedcompanion.data.model.CharacterBackground
import com.janetseran.shroudedcompanion.data.model.CharacterMoney
import com.janetseran.shroudedcompanion.data.model.CharacterProfile
import com.janetseran.shroudedcompanion.data.model.CharacterSkills
import com.janetseran.shroudedcompanion.data.model.CraftingProject
import com.janetseran.shroudedcompanion.data.model.InventoryItem
import com.janetseran.shroudedcompanion.data.model.MagicObject
import com.janetseran.shroudedcompanion.ui.components.AttributePointPoolCard
import com.janetseran.shroudedcompanion.ui.components.AttributesSection
import com.janetseran.shroudedcompanion.ui.components.BackgroundForm
import com.janetseran.shroudedcompanion.ui.components.CombatSection
import com.janetseran.shroudedcompanion.ui.components.CraftingSection
import com.janetseran.shroudedcompanion.ui.components.InventorySection
import com.janetseran.shroudedcompanion.ui.components.MagicSection
import com.janetseran.shroudedcompanion.ui.components.SkillsSection

@Composable
fun CharacterDetailScreen(
    character: CharacterProfile?,
    onSwitchCharacter: () -> Unit,
    onUpdateBackground: (CharacterBackground) -> Unit,
    onUpdateAttributes: (CharacterAttributes) -> Unit,
    onUpdateSkills: (CharacterSkills) -> Unit,
    onUpdateInventory: (List<InventoryItem>) -> Unit,
    onUpdateCraftingProjects: (List<CraftingProject>) -> Unit,
    onUpdateMagicObjects: (List<MagicObject>) -> Unit,
    onUpdateMoney: (CharacterMoney) -> Unit
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var isEditingBackgroundPostCreation by remember { mutableStateOf(false) }
    var isEditingBasePostCreation by remember { mutableStateOf(false) }
    var showCategoryDialogForInventory by remember { mutableStateOf(false) }
    var showCreateMagicDialog by remember { mutableStateOf(false) }

    if (character == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "No character selected",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(onClick = onSwitchCharacter) {
                Text("Select a Character")
            }
        }
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 2-Row Tab Layout for Finished Characters
            Column(modifier = Modifier.fillMaxWidth()) {
                // Row 1: Attributes (0), Skills (1), Background (2)
                val row1Index = if (selectedTabIndex in 0..2) selectedTabIndex else 0
                PrimaryTabRow(
                    selectedTabIndex = row1Index,
                    indicator = {
                        if (selectedTabIndex in 0..2) {
                            TabRowDefaults.PrimaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(row1Index)
                            )
                        }
                    },
                    divider = {}
                ) {
                    Tab(
                        selected = selectedTabIndex == 0,
                        onClick = { selectedTabIndex = 0 },
                        text = { Text("Attributes") }
                    )
                    Tab(
                        selected = selectedTabIndex == 1,
                        onClick = { selectedTabIndex = 1 },
                        text = { Text("Skills") }
                    )
                    Tab(
                        selected = selectedTabIndex == 2,
                        onClick = { selectedTabIndex = 2 },
                        text = { Text("Background") }
                    )
                }

                // Row 2: Combat (3), Inventory (4), Magic (5), Crafting (6)
                val row2Index = if (selectedTabIndex in 3..6) (selectedTabIndex - 3) else 0
                PrimaryTabRow(
                    selectedTabIndex = row2Index,
                    indicator = {
                        if (selectedTabIndex in 3..6) {
                            TabRowDefaults.PrimaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(row2Index)
                            )
                        }
                    },
                    divider = {}
                ) {
                    Tab(
                        selected = selectedTabIndex == 3,
                        onClick = { selectedTabIndex = 3 },
                        text = { Text("Combat") }
                    )
                    Tab(
                        selected = selectedTabIndex == 4,
                        onClick = { selectedTabIndex = 4 },
                        text = { Text("Inventory") }
                    )
                    Tab(
                        selected = selectedTabIndex == 5,
                        onClick = { selectedTabIndex = 5 },
                        text = { Text("Magic") }
                    )
                    Tab(
                        selected = selectedTabIndex == 6,
                        onClick = { selectedTabIndex = 6 },
                        text = { Text("Crafting") }
                    )
                }
            }

            // Pinned Header Area outside scrollable Column
            if (selectedTabIndex == 0 && isEditingBasePostCreation) {
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    AttributePointPoolCard(totalSpent = character.attributes.getTotalPointsSpent())
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                when (selectedTabIndex) {
                    0 -> {
                        AttributesSection(
                            attributes = character.attributes,
                            muscleScale = character.background.muscleComposition,
                            isCreationPhase = false,
                            isEditingBasePostCreation = isEditingBasePostCreation,
                            onRawLevelChange = { key, newRaw ->
                                val currentRawMap = character.attributes.rawLevels.toMutableMap()
                                currentRawMap[key] = newRaw
                                onUpdateAttributes(character.attributes.copy(rawLevels = currentRawMap))
                            },
                            onCurrentValueChange = { key, newCurrent ->
                                val currentMap = character.attributes.currentValues.toMutableMap()
                                currentMap[key] = newCurrent
                                onUpdateAttributes(character.attributes.copy(currentValues = currentMap))
                            },
                            pinnedPointHeader = { /* Rendered above in pinned bar */ }
                        )
                    }

                    1 -> {
                        SkillsSection(
                            characterSkills = character.skills,
                            characterAttributes = character.attributes,
                            characterBackground = character.background,
                            isCreationPhase = false,
                            onSkillSelectToggle = { _, _ -> },
                            onSkillLevelChange = { _, _ -> },
                            onPerkToggle = { _, _ -> },
                            onBuyPerk = { skillId, perkId, perkCostXp ->
                                val currentMap = character.skills.skillsMap.toMutableMap()
                                val existing = character.skills.getSkillState(skillId)

                                val fromSkillXp = minOf(existing.xp, perkCostXp)
                                val fromGeneralXp = perkCostXp - fromSkillXp

                                val updatedSkillXp = existing.xp - fromSkillXp
                                val updatedGeneralXp = (character.skills.generalXp - fromGeneralXp).coerceAtLeast(0)

                                val updatedPerks = existing.selectedPerkIds.toMutableSet().apply { add(perkId) }

                                currentMap[skillId] = existing.copy(
                                    selectedPerkIds = updatedPerks,
                                    xp = updatedSkillXp
                                )

                                onUpdateSkills(character.skills.copy(
                                    skillsMap = currentMap,
                                    generalXp = updatedGeneralXp
                                ))
                            },
                            onLevelUpPostCreation = { skillId, costXp ->
                                val currentMap = character.skills.skillsMap.toMutableMap()
                                val existing = character.skills.getSkillState(skillId)

                                val fromSkillXp = minOf(existing.xp, costXp)
                                val fromGeneralXp = costXp - fromSkillXp

                                val updatedSkillXp = existing.xp - fromSkillXp
                                val updatedGeneralXp = (character.skills.generalXp - fromGeneralXp).coerceAtLeast(0)

                                currentMap[skillId] = existing.copy(
                                    level = (existing.level + 1).coerceAtMost(10),
                                    xp = updatedSkillXp
                                )

                                onUpdateSkills(character.skills.copy(
                                    skillsMap = currentMap,
                                    generalXp = updatedGeneralXp
                                ))
                            },
                            onSetPreludeSkill = { _ -> },
                            onSkillXpChange = { skillId, newXp ->
                                val currentMap = character.skills.skillsMap.toMutableMap()
                                val existing = character.skills.getSkillState(skillId)
                                currentMap[skillId] = existing.copy(xp = newXp)
                                onUpdateSkills(character.skills.copy(skillsMap = currentMap))
                            },
                            onGeneralXpChange = { newGenXp ->
                                onUpdateSkills(character.skills.copy(generalXp = newGenXp))
                            },
                            onLearnSkill = { skillId, learnCostXp ->
                                val currentMap = character.skills.skillsMap.toMutableMap()
                                val existing = character.skills.getSkillState(skillId)

                                val updatedGeneralXp = (character.skills.generalXp - learnCostXp).coerceAtLeast(0)

                                currentMap[skillId] = existing.copy(
                                    isSelected = true,
                                    level = 1
                                )

                                onUpdateSkills(character.skills.copy(
                                    skillsMap = currentMap,
                                    generalXp = updatedGeneralXp
                                ))
                            },
                            onScience5bTargetChange = { targetSkillId ->
                                val currentMap = character.skills.skillsMap.toMutableMap()
                                val existing = character.skills.getSkillState("science")
                                currentMap["science"] = existing.copy(science5bTargetSkillId = targetSkillId)
                                onUpdateSkills(character.skills.copy(skillsMap = currentMap))
                            }
                        )
                    }

                    2 -> {
                        BackgroundForm(
                            background = character.background,
                            isCreationPhase = false,
                            isEditingPostCreation = isEditingBackgroundPostCreation,
                            onBackgroundChange = { newBg ->
                                onUpdateBackground(newBg)
                            },
                            onValidateMuscleScale = { candidateScale ->
                                character.attributes.isMuscleScaleValid(candidateScale)
                            }
                        )
                    }

                    3 -> {
                        CombatSection(
                            character = character,
                            onUpdateInventory = { newInv ->
                                onUpdateInventory(newInv)
                            },
                            onUpdateMagicObjects = { newMagicObjects ->
                                onUpdateMagicObjects(newMagicObjects)
                            }
                        )
                    }

                    4 -> {
                        InventorySection(
                            inventory = character.inventory,
                            money = character.money,
                            character = character,
                            onUpdateInventory = { newInv ->
                                onUpdateInventory(newInv)
                            },
                            onUpdateMoney = { newMoney ->
                                onUpdateMoney(newMoney)
                            },
                            onCreateCraftingProject = { newProject ->
                                val updatedProjects = character.craftingProjects + newProject
                                onUpdateCraftingProjects(updatedProjects)
                            },
                            showCategoryDialog = showCategoryDialogForInventory,
                            onCategoryDialogDismiss = {
                                showCategoryDialogForInventory = false
                            },
                            allMagicObjects = character.magicObjects,
                            onUpdateMagicObjects = { newMagicObjects ->
                                onUpdateMagicObjects(newMagicObjects)
                            }
                        )
                    }

                    5 -> {
                        MagicSection(
                            magicObjects = character.magicObjects,
                            characterSkills = character.skills,
                            characterAttributes = character.attributes,
                            characterBackground = character.background,
                            onUpdateMagicObjects = { newMagicObjects ->
                                onUpdateMagicObjects(newMagicObjects)
                            },
                            onCreateCraftingProject = { newProject ->
                                val updatedProjects = character.craftingProjects + newProject
                                onUpdateCraftingProjects(updatedProjects)
                            },
                            allInventory = character.inventory,
                            showCreateDialog = showCreateMagicDialog,
                            onDismissCreateDialog = {
                                showCreateMagicDialog = false
                            }
                        )
                    }

                    6 -> {
                        CraftingSection(
                            craftingProjects = character.craftingProjects,
                            onUpdateProjects = { newProjects ->
                                onUpdateCraftingProjects(newProjects)
                            },
                            onConvertToItem = { convertedItem, completedProject ->
                                val updatedInventory = character.inventory + convertedItem
                                val updatedProjects = character.craftingProjects.filter { it.id != completedProject.id }
                                onUpdateInventory(updatedInventory)
                                onUpdateCraftingProjects(updatedProjects)
                            },
                            onConvertToMagicObject = { convertedRune, completedProject ->
                                val updatedMagicObjects = character.magicObjects + convertedRune
                                val updatedProjects = character.craftingProjects.filter { it.id != completedProject.id }
                                onUpdateMagicObjects(updatedMagicObjects)
                                onUpdateCraftingProjects(updatedProjects)
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(48.dp))
            }
        }

        // Floating Action Buttons at Bottom Left
        when (selectedTabIndex) {
            0 -> { // Attributes
                FloatingActionButton(
                    onClick = {
                        if (isEditingBasePostCreation) {
                            if (character.attributes.getTotalPointsSpent() == 50) {
                                isEditingBasePostCreation = false
                            }
                        } else {
                            isEditingBasePostCreation = true
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Icon(
                        imageVector = if (isEditingBasePostCreation) Icons.Default.Lock else Icons.Default.Edit,
                        contentDescription = "Edit Attributes"
                    )
                }
            }

            2 -> { // Background
                FloatingActionButton(
                    onClick = {
                        isEditingBackgroundPostCreation = !isEditingBackgroundPostCreation
                    },
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Icon(
                        imageVector = if (isEditingBackgroundPostCreation) Icons.Default.Lock else Icons.Default.Edit,
                        contentDescription = "Edit Background Traits"
                    )
                }
            }

            4 -> { // Inventory
                FloatingActionButton(
                    onClick = {
                        showCategoryDialogForInventory = true
                    },
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add New Item"
                    )
                }
            }

            5 -> { // Magic
                FloatingActionButton(
                    onClick = {
                        showCreateMagicDialog = true
                    },
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add New Spell or Rune"
                    )
                }
            }
        }
    }
}
