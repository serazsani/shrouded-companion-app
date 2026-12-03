package com.example.shroudedcompanion.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.shroudedcompanion.data.model.ArmorTrait
import com.example.shroudedcompanion.data.model.ArmorTraitCategory
import com.example.shroudedcompanion.data.model.ArmorType
import com.example.shroudedcompanion.data.model.BatterySize
import com.example.shroudedcompanion.data.model.BatteryTrait
import com.example.shroudedcompanion.data.model.CraftingProject
import com.example.shroudedcompanion.data.model.CraftingProjectType
import com.example.shroudedcompanion.data.model.DamageReduction
import com.example.shroudedcompanion.data.model.InventoryItem
import com.example.shroudedcompanion.data.model.ItemCategory
import com.example.shroudedcompanion.data.model.ItemTier
import com.example.shroudedcompanion.data.model.ShieldSize
import com.example.shroudedcompanion.data.model.ShieldTrait
import com.example.shroudedcompanion.data.model.SkillCategory
import com.example.shroudedcompanion.data.model.ToolSize
import com.example.shroudedcompanion.data.model.ToolTrait
import com.example.shroudedcompanion.data.model.WeaponDamageType
import com.example.shroudedcompanion.data.model.WeaponSize
import com.example.shroudedcompanion.data.model.WeaponTrait
import com.example.shroudedcompanion.data.model.WeaponTraitCategory
import com.example.shroudedcompanion.data.model.WeaponType
import com.example.shroudedcompanion.data.repository.AccessoryRepository
import com.example.shroudedcompanion.data.repository.ArmorRepository
import com.example.shroudedcompanion.data.repository.BatteryRepository
import com.example.shroudedcompanion.data.repository.SkillsRepository
import com.example.shroudedcompanion.data.repository.ToolRepository
import com.example.shroudedcompanion.data.repository.WeaponsRepository

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateItemFullScreenDialog(
    category: ItemCategory,
    onCreateItem: (InventoryItem) -> Unit,
    onCreateProject: (CraftingProject) -> Unit,
    onDismissRequest: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var weightText by remember { mutableStateOf("1") }
    var valueText by remember { mutableStateOf("10") }
    var capacityText by remember { mutableStateOf("100") }
    var binding by remember { mutableStateOf("") }
    var toolProperties by remember { mutableStateOf("") }
    var spellIdText by remember { mutableStateOf("") }

    // Weapon-specific States
    var weaponType by remember { mutableStateOf(WeaponType.MELEE) }
    var weaponSize by remember { mutableStateOf(WeaponSize.ONE_HANDED) }
    var weaponDamageType by remember { mutableStateOf<WeaponDamageType?>(WeaponDamageType.SLASHING) }
    var selectedTier by remember { mutableStateOf(ItemTier.BASIC) }
    var selectedWeaponTraits by remember { mutableStateOf<List<WeaponTrait>>(emptyList()) }

    // Armor & Shield States
    var isShieldChoice by remember { mutableStateOf(false) } // false = Armor, true = Shield
    var armorType by remember { mutableStateOf(ArmorType.SOFT) }
    var shieldSize by remember { mutableStateOf(ShieldSize.MEDIUM) }
    var selectedArmorTraits by remember { mutableStateOf<List<ArmorTrait>>(emptyList()) }
    var selectedShieldTraits by remember { mutableStateOf<List<ShieldTrait>>(emptyList()) }

    // Battery States
    var selectedBatterySize by remember { mutableStateOf(BatterySize.SMALL) }
    var selectedBatteryTrait by remember { mutableStateOf<BatteryTrait?>(null) }

    // Tool States
    var selectedToolSize by remember { mutableStateOf(ToolSize.PORTABLE) }
    var selectedToolTraits by remember { mutableStateOf<List<ToolTrait>>(emptyList()) }
    val nonCombatNonMagicSkills = remember {
        SkillsRepository.ALL_SKILLS.filter { it.category != SkillCategory.COMBAT && it.category != SkillCategory.MAGIC }
    }
    var selectedToolSkillIds by remember {
        mutableStateOf<List<String>>(if (nonCombatNonMagicSkills.isNotEmpty()) listOf(nonCombatNonMagicSkills.first().id) else emptyList())
    }

    // Elemental DR Point Allocations (for Soft Armor / Shields)
    var drFire by remember { mutableIntStateOf(0) }
    var drIce by remember { mutableIntStateOf(0) }
    var drElectric by remember { mutableIntStateOf(0) }
    var drLight by remember { mutableIntStateOf(0) }
    var drShadow by remember { mutableIntStateOf(0) }

    var isNameError by remember { mutableStateOf(false) }

    // Auto-generated Battery Name
    val autoBatteryName = remember(selectedTier, selectedBatterySize, selectedBatteryTrait) {
        buildString {
            append(selectedTier.displayName)
            append(" ")
            append(selectedBatterySize.displayName)
            if (selectedBatteryTrait != null) {
                append(" ")
                append(selectedBatteryTrait!!.name)
            }
            append(" Battery")
        }
    }

    // Allowed sizes based on weapon type
    val allowedSizesForType = remember(weaponType) {
        when (weaponType) {
            WeaponType.UNARMED, WeaponType.DART_GUN -> listOf(WeaponSize.ONE_HANDED)
            WeaponType.BOW -> listOf(WeaponSize.TWO_HANDED, WeaponSize.HEAVY)
            else -> listOf(WeaponSize.ONE_HANDED, WeaponSize.TWO_HANDED, WeaponSize.HEAVY)
        }
    }

    val physicalDamageTypes = remember {
        listOf(
            WeaponDamageType.BLUDGEONING,
            WeaponDamageType.PIERCING,
            WeaponDamageType.SLASHING
        )
    }

    if (!allowedSizesForType.contains(weaponSize)) {
        weaponSize = allowedSizesForType.first()
    }

    // Calculations
    val calculatedWeaponStats = remember(weaponType, weaponSize, weaponDamageType, selectedTier, selectedWeaponTraits) {
        if (category == ItemCategory.WEAPONS) {
            WeaponsRepository.calculateWeaponStats(
                type = weaponType,
                size = weaponSize,
                damageType = if (weaponType == WeaponType.MELEE) weaponDamageType else null,
                tier = selectedTier,
                selectedTraits = selectedWeaponTraits
            )
        } else null
    }

    val calculatedArmorStats = remember(armorType, selectedTier, selectedArmorTraits) {
        if (category == ItemCategory.ARMOR_SHIELDS && !isShieldChoice) {
            ArmorRepository.calculateArmorStats(armorType, selectedTier, selectedArmorTraits)
        } else null
    }

    val calculatedShieldStats = remember(shieldSize, selectedTier, selectedShieldTraits) {
        if (category == ItemCategory.ARMOR_SHIELDS && isShieldChoice) {
            ArmorRepository.calculateShieldStats(shieldSize, selectedTier, selectedShieldTraits)
        } else null
    }

    val calculatedBatteryStats = remember(selectedTier, selectedBatterySize, selectedBatteryTrait) {
        if (category == ItemCategory.BATTERIES) {
            BatteryRepository.calculateBatteryStats(selectedTier, selectedBatterySize, selectedBatteryTrait)
        } else null
    }

    val calculatedAccessoryStats = remember(selectedTier) {
        if (category == ItemCategory.ACCESSORIES) {
            AccessoryRepository.calculateAccessoryStats(selectedTier)
        } else null
    }

    val calculatedToolStats = remember(selectedToolSize, selectedTier, selectedToolTraits) {
        if (category == ItemCategory.TOOLS) {
            ToolRepository.calculateToolStats(selectedToolSize, selectedTier, selectedToolTraits)
        } else null
    }

    val availableElementalDrPool = when {
        category == ItemCategory.ARMOR_SHIELDS && !isShieldChoice -> calculatedArmorStats?.elementalDrPool ?: 0
        category == ItemCategory.ARMOR_SHIELDS && isShieldChoice -> calculatedShieldStats?.elementalDrPool ?: 0
        else -> 0
    }

    val totalAllocatedElementalDr = drFire + drIce + drElectric + drLight + drShadow
    val isElementalDrPoolFullyAllocated = availableElementalDrPool == 0 || totalAllocatedElementalDr == availableElementalDrPool

    fun buildItem(): InventoryItem {
        val finalName = if (category == ItemCategory.BATTERIES) autoBatteryName else name.trim()

        return when {
            category == ItemCategory.WEAPONS && calculatedWeaponStats != null -> {
                InventoryItem(
                    name = finalName,
                    category = ItemCategory.WEAPONS,
                    tier = selectedTier,
                    weight = calculatedWeaponStats.weight,
                    value = calculatedWeaponStats.buyCost,
                    weaponType = weaponType,
                    weaponSize = weaponSize,
                    weaponDamageType = calculatedWeaponStats.damageType,
                    selectedTraitIds = selectedWeaponTraits.map { it.id },
                    associatedSkillId = calculatedWeaponStats.associatedSkillId,
                    spellId = if (spellIdText.isNotBlank()) spellIdText.trim() else null,
                    cv = calculatedWeaponStats.cv,
                    dc = calculatedWeaponStats.dc,
                    craftCost = calculatedWeaponStats.craftCost
                )
            }

            category == ItemCategory.ARMOR_SHIELDS && !isShieldChoice && calculatedArmorStats != null -> {
                val dr = DamageReduction(
                    physical = calculatedArmorStats.physicalDr,
                    universal = calculatedArmorStats.universalDr,
                    fire = drFire,
                    ice = drIce,
                    electric = drElectric,
                    light = drLight,
                    shadow = drShadow
                )
                InventoryItem(
                    name = finalName,
                    category = ItemCategory.ARMOR_SHIELDS,
                    tier = selectedTier,
                    weight = calculatedArmorStats.weight,
                    value = calculatedArmorStats.buyCost,
                    armorType = armorType,
                    damageReduction = dr,
                    selectedTraitIds = selectedArmorTraits.map { it.id },
                    spellId = if (spellIdText.isNotBlank()) spellIdText.trim() else null,
                    cv = calculatedArmorStats.cv,
                    dc = calculatedArmorStats.dc,
                    craftCost = calculatedArmorStats.craftCost
                )
            }

            category == ItemCategory.ARMOR_SHIELDS && isShieldChoice && calculatedShieldStats != null -> {
                val dr = DamageReduction(
                    fire = drFire,
                    ice = drIce,
                    electric = drElectric,
                    light = drLight,
                    shadow = drShadow
                )
                InventoryItem(
                    name = finalName,
                    category = ItemCategory.ARMOR_SHIELDS,
                    tier = selectedTier,
                    weight = calculatedShieldStats.weight,
                    value = calculatedShieldStats.buyCost,
                    shieldSize = shieldSize,
                    shieldValue = calculatedShieldStats.shieldValue,
                    damageReduction = dr,
                    selectedTraitIds = selectedShieldTraits.map { it.id },
                    associatedSkillId = "shields",
                    spellId = if (spellIdText.isNotBlank()) spellIdText.trim() else null,
                    cv = calculatedShieldStats.cv,
                    dc = calculatedShieldStats.dc,
                    craftCost = calculatedShieldStats.craftCost
                )
            }

            category == ItemCategory.BATTERIES && calculatedBatteryStats != null -> {
                InventoryItem(
                    name = finalName,
                    category = ItemCategory.BATTERIES,
                    tier = selectedTier,
                    weight = calculatedBatteryStats.weight,
                    value = calculatedBatteryStats.buyCost,
                    batterySize = selectedBatterySize,
                    bindingValue = calculatedBatteryStats.binding,
                    mpCapacity = calculatedBatteryStats.mpCapacity,
                    selectedTraitIds = selectedBatteryTrait?.let { listOf(it.id) } ?: emptyList(),
                    cv = calculatedBatteryStats.cv,
                    dc = calculatedBatteryStats.dc,
                    craftCost = calculatedBatteryStats.craftCost
                )
            }

            category == ItemCategory.ACCESSORIES && calculatedAccessoryStats != null -> {
                InventoryItem(
                    name = finalName,
                    category = ItemCategory.ACCESSORIES,
                    tier = selectedTier,
                    weight = 0,
                    value = calculatedAccessoryStats.buyCost,
                    capacity = calculatedAccessoryStats.runeCapacity,
                    spellId = if (spellIdText.isNotBlank()) spellIdText.trim() else null,
                    cv = calculatedAccessoryStats.cv,
                    dc = calculatedAccessoryStats.dc,
                    craftCost = calculatedAccessoryStats.craftCost
                )
            }

            category == ItemCategory.TOOLS && calculatedToolStats != null -> {
                val extraCount = selectedToolTraits.count { it.allowsExtraSkill }
                val requiredSkillsCount = 1 + extraCount
                val effectiveSkills = selectedToolSkillIds.take(requiredSkillsCount).ifEmpty {
                    if (nonCombatNonMagicSkills.isNotEmpty()) listOf(nonCombatNonMagicSkills.first().id) else emptyList()
                }
                InventoryItem(
                    name = finalName,
                    category = ItemCategory.TOOLS,
                    tier = selectedTier,
                    weight = 0,
                    value = calculatedToolStats.buyCost,
                    toolSize = selectedToolSize,
                    toolSkillIds = effectiveSkills,
                    associatedSkillId = effectiveSkills.firstOrNull(),
                    skillBonus = calculatedToolStats.skillBonus,
                    selectedTraitIds = selectedToolTraits.map { it.id },
                    spellId = if (spellIdText.isNotBlank()) spellIdText.trim() else null,
                    cv = calculatedToolStats.cv,
                    dc = calculatedToolStats.dc,
                    craftCost = calculatedToolStats.craftCost
                )
            }

            else -> {
                val weightVal = if (category == ItemCategory.ACCESSORIES || category == ItemCategory.TOOLS) 0 else (weightText.toIntOrNull() ?: 0)
                val valueVal = valueText.toIntOrNull() ?: 0
                val capacityVal = capacityText.toIntOrNull() ?: 0

                InventoryItem(
                    name = finalName,
                    category = category,
                    tier = selectedTier,
                    weight = weightVal,
                    value = valueVal,
                    capacity = capacityVal,
                    binding = binding.trim(),
                    toolProperties = toolProperties.trim(),
                    spellId = if (spellIdText.isNotBlank()) spellIdText.trim() else null
                )
            }
        }
    }

    fun generateSimpleDescription(item: InventoryItem): String {
        return when (item.category) {
            ItemCategory.WEAPONS -> {
                val traitStr = if (item.selectedTraitIds.isNotEmpty()) " [Traits: ${item.selectedTraitIds.size}]" else ""
                "Weapon: ${item.weaponType?.displayName ?: "Melee"} (${item.tier.displayName})$traitStr"
            }
            ItemCategory.ARMOR_SHIELDS -> {
                if (item.armorType != null) "Armor: ${item.armorType.displayName} (${item.tier.displayName})"
                else "Shield: ${item.shieldSize?.displayName ?: "Medium"} (${item.tier.displayName})"
            }
            ItemCategory.BATTERIES -> "Battery: ${item.batterySize?.displayName ?: "Small"} (${item.tier.displayName}) [Binding: ${item.bindingValue.toInt()}, MP: ${item.mpCapacity}]"
            ItemCategory.ACCESSORIES -> "Accessory: ${item.name} (${item.tier.displayName}) [Rune Cap: ${item.capacity}]"
            ItemCategory.TOOLS -> "Tool: ${item.name} (${item.toolSize?.displayName ?: "Portable"}, ${item.tier.displayName}) [Bonus: +${item.skillBonus}]"
            else -> "${item.category.displayName}: ${item.name} (${item.tier.displayName})"
        }
    }

    fun submitAsItem() {
        if (category != ItemCategory.BATTERIES && name.isBlank()) {
            isNameError = true
            return
        }
        if (!isElementalDrPoolFullyAllocated) return

        val item = buildItem()
        onCreateItem(item)
    }

    fun submitAsProject() {
        if (category != ItemCategory.BATTERIES && name.isBlank()) {
            isNameError = true
            return
        }
        if (!isElementalDrPoolFullyAllocated) return

        val item = buildItem()
        val desc = generateSimpleDescription(item)
        val project = CraftingProject(
            name = "Create: ${item.name}",
            itemName = item.name,
            projectType = CraftingProjectType.CREATION,
            skillId = when (item.category) {
                ItemCategory.WEAPONS -> when (item.weaponType) {
                    WeaponType.MELEE, WeaponType.UNARMED -> "craft_melee"
                    WeaponType.BOW, WeaponType.CROSSBOW, WeaponType.DART_GUN -> "craft_projectile"
                    WeaponType.BALLISTIC, WeaponType.ENERGY -> "craft_energy"
                    WeaponType.MAGIC -> "craft_magic"
                    else -> ""
                }
                ItemCategory.ARMOR_SHIELDS -> when (item.armorType) {
                    ArmorType.SOFT -> "craft_soft"
                    ArmorType.HARD -> "craft_hard"
                    else -> "craft_melee"
                }
                ItemCategory.ACCESSORIES, ItemCategory.BATTERIES -> "craft_access"
                ItemCategory.TOOLS -> "craft_tool"
                else -> ""
            },
            dc = if (item.dc > 0) item.dc else 10,
            cv = if (item.cv > 0) item.cv else 50,
            craftCost = item.craftCost,
            description = desc,
            progress = 0,
            associatedItem = item
        )
        onCreateProject(project)
    }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Add ${category.displayName}") },
                    navigationIcon = {
                        IconButton(onClick = onDismissRequest) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                if (category != ItemCategory.BATTERIES) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            if (isNameError && it.isNotBlank()) isNameError = false
                        },
                        label = { Text("Item Name *") },
                        isError = isNameError,
                        supportingText = {
                            if (isNameError) Text("Name is required", color = MaterialTheme.colorScheme.error)
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                } else {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Auto-Generated Battery Name:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text(autoBatteryName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                }

                if (category == ItemCategory.WEAPONS) {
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
                                modifier = Modifier.clickable {
                                    selectedTier = tier
                                    if (selectedWeaponTraits.size > tier.level) {
                                        selectedWeaponTraits = selectedWeaponTraits.take(tier.level)
                                    }
                                },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceContainerHigh
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "${tier.displayName} (${tier.level})",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Weapon Type Selector
                    Text(
                        text = "Weapon Type",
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
                        WeaponType.entries.forEach { wType ->
                            val isSelected = weaponType == wType
                            Card(
                                modifier = Modifier.clickable {
                                    weaponType = wType
                                    selectedWeaponTraits = selectedWeaponTraits.filter { trait ->
                                        trait.associatedTypes.contains(wType)
                                    }
                                },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.secondary
                                    else MaterialTheme.colorScheme.surfaceContainerHigh
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = wType.displayName,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaterialTheme.colorScheme.onSecondary
                                    else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Weapon Size Selector
                    Text(
                        text = "Weapon Size",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        allowedSizesForType.forEach { wSize ->
                            val isSelected = weaponSize == wSize
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { weaponSize = wSize },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.tertiary
                                    else MaterialTheme.colorScheme.surfaceContainerHigh
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = wSize.displayName,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) MaterialTheme.colorScheme.onTertiary
                                        else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Damage Type Selector (Physical damage types only for Melee)
                    if (weaponType == WeaponType.MELEE) {
                        Text(
                            text = "Damage Type (Melee)",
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
                            physicalDamageTypes.forEach { dType ->
                                val isSelected = weaponDamageType == dType
                                Card(
                                    modifier = Modifier.clickable { weaponDamageType = dType },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surfaceContainerHigh
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = dType.displayName,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                        else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Weapon Traits Selection Section
                    val maxTraits = selectedTier.level
                    val applicableTraits = remember(weaponType, selectedTier) {
                        WeaponsRepository.getTraitsForType(weaponType, selectedTier)
                    }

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
                            Text(
                                text = "Weapon Traits (${selectedWeaponTraits.size} / $maxTraits max)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            if (selectedWeaponTraits.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                selectedWeaponTraits.forEachIndexed { index, trait ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "• ${trait.name} (${trait.category.displayName})",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(
                                            onClick = {
                                                selectedWeaponTraits = selectedWeaponTraits.toMutableList().apply { removeAt(index) }
                                            },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Remove,
                                                contentDescription = "Remove",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider()
                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "Available Traits (Alphabetical):",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )

                            val standardTraits = applicableTraits.filter { it.category == WeaponTraitCategory.STANDARD }.sortedBy { it.name }
                            val masterworkTraits = applicableTraits.filter { it.category == WeaponTraitCategory.MASTERWORK }.sortedBy { it.name }

                            if (standardTraits.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Standard Traits", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                                standardTraits.forEach { trait ->
                                    val countAlready = selectedWeaponTraits.count { it.id == trait.id }
                                    val canAdd = (trait.allowMultiple || countAlready == 0) && selectedWeaponTraits.size < maxTraits
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 3.dp)
                                            .clickable(enabled = canAdd) { selectedWeaponTraits = selectedWeaponTraits + trait },
                                        colors = CardDefaults.cardColors(containerColor = if (canAdd) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant)
                                    ) {
                                        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(text = trait.name + if (countAlready > 0) " (x$countAlready)" else "", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                                Text(text = trait.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            if (canAdd) {
                                                Icon(imageVector = Icons.Default.Add, contentDescription = "Add", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                            }
                                        }
                                    }
                                }
                            }

                            if (masterworkTraits.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("Masterwork Traits (Decent+)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
                                masterworkTraits.forEach { trait ->
                                    val countAlready = selectedWeaponTraits.count { it.id == trait.id }
                                    val canAdd = (trait.allowMultiple || countAlready == 0) && selectedWeaponTraits.size < maxTraits
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 3.dp)
                                            .clickable(enabled = canAdd) { selectedWeaponTraits = selectedWeaponTraits + trait },
                                        colors = CardDefaults.cardColors(containerColor = if (canAdd) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant)
                                    ) {
                                        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(text = trait.name + if (countAlready > 0) " (x$countAlready)" else "", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                                Text(text = trait.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            if (canAdd) {
                                                Icon(imageVector = Icons.Default.Add, contentDescription = "Add", tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(20.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Live Calculated Weapon Stats Card Preview
                    calculatedWeaponStats?.let { stats ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                Text(text = "Calculated Weapon Stats", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                Spacer(modifier = Modifier.height(6.dp))
                                val batteryFormatted = if (stats.batterySlots.isNotEmpty()) {
                                    stats.batterySlots.entries.joinToString { "${it.value} ${it.key.displayName}" }
                                } else "None"
                                Text(text = "Damage: ${stats.damage}${if (stats.damageType != null) " (${stats.damageType.displayName})" else ""}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text(text = "Weight: ${stats.weight}", style = MaterialTheme.typography.bodySmall)
                                Text(text = "Range: ${WeaponsRepository.formatWeaponRange(weaponType, stats.range)}", style = MaterialTheme.typography.bodySmall)
                                Text(text = "Rune Capacity: ${stats.runeCapacity}", style = MaterialTheme.typography.bodySmall)
                                if (weaponType == WeaponType.BALLISTIC) {
                                    val ballisticMp = WeaponsRepository.calculateBallisticMpCost(weaponSize, selectedWeaponTraits)
                                    Text(text = "Built-In MP per Shot: $ballisticMp MP", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
                                }
                                Text(text = "Battery Slots: $batteryFormatted", style = MaterialTheme.typography.bodySmall)
                                Text(text = "Crafting: DC ${stats.dc} | CV ${stats.cv}", style = MaterialTheme.typography.bodySmall)
                                Text(text = "Costs: Craft ${stats.craftCost} Ł | Buy ${stats.buyCost} Ł", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                } else if (category == ItemCategory.ARMOR_SHIELDS) {
                    // Sub-category Choice: Armor vs Shield
                    Text(
                        text = "Sub-Category",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectableGroup()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = !isShieldChoice,
                            onClick = { isShieldChoice = false }
                        )
                        Text(text = "Armor", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(end = 16.dp))

                        RadioButton(
                            selected = isShieldChoice,
                            onClick = { isShieldChoice = true }
                        )
                        Text(text = "Shield", style = MaterialTheme.typography.bodyMedium)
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
                                modifier = Modifier.clickable {
                                    selectedTier = tier
                                    if (selectedArmorTraits.size > tier.level) selectedArmorTraits = selectedArmorTraits.take(tier.level)
                                    if (selectedShieldTraits.size > tier.level) selectedShieldTraits = selectedShieldTraits.take(tier.level)
                                },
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

                    if (!isShieldChoice) {
                        // Armor Type Choice
                        Text(
                            text = "Armor Type",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .selectableGroup()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = armorType == ArmorType.SOFT, onClick = { armorType = ArmorType.SOFT })
                            Text(text = "Soft Armor", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(end = 16.dp))

                            RadioButton(selected = armorType == ArmorType.HARD, onClick = { armorType = ArmorType.HARD })
                            Text(text = "Hard Armor", style = MaterialTheme.typography.bodyMedium)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Armor Traits Section
                        val maxTraits = selectedTier.level
                        val applicableTraits = remember(armorType, selectedTier) {
                            ArmorRepository.getArmorTraits(armorType, selectedTier)
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                Text(
                                    text = "Armor Traits (${selectedArmorTraits.size} / $maxTraits max)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                if (selectedArmorTraits.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    selectedArmorTraits.forEachIndexed { index, trait ->
                                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                            Text(text = "• ${trait.name}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                            IconButton(
                                                onClick = { selectedArmorTraits = selectedArmorTraits.toMutableList().apply { removeAt(index) } },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(imageVector = Icons.Default.Remove, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                HorizontalDivider()
                                Spacer(modifier = Modifier.height(10.dp))

                                val standardTraits = applicableTraits.filter { it.category == ArmorTraitCategory.STANDARD }.sortedBy { it.name }
                                val masterworkTraits = applicableTraits.filter { it.category == ArmorTraitCategory.MASTERWORK }.sortedBy { it.name }

                                if (standardTraits.isNotEmpty()) {
                                    Text("Standard Traits", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                                    standardTraits.forEach { trait ->
                                        val count = selectedArmorTraits.count { it.id == trait.id }
                                        val canAdd = (trait.allowMultiple || count == 0) && selectedArmorTraits.size < maxTraits
                                        Card(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp).clickable(enabled = canAdd) {
                                                selectedArmorTraits = selectedArmorTraits + trait
                                            },
                                            colors = CardDefaults.cardColors(containerColor = if (canAdd) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant)
                                        ) {
                                            Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(text = trait.name + if (count > 0) " (x$count)" else "", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                                    Text(text = trait.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                if (canAdd) Icon(imageVector = Icons.Default.Add, contentDescription = "Add", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                            }
                                        }
                                    }
                                }

                                if (masterworkTraits.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text("Masterwork Traits (Decent+)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
                                    masterworkTraits.forEach { trait ->
                                        val count = selectedArmorTraits.count { it.id == trait.id }
                                        val canAdd = (trait.allowMultiple || count == 0) && selectedArmorTraits.size < maxTraits
                                        Card(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp).clickable(enabled = canAdd) {
                                                selectedArmorTraits = selectedArmorTraits + trait
                                            },
                                            colors = CardDefaults.cardColors(containerColor = if (canAdd) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant)
                                        ) {
                                            Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(text = trait.name + if (count > 0) " (x$count)" else "", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                                    Text(text = trait.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                if (canAdd) Icon(imageVector = Icons.Default.Add, contentDescription = "Add", tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(20.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Calculated Armor Stats Preview
                        calculatedArmorStats?.let { stats ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                    Text("Calculated Armor Stats", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    val batteryFormatted = if (stats.batterySlots.isNotEmpty()) {
                                        stats.batterySlots.entries.joinToString { "${it.value} ${it.key.displayName}" }
                                    } else "None"
                                    Text("Physical DR: ${stats.physicalDr}", style = MaterialTheme.typography.bodySmall)
                                    Text("Elemental DR Pool: ${stats.elementalDrPool}", style = MaterialTheme.typography.bodySmall)
                                    Text("Universal DR: ${stats.universalDr}", style = MaterialTheme.typography.bodySmall)
                                    Text("Weight: ${stats.weight}", style = MaterialTheme.typography.bodySmall)
                                    Text("Rune Capacity: ${stats.runeCapacity}", style = MaterialTheme.typography.bodySmall)
                                    Text("Battery Slots: $batteryFormatted", style = MaterialTheme.typography.bodySmall)
                                    Text("Crafting: DC ${stats.dc} | CV ${stats.cv}", style = MaterialTheme.typography.bodySmall)
                                    Text("Costs: Craft ${stats.craftCost} Ł | Buy ${stats.buyCost} Ł", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        // Shield Size Choice
                        Text(
                            text = "Shield Size",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ShieldSize.entries.forEach { sSize ->
                                val isSelected = shieldSize == sSize
                                Card(
                                    modifier = Modifier.weight(1f).clickable { shieldSize = sSize },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.surfaceContainerHigh
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                        Text(text = sSize.displayName, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = if (isSelected) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Shield Traits Section
                        val maxTraits = selectedTier.level
                        val applicableTraits = remember(shieldSize, selectedTier) {
                            ArmorRepository.getShieldTraits(selectedTier).filter { it.applicableSizes.contains(shieldSize) }
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                Text(
                                    text = "Shield Traits (${selectedShieldTraits.size} / $maxTraits max)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                if (selectedShieldTraits.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    selectedShieldTraits.forEachIndexed { index, trait ->
                                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                            Text(text = "• ${trait.name}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                            IconButton(
                                                onClick = { selectedShieldTraits = selectedShieldTraits.toMutableList().apply { removeAt(index) } },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(imageVector = Icons.Default.Remove, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                HorizontalDivider()
                                Spacer(modifier = Modifier.height(10.dp))

                                val standardTraits = applicableTraits.filter { it.category == ArmorTraitCategory.STANDARD }.sortedBy { it.name }
                                val masterworkTraits = applicableTraits.filter { it.category == ArmorTraitCategory.MASTERWORK }.sortedBy { it.name }

                                if (standardTraits.isNotEmpty()) {
                                    Text("Standard Traits", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                                    standardTraits.forEach { trait ->
                                        val count = selectedShieldTraits.count { it.id == trait.id }
                                        val canAdd = (trait.allowMultiple || count == 0) && selectedShieldTraits.size < maxTraits
                                        Card(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp).clickable(enabled = canAdd) {
                                                selectedShieldTraits = selectedShieldTraits + trait
                                            },
                                            colors = CardDefaults.cardColors(containerColor = if (canAdd) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant)
                                        ) {
                                            Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(text = trait.name + if (count > 0) " (x$count)" else "", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                                    Text(text = trait.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                if (canAdd) Icon(imageVector = Icons.Default.Add, contentDescription = "Add", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                            }
                                        }
                                    }
                                }

                                if (masterworkTraits.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text("Masterwork Traits (Decent+)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
                                    masterworkTraits.forEach { trait ->
                                        val count = selectedShieldTraits.count { it.id == trait.id }
                                        val canAdd = (trait.allowMultiple || count == 0) && selectedShieldTraits.size < maxTraits
                                        Card(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp).clickable(enabled = canAdd) {
                                                selectedShieldTraits = selectedShieldTraits + trait
                                            },
                                            colors = CardDefaults.cardColors(containerColor = if (canAdd) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant)
                                        ) {
                                            Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(text = trait.name + if (count > 0) " (x$count)" else "", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                                    Text(text = trait.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                if (canAdd) Icon(imageVector = Icons.Default.Add, contentDescription = "Add", tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(20.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Calculated Shield Stats Preview
                        calculatedShieldStats?.let { stats ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                    Text("Calculated Shield Stats", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    val batteryFormatted = if (stats.batterySlots.isNotEmpty()) {
                                        stats.batterySlots.entries.joinToString { "${it.value} ${it.key.displayName}" }
                                    } else "None"
                                    Text("Shield Value (SV): ${stats.shieldValue}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                    Text("Elemental DR Pool: ${stats.elementalDrPool}", style = MaterialTheme.typography.bodySmall)
                                    Text("Weight: ${stats.weight}", style = MaterialTheme.typography.bodySmall)
                                    Text("Rune Capacity: ${stats.runeCapacity}", style = MaterialTheme.typography.bodySmall)
                                    Text("Battery Slots: $batteryFormatted", style = MaterialTheme.typography.bodySmall)
                                    Text("Crafting: DC ${stats.dc} | CV ${stats.cv}", style = MaterialTheme.typography.bodySmall)
                                    Text("Costs: Craft ${stats.craftCost} Ł | Buy ${stats.buyCost} Ł", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // Elemental DR Point Allocation Section (if pool > 0)
                    if (availableElementalDrPool > 0) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                Text(
                                    text = "Allocate Elemental DR Pool ($totalAllocatedElementalDr / $availableElementalDrPool)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (totalAllocatedElementalDr != availableElementalDrPool) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                val elements = listOf(
                                    "Fire" to drFire,
                                    "Ice" to drIce,
                                    "Electric" to drElectric,
                                    "Light" to drLight,
                                    "Shadow" to drShadow
                                )

                                elements.forEach { (elemName, elemValue) ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = elemName, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                        IconButton(
                                            onClick = {
                                                when (elemName) {
                                                    "Fire" -> if (drFire > 0) drFire--
                                                    "Ice" -> if (drIce > 0) drIce--
                                                    "Electric" -> if (drElectric > 0) drElectric--
                                                    "Light" -> if (drLight > 0) drLight--
                                                    "Shadow" -> if (drShadow > 0) drShadow--
                                                }
                                            },
                                            enabled = elemValue > 0,
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(14.dp))
                                        }

                                        Text(
                                            text = "$elemValue",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp)
                                        )

                                        IconButton(
                                            onClick = {
                                                if (totalAllocatedElementalDr < availableElementalDrPool) {
                                                    when (elemName) {
                                                        "Fire" -> drFire++
                                                        "Ice" -> drIce++
                                                        "Electric" -> drElectric++
                                                        "Light" -> drLight++
                                                        "Shadow" -> drShadow++
                                                    }
                                                }
                                            },
                                            enabled = totalAllocatedElementalDr < availableElementalDrPool,
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(14.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (availableElementalDrPool > 0 && !isElementalDrPoolFullyAllocated) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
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
                                    text = "All $availableElementalDrPool Elemental DR pool points must be allocated before saving! (Currently: $totalAllocatedElementalDr / $availableElementalDrPool)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                } else if (category == ItemCategory.BATTERIES) {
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
                                modifier = Modifier.clickable { selectedTier = tier },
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

                    // Battery Size Selector
                    Text(
                        text = "Battery Size",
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
                        BatterySize.entries.forEach { bSize ->
                            val isSelected = selectedBatterySize == bSize
                            Card(
                                modifier = Modifier.clickable { selectedBatterySize = bSize },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceContainerHigh
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = bSize.displayName,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Battery Trait Selection (Max 1 Trait)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                            Text(
                                text = "Battery Trait (Max 1)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            // None Option
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .clickable { selectedBatteryTrait = null },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (selectedBatteryTrait == null) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Text(
                                    text = "None (Standard Battery)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }

                            BatteryRepository.ALL_BATTERY_TRAITS.forEach { bTrait ->
                                val isSelected = selectedBatteryTrait?.id == bTrait.id
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp)
                                        .clickable { selectedBatteryTrait = bTrait },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surface
                                    )
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(text = bTrait.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                        Text(text = bTrait.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Live Calculated Battery Stats Preview Card
                    calculatedBatteryStats?.let { stats ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                Text(text = "Calculated Battery Stats", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(text = "Binding Level: ${stats.binding.toInt()}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text(text = "MP Capacity: ${stats.mpCapacity} MP", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text(text = "Weight: ${stats.weight}", style = MaterialTheme.typography.bodySmall)
                                Text(text = "Crafting: DC ${stats.dc} | CV ${stats.cv}", style = MaterialTheme.typography.bodySmall)
                                Text(text = "Costs: Craft ${stats.craftCost} Ł | Buy ${stats.buyCost} Ł", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                } else if (category == ItemCategory.ACCESSORIES) {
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
                                modifier = Modifier.clickable { selectedTier = tier },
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

                    // Live Calculated Accessory Stats Preview Card
                    calculatedAccessoryStats?.let { stats ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                Text(text = "Calculated Accessory Stats", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(text = "Rune Capacity: ${stats.runeCapacity}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text(text = "Weight: 0", style = MaterialTheme.typography.bodySmall)
                                Text(text = "Crafting: DC ${stats.dc} | CV ${stats.cv}", style = MaterialTheme.typography.bodySmall)
                                Text(text = "Costs: Craft ${stats.craftCost} Ł | Buy ${stats.buyCost} Ł", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                } else if (category == ItemCategory.TOOLS) {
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
                                modifier = Modifier.clickable { selectedToolSize = tSize },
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
                                modifier = Modifier.clickable { selectedTier = tier },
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
                                                        selectedToolTraits = selectedToolTraits.toMutableList().apply { removeAt(idx) }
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
                                                    selectedToolTraits = selectedToolTraits + tTrait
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
                                                        selectedToolSkillIds = newList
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
                } else {
                    OutlinedTextField(
                        value = weightText,
                        onValueChange = { weightText = it },
                        label = { Text("Weight") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (category == ItemCategory.OTHER_LOOT) {
                    OutlinedTextField(
                        value = valueText,
                        onValueChange = { valueText = it },
                        label = { Text("Value (Ł)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Bottom Action Buttons Row
                val isSaveEnabled = (category == ItemCategory.BATTERIES || name.isNotBlank()) && isElementalDrPoolFullyAllocated

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { submitAsProject() },
                        enabled = isSaveEnabled,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save as Project")
                    }

                    Button(
                        onClick = { submitAsItem() },
                        enabled = isSaveEnabled,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save as Item")
                    }
                }
            }
        }
    }
}
