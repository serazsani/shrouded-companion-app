package com.janetseran.shroudedcompanion.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.LocalPharmacy
import com.janetseran.shroudedcompanion.data.model.ItemCategory
import kotlin.math.max
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.janetseran.shroudedcompanion.data.model.CraftingProject
import com.janetseran.shroudedcompanion.data.model.CraftingProjectType
import com.janetseran.shroudedcompanion.data.model.InventoryItem
import com.janetseran.shroudedcompanion.data.model.MagicObject
import com.janetseran.shroudedcompanion.data.repository.SkillsRepository

@Composable
fun CraftingSection(
    craftingProjects: List<CraftingProject>,
    onUpdateProjects: (List<CraftingProject>) -> Unit,
    onConvertToItem: (InventoryItem, CraftingProject) -> Unit,
    onConvertToMagicObject: (MagicObject, CraftingProject) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    var expandedProjectId by remember { mutableStateOf<String?>(null) }

    // Projects listed in order of creation time (oldest at top)
    val sortedProjects = remember(craftingProjects) {
        craftingProjects.sortedBy { it.createdAt }
    }

    fun handleProgressChange(project: CraftingProject, newProgress: Int) {
        val clampedProgress = newProgress.coerceIn(0, project.cv)
        val updatedList = craftingProjects.map { existing ->
            if (existing.id == project.id) existing.copy(progress = clampedProgress) else existing
        }
        onUpdateProjects(updatedList)
    }

    fun handleFinishProject(project: CraftingProject) {
        val updatedList = craftingProjects.map { existing ->
            if (existing.id == project.id) existing.copy(progress = project.cv) else existing
        }
        onUpdateProjects(updatedList)
    }

    fun handleDeleteProject(projectId: String) {
        val updatedList = craftingProjects.filter { it.id != projectId }
        onUpdateProjects(updatedList)
    }

    fun handleCreateDistillationProject(project: CraftingProject) {
        val assocItem = project.associatedItem ?: InventoryItem(
            name = project.itemName,
            category = ItemCategory.POTIONS,
            portionCount = 1
        )

        val portions = max(1, assocItem.portionCount)
        val distillDc = if (assocItem.distillDc > 0) assocItem.distillDc else 12
        val baseDistillCv = if (assocItem.distillCv > 0) assocItem.distillCv else 50
        val totalDistillCv = max(1, baseDistillCv * portions)
        val totalVol = portions * (if (assocItem.volumePerPortionOz > 0) assocItem.volumePerPortionOz else 4.0)

        val distillProject = CraftingProject(
            name = "Distillation: ${assocItem.name}",
            itemName = assocItem.name,
            projectType = CraftingProjectType.POTION_DISTILLATION,
            skillId = "potions",
            dc = distillDc,
            cv = totalDistillCv,
            craftCost = 0,
            description = "Potion Distillation: ${assocItem.name} ($portions portions, $totalVol oz total)",
            progress = 0,
            associatedItem = assocItem
        )

        val updatedList = craftingProjects.map { existing ->
            if (existing.id == project.id) distillProject else existing
        }
        onUpdateProjects(updatedList)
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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Text(
                    text = "Crafting Projects",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Active Projects: ${craftingProjects.size}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (sortedProjects.isEmpty()) {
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
                        imageVector = Icons.Default.Build,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No Active Crafting Projects",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Create a project from the Inventory tab or start a repair on an existing item.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            sortedProjects.forEach { project ->
                val isExpanded = expandedProjectId == project.id
                val isCompleted = project.isCompleted
                val skillName = SkillsRepository.getSkillById(project.skillId)?.name ?: project.skillId

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { expandedProjectId = if (isExpanded) null else project.id },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCompleted) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.surfaceContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = project.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (isCompleted) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Completed",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "Progress: ${project.progress} / ${project.cv}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            IconButton(
                                onClick = { expandedProjectId = if (isExpanded) null else project.id },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = if (isExpanded) "Collapse" else "Expand",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { if (project.cv > 0) (project.progress.toFloat() / project.cv.toFloat()).coerceIn(0f, 1f) else 0f },
                            modifier = Modifier.fillMaxWidth()
                        )

                        AnimatedVisibility(
                            visible = isExpanded,
                            enter = expandVertically(),
                            exit = shrinkVertically()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp)
                            ) {
                                HorizontalDivider(modifier = Modifier.padding(bottom = 12.dp))

                                Text(text = "Item Name: ${project.itemName}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text(text = "Project Type: ${project.projectType.displayName}", style = MaterialTheme.typography.bodySmall)
                                Text(text = "Skill Used: $skillName", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(text = "DC: ${project.dc} | CV: ${project.cv}", style = MaterialTheme.typography.bodySmall)
                                Text(text = "Crafting Cost: ${project.craftCost} Ł", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)

                                if (project.description.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = "Description:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    Text(text = project.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Editable Progress Number Field
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Current Progress: ",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )

                                    OutlinedTextField(
                                        value = if (project.progress == 0) "" else project.progress.toString(),
                                        onValueChange = { input ->
                                            val parsed = input.filter { it.isDigit() }.toIntOrNull() ?: 0
                                            handleProgressChange(project, parsed)
                                        },
                                        suffix = { Text("/ ${project.cv}") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.width(130.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // Action Buttons
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Button(
                                        onClick = { handleFinishProject(project) },
                                        enabled = !isCompleted
                                    ) {
                                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Finish")
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    if (project.projectType == CraftingProjectType.CREATION && project.associatedMagicObject != null) {
                                        Button(
                                            onClick = {
                                                onConvertToMagicObject(project.associatedMagicObject, project)
                                            },
                                            enabled = isCompleted,
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                                        ) {
                                            Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Convert to Rune")
                                        }

                                        Spacer(modifier = Modifier.width(8.dp))
                                    } else if ((project.projectType == CraftingProjectType.CREATION || project.projectType == CraftingProjectType.POTION_DISTILLATION) && project.associatedItem != null) {
                                        Button(
                                            onClick = {
                                                onConvertToItem(project.associatedItem, project)
                                            },
                                            enabled = isCompleted,
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                                        ) {
                                            Icon(imageVector = Icons.Default.Inventory, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Convert to Item")
                                        }

                                        Spacer(modifier = Modifier.width(8.dp))
                                    } else if (project.projectType == CraftingProjectType.POTION_PREPARATION) {
                                        Button(
                                            onClick = {
                                                handleCreateDistillationProject(project)
                                            },
                                            enabled = isCompleted,
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                                        ) {
                                            Icon(imageVector = Icons.Default.LocalPharmacy, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Create Distillation Project")
                                        }

                                        Spacer(modifier = Modifier.width(8.dp))
                                    }

                                    OutlinedButton(
                                        onClick = { handleDeleteProject(project.id) }
                                    ) {
                                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
