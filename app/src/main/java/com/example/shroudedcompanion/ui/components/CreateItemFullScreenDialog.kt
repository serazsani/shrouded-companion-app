package com.example.shroudedcompanion.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.shroudedcompanion.data.model.ArmorTrait
import com.example.shroudedcompanion.data.model.ArmorTraitCategory
import com.example.shroudedcompanion.data.model.ArmorType
import com.example.shroudedcompanion.data.model.AttributeKey
import com.example.shroudedcompanion.data.model.BatterySize
import com.example.shroudedcompanion.data.model.BatteryTrait
import com.example.shroudedcompanion.data.model.CharacterProfile
import com.example.shroudedcompanion.data.model.CraftingProject
import com.example.shroudedcompanion.data.model.CraftingProjectType
import com.example.shroudedcompanion.data.model.DamageReduction
import com.example.shroudedcompanion.data.model.InventoryItem
import com.example.shroudedcompanion.data.model.ItemCategory
import com.example.shroudedcompanion.data.model.ItemTier
import com.example.shroudedcompanion.data.model.ShieldSize
import com.example.shroudedcompanion.data.model.ShieldTrait
import com.example.shroudedcompanion.data.model.SkillCategory
import com.example.shroudedcompanion.data.model.SpellRange
import com.example.shroudedcompanion.data.model.SpellShape
import com.example.shroudedcompanion.data.model.SpellShapeType
import com.example.shroudedcompanion.data.model.ToolSize
import com.example.shroudedcompanion.data.model.ToolTrait
import com.example.shroudedcompanion.data.model.WeaponDamageType
import com.example.shroudedcompanion.data.model.WeaponSize
import com.example.shroudedcompanion.data.model.WeaponTrait
import com.example.shroudedcompanion.data.model.WeaponTraitCategory
import com.example.shroudedcompanion.data.model.WeaponType
import com.example.shroudedcompanion.data.repository.AccessoryRepository
import com.example.shroudedcompanion.data.repository.ArmorRepository
import com.example.shroudedcompanion.data.repository.ArtCopyTier
import com.example.shroudedcompanion.data.repository.BatteryRepository
import com.example.shroudedcompanion.data.repository.DisguiseTier
import com.example.shroudedcompanion.data.repository.ForgeryRepository
import com.example.shroudedcompanion.data.repository.ForgeryTrait
import com.example.shroudedcompanion.data.repository.ForgeryType
import com.example.shroudedcompanion.data.repository.MagicRepository
import com.example.shroudedcompanion.data.repository.OriginalArtQuality
import com.example.shroudedcompanion.data.repository.PoisonEffectType
import com.example.shroudedcompanion.data.repository.PoisonTargetType
import com.example.shroudedcompanion.data.repository.PotionRepository
import com.example.shroudedcompanion.data.repository.PotionTrait
import com.example.shroudedcompanion.data.repository.PotionType
import com.example.shroudedcompanion.data.repository.SecurityItemTier
import com.example.shroudedcompanion.data.repository.SkillsRepository
import com.example.shroudedcompanion.data.repository.ToolRepository
import com.example.shroudedcompanion.data.repository.WeaponsRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateItemFullScreenDialog(
    category: ItemCategory,
    character: CharacterProfile? = null,
    onCreateItem: (InventoryItem) -> Unit,
    onCreateProject: (CraftingProject) -> Unit,
    onDismissRequest: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var weightText by remember { mutableStateOf("1") }
    var valueText by remember { mutableStateOf("10") }
    var capacityText by remember { mutableStateOf("100") }
    var binding by remember { mutableStateOf("") }
    var toolProperties by remember { mutableStateOf("") }
    var spellIdText by remember { mutableStateOf("") }

    // Weapon-specific States
    var weaponType by remember { mutableStateOf(WeaponType.MELEE) }
    var weaponSize by remember { mutableStateOf(WeaponSize.ONE_HANDED) }
    var weaponDamageType by remember { mutableStateOf<WeaponDamageType?>(WeaponDamageType.SLASHING) }
    var selectedTier by remember { mutableStateOf(ItemTier.BASIC) }
    var selectedWeaponTraits by remember { mutableStateOf<List<WeaponTrait>>(emptyList()) }

    // Armor & Shield States
    var isShieldChoice by remember { mutableStateOf(false) } // false = Armor, true = Shield
    var armorType by remember { mutableStateOf(ArmorType.SOFT) }
    var shieldSize by remember { mutableStateOf(ShieldSize.MEDIUM) }
    var selectedArmorTraits by remember { mutableStateOf<List<ArmorTrait>>(emptyList()) }
    var selectedShieldTraits by remember { mutableStateOf<List<ShieldTrait>>(emptyList()) }

    // Battery States
    var selectedBatterySize by remember { mutableStateOf(BatterySize.SMALL) }
    var selectedBatteryTrait by remember { mutableStateOf<BatteryTrait?>(null) }

    // Tool States
    var selectedToolSize by remember { mutableStateOf(ToolSize.PORTABLE) }
    var selectedToolTraits by remember { mutableStateOf<List<ToolTrait>>(emptyList()) }
    val nonCombatNonMagicSkills = remember {
        SkillsRepository.ALL_SKILLS.filter { it.category != SkillCategory.COMBAT && it.category != SkillCategory.MAGIC }
    }
    var selectedToolSkillIds by remember {
        mutableStateOf(if (nonCombatNonMagicSkills.isNotEmpty()) listOf(nonCombatNonMagicSkills.first().id) else emptyList())
    }

    // Forgery States
    val initialInt = remember(character) {
        character?.attributes?.getCurrentValue(AttributeKey.INT, character.background.muscleComposition) ?: 5
    }
    val initialForgerySkill = remember(character) {
        character?.skills?.getSkillState("forgery")?.level ?: 0
    }

    var forgeryType by remember { mutableStateOf(ForgeryType.DISGUISE) }
    var disguiseTier by remember { mutableStateOf(DisguiseTier.FALSE_IDENTITY) }
    var artCopyTier by remember { mutableStateOf(ArtCopyTier.STYLE_COPY) }
    var securityItemTier by remember { mutableStateOf(SecurityItemTier.MINIMAL) }
    var originalArtQuality by remember { mutableStateOf(OriginalArtQuality.ROUGH) }
    var originalArtSkillLevel by remember { mutableIntStateOf(5) }
    var crafterInt by remember { mutableIntStateOf(initialInt) }
    var crafterForgerySkill by remember { mutableIntStateOf(initialForgerySkill) }
    var revealDcBonus by remember { mutableIntStateOf(0) }
    var selectedForgeryTraits by remember { mutableStateOf<List<ForgeryTrait>>(emptyList()) }

    // Potion States
    val initialPotionsSkill = remember(character) {
        val lvl = character?.skills?.getSkillState("potions")?.level ?: 5
        if (lvl > 0) lvl else 5
    }
    val initialHasLastingEffects = remember(character) {
        character?.skills?.getSkillState("potions")?.selectedPerkIds?.contains("potions5a") ?: false
    }
    val initialHasMedicant = remember(character) {
        character?.skills?.getSkillState("potions")?.selectedPerkIds?.contains("potions5b") ?: false
    }
    val initialHasPotent = remember(character) {
        character?.skills?.getSkillState("potions")?.selectedPerkIds?.contains("potions10a") ?: false
    }
    val initialHasHarmacist = remember(character) {
        character?.skills?.getSkillState("potions")?.selectedPerkIds?.contains("potions10b") ?: false
    }

    var crafterPotionsSkill by remember { mutableIntStateOf(initialPotionsSkill) }
    var perkLastingEffects by remember { mutableStateOf(initialHasLastingEffects) }
    var perkMedicant by remember { mutableStateOf(initialHasMedicant) }
    var perkPotent by remember { mutableStateOf(initialHasPotent) }
    var perkHarmacist by remember { mutableStateOf(initialHasHarmacist) }

    var potionType by remember { mutableStateOf(PotionType.SPELL_EMULATION) }
    var potionPortionCount by remember { mutableIntStateOf(1) }
    var potionResistanceDcBonus by remember { mutableIntStateOf(1) }
    var selectedPotionTraits by remember { mutableStateOf<List<PotionTrait>>(emptyList()) }

    // Spell Emulation Potion States
    var selectedMagicFrameId by remember {
        mutableStateOf(MagicRepository.ALL_MAGIC_FRAMES.firstOrNull()?.id ?: "")
    }
    val selectedMagicFrame = remember(selectedMagicFrameId) {
        MagicRepository.ALL_MAGIC_FRAMES.find { it.id == selectedMagicFrameId } ?: MagicRepository.ALL_MAGIC_FRAMES.first()
    }
    var selectedGlyphId by remember(selectedMagicFrame) {
        mutableStateOf(selectedMagicFrame.glyphs.firstOrNull()?.id ?: "")
    }
    val selectedGlyph = remember(selectedMagicFrame, selectedGlyphId) {
        selectedMagicFrame.glyphs.find { it.id == selectedGlyphId } ?: selectedMagicFrame.glyphs.first()
    }
    var potionSpellPotency by remember { mutableIntStateOf(1) }
    var potionSpellDuration by remember(selectedGlyph) {
        mutableStateOf(selectedGlyph.defaultDuration)
    }

    // Magic Storing Potion States
    var potionSvLimit by remember { mutableIntStateOf(25) }

    // Poison States
    var poisonEffect by remember { mutableStateOf(PoisonEffectType.DISADVANTAGE_PER_3_POTENCY_SKILL) }
    var poisonPotency by remember { mutableIntStateOf(1) }
    var poisonSelectedSkillId by remember {
        mutableStateOf(SkillsRepository.ALL_SKILLS.firstOrNull()?.id ?: "")
    }
    var poisonSelectedSkillGroup by remember { mutableStateOf(SkillCategory.GENERAL) }
    var poisonSelectedAttribute by remember { mutableStateOf(AttributeKey.STR) }

    // Alcohol States
    var alcoholTaste by remember { mutableIntStateOf(5) }
    var alcoholPerOz by remember { mutableDoubleStateOf(0.5) }
    var alcoholPortionSizeOz by remember { mutableDoubleStateOf(6.0) }

    // Elemental DR Point Allocations (for Soft Armor / Shields)
    var drFire by remember { mutableIntStateOf(0) }
    var drIce by remember { mutableIntStateOf(0) }
    var drElectric by remember { mutableIntStateOf(0) }
    var drLight by remember { mutableIntStateOf(0) }
    var drShadow by remember { mutableIntStateOf(0) }

    var isNameError by remember { mutableStateOf(false) }

    // Auto-generated Battery Name
    val autoBatteryName = remember(selectedTier, selectedBatterySize, selectedBatteryTrait) {
        buildString {
            append(selectedTier.displayName)
            append(" ")
            append(selectedBatterySize.displayName)
            if (selectedBatteryTrait != null) {
                append(" ")
                append(selectedBatteryTrait!!.name)
            }
            append(" Battery")
        }
    }

    // Allowed sizes based on weapon type
    val allowedSizesForType = remember(weaponType) {
        when (weaponType) {
            WeaponType.UNARMED, WeaponType.DART_GUN -> listOf(WeaponSize.ONE_HANDED)
            WeaponType.BOW -> listOf(WeaponSize.TWO_HANDED, WeaponSize.HEAVY)
            else -> listOf(WeaponSize.ONE_HANDED, WeaponSize.TWO_HANDED, WeaponSize.HEAVY)
        }
    }

    val physicalDamageTypes = remember {
        listOf(
            WeaponDamageType.BLUDGEONING,
            WeaponDamageType.PIERCING,
            WeaponDamageType.SLASHING
        )
    }

    if (!allowedSizesForType.contains(weaponSize)) {
        weaponSize = allowedSizesForType.first()
    }

    // Calculations
    val calculatedWeaponStats = remember(weaponType, weaponSize, weaponDamageType, selectedTier, selectedWeaponTraits) {
        if (category == ItemCategory.WEAPONS) {
            WeaponsRepository.calculateWeaponStats(
                type = weaponType,
                size = weaponSize,
                damageType = if (weaponType == WeaponType.MELEE) weaponDamageType else null,
                tier = selectedTier,
                selectedTraits = selectedWeaponTraits
            )
        } else null
    }

    val calculatedArmorStats = remember(armorType, selectedTier, selectedArmorTraits) {
        if (category == ItemCategory.ARMOR_SHIELDS && !isShieldChoice) {
            ArmorRepository.calculateArmorStats(armorType, selectedTier, selectedArmorTraits)
        } else null
    }

    val calculatedShieldStats = remember(shieldSize, selectedTier, selectedShieldTraits) {
        if (category == ItemCategory.ARMOR_SHIELDS && isShieldChoice) {
            ArmorRepository.calculateShieldStats(shieldSize, selectedTier, selectedShieldTraits)
        } else null
    }

    val calculatedBatteryStats = remember(selectedTier, selectedBatterySize, selectedBatteryTrait) {
        if (category == ItemCategory.BATTERIES) {
            BatteryRepository.calculateBatteryStats(selectedTier, selectedBatterySize, selectedBatteryTrait)
        } else null
    }

    val calculatedAccessoryStats = remember(selectedTier) {
        if (category == ItemCategory.ACCESSORIES) {
            AccessoryRepository.calculateAccessoryStats(selectedTier)
        } else null
    }

    val calculatedToolStats = remember(selectedToolSize, selectedTier, selectedToolTraits) {
        if (category == ItemCategory.TOOLS) {
            ToolRepository.calculateToolStats(selectedToolSize, selectedTier, selectedToolTraits)
        } else null
    }

    val baseRevealDc = remember(crafterInt, crafterForgerySkill) { crafterInt + crafterForgerySkill }
    val calculatedForgeryStats = remember(
        category, forgeryType, disguiseTier, artCopyTier, securityItemTier,
        originalArtQuality, originalArtSkillLevel, baseRevealDc, revealDcBonus, selectedForgeryTraits
    ) {
        if (category == ItemCategory.FORGERY) {
            ForgeryRepository.calculateForgeryStats(
                type = forgeryType,
                disguiseTier = disguiseTier,
                artCopyTier = artCopyTier,
                securityTier = securityItemTier,
                originalArtQuality = originalArtQuality,
                originalArtSkillLevel = originalArtSkillLevel,
                baseRevealDc = baseRevealDc,
                revealDcBonus = revealDcBonus,
                selectedTraits = selectedForgeryTraits
            )
        } else null
    }

    val calculatedPotionStats = remember(
        category, potionType, potionPortionCount, potionResistanceDcBonus, selectedPotionTraits,
        selectedMagicFrame, selectedGlyph, potionSpellPotency, potionSpellDuration,
        potionSvLimit, poisonEffect, poisonPotency, poisonSelectedSkillId, poisonSelectedSkillGroup,
        poisonSelectedAttribute, alcoholTaste, alcoholPerOz, alcoholPortionSizeOz,
        crafterInt, crafterPotionsSkill, perkLastingEffects, perkMedicant, perkPotent, perkHarmacist
    ) {
        if (category == ItemCategory.POTIONS) {
            when (potionType) {
                PotionType.SPELL_EMULATION -> {
                    val associatedSkill = SkillsRepository.ALL_SKILLS.find { it.id == selectedMagicFrame.associatedSkillId }
                    val skillDiff = associatedSkill?.baseDifficulty ?: 1.0

                    val durationInc = kotlin.math.max(0, potionSpellDuration.ordinal - selectedGlyph.defaultDuration.ordinal)

                    val magicStatsBase = MagicRepository.calculateMagicObjectStats(
                        glyph = selectedGlyph,
                        potency = potionSpellPotency,
                        range = SpellRange.MELEE,
                        duration = selectedGlyph.defaultDuration,
                        shape = SpellShape(type = SpellShapeType.SINGLE_TARGET, meters = 0),
                        type = com.example.shroudedcompanion.data.model.MagicType.SPELL,
                        wrap = 0
                    )
                    val baseSv = magicStatsBase.sv

                    val magicStatsFull = MagicRepository.calculateMagicObjectStats(
                        glyph = selectedGlyph,
                        potency = potionSpellPotency,
                        range = SpellRange.MELEE,
                        duration = potionSpellDuration,
                        shape = SpellShape(type = SpellShapeType.SINGLE_TARGET, meters = 0),
                        type = com.example.shroudedcompanion.data.model.MagicType.SPELL,
                        wrap = 0
                    )
                    val totalSv = magicStatsFull.sv
                    val durationSvMod = kotlin.math.max(0, totalSv - baseSv)

                    val autoDesc = MagicRepository.generateShortDescription(
                        glyph = selectedGlyph,
                        potency = potionSpellPotency,
                        range = SpellRange.MELEE,
                        duration = potionSpellDuration,
                        shape = SpellShape(type = SpellShapeType.SINGLE_TARGET, meters = 0)
                    )

                    PotionRepository.calculateSpellEmulationStats(
                        totalSv = totalSv,
                        svPerPotency = selectedGlyph.baseSvPerPotency,
                        skillDifficulty = skillDiff,
                        durationIncrement = durationInc,
                        durationSvMod = durationSvMod,
                        potency = potionSpellPotency,
                        resistanceDcBonus = potionResistanceDcBonus,
                        crafterInt = crafterInt,
                        crafterPotionsSkill = crafterPotionsSkill,
                        hasLastingEffects = perkLastingEffects,
                        hasPotent = perkPotent,
                        hasHarmacist = perkHarmacist,
                        spellShortDescription = autoDesc,
                        selectedTraits = selectedPotionTraits
                    )
                }
                PotionType.MAGIC_STORING -> {
                    PotionRepository.calculateMagicStoringStats(
                        svLimit = potionSvLimit,
                        resistanceDcBonus = potionResistanceDcBonus,
                        crafterInt = crafterInt,
                        crafterPotionsSkill = crafterPotionsSkill,
                        hasPotent = perkPotent,
                        hasHarmacist = perkHarmacist,
                        selectedTraits = selectedPotionTraits
                    )
                }
                PotionType.POISON -> {
                    val targetName = when (poisonEffect.targetType) {
                        PoisonTargetType.SPECIFIC_SKILL -> SkillsRepository.getSkillById(poisonSelectedSkillId)?.name ?: "skill"
                        PoisonTargetType.SKILL_GROUP -> poisonSelectedSkillGroup.displayName
                        PoisonTargetType.ATTRIBUTE -> poisonSelectedAttribute.fullName
                        PoisonTargetType.NONE -> ""
                    }
                    PotionRepository.calculatePoisonStats(
                        potency = poisonPotency,
                        poisonEffect = poisonEffect,
                        targetName = targetName,
                        resistanceDcBonus = potionResistanceDcBonus,
                        crafterInt = crafterInt,
                        crafterPotionsSkill = crafterPotionsSkill,
                        hasPotent = perkPotent,
                        hasHarmacist = perkHarmacist,
                        selectedTraits = selectedPotionTraits
                    )
                }
                PotionType.ALCOHOL -> {
                    PotionRepository.calculateAlcoholStats(
                        taste = alcoholTaste,
                        alcoholPerOz = alcoholPerOz,
                        portionSizeOz = alcoholPortionSizeOz
                    )
                }
            }
        } else null
    }

    val availableElementalDrPool = when (category) {
        ItemCategory.ARMOR_SHIELDS if !isShieldChoice -> calculatedArmorStats?.elementalDrPool ?: 0
        ItemCategory.ARMOR_SHIELDS if isShieldChoice -> calculatedShieldStats?.elementalDrPool ?: 0
        else -> 0
    }

    val totalAllocatedElementalDr = drFire + drIce + drElectric + drLight + drShadow
    val isElementalDrPoolFullyAllocated = availableElementalDrPool == 0 || totalAllocatedElementalDr == availableElementalDrPool

    fun buildItem(): InventoryItem {
        val finalName = if (category == ItemCategory.BATTERIES) autoBatteryName else name.trim()

        return when (category) {
            ItemCategory.WEAPONS if calculatedWeaponStats != null -> {
                InventoryItem(
                    name = finalName,
                    category = ItemCategory.WEAPONS,
                    tier = selectedTier,
                    weight = calculatedWeaponStats.weight,
                    value = calculatedWeaponStats.buyCost,
                    weaponType = weaponType,
                    weaponSize = weaponSize,
                    weaponDamageType = calculatedWeaponStats.damageType,
                    selectedTraitIds = selectedWeaponTraits.map { it.id },
                    associatedSkillId = calculatedWeaponStats.associatedSkillId,
                    spellId = if (spellIdText.isNotBlank()) spellIdText.trim() else null,
                    cv = calculatedWeaponStats.cv,
                    dc = calculatedWeaponStats.dc,
                    craftCost = calculatedWeaponStats.craftCost
                )
            }
            ItemCategory.ARMOR_SHIELDS if !isShieldChoice && calculatedArmorStats != null -> {
                val dr = DamageReduction(
                    physical = calculatedArmorStats.physicalDr,
                    universal = calculatedArmorStats.universalDr,
                    fire = drFire,
                    ice = drIce,
                    electric = drElectric,
                    light = drLight,
                    shadow = drShadow
                )
                InventoryItem(
                    name = finalName,
                    category = ItemCategory.ARMOR_SHIELDS,
                    tier = selectedTier,
                    weight = calculatedArmorStats.weight,
                    value = calculatedArmorStats.buyCost,
                    armorType = armorType,
                    damageReduction = dr,
                    selectedTraitIds = selectedArmorTraits.map { it.id },
                    spellId = if (spellIdText.isNotBlank()) spellIdText.trim() else null,
                    cv = calculatedArmorStats.cv,
                    dc = calculatedArmorStats.dc,
                    craftCost = calculatedArmorStats.craftCost
                )
            }
            ItemCategory.ARMOR_SHIELDS if isShieldChoice && calculatedShieldStats != null -> {
                val dr = DamageReduction(
                    fire = drFire,
                    ice = drIce,
                    electric = drElectric,
                    light = drLight,
                    shadow = drShadow
                )
                InventoryItem(
                    name = finalName,
                    category = ItemCategory.ARMOR_SHIELDS,
                    tier = selectedTier,
                    weight = calculatedShieldStats.weight,
                    value = calculatedShieldStats.buyCost,
                    shieldSize = shieldSize,
                    shieldValue = calculatedShieldStats.shieldValue,
                    damageReduction = dr,
                    selectedTraitIds = selectedShieldTraits.map { it.id },
                    associatedSkillId = "shields",
                    spellId = if (spellIdText.isNotBlank()) spellIdText.trim() else null,
                    cv = calculatedShieldStats.cv,
                    dc = calculatedShieldStats.dc,
                    craftCost = calculatedShieldStats.craftCost
                )
            }
            ItemCategory.BATTERIES if calculatedBatteryStats != null -> {
                InventoryItem(
                    name = finalName,
                    category = ItemCategory.BATTERIES,
                    tier = selectedTier,
                    weight = calculatedBatteryStats.weight,
                    value = calculatedBatteryStats.buyCost,
                    batterySize = selectedBatterySize,
                    bindingValue = calculatedBatteryStats.binding,
                    mpCapacity = calculatedBatteryStats.mpCapacity,
                    selectedTraitIds = selectedBatteryTrait?.let { listOf(it.id) } ?: emptyList(),
                    cv = calculatedBatteryStats.cv,
                    dc = calculatedBatteryStats.dc,
                    craftCost = calculatedBatteryStats.craftCost
                )
            }
            ItemCategory.ACCESSORIES if calculatedAccessoryStats != null -> {
                InventoryItem(
                    name = finalName,
                    category = ItemCategory.ACCESSORIES,
                    tier = selectedTier,
                    weight = 0,
                    value = calculatedAccessoryStats.buyCost,
                    capacity = calculatedAccessoryStats.runeCapacity,
                    spellId = if (spellIdText.isNotBlank()) spellIdText.trim() else null,
                    cv = calculatedAccessoryStats.cv,
                    dc = calculatedAccessoryStats.dc,
                    craftCost = calculatedAccessoryStats.craftCost
                )
            }
            ItemCategory.TOOLS if calculatedToolStats != null -> {
                val extraCount = selectedToolTraits.count { it.allowsExtraSkill }
                val requiredSkillsCount = 1 + extraCount
                val effectiveSkills = selectedToolSkillIds.take(requiredSkillsCount).ifEmpty {
                    if (nonCombatNonMagicSkills.isNotEmpty()) listOf(nonCombatNonMagicSkills.first().id) else emptyList()
                }
                InventoryItem(
                    name = finalName,
                    category = ItemCategory.TOOLS,
                    tier = selectedTier,
                    weight = 0,
                    value = calculatedToolStats.buyCost,
                    toolSize = selectedToolSize,
                    toolSkillIds = effectiveSkills,
                    associatedSkillId = effectiveSkills.firstOrNull(),
                    skillBonus = calculatedToolStats.skillBonus,
                    selectedTraitIds = selectedToolTraits.map { it.id },
                    spellId = if (spellIdText.isNotBlank()) spellIdText.trim() else null,
                    cv = calculatedToolStats.cv,
                    dc = calculatedToolStats.dc,
                    craftCost = calculatedToolStats.craftCost
                )
            }
            ItemCategory.FORGERY if calculatedForgeryStats != null -> {
                val equivalentItemTier = when (forgeryType) {
                    ForgeryType.DISGUISE -> disguiseTier.equivalentItemTier
                    ForgeryType.ART_COPY -> artCopyTier.equivalentItemTier
                    ForgeryType.SECURITY_ITEM -> securityItemTier.equivalentItemTier
                    ForgeryType.FALSIFIED_DOCUMENT -> ItemTier.BASIC
                }
                InventoryItem(
                    name = finalName,
                    category = ItemCategory.FORGERY,
                    tier = equivalentItemTier,
                    weight = 0,
                    value = 0,
                    selectedTraitIds = selectedForgeryTraits.map { it.id },
                    associatedSkillId = "forgery",
                    spellId = if (spellIdText.isNotBlank()) spellIdText.trim() else null,
                    cv = calculatedForgeryStats.cv,
                    dc = calculatedForgeryStats.dc,
                    craftCost = calculatedForgeryStats.craftCost,
                    forgeryType = forgeryType,
                    disguiseTier = disguiseTier,
                    artCopyTier = artCopyTier,
                    securityItemTier = securityItemTier,
                    originalArtQuality = originalArtQuality,
                    originalArtSkillLevel = originalArtSkillLevel,
                    revealDc = calculatedForgeryStats.totalRevealDc,
                    revealDcBonus = revealDcBonus
                )
            }
            ItemCategory.POTIONS if calculatedPotionStats != null -> {
                val pTargetName = when (poisonEffect.targetType) {
                    PoisonTargetType.SPECIFIC_SKILL -> SkillsRepository.getSkillById(poisonSelectedSkillId)?.name ?: ""
                    PoisonTargetType.SKILL_GROUP -> poisonSelectedSkillGroup.displayName
                    PoisonTargetType.ATTRIBUTE -> poisonSelectedAttribute.fullName
                    PoisonTargetType.NONE -> ""
                }

                val unitBuyCost = calculatedPotionStats.buyCostPerPortion

                InventoryItem(
                    name = finalName,
                    category = ItemCategory.POTIONS,
                    tier = selectedTier,
                    weight = 0,
                    value = unitBuyCost * potionPortionCount,
                    selectedTraitIds = if (potionType == PotionType.ALCOHOL) emptyList() else selectedPotionTraits.map { it.id },
                    associatedSkillId = "potions",
                    spellId = if (spellIdText.isNotBlank()) spellIdText.trim() else null,
                    cv = calculatedPotionStats.prepCvPerPortion * potionPortionCount,
                    dc = calculatedPotionStats.prepDc,
                    craftCost = calculatedPotionStats.prepCraftCostPerPortion * potionPortionCount,
                    portionCount = potionPortionCount,
                    volumePerPortionOz = calculatedPotionStats.volumePerPortionOz,
                    prepDc = calculatedPotionStats.prepDc,
                    prepCv = calculatedPotionStats.prepCvPerPortion,
                    prepCraftCost = calculatedPotionStats.prepCraftCostPerPortion,
                    distillDc = calculatedPotionStats.distillDc,
                    distillCv = calculatedPotionStats.distillCvPerPortion,
                    potionType = potionType,
                    resistanceDcBonus = if (potionType == PotionType.ALCOHOL) 0 else potionResistanceDcBonus,
                    resistanceDcDisplay = calculatedPotionStats.resistanceDcDisplay,
                    potionPotency = if (potionType == PotionType.POISON) poisonPotency else potionSpellPotency,
                    potionSvLimit = potionSvLimit,
                    poisonEffect = poisonEffect,
                    poisonValue = poisonEffect.poisonValue,
                    poisonTargetName = pTargetName,
                    alcoholTaste = alcoholTaste,
                    alcoholPerOz = alcoholPerOz,
                    potionEffectDescription = calculatedPotionStats.effectDescription,
                    perkLastingEffects = perkLastingEffects,
                    perkMedicant = perkMedicant,
                    perkPotent = perkPotent,
                    perkHarmacist = perkHarmacist
                )
            }
            else -> {
                val weightVal = if (category == ItemCategory.ACCESSORIES || category == ItemCategory.TOOLS || category == ItemCategory.FORGERY || category == ItemCategory.POTIONS) 0 else (weightText.toIntOrNull() ?: 0)
                val valueVal = if (category == ItemCategory.FORGERY || category == ItemCategory.POTIONS) 0 else (valueText.toIntOrNull() ?: 0)
                val capacityVal = capacityText.toIntOrNull() ?: 0

                InventoryItem(
                    name = finalName,
                    category = category,
                    tier = selectedTier,
                    weight = weightVal,
                    value = valueVal,
                    capacity = capacityVal,
                    binding = binding.trim(),
                    toolProperties = toolProperties.trim(),
                    spellId = if (spellIdText.isNotBlank()) spellIdText.trim() else null
                )
            }
        }
    }

    fun generateSimpleDescription(item: InventoryItem): String {
        return when (item.category) {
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
                    ForgeryType.DISGUISE -> "Disguise (${item.disguiseTier?.displayName ?: "False identity"})"
                    ForgeryType.ART_COPY -> "Art Copy (${item.artCopyTier?.displayName ?: "Style copy"})"
                    ForgeryType.SECURITY_ITEM -> "Security Item (${item.securityItemTier?.displayName ?: "Minimal"})"
                    ForgeryType.FALSIFIED_DOCUMENT -> "Falsified Document"
                    null -> "Forgery"
                }
                val revealStr = if (item.revealDc > 0) " [Reveal DC: ${item.revealDc}]" else ""
                "Forgery: $subTypeStr$revealStr"
            }
            ItemCategory.POTIONS -> "Potion: ${item.name} (${item.portionCount} portions, ${item.portionCount * item.volumePerPortionOz} oz total)"
            else -> "${item.category.displayName}: ${item.name} (${item.tier.displayName})"
        }
    }

    fun submitAsItem() {
        if (category != ItemCategory.BATTERIES && name.isBlank()) {
            isNameError = true
            return
        }
        if (!isElementalDrPoolFullyAllocated) return

        val item = buildItem()
        onCreateItem(item)
    }

    fun submitAsProject() {
        if (category != ItemCategory.BATTERIES && name.isBlank()) {
            isNameError = true
            return
        }
        if (!isElementalDrPoolFullyAllocated) return

        val item = buildItem()
        val desc = generateSimpleDescription(item)

        val project = if (item.category == ItemCategory.POTIONS) {
            CraftingProject(
                name = "Preparation: ${item.name}",
                itemName = item.name,
                projectType = CraftingProjectType.POTION_PREPARATION,
                skillId = "potions",
                dc = if (item.prepDc > 0) item.prepDc else (if (item.dc > 0) item.dc else 10),
                cv = if (item.prepCv > 0) item.prepCv * item.portionCount else (if (item.cv > 0) item.cv * item.portionCount else 25 * item.portionCount),
                craftCost = if (item.prepCraftCost > 0) item.prepCraftCost * item.portionCount else (if (item.craftCost > 0) item.craftCost * item.portionCount else 15 * item.portionCount),
                description = "Potion Preparation: ${item.name} (${item.portionCount} portions, ${item.portionCount * item.volumePerPortionOz} oz total)",
                progress = 0,
                associatedItem = item
            )
        } else {
            CraftingProject(
                name = "Create: ${item.name}",
                itemName = item.name,
                projectType = CraftingProjectType.CREATION,
                skillId = when (item.category) {
                    ItemCategory.WEAPONS -> when (item.weaponType) {
                        WeaponType.MELEE, WeaponType.UNARMED -> "craft_melee"
                        WeaponType.BOW, WeaponType.CROSSBOW, WeaponType.DART_GUN -> "craft_projectile"
                        WeaponType.BALLISTIC, WeaponType.ENERGY -> "craft_energy"
                        WeaponType.MAGIC -> "craft_magic"
                        else -> ""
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
                    else -> ""
                },
                dc = if (item.dc > 0) item.dc else 10,
                cv = if (item.cv > 0) item.cv else 50,
                craftCost = item.craftCost,
                description = desc,
                progress = 0,
                associatedItem = item
            )
        }
        onCreateProject(project)
    }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Add ${category.displayName}") },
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
                if (category != ItemCategory.BATTERIES) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            if (isNameError && it.isNotBlank()) isNameError = false
                        },
                        label = { Text("Item Name *") },
                        isError = isNameError,
                        supportingText = {
                            if (isNameError) Text("Name is required", color = MaterialTheme.colorScheme.error)
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                } else {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Auto-Generated Battery Name:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text(autoBatteryName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                }

                if (category == ItemCategory.WEAPONS) {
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
                                modifier = Modifier.clickable {
                                    selectedTier = tier
                                    if (selectedWeaponTraits.size > tier.level) {
                                        selectedWeaponTraits = selectedWeaponTraits.take(tier.level)
                                    }
                                },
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
                                modifier = Modifier.clickable {
                                    weaponType = wType
                                    selectedWeaponTraits = selectedWeaponTraits.filter { trait ->
                                        trait.associatedTypes.contains(wType)
                                    }
                                },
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
                                    .clickable { weaponSize = wSize },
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
                                    modifier = Modifier.clickable { weaponDamageType = dType },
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
                                                selectedWeaponTraits = selectedWeaponTraits.toMutableList().apply { removeAt(index) }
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
                                            .clickable(enabled = canAdd) { selectedWeaponTraits = selectedWeaponTraits + trait },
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
                                            .clickable(enabled = canAdd) { selectedWeaponTraits = selectedWeaponTraits + trait },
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
                } else if (category == ItemCategory.ARMOR_SHIELDS) {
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
                            onClick = { isShieldChoice = false }
                        )
                        Text(text = "Armor", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(end = 16.dp))

                        RadioButton(
                            selected = isShieldChoice,
                            onClick = { isShieldChoice = true }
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
                                modifier = Modifier.clickable {
                                    selectedTier = tier
                                    if (selectedArmorTraits.size > tier.level) selectedArmorTraits = selectedArmorTraits.take(tier.level)
                                    if (selectedShieldTraits.size > tier.level) selectedShieldTraits = selectedShieldTraits.take(tier.level)
                                },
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
                            RadioButton(selected = armorType == ArmorType.SOFT, onClick = { armorType = ArmorType.SOFT })
                            Text(text = "Soft Armor", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(end = 16.dp))

                            RadioButton(selected = armorType == ArmorType.HARD, onClick = { armorType = ArmorType.HARD })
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
                                                onClick = { selectedArmorTraits = selectedArmorTraits.toMutableList().apply { removeAt(index) } },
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
                                                selectedArmorTraits = selectedArmorTraits + trait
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
                                                selectedArmorTraits = selectedArmorTraits + trait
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
                                    modifier = Modifier.weight(1f).clickable { shieldSize = sSize },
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
                                                onClick = { selectedShieldTraits = selectedShieldTraits.toMutableList().apply { removeAt(index) } },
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
                                                selectedShieldTraits = selectedShieldTraits + trait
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
                                                selectedShieldTraits = selectedShieldTraits + trait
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
                                                    "Fire" -> if (drFire > 0) drFire--
                                                    "Ice" -> if (drIce > 0) drIce--
                                                    "Electric" -> if (drElectric > 0) drElectric--
                                                    "Light" -> if (drLight > 0) drLight--
                                                    "Shadow" -> if (drShadow > 0) drShadow--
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
                                                        "Fire" -> drFire++
                                                        "Ice" -> drIce++
                                                        "Electric" -> drElectric++
                                                        "Light" -> drLight++
                                                        "Shadow" -> drShadow++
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
                } else if (category == ItemCategory.BATTERIES) {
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
                                modifier = Modifier.clickable { selectedTier = tier },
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

                    // Battery Size Selector
                    Text(
                        text = "Battery Size",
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
                        BatterySize.entries.forEach { bSize ->
                            val isSelected = selectedBatterySize == bSize
                            Card(
                                modifier = Modifier.clickable { selectedBatterySize = bSize },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceContainerHigh
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = bSize.displayName,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Battery Trait Selection (Max 1 Trait)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                            Text(
                                text = "Battery Trait (Max 1)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            // None Option
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .clickable { selectedBatteryTrait = null },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (selectedBatteryTrait == null) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Text(
                                    text = "None (Standard Battery)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }

                            BatteryRepository.ALL_BATTERY_TRAITS.forEach { bTrait ->
                                val isSelected = selectedBatteryTrait?.id == bTrait.id
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp)
                                        .clickable { selectedBatteryTrait = bTrait },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surface
                                    )
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(text = bTrait.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                        Text(text = bTrait.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Live Calculated Battery Stats Preview Card
                    calculatedBatteryStats?.let { stats ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                Text(text = "Calculated Battery Stats", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(text = "Binding Level: ${stats.binding.toInt()}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text(text = "MP Capacity: ${stats.mpCapacity} MP", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text(text = "Weight: ${stats.weight}", style = MaterialTheme.typography.bodySmall)
                                Text(text = "Crafting: DC ${stats.dc} | CV ${stats.cv}", style = MaterialTheme.typography.bodySmall)
                                Text(text = "Costs: Craft ${stats.craftCost} Ł | Buy ${stats.buyCost} Ł", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                } else if (category == ItemCategory.ACCESSORIES) {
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
                                modifier = Modifier.clickable { selectedTier = tier },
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

                    // Live Calculated Accessory Stats Preview Card
                    calculatedAccessoryStats?.let { stats ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                Text(text = "Calculated Accessory Stats", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(text = "Rune Capacity: ${stats.runeCapacity}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text(text = "Weight: 0", style = MaterialTheme.typography.bodySmall)
                                Text(text = "Crafting: DC ${stats.dc} | CV ${stats.cv}", style = MaterialTheme.typography.bodySmall)
                                Text(text = "Costs: Craft ${stats.craftCost} Ł | Buy ${stats.buyCost} Ł", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                } else if (category == ItemCategory.TOOLS) {
                    // Tool Size Selector
                    Text(
                        text = "Tool Size",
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
                        ToolSize.entries.forEach { tSize ->
                            val isSelected = selectedToolSize == tSize
                            Card(
                                modifier = Modifier.clickable { selectedToolSize = tSize },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceContainerHigh
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = tSize.displayName,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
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
                                modifier = Modifier.clickable { selectedTier = tier },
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

                    // Tool Traits Selection
                    val maxToolTraits = calculatedToolStats?.maxTraits ?: 1
                    val applicableToolTraits = remember(selectedTier) { ToolRepository.getTraitsForTier(selectedTier) }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Tool Traits (${selectedToolTraits.size} / $maxToolTraits)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))

                            applicableToolTraits.forEach { tTrait ->
                                val count = selectedToolTraits.count { it.id == tTrait.id }
                                val canAdd = selectedToolTraits.size < maxToolTraits && (tTrait.allowMultiple || count == 0)

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (count > 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (count > 1) "${tTrait.name} × $count" else tTrait.name,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = tTrait.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        if (count > 0) {
                                            IconButton(
                                                onClick = {
                                                    val idx = selectedToolTraits.indexOfLast { it.id == tTrait.id }
                                                    if (idx >= 0) {
                                                        selectedToolTraits = selectedToolTraits.toMutableList().apply { removeAt(idx) }
                                                    }
                                                },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                                            }
                                        }

                                        IconButton(
                                            onClick = {
                                                if (canAdd) {
                                                    selectedToolTraits = selectedToolTraits + tTrait
                                                }
                                            },
                                            enabled = canAdd,
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Skill Selection Card
                    val extraSkillTraitsCount = selectedToolTraits.count { it.allowsExtraSkill }
                    val requiredSkillsCount = 1 + extraSkillTraitsCount

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                            Text(
                                text = if (requiredSkillsCount > 1) "Assigned Skills ($requiredSkillsCount skills)" else "Assigned Skill",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Select non-combat, non-magic skill(s) that receive the tool bonus.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            for (slotIndex in 0 until requiredSkillsCount) {
                                var expandedDropdown by remember { mutableStateOf(false) }
                                val currentSkillId = selectedToolSkillIds.getOrNull(slotIndex) ?: nonCombatNonMagicSkills.firstOrNull()?.id ?: ""
                                val currentSkill = nonCombatNonMagicSkills.find { it.id == currentSkillId }

                                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                    Text(
                                        text = if (slotIndex == 0) "Primary Skill" else "Bonus Skill #${slotIndex + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))

                                    ExposedDropdownMenuBox(
                                        expanded = expandedDropdown,
                                        onExpandedChange = { expandedDropdown = !expandedDropdown }
                                    ) {
                                        OutlinedTextField(
                                            value = currentSkill?.name ?: "Select Skill",
                                            onValueChange = {},
                                            readOnly = true,
                                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDropdown) },
                                            modifier = Modifier
                                                .menuAnchor()
                                                .fillMaxWidth()
                                        )
                                        ExposedDropdownMenu(
                                            expanded = expandedDropdown,
                                            onDismissRequest = { expandedDropdown = false }
                                        ) {
                                            nonCombatNonMagicSkills.forEach { skill ->
                                                DropdownMenuItem(
                                                    text = { Text("${skill.name} (${skill.category.displayName})") },
                                                    onClick = {
                                                        val newList = selectedToolSkillIds.toMutableList()
                                                        while (newList.size <= slotIndex) {
                                                            newList.add(nonCombatNonMagicSkills.first().id)
                                                        }
                                                        newList[slotIndex] = skill.id
                                                        selectedToolSkillIds = newList
                                                        expandedDropdown = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Live Calculated Tool Stats Preview Card
                    calculatedToolStats?.let { stats ->
                        val assignedSkillNames = selectedToolSkillIds.take(requiredSkillsCount).mapNotNull { sId ->
                            SkillsRepository.getSkillById(sId)?.name
                        }.ifEmpty { listOf("None") }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                Text(text = "Calculated Tool Stats", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(text = "Size: ${stats.size.displayName} | Tier: ${stats.tier.displayName}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text(text = "Skill Bonus: +${stats.skillBonus}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(text = "Applied Skills: ${assignedSkillNames.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                Text(text = "Weight: 0", style = MaterialTheme.typography.bodySmall)
                                Text(text = "Crafting: DC ${stats.dc} | CV ${stats.cv}", style = MaterialTheme.typography.bodySmall)
                                Text(text = "Costs: Craft ${stats.craftCost} Ł | Buy ${stats.buyCost} Ł", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                } else if (category == ItemCategory.FORGERY) {
                    // Forgery Type Selector
                    Text(
                        text = "Forgery Type",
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
                        ForgeryType.entries.forEach { fType ->
                            val isSelected = forgeryType == fType
                            Card(
                                modifier = Modifier.clickable {
                                    forgeryType = fType
                                    selectedForgeryTraits = emptyList()
                                },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = fType.displayName,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Subtype Tier / Options
                    when (forgeryType) {
                        ForgeryType.DISGUISE -> {
                            Text(
                                text = "Disguise Tier",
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
                                DisguiseTier.entries.forEach { dTier ->
                                    val isSelected = disguiseTier == dTier
                                    Card(
                                        modifier = Modifier.clickable { disguiseTier = dTier },
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceContainerHigh
                                        ),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = dTier.displayName,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                        ForgeryType.ART_COPY -> {
                            Text(
                                text = "Art Copy Tier",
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
                                ArtCopyTier.entries.forEach { aTier ->
                                    val isSelected = artCopyTier == aTier
                                    Card(
                                        modifier = Modifier.clickable { artCopyTier = aTier },
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceContainerHigh
                                        ),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = aTier.displayName,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Original Piece Quality & Skill Level
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                            ) {
                                Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                    Text(
                                        text = "Original Art Piece Properties",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(text = "Quality of Original Piece:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        OriginalArtQuality.entries.forEach { oQuality ->
                                            val isSelected = originalArtQuality == oQuality
                                            Card(
                                                modifier = Modifier.clickable { originalArtQuality = oQuality },
                                                colors = CardDefaults.cardColors(
                                                    containerColor = if (isSelected) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.surface
                                                ),
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    text = oQuality.displayName,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isSelected) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Original Crafter Skill Level (1-10):",
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(
                                            onClick = { if (originalArtSkillLevel > 1) originalArtSkillLevel-- },
                                            enabled = originalArtSkillLevel > 1,
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                                        }
                                        Text(
                                            text = "$originalArtSkillLevel",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp)
                                        )
                                        IconButton(
                                            onClick = { if (originalArtSkillLevel < 10) originalArtSkillLevel++ },
                                            enabled = originalArtSkillLevel < 10,
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                        ForgeryType.SECURITY_ITEM -> {
                            Text(
                                text = "Security Item Tier",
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
                                SecurityItemTier.entries.forEach { sTier ->
                                    val isSelected = securityItemTier == sTier
                                    Card(
                                        modifier = Modifier.clickable {
                                            securityItemTier = sTier
                                            if (selectedForgeryTraits.size > sTier.maxTraits) {
                                                selectedForgeryTraits = selectedForgeryTraits.take(sTier.maxTraits)
                                            }
                                        },
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceContainerHigh
                                        ),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "${sTier.displayName} (${sTier.maxTraits} traits)",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                        ForgeryType.FALSIFIED_DOCUMENT -> {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                            ) {
                                Text(
                                    text = "Falsified Document (Standard Tier)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Reveal DC Parameter Card (for Disguise, Art Copy, Falsified Document)
                    if (forgeryType != ForgeryType.SECURITY_ITEM) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                Text(
                                    text = "Reveal DC Configuration",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(6.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Crafter INT Attribute:",
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { if (crafterInt > 0) crafterInt-- },
                                        enabled = crafterInt > 0,
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                                    }
                                    Text(
                                        text = "$crafterInt",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )
                                    IconButton(
                                        onClick = { crafterInt++ },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Forgery Skill Level:",
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { if (crafterForgerySkill > 0) crafterForgerySkill-- },
                                        enabled = crafterForgerySkill > 0,
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                                    }
                                    Text(
                                        text = "$crafterForgerySkill",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )
                                    IconButton(
                                        onClick = { crafterForgerySkill++ },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Base Reveal DC: $baseRevealDc (INT + Skill)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Bold
                                )

                                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Reveal DC Increment (+0 to +10):",
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { if (revealDcBonus > 0) revealDcBonus-- },
                                        enabled = revealDcBonus > 0,
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                                    }
                                    Text(
                                        text = "+$revealDcBonus",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )
                                    IconButton(
                                        onClick = { if (revealDcBonus < 10) revealDcBonus++ },
                                        enabled = revealDcBonus < 10,
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Total Reveal DC: ${baseRevealDc + revealDcBonus}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Forgery Traits Selection Card (For Disguise and Security Item)
                    val maxForgeryTraits = when (forgeryType) {
                        ForgeryType.DISGUISE -> 2
                        ForgeryType.SECURITY_ITEM -> securityItemTier.maxTraits
                        else -> 0
                    }

                    if (maxForgeryTraits > 0) {
                        val availableTraits = remember(forgeryType) { ForgeryRepository.getTraitsForType(forgeryType) }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                Text(
                                    text = "Forgery Traits (${selectedForgeryTraits.size} / $maxForgeryTraits)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                availableTraits.forEach { fTrait ->
                                    val isSelected = selectedForgeryTraits.any { it.id == fTrait.id }
                                    val canSelect = isSelected || selectedForgeryTraits.size < maxForgeryTraits

                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 3.dp)
                                            .clickable(enabled = canSelect) {
                                                selectedForgeryTraits = if (isSelected) {
                                                    selectedForgeryTraits.filter { it.id != fTrait.id }
                                                } else {
                                                    selectedForgeryTraits + fTrait
                                                }
                                            },
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = fTrait.name,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = fTrait.description,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                val costPct = (fTrait.craftCostModifier * 100).toInt()
                                                Text(
                                                    text = "+${fTrait.dcModifier} DC | +${fTrait.cvModifier} CV | +${costPct}% Cost",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.secondary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }

                                            RadioButton(
                                                selected = isSelected,
                                                onClick = {
                                                    if (canSelect) {
                                                        selectedForgeryTraits = if (isSelected) {
                                                            selectedForgeryTraits.filter { it.id != fTrait.id }
                                                        } else {
                                                            selectedForgeryTraits + fTrait
                                                        }
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Live Calculated Forgery Stats Card
                    calculatedForgeryStats?.let { stats ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                Text(
                                    text = "Calculated Forgery Stats",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                if (stats.totalRevealDc > 0) {
                                    Text(
                                        text = "Total Reveal DC: ${stats.totalRevealDc}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(text = "Crafting: DC ${stats.dc} | CV ${stats.cv}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "Crafting Cost: ${stats.craftCost} Ł",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                } else if (category == ItemCategory.POTIONS) {
                    // Potions Perks Selection Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                            Text(
                                text = "Crafter's Potions Perks",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Select active Potions perks for the crafter of this potion.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { perkLastingEffects = !perkLastingEffects }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = perkLastingEffects,
                                    onCheckedChange = { perkLastingEffects = it }
                                )
                                Column(modifier = Modifier.padding(start = 6.dp)) {
                                    Text("Lasting effects (Lvl 5)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                    Text("Duration increment no longer affects prep & distill CVs.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { perkMedicant = !perkMedicant }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = perkMedicant,
                                    onCheckedChange = {
                                        perkMedicant = it
                                        if (!it) {
                                            selectedPotionTraits = selectedPotionTraits.filter { t -> !t.requiresMedicantPerk }
                                        }
                                    }
                                )
                                Column(modifier = Modifier.padding(start = 6.dp)) {
                                    Text("Medicant (Lvl 5)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                    Text("Unlocks the Medicine trait for emulation potions.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { perkPotent = !perkPotent }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = perkPotent,
                                    onCheckedChange = { perkPotent = it }
                                )
                                Column(modifier = Modifier.padding(start = 6.dp)) {
                                    Text("Potent (Lvl 10)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                    Text("+1 effective potency per 3 potency (emulated) / 35 SV per oz (storing).", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { perkHarmacist = !perkHarmacist }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = perkHarmacist,
                                    onCheckedChange = { perkHarmacist = it }
                                )
                                Column(modifier = Modifier.padding(start = 6.dp)) {
                                    Text("Harmacist (Lvl 10)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                    Text("Increases max resist DC bonus to +20. Resist bonus no longer increases CV.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Potion Type Selector
                    Text(
                        text = "Potion Type",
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
                        PotionType.entries.forEach { pType ->
                            val isSelected = potionType == pType
                            Card(
                                modifier = Modifier.clickable {
                                    potionType = pType
                                    if (pType == PotionType.ALCOHOL) selectedPotionTraits = emptyList()
                                },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = pType.displayName,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Portions Stepper
                    Text(
                        text = "Potion Portions",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Portions to Create:",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { if (potionPortionCount > 1) potionPortionCount-- },
                            enabled = potionPortionCount > 1,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(18.dp))
                        }
                        Text(
                            text = "$potionPortionCount",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        IconButton(
                            onClick = { potionPortionCount++ },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(18.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Resistance DC Setup (for Spell Emulation, Magic Storing, Poison)
                    if (potionType != PotionType.ALCOHOL) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                Text(
                                    text = "Resistance DC Configuration",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(6.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = "Crafter INT Attribute:", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                    IconButton(onClick = { if (crafterInt > 0) crafterInt-- }, enabled = crafterInt > 0, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                                    }
                                    Text(text = "$crafterInt", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                                    IconButton(onClick = { crafterInt++ }, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = "Potions Skill Level:", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                    IconButton(onClick = { if (crafterPotionsSkill > 0) crafterPotionsSkill-- }, enabled = crafterPotionsSkill > 0, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                                    }
                                    Text(text = "$crafterPotionsSkill", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                                    IconButton(onClick = { crafterPotionsSkill++ }, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                                    }
                                }

                                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = "Resistance DC Bonus (1 - 10):", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                    IconButton(onClick = { if (potionResistanceDcBonus > 1) potionResistanceDcBonus-- }, enabled = potionResistanceDcBonus > 1, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                                    }
                                    Text(text = "+$potionResistanceDcBonus", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(horizontal = 8.dp))
                                    IconButton(onClick = { if (potionResistanceDcBonus < 10) potionResistanceDcBonus++ }, enabled = potionResistanceDcBonus < 10, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                                    }
                                }

                                calculatedPotionStats?.let { stats ->
                                    if (stats.resistanceDcDisplay.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(text = "Calculated Resistance DC: ${stats.resistanceDcDisplay}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Subtype Specific Configuration
                    when (potionType) {
                        PotionType.SPELL_EMULATION -> {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                            ) {
                                Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                    Text(text = "Emulated Spell Selection", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Magic Frame Dropdown
                                    var expandedFrameMenu by remember { mutableStateOf(false) }
                                    Text(text = "Magic Skill / Frame", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    ExposedDropdownMenuBox(expanded = expandedFrameMenu, onExpandedChange = { expandedFrameMenu = !expandedFrameMenu }) {
                                        OutlinedTextField(
                                            value = selectedMagicFrame.name,
                                            onValueChange = {},
                                            readOnly = true,
                                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedFrameMenu) },
                                            modifier = Modifier.menuAnchor().fillMaxWidth()
                                        )
                                        ExposedDropdownMenu(expanded = expandedFrameMenu, onDismissRequest = { expandedFrameMenu = false }) {
                                            MagicRepository.ALL_MAGIC_FRAMES.forEach { frame ->
                                                DropdownMenuItem(
                                                    text = { Text(frame.name) },
                                                    onClick = {
                                                        selectedMagicFrameId = frame.id
                                                        expandedFrameMenu = false
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Magic Glyph Dropdown
                                    var expandedGlyphMenu by remember { mutableStateOf(false) }
                                    Text(text = "Spell Glyph", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    ExposedDropdownMenuBox(expanded = expandedGlyphMenu, onExpandedChange = { expandedGlyphMenu = !expandedGlyphMenu }) {
                                        OutlinedTextField(
                                            value = selectedGlyph.name,
                                            onValueChange = {},
                                            readOnly = true,
                                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedGlyphMenu) },
                                            modifier = Modifier.menuAnchor().fillMaxWidth()
                                        )
                                        ExposedDropdownMenu(expanded = expandedGlyphMenu, onDismissRequest = { expandedGlyphMenu = false }) {
                                            selectedMagicFrame.glyphs.forEach { glyph ->
                                                DropdownMenuItem(
                                                    text = { Text(glyph.name) },
                                                    onClick = {
                                                        selectedGlyphId = glyph.id
                                                        expandedGlyphMenu = false
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Potency Stepper
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = "Potency (1 - 10):", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                        IconButton(onClick = { if (potionSpellPotency > 1) potionSpellPotency-- }, enabled = potionSpellPotency > 1, modifier = Modifier.size(28.dp)) {
                                            Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                                        }
                                        Text(text = "$potionSpellPotency", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                                        IconButton(onClick = { if (potionSpellPotency < 10) potionSpellPotency++ }, enabled = potionSpellPotency < 10, modifier = Modifier.size(28.dp)) {
                                            Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Duration Dropdown
                                    var expandedDurationMenu by remember { mutableStateOf(false) }
                                    Text(text = "Spell Duration", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    ExposedDropdownMenuBox(expanded = expandedDurationMenu, onExpandedChange = { expandedDurationMenu = !expandedDurationMenu }) {
                                        OutlinedTextField(
                                            value = potionSpellDuration.displayName,
                                            onValueChange = {},
                                            readOnly = true,
                                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDurationMenu) },
                                            modifier = Modifier.menuAnchor().fillMaxWidth()
                                        )
                                        ExposedDropdownMenu(expanded = expandedDurationMenu, onDismissRequest = { expandedDurationMenu = false }) {
                                            com.example.shroudedcompanion.data.model.SpellDuration.entries.forEach { duration ->
                                                DropdownMenuItem(
                                                    text = { Text(duration.displayName) },
                                                    onClick = {
                                                        potionSpellDuration = duration
                                                        expandedDurationMenu = false
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    calculatedPotionStats?.let { stats ->
                                        if (stats.effectDescription.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(text = "Effect Summary:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                            Text(text = stats.effectDescription, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                        PotionType.MAGIC_STORING -> {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                            ) {
                                Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                    Text(text = "Magic Storing Capacity", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = "SV Limit (10 - 200):", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                        IconButton(onClick = { if (potionSvLimit > 5) potionSvLimit -= 5 }, enabled = potionSvLimit > 5, modifier = Modifier.size(28.dp)) {
                                            Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                                        }
                                        Text(text = "$potionSvLimit SV", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                                        IconButton(onClick = { potionSvLimit += 5 }, modifier = Modifier.size(28.dp)) {
                                            Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = "Stores a spell of up to $potionSvLimit spellcasting value.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        PotionType.POISON -> {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                            ) {
                                Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                    Text(text = "Poison Effect Configuration", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Poison Effect Dropdown
                                    var expandedPoisonMenu by remember { mutableStateOf(false) }
                                    Text(text = "Poison Effect Type", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    ExposedDropdownMenuBox(expanded = expandedPoisonMenu, onExpandedChange = { expandedPoisonMenu = !expandedPoisonMenu }) {
                                        OutlinedTextField(
                                            value = poisonEffect.displayName,
                                            onValueChange = {},
                                            readOnly = true,
                                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedPoisonMenu) },
                                            modifier = Modifier.menuAnchor().fillMaxWidth()
                                        )
                                        ExposedDropdownMenu(expanded = expandedPoisonMenu, onDismissRequest = { expandedPoisonMenu = false }) {
                                            PoisonEffectType.entries.forEach { pEff ->
                                                DropdownMenuItem(
                                                    text = { Text(pEff.displayName) },
                                                    onClick = {
                                                        poisonEffect = pEff
                                                        expandedPoisonMenu = false
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Target Selectors depending on targetType
                                    when (poisonEffect.targetType) {
                                        PoisonTargetType.SPECIFIC_SKILL -> {
                                            var expandedSkillMenu by remember { mutableStateOf(false) }
                                            val curSkill = SkillsRepository.getSkillById(poisonSelectedSkillId)
                                            Text(text = "Target Skill", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                            ExposedDropdownMenuBox(expanded = expandedSkillMenu, onExpandedChange = { expandedSkillMenu = !expandedSkillMenu }) {
                                                OutlinedTextField(
                                                    value = curSkill?.name ?: "Select Skill",
                                                    onValueChange = {},
                                                    readOnly = true,
                                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedSkillMenu) },
                                                    modifier = Modifier.menuAnchor().fillMaxWidth()
                                                )
                                                ExposedDropdownMenu(expanded = expandedSkillMenu, onDismissRequest = { expandedSkillMenu = false }) {
                                                    SkillsRepository.ALL_SKILLS.forEach { skill ->
                                                        DropdownMenuItem(
                                                            text = { Text("${skill.name} (${skill.category.displayName})") },
                                                            onClick = {
                                                                poisonSelectedSkillId = skill.id
                                                                expandedSkillMenu = false
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                        }
                                        PoisonTargetType.SKILL_GROUP -> {
                                            var expandedGroupMenu by remember { mutableStateOf(false) }
                                            Text(text = "Target Skill Group", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                            ExposedDropdownMenuBox(expanded = expandedGroupMenu, onExpandedChange = { expandedGroupMenu = !expandedGroupMenu }) {
                                                OutlinedTextField(
                                                    value = poisonSelectedSkillGroup.displayName,
                                                    onValueChange = {},
                                                    readOnly = true,
                                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedGroupMenu) },
                                                    modifier = Modifier.menuAnchor().fillMaxWidth()
                                                )
                                                ExposedDropdownMenu(expanded = expandedGroupMenu, onDismissRequest = { expandedGroupMenu = false }) {
                                                    SkillCategory.entries.forEach { cat ->
                                                        DropdownMenuItem(
                                                            text = { Text(cat.displayName) },
                                                            onClick = {
                                                                poisonSelectedSkillGroup = cat
                                                                expandedGroupMenu = false
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                        }
                                        PoisonTargetType.ATTRIBUTE -> {
                                            var expandedAttrMenu by remember { mutableStateOf(false) }
                                            Text(text = "Target Attribute", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                            ExposedDropdownMenuBox(expanded = expandedAttrMenu, onExpandedChange = { expandedAttrMenu = !expandedAttrMenu }) {
                                                OutlinedTextField(
                                                    value = poisonSelectedAttribute.fullName,
                                                    onValueChange = {},
                                                    readOnly = true,
                                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedAttrMenu) },
                                                    modifier = Modifier.menuAnchor().fillMaxWidth()
                                                )
                                                ExposedDropdownMenu(expanded = expandedAttrMenu, onDismissRequest = { expandedAttrMenu = false }) {
                                                    listOf(AttributeKey.STR, AttributeKey.AGI, AttributeKey.VIT, AttributeKey.INT, AttributeKey.WIL, AttributeKey.CHA).forEach { attr ->
                                                        DropdownMenuItem(
                                                            text = { Text(attr.fullName) },
                                                            onClick = {
                                                                poisonSelectedAttribute = attr
                                                                expandedAttrMenu = false
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                        }
                                        PoisonTargetType.NONE -> {}
                                    }

                                    // Potency Stepper
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = "Poison Potency (1 - 10):", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                        IconButton(onClick = { if (poisonPotency > 1) poisonPotency-- }, enabled = poisonPotency > 1, modifier = Modifier.size(28.dp)) {
                                            Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                                        }
                                        Text(text = "$poisonPotency", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                                        IconButton(onClick = { if (poisonPotency < 10) poisonPotency++ }, enabled = poisonPotency < 10, modifier = Modifier.size(28.dp)) {
                                            Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                                        }
                                    }

                                    calculatedPotionStats?.let { stats ->
                                        if (stats.effectDescription.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(text = "Effect Summary:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                            Text(text = stats.effectDescription, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                        PotionType.ALCOHOL -> {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                            ) {
                                Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                    Text(text = "Alcohol Properties", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Taste Stepper
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = "Taste Rating (1-10): ${PotionRepository.getTasteDescriptor(alcoholTaste)}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                        IconButton(onClick = { if (alcoholTaste > 1) alcoholTaste-- }, enabled = alcoholTaste > 1, modifier = Modifier.size(28.dp)) {
                                            Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                                        }
                                        Text(text = "$alcoholTaste", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                                        IconButton(onClick = { if (alcoholTaste < 10) alcoholTaste++ }, enabled = alcoholTaste < 10, modifier = Modifier.size(28.dp)) {
                                            Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Alcohol per oz Stepper
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        val alcFormatted = String.format("%.1f", alcoholPerOz)
                                        Text(text = "Alcohol Content / oz (0.1 - 5.0):", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                        IconButton(onClick = { if (alcoholPerOz > 0.15) alcoholPerOz = (alcoholPerOz - 0.1).coerceAtLeast(0.1) }, enabled = alcoholPerOz > 0.15, modifier = Modifier.size(28.dp)) {
                                            Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                                        }
                                        Text(text = alcFormatted, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                                        IconButton(onClick = { if (alcoholPerOz < 4.95) alcoholPerOz = (alcoholPerOz + 0.1).coerceAtMost(5.0) }, enabled = alcoholPerOz < 4.95, modifier = Modifier.size(28.dp)) {
                                            Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Portion size in oz Stepper
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = "Portion Size (1 - 10 oz):", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                        IconButton(onClick = { if (alcoholPortionSizeOz > 1.0) alcoholPortionSizeOz -= 1.0 }, enabled = alcoholPortionSizeOz > 1.0, modifier = Modifier.size(28.dp)) {
                                            Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                                        }
                                        Text(text = "${alcoholPortionSizeOz.toInt()} oz", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                                        IconButton(onClick = { if (alcoholPortionSizeOz < 10.0) alcoholPortionSizeOz += 1.0 }, enabled = alcoholPortionSizeOz < 10.0, modifier = Modifier.size(28.dp)) {
                                            Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                                        }
                                    }

                                    calculatedPotionStats?.let { stats ->
                                        if (stats.effectDescription.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(text = "Effect Summary:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                            Text(text = stats.effectDescription, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Potion Traits Selection Card (For Spell Emulation, Magic Storing, Poison)
                    if (potionType != PotionType.ALCOHOL) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                Text(
                                    text = "Potion Traits (${selectedPotionTraits.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                PotionRepository.getTraitsForType(potionType, perkMedicant).forEach { pTrait ->
                                    val isSelected = selectedPotionTraits.any { it.id == pTrait.id }

                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 3.dp)
                                            .clickable {
                                                selectedPotionTraits = if (isSelected) {
                                                    selectedPotionTraits.filter { it.id != pTrait.id }
                                                } else {
                                                    selectedPotionTraits + pTrait
                                                }
                                            },
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(text = pTrait.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                                Text(text = pTrait.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                val cvPct = (pTrait.cvPercentModifier * 100).toInt()
                                                val costFlat = pTrait.craftCostFlat
                                                val modText = buildString {
                                                    if (pTrait.dcModifier > 0) append("+${pTrait.dcModifier} DC ")
                                                    if (cvPct > 0) append("+${cvPct}% CV ")
                                                    if (costFlat > 0) append("+${costFlat} Ł Cost ")
                                                }
                                                if (modText.isNotBlank()) {
                                                    Text(
                                                        text = modText.trim(),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.secondary,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }

                                            RadioButton(
                                                selected = isSelected,
                                                onClick = {
                                                    selectedPotionTraits = if (isSelected) {
                                                        selectedPotionTraits.filter { it.id != pTrait.id }
                                                    } else {
                                                        selectedPotionTraits + pTrait
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Live Calculated Potion Stats Card
                    calculatedPotionStats?.let { stats ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                Text(
                                    text = "Calculated Potion Stats ($potionPortionCount portions)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.height(6.dp))

                                if (stats.resistanceDcDisplay.isNotBlank()) {
                                    Text(
                                        text = "Resistance DC: ${stats.resistanceDcDisplay}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                Text(
                                    text = "Stage 1 (Preparation): DC ${stats.prepDc} | Total CV ${stats.prepCvPerPortion * potionPortionCount} | Cost ${stats.prepCraftCostPerPortion * potionPortionCount} Ł",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Stage 2 (Distillation): DC ${stats.distillDc} | Total CV ${stats.distillCvPerPortion * potionPortionCount} | Cost 0 Ł",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Total Volume: ${potionPortionCount * stats.volumePerPortionOz} oz (${stats.volumePerPortionOz} oz / portion)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                } else {
                    OutlinedTextField(
                        value = weightText,
                        onValueChange = { weightText = it },
                        label = { Text("Weight") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (category == ItemCategory.OTHER_LOOT) {
                    OutlinedTextField(
                        value = valueText,
                        onValueChange = { valueText = it },
                        label = { Text("Value (Ł)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Bottom Action Buttons Row
                val isSaveEnabled = (category == ItemCategory.BATTERIES || name.isNotBlank()) && isElementalDrPoolFullyAllocated

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { submitAsProject() },
                        enabled = isSaveEnabled,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save as Project")
                    }

                    Button(
                        onClick = { submitAsItem() },
                        enabled = isSaveEnabled,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save as Item")
                    }
                }
            }
        }
    }
}
