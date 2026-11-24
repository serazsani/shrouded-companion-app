package com.example.shroudedcompanion.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.ceil
import kotlin.math.max
import com.example.shroudedcompanion.data.model.CraftingProject
import com.example.shroudedcompanion.data.model.CraftingProjectType
import com.example.shroudedcompanion.data.model.InventoryItem

@Composable
fun RepairProjectDialog(
    item: InventoryItem,
    onCreateRepairProject: (CraftingProject) -> Unit,
    onDismissRequest: () -> Unit
) {
    var isDamagedCondition by remember { mutableStateOf(true) } // true = Damaged, false = Broken

    val baseDc = item.dc
    val baseCv = item.cv
    val baseCraftCost = item.craftCost

    val calculatedDc = if (isDamagedCondition) max(1, baseDc - 10) else baseDc
    val calculatedCv = if (isDamagedCondition) ceil(baseCv * 0.25).toInt() else ceil(baseCv * 0.50).toInt()
    val calculatedCost = if (isDamagedCondition) ceil(baseCraftCost * 0.25).toInt() else ceil(baseCraftCost * 0.50).toInt()

    fun submit() {
        val projType = if (isDamagedCondition) CraftingProjectType.REPAIR_DAMAGED else CraftingProjectType.REPAIR_BROKEN
        val conditionLabel = if (isDamagedCondition) "Damaged" else "Broken"

        val project = CraftingProject(
            name = "Repair: $conditionLabel ${item.name}",
            itemName = item.name,
            projectType = projType,
            skillId = "craft",
            dc = calculatedDc,
            cv = max(1, calculatedCv),
            craftCost = max(0, calculatedCost),
            description = "Repair $conditionLabel ${item.name} (${item.tier.displayName})",
            progress = 0,
            associatedItem = null // Repair projects cannot convert to new item
        )

        onCreateRepairProject(project)
    }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Build,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Start Repair Project")
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Item: ${item.name}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Item Condition",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectableGroup()
                        .padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isDamagedCondition = true }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isDamagedCondition,
                            onClick = { isDamagedCondition = true }
                        )
                        Column(modifier = Modifier.padding(start = 8.dp)) {
                            Text("Damaged Item (-10 DC, 25% CV & Cost)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isDamagedCondition = false }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = !isDamagedCondition,
                            onClick = { isDamagedCondition = false }
                        )
                        Column(modifier = Modifier.padding(start = 8.dp)) {
                            Text("Broken Item (Same DC, 50% CV & Cost)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Text("Calculated Repair Stats", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("DC: $calculatedDc", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Text("CV: ${max(1, calculatedCv)}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Text("Crafting Cost: ${max(0, calculatedCost)} Ł", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { submit() }) {
                Text("Start Project")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancel")
            }
        }
    )
}
