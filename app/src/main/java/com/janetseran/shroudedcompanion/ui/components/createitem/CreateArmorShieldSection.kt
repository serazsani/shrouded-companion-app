package com.janetseran.shroudedcompanion.ui.components.createitem

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.janetseran.shroudedcompanion.data.model.ArmorTrait
import com.janetseran.shroudedcompanion.data.model.ArmorTraitCategory
import com.janetseran.shroudedcompanion.data.model.ArmorType
import com.janetseran.shroudedcompanion.data.model.CalculatedArmorStats
import com.janetseran.shroudedcompanion.data.model.CalculatedShieldStats
import com.janetseran.shroudedcompanion.data.model.ItemTier
import com.janetseran.shroudedcompanion.data.model.ShieldSize
import com.janetseran.shroudedcompanion.data.model.ShieldTrait
import com.janetseran.shroudedcompanion.data.repository.ArmorRepository

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateArmorShieldSection(
    isShieldChoice: Boolean,
    onToggleShieldChoice: (Boolean) -> Unit,
    selectedTier: ItemTier,
    onSelectTier: (ItemTier) -> Unit,
    armorType: ArmorType,
    onSelectArmorType: (ArmorType) -> Unit,
    selectedArmorTraits: List<ArmorTrait>,
    onUpdateArmorTraits: (List<ArmorTrait>) -> Unit,
    calculatedArmorStats: CalculatedArmorStats?,
    shieldSize: ShieldSize,
    onSelectShieldSize: (ShieldSize) -> Unit,
    selectedShieldTraits: List<ShieldTrait>,
    onUpdateShieldTraits: (List<ShieldTrait>) -> Unit,
    calculatedShieldStats: CalculatedShieldStats?,
    availableElementalDrPool: Int,
    totalAllocatedElementalDr: Int,
    isElementalDrPoolFullyAllocated: Boolean,
    drFire: Int,
    onUpdateDrFire: (Int) -> Unit,
    drIce: Int,
    onUpdateDrIce: (Int) -> Unit,
    drElectric: Int,
    onUpdateDrElectric: (Int) -> Unit,
    drLight: Int,
    onUpdateDrLight: (Int) -> Unit,
    drShadow: Int,
    onUpdateDrShadow: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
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
                onClick = { onToggleShieldChoice(false) }
            )
            Text(text = "Armor", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(end = 16.dp))

            RadioButton(
                selected = isShieldChoice,
                onClick = { onToggleShieldChoice(true) }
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
                RadioButton(selected = armorType == ArmorType.SOFT, onClick = { onSelectArmorType(ArmorType.SOFT) })
                Text(text = "Soft Armor", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(end = 16.dp))

                RadioButton(selected = armorType == ArmorType.HARD, onClick = { onSelectArmorType(ArmorType.HARD) })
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
                                    onClick = { onUpdateArmorTraits(selectedArmorTraits.toMutableList().apply { removeAt(index) }) },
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
                                    onUpdateArmorTraits(selectedArmorTraits + trait)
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
                                    onUpdateArmorTraits(selectedArmorTraits + trait)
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
                        modifier = Modifier.weight(1f).clickable { onSelectShieldSize(sSize) },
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
                                    onClick = { onUpdateShieldTraits(selectedShieldTraits.toMutableList().apply { removeAt(index) }) },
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
                                    onUpdateShieldTraits(selectedShieldTraits + trait)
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
                                    onUpdateShieldTraits(selectedShieldTraits + trait)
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
                                        "Fire" -> if (drFire > 0) onUpdateDrFire(drFire - 1)
                                        "Ice" -> if (drIce > 0) onUpdateDrIce(drIce - 1)
                                        "Electric" -> if (drElectric > 0) onUpdateDrElectric(drElectric - 1)
                                        "Light" -> if (drLight > 0) onUpdateDrLight(drLight - 1)
                                        "Shadow" -> if (drShadow > 0) onUpdateDrShadow(drShadow - 1)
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
                                            "Fire" -> onUpdateDrFire(drFire + 1)
                                            "Ice" -> onUpdateDrIce(drIce + 1)
                                            "Electric" -> onUpdateDrElectric(drElectric + 1)
                                            "Light" -> onUpdateDrLight(drLight + 1)
                                            "Shadow" -> onUpdateDrShadow(drShadow + 1)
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
    }
}
