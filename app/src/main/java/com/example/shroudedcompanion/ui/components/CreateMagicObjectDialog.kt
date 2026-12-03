package com.example.shroudedcompanion.ui.components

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.shroudedcompanion.data.model.AttributeKey
import com.example.shroudedcompanion.data.model.CharacterAttributes
import com.example.shroudedcompanion.data.model.CharacterBackground
import com.example.shroudedcompanion.data.model.CharacterSkills
import com.example.shroudedcompanion.data.model.CraftingProject
import com.example.shroudedcompanion.data.model.CraftingProjectType
import com.example.shroudedcompanion.data.model.MagicFrameDefinition
import com.example.shroudedcompanion.data.model.MagicGlyphDefinition
import com.example.shroudedcompanion.data.model.MagicObject
import com.example.shroudedcompanion.data.model.MagicType
import com.example.shroudedcompanion.data.model.RuneType
import com.example.shroudedcompanion.data.model.SkillCategory
import com.example.shroudedcompanion.data.model.SpellDuration
import com.example.shroudedcompanion.data.model.SpellRange
import com.example.shroudedcompanion.data.model.SpellShape
import com.example.shroudedcompanion.data.model.SpellShapeType
import com.example.shroudedcompanion.data.repository.MagicRepository
import com.example.shroudedcompanion.data.repository.SkillsRepository
import kotlin.math.ceil

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateMagicObjectDialog(
    characterSkills: CharacterSkills,
    characterAttributes: CharacterAttributes = CharacterAttributes(),
    characterBackground: CharacterBackground = CharacterBackground(),
    onCreateMagicObject: (MagicObject) -> Unit,
    onCreateProject: (CraftingProject) -> Unit,
    onDismissRequest: () -> Unit,
    isGM: Boolean = false
) {
    var name by remember { mutableStateOf("") }
    var magicType by remember { mutableStateOf(MagicType.SPELL) }
    var selectedRuneType by remember { mutableStateOf(RuneType.PERMANENT) }
    var showGlyphInfoSheet by remember { mutableStateOf(false) }

    val isRune = magicType == MagicType.RUNE
    val ignorePerks = isRune || isGM

    val allPerkIds = remember(characterSkills) {
        characterSkills.skillsMap.values.flatMap { it.selectedPerkIds }.toSet()
    }

    // Skill Filtering:
    // GM / Runes: all magic skills with available frames (ignoring perk & level requirements)
    // Character Spells: magic skills learned at level 1+ with available frames (checking perk requirements)
    val magicSkills = remember(characterSkills, magicType, allPerkIds, isGM) {
        if (ignorePerks) {
            SkillsRepository.ALL_SKILLS.filter { skill ->
                skill.category == SkillCategory.MAGIC &&
                        MagicRepository.getAvailableFramesForSkill(skill.id, emptySet(), ignorePerks = true).isNotEmpty()
            }.ifEmpty {
                SkillsRepository.ALL_SKILLS.filter { it.category == SkillCategory.MAGIC }
            }
        } else {
            SkillsRepository.ALL_SKILLS.filter { skill ->
                val state = characterSkills.getSkillState(skill.id)
                skill.category == SkillCategory.MAGIC &&
                        state.isSelected &&
                        state.level >= 1 &&
                        MagicRepository.getAvailableFramesForSkill(skill.id, allPerkIds, ignorePerks = false).isNotEmpty()
            }.ifEmpty {
                SkillsRepository.ALL_SKILLS.filter { skill ->
                    val state = characterSkills.getSkillState(skill.id)
                    skill.category == SkillCategory.MAGIC &&
                            state.isSelected &&
                            state.level >= 1
                }
            }
        }
    }

    var selectedSkill by remember(magicSkills) {
        mutableStateOf(magicSkills.firstOrNull() ?: SkillsRepository.ALL_SKILLS.first { it.category == SkillCategory.MAGIC })
    }

    val availableFrames = remember(selectedSkill, allPerkIds, ignorePerks) {
        MagicRepository.getAvailableFramesForSkill(selectedSkill.id, allPerkIds, ignorePerks = ignorePerks)
    }

    var selectedFrame by remember(availableFrames) {
        mutableStateOf(availableFrames.firstOrNull() ?: MagicFrameDefinition(
            id = "frame_generic",
            name = "${selectedSkill.name} Frame",
            associatedSkillId = selectedSkill.id
        ))
    }

    val availableGlyphs = remember(selectedFrame, allPerkIds, ignorePerks) {
        MagicRepository.getAvailableGlyphsForFrame(selectedFrame, allPerkIds, ignorePerks = ignorePerks)
    }

    var selectedGlyph by remember(availableGlyphs) {
        mutableStateOf(availableGlyphs.firstOrNull() ?: MagicGlyphDefinition(
            id = "glyph_generic",
            name = "${selectedSkill.name} Glyph",
            actionTemplate = "Applies {potency} magical effect",
            longDescription = "Generates magical energy associated with ${selectedSkill.name}."
        ))
    }

    var potency by remember { mutableIntStateOf(1) }
    var wrap by remember { mutableIntStateOf(0) }
    var crafterInt by remember { mutableIntStateOf(5) }
    var crafterRunesSkill by remember { mutableIntStateOf(5) }

    var selectedRange by remember(selectedGlyph) {
        mutableStateOf(selectedGlyph.allowedRanges.firstOrNull() ?: SpellRange.MELEE)
    }
    var selectedDuration by remember(selectedGlyph) {
        mutableStateOf(selectedGlyph.defaultDuration)
    }
    var selectedShapeType by remember(selectedGlyph) {
        mutableStateOf(selectedGlyph.fixedShape?.type ?: SpellShapeType.SINGLE_TARGET)
    }
    var shapeMeters by remember { mutableIntStateOf(1) }
    var userComment by remember { mutableStateOf("") }

    var isNameError by remember { mutableStateOf(false) }

    val powLevel = remember(characterAttributes, characterBackground) {
        characterAttributes.getCurrentValue(AttributeKey.POW, characterBackground.muscleComposition)
    }

    val associatedSkillLevel = remember(characterSkills, selectedSkill) {
        characterSkills.getSkillState(selectedSkill.id).level
    }

    val veilSkillLevel = remember(characterSkills) {
        characterSkills.getSkillState("scveil").level
    }

    val maxWrap = if (magicType == MagicType.SPELL) (if (isGM) 10 else veilSkillLevel) else 10

    if (wrap > maxWrap) {
        wrap = maxWrap
    }

    val effectivePow = if (isGM && magicType == MagicType.SPELL) crafterInt else powLevel
    val effectiveSkillLevel = if (isGM && magicType == MagicType.SPELL) crafterRunesSkill else associatedSkillLevel

    val calculatedCoh = remember(magicType, effectivePow, effectiveSkillLevel, crafterInt, crafterRunesSkill, potency, wrap, isGM) {
        if (magicType == MagicType.SPELL) {
            MagicRepository.calculateCoherenceForSpell(effectivePow, effectiveSkillLevel, potency, wrap)
        } else {
            MagicRepository.calculateCoherenceForRune(crafterInt, crafterRunesSkill, potency, wrap)
        }
    }

    val shape = remember(selectedShapeType, shapeMeters) {
        SpellShape(type = selectedShapeType, meters = if (selectedShapeType.isAreaOfEffect) shapeMeters else 0)
    }

    val autoShortDescription = remember(selectedGlyph, potency, selectedRange, selectedDuration, shape) {
        MagicRepository.generateShortDescription(
            glyph = selectedGlyph,
            potency = potency,
            range = selectedRange,
            duration = selectedDuration,
            shape = shape
        )
    }

    val calculatedStats = remember(selectedGlyph, potency, selectedRange, selectedDuration, shape, magicType, selectedRuneType, wrap) {
        MagicRepository.calculateMagicObjectStats(
            glyph = selectedGlyph,
            potency = potency,
            range = selectedRange,
            duration = selectedDuration,
            shape = shape,
            type = magicType,
            runeType = if (magicType == MagicType.RUNE) selectedRuneType else null,
            wrap = wrap
        )
    }

    fun buildMagicObject(): MagicObject {
        return MagicObject(
            name = name.trim(),
            type = magicType,
            runeType = if (magicType == MagicType.RUNE) selectedRuneType else null,
            associatedSkillId = selectedSkill.id,
            frameId = selectedFrame.id,
            glyphId = selectedGlyph.id,
            potency = potency,
            wrap = wrap,
            crafterInt = crafterInt,
            crafterRunesSkill = crafterRunesSkill,
            coherence = calculatedCoh,
            range = selectedRange,
            duration = selectedDuration,
            shape = shape,
            sv = calculatedStats.sv,
            dc = calculatedStats.dc,
            cv = calculatedStats.cv,
            craftCost = calculatedStats.craftCost,
            shortDescription = autoShortDescription,
            longDescription = selectedGlyph.longDescription,
            userComment = userComment.trim()
        )
    }

    fun submitAsObject() {
        if (name.isBlank()) {
            isNameError = true
            return
        }
        val obj = buildMagicObject()
        onCreateMagicObject(obj)
    }

    fun submitAsProject() {
        if (name.isBlank()) {
            isNameError = true
            return
        }
        val obj = buildMagicObject()
        val desc = "Rune (${selectedRuneType.displayName}): ${obj.name} (${selectedSkill.name}) - ${obj.shortDescription} [SV ${obj.sv}]"

        val project = CraftingProject(
            name = "Create Rune: ${obj.name}",
            itemName = obj.name,
            projectType = CraftingProjectType.CREATION,
            skillId = "craft_magic",
            dc = if (obj.dc > 0) obj.dc else 10,
            cv = if (obj.cv > 0) obj.cv else 50,
            craftCost = obj.craftCost,
            description = desc,
            progress = 0
        )
        onCreateProject(project)
    }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Create ${magicType.displayName}") },
                    navigationIcon = {
                        IconButton(onClick = onDismissRequest) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (isNameError && it.isNotBlank()) isNameError = false
                    },
                    label = { Text("Name *") },
                    isError = isNameError,
                    supportingText = {
                        if (isNameError) Text("Name is required", color = MaterialTheme.colorScheme.error)
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Magic Type Selector: Spell vs Rune
                Text(
                    text = "Magic Object Type",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectableGroup()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = magicType == MagicType.SPELL,
                        onClick = { magicType = MagicType.SPELL }
                    )
                    Text(text = "Spell", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(end = 16.dp))

                    RadioButton(
                        selected = magicType == MagicType.RUNE,
                        onClick = { magicType = MagicType.RUNE }
                    )
                    Text(text = "Rune", style = MaterialTheme.typography.bodyMedium)
                }

                if (magicType == MagicType.RUNE) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Rune Type",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectableGroup()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedRuneType == RuneType.PERMANENT,
                            onClick = { selectedRuneType = RuneType.PERMANENT }
                        )
                        Text(text = "Permanent", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(end = 16.dp))

                        RadioButton(
                            selected = selectedRuneType == RuneType.SINGLE_USE,
                            onClick = { selectedRuneType = RuneType.SINGLE_USE }
                        )
                        Text(text = "Single-Use", style = MaterialTheme.typography.bodyMedium)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Associated Skill Selector
                Text(
                    text = "Associated Magic Skill ${if (magicType == MagicType.SPELL) "(Learned)" else "(All Magic Skills)"}",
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
                    magicSkills.forEach { skill ->
                        val isSelected = selectedSkill.id == skill.id
                        Card(
                            modifier = Modifier.clickable { selectedSkill = skill },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = skill.name,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Frame Selection
                Text(
                    text = "Magic Frame",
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
                    availableFrames.forEach { frame ->
                        val isSelected = selectedFrame.id == frame.id
                        Card(
                            modifier = Modifier.clickable { selectedFrame = frame },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceContainerHigh
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = frame.name,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Glyph Selection
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Magic Glyph (Effect)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(
                        onClick = { showGlyphInfoSheet = true },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Glyph Info",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Column(modifier = Modifier.fillMaxWidth()) {
                    availableGlyphs.forEach { glyph ->
                        val isSelected = selectedGlyph.id == glyph.id
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clickable { selectedGlyph = glyph },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = glyph.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (glyph.damageType != null) {
                                        Text(
                                            text = glyph.damageType.displayName,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Potency Stepper
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Potency: ",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(
                        onClick = { if (potency > 1) potency-- },
                        enabled = potency > 1,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease Potency", modifier = Modifier.size(16.dp))
                    }

                    Text(
                        text = "$potency",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )

                    IconButton(
                        onClick = { potency++ },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Increase Potency", modifier = Modifier.size(16.dp))
                    }
                }

                // Wrap & Coherence Section (Directly below Potency)
                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                        Text(
                            text = "Coherence (Coh) & Wrap",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        if (magicType == MagicType.SPELL) {
                            if (isGM) {
                                // Caster POW
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = "Caster POW Ability: ", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                    IconButton(onClick = { if (crafterInt > 1) crafterInt-- }, enabled = crafterInt > 1, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Default.Remove, contentDescription = "Decrease POW", modifier = Modifier.size(14.dp))
                                    }
                                    Text(text = "$crafterInt", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp))
                                    IconButton(onClick = { if (crafterInt < 13) crafterInt++ }, enabled = crafterInt < 13, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Default.Add, contentDescription = "Increase POW", modifier = Modifier.size(14.dp))
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                // Caster Skill Level
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = "Caster Magic Skill Level: ", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                    IconButton(onClick = { if (crafterRunesSkill > 1) crafterRunesSkill-- }, enabled = crafterRunesSkill > 1, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Default.Remove, contentDescription = "Decrease Skill Lvl", modifier = Modifier.size(14.dp))
                                    }
                                    Text(text = "$crafterRunesSkill", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp))
                                    IconButton(onClick = { if (crafterRunesSkill < 10) crafterRunesSkill++ }, enabled = crafterRunesSkill < 10, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Default.Add, contentDescription = "Increase Skill Lvl", modifier = Modifier.size(14.dp))
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                // Wrap
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = "Wrap (0 - 10): ", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                    IconButton(onClick = { if (wrap > 0) wrap-- }, enabled = wrap > 0, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Default.Remove, contentDescription = "Decrease Wrap", modifier = Modifier.size(14.dp))
                                    }
                                    Text(text = "$wrap", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp))
                                    IconButton(onClick = { if (wrap < 10) wrap++ }, enabled = wrap < 10, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Default.Add, contentDescription = "Increase Wrap", modifier = Modifier.size(14.dp))
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Wrap ($wrap / Max Veil Lvl: $veilSkillLevel)",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (veilSkillLevel == 0) {
                                            Text(
                                                text = "Requires Veil skill (scveil) to use Wrap",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.outline
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = { if (wrap > 0) wrap-- },
                                        enabled = wrap > 0,
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = "Decrease Wrap", modifier = Modifier.size(14.dp))
                                    }

                                    Text(
                                        text = "$wrap",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )

                                    IconButton(
                                        onClick = { if (wrap < maxWrap) wrap++ },
                                        enabled = wrap < maxWrap,
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Increase Wrap", modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                        } else {
                            // Crafter INT
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "Crafter INT Ability: ", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                IconButton(onClick = { if (crafterInt > 1) crafterInt-- }, enabled = crafterInt > 1, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Default.Remove, contentDescription = "Decrease INT", modifier = Modifier.size(14.dp))
                                }
                                Text(text = "$crafterInt", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp))
                                IconButton(onClick = { if (crafterInt < 13) crafterInt++ }, enabled = crafterInt < 13, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Default.Add, contentDescription = "Increase INT", modifier = Modifier.size(14.dp))
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            // Crafter Runes Skill
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "Crafter Runes Skill Level: ", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                IconButton(onClick = { if (crafterRunesSkill > 1) crafterRunesSkill-- }, enabled = crafterRunesSkill > 1, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Default.Remove, contentDescription = "Decrease Runes Skill", modifier = Modifier.size(14.dp))
                                }
                                Text(text = "$crafterRunesSkill", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp))
                                IconButton(onClick = { if (crafterRunesSkill < 10) crafterRunesSkill++ }, enabled = crafterRunesSkill < 10, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Default.Add, contentDescription = "Increase Runes Skill", modifier = Modifier.size(14.dp))
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            // Wrap
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "Wrap (0 - 10): ", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                IconButton(onClick = { if (wrap > 0) wrap-- }, enabled = wrap > 0, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Default.Remove, contentDescription = "Decrease Wrap", modifier = Modifier.size(14.dp))
                                }
                                Text(text = "$wrap", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp))
                                IconButton(onClick = { if (wrap < 10) wrap++ }, enabled = wrap < 10, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Default.Add, contentDescription = "Increase Wrap", modifier = Modifier.size(14.dp))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Coherence (Coh): $calculatedCoh",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Range Selector
                Text(
                    text = "Range",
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
                    SpellRange.entries.forEach { range ->
                        val isAllowed = selectedGlyph.allowedRanges.contains(range)
                        val isSelected = selectedRange == range
                        Card(
                            modifier = Modifier.clickable(enabled = isAllowed) { selectedRange = range },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primary else if (isAllowed) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceVariant
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = range.displayName,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else if (isAllowed) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Duration Selector
                Text(
                    text = "Duration",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                val availableDurations = remember(selectedGlyph) {
                    SpellDuration.entries.filter { it.ordinal >= selectedGlyph.defaultDuration.ordinal }
                }
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    availableDurations.forEach { duration ->
                        val isSelected = selectedDuration == duration
                        Card(
                            modifier = Modifier.clickable { selectedDuration = duration },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceContainerHigh
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = duration.displayName,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Shape & Area of Effect Selector
                Text(
                    text = "Shape / Area of Effect",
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
                    SpellShapeType.entries.forEach { sType ->
                        val isSelected = selectedShapeType == sType
                        val isFixed = selectedGlyph.fixedShape != null
                        Card(
                            modifier = Modifier.clickable(enabled = !isFixed) { selectedShapeType = sType },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.surfaceContainerHigh
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = sType.displayName,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                if (selectedShapeType.isAreaOfEffect) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Area Size (meters): ", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        IconButton(onClick = { if (shapeMeters > 1) shapeMeters-- }, enabled = shapeMeters > 1, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease Meters", modifier = Modifier.size(14.dp))
                        }
                        Text(text = "$shapeMeters m", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                        IconButton(onClick = { shapeMeters++ }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Add, contentDescription = "Increase Meters", modifier = Modifier.size(14.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Auto-Generated Short Description Preview Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Auto-Generated Effect Summary:",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { showGlyphInfoSheet = true }, modifier = Modifier.size(20.dp)) {
                                Icon(Icons.Default.Info, contentDescription = "Long Description Info", tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(16.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = autoShortDescription, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Custom User Comment
                OutlinedTextField(
                    value = userComment,
                    onValueChange = { userComment = it },
                    label = { Text("Custom Notes / Comments") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Live Calculated Stats Preview Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                        Text(text = "Calculated ${if (magicType == MagicType.RUNE) selectedRuneType.displayName else magicType.displayName} Stats", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = "Spellcasting Value (SV): ${calculatedStats.sv}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(text = "Coherence (Coh): $calculatedCoh", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        if (magicType == MagicType.RUNE) {
                            val mpCost = maxOf(1, ceil(calculatedStats.sv / 5.0).toInt())
                            Text(text = "MP Cost: $mpCost MP", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            if (selectedRuneType == RuneType.PERMANENT) {
                                Text(text = "Complexity: ${calculatedStats.dc}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            }
                            Text(text = "Crafting: DC ${calculatedStats.dc} | CV ${calculatedStats.cv}", style = MaterialTheme.typography.bodySmall)
                            Text(text = "Craft Cost: ${calculatedStats.craftCost} Ł", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Bottom Action Row
                val isSaveEnabled = name.isNotBlank()

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (magicType == MagicType.RUNE) {
                        OutlinedButton(
                            onClick = { submitAsProject() },
                            enabled = isSaveEnabled,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Save as Project")
                        }
                    }

                    Button(
                        onClick = { submitAsObject() },
                        enabled = isSaveEnabled,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save ${magicType.displayName}")
                    }
                }
            }
        }
    }

    if (showGlyphInfoSheet) {
        GlyphInfoBottomSheet(
            glyphName = selectedGlyph.name,
            frameName = selectedFrame.name,
            skillName = selectedSkill.name,
            damageTypeName = selectedGlyph.damageType?.displayName,
            longDescription = selectedGlyph.longDescription,
            onDismissRequest = { showGlyphInfoSheet = false }
        )
    }
}
