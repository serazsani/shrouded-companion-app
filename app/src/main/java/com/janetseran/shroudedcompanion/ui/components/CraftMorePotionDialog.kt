package com.janetseran.shroudedcompanion.ui.components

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
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.janetseran.shroudedcompanion.data.model.CraftingProject
import com.janetseran.shroudedcompanion.data.model.CraftingProjectType
import com.janetseran.shroudedcompanion.data.model.InventoryItem
import kotlin.math.max

@Composable
fun CraftMorePotionDialog(
    item: InventoryItem,
    onCreatePreparationProject: (CraftingProject) -> Unit,
    onDismissRequest: () -> Unit
) {
    var portionCount by remember { mutableIntStateOf(1) }

    val basePrepDc = if (item.prepDc > 0) item.prepDc else (if (item.dc > 0) item.dc else 10)
    val basePrepCv = if (item.prepCv > 0) item.prepCv else (if (item.cv > 0) item.cv else 25)
    val basePrepCost = if (item.prepCraftCost > 0) item.prepCraftCost else (if (item.craftCost > 0) item.craftCost else 15)

    val baseDistillDc = if (item.distillDc > 0) item.distillDc else 12
    val baseDistillCv = if (item.distillCv > 0) item.distillCv else 50

    val volumePerPortionOz = if (item.volumePerPortionOz > 0) item.volumePerPortionOz else 4.0

    val prepDc = basePrepDc
    val totalPrepCv = max(1, basePrepCv * portionCount)
    val totalPrepCost = max(0, basePrepCost * portionCount)

    val distillDc = baseDistillDc
    val totalDistillCv = max(1, baseDistillCv * portionCount)

    fun submit() {
        val assocItem = item.copy(
            portionCount = portionCount,
            prepDc = basePrepDc,
            prepCv = basePrepCv,
            prepCraftCost = basePrepCost,
            distillDc = baseDistillDc,
            distillCv = baseDistillCv,
            volumePerPortionOz = volumePerPortionOz
        )

        val totalVol = portionCount * volumePerPortionOz

        val project = CraftingProject(
            name = "Preparation: ${item.name}",
            itemName = item.name,
            projectType = CraftingProjectType.POTION_PREPARATION,
            skillId = "potions",
            dc = prepDc,
            cv = totalPrepCv,
            craftCost = totalPrepCost,
            description = "Potion Preparation: ${item.name} ($portionCount portions, $totalVol oz total)",
            progress = 0,
            associatedItem = assocItem
        )

        onCreatePreparationProject(project)
    }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocalPharmacy,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Craft More: ${item.name}")
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Specify the number of portions to prepare. Preparation cost and CV multiply with portions, while DC remains constant.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Portions to Craft:",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { if (portionCount > 1) portionCount-- },
                        enabled = portionCount > 1,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(18.dp))
                    }
                    Text(
                        text = "$portionCount",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    IconButton(
                        onClick = { portionCount++ },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(18.dp))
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
                        Text(
                            text = "Stage 1: Preparation Stats",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("DC: $prepDc", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Text("CV: $totalPrepCv ($basePrepCv / ptn)", style = MaterialTheme.typography.bodySmall)
                        Text("Crafting Cost: $totalPrepCost Ł ($basePrepCost Ł / ptn)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)

                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                        Text(
                            text = "Stage 2: Distillation Stats (Next Stage)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("DC: $distillDc", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Text("CV: $totalDistillCv ($baseDistillCv / ptn)", style = MaterialTheme.typography.bodySmall)
                        Text("Crafting Cost: 0 Ł (No cost)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)

                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                        Text(
                            text = "Total Volume: ${portionCount * volumePerPortionOz} oz ($volumePerPortionOz oz / ptn)",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { submit() }) {
                Text("Start Preparation Project")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancel")
            }
        }
    )
}
