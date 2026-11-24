package com.example.shroudedcompanion.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.example.shroudedcompanion.data.model.CharacterAttributes
import com.example.shroudedcompanion.data.model.CharacterBackground
import com.example.shroudedcompanion.data.model.CharacterSkills
import com.example.shroudedcompanion.data.model.CraftingProject
import com.example.shroudedcompanion.data.model.InventoryItem
import com.example.shroudedcompanion.data.model.MagicObject
import com.example.shroudedcompanion.data.model.MagicType

@Composable
fun MagicSection(
    magicObjects: List<MagicObject>,
    characterSkills: CharacterSkills,
    characterAttributes: CharacterAttributes = CharacterAttributes(),
    characterBackground: CharacterBackground = CharacterBackground(),
    onUpdateMagicObjects: (List<MagicObject>) -> Unit,
    onCreateCraftingProject: (CraftingProject) -> Unit,
    allInventory: List<InventoryItem> = emptyList(),
    modifier: Modifier = Modifier
) {
    var expandedMagicId by remember { mutableStateOf<String?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var repairOverloadedTarget by remember { mutableStateOf<MagicObject?>(null) }

    fun handleCreateMagicObject(newObj: MagicObject) {
        val updatedList = magicObjects + newObj
        onUpdateMagicObjects(updatedList)
        showCreateDialog = false
    }

    fun handleDeleteMagicObject(objId: String) {
        val updatedList = magicObjects.filter { it.id != objId }
        onUpdateMagicObjects(updatedList)
    }

    fun handleEquipToggle(mObj: MagicObject, shouldEquip: Boolean) {
        val updatedList = magicObjects.map { existing ->
            if (existing.id == mObj.id) existing.copy(isEquipped = shouldEquip) else existing
        }
        onUpdateMagicObjects(updatedList)
    }

    fun handleUpdateMagicObject(updatedObj: MagicObject) {
        val updatedList = magicObjects.map { existing ->
            if (existing.id == updatedObj.id) updatedObj else existing
        }
        onUpdateMagicObjects(updatedList)
    }

    Column(modifier = modifier.fillMaxWidth()) {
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
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Magic & Spells",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Known Spells & Runes: ${magicObjects.size}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(onClick = { showCreateDialog = true }) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Create", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Spell/Rune")
                }
            }
        }

        if (magicObjects.isEmpty()) {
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
                        tint = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No Spells or Runes Created",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tap 'New Spell/Rune' to construct a spell or rune from your learned Magic skills, frames, and glyphs.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            MagicType.entries.forEach { mType ->
                val objectsInType = magicObjects.filter { it.type == mType }

                if (objectsInType.isNotEmpty()) {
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
                                text = "${mType.displayName}s",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            objectsInType.forEach { mObj ->
                                val isExpanded = expandedMagicId == mObj.id

                                MagicObjectCard(
                                    magicObject = mObj,
                                    isExpanded = isExpanded,
                                    allInventory = allInventory,
                                    characterSkills = characterSkills,
                                    characterAttributes = characterAttributes,
                                    characterBackground = characterBackground,
                                    onToggleExpand = {
                                        expandedMagicId = if (isExpanded) null else mObj.id
                                    },
                                    onToggleEquip = { shouldEquip ->
                                        handleEquipToggle(mObj, shouldEquip)
                                    },
                                    onUpdateMagicObject = { updatedObj ->
                                        handleUpdateMagicObject(updatedObj)
                                    },
                                    onRequestRepairOverloaded = {
                                        repairOverloadedTarget = mObj
                                    },
                                    onDelete = {
                                        handleDeleteMagicObject(mObj.id)
                                    }
                                )

                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateMagicObjectDialog(
            characterSkills = characterSkills,
            characterAttributes = characterAttributes,
            characterBackground = characterBackground,
            onCreateMagicObject = { newObj ->
                handleCreateMagicObject(newObj)
            },
            onCreateProject = { newProject ->
                onCreateCraftingProject(newProject)
                showCreateDialog = false
            },
            onDismissRequest = { showCreateDialog = false }
        )
    }

    repairOverloadedTarget?.let { targetRune ->
        RepairOverloadedRuneDialog(
            rune = targetRune,
            onCreateRepairProject = { repairProj ->
                onCreateCraftingProject(repairProj)
                repairOverloadedTarget = null
            },
            onDismissRequest = { repairOverloadedTarget = null }
        )
    }
}
