package com.example.shroudedcompanion.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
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
import com.example.shroudedcompanion.data.model.CharacterProfile
import com.example.shroudedcompanion.data.model.CraftingProject
import com.example.shroudedcompanion.data.model.InventoryItem
import com.example.shroudedcompanion.data.model.ItemCategory
import com.example.shroudedcompanion.data.model.MagicObject
import com.example.shroudedcompanion.data.model.MagicType
import com.example.shroudedcompanion.data.repository.SkillsRepository
import com.example.shroudedcompanion.data.repository.ToolRepository
import com.example.shroudedcompanion.data.repository.WeaponsRepository
import com.example.shroudedcompanion.ui.viewmodel.MainUiState
import com.example.shroudedcompanion.util.PdfExportManager

enum class ExportCategory(val displayName: String) {
    CHARACTER("Character"),
    WEAPON("Weapon"),
    MAGIC("Magic"),
    TOOL("Tool"),
    PROJECT("Project")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExportScreen(uiState: MainUiState) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf(ExportCategory.CHARACTER) }

    val recentCharacter = uiState.selectedCharacter ?: uiState.characters.firstOrNull()

    // State for pending export target
    var pendingExportItem by remember { mutableStateOf<Any?>(null) }
    var isExportingBlank by remember { mutableStateOf(false) }

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                if (isExportingBlank) {
                    when (selectedCategory) {
                        ExportCategory.CHARACTER -> PdfExportManager.exportBlankCharacter(context, uri)
                        ExportCategory.TOOL -> PdfExportManager.exportBlankTool(context, uri)
                        ExportCategory.MAGIC -> PdfExportManager.exportBlankSpell(context, uri)
                        ExportCategory.WEAPON -> PdfExportManager.exportBlankWeapon(context, uri)
                        ExportCategory.PROJECT -> PdfExportManager.exportBlankProject(context, uri)
                    }
                } else {
                    val item = pendingExportItem
                    when (item) {
                        is CharacterProfile -> {
                            PdfExportManager.exportCharacter(
                                context = context,
                                character = item,
                                outputUri = uri
                            )
                            Toast.makeText(context, "Exported ${item.name} to PDF!", Toast.LENGTH_SHORT).show()
                        }

                        is InventoryItem if item.category == ItemCategory.TOOLS -> {
                            PdfExportManager.exportTool(
                                context = context,
                                item = item,
                                outputUri = uri,
                                magicObjects = recentCharacter?.magicObjects ?: emptyList()
                            )
                            Toast.makeText(context, "Exported ${item.name} to PDF!", Toast.LENGTH_SHORT).show()
                        }

                        is InventoryItem if item.category == ItemCategory.WEAPONS -> {
                            PdfExportManager.exportWeapon(
                                context = context,
                                item = item,
                                outputUri = uri,
                                character = recentCharacter
                            )
                            Toast.makeText(context, "Exported ${item.name} to PDF!", Toast.LENGTH_SHORT).show()
                        }

                        is MagicObject -> {
                            PdfExportManager.exportSpell(
                                context = context,
                                magicObject = item,
                                outputUri = uri
                            )
                            Toast.makeText(context, "Exported ${item.name} to PDF!", Toast.LENGTH_SHORT).show()
                        }

                        is CraftingProject -> {
                            PdfExportManager.exportProject(
                                context = context,
                                project = item,
                                outputUri = uri
                            )
                            Toast.makeText(context, "Exported ${item.name} to PDF!", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, "Export failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    fun launchBlankExport() {
        isExportingBlank = true
        pendingExportItem = null
        val fileName = "blank_${selectedCategory.name.lowercase()}_card.pdf"
        createDocumentLauncher.launch(fileName)
    }

    fun launchItemExport(item: Any, suggestedName: String) {
        isExportingBlank = false
        pendingExportItem = item
        val safeName = suggestedName.lowercase().replace(" ", "_").replace(Regex("[^a-z0-9_]"), "")
        val fileName = "${safeName}_card.pdf"
        createDocumentLauncher.launch(fileName)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Export PDF Forms",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Text(
            text = "Select what you would like to export. You can export an empty template form or pick an item to fill onto the PDF.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Category Selector Chips - Multi-line FlowRow
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ExportCategory.entries.forEach { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category },
                    label = {
                        Text(
                            text = category.displayName,
                            fontWeight = if (selectedCategory == category) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        // Blank Form Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 16.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Blank ${selectedCategory.displayName} Form",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Export an empty editable PDF form.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(onClick = { launchBlankExport() }) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 6.dp)
                    )
                    Text("Export Blank")
                }
            }
        }

        // Specific Item Selection List Header
        Text(
            text = if (selectedCategory == ExportCategory.CHARACTER) "Select Character to Export"
                   else "Select ${selectedCategory.displayName} (from ${recentCharacter?.name ?: "Character"})",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        when (selectedCategory) {
            ExportCategory.CHARACTER -> {
                val characters = uiState.characters
                if (characters.isEmpty()) {
                    Text(
                        text = "No characters found.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(characters, key = { it.id }) { character ->
                            CharacterExportRow(
                                character = character,
                                onExportClick = { launchItemExport(character, character.name) }
                            )
                        }
                    }
                }
            }

            ExportCategory.WEAPON -> {
                val weapons = recentCharacter?.inventory?.filter { it.category == ItemCategory.WEAPONS } ?: emptyList()
                if (weapons.isEmpty()) {
                    Text(
                        text = "No weapons found for ${recentCharacter?.name ?: "active character"}.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(weapons, key = { it.id }) { weapon ->
                            WeaponExportRow(
                                item = weapon,
                                character = recentCharacter,
                                onExportClick = { launchItemExport(weapon, weapon.name) }
                            )
                        }
                    }
                }
            }

            ExportCategory.MAGIC -> {
                val magicObjects = recentCharacter?.magicObjects ?: emptyList()
                if (magicObjects.isEmpty()) {
                    Text(
                        text = "No spells or runes found for ${recentCharacter?.name ?: "active character"}.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(magicObjects, key = { it.id }) { spell ->
                            SpellExportRow(
                                item = spell,
                                onExportClick = { launchItemExport(spell, spell.name) }
                            )
                        }
                    }
                }
            }

            ExportCategory.TOOL -> {
                val tools = recentCharacter?.inventory?.filter { it.category == ItemCategory.TOOLS } ?: emptyList()
                if (tools.isEmpty()) {
                    Text(
                        text = "No tools found for ${recentCharacter?.name ?: "active character"}.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(tools, key = { it.id }) { tool ->
                            ToolExportRow(
                                item = tool,
                                onExportClick = { launchItemExport(tool, tool.name) }
                            )
                        }
                    }
                }
            }

            ExportCategory.PROJECT -> {
                val projects = recentCharacter?.craftingProjects ?: emptyList()
                if (projects.isEmpty()) {
                    Text(
                        text = "No crafting projects found for ${recentCharacter?.name ?: "active character"}.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(projects, key = { it.id }) { project ->
                            ProjectExportRow(
                                item = project,
                                onExportClick = { launchItemExport(project, project.name.ifBlank { project.itemName }) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CharacterExportRow(
    character: CharacterProfile,
    onExportClick: () -> Unit
) {
    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onExportClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(end = 16.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = character.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Occupation: ${character.background.occupation.ifBlank { "N/A" }}  |  Birthplace: ${character.background.birthplace.ifBlank { "N/A" }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = onExportClick) {
                Icon(
                    imageVector = Icons.Default.Download,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 4.dp)
                )
                Text("Export PDF")
            }
        }
    }
}

@Composable
private fun ToolExportRow(
    item: InventoryItem,
    onExportClick: () -> Unit
) {
    val skillIds = if (item.toolSkillIds.isNotEmpty()) item.toolSkillIds else listOfNotNull(item.associatedSkillId)
    val primarySkill = skillIds.firstOrNull()?.let { sId -> SkillsRepository.getSkillById(sId)?.name } ?: "None"
    val stats = if (item.toolSize != null) {
        val selectedTraits = item.selectedTraitIds.mapNotNull { tId -> ToolRepository.ALL_TOOL_TRAITS.find { it.id == tId } }
        ToolRepository.calculateToolStats(item.toolSize, item.tier, selectedTraits)
    } else null

    val bonusVal = if (item.skillBonus > 0) item.skillBonus else (stats?.skillBonus ?: 0)
    val bonusDisplay = if (bonusVal > 0) "+$bonusVal" else "$bonusVal"

    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onExportClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Build,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(end = 16.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Skill: $primarySkill ($bonusDisplay)  |  Tier: ${item.tier.displayName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = onExportClick) {
                Icon(
                    imageVector = Icons.Default.Download,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 4.dp)
                )
                Text("Export PDF")
            }
        }
    }
}

@Composable
private fun SpellExportRow(
    item: MagicObject,
    onExportClick: () -> Unit
) {
    val skillName = SkillsRepository.getSkillById(item.associatedSkillId)?.name ?: ""
    val typeLabel = if (item.type == MagicType.RUNE) "Rune" else "Spell"

    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onExportClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(end = 16.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Type: $typeLabel  |  Skill: $skillName  |  Potency: ${item.potency}  |  SV: ${item.sv}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = onExportClick) {
                Icon(
                    imageVector = Icons.Default.Download,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 4.dp)
                )
                Text("Export PDF")
            }
        }
    }
}

@Composable
private fun WeaponExportRow(
    item: InventoryItem,
    character: CharacterProfile?,
    onExportClick: () -> Unit
) {
    val selectedTraits = item.selectedTraitIds.mapNotNull { tId -> WeaponsRepository.ALL_WEAPON_TRAITS.find { it.id == tId } }
    val weaponStats = if (item.weaponType != null && item.weaponSize != null) {
        WeaponsRepository.calculateWeaponStats(
            type = item.weaponType,
            size = item.weaponSize,
            damageType = item.weaponDamageType,
            tier = item.tier,
            selectedTraits = selectedTraits
        )
    } else null
    val associatedSkillId = item.associatedSkillId ?: weaponStats?.associatedSkillId ?: ""
    val primarySkill = SkillsRepository.getSkillById(associatedSkillId)?.name ?: "None"

    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onExportClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Shield,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(end = 16.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Skill: $primarySkill  |  Tier: ${item.tier.displayName}  |  Type: ${item.weaponType?.displayName ?: "Weapon"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = onExportClick) {
                Icon(
                    imageVector = Icons.Default.Download,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 4.dp)
                )
                Text("Export PDF")
            }
        }
    }
}

@Composable
private fun ProjectExportRow(
    item: CraftingProject,
    onExportClick: () -> Unit
) {
    val skillName = SkillsRepository.getSkillById(item.skillId)?.name ?: item.skillId
    val displayName = item.name.ifBlank { item.itemName }

    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onExportClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.FolderZip,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(end = 16.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Skill: $skillName  |  DC: ${item.dc}  |  CV: ${item.cv}  |  Cost: ${item.craftCost} Ł",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = onExportClick) {
                Icon(
                    imageVector = Icons.Default.Download,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 4.dp)
                )
                Text("Export PDF")
            }
        }
    }
}
