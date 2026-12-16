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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.janetseran.shroudedcompanion.data.model.CalculatedWeaponStats
import com.janetseran.shroudedcompanion.data.model.ItemTier
import com.janetseran.shroudedcompanion.data.model.WeaponDamageType
import com.janetseran.shroudedcompanion.data.model.WeaponSize
import com.janetseran.shroudedcompanion.data.model.WeaponTrait
import com.janetseran.shroudedcompanion.data.model.WeaponTraitCategory
import com.janetseran.shroudedcompanion.data.model.WeaponType
import com.janetseran.shroudedcompanion.data.repository.WeaponsRepository

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateWeaponSection(
    selectedTier: ItemTier,
    onSelectTier: (ItemTier) -> Unit,
    weaponType: WeaponType,
    onSelectWeaponType: (WeaponType) -> Unit,
    weaponSize: WeaponSize,
    onSelectWeaponSize: (WeaponSize) -> Unit,
    allowedSizesForType: List<WeaponSize>,
    weaponDamageType: WeaponDamageType?,
    onSelectWeaponDamageType: (WeaponDamageType) -> Unit,
    physicalDamageTypes: List<WeaponDamageType>,
    selectedWeaponTraits: List<WeaponTrait>,
    onUpdateWeaponTraits: (List<WeaponTrait>) -> Unit,
    calculatedWeaponStats: CalculatedWeaponStats?,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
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
                    modifier = Modifier.clickable { onSelectWeaponType(wType) },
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
                        .clickable { onSelectWeaponSize(wSize) },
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
                        modifier = Modifier.clickable { onSelectWeaponDamageType(dType) },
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
                                    onUpdateWeaponTraits(selectedWeaponTraits.toMutableList().apply { removeAt(index) })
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
                                .clickable(enabled = canAdd) { onUpdateWeaponTraits(selectedWeaponTraits + trait) },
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
                                .clickable(enabled = canAdd) { onUpdateWeaponTraits(selectedWeaponTraits + trait) },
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
    }
}
