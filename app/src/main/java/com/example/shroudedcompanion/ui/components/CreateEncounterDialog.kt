package com.example.shroudedcompanion.ui.components

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.shroudedcompanion.data.model.AnimalRules
import com.example.shroudedcompanion.data.model.ArmorType
import com.example.shroudedcompanion.data.model.AttributeKey
import com.example.shroudedcompanion.data.model.ChallengeRating
import com.example.shroudedcompanion.data.model.CharacterAttributes
import com.example.shroudedcompanion.data.model.CharacterSkillState
import com.example.shroudedcompanion.data.model.CharacterSkills
import com.example.shroudedcompanion.data.model.ConstructRules
import com.example.shroudedcompanion.data.model.EncounterBaselineType
import com.example.shroudedcompanion.data.model.EncounterProfile
import com.example.shroudedcompanion.data.model.InventoryItem
import com.example.shroudedcompanion.data.model.ItemCategory
import com.example.shroudedcompanion.data.model.MagicObject
import com.example.shroudedcompanion.data.model.MagicType
import com.example.shroudedcompanion.data.model.NpcRules
import com.example.shroudedcompanion.data.model.SkillCategory
import com.example.shroudedcompanion.data.model.SkillDifficultyModifiers
import com.example.shroudedcompanion.data.repository.ArmorRepository
import com.example.shroudedcompanion.data.repository.EncounterRepository
import com.example.shroudedcompanion.data.repository.SkillsRepository

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateEncounterDialog(
    gmInventory: List<InventoryItem>,
    gmMagicObjects: List<MagicObject>,
    onCreateEncounter: (EncounterProfile) -> Unit,
    onDismissRequest: () -> Unit
) {
    val context = LocalContext.current
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    // Baseline Tab States
    var name by remember { mutableStateOf("") }
    var isNameError by remember { mutableStateOf(false) }
    var baselineType by remember { mutableStateOf(EncounterBaselineType.PERSON) }
    var challengeRating by remember { mutableStateOf(ChallengeRating.STANDARD) }

    // Selected Traits map: traitId -> count
    var selectedTraitsMap by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }

    // Strongly-typed Traits List Resolution
    val availableTraits = remember(baselineType) {
        EncounterRepository.getTraitsForBaseline(baselineType)
    }

    val selectedTraitsList = remember(selectedTraitsMap, availableTraits) {
        selectedTraitsMap.entries.flatMap { (tId, count) ->
            val trait = availableTraits.find { it.id == tId }
            if (trait != null) List(count) { trait } else emptyList()
        }
    }

    // Size & Trait Helper States
    val sizeTrait = selectedTraitsList.find { it.isSize }
    val maxStrVal = sizeTrait?.maxStrength ?: 13
    val isZeroMaxStr = sizeTrait != null && sizeTrait.maxStrength == 0

    // Animal Rules Helper States
    val isAnimal = baselineType == EncounterBaselineType.ANIMAL
    val animalConfig = remember(challengeRating) { AnimalRules.getConfig(challengeRating) }
    val isMagicalBeast = isAnimal && selectedTraitsList.any { it.isMagicalBeast }

    // Construct Rules Helper States
    val isConstruct = baselineType == EncounterBaselineType.CONSTRUCT
    val constructExtraSlots = selectedTraitsList.sumOf { it.extraRuneSlots }
    val constructConfig = remember(challengeRating) { ConstructRules.getConfig(challengeRating) }
    val constructTotalRuneSlots = constructConfig.totalRuneSlots + constructExtraSlots

    // NPC Rules Helper States
    val isNpc = baselineType == EncounterBaselineType.PERSON
    val npcConfig = remember(challengeRating) { NpcRules.getConfig(challengeRating) }

    // Attribute Budgets for Animals
    val bodyBudget = if (isZeroMaxStr) animalConfig.bodyAttrPoints / 2 else animalConfig.bodyAttrPoints
    val mindBudget = animalConfig.mindAttrPoints
    val spiritBudget = animalConfig.spiritAttrPoints

    // Attribute Levels Map
    var attributesMap by remember {
        mutableStateOf(AttributeKey.entries.associateWith { if (it == AttributeKey.IGR) 10 else 1 })
    }

    // Skills Map & NPC Perks
    var skillLevelsMap by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var npcPerksMap by remember { mutableStateOf<Map<String, Set<String>>>(emptyMap()) }
    var selectedAnimalSkillIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var championLvl10Skills by remember { mutableStateOf<Set<String>>(emptySet()) }

    // Construct Rune Slots calculation
    val nonZeroConstructBodyCount = if (isConstruct) listOf(AttributeKey.STR, AttributeKey.AGI, AttributeKey.VIT).count { (attributesMap[it] ?: 0) > 0 } else 0
    val constructTrainedSkillCount = if (isConstruct) skillLevelsMap.values.count { it > 0 } else 0
    val totalConstructRuneSlotsUsed = nonZeroConstructBodyCount + constructTrainedSkillCount
    val emptyRuneSlots = if (isConstruct) maxOf(0, constructTotalRuneSlots - totalConstructRuneSlotsUsed) else 0

    // NPC Calculations
    val npcAttrSpent = if (isNpc) attributesMap.filterKeys { it != AttributeKey.IGR }.values.sum() else 0
    val npcSkillSpent = if (isNpc) {
        skillLevelsMap.entries.sumOf { (sId, lvl) ->
            val skillDef = SkillsRepository.getSkillById(sId)
            val effDiff = skillDef?.baseDifficulty?.toInt() ?: 1
            lvl * effDiff
        }
    } else 0
    val npcPerkSpent = if (isNpc) npcPerksMap.values.sumOf { it.size } else 0

    // Equipment Assignment States
    var selectedWeaponId by remember { mutableStateOf<String?>(null) }
    var selectedSoftArmorId by remember { mutableStateOf<String?>(null) }
    var selectedHardArmorId by remember { mutableStateOf<String?>(null) }
    var selectedRuneIds by remember { mutableStateOf<List<String>>(emptyList()) }

    // Elemental DR Pool Allocation State
    var allocatedElementalDr by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }

    val traitElementalDrPool = remember(selectedTraitsList) {
        selectedTraitsList.sumOf { it.elementalDrPoolPerRating * (challengeRating.ordinal + 1) }
    }

    // Equipment Filtering
    val availableWeapons = remember(gmInventory) {
        gmInventory.filter { it.category == ItemCategory.WEAPONS }
    }

    val availableSoftArmor = remember(gmInventory) {
        gmInventory.filter { it.category == ItemCategory.ARMOR_SHIELDS && it.armorType == ArmorType.SOFT }
    }

    val availableHardArmor = remember(gmInventory) {
        gmInventory.filter { it.category == ItemCategory.ARMOR_SHIELDS && it.armorType == ArmorType.HARD }
    }

    val availableRunes = remember(gmMagicObjects) {
        gmMagicObjects.filter { it.type == MagicType.RUNE }
    }

    val selectedSoftArmor = remember(selectedSoftArmorId, availableSoftArmor) {
        availableSoftArmor.find { it.id == selectedSoftArmorId }
    }
    val selectedHardArmor = remember(selectedHardArmorId, availableHardArmor) {
        availableHardArmor.find { it.id == selectedHardArmorId }
    }

    val softArmorStats = remember(selectedSoftArmor) {
        selectedSoftArmor?.let { s ->
            val traits = s.selectedTraitIds.mapNotNull { tId -> ArmorRepository.ALL_ARMOR_TRAITS.find { it.id == tId } }
            ArmorRepository.calculateArmorStats(s.armorType ?: ArmorType.SOFT, s.tier, traits)
        }
    }
    val hardArmorStats = remember(selectedHardArmor) {
        selectedHardArmor?.let { h ->
            val traits = h.selectedTraitIds.mapNotNull { tId -> ArmorRepository.ALL_ARMOR_TRAITS.find { it.id == tId } }
            ArmorRepository.calculateArmorStats(h.armorType ?: ArmorType.HARD, h.tier, traits)
        }
    }

    val armorElementalDrPool = (softArmorStats?.elementalDrPool ?: 0) + (hardArmorStats?.elementalDrPool ?: 0)
    val totalElementalDrPool = traitElementalDrPool + armorElementalDrPool
    val totalAllocatedElementalDr = allocatedElementalDr.values.sum()

    // Reset or sanitize attributes when baseline/traits change
    LaunchedEffect(baselineType, challengeRating, isZeroMaxStr, isMagicalBeast, maxStrVal) {
        if (isAnimal) {
            val updated = attributesMap.toMutableMap()
            updated[AttributeKey.STR] = if (isZeroMaxStr) 0 else minOf(maxStrVal, maxOf(1, updated[AttributeKey.STR] ?: 1))
            updated[AttributeKey.INT] = 1
            updated[AttributeKey.POW] = if (isMagicalBeast) 4 else 1
            updated[AttributeKey.IGR] = 10
            attributesMap = updated
        } else if (isConstruct) {
            val updated = attributesMap.toMutableMap()
            updated[AttributeKey.INT] = 0
            updated[AttributeKey.WIL] = 0
            updated[AttributeKey.CHA] = 0
            updated[AttributeKey.RES] = 0
            updated[AttributeKey.POW] = 0
            updated[AttributeKey.IGR] = constructConfig.igrLevel
            listOf(AttributeKey.STR, AttributeKey.AGI, AttributeKey.VIT).forEach { key ->
                if ((updated[key] ?: 0) > 0) {
                    updated[key] = constructConfig.fixedAttributeSkillLevel
                }
            }
            attributesMap = updated
        } else if (isNpc) {
            val updated = attributesMap.toMutableMap()
            updated[AttributeKey.IGR] = 10
            attributesMap = updated
        }
    }

    // Dropdown states for equipment selection
    var weaponDropdownExpanded by remember { mutableStateOf(false) }
    var softArmorDropdownExpanded by remember { mutableStateOf(false) }
    var hardArmorDropdownExpanded by remember { mutableStateOf(false) }

    val totalTraitPointsSpent = remember(selectedTraitsMap, availableTraits) {
        selectedTraitsMap.entries.sumOf { (tId, count) ->
            val cost = availableTraits.find { it.id == tId }?.cost ?: 1
            cost * count
        }
    }

    val traitBudget = challengeRating.defaultTraitPoints

    // Spent Attributes calculations for Animal
    val bodySpent = (attributesMap[AttributeKey.STR] ?: 0) + (attributesMap[AttributeKey.AGI] ?: 0) + (attributesMap[AttributeKey.VIT] ?: 0)
    val mindSpent = 1 + (attributesMap[AttributeKey.WIL] ?: 1)
    val spiritSpent = (attributesMap[AttributeKey.CHA] ?: 1) + (attributesMap[AttributeKey.RES] ?: 1)

    // Allowed Animal Skills
    val allowedAnimalSkills = remember(isMagicalBeast) {
        val baseList = AnimalRules.ALLOWED_ANIMAL_SKILL_IDS.mapNotNull { sId -> SkillsRepository.getSkillById(sId) }
        if (isMagicalBeast) {
            val nonSpellcraftMagic = SkillsRepository.ALL_SKILLS.filter {
                it.category == SkillCategory.MAGIC && it.id != "scresist"
            }
            (baseList + nonSpellcraftMagic).distinctBy { it.id }
        } else {
            baseList
        }
    }

    fun submitEncounter() {
        if (name.isBlank()) {
            isNameError = true
            selectedTabIndex = 0
            return
        }

        // Animal Validation
        if (isAnimal) {
            if (totalTraitPointsSpent > traitBudget) {
                Toast.makeText(context, "Spent trait points exceed budget ($totalTraitPointsSpent / $traitBudget)", Toast.LENGTH_LONG).show()
                selectedTabIndex = 0
                return
            }
            if (bodySpent != bodyBudget || mindSpent != mindBudget || spiritSpent != spiritBudget) {
                Toast.makeText(context, "Must spend all attribute points for Body, Mind, and Spirit categories!", Toast.LENGTH_LONG).show()
                selectedTabIndex = 1
                return
            }
            if (selectedAnimalSkillIds.size != animalConfig.skillCount) {
                Toast.makeText(context, "Must select exactly ${animalConfig.skillCount} trained skills!", Toast.LENGTH_LONG).show()
                selectedTabIndex = 2
                return
            }
        }

        // Construct Validation
        if (isConstruct) {
            if (totalTraitPointsSpent > traitBudget) {
                Toast.makeText(context, "Spent trait points exceed budget ($totalTraitPointsSpent / $traitBudget)", Toast.LENGTH_LONG).show()
                selectedTabIndex = 0
                return
            }
            if (totalConstructRuneSlotsUsed > constructTotalRuneSlots) {
                Toast.makeText(context, "Construct exceeds maximum rune slots budget ($totalConstructRuneSlotsUsed / $constructTotalRuneSlots)", Toast.LENGTH_LONG).show()
                selectedTabIndex = 1
                return
            }
            if (selectedRuneIds.size > emptyRuneSlots) {
                Toast.makeText(context, "Assigned runes exceed available empty rune slots (${selectedRuneIds.size} / $emptyRuneSlots)", Toast.LENGTH_LONG).show()
                selectedTabIndex = 3
                return
            }
        }

        // NPC Validation
        if (isNpc) {
            if (npcAttrSpent != npcConfig.attributePoints) {
                Toast.makeText(context, "Must spend all attribute points ($npcAttrSpent / ${npcConfig.attributePoints})", Toast.LENGTH_LONG).show()
                selectedTabIndex = 1
                return
            }
            if (npcSkillSpent != npcConfig.skillPoints) {
                Toast.makeText(context, "Must spend all skill points ($npcSkillSpent / ${npcConfig.skillPoints})", Toast.LENGTH_LONG).show()
                selectedTabIndex = 2
                return
            }
            if (npcPerkSpent != npcConfig.perkPoints) {
                Toast.makeText(context, "Must spend all perk points ($npcPerkSpent / ${npcConfig.perkPoints})", Toast.LENGTH_LONG).show()
                selectedTabIndex = 2
                return
            }
        }

        // Elemental DR Pool Validation
        if (totalElementalDrPool > 0 && totalAllocatedElementalDr != totalElementalDrPool) {
            Toast.makeText(context, "All $totalElementalDrPool Elemental DR pool points must be allocated before saving! (Currently: $totalAllocatedElementalDr)", Toast.LENGTH_LONG).show()
            selectedTabIndex = 3
            return
        }

        // Build selected trait IDs list
        val traitIdsList = mutableListOf<String>()
        selectedTraitsMap.forEach { (tId, count) ->
            repeat(count) { traitIdsList.add(tId) }
        }

        val rawAttrMap = attributesMap.toMutableMap()
        val currentAttrMap = attributesMap.toMutableMap()

        val charAttributes = CharacterAttributes(
            rawLevels = rawAttrMap,
            currentValues = currentAttrMap
        )

        val finalSkillsMap = mutableMapOf<String, CharacterSkillState>()

        if (isAnimal) {
            val unarmedLvl = if (challengeRating == ChallengeRating.CHAMPION) {
                if (championLvl10Skills.contains("unarmed")) 10 else 8
            } else animalConfig.fixedSkillLevel

            finalSkillsMap["unarmed"] = CharacterSkillState(
                skillId = "unarmed",
                isSelected = true,
                level = unarmedLvl
            )

            selectedAnimalSkillIds.forEach { sId ->
                val lvl = if (challengeRating == ChallengeRating.CHAMPION) {
                    if (championLvl10Skills.contains(sId)) 10 else 8
                } else animalConfig.fixedSkillLevel

                finalSkillsMap[sId] = CharacterSkillState(
                    skillId = sId,
                    isSelected = true,
                    level = lvl
                )
            }
        } else {
            skillLevelsMap.forEach { (sId, lvl) ->
                if (lvl > 0) {
                    val perks = if (isNpc) npcPerksMap[sId] ?: emptySet() else emptySet()
                    finalSkillsMap[sId] = CharacterSkillState(
                        skillId = sId,
                        isSelected = true,
                        level = lvl,
                        selectedPerkIds = perks
                    )
                }
            }
        }

        val charSkills = CharacterSkills(skillsMap = finalSkillsMap)

        val profile = EncounterProfile(
            name = name.trim(),
            baselineType = baselineType,
            challengeRating = challengeRating,
            selectedTraitIds = traitIdsList,
            attributes = charAttributes,
            skills = charSkills,
            assignedWeaponId = if (baselineType != EncounterBaselineType.ANIMAL) selectedWeaponId else null,
            assignedSoftArmorId = if (baselineType == EncounterBaselineType.PERSON) selectedSoftArmorId else null,
            assignedHardArmorId = if (baselineType == EncounterBaselineType.PERSON) selectedHardArmorId else null,
            assignedRuneIds = if (baselineType == EncounterBaselineType.CONSTRUCT) selectedRuneIds.take(emptyRuneSlots) else emptyList(),
            allocatedElementalDr = allocatedElementalDr
        )

        onCreateEncounter(profile)
    }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("New Encounter") },
                    navigationIcon = {
                        IconButton(onClick = onDismissRequest) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    },
                    actions = {
                        Button(
                            onClick = { submitEncounter() },
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Text("Create")
                        }
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                PrimaryTabRow(
                    selectedTabIndex = selectedTabIndex,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Tab(
                        selected = selectedTabIndex == 0,
                        onClick = { selectedTabIndex = 0 },
                        text = { Text("Baseline") }
                    )
                    Tab(
                        selected = selectedTabIndex == 1,
                        onClick = { selectedTabIndex = 1 },
                        text = { Text("Attributes") }
                    )
                    Tab(
                        selected = selectedTabIndex == 2,
                        onClick = { selectedTabIndex = 2 },
                        text = { Text("Skills") }
                    )
                    Tab(
                        selected = selectedTabIndex == 3,
                        onClick = { selectedTabIndex = 3 },
                        text = { Text("Equipment") }
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    when (selectedTabIndex) {
                        // TAB 0: BASELINE & TRAITS
                        0 -> {
                            OutlinedTextField(
                                value = name,
                                onValueChange = {
                                    name = it
                                    if (isNameError && it.isNotBlank()) isNameError = false
                                },
                                label = { Text("Encounter Name *") },
                                isError = isNameError,
                                supportingText = {
                                    if (isNameError) Text("Name is required", color = MaterialTheme.colorScheme.error)
                                },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Baseline Type Selector
                            Text(
                                text = "Baseline Type",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                EncounterBaselineType.entries.forEach { bType ->
                                    val isSelected = baselineType == bType
                                    Card(
                                        modifier = Modifier.clickable {
                                            baselineType = bType
                                            selectedTraitsMap = emptyMap()
                                        },
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSelected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.surfaceContainerHigh
                                        ),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = bType.displayName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Challenge Rating Selector
                            Text(
                                text = "Challenge Rating",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ChallengeRating.entries.forEach { cRating ->
                                    val isSelected = challengeRating == cRating
                                    Card(
                                        modifier = Modifier.clickable { challengeRating = cRating },
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSelected) MaterialTheme.colorScheme.secondary
                                            else MaterialTheme.colorScheme.surfaceContainerHigh
                                        ),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = cRating.displayName,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // TRAIT SELECTION (Only for Animals & Constructs)
                            if (baselineType != EncounterBaselineType.PERSON) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "${baselineType.displayName} Traits",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.weight(1f)
                                            )

                                            Text(
                                                text = "Points: $totalTraitPointsSpent / $traitBudget",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (totalTraitPointsSpent <= traitBudget) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.error
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))

                                        if (availableTraits.isEmpty()) {
                                            Text(
                                                text = "No specific traits configured for ${baselineType.displayName}.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.outline
                                            )
                                        } else {
                                            availableTraits.forEach { trait ->
                                                val count = selectedTraitsMap[trait.id] ?: 0

                                                Card(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = 4.dp),
                                                    colors = CardDefaults.cardColors(
                                                        containerColor = if (count > 0) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)
                                                        else MaterialTheme.colorScheme.surfaceContainer
                                                    )
                                                ) {
                                                    Column(modifier = Modifier.padding(10.dp)) {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Column(modifier = Modifier.weight(1f)) {
                                                                Text(
                                                                    text = "${trait.name} (${trait.cost} pt${if (trait.cost > 1) "s" else ""})",
                                                                    style = MaterialTheme.typography.bodyMedium,
                                                                    fontWeight = FontWeight.Bold
                                                                )
                                                                Text(
                                                                    text = trait.description,
                                                                    style = MaterialTheme.typography.bodySmall,
                                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                                )
                                                            }

                                                            if (trait.allowMultiple) {
                                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                                    IconButton(
                                                                        onClick = {
                                                                            val current = selectedTraitsMap[trait.id] ?: 0
                                                                            if (current > 0) {
                                                                                val updated = selectedTraitsMap.toMutableMap()
                                                                                if (current == 1) updated.remove(trait.id)
                                                                                else updated[trait.id] = current - 1
                                                                                selectedTraitsMap = updated
                                                                            }
                                                                        },
                                                                        enabled = count > 0,
                                                                        modifier = Modifier.size(28.dp)
                                                                    ) {
                                                                        Icon(Icons.Default.Remove, contentDescription = "Remove", modifier = Modifier.size(14.dp))
                                                                    }

                                                                    Text(
                                                                        text = "$count",
                                                                        style = MaterialTheme.typography.bodyMedium,
                                                                        fontWeight = FontWeight.Bold,
                                                                        modifier = Modifier.padding(horizontal = 6.dp)
                                                                    )

                                                                    IconButton(
                                                                        onClick = {
                                                                            val current = selectedTraitsMap[trait.id] ?: 0
                                                                            val updated = selectedTraitsMap.toMutableMap()
                                                                            updated[trait.id] = current + 1
                                                                            selectedTraitsMap = updated
                                                                        },
                                                                        enabled = totalTraitPointsSpent + trait.cost <= traitBudget,
                                                                        modifier = Modifier.size(28.dp)
                                                                    ) {
                                                                        Icon(Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(14.dp))
                                                                    }
                                                                }
                                                            } else {
                                                                Checkbox(
                                                                    checked = count > 0,
                                                                    onCheckedChange = { checked ->
                                                                        val updated = selectedTraitsMap.toMutableMap()
                                                                        if (checked) {
                                                                            if (totalTraitPointsSpent + trait.cost <= traitBudget) {
                                                                                if (trait.isSize) {
                                                                                    availableTraits.filter { it.isSize }.forEach { updated.remove(it.id) }
                                                                                }
                                                                                updated[trait.id] = 1
                                                                            }
                                                                        } else {
                                                                            updated.remove(trait.id)
                                                                        }
                                                                        selectedTraitsMap = updated
                                                                    }
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = "Person (NPC) Baseline",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "NPCs use character equipment and standard attribute/skill allocations without creature traits.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        // TAB 1: ATTRIBUTES
                        1 -> {
                            if (isAnimal) {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("Animal Attribute Category Point Budgets", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Body (STR, AGI, VIT): $bodySpent / $bodyBudget pts", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = if (bodySpent == bodyBudget) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                                        Text("Mind (WIL; INT fixed at 1): $mindSpent / $mindBudget pts", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = if (mindSpent == mindBudget) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                                        Text("Spirit (CHA, RES): $spiritSpent / $spiritBudget pts", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = if (spiritSpent == spiritBudget) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                                    }
                                }
                            } else if (isConstruct) {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("Construct Rune Slots (Attributes & Skills)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("• Total Rune Slots Budget: $constructTotalRuneSlots", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                        Text("• Used Slots (Active Body Attrs + Skills): $totalConstructRuneSlotsUsed / $constructTotalRuneSlots", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = if (totalConstructRuneSlotsUsed <= constructTotalRuneSlots) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                                        Text("• Available Empty Rune Slots for Runes: $emptyRuneSlots", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
                                        Text("• Non-zero Body Attributes & Skills receive fixed level ${constructConfig.fixedAttributeSkillLevel}.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                                    }
                                }
                            } else if (isNpc) {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("NPC Attribute Point Allocation", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Spent Points: $npcAttrSpent / ${npcConfig.attributePoints} pts", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = if (npcAttrSpent == npcConfig.attributePoints) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                                        Text("Max Attribute Level: ${npcConfig.maxAttributeLevel} (No point penalty above 10)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                                    }
                                }
                            }

                            Text(
                                text = "Encounter Attributes",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            AttributeKey.entries.filter { it != AttributeKey.IGR }.forEach { key ->
                                if (isConstruct) {
                                    val isBody = key == AttributeKey.STR || key == AttributeKey.AGI || key == AttributeKey.VIT
                                    val curLvl = attributesMap[key] ?: 0
                                    val isActive = curLvl > 0

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${key.fullName} (${key.shorthand})",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (isBody) {
                                                Text(
                                                    text = if (isActive) "Active (Level ${constructConfig.fixedAttributeSkillLevel}) - Uses 1 Slot" else "0 (Disabled)",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                                )
                                            } else {
                                                Text(
                                                    text = "Fixed at 0 for Constructs",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.outline
                                                )
                                            }
                                        }

                                        if (isBody) {
                                            Checkbox(
                                                checked = isActive,
                                                onCheckedChange = { checked ->
                                                    if (checked) {
                                                        if (totalConstructRuneSlotsUsed < constructTotalRuneSlots) {
                                                            val updated = attributesMap.toMutableMap()
                                                            updated[key] = constructConfig.fixedAttributeSkillLevel
                                                            attributesMap = updated
                                                        } else {
                                                            Toast.makeText(context, "No rune slots available!", Toast.LENGTH_SHORT).show()
                                                        }
                                                    } else {
                                                        val updated = attributesMap.toMutableMap()
                                                        updated[key] = 0
                                                        attributesMap = updated
                                                    }
                                                }
                                            )
                                        }
                                    }
                                    HorizontalDivider()
                                } else {
                                    val curLvl = attributesMap[key] ?: (if (key == AttributeKey.STR && isZeroMaxStr) 0 else 1)

                                    val isFixedKey = isAnimal && (
                                        key == AttributeKey.INT ||
                                        key == AttributeKey.POW ||
                                        (key == AttributeKey.STR && isZeroMaxStr)
                                    )

                                    val minLvl = if (isAnimal && key == AttributeKey.STR && isZeroMaxStr) 0 else 1
                                    val maxLvl = if (key == AttributeKey.STR && isAnimal) maxStrVal else if (isNpc) npcConfig.maxAttributeLevel else 13

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${key.fullName} (${key.shorthand})",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (isFixedKey) {
                                                Text(
                                                    text = when (key) {
                                                        AttributeKey.STR -> "Fixed at 0 (Swarm)"
                                                        AttributeKey.POW if isMagicalBeast -> "Fixed at 4 (Magical)"
                                                        else -> "Fixed at 1 for Animals"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.outline
                                                )
                                            }
                                        }

                                        IconButton(
                                            onClick = {
                                                if (curLvl > minLvl && !isFixedKey) {
                                                    val updated = attributesMap.toMutableMap()
                                                    updated[key] = curLvl - 1
                                                    attributesMap = updated
                                                }
                                            },
                                            enabled = curLvl > minLvl && !isFixedKey,
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                                        }

                                        Text(
                                            text = "$curLvl",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 12.dp)
                                        )

                                        IconButton(
                                            onClick = {
                                                if (curLvl < maxLvl && !isFixedKey) {
                                                    val updated = attributesMap.toMutableMap()
                                                    updated[key] = curLvl + 1
                                                    attributesMap = updated
                                                }
                                            },
                                            enabled = curLvl < maxLvl && !isFixedKey,
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                                        }
                                    }
                                    HorizontalDivider()
                                }
                            }
                        }

                        // TAB 2: SKILLS
                        2 -> {
                            if (isAnimal) {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("Animal Skill Selection Rules", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("• Unarmed is ALWAYS trained automatically at fixed level.", style = MaterialTheme.typography.bodySmall)
                                        Text("• Select exactly ${animalConfig.skillCount} trained skills (${selectedAnimalSkillIds.size} / ${animalConfig.skillCount} selected).", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = if (selectedAnimalSkillIds.size == animalConfig.skillCount) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                                        if (challengeRating == ChallengeRating.CHAMPION) {
                                            Text("• Champion Rating: Select which 2 skills are Level 10 (remaining 3 will be Level 8).", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                                        } else {
                                            Text("• All trained skills will be Level ${animalConfig.fixedSkillLevel}.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                                        }
                                    }
                                }

                                // Always Trained Unarmed Card
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
                                ) {
                                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Unarmed Skill (Always Trained)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            Text("Fixed Level: ${if (challengeRating == ChallengeRating.CHAMPION) "8 or 10" else animalConfig.fixedSkillLevel}", style = MaterialTheme.typography.bodySmall)
                                        }
                                        if (challengeRating == ChallengeRating.CHAMPION) {
                                            FilterChip(
                                                selected = championLvl10Skills.contains("unarmed"),
                                                onClick = {
                                                    championLvl10Skills = if (championLvl10Skills.contains("unarmed")) {
                                                        championLvl10Skills - "unarmed"
                                                    } else {
                                                        if (championLvl10Skills.size < 2) championLvl10Skills + "unarmed" else championLvl10Skills
                                                    }
                                                },
                                                label = { Text(if (championLvl10Skills.contains("unarmed")) "Level 10" else "Level 8") }
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = "Select Animal Trained Skills (${selectedAnimalSkillIds.size} / ${animalConfig.skillCount})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                allowedAnimalSkills.forEach { skill ->
                                    val isSelected = selectedAnimalSkillIds.contains(skill.id)

                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .clickable {
                                                selectedAnimalSkillIds = if (isSelected) {
                                                    selectedAnimalSkillIds - skill.id
                                                } else {
                                                    if (selectedAnimalSkillIds.size < animalConfig.skillCount) {
                                                        selectedAnimalSkillIds + skill.id
                                                    } else selectedAnimalSkillIds
                                                }
                                            },
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSelected) MaterialTheme.colorScheme.tertiaryContainer
                                            else MaterialTheme.colorScheme.surfaceContainer
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(text = skill.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                                Text(text = skill.category.displayName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                            }

                                            if (isSelected && challengeRating == ChallengeRating.CHAMPION) {
                                                val isLvl10 = championLvl10Skills.contains(skill.id)
                                                FilterChip(
                                                    selected = isLvl10,
                                                    onClick = {
                                                        championLvl10Skills = if (isLvl10) {
                                                            championLvl10Skills - skill.id
                                                        } else {
                                                            if (championLvl10Skills.size < 2) championLvl10Skills + skill.id else championLvl10Skills
                                                        }
                                                    },
                                                    label = { Text(if (isLvl10) "Level 10" else "Level 8") },
                                                    modifier = Modifier.padding(end = 8.dp)
                                                )
                                            }

                                            Checkbox(
                                                checked = isSelected,
                                                onCheckedChange = { checked ->
                                                    selectedAnimalSkillIds = if (checked) {
                                                        if (selectedAnimalSkillIds.size < animalConfig.skillCount) {
                                                            selectedAnimalSkillIds + skill.id
                                                        } else selectedAnimalSkillIds
                                                    } else {
                                                        selectedAnimalSkillIds - skill.id
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                            } else if (isConstruct) {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("Construct Trained Skills (Fixed Level ${constructConfig.fixedAttributeSkillLevel})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("• Slots Used (Body Attrs + Skills): $totalConstructRuneSlotsUsed / $constructTotalRuneSlots", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = if (totalConstructRuneSlotsUsed <= constructTotalRuneSlots) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                                        Text("• Remaining Empty Rune Slots: $emptyRuneSlots", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
                                    }
                                }

                                Text(
                                    text = "Select Construct Trained Skills",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                SkillsRepository.ALL_SKILLS.forEach { skill ->
                                    val isTrained = (skillLevelsMap[skill.id] ?: 0) > 0

                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .clickable {
                                                val updated = skillLevelsMap.toMutableMap()
                                                if (isTrained) {
                                                    updated.remove(skill.id)
                                                } else {
                                                    if (totalConstructRuneSlotsUsed < constructTotalRuneSlots) {
                                                        updated[skill.id] = constructConfig.fixedAttributeSkillLevel
                                                    } else {
                                                        Toast.makeText(context, "No rune slots available!", Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                                skillLevelsMap = updated
                                            },
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isTrained) MaterialTheme.colorScheme.tertiaryContainer
                                            else MaterialTheme.colorScheme.surfaceContainer
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(text = skill.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                                Text(
                                                    text = if (isTrained) "Trained (Level ${constructConfig.fixedAttributeSkillLevel})" else skill.category.displayName,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (isTrained) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                                                )
                                            }

                                            Checkbox(
                                                checked = isTrained,
                                                onCheckedChange = { checked ->
                                                    val updated = skillLevelsMap.toMutableMap()
                                                    if (checked) {
                                                        if (totalConstructRuneSlotsUsed < constructTotalRuneSlots) {
                                                            updated[skill.id] = constructConfig.fixedAttributeSkillLevel
                                                        } else {
                                                            Toast.makeText(context, "No rune slots available!", Toast.LENGTH_SHORT).show()
                                                        }
                                                    } else {
                                                        updated.remove(skill.id)
                                                    }
                                                    skillLevelsMap = updated
                                                }
                                            )
                                        }
                                    }
                                }
                            } else {
                                // NPC SKILLS & PERKS
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("NPC Skills & Perks Budgets", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Skill Points Spent: $npcSkillSpent / ${npcConfig.skillPoints} pts", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = if (npcSkillSpent == npcConfig.skillPoints) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                                        Text("Perk Points Spent: $npcPerkSpent / ${npcConfig.perkPoints} pts", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = if (npcPerkSpent == npcConfig.perkPoints) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                                        Text("Max Skill Level: ${npcConfig.maxSkillLevel} (Difficulty multipliers apply)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                                    }
                                }

                                Text(
                                    text = "NPC Skills Allocation",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(12.dp))

                                SkillsRepository.ALL_SKILLS.forEach { skill ->
                                    val curLvl = skillLevelsMap[skill.id] ?: 0
                                    val selectedPerks = npcPerksMap[skill.id] ?: emptySet()
                                    val effDiff = skill.baseDifficulty.toInt()

                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (curLvl > 0) MaterialTheme.colorScheme.surfaceContainerHigh
                                            else MaterialTheme.colorScheme.surfaceContainer
                                        )
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = skill.name,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = "${skill.category.displayName} (${skill.difficultyDisplay}, ×$effDiff pts/lvl)",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.secondary
                                                    )
                                                }

                                                IconButton(
                                                    onClick = {
                                                        if (curLvl > 0) {
                                                            val updatedMap = skillLevelsMap.toMutableMap()
                                                            if (curLvl == 1) {
                                                                updatedMap.remove(skill.id)
                                                                val updatedPerks = npcPerksMap.toMutableMap()
                                                                updatedPerks.remove(skill.id)
                                                                npcPerksMap = updatedPerks
                                                            } else {
                                                                updatedMap[skill.id] = curLvl - 1
                                                            }
                                                            skillLevelsMap = updatedMap
                                                        }
                                                    },
                                                    enabled = curLvl > 0,
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(14.dp))
                                                }

                                                Text(
                                                    text = "$curLvl",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 8.dp)
                                                )

                                                IconButton(
                                                    onClick = {
                                                        if (curLvl < npcConfig.maxSkillLevel) {
                                                            val updatedMap = skillLevelsMap.toMutableMap()
                                                            updatedMap[skill.id] = curLvl + 1
                                                            skillLevelsMap = updatedMap
                                                        }
                                                    },
                                                    enabled = curLvl < npcConfig.maxSkillLevel,
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(14.dp))
                                                }
                                            }

                                            // PERKS SELECTION FOR TRAINED NPC SKILLS
                                            if (curLvl > 0) {
                                                val l5Perks = skill.level5Perks
                                                val l10Perks = skill.level10Perks

                                                if (l5Perks.isNotEmpty() || l10Perks.isNotEmpty()) {
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    HorizontalDivider()
                                                    Spacer(modifier = Modifier.height(6.dp))

                                                    Text("NPC Perks (1 Perk Pt each):", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)

                                                    FlowRow(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(top = 4.dp),
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        l5Perks.forEachIndexed { idx, perk ->
                                                            val isChecked = selectedPerks.contains(perk.id)
                                                            val assocL10Perk = l10Perks.getOrNull(idx)

                                                            FilterChip(
                                                                selected = isChecked,
                                                                onClick = {
                                                                    val updatedPerks = selectedPerks.toMutableSet()
                                                                    if (isChecked) {
                                                                        updatedPerks.remove(perk.id)
                                                                        assocL10Perk?.let { updatedPerks.remove(it.id) }
                                                                    } else {
                                                                        if (npcPerkSpent < npcConfig.perkPoints) {
                                                                            updatedPerks.add(perk.id)
                                                                        } else {
                                                                            Toast.makeText(context, "No perk points remaining!", Toast.LENGTH_SHORT).show()
                                                                        }
                                                                    }
                                                                    val mainPerkMap = npcPerksMap.toMutableMap()
                                                                    if (updatedPerks.isEmpty()) mainPerkMap.remove(skill.id)
                                                                    else mainPerkMap[skill.id] = updatedPerks
                                                                    npcPerksMap = mainPerkMap
                                                                },
                                                                label = { Text("Lvl 5: ${perk.name}") }
                                                            )
                                                        }

                                                        l10Perks.forEachIndexed { idx, perk ->
                                                            val assocL5Perk = l5Perks.getOrNull(idx)
                                                            val isL5Checked = assocL5Perk != null && selectedPerks.contains(assocL5Perk.id)
                                                            val isChecked = selectedPerks.contains(perk.id)

                                                            FilterChip(
                                                                selected = isChecked,
                                                                enabled = isL5Checked,
                                                                onClick = {
                                                                    val updatedPerks = selectedPerks.toMutableSet()
                                                                    if (isChecked) {
                                                                        updatedPerks.remove(perk.id)
                                                                    } else {
                                                                        if (npcPerkSpent < npcConfig.perkPoints) {
                                                                            updatedPerks.add(perk.id)
                                                                        } else {
                                                                            Toast.makeText(context, "No perk points remaining!", Toast.LENGTH_SHORT).show()
                                                                        }
                                                                    }
                                                                    val mainPerkMap = npcPerksMap.toMutableMap()
                                                                    if (updatedPerks.isEmpty()) mainPerkMap.remove(skill.id)
                                                                    else mainPerkMap[skill.id] = updatedPerks
                                                                    npcPerksMap = mainPerkMap
                                                                },
                                                                label = { Text("Lvl 10: ${perk.name}") }
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // TAB 3: EQUIPMENT / RUNES & ELEMENTAL DR POOL
                        3 -> {
                            // ELEMENTAL DR POOL ALLOCATION (If traits or armor grant elemental DR pool)
                            if (totalElementalDrPool > 0) {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "Allocate Elemental DR Pool",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = "$totalAllocatedElementalDr / $totalElementalDrPool",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (totalAllocatedElementalDr == totalElementalDrPool) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Distribute elemental damage reduction points across elements.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))

                                        val elementTypes = listOf(
                                            "fire" to "Fire DR",
                                            "ice" to "Ice DR",
                                            "electric" to "Electric DR",
                                            "light" to "Light DR",
                                            "shadow" to "Shadow DR"
                                        )

                                        elementTypes.forEach { (elemKey, label) ->
                                            val currentAllocated = allocatedElementalDr[elemKey] ?: 0
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.weight(1f)
                                                )

                                                IconButton(
                                                    onClick = {
                                                        if (currentAllocated > 0) {
                                                            val updated = allocatedElementalDr.toMutableMap()
                                                            if (currentAllocated == 1) updated.remove(elemKey)
                                                            else updated[elemKey] = currentAllocated - 1
                                                            allocatedElementalDr = updated
                                                        }
                                                    },
                                                    enabled = currentAllocated > 0,
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(14.dp))
                                                }

                                                Text(
                                                    text = "$currentAllocated",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 8.dp)
                                                )

                                                IconButton(
                                                    onClick = {
                                                        if (totalAllocatedElementalDr < totalElementalDrPool) {
                                                            val updated = allocatedElementalDr.toMutableMap()
                                                            updated[elemKey] = currentAllocated + 1
                                                            allocatedElementalDr = updated
                                                        }
                                                    },
                                                    enabled = totalAllocatedElementalDr < totalElementalDrPool,
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(14.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (baselineType == EncounterBaselineType.ANIMAL) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = "Animal Equipment Notice",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Animals cannot be assigned items or equipment. They use default Unarmed attacks and creature traits.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else {
                                // WEAPON SELECTION (Max 1)
                                Text(
                                    text = "Assigned Weapon (Max 1)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(6.dp))

                                ExposedDropdownMenuBox(
                                    expanded = weaponDropdownExpanded,
                                    onExpandedChange = { weaponDropdownExpanded = !weaponDropdownExpanded }
                                ) {
                                    val selectedWeapon = availableWeapons.find { it.id == selectedWeaponId }
                                    OutlinedTextField(
                                        value = selectedWeapon?.name ?: "None (Unarmed Attack)",
                                        onValueChange = {},
                                        readOnly = true,
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = weaponDropdownExpanded) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .menuAnchor()
                                    )
                                    ExposedDropdownMenu(
                                        expanded = weaponDropdownExpanded,
                                        onDismissRequest = { weaponDropdownExpanded = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("None (Unarmed Attack)") },
                                            onClick = {
                                                selectedWeaponId = null
                                                weaponDropdownExpanded = false
                                            }
                                        )
                                        availableWeapons.forEach { wItem ->
                                            DropdownMenuItem(
                                                text = { Text("${wItem.name} (${wItem.tier.displayName})") },
                                                onClick = {
                                                    selectedWeaponId = wItem.id
                                                    weaponDropdownExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // PERSON (NPC) ARMOR SELECTION
                                if (baselineType == EncounterBaselineType.PERSON) {
                                    Text(
                                        text = "Assigned Soft Armor (Max 1)",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))

                                    ExposedDropdownMenuBox(
                                        expanded = softArmorDropdownExpanded,
                                        onExpandedChange = { softArmorDropdownExpanded = !softArmorDropdownExpanded }
                                    ) {
                                        val selectedSoft = availableSoftArmor.find { it.id == selectedSoftArmorId }
                                        OutlinedTextField(
                                            value = selectedSoft?.name ?: "None",
                                            onValueChange = {},
                                            readOnly = true,
                                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = softArmorDropdownExpanded) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .menuAnchor()
                                        )
                                        ExposedDropdownMenu(
                                            expanded = softArmorDropdownExpanded,
                                            onDismissRequest = { softArmorDropdownExpanded = false }
                                        ) {
                                            DropdownMenuItem(
                                                text = { Text("None") },
                                                onClick = {
                                                    selectedSoftArmorId = null
                                                    softArmorDropdownExpanded = false
                                                }
                                            )
                                            availableSoftArmor.forEach { sItem ->
                                                DropdownMenuItem(
                                                    text = { Text("${sItem.name} (${sItem.tier.displayName})") },
                                                    onClick = {
                                                        selectedSoftArmorId = sItem.id
                                                        softArmorDropdownExpanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    Text(
                                        text = "Assigned Hard Armor (Max 1)",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))

                                    ExposedDropdownMenuBox(
                                        expanded = hardArmorDropdownExpanded,
                                        onExpandedChange = { hardArmorDropdownExpanded = !hardArmorDropdownExpanded }
                                    ) {
                                        val selectedHard = availableHardArmor.find { it.id == selectedHardArmorId }
                                        OutlinedTextField(
                                            value = selectedHard?.name ?: "None",
                                            onValueChange = {},
                                            readOnly = true,
                                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = hardArmorDropdownExpanded) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .menuAnchor()
                                        )
                                        ExposedDropdownMenu(
                                            expanded = hardArmorDropdownExpanded,
                                            onDismissRequest = { hardArmorDropdownExpanded = false }
                                        ) {
                                            DropdownMenuItem(
                                                text = { Text("None") },
                                                onClick = {
                                                    selectedHardArmorId = null
                                                    hardArmorDropdownExpanded = false
                                                }
                                            )
                                            availableHardArmor.forEach { hItem ->
                                                DropdownMenuItem(
                                                    text = { Text("${hItem.name} (${hItem.tier.displayName})") },
                                                    onClick = {
                                                        selectedHardArmorId = hItem.id
                                                        hardArmorDropdownExpanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }

                                // CONSTRUCT RUNES SELECTION
                                if (baselineType == EncounterBaselineType.CONSTRUCT) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "Inscribed Construct Runes (Equipped: ${selectedRuneIds.size} / $emptyRuneSlots Available Rune Slots)",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))

                                    if (emptyRuneSlots == 0) {
                                        Text(
                                            text = "No empty rune slots available. Leave Body attributes or skills unassigned to create rune slots.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.error,
                                            fontWeight = FontWeight.Bold
                                        )
                                    } else if (availableRunes.isEmpty()) {
                                        Text(
                                            text = "No GM-created runes available in magic library.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    } else {
                                        availableRunes.forEach { rune ->
                                            val isAssigned = selectedRuneIds.contains(rune.id)

                                            Card(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 4.dp),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = if (isAssigned) MaterialTheme.colorScheme.tertiaryContainer
                                                    else MaterialTheme.colorScheme.surfaceContainer
                                                )
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(10.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(text = rune.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                                        Text(text = "SV: ${rune.sv} | MP: ${rune.mpCost} MP", style = MaterialTheme.typography.bodySmall)
                                                    }

                                                    Checkbox(
                                                        checked = isAssigned,
                                                        onCheckedChange = { checked ->
                                                            if (checked) {
                                                                if (selectedRuneIds.size < emptyRuneSlots) {
                                                                    selectedRuneIds = (selectedRuneIds + rune.id).distinct()
                                                                } else {
                                                                    Toast.makeText(context, "No available empty rune slots remaining!", Toast.LENGTH_SHORT).show()
                                                                }
                                                            } else {
                                                                selectedRuneIds = selectedRuneIds.filter { it != rune.id }
                                                            }
                                                        }
                                                    )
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
        }
    }
}
