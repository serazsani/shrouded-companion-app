package com.janetseran.shroudedcompanion.ui.components

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.janetseran.shroudedcompanion.data.model.InventoryItem
import com.janetseran.shroudedcompanion.data.model.ItemCategory
import com.janetseran.shroudedcompanion.data.model.MagicObject
import com.janetseran.shroudedcompanion.data.model.MagicType
import com.janetseran.shroudedcompanion.data.model.RuneType
import com.janetseran.shroudedcompanion.data.model.SpellDuration

@Composable
fun InscribeRuneDialog(
    item: InventoryItem,
    maxRuneCapacity: Int,
    inscribedRunes: List<MagicObject>,
    allMagicObjects: List<MagicObject>,
    onInscribeRune: (MagicObject) -> Unit,
    onRemoveRune: (MagicObject) -> Unit,
    onDismissRequest: () -> Unit
) {
    val currentComplexity = inscribedRunes.sumOf { it.complexity }
    val remainingCapacity = maxRuneCapacity - currentComplexity

    // Filter available permanent runes
    val availableRunes = allMagicObjects.filter { rune ->
        rune.type == MagicType.RUNE &&
                rune.runeType == RuneType.PERMANENT &&
                rune.attachedItemId == null &&
                rune.complexity <= remainingCapacity &&
                (item.category != ItemCategory.WEAPONS || rune.duration == SpellDuration.INSTANT)
    }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Inscribe Rune onto ${item.name}")
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Capacity: $currentComplexity / $maxRuneCapacity Complexity Used",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                if (item.category == ItemCategory.WEAPONS) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Restriction: Weapons can only accept Instant runes.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (inscribedRunes.isNotEmpty()) {
                    Text(
                        text = "Currently Inscribed Runes:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    inscribedRunes.forEach { rune ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = rune.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                    if (rune.id.startsWith("ballistic_mock_rune_")) {
                                        Text(text = "Built-In Rune • ${rune.mpCost} MP per shot", style = MaterialTheme.typography.bodySmall)
                                    } else {
                                        Text(text = "Complexity: ${rune.complexity} | SV: ${rune.sv}", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                if (!rune.id.startsWith("ballistic_mock_rune_")) {
                                    OutlinedButton(onClick = { onRemoveRune(rune) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Remove", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Remove", color = MaterialTheme.colorScheme.error)
                                    }
                                } else {
                                    Text(
                                        text = "Built-in",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Text(
                    text = "Available Permanent Runes to Inscribe:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )

                if (availableRunes.isEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "No matching unassigned permanent runes available. (Must fit remaining capacity $remainingCapacity and match weapon instant duration rules).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyColumn(modifier = Modifier.height(180.dp)) {
                        items(availableRunes, key = { it.id }) { rune ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .clickable { onInscribeRune(rune) },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(text = rune.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                    Text(text = "Complexity: ${rune.complexity} | SV: ${rune.sv} | MP: ${rune.mpCost} MP", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Close")
            }
        }
    )
}
