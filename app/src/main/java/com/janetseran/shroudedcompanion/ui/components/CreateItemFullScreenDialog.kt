package com.janetseran.shroudedcompanion.ui.components

import com.janetseran.shroudedcompanion.ui.components.createitem.CreateAccessorySection
import com.janetseran.shroudedcompanion.ui.components.createitem.CreateArmorShieldSection
import com.janetseran.shroudedcompanion.ui.components.createitem.CreateBatterySection
import com.janetseran.shroudedcompanion.ui.components.createitem.CreateForgerySection
import com.janetseran.shroudedcompanion.ui.components.createitem.CreateOtherLootSection
import com.janetseran.shroudedcompanion.ui.components.createitem.CreatePotionSection
import com.janetseran.shroudedcompanion.ui.components.createitem.CreateToolSection
import com.janetseran.shroudedcompanion.ui.components.createitem.CreateWeaponSection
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
import com.janetseran.shroudedcompanion.data.model.ArmorTrait
import com.janetseran.shroudedcompanion.data.model.ArmorTraitCategory
import com.janetseran.shroudedcompanion.data.model.ArmorType
import com.janetseran.shroudedcompanion.data.model.AttributeKey
import com.janetseran.shroudedcompanion.data.model.BatterySize
import com.janetseran.shroudedcompanion.data.model.BatteryTrait
import com.janetseran.shroudedcompanion.data.model.CharacterProfile
import com.janetseran.shroudedcompanion.data.model.CraftingProject
import com.janetseran.shroudedcompanion.data.model.CraftingProjectType
import com.janetseran.shroudedcompanion.data.model.DamageReduction
import com.janetseran.shroudedcompanion.data.model.InventoryItem
import com.janetseran.shroudedcompanion.data.model.ItemCategory
import com.janetseran.shroudedcompanion.data.model.ItemTier
import com.janetseran.shroudedcompanion.data.model.ShieldSize
import com.janetseran.shroudedcompanion.data.model.ShieldTrait
import com.janetseran.shroudedcompanion.data.model.SkillCategory
import com.janetseran.shroudedcompanion.data.model.SpellRange
import com.janetseran.shroudedcompanion.data.model.SpellShape
import com.janetseran.shroudedcompanion.data.model.SpellShapeType
import com.janetseran.shroudedcompanion.data.model.ToolSize
import com.janetseran.shroudedcompanion.data.model.ToolTrait
import com.janetseran.shroudedcompanion.data.model.WeaponDamageType
import com.janetseran.shroudedcompanion.data.model.WeaponSize
import com.janetseran.shroudedcompanion.data.model.WeaponTrait
import com.janetseran.shroudedcompanion.data.model.WeaponTraitCategory
import com.janetseran.shroudedcompanion.data.model.WeaponType
import com.janetseran.shroudedcompanion.data.repository.AccessoryRepository
import com.janetseran.shroudedcompanion.data.repository.ArmorRepository
import com.janetseran.shroudedcompanion.data.repository.ArtCopyTier
import com.janetseran.shroudedcompanion.data.repository.BatteryRepository
import com.janetseran.shroudedcompanion.data.repository.DisguiseTier
import com.janetseran.shroudedcompanion.data.repository.ForgeryRepository
import com.janetseran.shroudedcompanion.data.repository.ForgeryTrait
import com.janetseran.shroudedcompanion.data.repository.ForgeryType
import com.janetseran.shroudedcompanion.data.repository.MagicRepository
import com.janetseran.shroudedcompanion.data.repository.OriginalArtQuality
import com.janetseran.shroudedcompanion.data.repository.PoisonEffectType
import com.janetseran.shroudedcompanion.data.repository.PoisonTargetType
import com.janetseran.shroudedcompanion.data.repository.PotionRepository
import com.janetseran.shroudedcompanion.data.repository.PotionTrait
import com.janetseran.shroudedcompanion.data.repository.PotionType
import com.janetseran.shroudedcompanion.data.repository.SecurityItemTier
import com.janetseran.shroudedcompanion.data.repository.SkillsRepository
import com.janetseran.shroudedcompanion.data.repository.ToolRepository
import com.janetseran.shroudedcompanion.data.repository.WeaponsRepository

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
    var potionResistanceDcBonus by remember { mutableIntStateOf(0) }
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
                        type = com.janetseran.shroudedcompanion.data.model.MagicType.SPELL,
                        wrap = 0
                    )
                    val baseSv = magicStatsBase.sv

                    val magicStatsFull = MagicRepository.calculateMagicObjectStats(
                        glyph = selectedGlyph,
                        potency = potionSpellPotency,
                        range = SpellRange.MELEE,
                        duration = potionSpellDuration,
                        shape = SpellShape(type = SpellShapeType.SINGLE_TARGET, meters = 0),
                        type = com.janetseran.shroudedcompanion.data.model.MagicType.SPELL,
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

                when (category) {
                    ItemCategory.WEAPONS -> {
                        CreateWeaponSection(
                            selectedTier = selectedTier,
                            onSelectTier = { tier ->
                                selectedTier = tier
                                if (selectedWeaponTraits.size > tier.level) {
                                    selectedWeaponTraits = selectedWeaponTraits.take(tier.level)
                                }
                            },
                            weaponType = weaponType,
                            onSelectWeaponType = { wType ->
                                weaponType = wType
                                selectedWeaponTraits = selectedWeaponTraits.filter { trait ->
                                    trait.associatedTypes.contains(wType)
                                }
                            },
                            weaponSize = weaponSize,
                            onSelectWeaponSize = { weaponSize = it },
                            allowedSizesForType = allowedSizesForType,
                            weaponDamageType = weaponDamageType,
                            onSelectWeaponDamageType = { weaponDamageType = it },
                            physicalDamageTypes = physicalDamageTypes,
                            selectedWeaponTraits = selectedWeaponTraits,
                            onUpdateWeaponTraits = { selectedWeaponTraits = it },
                            calculatedWeaponStats = calculatedWeaponStats
                        )
                    }
                    ItemCategory.ARMOR_SHIELDS -> {
                        CreateArmorShieldSection(
                            isShieldChoice = isShieldChoice,
                            onToggleShieldChoice = { isShieldChoice = it },
                            selectedTier = selectedTier,
                            onSelectTier = { tier ->
                                selectedTier = tier
                                if (selectedArmorTraits.size > tier.level) selectedArmorTraits = selectedArmorTraits.take(tier.level)
                                if (selectedShieldTraits.size > tier.level) selectedShieldTraits = selectedShieldTraits.take(tier.level)
                            },
                            armorType = armorType,
                            onSelectArmorType = { armorType = it },
                            selectedArmorTraits = selectedArmorTraits,
                            onUpdateArmorTraits = { selectedArmorTraits = it },
                            calculatedArmorStats = calculatedArmorStats,
                            shieldSize = shieldSize,
                            onSelectShieldSize = { shieldSize = it },
                            selectedShieldTraits = selectedShieldTraits,
                            onUpdateShieldTraits = { selectedShieldTraits = it },
                            calculatedShieldStats = calculatedShieldStats,
                            availableElementalDrPool = availableElementalDrPool,
                            totalAllocatedElementalDr = totalAllocatedElementalDr,
                            isElementalDrPoolFullyAllocated = isElementalDrPoolFullyAllocated,
                            drFire = drFire,
                            onUpdateDrFire = { drFire = it },
                            drIce = drIce,
                            onUpdateDrIce = { drIce = it },
                            drElectric = drElectric,
                            onUpdateDrElectric = { drElectric = it },
                            drLight = drLight,
                            onUpdateDrLight = { drLight = it },
                            drShadow = drShadow,
                            onUpdateDrShadow = { drShadow = it }
                        )
                    }
                    ItemCategory.BATTERIES -> {
                        CreateBatterySection(
                            selectedTier = selectedTier,
                            onSelectTier = { selectedTier = it },
                            selectedBatterySize = selectedBatterySize,
                            onSelectBatterySize = { selectedBatterySize = it },
                            selectedBatteryTrait = selectedBatteryTrait,
                            onSelectBatteryTrait = { selectedBatteryTrait = it },
                            calculatedBatteryStats = calculatedBatteryStats
                        )
                    }
                    ItemCategory.ACCESSORIES -> {
                        CreateAccessorySection(
                            selectedTier = selectedTier,
                            onSelectTier = { selectedTier = it },
                            calculatedAccessoryStats = calculatedAccessoryStats
                        )
                    }
                    ItemCategory.TOOLS -> {
                        CreateToolSection(
                            selectedToolSize = selectedToolSize,
                            onSelectToolSize = { selectedToolSize = it },
                            selectedTier = selectedTier,
                            onSelectTier = { selectedTier = it },
                            selectedToolTraits = selectedToolTraits,
                            onUpdateToolTraits = { selectedToolTraits = it },
                            selectedToolSkillIds = selectedToolSkillIds,
                            onUpdateToolSkillIds = { selectedToolSkillIds = it },
                            nonCombatNonMagicSkills = nonCombatNonMagicSkills,
                            calculatedToolStats = calculatedToolStats
                        )
                    }
                    ItemCategory.FORGERY -> {
                        CreateForgerySection(
                            forgeryType = forgeryType,
                            onSelectForgeryType = { fType ->
                                forgeryType = fType
                                selectedForgeryTraits = emptyList()
                            },
                            disguiseTier = disguiseTier,
                            onSelectDisguiseTier = { disguiseTier = it },
                            artCopyTier = artCopyTier,
                            onSelectArtCopyTier = { artCopyTier = it },
                            originalArtQuality = originalArtQuality,
                            onSelectOriginalArtQuality = { originalArtQuality = it },
                            originalArtSkillLevel = originalArtSkillLevel,
                            onUpdateOriginalArtSkillLevel = { originalArtSkillLevel = it },
                            securityItemTier = securityItemTier,
                            onSelectSecurityItemTier = { sTier ->
                                securityItemTier = sTier
                                if (selectedForgeryTraits.size > sTier.maxTraits) {
                                    selectedForgeryTraits = selectedForgeryTraits.take(sTier.maxTraits)
                                }
                            },
                            crafterInt = crafterInt,
                            onUpdateCrafterInt = { crafterInt = it },
                            crafterForgerySkill = crafterForgerySkill,
                            onUpdateCrafterForgerySkill = { crafterForgerySkill = it },
                            revealDcBonus = revealDcBonus,
                            onUpdateRevealDcBonus = { revealDcBonus = it },
                            baseRevealDc = baseRevealDc,
                            selectedForgeryTraits = selectedForgeryTraits,
                            onUpdateForgeryTraits = { selectedForgeryTraits = it },
                            calculatedForgeryStats = calculatedForgeryStats
                        )
                    }
                    ItemCategory.POTIONS -> {
                        CreatePotionSection(
                            perkLastingEffects = perkLastingEffects,
                            onToggleLastingEffects = { perkLastingEffects = it },
                            perkMedicant = perkMedicant,
                            onToggleMedicant = {
                                perkMedicant = it
                                if (!it) {
                                    selectedPotionTraits = selectedPotionTraits.filter { t -> !t.requiresMedicantPerk }
                                }
                            },
                            perkPotent = perkPotent,
                            onTogglePotent = { perkPotent = it },
                            perkHarmacist = perkHarmacist,
                            onToggleHarmacist = { perkHarmacist = it },
                            potionType = potionType,
                            onSelectPotionType = { pType ->
                                potionType = pType
                                if (pType == PotionType.ALCOHOL) selectedPotionTraits = emptyList()
                            },
                            potionPortionCount = potionPortionCount,
                            onUpdatePotionPortionCount = { potionPortionCount = it },
                            crafterInt = crafterInt,
                            onUpdateCrafterInt = { crafterInt = it },
                            crafterPotionsSkill = crafterPotionsSkill,
                            onUpdateCrafterPotionsSkill = { crafterPotionsSkill = it },
                            potionResistanceDcBonus = potionResistanceDcBonus,
                            onUpdatePotionResistanceDcBonus = { potionResistanceDcBonus = it },
                            selectedMagicFrameId = selectedMagicFrameId,
                            onSelectMagicFrameId = { selectedMagicFrameId = it },
                            selectedGlyphId = selectedGlyphId,
                            onSelectGlyphId = { selectedGlyphId = it },
                            selectedMagicFrame = selectedMagicFrame,
                            selectedGlyph = selectedGlyph,
                            potionSpellPotency = potionSpellPotency,
                            onUpdatePotionSpellPotency = { potionSpellPotency = it },
                            potionSpellDuration = potionSpellDuration,
                            onSelectPotionSpellDuration = { potionSpellDuration = it },
                            potionSvLimit = potionSvLimit,
                            onUpdatePotionSvLimit = { potionSvLimit = it },
                            poisonEffect = poisonEffect,
                            onSelectPoisonEffect = { poisonEffect = it },
                            poisonSelectedSkillId = poisonSelectedSkillId,
                            onSelectPoisonSkillId = { poisonSelectedSkillId = it },
                            poisonSelectedSkillGroup = poisonSelectedSkillGroup,
                            onSelectPoisonSkillGroup = { poisonSelectedSkillGroup = it },
                            poisonSelectedAttribute = poisonSelectedAttribute,
                            onSelectPoisonAttribute = { poisonSelectedAttribute = it },
                            poisonPotency = poisonPotency,
                            onUpdatePoisonPotency = { poisonPotency = it },
                            alcoholTaste = alcoholTaste,
                            onUpdateAlcoholTaste = { alcoholTaste = it },
                            alcoholPerOz = alcoholPerOz,
                            onUpdateAlcoholPerOz = { alcoholPerOz = it },
                            alcoholPortionSizeOz = alcoholPortionSizeOz,
                            onUpdateAlcoholPortionSizeOz = { alcoholPortionSizeOz = it },
                            selectedPotionTraits = selectedPotionTraits,
                            onUpdatePotionTraits = { selectedPotionTraits = it },
                            calculatedPotionStats = calculatedPotionStats
                        )
                    }
                    else -> {
                        CreateOtherLootSection(
                            weightText = weightText,
                            onUpdateWeightText = { weightText = it },
                            valueText = valueText,
                            onUpdateValueText = { valueText = it }
                        )
                    }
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
