package com.example.shroudedcompanion.util

import android.content.Context
import android.net.Uri
import com.example.shroudedcompanion.data.model.AnimalRules
import com.example.shroudedcompanion.data.model.ArmorType
import com.example.shroudedcompanion.data.model.AttributeKey
import com.example.shroudedcompanion.data.model.BatterySize
import com.example.shroudedcompanion.data.model.CharacterProfile
import com.example.shroudedcompanion.data.model.CraftingProject
import com.example.shroudedcompanion.data.model.DamageReduction
import com.example.shroudedcompanion.data.model.EncounterBaselineType
import com.example.shroudedcompanion.data.model.EncounterProfile
import com.example.shroudedcompanion.data.model.HybridizationScale
import com.example.shroudedcompanion.data.model.InventoryItem
import com.example.shroudedcompanion.data.model.ItemCategory
import com.example.shroudedcompanion.data.model.MagicObject
import com.example.shroudedcompanion.data.model.MagicType
import com.example.shroudedcompanion.data.model.WeaponSize
import com.example.shroudedcompanion.data.model.WeaponType
import com.example.shroudedcompanion.data.repository.ArmorRepository
import com.example.shroudedcompanion.data.repository.BatteryRepository
import com.example.shroudedcompanion.data.repository.EncounterRepository
import com.example.shroudedcompanion.data.repository.MagicRepository
import com.example.shroudedcompanion.data.repository.SkillsRepository
import com.example.shroudedcompanion.data.repository.ToolRepository
import com.example.shroudedcompanion.data.repository.WeaponsRepository
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.interactive.form.PDAcroForm
import java.io.InputStream
import java.io.OutputStream

object PdfExportManager {

    fun init(context: Context) {
        try {
            PDFBoxResourceLoader.init(context.applicationContext)
        } catch (_: Exception) {}
    }

    // --- CHARACTER EXPORT ---

    fun exportBlankCharacter(context: Context, outputUri: Uri) {
        exportPdf(context, "base_charsheet.pdf", emptyMap(), outputUri)
    }

    fun exportCharacter(context: Context, character: CharacterProfile, outputUri: Uri) {
        val fieldMap = buildCharacterFieldMap(character)
        exportPdf(context, "base_charsheet.pdf", fieldMap, outputUri)
    }

    fun buildCharacterFieldMap(character: CharacterProfile): Map<String, String> {
        val bg = character.background
        val muscleScale = bg.muscleComposition
        val trainedPerks = character.skills.skillsMap.values.flatMap { it.selectedPerkIds }.toSet()

        val str = character.attributes.getCurrentValue(AttributeKey.STR, muscleScale)
        val agi = character.attributes.getCurrentValue(AttributeKey.AGI, muscleScale)
        val vit = character.attributes.getCurrentValue(AttributeKey.VIT, muscleScale)
        val intVal = character.attributes.getCurrentValue(AttributeKey.INT, muscleScale)
        val wil = character.attributes.getCurrentValue(AttributeKey.WIL, muscleScale)
        val cha = character.attributes.getCurrentValue(AttributeKey.CHA, muscleScale)
        val res = character.attributes.getCurrentValue(AttributeKey.RES, muscleScale)
        val pow = character.attributes.getCurrentValue(AttributeKey.POW, muscleScale)
        val igr = character.attributes.getCurrentValue(AttributeKey.IGR, muscleScale).let { if (it > 0) it else 10 }

        val endSkillLevel = character.skills.getSkillState("end").level
        val tacticsSkillLevel = character.skills.getSkillState("tactics").level
        val concSkillLevel = character.skills.getSkillState("conc").level
        val stabSkillLevel = character.skills.getSkillState("stab").level
        val scResistSkillLevel = character.skills.getSkillState("scresist").level
        val scTransferSkillLevel = character.skills.getSkillState("sctransfer").level

        val hasEnd5a = trainedPerks.contains("end5a")
        val hasEnd10a = trainedPerks.contains("end10a")
        val hasEnd5b = trainedPerks.contains("end5b")
        val hasEnd10b = trainedPerks.contains("end10b")
        val hasEmpathy5b = trainedPerks.contains("empathy5b")
        val hasTransfer5a = trainedPerks.contains("sctransfer5a")

        val maxHp = vit + wil + res + (if (hasEnd5b) endSkillLevel else 0) + (if (hasEnd10b) vit else 0)
        val initiative = agi + intVal + tacticsSkillLevel + (if (hasEmpathy5b) cha else 0)

        val br = vit + endSkillLevel
        val mr = wil + concSkillLevel
        val sr = res + stabSkillLevel
        val er = pow + scResistSkillLevel

        val carryCapacity = str + (if (hasEnd5a) endSkillLevel / 2 else 0) + (if (hasEnd10a) str else 0) + character.inventory
            .filter { it.isEquipped && it.category == ItemCategory.ARMOR_SHIELDS && it.armorType != null }
            .sumOf { armor ->
                val traits = armor.selectedTraitIds.mapNotNull { tId -> ArmorRepository.ALL_ARMOR_TRAITS.find { it.id == tId } }
                traits.sumOf { it.carryModifier }
            }

        val muscleModifier = when (muscleScale) {
            HybridizationScale.PURE_HUMAN -> -3
            HybridizationScale.MOSTLY_HUMAN -> -1
            HybridizationScale.PURE_GRAY -> 0
            HybridizationScale.MOSTLY_SHADE -> 1
            HybridizationScale.PURE_SHADE -> 3
        }
        val calculatedBodyWeight = 10 + str + vit + muscleModifier

        val stableMp = pow * igr
        val regen = pow / 2
        val regenWithTransfer = regen + scTransferSkillLevel / 2
        val regenStr = if (hasTransfer5a) "$regen ($regenWithTransfer)" else regen.toString()
        val maxMp = igr * 20

        val caVal = agi + agi / 2
        val maVal = pow + pow / 2

        val fieldMap = mutableMapOf<String, String>()

        // Page 1: Info & Attributes
        fieldMap["CharName"] = character.name
        fieldMap["Occupation"] = bg.occupation
        fieldMap["CharBackground"] = ""
        fieldMap["CharBirthplace"] = bg.birthplace
        fieldMap["CharAgeReal"] = bg.realAge?.toString() ?: ""
        fieldMap["CharAgeBody"] = bg.physicalAge?.toString() ?: ""
        fieldMap["CharAppearance"] = bg.appearance
        fieldMap["Residence"] = ""

        fieldMap["BaseSTR"] = str.toString()
        fieldMap["BaseAGI"] = agi.toString()
        fieldMap["BaseVIT"] = vit.toString()
        fieldMap["BaseINT"] = intVal.toString()
        fieldMap["BaseWIL"] = wil.toString()
        fieldMap["BaseCHA"] = cha.toString()
        fieldMap["BaseRES"] = res.toString()
        fieldMap["BasePOW"] = pow.toString()

        fieldMap["Weight"] = calculatedBodyWeight.toString()
        fieldMap["BR"] = br.toString()
        fieldMap["MR"] = mr.toString()
        fieldMap["SR"] = sr.toString()
        fieldMap["ER"] = er.toString()

        // Skills (up to 22)
        val trainedSkills = character.skills.skillsMap.values.filter { it.isSelected || it.level > 0 || it.selectedPerkIds.isNotEmpty() }
        trainedSkills.take(22).forEachIndexed { index, state ->
            val def = SkillsRepository.getSkillById(state.skillId) ?: return@forEachIndexed
            val diffSuffix = if (def.baseDifficulty != 1.0) " (${def.difficultyDisplay})" else ""
            val skillName = "${def.name}$diffSuffix"
            val attrShort = def.associatedAttribute.shorthand

            val perkNames = state.selectedPerkIds.mapNotNull { pId ->
                def.level5Perks.find { it.id == pId }?.name ?: def.level10Perks.find { it.id == pId }?.name
            }
            val perksSummary = perkNames.joinToString(", ")

            if (index < 11) {
                val row = index + 1
                fieldMap["NameRow$row"] = skillName
                fieldMap["LevelRow$row"] = state.level.toString()
                fieldMap["AttrRow$row"] = attrShort
                fieldMap["PerksRow$row"] = perksSummary
            } else {
                val row = (index - 11) + 1
                fieldMap["NameRow${row}_2"] = skillName
                fieldMap["LevelRow${row}_2"] = state.level.toString()
                fieldMap["AttrRow${row}_2"] = attrShort
                fieldMap["PerksRow${row}_2"] = perksSummary
            }
        }

        // Page 2: Combat Stats
        fieldMap["STR"] = str.toString()
        fieldMap["AGI"] = agi.toString()
        fieldMap["POW"] = pow.toString()
        fieldMap["CA"] = caVal.toString()
        fieldMap["MA"] = maVal.toString()
        fieldMap["Initiative"] = initiative.toString()
        fieldMap["MaxHP"] = maxHp.toString()
        fieldMap["StableMP"] = stableMp.toString()
        fieldMap["Regen"] = regenStr
        fieldMap["MaxMP"] = maxMp.toString()
        fieldMap["Carry"] = carryCapacity.toString()

        // DR Calculation from equipped armor
        val equippedArmor = character.inventory.filter { it.isEquipped && it.category == ItemCategory.ARMOR_SHIELDS }
        var totalDr = DamageReduction()
        var totalEquippedWeight = 0
        character.inventory.filter { it.isEquipped && it.attachedItemId == null }.forEach { item ->
            totalEquippedWeight += item.weight
        }
        equippedArmor.forEach { armor ->
            val dr = armor.damageReduction
            totalDr = totalDr.copy(
                physical = totalDr.physical + dr.physical,
                universal = totalDr.universal + dr.universal,
                fire = totalDr.fire + dr.fire,
                ice = totalDr.ice + dr.ice,
                electric = totalDr.electric + dr.electric,
                light = totalDr.light + dr.light,
                shadow = totalDr.shadow + dr.shadow
            )
        }
        if (hasEnd5b) totalDr = totalDr.copy(universal = totalDr.universal + 1)
        if (hasEnd10b) totalDr = totalDr.copy(universal = totalDr.universal + 1)

        fieldMap["Physical"] = totalDr.physical.toString()
        fieldMap["Fire"] = totalDr.fire.toString()
        fieldMap["Ice"] = totalDr.ice.toString()
        fieldMap["Electric"] = totalDr.electric.toString()
        fieldMap["Light"] = totalDr.light.toString()
        fieldMap["Shadow"] = totalDr.shadow.toString()
        fieldMap["Universal"] = totalDr.universal.toString()
        fieldMap["Enc"] = totalEquippedWeight.toString()

        // Weapons (Up to 3)
        val equippedWeapons = character.inventory.filter { it.isEquipped && it.category == ItemCategory.WEAPONS }
        for (i in 1..3) {
            val weapon = equippedWeapons.getOrNull(i - 1)
            if (weapon != null) {
                val weaponMap = buildWeaponFieldMap(weapon, character)
                fieldMap["Weapon${i}Name"] = weaponMap["weapon_name"] ?: ""
                fieldMap["Weapon${i}Quality"] = weaponMap["weapon_quality"] ?: ""
                fieldMap["Weapon${i}Type"] = weapon.weaponType?.displayName ?: ""
                fieldMap["Weapon${i}Weight"] = weaponMap["weapon_weight"] ?: ""
                fieldMap["Weapon${i}Dmg"] = weaponMap["weapon_dmg"] ?: ""
                fieldMap["Weapon${i}AtkDef"] = weaponMap["weapon_atk_def"] ?: ""
                fieldMap["Weapon${i}Range"] = weaponMap["weapon_range"] ?: ""
                fieldMap["Weapon${i}MP"] = weaponMap["weapon_rune_mp"] ?: ""
                fieldMap["Weapon${i}Coh"] = ""
                fieldMap["Weapon${i}Binding"] = weaponMap["weapon_bind"] ?: ""
                fieldMap["Weapon${i}Cap"] = weaponMap["weapon_cap"] ?: ""

                val traitStr = weaponMap["weapon_traits"] ?: ""
                val runeNames = weaponMap["weapon_rune_name"] ?: ""
                val effects = when {
                    traitStr.isNotBlank() && runeNames.isNotBlank() -> "Traits: $traitStr\nRunes: $runeNames"
                    traitStr.isNotBlank() -> "Traits: $traitStr"
                    runeNames.isNotBlank() -> "Runes: $runeNames"
                    else -> ""
                }
                fieldMap["Weapon${i}Effects"] = effects
            } else {
                fieldMap["Weapon${i}Name"] = ""
                fieldMap["Weapon${i}Quality"] = ""
                fieldMap["Weapon${i}Type"] = ""
                fieldMap["Weapon${i}Weight"] = ""
                fieldMap["Weapon${i}Dmg"] = ""
                fieldMap["Weapon${i}AtkDef"] = ""
                fieldMap["Weapon${i}Range"] = ""
                fieldMap["Weapon${i}MP"] = ""
                fieldMap["Weapon${i}Coh"] = ""
                fieldMap["Weapon${i}Binding"] = ""
                fieldMap["Weapon${i}Cap"] = ""
                fieldMap["Weapon${i}Effects"] = ""
            }
        }

        // Soft Armor & Hard Armor
        val softArmor = character.inventory.firstOrNull { it.isEquipped && it.category == ItemCategory.ARMOR_SHIELDS && it.armorType == ArmorType.SOFT }
        if (softArmor != null) {
            val installedRunes = character.magicObjects.filter { it.type == MagicType.RUNE && (it.attachedItemId == softArmor.id || softArmor.installedRuneIds.contains(it.id)) }
            val installedBatteries = character.inventory.filter { it.category == ItemCategory.BATTERIES && (it.attachedItemId == softArmor.id || softArmor.installedBatteryIds.contains(it.id)) }
            val traitCounts = softArmor.selectedTraitIds.groupingBy { it }.eachCount()
            val traitStrings = traitCounts.mapNotNull { (tId, count) ->
                val aTrait = ArmorRepository.ALL_ARMOR_TRAITS.find { it.id == tId }
                if (aTrait != null) if (count > 1) "${aTrait.name} × $count" else aTrait.name else null
            }.joinToString(", ")
            val runeNames = installedRunes.map { it.name }.joinToString(", ")

            val eff = when {
                traitStrings.isNotBlank() && runeNames.isNotBlank() -> "Traits: $traitStrings\nRunes: $runeNames"
                traitStrings.isNotBlank() -> "Traits: $traitStrings"
                runeNames.isNotBlank() -> "Runes: $runeNames"
                else -> ""
            }
            val totalBind = installedBatteries.sumOf { it.bindingValue }.toInt()
            val totalCap = installedBatteries.sumOf { it.mpCapacity }
            val totalMp = installedRunes.sumOf { it.mpCost }

            fieldMap["SoftArmorName"] = softArmor.name
            fieldMap["SoftArmorQuality"] = softArmor.tier.displayName
            fieldMap["SoftArmorEffects"] = eff
            fieldMap["SoftArmorBinding"] = if (totalBind > 0) totalBind.toString() else ""
            fieldMap["SoftArmorCap"] = if (totalCap > 0) totalCap.toString() else ""
            fieldMap["SoftArmorCoh"] = ""
            fieldMap["SoftArmorMP"] = if (totalMp > 0) "$totalMp MP" else ""
        }

        val hardArmor = character.inventory.firstOrNull { it.isEquipped && it.category == ItemCategory.ARMOR_SHIELDS && it.armorType == ArmorType.HARD }
        if (hardArmor != null) {
            val installedRunes = character.magicObjects.filter { it.type == MagicType.RUNE && (it.attachedItemId == hardArmor.id || hardArmor.installedRuneIds.contains(it.id)) }
            val installedBatteries = character.inventory.filter { it.category == ItemCategory.BATTERIES && (it.attachedItemId == hardArmor.id || hardArmor.installedBatteryIds.contains(it.id)) }
            val traitCounts = hardArmor.selectedTraitIds.groupingBy { it }.eachCount()
            val traitStrings = traitCounts.mapNotNull { (tId, count) ->
                val aTrait = ArmorRepository.ALL_ARMOR_TRAITS.find { it.id == tId }
                if (aTrait != null) if (count > 1) "${aTrait.name} × $count" else aTrait.name else null
            }.joinToString(", ")
            val runeNames = installedRunes.map { it.name }.joinToString(", ")

            val eff = when {
                traitStrings.isNotBlank() && runeNames.isNotBlank() -> "Traits: $traitStrings\nRunes: $runeNames"
                traitStrings.isNotBlank() -> "Traits: $traitStrings"
                runeNames.isNotBlank() -> "Runes: $runeNames"
                else -> ""
            }
            val totalBind = installedBatteries.sumOf { it.bindingValue }.toInt()
            val totalCap = installedBatteries.sumOf { it.mpCapacity }
            val totalMp = installedRunes.sumOf { it.mpCost }
            val hType = hardArmor.armorType ?: ArmorType.HARD
            val hardStats = ArmorRepository.calculateArmorStats(hType, hardArmor.tier, hardArmor.selectedTraitIds.mapNotNull { tId -> ArmorRepository.ALL_ARMOR_TRAITS.find { it.id == tId } })

            fieldMap["HardArmorName"] = hardArmor.name
            fieldMap["HardArmorQuality"] = hardArmor.tier.displayName
            fieldMap["HardArmorWeight"] = hardStats.weight.toString()
            fieldMap["HardArmorEffects"] = eff
            fieldMap["HardArmorBinding"] = if (totalBind > 0) totalBind.toString() else ""
            fieldMap["HardArmorCap"] = if (totalCap > 0) totalCap.toString() else ""
            fieldMap["HardArmorCoh"] = ""
            fieldMap["HardArmorMP"] = if (totalMp > 0) "$totalMp MP" else ""
        }

        // Accessories (up to 5)
        val equippedAccessories = character.inventory.filter { it.isEquipped && it.category == ItemCategory.ACCESSORIES }
        for (i in 1..5) {
            val acc = equippedAccessories.getOrNull(i - 1)
            if (acc != null) {
                val installedRunes = character.magicObjects.filter { it.type == MagicType.RUNE && (it.attachedItemId == acc.id || acc.installedRuneIds.contains(it.id)) }
                val totalMp = installedRunes.sumOf { it.mpCost }
                val runeDescs = installedRunes.map { rune ->
                    val gDef = MagicRepository.ALL_MAGIC_FRAMES.flatMap { f -> f.glyphs }.find { g -> g.id == rune.glyphId }
                    rune.shortDescription.ifBlank { gDef?.actionTemplate ?: rune.name }
                }.joinToString(", ")

                fieldMap["ItemRow$i"] = acc.name
                fieldMap["MPCostRow$i"] = if (totalMp > 0) "$totalMp MP" else ""
                fieldMap["EffectRow$i"] = runeDescs
            } else {
                fieldMap["ItemRow$i"] = ""
                fieldMap["MPCostRow$i"] = ""
                fieldMap["EffectRow$i"] = ""
            }
        }

        // Unattached Batteries (up to 5)
        val unattachedBatteries = character.inventory.filter { it.category == ItemCategory.BATTERIES && it.attachedItemId == null }
        for (i in 1..5) {
            val bat = unattachedBatteries.getOrNull(i - 1)
            if (bat != null) {
                val bTrait = BatteryRepository.ALL_BATTERY_TRAITS.find { it.id == bat.selectedTraitIds.firstOrNull() }
                val calcB = BatteryRepository.calculateBatteryStats(bat.tier, bat.batterySize ?: BatterySize.SMALL, bTrait)

                fieldMap["SizeRow$i"] = bat.batterySize?.displayName ?: ""
                fieldMap["BindingRow$i"] = calcB.binding.toInt().toString()
                fieldMap["CapRow$i"] = calcB.mpCapacity.toString()
                fieldMap["SpecializationRow$i"] = bTrait?.name ?: ""
            } else {
                fieldMap["SizeRow$i"] = ""
                fieldMap["BindingRow$i"] = ""
                fieldMap["CapRow$i"] = ""
                fieldMap["SpecializationRow$i"] = ""
            }
        }

        // Page 3: Species Traits
        val muscleTrait = com.example.shroudedcompanion.data.model.TraitInfo.ALL_TRAITS.find { it.id == "muscle_composition" }
        val skinTrait = com.example.shroudedcompanion.data.model.TraitInfo.ALL_TRAITS.find { it.id == "skin_composition" }
        val bloodTrait = com.example.shroudedcompanion.data.model.TraitInfo.ALL_TRAITS.find { it.id == "blood_type" }
        val sightTrait = com.example.shroudedcompanion.data.model.TraitInfo.ALL_TRAITS.find { it.id == "sight" }
        val vulnTrait = com.example.shroudedcompanion.data.model.TraitInfo.ALL_TRAITS.find { it.id == "light_shadow_vulnerability" }
        val magicTrait = com.example.shroudedcompanion.data.model.TraitInfo.ALL_TRAITS.find { it.id == "light_shadow_magic" }

        fieldMap["MuscleLevel"] = bg.muscleComposition.label
        fieldMap["MuscleEffect"] = muscleTrait?.scaleDetails?.get(bg.muscleComposition)?.summary ?: ""

        fieldMap["SkinLevel"] = bg.skinComposition.label
        fieldMap["SkinEffect"] = skinTrait?.scaleDetails?.get(bg.skinComposition)?.summary ?: ""

        fieldMap["BloodLevel"] = bg.blood_type.label
        fieldMap["BloodEffect"] = bloodTrait?.scaleDetails?.get(bg.blood_type)?.summary ?: ""

        fieldMap["VisionLevel"] = bg.sight.label
        fieldMap["VisionEffect"] = sightTrait?.scaleDetails?.get(bg.sight)?.summary ?: ""

        fieldMap["LightShadowVulnLevel"] = bg.lightShadowVulnerability.label
        fieldMap["LightShadowVulnEffect"] = vulnTrait?.scaleDetails?.get(bg.lightShadowVulnerability)?.summary ?: ""

        fieldMap["LightShadowMagicLevel"] = bg.lightShadowMagic.label
        fieldMap["LightShadowMagicEffect"] = magicTrait?.scaleDetails?.get(bg.lightShadowMagic)?.summary ?: ""

        return fieldMap
    }

    // --- TOOL EXPORT ---

    fun exportBlankTool(context: Context, outputUri: Uri) {
        exportPdf(context, "tool_card.pdf", emptyMap(), outputUri)
    }

    fun exportTool(context: Context, item: InventoryItem, outputUri: Uri, magicObjects: List<MagicObject> = emptyList()) {
        val fieldMap = buildToolFieldMap(item, magicObjects)
        exportPdf(context, "tool_card.pdf", fieldMap, outputUri)
    }

    fun buildToolFieldMap(item: InventoryItem, magicObjects: List<MagicObject> = emptyList()): Map<String, String> {
        val skillIds = if (item.toolSkillIds.isNotEmpty()) item.toolSkillIds else listOfNotNull(item.associatedSkillId)
        val primarySkillName = skillIds.firstOrNull()?.let { sId -> SkillsRepository.getSkillById(sId)?.name } ?: ""
        val extraSkillNames = if (skillIds.size > 1) {
            skillIds.drop(1).mapNotNull { sId -> SkillsRepository.getSkillById(sId)?.name }
        } else emptyList()

        val traitCounts = item.selectedTraitIds.groupingBy { it }.eachCount()
        val traitStrings = mutableListOf<String>()

        traitCounts.forEach { (traitId, count) ->
            val toolTrait = ToolRepository.ALL_TOOL_TRAITS.find { it.id == traitId }
            if (toolTrait != null) {
                if (traitId == "tool_additional_skill") {
                    val extraDisplay = if (extraSkillNames.isNotEmpty()) {
                        " (${extraSkillNames.joinToString(", ")})"
                    } else ""
                    val countPrefix = if (count > 1) " × $count" else ""
                    traitStrings.add("${toolTrait.name}$extraDisplay$countPrefix")
                } else {
                    val countDisplay = if (count > 1) " × $count" else ""
                    traitStrings.add("${toolTrait.name}$countDisplay")
                }
            }
        }

        val traitsSummary = if (traitStrings.isNotEmpty()) traitStrings.joinToString(", ") else "None"

        // Calculate stats fallback if item properties are 0
        val stats = if (item.toolSize != null) {
            val selectedTraits = item.selectedTraitIds.mapNotNull { tId -> ToolRepository.ALL_TOOL_TRAITS.find { it.id == tId } }
            ToolRepository.calculateToolStats(item.toolSize, item.tier, selectedTraits)
        } else null

        val bonusVal = if (item.skillBonus > 0) item.skillBonus else (stats?.skillBonus ?: 0)
        val bonusDisplay = if (bonusVal > 0) "+$bonusVal" else "$bonusVal"

        val buyCost = if (item.value > 0) item.value else (stats?.buyCost ?: 0)
        val buyCostDisplay = if (buyCost > 0) "$buyCost" else "0"

        val installedRunes = magicObjects.filter { it.type == MagicType.RUNE && (it.attachedItemId == item.id || item.installedRuneIds.contains(it.id)) }
        val runeNames = installedRunes.map { it.name }

        val enchDisplay = when {
            runeNames.isNotEmpty() -> "Runes: ${runeNames.joinToString(", ")}"
            item.selectedTraitIds.contains("tool_enchanted") -> "Enchanted"
            else -> ""
        }

        return mapOf(
            "tool_name" to item.name,
            "tool_quality" to item.tier.displayName,
            "tool_skill" to primarySkillName,
            "tool_bonus" to bonusDisplay,
            "tool_value" to buyCostDisplay,
            "tool_traits" to traitsSummary,
            "tool_ench" to enchDisplay
        )
    }

    // --- SPELL / RUNE EXPORT ---

    fun exportBlankSpell(context: Context, outputUri: Uri) {
        exportPdf(context, "spell_card.pdf", emptyMap(), outputUri)
    }

    fun exportSpell(context: Context, magicObject: MagicObject, outputUri: Uri) {
        val fieldMap = buildSpellFieldMap(magicObject)
        exportPdf(context, "spell_card.pdf", fieldMap, outputUri)
    }

    fun buildSpellFieldMap(magicObject: MagicObject): Map<String, String> {
        val skillName = SkillsRepository.getSkillById(magicObject.associatedSkillId)?.name ?: ""
        val frame = MagicRepository.ALL_MAGIC_FRAMES.find { it.id == magicObject.frameId }
        val frameName = frame?.name ?: ""
        val glyph = frame?.glyphs?.find { it.id == magicObject.glyphId }
        val glyphName = glyph?.name ?: ""

        val resist = when {
            magicObject.associatedSkillId.equals("medical", ignoreCase = true) -> "BR"
            magicObject.frameId.equals("frame_mental_mind", ignoreCase = true) -> "MR"
            magicObject.frameId.equals("frame_mental_spirit", ignoreCase = true) -> "SR"
            else -> "ER"
        }

        val genDesc = magicObject.shortDescription.ifBlank {
            glyph?.actionTemplate ?: ""
        }

        val custDesc = magicObject.userComment

        return mapOf(
            "spell_skill" to skillName,
            "spell_name" to magicObject.name,
            "spell_frame" to frameName,
            "spell_glyph" to glyphName,
            "spell_dur" to magicObject.duration.displayName,
            "spell_range" to magicObject.range.displayName,
            "spell_shape" to magicObject.shape.displayString,
            "spell_pot" to magicObject.potency.toString(),
            "spell_coh" to magicObject.coherence.toString(),
            "spell_sv" to magicObject.sv.toString(),
            "spell_res" to resist,
            "spell_desc_gen" to genDesc,
            "spell_desc_cust" to custDesc
        )
    }

    // --- WEAPON EXPORT ---

    fun exportBlankWeapon(context: Context, outputUri: Uri) {
        exportPdf(context, "weapon_card.pdf", emptyMap(), outputUri)
    }

    fun exportWeapon(
        context: Context,
        item: InventoryItem,
        outputUri: Uri,
        character: CharacterProfile? = null,
        gmInventory: List<InventoryItem> = emptyList(),
        gmMagicObjects: List<MagicObject> = emptyList()
    ) {
        val fieldMap = buildWeaponFieldMap(item, character, gmInventory, gmMagicObjects)
        exportPdf(context, "weapon_card.pdf", fieldMap, outputUri)
    }

    fun buildWeaponFieldMap(
        item: InventoryItem,
        character: CharacterProfile? = null,
        gmInventory: List<InventoryItem> = emptyList(),
        gmMagicObjects: List<MagicObject> = emptyList()
    ): Map<String, String> {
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
        val skillName = SkillsRepository.getSkillById(associatedSkillId)?.name ?: ""

        // Character Attributes & Perks
        val str = character?.let { c -> c.attributes.getCurrentValue(AttributeKey.STR, c.background.muscleComposition) } ?: 0
        val agi = character?.let { c -> c.attributes.getCurrentValue(AttributeKey.AGI, c.background.muscleComposition) } ?: 0
        val pow = character?.let { c -> c.attributes.getCurrentValue(AttributeKey.POW, c.background.muscleComposition) } ?: 0
        val trainedPerks = character?.skills?.skillsMap?.values?.flatMap { it.selectedPerkIds }?.toSet() ?: emptySet()

        val availableRunes = character?.magicObjects ?: gmMagicObjects
        val installedRunes = WeaponsRepository.getInstalledRunes(item, availableRunes)
        val allInventory = character?.inventory ?: gmInventory
        val installedBatteries = allInventory.filter { it.category == ItemCategory.BATTERIES && (it.attachedItemId == item.id || item.installedBatteryIds.contains(it.id)) }

        // Attack Calculation
        val isMagicWeapon = item.weaponType == WeaponType.MAGIC
        val skillLvl = if (character != null && associatedSkillId.isNotBlank()) character.skills.getSkillState(associatedSkillId).level else 0
        val atkVal = if (isMagicWeapon) {
            skillLvl + pow
        } else {
            val attrBonus = if (trainedPerks.contains("unarmed5b") && str > agi) str else agi
            skillLvl + attrBonus
        }
        val atkDisplay = if (atkVal == 0) "" else "$atkVal"

        // Def calculation
        val isRangedWeapon = (item.weaponType == WeaponType.BOW || item.weaponType == WeaponType.DART_GUN  || item.weaponType == WeaponType.CROSSBOW || item.weaponType == WeaponType.ENERGY || item.weaponType == WeaponType.BALLISTIC || item.weaponType == WeaponType.MAGIC)
        val defSkillLvl = if (isRangedWeapon)
            if (item.selectedTraitIds.contains("trait_bayonet"))
                when (item.weaponSize) {
                    WeaponSize.TWO_HANDED, WeaponSize.HEAVY -> character?.skills?.getSkillState("mw2h")?.level ?: 0
                    else -> character?.skills?.getSkillState("mw1h")?.level ?: 0
                }
            else character?.skills?.getSkillState("unarmed")?.level ?: 0
        else
            character?.skills?.getSkillState(associatedSkillId)?.level ?: 0
        val defVal = agi + defSkillLvl
        val atkDefDisplay = if (defVal == 0) "" else "$atkVal/$defVal"


        // Damage Calculation
        val baseDmg = weaponStats?.damage ?: 0
        val runeDmg = installedRunes.sumOf { rune ->
            val gDef = MagicRepository.ALL_MAGIC_FRAMES.flatMap { f -> f.glyphs }.find { g -> g.id == rune.glyphId && g.damageType != null }
            if (gDef != null) rune.potency else 0
        }

        var bonusDmg = 0
        val weaponType = item.weaponType
        val size = item.weaponSize ?: WeaponSize.ONE_HANDED

        if (weaponType == WeaponType.MELEE || weaponType == WeaponType.UNARMED) {
            val useAgi = when {
                size == WeaponSize.ONE_HANDED && trainedPerks.contains("mw1h5b") && agi > str -> true
                trainedPerks.contains("mw1h10b") && agi > str -> true
                else -> false
            }
            val attrValue = if (useAgi) agi else str
            bonusDmg = when (size) {
                WeaponSize.ONE_HANDED -> attrValue / 2
                WeaponSize.TWO_HANDED -> attrValue
                WeaponSize.HEAVY -> (attrValue * 1.5).toInt()
            }
        } else if (weaponType == WeaponType.BOW) {
            val hasHeavyDraw = item.selectedTraitIds.contains("trait_heavy_draw")
            if (hasHeavyDraw) {
                bonusDmg = when (size) {
                    WeaponSize.TWO_HANDED -> str / 2
                    WeaponSize.HEAVY -> str
                    else -> 0
                }
            }
        }
        val totalDmg = baseDmg + runeDmg + bonusDmg

        // Batteries Binding & Capacity
        val totalBinding = installedBatteries.sumOf { b ->
            if (b.bindingValue > 0.0) b.bindingValue
            else BatteryRepository.calculateBatteryStats(b.tier, b.batterySize ?: BatterySize.SMALL, b.selectedTraitIds.firstOrNull()?.let { tId -> BatteryRepository.ALL_BATTERY_TRAITS.find { it.id == tId } }).binding
        }
        val totalCap = installedBatteries.sumOf { b ->
            if (b.mpCapacity > 0) b.mpCapacity
            else BatteryRepository.calculateBatteryStats(b.tier, b.batterySize ?: BatterySize.SMALL, b.selectedTraitIds.firstOrNull()?.let { tId -> BatteryRepository.ALL_BATTERY_TRAITS.find { it.id == tId } }).mpCapacity
        }
        val bindDisplay = if (totalBinding > 0) totalBinding.toInt().toString() else ""
        val capDisplay = if (totalCap > 0) totalCap.toString() else ""

        // Runes Description & MP Cost
        val realRunes = installedRunes.filter { !it.id.startsWith("ballistic_mock_rune_") }
        val runeDescList = realRunes.map { rune ->
            val gDef = MagicRepository.ALL_MAGIC_FRAMES.flatMap { f -> f.glyphs }.find { g -> g.id == rune.glyphId }
            val desc = rune.shortDescription.ifBlank { gDef?.actionTemplate ?: rune.name }
            "${rune.name}: $desc"
        }
        val runeDescDisplay = when {
            runeDescList.size > 1 -> runeDescList.joinToString("\n") { "• $it" }
            runeDescList.size == 1 -> runeDescList.first()
            else -> ""
        }
        val totalRuneMp = installedRunes.sumOf { it.mpCost }
        val runeMpDisplay = if (totalRuneMp > 0) "$totalRuneMp MP" else ""

        // Traits
        val traitCounts = item.selectedTraitIds.groupingBy { it }.eachCount()
        val traitStrings = traitCounts.mapNotNull { (traitId, count) ->
            val wTrait = WeaponsRepository.ALL_WEAPON_TRAITS.find { it.id == traitId }
            if (wTrait != null) {
                if (count > 1) "${wTrait.name} × $count" else wTrait.name
            } else null
        }
        val traitsSummary = if (traitStrings.isNotEmpty()) traitStrings.joinToString(", ") else ""

        val runeNames = realRunes.joinToString(", ") { it.name }

        return mapOf(
            "weapon_name" to item.name,
            "weapon_skill" to skillName,
            "weapon_quality" to item.tier.displayName,
            "weapon_weight" to (weaponStats?.weight ?: item.weight).toString(),
            "weapon_dmg" to totalDmg.toString(),
            "weapon_atk" to atkDisplay,
            "weapon_atk_def" to atkDefDisplay,
            "weapon_range" to (if (weaponStats != null) WeaponsRepository.formatWeaponRange(item.weaponType, weaponStats.range, installedRunes) else ""),
            "weapon_res" to "",
            "weapon_bind" to bindDisplay,
            "weapon_cap" to capDisplay,
            "weapon_rune_desc" to runeDescDisplay,
            "weapon_rune_name" to runeNames,
            "weapon_rune_coh" to "",
            "weapon_rune_mp" to runeMpDisplay,
            "weapon_traits" to traitsSummary
        )
    }

    // --- CRAFTING PROJECT EXPORT ---

    fun exportBlankProject(context: Context, outputUri: Uri) {
        exportPdf(context, "project_card.pdf", emptyMap(), outputUri)
    }

    fun exportProject(context: Context, project: CraftingProject, outputUri: Uri) {
        val fieldMap = buildProjectFieldMap(project)
        exportPdf(context, "project_card.pdf", fieldMap, outputUri)
    }

    fun buildProjectFieldMap(project: CraftingProject): Map<String, String> {
        val skillName = SkillsRepository.getSkillById(project.skillId)?.name ?: project.skillId
        val displayName = project.name.ifBlank { project.itemName }

        return mapOf(
            "project_name" to displayName,
            "project_skill" to skillName,
            "project_dc" to project.dc.toString(),
            "project_cv" to project.cv.toString(),
            "project_perk" to "",
            "project_tool" to "",
            "project_cost" to project.craftCost.toString(),
            "project_prog" to "",
            "project_desc" to project.description
        )
    }

    // --- ENCOUNTER EXPORT ---

    fun exportBlankEncounter(context: Context, outputUri: Uri) {
        exportPdf(context, "encounter_card.pdf", emptyMap(), outputUri)
    }

    fun exportEncounter(
        context: Context,
        encounter: EncounterProfile,
        outputUri: Uri,
        gmInventory: List<InventoryItem> = emptyList(),
        gmMagicObjects: List<MagicObject> = emptyList()
    ) {
        val fieldMap = buildEncounterFieldMap(encounter, gmInventory, gmMagicObjects)
        exportPdf(context, "encounter_card.pdf", fieldMap, outputUri)
    }

    fun buildEncounterFieldMap(
        encounter: EncounterProfile,
        gmInventory: List<InventoryItem> = emptyList(),
        gmMagicObjects: List<MagicObject> = emptyList()
    ): Map<String, String> {
        val isAnimal = encounter.baselineType == EncounterBaselineType.ANIMAL
        val isConstruct = encounter.baselineType == EncounterBaselineType.CONSTRUCT
        val isNpc = encounter.baselineType == EncounterBaselineType.PERSON
        val animalConfig = AnimalRules.getConfig(encounter.challengeRating)

        val str = encounter.attributes.currentValues[AttributeKey.STR] ?: encounter.attributes.rawLevels[AttributeKey.STR] ?: (if (isConstruct) 0 else 1)
        val agi = encounter.attributes.currentValues[AttributeKey.AGI] ?: encounter.attributes.rawLevels[AttributeKey.AGI] ?: (if (isConstruct) 0 else 1)
        val vit = encounter.attributes.currentValues[AttributeKey.VIT] ?: encounter.attributes.rawLevels[AttributeKey.VIT] ?: (if (isConstruct) 0 else 1)
        val intVal = encounter.attributes.currentValues[AttributeKey.INT] ?: encounter.attributes.rawLevels[AttributeKey.INT] ?: (if (isConstruct) 0 else 1)
        val wil = encounter.attributes.currentValues[AttributeKey.WIL] ?: encounter.attributes.rawLevels[AttributeKey.WIL] ?: (if (isConstruct) 0 else 1)
        val cha = encounter.attributes.currentValues[AttributeKey.CHA] ?: encounter.attributes.rawLevels[AttributeKey.CHA] ?: (if (isConstruct) 0 else 1)
        val res = encounter.attributes.currentValues[AttributeKey.RES] ?: encounter.attributes.rawLevels[AttributeKey.RES] ?: (if (isConstruct) 0 else 1)
        val pow = encounter.attributes.currentValues[AttributeKey.POW] ?: encounter.attributes.rawLevels[AttributeKey.POW] ?: (if (isConstruct) 0 else 1)
        val igr = encounter.attributes.currentValues[AttributeKey.IGR] ?: encounter.attributes.rawLevels[AttributeKey.IGR] ?: (if (isConstruct) 0 else 1)

        val traitCounts = encounter.selectedTraitIds.groupingBy { it }.eachCount()
        val resolvedTraits = traitCounts.mapNotNull { (tId, count) ->
            val trait = EncounterRepository.ALL_ENCOUNTER_TRAITS.find { it.id == tId }
            if (trait != null) {
                if (count > 1) "${trait.name} × $count" else trait.name
            } else null
        }
        val traitsSummary = if (resolvedTraits.isNotEmpty()) resolvedTraits.joinToString(", ") else "None"

        // Armor DR Calculation (lifted directly from assigned GM inventory items)
        val assignedSoft = encounter.assignedSoftArmorId?.let { id -> gmInventory.find { it.id == id } }
        val assignedHard = encounter.assignedHardArmorId?.let { id -> gmInventory.find { it.id == id } }

        val armorDrPhysical = (assignedSoft?.damageReduction?.physical ?: 0) + (assignedHard?.damageReduction?.physical ?: 0)
        val armorDrFire = (assignedSoft?.damageReduction?.fire ?: 0) + (assignedHard?.damageReduction?.fire ?: 0)
        val armorDrIce = (assignedSoft?.damageReduction?.ice ?: 0) + (assignedHard?.damageReduction?.ice ?: 0)
        val armorDrElectric = (assignedSoft?.damageReduction?.electric ?: 0) + (assignedHard?.damageReduction?.electric ?: 0)
        val armorDrLight = (assignedSoft?.damageReduction?.light ?: 0) + (assignedHard?.damageReduction?.light ?: 0)
        val armorDrShadow = (assignedSoft?.damageReduction?.shadow ?: 0) + (assignedHard?.damageReduction?.shadow ?: 0)
        val armorDrUniversal = (assignedSoft?.damageReduction?.universal ?: 0) + (assignedHard?.damageReduction?.universal ?: 0)

        // Trait DR Calculation (for Creatures & Constructs)
        val selectedTraitsList = encounter.selectedTraitIds.mapNotNull { tId ->
            EncounterRepository.ALL_ENCOUNTER_TRAITS.find { it.id == tId }
        }
        val traitDrPhysical = selectedTraitsList.sumOf { it.damageReduction.physical + it.physDrPerRating * (encounter.challengeRating.ordinal + 1) }
        val traitDrFire = selectedTraitsList.sumOf { it.damageReduction.fire }
        val traitDrIce = selectedTraitsList.sumOf { it.damageReduction.ice }
        val traitDrElectric = selectedTraitsList.sumOf { it.damageReduction.electric }
        val traitDrLight = selectedTraitsList.sumOf { it.damageReduction.light }
        val traitDrShadow = selectedTraitsList.sumOf { it.damageReduction.shadow }
        val traitDrUniversal = selectedTraitsList.sumOf { it.damageReduction.universal }

        val hasEnd5b = encounter.skills.getSkillState("end").selectedPerkIds.contains("end5b")
        val hasEnd10b = encounter.skills.getSkillState("end").selectedPerkIds.contains("end10b")

        val totalDrPhysical = armorDrPhysical + traitDrPhysical
        val totalDrFire = armorDrFire + (encounter.allocatedElementalDr["fire"] ?: 0) + traitDrFire
        val totalDrIce = armorDrIce + (encounter.allocatedElementalDr["ice"] ?: 0) + traitDrIce
        val totalDrElectric = armorDrElectric + (encounter.allocatedElementalDr["electric"] ?: 0) + traitDrElectric
        val totalDrLight = armorDrLight + (encounter.allocatedElementalDr["light"] ?: 0) + traitDrLight
        val totalDrShadow = armorDrShadow + (encounter.allocatedElementalDr["shadow"] ?: 0) + traitDrShadow
        val totalDrUniversal = armorDrUniversal + traitDrUniversal + (if (hasEnd5b) 1 else 0) + (if (hasEnd10b) 1 else 0)

        // Weapon & Attack Calculation
        val assignedWeapon = encounter.assignedWeaponId?.let { id -> gmInventory.find { it.id == id } }

        val atkDisplay: String
        val dmgDisplay: String

        if (assignedWeapon != null) {
            val wSelectedTraits = assignedWeapon.selectedTraitIds.mapNotNull { tId -> WeaponsRepository.ALL_WEAPON_TRAITS.find { it.id == tId } }
            val wStats = if (assignedWeapon.weaponType != null && assignedWeapon.weaponSize != null) {
                WeaponsRepository.calculateWeaponStats(
                    type = assignedWeapon.weaponType,
                    size = assignedWeapon.weaponSize,
                    damageType = assignedWeapon.weaponDamageType,
                    tier = assignedWeapon.tier,
                    selectedTraits = wSelectedTraits
                )
            } else null

            val weaponRunes = WeaponsRepository.getInstalledRunes(assignedWeapon, gmMagicObjects)
            val weaponRuneDmg = weaponRunes.sumOf { rune ->
                val gDef = MagicRepository.ALL_MAGIC_FRAMES.flatMap { f -> f.glyphs }.find { g -> g.id == rune.glyphId && g.damageType != null }
                if (gDef != null) rune.potency else 0
            }

            val wSkillId = assignedWeapon.associatedSkillId ?: wStats?.associatedSkillId ?: ""
            val wSkillLvl = encounter.skills.getSkillState(wSkillId).level
            val isMagicWeapon = assignedWeapon.weaponType == WeaponType.MAGIC
            val wAtk = if (isMagicWeapon) wSkillLvl + pow else wSkillLvl + maxOf(str, agi)

            val meleeBonus = if (assignedWeapon.weaponType == WeaponType.MELEE || assignedWeapon.weaponType == WeaponType.UNARMED) str / 2 else 0
            val baseDmg = (wStats?.damage ?: 0) + meleeBonus
            val totalWDmg = baseDmg + weaponRuneDmg

            atkDisplay = if (wAtk >= 0) "+$wAtk" else "$wAtk"
            dmgDisplay = totalWDmg.toString()
        } else {
            val unarmedSkillLevel = encounter.skills.getSkillState("unarmed").level
            val isAgileStrike = selectedTraitsList.any { it.isAgileStrike }
            val naturalDmgBonus = selectedTraitsList.sumOf { it.naturalDmgBonus }
            val ratingBaseDmg = if (isAnimal) animalConfig.baseUnarmedDmg else 0
            val unarmedAtk = unarmedSkillLevel + maxOf(str, agi)
            val unarmedDmg = (if (isAgileStrike) agi / 2 else str / 2) + ratingBaseDmg + naturalDmgBonus

            atkDisplay = unarmedAtk.toString()
            dmgDisplay = unarmedDmg.toString()
        }

        val traitHpBonus = selectedTraitsList.sumOf { it.hpBonus + it.hpBonusPerRating * (encounter.challengeRating.ordinal + 1) }

        val enduranceLvl = encounter.skills.getSkillState("end").level
        val concLvl = encounter.skills.getSkillState("conc").level
        val stabLvl = encounter.skills.getSkillState("stab").level
        val resistLvl = encounter.skills.getSkillState("scresist").level
        val percLvl = encounter.skills.getSkillState("perc").level
        val tacticsLvl = encounter.skills.getSkillState("tactics").level
        val hasEmpathy5b = encounter.skills.getSkillState("empathy").selectedPerkIds.contains("empathy5b")

        val maxHp = if (isConstruct) {
            vit * 3 + traitHpBonus
        } else if (isAnimal) {
            vit + wil + res + animalConfig.baseHp + traitHpBonus + (if (selectedTraitsList.any { it.isDoubleVit }) vit else 0)
        } else {
            vit + wil + res + (if (hasEnd5b) enduranceLvl else 0) + (if (hasEnd10b) vit else 0)
        }

        val br = vit + enduranceLvl
        val mr = if (isConstruct) percLvl * 2 else wil + concLvl
        val sr = if (isConstruct) 0 else res + stabLvl
        val er = if (isConstruct) resistLvl * 2 else pow + resistLvl

        val traitCaBonus = traitCounts.entries.sumOf { (tId, count) ->
            (EncounterRepository.ALL_ENCOUNTER_TRAITS.find { it.id == tId }?.extraNotes?.let { if (it.contains("+1 CA")) 1 else 0 } ?: 0) * count
        }
        val cas = (agi / 4) + 1 + traitCaBonus
        val mas = pow / 4
        val initiative = agi + intVal + tacticsLvl + (if (hasEmpathy5b) cha else 0)

        val trainedSkillsList = encounter.skills.skillsMap.values
            .filter { it.isSelected && it.level > 0 }
            .mapNotNull { state ->
                val sDef = SkillsRepository.getSkillById(state.skillId)
                if (sDef != null) "${sDef.name} (Lvl ${state.level})" else null
            }
        val skillsSummary = if (trainedSkillsList.isNotEmpty()) trainedSkillsList.joinToString(", ") else "None"

        val allNpcPerkIds = encounter.skills.skillsMap.values.flatMap { it.selectedPerkIds }.toSet()
        val npcPerksList = if (isNpc && allNpcPerkIds.isNotEmpty()) {
            allNpcPerkIds.mapNotNull { pId ->
                SkillsRepository.ALL_SKILLS.flatMap { s -> s.level5Perks + s.level10Perks }.find { it.id == pId }?.name
            }
        } else emptyList()
        val perksSummary = if (npcPerksList.isNotEmpty()) npcPerksList.joinToString(", ") else "None"

        val assignedRunes = encounter.assignedRuneIds.mapNotNull { id -> gmMagicObjects.find { it.id == id } }
        val runesNamesList = if (assignedRunes.isNotEmpty()) assignedRunes.joinToString(", ") { it.name } else ""
        val traitsAndRunesDisplay = if (isConstruct && runesNamesList.isNotBlank()) {
            val traitsPart = if (traitsSummary != "None") traitsSummary else ""
            if (traitsPart.isNotBlank()) "$traitsPart\n\nRunes:\n$runesNamesList" else "Runes:\n$runesNamesList"
        } else {
            traitsSummary
        }

        return mapOf(
            "enc_name" to encounter.name,
            "enc_rank" to "${encounter.challengeRating.displayName} ${encounter.baselineType.displayName}",
            "enc_hp" to maxHp.toString(),
            "enc_str" to str.toString(),
            "enc_agi" to agi.toString(),
            "enc_vit" to vit.toString(),
            "enc_int" to intVal.toString(),
            "enc_wil" to wil.toString(),
            "enc_cha" to cha.toString(),
            "enc_res" to res.toString(),
            "enc_pow" to pow.toString(),
            "enc_igr" to igr.toString(),
            "enc_mp" to (pow * igr).toString(),
            "enc_init" to initiative.toString(),
            "enc_ca" to cas.toString(),
            "enc_ma" to mas.toString(),
            "enc_br" to br.toString(),
            "enc_mr" to mr.toString(),
            "enc_sr" to sr.toString(),
            "enc_er" to er.toString(),
            "enc_atk" to atkDisplay,
            "enc_dmg" to dmgDisplay,
            "enc_dr_phy" to if (totalDrPhysical > 0) totalDrPhysical.toString() else "",
            "enc_dr_fire" to if (totalDrFire > 0) totalDrFire.toString() else "",
            "enc_dr_ice" to if (totalDrIce > 0) totalDrIce.toString() else "",
            "enc_dr_ele" to if (totalDrElectric > 0) totalDrElectric.toString() else "",
            "enc_dr_lig" to if (totalDrLight > 0) totalDrLight.toString() else "",
            "enc_dr_sha" to if (totalDrShadow > 0) totalDrShadow.toString() else "",
            "enc_dr_uni" to if (totalDrUniversal > 0) totalDrUniversal.toString() else "",
            "enc_skills" to skillsSummary,
            "enc_perks" to if (isNpc) perksSummary else traitsAndRunesDisplay
        )
    }

    private fun exportPdf(
        context: Context,
        assetFileName: String,
        fieldMap: Map<String, String>,
        outputUri: Uri
    ) {
        init(context)
        var inputStream: InputStream? = null
        var outputStream: OutputStream? = null
        var pdDocument: PDDocument? = null
        try {
            inputStream = context.assets.open(assetFileName)
            pdDocument = PDDocument.load(inputStream)
            val acroForm: PDAcroForm? = pdDocument.documentCatalog.acroForm
            if (acroForm != null) {
                fieldMap.forEach { (fieldName, value) ->
                    try {
                        val field = acroForm.getField(fieldName)
                        field?.setValue(value)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
            outputStream = context.contentResolver.openOutputStream(outputUri)
            if (outputStream != null) {
                pdDocument.save(outputStream)
            }
        } finally {
            try { outputStream?.close() } catch (_: Exception) {}
            try { pdDocument?.close() } catch (_: Exception) {}
            try { inputStream?.close() } catch (_: Exception) {}
        }
    }
}
