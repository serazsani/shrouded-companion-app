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
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.ceil
import kotlin.math.max
import com.janetseran.shroudedcompanion.data.model.CraftingProject
import com.janetseran.shroudedcompanion.data.model.CraftingProjectType
import com.janetseran.shroudedcompanion.data.model.MagicObject

@Composable
fun RepairOverloadedRuneDialog(
    rune: MagicObject,
    onCreateRepairProject: (CraftingProject) -> Unit,
    onDismissRequest: () -> Unit
) {
    val calculatedDc = rune.dc
    val calculatedCv = ceil(rune.cv * 0.50).toInt()
    val calculatedCost = ceil(rune.craftCost * 0.50).toInt()

    fun submit() {
        val project = CraftingProject(
            name = "Repair: Overloaded ${rune.name}",
            itemName = rune.name,
            projectType = CraftingProjectType.REPAIR_BROKEN,
            skillId = "craft_magic",
            dc = calculatedDc,
            cv = max(1, calculatedCv),
            craftCost = max(0, calculatedCost),
            description = "Repair Overloaded Rune: ${rune.name} (SV ${rune.sv})",
            progress = 0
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
                Text("Repair Overloaded Rune")
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Rune: ${rune.name}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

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
                        Text("Calculated Overloaded Repair Stats (50% CV & Cost)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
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
