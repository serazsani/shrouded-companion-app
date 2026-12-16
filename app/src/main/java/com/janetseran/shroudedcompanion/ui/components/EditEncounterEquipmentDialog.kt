package com.janetseran.shroudedcompanion.ui.components

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.janetseran.shroudedcompanion.data.model.ArmorType
import com.janetseran.shroudedcompanion.data.model.AttributeKey
import com.janetseran.shroudedcompanion.data.model.ConstructRules
import com.janetseran.shroudedcompanion.data.model.EncounterBaselineType
import com.janetseran.shroudedcompanion.data.model.EncounterProfile
import com.janetseran.shroudedcompanion.data.model.InventoryItem
import com.janetseran.shroudedcompanion.data.model.ItemCategory
import com.janetseran.shroudedcompanion.data.model.MagicObject
import com.janetseran.shroudedcompanion.data.model.MagicType
import com.janetseran.shroudedcompanion.data.repository.EncounterRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditEncounterEquipmentDialog(
    encounter: EncounterProfile,
    gmInventory: List<InventoryItem>,
    gmMagicObjects: List<MagicObject>,
    onSave: (EncounterProfile) -> Unit,
    onDismissRequest: () -> Unit
) {
    val context = LocalContext.current
    val isConstruct = encounter.baselineType == EncounterBaselineType.CONSTRUCT
    val isPerson = encounter.baselineType == EncounterBaselineType.PERSON

    var selectedWeaponId by remember { mutableStateOf(encounter.assignedWeaponId) }
    var selectedSoftArmorId by remember { mutableStateOf(encounter.assignedSoftArmorId) }
    var selectedHardArmorId by remember { mutableStateOf(encounter.assignedHardArmorId) }
    var selectedRuneIds by remember { mutableStateOf(encounter.assignedRuneIds) }

    var weaponDropdownExpanded by remember { mutableStateOf(false) }
    var softArmorDropdownExpanded by remember { mutableStateOf(false) }
    var hardArmorDropdownExpanded by remember { mutableStateOf(false) }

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

    // Construct empty rune slots calculation
    val emptyRuneSlots = remember(encounter) {
        if (!isConstruct) 0
        else {
            val constructConfig = ConstructRules.getConfig(encounter.challengeRating)
            val selectedTraitsList = encounter.selectedTraitIds.mapNotNull { tId ->
                EncounterRepository.ALL_ENCOUNTER_TRAITS.find { it.id == tId }
            }
            val constructExtraSlots = selectedTraitsList.sumOf { it.extraRuneSlots }
            val constructTotalRuneSlots = constructConfig.totalRuneSlots + constructExtraSlots

            val nonZeroConstructBodyCount = listOf(AttributeKey.STR, AttributeKey.AGI, AttributeKey.VIT).count { key ->
                (encounter.attributes.currentValues[key] ?: encounter.attributes.rawLevels[key] ?: 0) > 0
            }
            val constructTrainedSkillCount = encounter.skills.skillsMap.values.count { it.isSelected && it.level > 0 }
            val totalConstructRuneSlotsUsed = nonZeroConstructBodyCount + constructTrainedSkillCount

            maxOf(0, constructTotalRuneSlots - totalConstructRuneSlotsUsed)
        }
    }

    fun handleSave() {
        val updated = encounter.copy(
            assignedWeaponId = selectedWeaponId,
            assignedSoftArmorId = if (isPerson) selectedSoftArmorId else null,
            assignedHardArmorId = if (isPerson) selectedHardArmorId else null,
            assignedRuneIds = if (isConstruct) selectedRuneIds.take(emptyRuneSlots) else emptyList()
        )
        onSave(updated)
    }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Edit Equipment - ${encounter.name}") },
                    navigationIcon = {
                        IconButton(onClick = onDismissRequest) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    },
                    actions = {
                        Button(
                            onClick = { handleSave() },
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Text("Save")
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
                // WEAPON SELECTION (Construct & Person)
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

                // PERSON ARMOR SELECTION
                if (isPerson) {
                    Spacer(modifier = Modifier.height(16.dp))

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
                if (isConstruct) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Inscribed Construct Runes (Equipped: ${selectedRuneIds.size} / $emptyRuneSlots Available Rune Slots)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    if (emptyRuneSlots == 0) {
                        Text(
                            text = "No empty rune slots available for this Construct.",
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
