package com.janetseran.shroudedcompanion.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.janetseran.shroudedcompanion.data.model.ArmorType
import com.janetseran.shroudedcompanion.data.model.CharacterSkills
import com.janetseran.shroudedcompanion.data.model.CraftingProject
import com.janetseran.shroudedcompanion.data.model.CraftingProjectType
import com.janetseran.shroudedcompanion.data.model.EncounterBaselineType
import com.janetseran.shroudedcompanion.data.model.EncounterProfile
import com.janetseran.shroudedcompanion.data.model.InventoryItem
import com.janetseran.shroudedcompanion.data.model.ItemCategory
import com.janetseran.shroudedcompanion.data.model.MagicObject
import com.janetseran.shroudedcompanion.data.model.MagicType
import com.janetseran.shroudedcompanion.data.model.WeaponType
import com.janetseran.shroudedcompanion.ui.components.AddItemCategoryDialog
import com.janetseran.shroudedcompanion.ui.components.CraftMorePotionDialog
import com.janetseran.shroudedcompanion.ui.components.CreateEncounterDialog
import com.janetseran.shroudedcompanion.ui.components.CreateItemFullScreenDialog
import com.janetseran.shroudedcompanion.ui.components.CreateMagicObjectDialog
import com.janetseran.shroudedcompanion.ui.components.EncounterCard
import com.janetseran.shroudedcompanion.ui.components.InventoryItemCard
import com.janetseran.shroudedcompanion.ui.components.MagicObjectCard
import com.janetseran.shroudedcompanion.ui.components.RepairOverloadedRuneDialog
import com.janetseran.shroudedcompanion.ui.components.RepairProjectDialog
import com.janetseran.shroudedcompanion.util.PdfExportManager

private sealed interface PendingGMExport {
    data class ExportItemPdf(val item: InventoryItem) : PendingGMExport
    data class ExportItemProject(val item: InventoryItem) : PendingGMExport
    data class ExportMagicPdf(val magicObject: MagicObject) : PendingGMExport
    data class ExportRuneProject(val magicObject: MagicObject) : PendingGMExport
    data class ExportDirectProject(val project: CraftingProject) : PendingGMExport
    data class ExportEncounterPdf(val encounter: EncounterProfile) : PendingGMExport
    object ExportBlankWeapon : PendingGMExport
    object ExportBlankTool : PendingGMExport
    object ExportBlankSpell : PendingGMExport
    object ExportBlankEncounter : PendingGMExport
}

fun createProjectFromItem(item: InventoryItem): CraftingProject {
    val desc = when (item.category) {
        ItemCategory.WEAPONS -> {
            val traitStr = if (item.selectedTraitIds.isNotEmpty()) " [Traits: ${item.selectedTraitIds.size}]" else ""
            "Weapon: ${item.weaponType?.displayName ?: "Melee"} (${item.tier.displayName})$traitStr"
        }
        ItemCategory.ARMOR_SHIELDS -> {
            if (item.armorType != null) "Armor: ${item.armorType.displayName} (${item.tier.displayName})"
            else "Shield: ${item.shieldSize?.displayName ?: "Medium"} (${item.tier.displayName})"
        }
        ItemCategory.BATTERIES -> "Battery: ${item.batterySize?.displayName ?: "Small"} (${item.tier.displayName}) [Binding: ${item.bindingValue.toInt()}, MP: ${item.mpCapacity}]"
        ItemCategory.ACCESSORIES -> "Accessory: ${item.name} (${item.tier.displayName}) [Rune Cap: ${item.capacity}]"
        ItemCategory.TOOLS -> "Tool: ${item.name} (${item.toolSize?.displayName ?: "Portable"}, ${item.tier.displayName}) [Bonus: +${item.skillBonus}]"
        ItemCategory.FORGERY -> {
            val subTypeStr = when (item.forgeryType) {
                com.janetseran.shroudedcompanion.data.repository.ForgeryType.DISGUISE -> "Disguise (${item.disguiseTier?.displayName ?: "False identity"})"
                com.janetseran.shroudedcompanion.data.repository.ForgeryType.ART_COPY -> "Art Copy (${item.artCopyTier?.displayName ?: "Style copy"})"
                com.janetseran.shroudedcompanion.data.repository.ForgeryType.SECURITY_ITEM -> "Security Item (${item.securityItemTier?.displayName ?: "Minimal"})"
                com.janetseran.shroudedcompanion.data.repository.ForgeryType.FALSIFIED_DOCUMENT -> "Falsified Document"
                null -> "Forgery"
            }
            val revealStr = if (item.revealDc > 0) " [Reveal DC: ${item.revealDc}]" else ""
            "Forgery: $subTypeStr$revealStr"
        }
        ItemCategory.POTIONS -> "Potion: ${item.name}"
        else -> "${item.category.displayName}: ${item.name} (${item.tier.displayName})"
    }

    val skillId = when (item.category) {
        ItemCategory.WEAPONS -> when (item.weaponType) {
            WeaponType.MELEE, WeaponType.UNARMED -> "craft_melee"
            WeaponType.BOW, WeaponType.CROSSBOW, WeaponType.DART_GUN -> "craft_projectile"
            WeaponType.BALLISTIC, WeaponType.ENERGY -> "craft_energy"
            WeaponType.MAGIC -> "craft_magic"
            else -> "craft_melee"
        }
        ItemCategory.ARMOR_SHIELDS -> when (item.armorType) {
            ArmorType.SOFT -> "craft_soft"
            ArmorType.HARD -> "craft_hard"
            else -> "craft_melee"
        }
        ItemCategory.ACCESSORIES, ItemCategory.BATTERIES -> "craft_access"
        ItemCategory.TOOLS -> "craft_tool"
        ItemCategory.FORGERY -> "forgery"
        ItemCategory.POTIONS -> "potions"
        else -> "craft"
    }

    return CraftingProject(
        name = "Create: ${item.name}",
        itemName = item.name,
        projectType = CraftingProjectType.CREATION,
        skillId = skillId,
        dc = if (item.dc > 0) item.dc else 10,
        cv = if (item.cv > 0) item.cv else 50,
        craftCost = item.craftCost,
        description = desc,
        progress = 0,
        associatedItem = item
    )
}

fun createProjectFromRune(magicObject: MagicObject): CraftingProject {
    val desc = "Rune (${magicObject.runeType?.displayName ?: "Permanent"}): ${magicObject.name} - ${magicObject.shortDescription} [SV ${magicObject.sv}]"
    return CraftingProject(
        name = "Create Rune: ${magicObject.name}",
        itemName = magicObject.name,
        projectType = CraftingProjectType.CREATION,
        skillId = "craft_magic",
        dc = if (magicObject.dc > 0) magicObject.dc else 10,
        cv = if (magicObject.cv > 0) magicObject.cv else 50,
        craftCost = magicObject.craftCost,
        description = desc,
        progress = 0,
        associatedMagicObject = magicObject
    )
}

@Composable
fun GMToolsScreen(
    gmInventory: List<InventoryItem>,
    gmMagicObjects: List<MagicObject>,
    encounters: List<EncounterProfile> = emptyList(),
    onUpdateGMInventory: (List<InventoryItem>) -> Unit,
    onUpdateGMMagicObjects: (List<MagicObject>) -> Unit,
    onCreateEncounter: (EncounterProfile) -> Unit,
    onUpdateEncounter: ((EncounterProfile) -> Unit)? = null,
    onDeleteEncounter: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    // Dialog & UI States for GM Items
    var showCategoryDialogForItems by remember { mutableStateOf(false) }
    var selectedCategoryForCreate by remember { mutableStateOf<ItemCategory?>(null) }
    var expandedItemId by remember { mutableStateOf<String?>(null) }
    var repairItemTarget by remember { mutableStateOf<InventoryItem?>(null) }
    var craftMorePotionTarget by remember { mutableStateOf<InventoryItem?>(null) }

    // Dialog & UI States for GM Magic
    var showCreateMagicDialog by remember { mutableStateOf(false) }
    var expandedMagicId by remember { mutableStateOf<String?>(null) }
    var repairOverloadedTarget by remember { mutableStateOf<MagicObject?>(null) }

    // Dialog & UI States for Encounters
    var showCreateEncounterDialog by remember { mutableStateOf(false) }
    var expandedEncounterId by remember { mutableStateOf<String?>(null) }
    var showBlankItemTypeDialog by remember { mutableStateOf(false) }

    // Pending Export Task for PDF Document Creator
    var pendingExport by remember { mutableStateOf<PendingGMExport?>(null) }

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri: Uri? ->
        val exportTask = pendingExport
        if (uri != null && exportTask != null) {
            try {
                when (exportTask) {
                    is PendingGMExport.ExportItemPdf -> {
                        val item = exportTask.item
                        if (item.category == ItemCategory.WEAPONS) {
                            PdfExportManager.exportWeapon(context, item, uri, null, gmInventory, gmMagicObjects)
                            Toast.makeText(context, "Exported weapon ${item.name} to PDF!", Toast.LENGTH_SHORT).show()
                        } else if (item.category == ItemCategory.TOOLS) {
                            PdfExportManager.exportTool(context, item, uri, gmMagicObjects)
                            Toast.makeText(context, "Exported tool ${item.name} to PDF!", Toast.LENGTH_SHORT).show()
                        }
                    }
                    is PendingGMExport.ExportItemProject -> {
                        val item = exportTask.item
                        val proj = createProjectFromItem(item)
                        PdfExportManager.exportProject(context, proj, uri)
                        Toast.makeText(context, "Exported project for ${item.name} to PDF!", Toast.LENGTH_SHORT).show()
                    }
                    is PendingGMExport.ExportMagicPdf -> {
                        val mObj = exportTask.magicObject
                        PdfExportManager.exportSpell(context, mObj, uri)
                        Toast.makeText(context, "Exported ${mObj.name} to PDF!", Toast.LENGTH_SHORT).show()
                    }
                    is PendingGMExport.ExportRuneProject -> {
                        val mObj = exportTask.magicObject
                        val proj = createProjectFromRune(mObj)
                        PdfExportManager.exportProject(context, proj, uri)
                        Toast.makeText(context, "Exported project for rune ${mObj.name} to PDF!", Toast.LENGTH_SHORT).show()
                    }
                    is PendingGMExport.ExportDirectProject -> {
                        val proj = exportTask.project
                        PdfExportManager.exportProject(context, proj, uri)
                        Toast.makeText(context, "Exported project ${proj.name} to PDF!", Toast.LENGTH_SHORT).show()
                    }
                    is PendingGMExport.ExportEncounterPdf -> {
                        val enc = exportTask.encounter
                        PdfExportManager.exportEncounter(context, enc, uri, gmInventory, gmMagicObjects)
                        Toast.makeText(context, "Exported encounter ${enc.name} to PDF!", Toast.LENGTH_SHORT).show()
                    }
                    is PendingGMExport.ExportBlankWeapon -> {
                        PdfExportManager.exportBlankWeapon(context, uri)
                        Toast.makeText(context, "Exported blank weapon form to PDF!", Toast.LENGTH_SHORT).show()
                    }
                    is PendingGMExport.ExportBlankTool -> {
                        PdfExportManager.exportBlankTool(context, uri)
                        Toast.makeText(context, "Exported blank tool form to PDF!", Toast.LENGTH_SHORT).show()
                    }
                    is PendingGMExport.ExportBlankSpell -> {
                        PdfExportManager.exportBlankSpell(context, uri)
                        Toast.makeText(context, "Exported blank spell form to PDF!", Toast.LENGTH_SHORT).show()
                    }
                    is PendingGMExport.ExportBlankEncounter -> {
                        PdfExportManager.exportBlankEncounter(context, uri)
                        Toast.makeText(context, "Exported blank encounter form to PDF!", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, "Export failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
        pendingExport = null
    }

    fun launchExportItemPdf(item: InventoryItem) {
        pendingExport = PendingGMExport.ExportItemPdf(item)
        val safeName = item.name.lowercase().replace(" ", "_").replace(Regex("[^a-z0-9_]"), "")
        createDocumentLauncher.launch("${safeName}_card.pdf")
    }

    fun launchExportItemProject(item: InventoryItem) {
        pendingExport = PendingGMExport.ExportItemProject(item)
        val safeName = item.name.lowercase().replace(" ", "_").replace(Regex("[^a-z0-9_]"), "")
        createDocumentLauncher.launch("${safeName}_project_card.pdf")
    }

    fun launchExportMagicPdf(mObj: MagicObject) {
        pendingExport = PendingGMExport.ExportMagicPdf(mObj)
        val safeName = mObj.name.lowercase().replace(" ", "_").replace(Regex("[^a-z0-9_]"), "")
        createDocumentLauncher.launch("${safeName}_card.pdf")
    }

    fun launchExportRuneProject(mObj: MagicObject) {
        pendingExport = PendingGMExport.ExportRuneProject(mObj)
        val safeName = mObj.name.lowercase().replace(" ", "_").replace(Regex("[^a-z0-9_]"), "")
        createDocumentLauncher.launch("${safeName}_project_card.pdf")
    }

    fun launchExportEncounterPdf(enc: EncounterProfile) {
        pendingExport = PendingGMExport.ExportEncounterPdf(enc)
        val safeName = enc.name.lowercase().replace(" ", "_").replace(Regex("[^a-z0-9_]"), "")
        createDocumentLauncher.launch("${safeName}_card.pdf")
    }

    fun launchExportBlankWeapon() {
        pendingExport = PendingGMExport.ExportBlankWeapon
        createDocumentLauncher.launch("blank_weapon_card.pdf")
    }

    fun launchExportBlankTool() {
        pendingExport = PendingGMExport.ExportBlankTool
        createDocumentLauncher.launch("blank_tool_card.pdf")
    }

    fun launchExportBlankMagic() {
        pendingExport = PendingGMExport.ExportBlankSpell
        createDocumentLauncher.launch("blank_spell_card.pdf")
    }

    fun launchExportBlankEncounter() {
        pendingExport = PendingGMExport.ExportBlankEncounter
        createDocumentLauncher.launch("blank_encounter_card.pdf")
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Submenu Tabs: Items (0), Magic (1), Encounters (2)
            PrimaryTabRow(
                selectedTabIndex = selectedTabIndex,
                modifier = Modifier.fillMaxWidth()
            ) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = { Text("Items") },
                    icon = { Icon(Icons.Default.Backpack, contentDescription = "Items") }
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = { Text("Magic") },
                    icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "Magic") }
                )
                Tab(
                    selected = selectedTabIndex == 2,
                    onClick = { selectedTabIndex = 2 },
                    text = { Text("Encounters") },
                    icon = { Icon(Icons.Default.Groups, contentDescription = "Encounters") }
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                when (selectedTabIndex) {
                    // SUBMENU 0: ITEMS
                    0 -> {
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
                                        text = "GM Items Library",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Created Items: ${gmInventory.size}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Button(onClick = { showBlankItemTypeDialog = true }) {
                                    Icon(imageVector = Icons.Default.Download, contentDescription = "Export Blank Form", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Export Blank Form")
                                }
                            }
                        }

                        if (gmInventory.isEmpty()) {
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
                                        text = "No GM Items Created",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Tap '+' at the bottom left to build GM weapons, armor, shields, batteries, tools, or loot.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            ItemCategory.entries.forEach { category ->
                                val itemsInCategory = gmInventory.filter { it.category == category }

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
                                                    gmInventory.find { it.id == item.attachedItemId }?.name
                                                } else null

                                                val canExportPdf = item.category == ItemCategory.WEAPONS || item.category == ItemCategory.TOOLS
                                                val canExportProject = item.category == ItemCategory.WEAPONS ||
                                                        item.category == ItemCategory.ARMOR_SHIELDS ||
                                                        item.category == ItemCategory.ACCESSORIES ||
                                                        item.category == ItemCategory.BATTERIES ||
                                                        item.category == ItemCategory.TOOLS ||
                                                        item.category == ItemCategory.FORGERY ||
                                                        item.category == ItemCategory.POTIONS

                                                InventoryItemCard(
                                                    item = item,
                                                    isExpanded = isExpanded,
                                                    attachedItemName = attachedItemName,
                                                    showEquipCheckbox = false,
                                                    showEquippedBadge = false,
                                                    onToggleExpand = {
                                                        expandedItemId = if (isExpanded) null else item.id
                                                    },
                                                    onToggleEquip = null,
                                                    onDeleteItem = {
                                                        val updatedInv = gmInventory.filter { it.id != item.id }
                                                        onUpdateGMInventory(updatedInv)
                                                        val updatedMagic = gmMagicObjects.filter { it.attachedItemId != item.id }
                                                        onUpdateGMMagicObjects(updatedMagic)
                                                    },
                                                    onRequestRepairProject = null,
                                                    onRequestCraftMorePotion = {
                                                        craftMorePotionTarget = item
                                                    },
                                                    onUpdatePortionCount = { potionItem, newCount ->
                                                        val updated = gmInventory.map { if (it.id == potionItem.id) it.copy(portionCount = newCount) else it }
                                                        onUpdateGMInventory(updated)
                                                    },
                                                    onExportPdf = if (canExportPdf) { { launchExportItemPdf(item) } } else null,
                                                    onExportAsProject = if (canExportProject) { { launchExportItemProject(item) } } else null,
                                                    allInventory = gmInventory,
                                                    onUpdateFullInventory = { newInv -> onUpdateGMInventory(newInv) },
                                                    allMagicObjects = gmMagicObjects,
                                                    onUpdateFullMagicObjects = { newMagic -> onUpdateGMMagicObjects(newMagic) }
                                                )

                                                Spacer(modifier = Modifier.height(8.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // SUBMENU 1: MAGIC
                    1 -> {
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
                                        text = "GM Spells & Runes Library",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "GM Spells & Runes: ${gmMagicObjects.size}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Button(onClick = { launchExportBlankMagic() }) {
                                    Icon(imageVector = Icons.Default.Download, contentDescription = "Export Blank Form", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Export Blank Form")
                                }
                            }
                        }

                        if (gmMagicObjects.isEmpty()) {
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
                                        text = "No GM Spells or Runes Created",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Tap '+' at the bottom left to construct spells or runes with any magic skill, frame, or glyph unlocked.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            MagicType.entries.forEach { mType ->
                                val objectsInType = gmMagicObjects.filter { it.type == mType }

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
                                                    showEquipCheckbox = false,
                                                    showBadges = true,
                                                    allInventory = gmInventory,
                                                    characterSkills = CharacterSkills(),
                                                    onToggleExpand = {
                                                        expandedMagicId = if (isExpanded) null else mObj.id
                                                    },
                                                    onToggleEquip = null,
                                                    onUpdateMagicObject = { updated ->
                                                        val updatedList = gmMagicObjects.map { if (it.id == updated.id) updated else it }
                                                        onUpdateGMMagicObjects(updatedList)
                                                    },
                                                    onRequestRepairOverloaded = null,
                                                    onExportPdf = { launchExportMagicPdf(mObj) },
                                                    onExportAsProject = if (mObj.type == MagicType.RUNE) { { launchExportRuneProject(mObj) } } else null,
                                                    onDelete = {
                                                        val updatedList = gmMagicObjects.filter { it.id != mObj.id }
                                                        onUpdateGMMagicObjects(updatedList)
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

                    // SUBMENU 2: ENCOUNTERS
                    2 -> {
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
                                        text = "Encounters (Creatures & NPCs)",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Encounters Configured: ${encounters.size}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Button(
                                    onClick = { launchExportBlankEncounter() }
                                ) {
                                    Icon(imageVector = Icons.Default.Download, contentDescription = "Export Blank Form", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Export Blank Form")
                                }
                            }
                        }

                        if (encounters.isEmpty()) {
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
                                        imageVector = Icons.Default.Groups,
                                        contentDescription = null,
                                        modifier = Modifier.size(64.dp),
                                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = "No Encounters Configured",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Tap '+' at the bottom left to build animals, constructs, or NPCs.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            EncounterBaselineType.entries.forEach { bType ->
                                val encountersInBaseline = encounters.filter { it.baselineType == bType }

                                if (encountersInBaseline.isNotEmpty()) {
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
                                                text = bType.displayName,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )

                                            Spacer(modifier = Modifier.height(12.dp))

                                            encountersInBaseline.forEach { enc ->
                                                val isExpanded = expandedEncounterId == enc.id

                                                EncounterCard(
                                                    encounter = enc,
                                                    isExpanded = isExpanded,
                                                    gmInventory = gmInventory,
                                                    gmMagicObjects = gmMagicObjects,
                                                    onToggleExpand = {
                                                        expandedEncounterId = if (isExpanded) null else enc.id
                                                    },
                                                    onExportPdf = { launchExportEncounterPdf(enc) },
                                                    onDelete = { onDeleteEncounter(enc.id) },
                                                    onUpdateEncounter = onUpdateEncounter
                                                )

                                                Spacer(modifier = Modifier.height(8.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(64.dp))
            }
        }

        // Floating Action Button at Bottom Left for Item, Magic, or Encounter Creation
        if (selectedTabIndex in 0..2) {
            FloatingActionButton(
                onClick = {
                    when (selectedTabIndex) {
                        0 -> showCategoryDialogForItems = true
                        1 -> showCreateMagicDialog = true
                        2 -> showCreateEncounterDialog = true
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add New"
                )
            }
        }
    }

    if (showBlankItemTypeDialog) {
        AlertDialog(
            onDismissRequest = { showBlankItemTypeDialog = false },
            title = { Text("Export Blank Item Form") },
            text = { Text("Select the item form type to export:") },
            confirmButton = {
                Button(onClick = {
                    showBlankItemTypeDialog = false
                    launchExportBlankWeapon()
                }) {
                    Text("Weapon Form")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = {
                    showBlankItemTypeDialog = false
                    launchExportBlankTool()
                }) {
                    Text("Tool Form")
                }
            }
        )
    }

    // Dialogs for Item Submenu
    if (showCategoryDialogForItems) {
        AddItemCategoryDialog(
            onSelectCategory = { cat ->
                showCategoryDialogForItems = false
                selectedCategoryForCreate = cat
            },
            onDismissRequest = { showCategoryDialogForItems = false }
        )
    }

    selectedCategoryForCreate?.let { cat ->
        CreateItemFullScreenDialog(
            category = cat,
            onCreateItem = { newItem ->
                onUpdateGMInventory(gmInventory + newItem)
                selectedCategoryForCreate = null
            },
            onCreateProject = { newProject ->
                selectedCategoryForCreate = null
                newProject.associatedItem?.let { newItem ->
                    onUpdateGMInventory(gmInventory + newItem)
                }
                pendingExport = PendingGMExport.ExportDirectProject(newProject)
                val safeName = newProject.itemName.lowercase().replace(" ", "_").replace(Regex("[^a-z0-9_]"), "")
                createDocumentLauncher.launch("${safeName}_project_card.pdf")
            },
            onDismissRequest = { selectedCategoryForCreate = null }
        )
    }

    repairItemTarget?.let { targetItem ->
        RepairProjectDialog(
            item = targetItem,
            onCreateRepairProject = { repairProj ->
                repairItemTarget = null
                pendingExport = PendingGMExport.ExportDirectProject(repairProj)
                val safeName = repairProj.itemName.lowercase().replace(" ", "_").replace(Regex("[^a-z0-9_]"), "")
                createDocumentLauncher.launch("${safeName}_repair_card.pdf")
            },
            onDismissRequest = { repairItemTarget = null }
        )
    }

    craftMorePotionTarget?.let { targetPotion ->
        CraftMorePotionDialog(
            item = targetPotion,
            onCreatePreparationProject = { prepProj ->
                craftMorePotionTarget = null
                pendingExport = PendingGMExport.ExportDirectProject(prepProj)
                val safeName = prepProj.itemName.lowercase().replace(" ", "_").replace(Regex("[^a-z0-9_]"), "")
                createDocumentLauncher.launch("${safeName}_potion_prep_card.pdf")
            },
            onDismissRequest = { craftMorePotionTarget = null }
        )
    }

    // Dialogs for Magic Submenu
    if (showCreateMagicDialog) {
        CreateMagicObjectDialog(
            characterSkills = CharacterSkills(),
            isGM = true,
            onCreateMagicObject = { newObj ->
                onUpdateGMMagicObjects(gmMagicObjects + newObj)
                showCreateMagicDialog = false
            },
            onCreateProject = { newProject ->
                showCreateMagicDialog = false
                pendingExport = PendingGMExport.ExportDirectProject(newProject)
                val safeName = newProject.itemName.lowercase().replace(" ", "_").replace(Regex("[^a-z0-9_]"), "")
                createDocumentLauncher.launch("${safeName}_project_card.pdf")
            },
            onDismissRequest = { showCreateMagicDialog = false }
        )
    }

    repairOverloadedTarget?.let { targetRune ->
        RepairOverloadedRuneDialog(
            rune = targetRune,
            onCreateRepairProject = { repairProj ->
                repairOverloadedTarget = null
                pendingExport = PendingGMExport.ExportDirectProject(repairProj)
                val safeName = repairProj.itemName.lowercase().replace(" ", "_").replace(Regex("[^a-z0-9_]"), "")
                createDocumentLauncher.launch("${safeName}_repair_card.pdf")
            },
            onDismissRequest = { repairOverloadedTarget = null }
        )
    }

    // Dialog for Encounters Submenu
    if (showCreateEncounterDialog) {
        CreateEncounterDialog(
            gmInventory = gmInventory,
            gmMagicObjects = gmMagicObjects,
            onCreateEncounter = { newEnc ->
                onCreateEncounter(newEnc)
                showCreateEncounterDialog = false
            },
            onDismissRequest = { showCreateEncounterDialog = false }
        )
    }
}
