package com.janetseran.shroudedcompanion.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.janetseran.shroudedcompanion.data.model.CharacterMoney
import com.janetseran.shroudedcompanion.data.model.CharacterProfile
import com.janetseran.shroudedcompanion.data.model.CraftingProject
import com.janetseran.shroudedcompanion.data.model.InventoryItem
import com.janetseran.shroudedcompanion.data.model.ItemCategory
import com.janetseran.shroudedcompanion.data.model.MagicObject

@Composable
fun InventorySection(
    inventory: List<InventoryItem>,
    money: CharacterMoney,
    onUpdateInventory: (List<InventoryItem>) -> Unit,
    onUpdateMoney: (CharacterMoney) -> Unit,
    onCreateCraftingProject: (CraftingProject) -> Unit,
    showCategoryDialog: Boolean,
    onCategoryDialogDismiss: () -> Unit,
    character: CharacterProfile? = null,
    allMagicObjects: List<MagicObject> = emptyList(),
    onUpdateMagicObjects: ((List<MagicObject>) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var expandedItemId by remember { mutableStateOf<String?>(null) }
    var selectedCategoryForCreate by remember { mutableStateOf<ItemCategory?>(null) }
    var repairItemTarget by remember { mutableStateOf<InventoryItem?>(null) }
    var craftMorePotionTarget by remember { mutableStateOf<InventoryItem?>(null) }

    fun handleEquipToggle(item: InventoryItem, shouldEquip: Boolean) {
        val updatedList = inventory.map { existing ->
            if (existing.id == item.id) {
                existing.copy(isEquipped = shouldEquip)
            } else if (shouldEquip && item.category == ItemCategory.ARMOR_SHIELDS && existing.category == ItemCategory.ARMOR_SHIELDS) {
                if (item.armorType != null && existing.armorType == item.armorType) {
                    existing.copy(isEquipped = false)
                } else if (item.shieldSize != null && existing.shieldSize != null) {
                    existing.copy(isEquipped = false)
                } else {
                    existing
                }
            } else {
                existing
            }
        }
        onUpdateInventory(updatedList)
    }

    fun handleDeleteItem(itemId: String) {
        val updatedList = inventory.filter { it.id != itemId }
        onUpdateInventory(updatedList)

        // Delete all permanent runes attached to this item
        if (onUpdateMagicObjects != null && allMagicObjects.isNotEmpty()) {
            val updatedMagicList = allMagicObjects.filter { it.attachedItemId != itemId }
            onUpdateMagicObjects(updatedMagicList)
        }
    }

    fun handleUpdatePortionCount(item: InventoryItem, newPortions: Int) {
        val clamped = kotlin.math.max(1, newPortions)
        val updatedList = inventory.map { existing ->
            if (existing.id == item.id) existing.copy(portionCount = clamped) else existing
        }
        onUpdateInventory(updatedList)
    }

    fun handleAddItem(newItem: InventoryItem) {
        val updatedList = if (newItem.category == ItemCategory.POTIONS) {
            val existingIndex = inventory.indexOfFirst { it.category == ItemCategory.POTIONS && it.name.equals(newItem.name, ignoreCase = true) }
            if (existingIndex >= 0) {
                val existing = inventory[existingIndex]
                val merged = existing.copy(portionCount = existing.portionCount + kotlin.math.max(1, newItem.portionCount))
                inventory.toMutableList().apply { set(existingIndex, merged) }
            } else {
                inventory + newItem
            }
        } else {
            inventory + newItem
        }
        onUpdateInventory(updatedList)
        selectedCategoryForCreate = null
    }

    Column(modifier = modifier.fillMaxWidth()) {
        // Currency & Funds Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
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
                    text = "Currency & Funds",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Cash
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Cash",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = if (money.cash == 0) "" else money.cash.toString(),
                            onValueChange = { input ->
                                val parsed = input.filter { it.isDigit() }.toIntOrNull() ?: 0
                                onUpdateMoney(money.copy(cash = parsed))
                            },
                            suffix = { Text(CharacterMoney.CURRENCY_SYMBOL) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Banked
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Banked",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = if (money.banked == 0) "" else money.banked.toString(),
                            onValueChange = { input ->
                                val parsed = input.filter { it.isDigit() }.toIntOrNull() ?: 0
                                onUpdateMoney(money.copy(banked = parsed))
                            },
                            suffix = { Text(CharacterMoney.CURRENCY_SYMBOL) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Valuables
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Valuables",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = if (money.valuables == 0) "" else money.valuables.toString(),
                            onValueChange = { input ->
                                val parsed = input.filter { it.isDigit() }.toIntOrNull() ?: 0
                                onUpdateMoney(money.copy(valuables = parsed))
                            },
                            suffix = { Text(CharacterMoney.CURRENCY_SYMBOL) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        if (inventory.isEmpty()) {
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
                        imageVector = Icons.Default.Backpack,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Inventory is Empty",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tap '+' at the bottom left to add weapons, armor, accessories, batteries, tools, or loot.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            ItemCategory.entries.forEach { category ->
                val itemsInCategory = inventory.filter { it.category == category }

                if (itemsInCategory.isNotEmpty()) {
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
                                text = category.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            itemsInCategory.forEach { item ->
                                val isExpanded = expandedItemId == item.id
                                val attachedItemName = if (item.attachedItemId != null) {
                                    inventory.find { it.id == item.attachedItemId }?.name
                                } else null

                                InventoryItemCard(
                                    item = item,
                                    isExpanded = isExpanded,
                                    attachedItemName = attachedItemName,
                                    onToggleExpand = {
                                        expandedItemId = if (isExpanded) null else item.id
                                    },
                                    onToggleEquip = { shouldEquip ->
                                        handleEquipToggle(item, shouldEquip)
                                    },
                                    onDeleteItem = {
                                        handleDeleteItem(item.id)
                                    },
                                    onRequestRepairProject = {
                                        repairItemTarget = item
                                    },
                                    onRequestCraftMorePotion = {
                                        craftMorePotionTarget = item
                                    },
                                    onUpdatePortionCount = { targetPotion, newCount ->
                                        handleUpdatePortionCount(targetPotion, newCount)
                                    },
                                    allInventory = inventory,
                                    onUpdateFullInventory = { newInv ->
                                        onUpdateInventory(newInv)
                                    },
                                    allMagicObjects = allMagicObjects,
                                    onUpdateFullMagicObjects = onUpdateMagicObjects
                                )

                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCategoryDialog) {
        AddItemCategoryDialog(
            onSelectCategory = { cat ->
                onCategoryDialogDismiss()
                selectedCategoryForCreate = cat
            },
            onDismissRequest = onCategoryDialogDismiss
        )
    }

    selectedCategoryForCreate?.let { cat ->
        CreateItemFullScreenDialog(
            category = cat,
            character = character,
            onCreateItem = { newItem ->
                handleAddItem(newItem)
            },
            onCreateProject = { newProject ->
                onCreateCraftingProject(newProject)
                selectedCategoryForCreate = null
            },
            onDismissRequest = { selectedCategoryForCreate = null }
        )
    }

    repairItemTarget?.let { targetItem ->
        RepairProjectDialog(
            item = targetItem,
            onCreateRepairProject = { repairProj ->
                onCreateCraftingProject(repairProj)
                repairItemTarget = null
            },
            onDismissRequest = { repairItemTarget = null }
        )
    }

    craftMorePotionTarget?.let { targetPotion ->
        CraftMorePotionDialog(
            item = targetPotion,
            onCreatePreparationProject = { prepProj ->
                onCreateCraftingProject(prepProj)
                craftMorePotionTarget = null
            },
            onDismissRequest = { craftMorePotionTarget = null }
        )
    }
}
